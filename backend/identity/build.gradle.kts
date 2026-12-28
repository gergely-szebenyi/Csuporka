plugins {
    id("csuporka.backend.spring.module")
    id("csuporka.backend.spring.jpa")
    `java-test-fixtures`
}

dependencies {
    testFixturesImplementation(projects.common)
}
