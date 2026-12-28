plugins {
    id("csuporka.backend.spring.module")
    `java-test-fixtures`
}

dependencies {
    api("com.prekogdevs.csuporka:contract")
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.security.oauth2.resource.server)
    implementation(libs.springdoc.openapi.starter.webmvc.api)

    testFixturesApi(libs.spring.boot.testcontainers)
    testFixturesApi(libs.testcontainers.postgresql)
    testFixturesImplementation(libs.spring.boot.starter.webmvc)
}
