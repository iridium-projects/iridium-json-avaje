plugins {
    alias(libs.plugins.iridium.component)
    alias(libs.plugins.iridium.test)
}

iridiumComponent {
    provides.set("json")
    mirrorProcessor.set(true)
    processors.add("io.avaje:avaje-jsonb-generator:" + libs.versions.avaje.jsonb.get())
}

dependencies {
    api(libs.avaje.jsonb)

    testImplementation("cc.asylum:iridium-codegen")
    testImplementation("io.avaje:avaje-jsonb-generator:" + libs.versions.avaje.jsonb.get())
}

repositories {
    mavenCentral()
}

extensions.configure<PublishingExtension> {
    repositories.clear()
    repositories {
        maven {
            name = "releases"
            url = uri("https://maven.iridium4j.io/releases")
            credentials(PasswordCredentials::class.java)
        }
    }
}

tasks.withType(PublishToMavenRepository::class.java).configureEach {
    enabled = repository.name == "releases"
}
