plugins {
    id("csuporka.backend.spring.module")
    `java-test-fixtures`
}

dependencies {
    api("com.prekogdevs.csuporka:contract")

    testFixturesApi(libs.spring.boot.testcontainers)
    testFixturesApi(libs.testcontainers.postgresql)
}
