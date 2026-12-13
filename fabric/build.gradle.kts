import org.gradle.api.tasks.javadoc.Javadoc
import org.gradle.jvm.tasks.Jar

plugins {
    id("net.fabricmc.fabric-loom")
}

base {
    archivesName.set("descriptive-fabric")
}

sourceSets {
    main {
        resources.srcDir(project(":common").file("src/main/resources"))
    }
}

loom {
    runs {
        named("client") {
            client()
            configName = "Fabric Client"
            ideConfigGenerated(true)
            runDir("run")
        }
        named("server") {
            server()
            configName = "Fabric Server"
            ideConfigGenerated(true)
            runDir("run")
        }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${project.property("minecraft_version")}")
    implementation("net.fabricmc:fabric-loader:${project.property("fabric_loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${project.property("fabric_api_version")}")
    api(project(":common"))
    implementation("org.normik.echosync:echosync-api:${project.property("echosync_api_version")}")
    include("org.normik.echosync:echosync-api:${project.property("echosync_api_version")}")
}

tasks.withType<Javadoc>().configureEach {
    source(project(":common").sourceSets.main.get().allJava)
}

tasks.named<Jar>("sourcesJar") {
    from(project(":common").sourceSets.main.get().allSource)
}

tasks.processResources {
    val props = mapOf(
        "version" to project.version.toString(),
        "minecraft_version" to project.property("minecraft_version").toString(),
        "fabric_loader_version" to project.property("fabric_loader_version").toString(),
        "java_version" to project.property("java_version").toString()
    )
    inputs.properties(props)
    filesMatching("fabric.mod.json") {
        expand(props)
    }
}

tasks.named<Jar>("jar") {
    from(project(":common").sourceSets.main.get().output)
    from({
        configurations.getByName("runtimeClasspath")
            .filter { it.name.startsWith("echosync-api") }
            .map { zipTree(it) }
    })
}
