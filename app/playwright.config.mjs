import { defineConfig, devices } from '@playwright/test';

const baseURL = process.env.BROWSER_TEST_BASE_URL ?? 'http://127.0.0.1:18080';

export default defineConfig({
	testDir: './src/test/e2e',
	fullyParallel: false,
	workers: 1,
	retries: 0,
	timeout: 60_000,
	expect: {
		timeout: 10_000,
	},
	reporter: [['list']],
	outputDir: 'test-results',
	use: {
		baseURL,
		trace: 'retain-on-failure',
		screenshot: 'only-on-failure',
		video: 'off',
	},
	projects: [
		{
			name: 'chromium',
			use: { ...devices['Desktop Chrome'] },
		},
	],
});
