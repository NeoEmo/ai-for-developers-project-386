.PHONY: setup start-jar run test test-browser build-css npm-deps contract-check check docker-check

ifeq ($(OS),Windows_NT)
    GRADLEW := gradlew.bat
else
    GRADLEW := ./gradlew
endif

JAR = $(firstword $(filter-out %-plain.jar,$(wildcard build/libs/app-*.jar)))

setup:
	$(GRADLEW) --no-daemon clean bootJar

start-jar: setup
	java -jar $(JAR)

run: build-css
	$(GRADLEW) bootRun

test:
	$(GRADLEW) test --rerun-tasks

test-browser: setup build-css
	npm run test:browser

npm-deps:
	npm ci --ignore-scripts

contract-check: npm-deps
	npm run api:generate
	$(GRADLEW) openApiGenerate --rerun-tasks
	git diff --exit-code -- contracts/openapi sdk/java
	@node -e "const {execFileSync}=require('node:child_process');const out=execFileSync('git',['ls-files','--others','--exclude-standard','--','contracts/openapi','sdk/java'],{encoding:'utf8'}).trim();if(out){console.error('Untracked generated files found under contracts/openapi or sdk/java:\n'+out);process.exit(1);}"

build-css: npm-deps
	npm run build:css

check: setup contract-check build-css
	$(GRADLEW) spotlessCheck test jacocoTestReport jacocoTestCoverageVerification --rerun-tasks
	npm run test:browser
	$(MAKE) docker-check

docker-check:
	node scripts/docker-check.mjs
