import java.util.zip.ZipFile

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    application
}

group = "com.sysdesign"
version = "1.0"

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

application {
    mainClass.set("com.sysdesign.server.ApplicationKt")
}

dependencies {
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.server.auth)
    implementation(libs.ktor.server.status.pages)
    implementation(libs.ktor.server.call.logging)
    implementation(libs.ktor.serialization.json)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.hikari)
    implementation(libs.postgresql)
    implementation(libs.flyway.core)
    implementation(libs.flyway.postgres)
    implementation(libs.logback)

    testImplementation(libs.junit)
    testImplementation(libs.ktor.server.test.host)
}

/**
 * Libraries like Flyway register plugins in META-INF/services files. Several jars ship the same
 * file name, so they must be concatenated (not overwritten) when building the single jar.
 */
val mergeServiceFiles by tasks.registering {
    val out = layout.buildDirectory.dir("merged-services")
    val runtime = configurations.runtimeClasspath
    inputs.files(runtime)
    outputs.dir(out)
    doLast {
        val target = out.get().asFile.resolve("META-INF/services")
        target.deleteRecursively()
        target.mkdirs()
        val merged = sortedMapOf<String, LinkedHashSet<String>>()
        runtime.get().filter { it.name.endsWith(".jar") }.forEach { jar ->
            ZipFile(jar).use { zip ->
                zip.entries().asSequence()
                    .filter { !it.isDirectory && it.name.startsWith("META-INF/services/") }
                    .forEach { entry ->
                        val lines = zip.getInputStream(entry).bufferedReader().readLines()
                            .map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }
                        merged.getOrPut(entry.name.removePrefix("META-INF/services/")) { linkedSetOf() }.addAll(lines)
                    }
            }
        }
        merged.forEach { (name, lines) -> target.resolve(name).writeText(lines.joinToString("\n", postfix = "\n")) }
    }
}

/** Single runnable jar: ./gradlew :server:fatJar → server/build/libs/sys-design-server.jar */
tasks.register<Jar>("fatJar") {
    group = "build"
    archiveFileName.set("sys-design-server.jar")
    manifest { attributes["Main-Class"] = application.mainClass.get() }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    dependsOn(mergeServiceFiles)
    from(mergeServiceFiles)
    from(sourceSets.main.get().output)
    dependsOn(configurations.runtimeClasspath)
    from({ configurations.runtimeClasspath.get().filter { it.name.endsWith(".jar") }.map { zipTree(it) } }) {
        exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA", "META-INF/services/**")
    }
}

tasks.named<JavaExec>("run") {
    // Loads variables from server/.env when running locally with ./gradlew :server:run
    val envFile = file(".env")
    if (envFile.exists()) {
        envFile.readLines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && it.contains("=") }
            .forEach { line ->
                val (k, v) = line.split("=", limit = 2)
                environment(k.trim(), v.trim().removeSurrounding("\""))
            }
    }
}
