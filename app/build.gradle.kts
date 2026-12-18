plugins {
    java
    id("org.springframework.boot") version "4.1.3"
    id("io.spring.dependency-management") version "1.1.7"
    id("gg.jte.gradle") version "3.2.5"
    id("org.openapi.generator") version "7.28.0"
    id("com.diffplug.spotless") version "8.12.0"
    jacoco
}

group = "hexlet.code"
version = "0.0.1-SNAPSHOT" // x-release-please-version
description = "app"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("gg.jte:jte-spring-boot-starter-4:3.2.5")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-security")
    runtimeOnly("com.h2database:h2")

    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.security:spring-security-test")
    testImplementation("com.squareup.okhttp3:okhttp:5.5.1")
    testImplementation("com.squareup.okhttp3:logging-interceptor:5.5.1")
    testImplementation("com.google.code.gson:gson:2.11.0")
    testImplementation("io.gsonfire:gson-fire:1.9.0")
    testImplementation("jakarta.annotation:jakarta.annotation-api")
    testCompileOnly("org.projectlombok:lombok")
    testAnnotationProcessor("org.projectlombok:lombok")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

jte {
    generate()
    binaryStaticContent = true
}

openApiGenerate {
    generatorName.set("java")
    library.set("okhttp-gson")
    inputSpec.set("$projectDir/contracts/openapi/openapi.yaml")
    outputDir.set("$projectDir/sdk/java")
    apiPackage.set("hexlet.code.app.sdk.api")
    modelPackage.set("hexlet.code.app.sdk.model")
    invokerPackage.set("hexlet.code.app.sdk.invoker")
    configOptions.set(
        mapOf(
            "useJakartaEe" to "true",
            "dateLibrary" to "java8",
            "openApiNullable" to "false",
            "hideGenerationTimestamp" to "true",
            "generateApiTests" to "false",
            "generateModelTests" to "false",
            "generateApiDocumentation" to "false",
            "generateModelDocumentation" to "false"
        )
    )
    globalProperties.set(
        mapOf(
            "apiDocs" to "false",
            "modelDocs" to "false",
            "apiTests" to "false",
            "modelTests" to "false"
        )
    )
}

tasks.named("openApiGenerate") {
    doLast {
        val sdkDir = file("sdk/java")
        listOf(
            ".github",
            ".openapi-generator",
            ".openapi-generator-ignore",
            ".gitignore",
            ".travis.yml",
            "api",
            "gradle",
            "build.gradle",
            "build.sbt",
            "git_push.sh",
            "gradle.properties",
            "gradlew",
            "gradlew.bat",
            "pom.xml",
            "README.md",
            "settings.gradle",
            "src/main/AndroidManifest.xml"
        ).forEach { sdkDir.resolve(it).deleteRecursively() }
    }
}

sourceSets {
    test {
        java.srcDir("sdk/java/src/main/java")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

/**
 * Spotless Configuration
 * My personal Spotless config
 */
spotless {
    java {
        target("src/main/java/**/*.java", "src/test/java/**/*.java")

        // Use the default importOrder configuration
        importOrder()


        leadingSpacesToTabs()
        removeUnusedImports()

        // or forbidWildcardImports(), see below
        expandWildcardImports()

        forbidModuleImports()
        shortenFullyQualifiedTypes() // replaces fully-qualified type names with simple names + imports
        replaceStaticImports() // replaces static imports with qualified references + imports, see below

        // Cleanthat will refactor your code, but it may break your style: apply it before your formatter
        cleanthat()     // has its own section below

        princeOfSpace()
            .indentStyle("TABS")
            .indentSize(1)
            .lineLength(105)
            .wrapStyle("BALANCED")
            .closingParenOnNewLine(true)
            .trailingCommas(true)
            .javaLanguageLevel(25)

        tableTestFormatter() // has its own section below

        formatAnnotations()  // fixes formatting of type annotations, see below
    }
}

val jacocoExcludes = listOf("gg/jte/generated/**")

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    classDirectories.setFrom(
        sourceSets.main.get().output.asFileTree.matching { exclude(jacocoExcludes) }
    )
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}

tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.test)
    classDirectories.setFrom(
        sourceSets.main.get().output.asFileTree.matching { exclude(jacocoExcludes) }
    )
    violationRules {
        rule {
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}

tasks.check {
    dependsOn(tasks.jacocoTestCoverageVerification)
}
