plugins {
    id("csuporka.backend.spring.application")
    id("csuporka.backend.spring.jpa")
}

dependencies {
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.security.oauth2.resource.server)
    implementation(libs.springdoc.openapi.starter.webmvc.api)
    implementation(libs.spring.boot.starter.actuator)
    implementation(projects.identity)
    implementation(projects.recipes)

    testImplementation(testFixtures(projects.identity))
}
