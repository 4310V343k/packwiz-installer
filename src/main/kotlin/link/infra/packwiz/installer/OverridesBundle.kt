package link.infra.packwiz.installer

import link.infra.packwiz.installer.metadata.PackFile.OverridesBundleInfo
import link.infra.packwiz.installer.metadata.hash.HashFormat
import link.infra.packwiz.installer.target.ClientHolder
import link.infra.packwiz.installer.target.path.HttpUrlPath
import link.infra.packwiz.installer.target.path.PackwizPath
import link.infra.packwiz.installer.util.Log
import okhttp3.HttpUrl.Companion.toHttpUrl
import okio.Source
import okio.buffer
import okio.sink
import okio.source
import java.io.Closeable
import java.io.IOException
import java.nio.file.Files
import java.util.zip.ZipFile

internal class OverridesBundle private constructor(private val zip: ZipFile) : Closeable {
	// Callers supply index paths. ZIP names never become destination paths.
	fun <T> read(file: PackwizPath<*>, readEntry: (Source) -> T): T? {
		val name = file.relativePath ?: return null
		return try {
			val entry = zip.getEntry(name)
			if (entry == null || entry.isDirectory || entry.name != name) {
				Log.warn("Overrides ZIP entry unavailable: $name")
				null
			} else {
				zip.getInputStream(entry).source().use(readEntry)
			}
		} catch (e: Exception) {
			Log.warn("Could not read overrides ZIP entry $name, using individual download", e)
			null
		}
	}

	override fun close() {
		zip.close()
	}

	companion object {
		fun open(info: OverridesBundleInfo, clientHolder: ClientHolder): OverridesBundle? =
			Log.timed("Overrides ZIP download and verification") {
				try {
					val url = HttpUrlPath(requireNotNull(info.url).toHttpUrl())
					val expected = HashFormat.SHA256.fromString(requireNotNull(info.sha256))
					val temp = Files.createTempFile("packwiz-overrides-", ".zip").toFile()
					// Also clean up if the JVM shuts down during the download.
					temp.deleteOnExit()
					try {
						val hashingSource = HashFormat.SHA256.source(url.source(clientHolder))
						hashingSource.buffer().use { input ->
							temp.sink().buffer().use { it.writeAll(input) }
						}
						if (hashingSource.hash != expected) {
							throw IOException("Overrides ZIP SHA-256 mismatch")
						}
						val zip = ZipFile(temp, ZipFile.OPEN_READ or ZipFile.OPEN_DELETE)
						Log.info("Verified overrides ZIP")
						OverridesBundle(zip)
					} finally {
						// OPEN_DELETE deletes the file when the reader closes.
						// If opening the reader failed, remove the file here.
						temp.delete()
					}
				} catch (e: Exception) {
					Log.warn("Overrides ZIP unavailable, using individual downloads", e)
					null
				}
			}
	}
}
