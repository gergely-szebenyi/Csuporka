plugins {
    id("csuporka.backend.spring.module")
    id("csuporka.backend.spring.jpa")
    `java-test-fixtures`
}

dependencies {
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.security.oauth2.resource.server)

    testFixturesImplementation(projects.common)
    testFixturesImplementation(libs.spring.boot.starter.security.oauth2.resource.server)
}
