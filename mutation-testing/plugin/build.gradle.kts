plugins {
    `kotlin-dsl`
}

group = "com.prekogdevs.csuporka.mutation"

dependencies {
    compileOnly(libs.kotlin.gradle.plugin)

    testImplementation(libs.kotlin.test)
    testImplementation(project(":pitest-filters"))
    testImplementation(libs.pitest.entry)
}

gradlePlugin {
    plugins {
        register("contract") {
            id = "csuporka.mutation.contract"
            implementationClass = "com.prekogdevs.csuporka.mutation.ContractMutationPlugin"
        }
        register("mobile") {
            id = "csuporka.mutation.mobile"
            implementationClass = "com.prekogdevs.csuporka.mutation.MobileMutationPlugin"
        }
    }
}
