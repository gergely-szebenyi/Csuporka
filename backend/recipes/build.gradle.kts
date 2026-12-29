plugins {
    id("csuporka.backend.spring.module")
    id("csuporka.backend.spring.jpa")
}

dependencies {
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.security)
}
