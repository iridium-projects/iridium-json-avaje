import cc.asylum.iridium.gradle.model.Slots

plugins {
    alias(iridiumLibs.plugins.iridium.component)
    id("iridium.java")
    id("iridium.publish")
    id("iridium.test")
}

iridiumComponent {
    provides.set(Slots.JSON)
    mirrorProcessor.set(true)
    processors.add("io.avaje:avaje-jsonb-generator")
}

dependencies {
    api(iridiumLibs.avaje.jsonb)

    testImplementation("cc.asylum:iridium-codegen")
    testImplementation(iridiumLibs.avaje.jsonb.generator)
}
