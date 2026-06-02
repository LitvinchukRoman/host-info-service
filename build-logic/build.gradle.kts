plugins {
    `java-gradle-plugin`
}

group = "com.litvinchuk.gradle"
version = "1.0.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

gradlePlugin {
    plugins {
        create("buildMetadata") {
            id = "com.litvinchuk.build-metadata"
            implementationClass = "com.litvinchuk.gradle.buildmetadata.BuildMetadataPlugin"
            displayName = "Build Metadata Plugin"
            description = "Generates and prints build metadata (version, git commit, build time)."
        }
    }
}
