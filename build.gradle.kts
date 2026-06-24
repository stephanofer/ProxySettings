import org.jetbrains.gradle.ext.settings
import org.jetbrains.gradle.ext.taskTriggers

plugins {
    id("java-library")
    id("eclipse")
    id("maven-publish")
    alias(libs.plugins.idea.ext)
    alias(libs.plugins.shadow)
}

repositories {
    mavenLocal()
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.groupez.dev/releases")
}

dependencies {
    api(libs.adventure.api)
    api(libs.adventure.minimessage)
    api(libs.adventure.plain)

    compileOnly(libs.velocity.api)
    annotationProcessor(libs.velocity.api)

    implementation(libs.craftkit.database)
    implementation(libs.boosted.yaml)
    implementation(libs.caffeine)
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}



val templateSource = file("src/main/templates")
val templateDest = layout.buildDirectory.dir("generated/sources/templates")
val generateTemplates = tasks.register<Copy>("generateTemplates") {
    val props = mapOf("version" to project.version)
    inputs.properties(props)

    from(templateSource)
    into(templateDest)
    expand(props)
}

sourceSets.main.configure { java.srcDir(generateTemplates.map { it.outputs }) }

project.idea.project.settings.taskTriggers.afterSync(generateTemplates)
project.eclipse.synchronizationTasks(generateTemplates)

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = "proxysettings"
            artifact(tasks.named("jar"))
        }
    }
}

tasks {
    shadowJar {
        destinationDirectory.set(rootProject.layout.projectDirectory.dir("target"))
        archiveClassifier.set("")
        mergeServiceFiles()
        exclude("INFO_BIN", "INFO_SRC", "README")
        filesMatching("META-INF/services/**") {
            duplicatesStrategy = DuplicatesStrategy.INCLUDE
        }
        relocate("com.hera.craftkit", "com.stephanofer.proxysettings.libs.craftkit")
        relocate("dev.dejvokep.boostedyaml", "com.stephanofer.proxysettings.libs.boostedyaml")
        relocate("com.zaxxer", "com.stephanofer.proxysettings.libs.zaxxer")
        relocate("com.github.benmanes.caffeine", "com.stephanofer.proxysettings.libs.caffeine")
    }

    assemble {
        dependsOn(shadowJar)
    }
}
