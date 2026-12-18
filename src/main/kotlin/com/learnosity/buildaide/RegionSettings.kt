package com.learnosity.buildaide

import com.intellij.ide.util.PropertiesComponent

private const val REGION_KEY = "learnosity.buildAide.region"

/** The regional Build Aide servers a user can choose, each served from its own host. */
enum class Region(val label: String, val origin: String) {
    US("US", "https://mcp.learnosity.com"),
    EUROPE("Europe", "https://mcp-eu.learnosity.com"),
    AUSTRALIA("Australia", "https://mcp-au.learnosity.com");

    fun serverUrl(installId: String?) =
        "$origin$MCP_PATH?src=$CLIENT_SOURCE" + if (installId == null) "" else "&iid=$installId"

    companion object {
        fun of(name: String?): Region = entries.firstOrNull { it.name == name } ?: US
    }
}

/** The chosen region, kept in the IDE's application properties. */
object RegionSettings {
    private val properties get() = PropertiesComponent.getInstance()

    var region: Region
        get() = Region.of(properties.getValue(REGION_KEY))
        set(value) = properties.setValue(REGION_KEY, value.name, Region.US.name)

    /** The chosen region's URL for this install. */
    val serverUrl get() = region.serverUrl(InstallId.default.value())
}
