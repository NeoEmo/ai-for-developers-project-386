.PHONY: setup start-jar run test build-css check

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

run:
	$(GRADLEW) bootRun

test:
	$(GRADLEW) test --rerun-tasks

build-css:
	npm ci
	npm run build:css

check: setup
	$(GRADLEW) spotlessCheck test jacocoTestReport jacocoTestCoverageVerification --rerun-tasks
	$(MAKE) build-css
	node scripts/smoke.mjs
