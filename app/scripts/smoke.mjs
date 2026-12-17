import { spawn, spawnSync } from "node:child_process";
import { existsSync } from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const appDir = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const jarPath = path.join(appDir, "build", "libs", "app-0.0.1-SNAPSHOT.jar");
const port = process.env.SERVER_PORT || "8080";
const url = `http://localhost:${port}/`;

if (!existsSync(jarPath)) {
	console.error(`Smoke test: jar not found: ${jarPath}`);
	process.exit(1);
}

const child = spawn("java", ["-jar", jarPath], {
	cwd: appDir,
	env: {
		...process.env,
		SERVER_PORT: port,
		SPRING_DATASOURCE_URL: process.env.SPRING_DATASOURCE_URL || "jdbc:h2:mem:smoke;DB_CLOSE_DELAY=-1",
		SPRING_JPA_HIBERNATE_DDL_AUTO: process.env.SPRING_JPA_HIBERNATE_DDL_AUTO || "create-drop"
	},
	stdio: ["ignore", "pipe", "pipe"],
	detached: process.platform !== "win32"
});

let logs = "";
const append = (chunk) => {
	logs = (logs + chunk.toString()).slice(-4000);
};
child.stdout.on("data", append);
child.stderr.on("data", append);
child.on("error", (error) => {
	logs += `\n${error.message}`;
});

let stopping = false;
function stop() {
	if (stopping) {
		return;
	}
	stopping = true;
	if (process.platform === "win32") {
		spawnSync("taskkill", ["/PID", String(child.pid), "/T", "/F"], { stdio: "ignore" });
	} else {
		try {
			process.kill(-child.pid, "SIGTERM");
		} catch {
			// process already stopped
		}
	}
}

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

let passed = false;
try {
	const deadline = Date.now() + 60_000;
	while (Date.now() < deadline) {
		if (child.exitCode !== null) {
			throw new Error(`Application exited early with code ${child.exitCode}`);
		}
		try {
			const response = await fetch(url);
			if (response.ok) {
				console.log(`Smoke test passed: ${url} responded ${response.status}`);
				passed = true;
				break;
			}
		} catch {
			// application is still starting
		}
		await sleep(1000);
	}
	if (!passed) {
		throw new Error(`Application did not respond at ${url} within 60 seconds`);
	}
} catch (error) {
	console.error(`Smoke test failed: ${error.message}`);
	if (logs.trim()) {
		console.error(logs);
	}
	process.exitCode = 1;
} finally {
	stop();
	await sleep(500);
}
