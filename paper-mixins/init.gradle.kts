gradle.afterProject {
    if (path == ":paper-server") {
        apply(from = file(providers.gradleProperty("paperMixins").get()).resolve("server.gradle.kts"))
    }
}
