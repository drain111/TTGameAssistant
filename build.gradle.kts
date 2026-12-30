// Root build file — monorepo skeleton (P0-2).
// Versions pinned from docs/versions.md (P0-1, 2026-12-30).
// No subproject applies this until its task creates real code (P0-3 onward).

plugins {
    java
    id("org.springframework.boot") version "4.2.1" apply false
    id("io.spring.dependency-management") version "1.1.7" apply false
}

allprojects {
    group = "com.ttgameassistant"
    version = "0.1.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "java")

    java {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(25))
        }
    }

    dependencies {
        // JUnit 5 line managed by the Spring Boot BOM (see docs/versions.md U3).
        testImplementation(platform("org.junit:junit-bom:5.14.5"))
        // AssertJ is not managed by the JUnit BOM; pin the version explicitly.
        testImplementation("org.assertj:assertj-core:3.27.7")
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }
}
