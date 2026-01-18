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

val flinkVersion = "1.20.0"
val awsConnectorVersion = "5.0.0-1.20"
val log4jVersion = "2.23.1"
val awsSdkVersion = "2.25.27"

dependencies {
    implementation(platform("com.amazonaws:aws-java-sdk-bom:1.12.677"))

    // Connectors
    implementation("org.apache.flink:flink-connector-aws-kinesis-streams:$awsConnectorVersion")
    implementation("org.apache.flink:flink-connector-dynamodb:5.0.0-1.20")
    implementation("software.amazon.awssdk:dynamodb:${awsSdkVersion}")

    // ESSENTIAL: Add standard Jackson to avoid using Flink's "shaded" version for your POJOs
    implementation("com.fasterxml.jackson.core:jackson-databind:2.17.1")
    implementation("com.fasterxml.jackson.core:jackson-annotations:2.17.1")

    // Logging
    implementation("org.apache.logging.log4j:log4j-slf4j-impl:$log4jVersion")
    implementation("org.apache.logging.log4j:log4j-api:$log4jVersion")
    implementation("org.apache.logging.log4j:log4j-core:$log4jVersion")

    implementation("com.amazonaws:aws-kinesisanalytics-runtime:1.2.0")

    // KEEPING IMPLEMENTATION so your project "just works" locally
    compileOnly("org.apache.flink:flink-streaming-java:$flinkVersion")
    compileOnly("org.apache.flink:flink-clients:$flinkVersion")
    compileOnly("org.apache.flink:flink-runtime-web:$flinkVersion")
    compileOnly("org.apache.flink:flink-json:$flinkVersion")
    compileOnly("org.apache.flink:flink-connector-base:$flinkVersion")

}

tasks.withType<ShadowJar> {
    archiveFileName.set("products-aggregator.jar")
    destinationDirectory.set(file(project.layout.projectDirectory.dir("../packages")))

    manifest {
        attributes["Main-Class"] = "br.com.didi.StreamJob"
    }

    relocate("com.fasterxml.jackson", "br.com.didi.shaded.jackson")

    mergeServiceFiles()
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
