plugins {
    id("csuporka.backend.spring.application")
    id("csuporka.backend.spring.jpa")
}

dependencies {
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.actuator)
    implementation(projects.identity)
}
