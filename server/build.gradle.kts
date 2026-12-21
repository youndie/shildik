plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("io.github.youndie.sborka.kmp")
    id("io.github.youndie.sborka.lint")
    // Mutation testing (kaputt, through sborka): nothing is instrumented until `mutationTest` is
    // named; then the lines changed since origin/main are. First run: issue #104.
    id("io.github.youndie.sborka.mutation")
    id("io.github.youndie.sborka.parity")
    id("io.github.youndie.sborka.publish")
    id("org.jetbrains.kotlin.plugin.serialization")
}

// WHERE THE PLATFORM PROBE LOOKS. `localhost` is the name it resolves; the port is bound by the test
// itself, so the suite needs nothing running beside it. `PlatformTest` says which of the three
// targets this module probes is the one that actually ships.
parityProbe {
    host = "localhost"
    port = 0
}

kotlin {
    // The server is shared code. The JVM target exists so a distribution can package it; the
    // native ones so that the "it compiles in common" constraint keeps working — that constraint is
    // what pushes JVM specifics out to the edges of modules.
    jvm()
    macosArm64()
    linuxX64()

    sourceSets {
        commonTest.dependencies {
            // `kotlin-test` is not declared here any more: `io.github.youndie.sborka.kmp` puts it on
            // `commonTest`, version-managed by the Kotlin plugin. Declaring it here as well is the
            // SAME module with two different version constraints, and the metadata compilation then
            // resolves neither — `Unresolved reference 'Test'` on a dependency that is plainly listed.
            implementation(ktorLibs.server.testHost)
        }
        commonMain.dependencies {
            // `api`, not `implementation`: `ShildikServer.readiness` is a kore type on this module's
            // public surface, and `:server-boot` hands the same gate to kore's announce stage. A
            // consumer that cannot see the type cannot assemble its own shutdown.
            //
            // Both kore modules resolve from the portfolio's repository rather than Central — as do
            // shildik's own artefacts, so this adds no constraint a consumer did not already have.
            api(libs.kore.core)
            api(libs.kore.ktor)

            api(project(":core"))
            api(project(":shared"))
            api(project(":shared-oidc"))
            implementation(project(":crypto"))

            implementation(ktorLibs.server.core)
            implementation(ktorLibs.server.cio)
            implementation(ktorLibs.server.resources)
            implementation(ktorLibs.server.contentNegotiation)
            implementation(ktorLibs.serialization.kotlinx.json)
            implementation(ktorLibs.server.statusPages)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}
