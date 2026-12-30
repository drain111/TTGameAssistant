// Identity service (P0-3). First real Spring Boot service in the monorepo.
// Versions come from docs/versions.md; Spring Boot BOM manages the rest.

plugins {
    java
    id("org.springframework.boot")
}

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.1"))
    implementation(platform("org.springdoc:springdoc-openapi-bom:3.2.1"))

    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-api")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
