package com.learnosity.buildaide

import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class InstallIdTest {
    private fun file(): Path = Files.createTempDirectory("install-id").resolve("nested").resolve("install-id")

    @Test
    fun `generates a UUID on first use and keeps it`() {
        val path = file()
        val id = assertNotNull(InstallId(path).value())

        assertEquals(id, UUID.fromString(id).toString())
        assertEquals(id, Files.readString(path))
    }

    @Test
    fun `every IDE reading the same file gets the same id`() {
        val path = file()

        assertEquals(InstallId(path).value(), InstallId(path).value())
    }

    @Test
    fun `leaves a file that does not hold a UUID alone and gives no id`() {
        val path = file()
        Files.createDirectories(path.parent)
        Files.writeString(path, "not a uuid\n")

        assertEquals(null, InstallId(path).value())
        assertEquals("not a uuid\n", Files.readString(path))
    }

    @Test
    fun `leaves a file that is not valid UTF-8 alone and gives no id`() {
        val path = file()
        Files.createDirectories(path.parent)
        val corrupt = byteArrayOf(0xC3.toByte(), 0x28)
        Files.write(path, corrupt)

        assertEquals(null, InstallId(path).value())
        assertEquals(corrupt.toList(), Files.readAllBytes(path).toList())
    }

    @Test
    fun `IDEs starting at the same time on first use all get the id that won`() {
        val path = file()
        val ides = 16
        val start = CountDownLatch(1)
        val pool = Executors.newFixedThreadPool(ides)
        try {
            val ids = List(ides) { pool.submit<String?> { start.await(); InstallId(path).value() } }
            start.countDown()
            val values = ids.map { it.get(10, TimeUnit.SECONDS) }.toSet()

            assertEquals(setOf(Files.readString(path)), values)
            assertEquals(listOf("install-id"), Files.list(path.parent).use { files -> files.map { it.fileName.toString() }.toList() })
        } finally {
            pool.shutdownNow()
        }
    }

    @Test
    fun `reads an id with a trailing newline`() {
        val path = file()
        Files.createDirectories(path.parent)
        val id = UUID.randomUUID().toString()
        Files.writeString(path, "$id\n")

        assertEquals(id, InstallId(path).value())
    }

    @Test
    fun `gives no id when the file cannot be kept`() {
        val blocker = Files.createTempFile("install-id", "")

        assertEquals(null, InstallId(blocker.resolve("nested").resolve("install-id")).value())
    }
}
