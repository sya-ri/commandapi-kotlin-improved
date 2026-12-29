import groovy.lang.Closure
import org.gradle.api.attributes.java.TargetJvmVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlinter)
    alias(libs.plugins.git.version)
}

val gitVersion = extra["gitVersion"] as Closure<*>

group = "dev.s7a"
version = gitVersion.call().toString()

allprojects {
    repositories {
        mavenCentral()
        maven(url = "https://repo.papermc.io/repository/maven-public/")
    }
}

subprojects {
    apply(plugin = "kotlin")

    afterEvaluate {
        apply(
            plugin =
                libs.plugins.kotlinter
                    .get()
                    .pluginId,
        )
        apply(
            plugin =
                libs.plugins.git.version
                    .get()
                    .pluginId,
        )
    }

    java {
        toolchain.languageVersion.set(JavaLanguageVersion.of(25))
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Paper and Velocity supply their own APIs at runtime. Compile against their Java 25 variants.
    configurations.compileClasspath {
        attributes.attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 25)
    }

    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
}
