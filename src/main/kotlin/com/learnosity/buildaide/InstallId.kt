package com.learnosity.buildaide

import com.intellij.openapi.diagnostic.thisLogger
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID

/** A random UUID identifying this user's installation, shared by every IDE that has the plugin. */
class InstallId(private val path: Path) {

    /** The UUID, generated on first use and never overwritten; null on any failure or when the file is not a UUID. */
    @Synchronized
    fun value(): String? = try {
        if (Files.exists(path)) stored() else create()
    } catch (e: Exception) {
        thisLogger().warn("Could not keep the install id in $path: ${e.message}")
        null
    }

    private fun stored(): String? {
        val stored = Files.readAllBytes(path).decodeToString().trim()
        return stored.takeIf { runCatching { UUID.fromString(it) }.getOrNull()?.toString() == it }
    }

    /** Publishes a complete candidate with a non-overwriting link and returns whichever id won. */
    private fun create(): String? {
        val directory = path.toAbsolutePath().parent
        Files.createDirectories(directory)
        val candidate = Files.createTempFile(directory, "install-id", ".tmp")
        try {
            Files.writeString(candidate, UUID.randomUUID().toString())
            Files.createLink(path, candidate)
        } catch (e: FileAlreadyExistsException) {
            thisLogger().debug("Another IDE created $path first: ${e.message}")
        } finally {
            Files.deleteIfExists(candidate)
        }
        return stored()
    }

    companion object {
        val default = InstallId(Path.of(System.getProperty("user.home"), ".learnosity", "build-aide", "install-id"))
    }
}
