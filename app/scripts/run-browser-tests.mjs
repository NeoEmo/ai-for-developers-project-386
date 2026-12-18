import { spawn, spawnSync } from 'node:child_process';
import { existsSync, readdirSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const appDir = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const isWindows = process.platform === 'win32';
const port = process.env.BROWSER_TEST_PORT ?? '18080';
const baseUrl = process.env.BROWSER_TEST_BASE_URL ?? `http://127.0.0.1:${port}`;
const libsDir = join(appDir, 'build', 'libs');
const playwrightCli = join(appDir, 'node_modules', '@playwright', 'test', 'cli.js');
const verbose = process.env.BROWSER_TEST_VERBOSE === '1';

function resolveJavaExecutable() {
	const javaHome = process.env.JAVA_HOME;
	if (!javaHome) {
		throw new Error('JAVA_HOME is not set; cannot locate java executable');
	}
	return join(javaHome, 'bin', isWindows ? 'java.exe' : 'java');
}

function resolveSystemExecutable(name) {
	const systemRoot = process.env.SystemRoot;
	if (!systemRoot) {
		throw new Error('SystemRoot is not set; cannot locate Windows system executable');
	}
	return join(systemRoot, 'System32', name);
}

let appLogs = '';
let appProcess = null;
let appStartError = null;

function log(message) {
	console.log(`[browser-test] ${message}`);
}

function findJarPath() {
	if (!existsSync(libsDir)) {
		return null;
	}
	const jars = readdirSync(libsDir)
		.filter((name) => /^app-.*\.jar$/.test(name) && !name.endsWith('-plain.jar'))
		.sort();
	return jars.length > 0 ? join(libsDir, jars[0]) : null;
}

function ensureJar() {
	const existingJar = findJarPath();
	if (existingJar) {
		return existingJar;
	}
	log(`Jar not found in ${libsDir}; building with Gradle...`);
	const result = isWindows
		? spawnSync(resolveSystemExecutable('cmd.exe'), ['/d', '/s', '/c', 'gradlew.bat bootJar'], { cwd: appDir, stdio: 'inherit' })
		: spawnSync('./gradlew', ['bootJar'], { cwd: appDir, stdio: 'inherit' });
	if (result.error) {
		throw result.error;
	}
	if (result.status !== 0) {
		throw new Error(`Gradle bootJar finished with exit code ${result.status}`);
	}
	const builtJar = findJarPath();
	if (!builtJar) {
		throw new Error(`Jar was not produced in ${libsDir}`);
	}
	return builtJar;
}

function startApp(jarPath) {
	const env = {
		...process.env,
		SERVER_PORT: port,
		APP_DATASOURCE_URL: `jdbc:h2:mem:browser-test-${process.pid};DB_CLOSE_DELAY=-1`,
		APP_DATASOURCE_USERNAME: 'sa',
		APP_DATASOURCE_PASSWORD: '',
		SPRING_JPA_HIBERNATE_DDL_AUTO: 'create-drop',
	};
	appProcess = spawn(resolveJavaExecutable(), ['-jar', jarPath], {
		cwd: appDir,
		env,
		detached: !isWindows,
		stdio: ['ignore', 'pipe', 'pipe'],
	});
	appProcess.on('error', (error) => {
		appStartError = error;
	});
	const appendLogs = (chunk) => {
		appLogs += chunk.toString();
		if (appLogs.length > 40_000) {
			appLogs = appLogs.slice(-40_000);
		}
		if (verbose) {
			process.stdout.write(chunk);
		}
	};
	appProcess.stdout.on('data', appendLogs);
	appProcess.stderr.on('data', appendLogs);
}

function appHasExited() {
	return appProcess?.exitCode !== null || appProcess?.signalCode !== null;
}

async function waitForApp(timeoutMs = 90_000) {
	const deadline = Date.now() + timeoutMs;
	while (Date.now() < deadline) {
		if (appStartError) {
			throw new Error(`Failed to start application: ${appStartError.message}`);
		}
		if (appHasExited()) {
			throw new Error(
				`Application exited before becoming ready (exit code ${appProcess.exitCode}, signal ${appProcess.signalCode})`,
			);
		}
		try {
			const response = await fetch(`${baseUrl}/`, { redirect: 'manual' });
			if (response.ok) {
				return;
			}
		} catch {
			// Server is still starting.
		}
		await new Promise((resolveDelay) => setTimeout(resolveDelay, 500));
	}
	throw new Error(`Application did not become ready at ${baseUrl} within ${timeoutMs} ms`);
}

function waitForExit(timeoutMs) {
	if (appHasExited()) {
		return Promise.resolve(true);
	}
	return new Promise((resolveExit) => {
		const timer = setTimeout(() => resolveExit(false), timeoutMs);
		appProcess.once('exit', () => {
			clearTimeout(timer);
			resolveExit(true);
		});
	});
}

async function stopApp() {
	if (appHasExited()) {
		return;
	}
	const pid = appProcess.pid;
	if (isWindows) {
		const result = spawnSync(resolveSystemExecutable('taskkill.exe'), ['/pid', String(pid), '/T', '/F'], { stdio: 'ignore' });
		if (result.error || result.status !== 0) {
			try {
				appProcess.kill();
			} catch {
				// Process already stopped.
			}
		}
		await waitForExit(5000);
	} else {
		try {
			process.kill(-pid, 'SIGTERM');
		} catch {
			appProcess.kill('SIGTERM');
		}
		const exited = await waitForExit(5000);
		if (!exited) {
			try {
				process.kill(-pid, 'SIGKILL');
			} catch {
				appProcess.kill('SIGKILL');
			}
			await waitForExit(2000);
		}
	}
}

function runPlaywright() {
	return new Promise((resolveRun, rejectRun) => {
		const child = spawn(process.execPath, [playwrightCli, 'test', '--config', 'playwright.config.mjs'], {
			cwd: appDir,
			env: {
				...process.env,
				BROWSER_TEST_BASE_URL: baseUrl,
			},
			stdio: 'inherit',
		});
		child.on('error', rejectRun);
		child.on('exit', (code, signal) => {
			if (code !== null) {
				resolveRun(code);
				return;
			}
			resolveRun(signal ? 1 : 0);
		});
	});
}

async function main() {
	const jarPath = ensureJar();
	if (!existsSync(playwrightCli)) {
		throw new Error('Playwright is not installed. Run `npm ci` in app/ first.');
	}
	startApp(jarPath);
	try {
		await waitForApp();
		log(`Application started at ${baseUrl}; running Playwright...`);
		return await runPlaywright();
	} catch (error) {
		console.error(`[browser-test] ${error.message}`);
		return 1;
	} finally {
		await stopApp();
	}
}

let exitCode = 1;
try {
	exitCode = await main();
} catch (error) {
	console.error(`[browser-test] ${error.message}`);
	exitCode = 1;
}
if (exitCode !== 0 && !verbose && appLogs.trim()) {
	console.error('[browser-test] Application logs (tail):');
	console.error(appLogs.slice(-8000));
}
process.exit(exitCode);
