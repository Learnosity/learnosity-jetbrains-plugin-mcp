package com.learnosity.buildaide

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private const val ID = "3f2b8c1e-5d4a-4e6f-9a7b-1c2d3e4f5a6b"

class ServerUrlTest {
    @Test
    fun `each region has its own URL, tagged with the client source and install id`() {
        assertEquals("https://mcp.learnosity.com/build/build-aide?src=jetbrains&iid=$ID", Region.US.serverUrl(ID))
        assertEquals("https://mcp-eu.learnosity.com/build/build-aide?src=jetbrains&iid=$ID", Region.EUROPE.serverUrl(ID))
        assertEquals("https://mcp-au.learnosity.com/build/build-aide?src=jetbrains&iid=$ID", Region.AUSTRALIA.serverUrl(ID))
    }

    @Test
    fun `a URL without an install id carries only the source`() {
        assertEquals("https://mcp.learnosity.com/build/build-aide?src=jetbrains", Region.US.serverUrl(null))
    }

    @Test
    fun `an unset or unknown region is US`() {
        assertEquals(Region.US, Region.of(null))
        assertEquals(Region.US, Region.of("mars"))
        assertEquals(Region.US, Region.of("au"))
        assertEquals(Region.AUSTRALIA, Region.of("AUSTRALIA"))
    }

    @Test
    fun `recognises a Build Aide URL on any region`() {
        Region.entries.forEach { assertTrue(isServerUrl(it.serverUrl(ID)), it.serverUrl(ID)) }
    }

    @Test
    fun `recognises a Build Aide URL with or without a source`() {
        assertTrue(isServerUrl("https://mcp.learnosity.com/build/build-aide"))
        assertTrue(isServerUrl("https://mcp.learnosity.com/build/build-aide?src=jetbrains"))
    }

    @Test
    fun `does not claim other servers or paths`() {
        listOf(
            "https://mcp.dev.learnosity.com/build/build-aide",
            "https://mcp.learnosity.com/build",
            "http://mcp.learnosity.com/build/build-aide",
            "https://example.com/build/build-aide",
            "not a url",
            null,
        ).forEach { assertFalse(isServerUrl(it), it.toString()) }
    }
}
