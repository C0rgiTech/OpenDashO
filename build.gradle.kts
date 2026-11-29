plugins {
    java
    application
}

group = "io.github.c0rgitech"
version = "12.9.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
    withSourcesJar()
}

// ---------------------------------------------------------------------------
// Sources
//
// src/main/java        the reconstructed DashO tree (packages untouched)
// src/main/resources   assets lifted out of the original jar (xsd, docs, images)
// src/stubs/java       compile-only shims: com.apple.eawt (macOS hooks),
//                      annotation types, @Nullable shims.  They are never
//                      packaged; the real annotation classes ship in
//                      libs/dasho-annotations.jar.
// ---------------------------------------------------------------------------
val stubs: SourceSet by sourceSets.creating

dependencies {
    // The vendor distribution ships its runtime dependencies as loose jars.
    // They are vendored under libs/ so the build works completely offline.
    implementation(fileTree("libs") { include("*.jar") })

    compileOnly(stubs.output)
}

application {
    mainClass.set("com.preemptive.dasho.launcher.DashOPro")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-nowarn", "-proc:none"))
}

tasks.withType<Javadoc>().configureEach {
    isFailOnError = false
}

tasks.processResources {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.jar {
    archiveBaseName.set("OpenDashO")
    manifest {
        attributes(
            "Main-Class" to "com.preemptive.dasho.launcher.DashOPro",
            "Implementation-Title" to "DashO",
            "Implementation-Version" to project.version.toString(),
            "Implementation-Vendor" to "OpenDashO"
        )
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    exclude("META-INF/*.SF", "META-INF/*.RSA", "META-INF/*.DSA", "META-INF/*.EC")
}

/**
 * Standalone jar: classes + resources + every vendored dependency, so
 * `java -jar build/libs/OpenDashO-12.9.0-all.jar` just works.
 */
val fatJar by tasks.registering(Jar::class) {
    group = "build"
    description = "Assembles a self-contained runnable jar."
    archiveBaseName.set("OpenDashO")
    archiveClassifier.set("all")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    manifest.from(tasks.jar.get().manifest)
    from(sourceSets.main.get().output)
    from("libs") {
        include("shelflife-java.jar", "shelflife-android.jar", "bootstrap-runtime.jar", "DecryptLib.jar")
        into("META-INF/opendasho/runtime")
    }
    dependsOn(configurations.runtimeClasspath)
    from({
        configurations.runtimeClasspath.get()
            .filter { it.name.endsWith(".jar") }
            .map { zipTree(it) }
    })
    exclude("META-INF/*.SF", "META-INF/*.RSA", "META-INF/*.DSA", "META-INF/*.EC")
}

tasks.assemble {
    dependsOn(fatJar)
}
