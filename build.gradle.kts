plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.graalvm.buildtools.native") version "1.1.18"
    id("org.openapi.generator") version "7.28.0"
}

group = "org.bazar"
version = "1.0.0"
description = "bazar-notification"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

val mapstructVersion = "1.6.3"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-data-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.springframework.boot:spring-boot-starter-kafka")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.flywaydb:flyway-database-postgresql")
    implementation("org.mapstruct:mapstruct:$mapstructVersion")
    implementation("com.zerodeplibs:zerodep-web-push-java:2.1.5")
    compileOnly("org.projectlombok:lombok")
    runtimeOnly("org.postgresql:postgresql")
    annotationProcessor("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok-mapstruct-binding:0.2.0")
    annotationProcessor("org.mapstruct:mapstruct-processor:$mapstructVersion")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jdbc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-flyway-test")
    testImplementation("org.springframework.boot:spring-boot-starter-kafka-test")
    testImplementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server-test")
    testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testImplementation("org.testcontainers:testcontainers-kafka")
    testImplementation("org.awaitility:awaitility")
    testImplementation("com.tngtech.archunit:archunit-junit5:1.4.1")
    testCompileOnly("org.projectlombok:lombok")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testAnnotationProcessor("org.projectlombok:lombok")
}

// The spec is the source of truth for the REST API: controllers implement the generated interfaces and use the
// generated DTOs, so a change to the spec that the code does not follow fails compilation.
val openApiSpec = layout.projectDirectory.file("src/main/resources/openapi/bazar-notification-openapi.yaml")
val openApiOutput = layout.buildDirectory.dir("generated/openapi")

openApiGenerate {
    generatorName = "spring"
    inputSpec = openApiSpec
    outputDir = openApiOutput
    apiPackage = "org.bazar.notification.adapter.inbound.rest.api"
    modelPackage = "org.bazar.notification.adapter.inbound.rest.dto"
    cleanupOutput = true
    globalProperties = mapOf(
        "apis" to "",
        "models" to "",
        "supportingFiles" to "false",
        "apiDocs" to "false",
        "apiTests" to "false",
        "modelDocs" to "false",
        "modelTests" to "false",
    )
    typeMappings = mapOf("DateTime" to "java.time.Instant")
    configOptions = mapOf(
        "useSpringBoot4" to "true",
        "useJackson3" to "true",
        "interfaceOnly" to "true",
        "skipDefaultInterface" to "true",
        "useTags" to "true",
        "useBeanValidation" to "true",
        "useResponseEntity" to "false",
        "openApiNullable" to "false",
        "documentationProvider" to "none",
        "annotationLibrary" to "none",
        "dateLibrary" to "java8",
        "hideGenerationTimestamp" to "true",
        "sourceFolder" to "",
    )
}

sourceSets {
    main {
        java.srcDir(openApiOutput)
    }
}

tasks.named<JavaCompile>("compileJava") {
    dependsOn(tasks.openApiGenerate)
    options.compilerArgs.addAll(listOf(
        "-Amapstruct.defaultComponentModel=spring",
        "-Amapstruct.defaultInjectionStrategy=constructor",
        "-Amapstruct.unmappedTargetPolicy=ERROR",
    ))
}

// AOT decides at build time which beans exist, so Boot's JWT decoder (created only when an issuer is set) needs an
// issuer here; the real one comes from KEYCLOAK_ISSUER_URI at runtime.
tasks.named<org.springframework.boot.gradle.tasks.aot.ProcessAot>("processAot") {
    args("--spring.security.oauth2.resourceserver.jwt.issuer-uri=http://aot-build-placeholder/realms/bazar")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

graalvmNative {
    binaries {
        named("main") {
            imageName = "bazar-notification"
            buildArgs.add("--static-nolibc")
        }
    }
}
