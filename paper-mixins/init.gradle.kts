gradle.afterProject {
    if (path.equals(":paper-server", ignoreCase = true)) {
        apply(from = file(providers.gradleProperty("paperMixins").get()).resolve("server.gradle.kts"))
    }
}
