import java.util.Locale

plugins {
    `java-library`
    `maven-publish`
}

java {
    withSourcesJar()
    withJavadocJar()
}

val adventureVersion = "4.9.3"
val apiAndDocs: Configuration by configurations.creating {
    attributes {
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.DOCUMENTATION))
        attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL))
        attribute(DocsType.DOCS_TYPE_ATTRIBUTE, objects.named(DocsType.SOURCES))
        attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
    }
}
configurations.api {
    extendsFrom(apiAndDocs)
}

dependencies {
    // api dependencies are listed transitively to API consumers
    api("commons-lang:commons-lang:2.6")
    api("com.google.guava:guava:21.0")
    api("com.google.code.gson:gson:2.8.8") // Paper - bump
    api("net.md-5:bungeecord-chat:1.16-R0.4")
    api("org.yaml:snakeyaml:1.28")
    api("com.googlecode.json-simple:json-simple:1.1.1") // Paper
    api("it.unimi.dsi:fastutil:8.2.2")
    apiAndDocs(platform("net.kyori:adventure-bom:$adventureVersion"))
    apiAndDocs("net.kyori:adventure-api")
    apiAndDocs("net.kyori:adventure-text-serializer-gson")
    apiAndDocs("net.kyori:adventure-text-serializer-legacy")
    apiAndDocs("net.kyori:adventure-text-serializer-plain")
    api("org.apache.logging.log4j:log4j-api:2.14.1") // Paper
    api("org.slf4j:slf4j-api:1.7.30") // Paper

    implementation("org.ow2.asm:asm:9.1")
    implementation("org.ow2.asm:asm-commons:9.1")

    compileOnly("org.apache.maven:maven-resolver-provider:3.8.1")
    compileOnly("org.apache.maven.resolver:maven-resolver-connector-basic:1.7.0")
    compileOnly("org.apache.maven.resolver:maven-resolver-transport-http:1.7.0")
    compileOnly("com.google.code.findbugs:jsr305:1.3.9") // Paper

    val annotations = "org.jetbrains:annotations:21.0.1" // Paper - we don't want Java 5 annotations...
    compileOnly(annotations)
    testCompileOnly(annotations)

    // Paper start - add checker
    val checkerAnnotations = "org.checkerframework:checker-qual:3.18.0"
    compileOnlyApi(checkerAnnotations)
    testCompileOnly(checkerAnnotations)
    // Paper end

    testImplementation("junit:junit:4.13.1")
    testImplementation("org.hamcrest:hamcrest-library:1.3")
    testImplementation("org.ow2.asm:asm-tree:9.2")
}

configure<PublishingExtension> {
    publications.create<MavenPublication>("maven") {
        artifactId = project.name.toLowerCase(Locale.ENGLISH)
        from(components["java"])
    }
}

val generateApiVersioningFile by tasks.registering {
    inputs.property("version", project.version)
    val pomProps = layout.buildDirectory.file("pom.properties")
    outputs.file(pomProps)
    doLast {
        pomProps.get().asFile.writeText("version=${project.version}")
    }
}

tasks.jar {
    from(generateApiVersioningFile.map { it.outputs.files.singleFile }) {
        into("META-INF/maven/${project.group}/${project.name.toLowerCase(Locale.ENGLISH)}")
    }
    manifest {
        attributes(
            "Automatic-Module-Name" to "org.bukkit"
        )
    }
}

tasks.withType<Javadoc> {
    inputs.files(apiAndDocs)
        .ignoreEmptyDirectories()
        .withPropertyName(apiAndDocs.name + "-configuration")
    doFirst {
        (options as CoreJavadocOptions).addStringOption(
            "sourcepath",
            apiAndDocs.resolvedConfiguration.files.joinToString(separator = File.pathSeparator, transform = File::getPath)
        )
    }
    (options as StandardJavadocDocletOptions).links(
        "https://guava.dev/releases/21.0/api/docs/",
        "https://javadoc.io/doc/org.yaml/snakeyaml/1.28/",
        "https://javadoc.io/doc/org.jetbrains/annotations/21.0.1/", // Paper - we don't want Java 5 annotations
        "https://javadoc.io/doc/net.md-5/bungeecord-chat/1.16-R0.4/",
        // Paper start
        "https://jd.adventure.kyori.net/api/$adventureVersion/",
        "https://jd.adventure.kyori.net/text-serializer-gson/$adventureVersion/",
        "https://jd.adventure.kyori.net/text-serializer-legacy/$adventureVersion/",
        "https://jd.adventure.kyori.net/text-serializer-plain/$adventureVersion/",
        // Paper end
    )
}
