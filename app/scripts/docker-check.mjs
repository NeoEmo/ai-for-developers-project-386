import { spawnSync } from 'node:child_process';
import { existsSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const appDir = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const repoRoot = resolve(appDir, '..');
const isWindows = process.platform === 'win32';
const image = process.env.DOCKER_CHECK_IMAGE ?? 'calendar-booking-app:check';
const port = process.env.DOCKER_CHECK_PORT ?? '18081';
const containerName = `calendar-booking-check-${process.pid}`;
const baseUrl = `http://127.0.0.1:${port}`;

function resolveDockerExecutable() {
	if (process.env.DOCKER_BIN && existsSync(process.env.DOCKER_BIN)) {
		return process.env.DOCKER_BIN;
	}
	const candidates = isWindows
		? [
				join(process.env.ProgramFiles ?? 'C:\\Program Files', 'Docker', 'Docker', 'resources', 'bin', 'docker.exe'),
				join(process.env.SystemRoot ?? 'C:\\Windows', 'System32', 'docker.exe'),
			]
		: ['/usr/bin/docker', '/usr/local/bin/docker', '/opt/homebrew/bin/docker'];
	const found = candidates.find((candidate) => existsSync(candidate));
	if (!found) {
		throw new Error('Docker executable not found. Install Docker or set DOCKER_BIN.');
	}
	return found;
}

function runDocker(docker, args, options = {}) {
	const result = spawnSync(docker, args, { cwd: repoRoot, encoding: 'utf8', ...options });
	if (result.error) {
		throw result.error;
	}
	if (result.status !== 0) {
		const detail = [result.stdout, result.stderr].filter(Boolean).join('\n').trim();
		throw new Error(
			`docker ${args.join(' ')} failed with exit code ${result.status}${detail ? `:\n${detail}` : ''}`,
		);
	}
	return result;
}

async function waitForApp() {
	const deadline = Date.now() + 90_000;
	let lastError = 'no response';
	while (Date.now() < deadline) {
		try {
			const pageResponse = await fetch(`${baseUrl}/`, { redirect: 'manual' });
			if (!pageResponse.ok) {
				lastError = `HTTP ${pageResponse.status} on /`;
			} else {
				const html = await pageResponse.text();
				if (!html.includes('Calendar')) {
					throw new Error('unexpected HTML body from /');
				}
				const apiResponse = await fetch(`${baseUrl}/api/event-types`);
				if (!apiResponse.ok) {
					throw new Error(`/api/event-types returned HTTP ${apiResponse.status}`);
				}
				const body = await apiResponse.json();
				if (!Array.isArray(body)) {
					throw new Error('/api/event-types did not return an array');
				}
				return;
			}
		} catch (error) {
			lastError = error instanceof Error ? error.message : String(error);
		}
		await new Promise((resolveDelay) => setTimeout(resolveDelay, 1000));
	}
	throw new Error(`Application did not become ready at ${baseUrl}: ${lastError}`);
}

async function main() {
	const docker = resolveDockerExecutable();
	console.log(`[docker-check] Building image ${image}...`);
	runDocker(docker, ['build', '--tag', image, '--file', join(repoRoot, 'Dockerfile'), repoRoot], {
		stdio: 'inherit',
	});

	let containerStarted = false;
	try {
		console.log(`[docker-check] Starting container with PORT=${port}...`);
		runDocker(
			docker,
			['run', '--rm', '-d', '--name', containerName, '-e', `PORT=${port}`, '-p', `${port}:${port}`, image],
			{ stdio: ['ignore', 'pipe', 'pipe'] },
		);
		containerStarted = true;
		await waitForApp();
		console.log(`[docker-check] Container is ready at ${baseUrl}`);
	} finally {
		if (containerStarted) {
			spawnSync(docker, ['rm', '-f', containerName], { cwd: repoRoot, stdio: 'ignore' });
		}
	}
}

try {
	await main();
} catch (error) {
	console.error(`[docker-check] ${error instanceof Error ? error.message : String(error)}`);
	process.exitCode = 1;
}
