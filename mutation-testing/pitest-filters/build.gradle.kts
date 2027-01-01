plugins {
    `java-library`
}

group = "com.prekogdevs.csuporka.mutation"

tasks.withType<JavaCompile>().configureEach {
    options.release = 17
}

dependencies {
    compileOnly(libs.pitest.entry)
    implementation(libs.kotlin.metadata.jvm)
}
