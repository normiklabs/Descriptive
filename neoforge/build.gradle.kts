import org.gradle.api.tasks.javadoc.Javadoc
import org.gradle.jvm.tasks.Jar

plugins {
    id("net.neoforged.moddev")
}

base {
    archivesName.set("descriptive-neoforge")
}

neoForge {
    version = project.property("neoforge_version").toString()

    runs {
        create("client") {
            client()
        }
        create("server") {
            server()
            programArgument("--nogui")
        }
    }

    mods {
        create("descriptive") {
            sourceSet(sourceSets.main.get())
            sourceSet(project(":common").sourceSets.main.get())
        }
    }
}

dependencies {
    api(project(":common"))
    implementation("org.normik.echosync:echosync-api:${project.property("echosync_api_version")}")
}

tasks.withType<Javadoc>().configureEach {
    source(project(":common").sourceSets.main.get().allJava)
}

tasks.named<Jar>("sourcesJar") {
    from(project(":common").sourceSets.main.get().allSource)
}

tasks.processResources {
    from(project(":common").sourceSets.main.get().resources)
    val props = mapOf(
        "version" to project.version.toString(),
        "minecraft_version" to project.property("minecraft_version").toString(),
        "neoforge_version" to project.property("neoforge_version").toString()
    )
    inputs.properties(props)
    filesMatching("META-INF/neoforge.mods.toml") {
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
