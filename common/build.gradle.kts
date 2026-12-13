plugins {
    id("net.fabricmc.fabric-loom")
}

base {
    archivesName.set("descriptive-common")
}

dependencies {
    minecraft("com.mojang:minecraft:${project.property("minecraft_version")}")
    compileOnly("net.fabricmc:fabric-loader:${project.property("fabric_loader_version")}")
    api("org.normik.echosync:echosync-api:${project.property("echosync_api_version")}")

    testImplementation(platform("org.junit:junit-bom:5.12.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
