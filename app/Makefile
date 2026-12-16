.PHONY: setup setup-win start-jar start-jar-win run run-win test test-win build-css

ifeq ($(OS),Windows_NT)
    GRADLEW := gradlew.bat
    JAR := build\libs\app-0.0.1-SNAPSHOT.jar
else
    GRADLEW := ./gradlew
    JAR := build/libs/app-0.0.1-SNAPSHOT.jar
endif

setup:
	$(GRADLEW) --no-daemon clean bootJar

setup-win: setup

start-jar: setup
	java -jar $(JAR)

start-jar-win: start-jar

run:
	$(GRADLEW) bootRun

run-win: run

test:
	$(GRADLEW) test --rerun-tasks

test-win: test

build-css:
	npm ci
	npm run build:css
