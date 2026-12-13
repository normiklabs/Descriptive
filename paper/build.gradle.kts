import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("io.github.goooler.shadow")
    id("xyz.jpenilla.run-paper")
}

base {
    archivesName.set("descriptive-paper")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:${project.property("minecraft_version")}.build.+") {
        exclude(group = "org.apache.maven", module = "maven-resolver-provider")
        exclude(group = "org.codehaus.plexus", module = "plexus-utils")
    }
}

tasks.named<ShadowJar>("shadowJar") {
    archiveClassifier.set("")
}

tasks.named("build") {
    dependsOn(tasks.named("shadowJar"))
}

tasks.runServer {
    minecraftVersion(project.property("minecraft_version").toString())
}

tasks.processResources {
    val props = mapOf("version" to project.version.toString())
    inputs.properties(props)
    filteringCharset = "UTF-8"
    filesMatching("plugin.yml") {
        expand(props)
    }
}
