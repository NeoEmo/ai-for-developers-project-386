.PHONY: setup start-jar run test test-browser build-css contract-check check

ifeq ($(OS),Windows_NT)
    GRADLEW := gradlew.bat
    JAR := build\libs\app-0.0.1-SNAPSHOT.jar
else
    GRADLEW := ./gradlew
    JAR := build/libs/app-0.0.1-SNAPSHOT.jar
endif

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
	npm ci

contract-check: npm-deps
	npm run api:generate
	$(GRADLEW) openApiGenerate --rerun-tasks
	git diff --exit-code -- contracts/openapi sdk/java

build-css: npm-deps
	npm run build:css

check: setup contract-check build-css
	$(GRADLEW) spotlessCheck test jacocoTestReport jacocoTestCoverageVerification --rerun-tasks
	npm run test:browser
