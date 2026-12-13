import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.javadoc.Javadoc
import org.gradle.api.tasks.testing.Test
import org.gradle.external.javadoc.StandardJavadocDocletOptions
import org.gradle.jvm.tasks.Jar
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.language.jvm.tasks.ProcessResources

plugins {
    id("net.fabricmc.fabric-loom") apply false
    id("net.neoforged.moddev") apply false
    id("io.github.goooler.shadow") apply false
    id("xyz.jpenilla.run-paper") apply false
}

val javaVersionProp = property("java_version").toString().toInt()
val groupProp = property("group").toString()
val versionProp = property("version").toString()

allprojects {
    afterEvaluate {
        if (tasks.findByName("ideaSyncTask") == null) {
            tasks.register("ideaSyncTask") {
                group = "ide"
                description = "No-op IDE sync fallback task."
            }
        }
        if (tasks.findByName("neoForgeIdeSync") == null) {
            tasks.register("neoForgeIdeSync") {
                group = "ide"
                description = "No-op NeoForge IDE sync fallback task."
            }
        }
    }
}

subprojects {
    pluginManager.apply("java-library")
    pluginManager.apply("maven-publish")

    group = groupProp
    version = versionProp
    description = rootProject.property("pom_description").toString()

    repositories {
        mavenLocal()
        mavenCentral()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases/")
        maven("https://repo.papermc.io/repository/maven-public/")
    }

    configurations.all {
        resolutionStrategy {
            force(
                "org.apache.commons:commons-lang3:3.20.0",
                "org.codehaus.plexus:plexus-utils:4.0.3",
                "org.ow2.asm:asm:9.11.1",
                "org.ow2.asm:asm-analysis:9.11.1",
                "org.ow2.asm:asm-commons:9.11.1",
                "org.ow2.asm:asm-tree:9.11.1",
                "org.ow2.asm:asm-util:9.11.1",
                "at.yawk.lz4:lz4-java:1.12.1",
                "io.netty:netty-buffer:4.2.19.Final",
                "io.netty:netty-codec:4.2.19.Final",
                "io.netty:netty-codec-base:4.2.19.Final",
                "io.netty:netty-codec-compression:4.2.19.Final",
                "io.netty:netty-codec-dns:4.2.19.Final",
                "io.netty:netty-codec-haproxy:4.2.19.Final",
                "io.netty:netty-codec-http:4.2.19.Final",
                "io.netty:netty-codec-socks:4.2.19.Final",
                "io.netty:netty-common:4.2.19.Final",
                "io.netty:netty-handler:4.2.19.Final",
                "io.netty:netty-handler-proxy:4.2.19.Final",
                "io.netty:netty-resolver:4.2.19.Final",
                "io.netty:netty-resolver-dns:4.2.19.Final",
                "io.netty:netty-resolver-dns-classes-macos:4.2.19.Final",
                "io.netty:netty-resolver-dns-native-macos:4.2.19.Final",
                "io.netty:netty-transport:4.2.19.Final",
                "io.netty:netty-transport-classes-epoll:4.2.19.Final",
                "io.netty:netty-transport-classes-kqueue:4.2.19.Final",
                "io.netty:netty-transport-native-epoll:4.2.19.Final",
                "io.netty:netty-transport-native-kqueue:4.2.19.Final",
                "io.netty:netty-transport-native-unix-common:4.2.19.Final",
                "org.apache.logging.log4j:log4j-api:2.26.1",
                "org.apache.logging.log4j:log4j-core:2.26.1",
                "org.apache.logging.log4j:log4j-iostreams:2.26.1",
                "org.apache.logging.log4j:log4j-slf4j2-impl:2.26.1",
                "org.jline:jline-reader:3.30.17",
                "org.jline:jline-terminal:3.30.17"
            )
        }
    }

    extensions.configure<JavaPluginExtension> {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(javaVersionProp))
        }
        withSourcesJar()
        withJavadocJar()
    }

    tasks.withType<JavaCompile>().configureEach {
        options.release.set(javaVersionProp)
        options.encoding = "UTF-8"
    }

    tasks.withType<Javadoc>().configureEach {
        (options as StandardJavadocDocletOptions).addStringOption("Xdoclint:none", "-quiet")
    }

    tasks.withType<ProcessResources>().configureEach {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }

    tasks.withType<Jar>().configureEach {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        from(rootProject.file("LICENSE")) {
            into("META-INF")
        }
        from(rootProject.file("AUTHORS")) {
            into("META-INF")
        }
        from(rootProject.file("NOTICE")) {
            into("META-INF")
        }
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }

    afterEvaluate {
        val archiveBase = project.extensions.getByType<BasePluginExtension>().archivesName.get()
        val publishingExt = project.extensions.getByType<PublishingExtension>()

        publishingExt.apply {
            publications {
                create<MavenPublication>("mavenJava") {
                    from(components["java"])
                    groupId = project.group.toString()
                    artifactId = archiveBase
                    version = project.version.toString()
                }
            }
        }
    }
}
