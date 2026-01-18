import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    java
    id("com.gradleup.shadow") version "9.3.0"
    id("io.freefair.lombok") version "8.14.1"
}

group = "br.com.didi"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.amazonaws:aws-lambda-java-core:1.2.2")
    implementation("com.amazonaws:aws-lambda-java-events:3.11.0")
    implementation("software.amazon.awssdk:dynamodb-enhanced:2.25.27")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.18.2")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.18.2")
}

tasks.withType<ShadowJar> {
    archiveFileName.set("products-sold-presenter.jar")
    destinationDirectory.set(file(project.layout.projectDirectory.dir("../packages")))
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    manifest {
        attributes["Main-Class"] = "br.com.didi.Handler"
    }

    relocate("com.fasterxml.jackson", "br.com.didi.shaded.jackson")

    mergeServiceFiles()
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
