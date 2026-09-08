plugins {
    java
    id("io.quarkus")
    id("org.openapi.generator") version "7.17.0"
    id("com.diffplug.spotless") version "8.1.0"
    id("checkstyle")
    id("pmd")
    id("com.github.node-gradle.node") version "7.1.0"
}

repositories {
    mavenCentral()
    mavenLocal()
}

val quarkusPlatformGroupId: String by project
val quarkusPlatformArtifactId: String by project
val quarkusPlatformVersion: String by project
val mapStructVersion: String by project
val nettyResolverDnsNativeMacosVersion: String by project

dependencies {
    annotationProcessor("org.mapstruct:mapstruct-processor:$mapStructVersion")
    implementation(enforcedPlatform("${quarkusPlatformGroupId}:${quarkusPlatformArtifactId}:${quarkusPlatformVersion}"))
    implementation("io.quarkus:quarkus-arc")
    implementation("io.quarkus:quarkus-cache")
    implementation("io.quarkus:quarkus-config-yaml")
    implementation("io.quarkus:quarkus-container-image-podman")
    implementation("io.quarkus:quarkus-flyway")
    implementation("io.quarkus:quarkus-hibernate-orm-panache")
    implementation("io.quarkus:quarkus-info")
    implementation("io.quarkus:quarkus-jdbc-postgresql")
    implementation("io.quarkus:quarkus-keycloak-admin-resteasy-client")
    implementation("io.quarkus:quarkus-keycloak-authorization")
    implementation("io.quarkus:quarkus-kubernetes")
    implementation("io.quarkus:quarkus-oidc")
    implementation("io.quarkus:quarkus-smallrye-health")
    implementation("io.quarkus:quarkus-smallrye-openapi")
    implementation("io.quarkus:quarkus-resteasy")
    implementation("org.mapstruct:mapstruct:$mapStructVersion")
    runtimeOnly("io.netty:netty-resolver-dns-native-macos:${nettyResolverDnsNativeMacosVersion}:osx-aarch_64")
    testAnnotationProcessor("org.mapstruct:mapstruct-processor:$mapStructVersion")
    testImplementation("io.quarkus:quarkus-jacoco")
    testImplementation("io.quarkus:quarkus-junit5")
    testImplementation("io.quarkus:quarkus-test-keycloak-server")
    testImplementation("io.rest-assured:rest-assured")
}

group = "com.demo.backend"
version = "1.1.0"
description = "Backend for blue collar"

java {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

tasks.withType<Test> {
    systemProperty("java.util.logging.manager", "org.jboss.logmanager.LogManager")
    jvmArgs("--add-opens", "java.base/java.lang=ALL-UNNAMED", "--enable-native-access=ALL-UNNAMED")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}

spotless { // pre-commit
    java {
        target("src/**/*.java")
        targetExclude("**/build/**")
        googleJavaFormat("1.33.0")
        trimTrailingWhitespace()
        endWithNewline()
        removeUnusedImports()
    }
}

checkstyle { // pre-commit
    toolVersion = "12.1.2"
    configFile = file("config/checkstyle/checkstyle.xml")
    configProperties = mapOf(
        "org.checkstyle.google.suppressionfilter.config" to
                file("config/checkstyle/checkstyle-suppressions.xml").absolutePath
    )
}


pmd { // pre-commit
    toolVersion = "6.55.0"
}

var basePackage = "com.demo.backend"
openApiGenerate {
    generatorName.set("jaxrs-spec")
    library.set("quarkus")
    inputSpec.set("${project.rootDir}/openapi/openapi.yml")
    outputDir.set("${layout.buildDirectory.asFile.get()}/src-gen/")
    apiPackage.set("${basePackage}.api")
    modelPackage.set("${basePackage}.model")
    additionalProperties.set(
        mapOf(
            "apiSuffix" to "Resource",
            "dateLibrary" to "java8",
            "enumPropertyNaming" to "original",
            "interfaceOnly" to true,
            "openApiNullable" to false,
            "returnResponse" to true,
            "sourceFolder" to "java",
            "useBeanValidation" to false,
            "useJakartaEe" to true,
            "useSwaggerAnnotations" to false,
            "useTags" to true,
        )
    )
}
sourceSets {
    main {
        java {
            srcDir("${layout.buildDirectory.asFile.get()}/src-gen/java")
        }
    }
}
node {
    version.set("24.12.0")
    pnpmVersion.set("11.9.0")
    download.set(true)
}
val openApiInput = "${projectDir}/openapi/openapi.yml"
val openApiBundled = "${layout.buildDirectory.asFile.get()}/openapi-bundled/openapi.yml"
tasks.pnpmInstall {
    inputs.file("${projectDir}/package.json")
}
tasks.register<com.github.gradle.node.pnpm.task.PnpmTask>("redoclyLint") {
    group = "openapi tools"
    description = "Lint OpenAPI spec with Redocly"

    dependsOn(tasks.pnpmInstall)

    args.set(
        listOf(
            "run",
            "redocly",
            "lint",
            openApiInput
        )
    )

    inputs.file(openApiInput)
}
tasks.register<com.github.gradle.node.pnpm.task.PnpmTask>("redoclyBundle") {
    group = "openapi tools"
    description = "Bundle OpenAPI spec with Redocly"

    dependsOn(tasks.pnpmInstall, "redoclyLint")

    args.set(
        listOf(
            "exec", "--",
            "redocly",
            "bundle",
            openApiInput,
            "--output",
            openApiBundled,
            "--ext",
            "yml"
        )
    )

    inputs.file(openApiInput)
    outputs.file(openApiBundled)
}
tasks.register<Copy>("copyBundledOpenApiToResources") {
    group = "openapi tools"
    dependsOn("redoclyBundle")
    from(openApiBundled)
    into("${layout.buildDirectory.get()}/resources/main/META-INF")
}
tasks.named<JavaCompile>("compileJava") {
    dependsOn(tasks.named("openApiGenerate"), tasks.named("copyBundledOpenApiToResources"))
}
tasks.named("processResources") {
    dependsOn("copyBundledOpenApiToResources")
}
