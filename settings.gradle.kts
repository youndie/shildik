rootProject.name = "shildik"

pluginManagement {
    repositories {
        // First, and filtered: an error from any repository in front of it (Central answers GitHub
        // runners 429) fails the plugin lookup as "was not found", with no status code, though the
        // plugin is right here. See sborka's docs/migration.md.
        // Written out by hand, and it has to be: `pluginManagement` is evaluated before any settings
        // plugin is applied — including the sborka one, which is fetched through it.
        maven("https://reposilite.kotlin.website/snapshots") {
            name = "wip-snapshots"
            content {
                // One group, and it is the only one there can be. The portfolio's move to
                // `io.github.youndie` is finished: nothing this build resolves is under
                // `ru.workinprogress` any more, and a filter naming a group the server is never asked
                // about reads as a dependency that is still there.
                includeGroupByRegex("io\\.github\\.youndie.*")
            }
        }
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    // mavenCentral() and google() with their content filters, the shared `wip` catalog, and the
    // check that this repository's `.editorconfig` is the one the rest of them use.
    id("io.github.youndie.sborka.settings") version "0.5.0.142"
}

dependencyResolutionManagement {
    versionCatalogs {
        create("ktorLibs") {
            from("io.ktor:ktor-version-catalog:3.6.2")
        }
    }
}

include(":ktor-role-based-auth")
include(":crypto")
include(":shared-oidc")
include(":oidc-auth-core")
include(":oidc-auth-client")
include(":oidc-auth-server")

// The identity provider itself: the domain, its storage, the HTTP layer, the sign-in methods and
// the CLI. What is *not* here is a distribution: which sign-in methods an installation carries is
// its own decision, and assembling them is the consumer's `main()`.
include(":shared")
include(":core")
// The storage in three modules: what both databases share, and a module per driver. The split
// is forced by linking rather than chosen for tidiness — two of sqlx4k's drivers in one native
// binary define the same Rust symbols and fail at the linker.
include(":storage-sqlx4k-core")
include(":storage-sqlx4k")
// The second storage, and a module of its own for the same reason a sign-in method is: a build
// that does not depend on it cannot be pointed at SQLite by a setting, and the Postgres
// installations carry no second driver.
include(":storage-sqlx4k-sqlite")
include(":server")
include(":auth-password")
include(":auth-google")
include(":auth-magic-link")
include(":server-boot")
include(":cli")

// A distribution, and the only module here that is an application rather than a library: it exists
// so the repository can be run rather than only read.
include(":distribution")
// The same distribution on SQLite. A module of its own rather than a second binary in the one
// above: two executables in one module would share its dependencies, and both images would carry
// both database drivers.
include(":distribution-sqlite")
include(":acceptance-kmp-oidc")
