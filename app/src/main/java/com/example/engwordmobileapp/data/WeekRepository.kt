package com.example.engwordmobileapp.data

import android.content.Context
import com.example.engwordmobileapp.model.WeekManifest
import com.example.engwordmobileapp.model.WeekPackageInfo
import com.google.gson.Gson
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.util.Properties
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

class WeekRepository(private val context: Context) {
    private val gson = Gson()

    private val weeksDir: File
        get() = context.getExternalFilesDir("weeks") ?: File(context.filesDir, "weeks").apply { mkdirs() }

    fun listWeekZipFiles(): List<WeekPackageInfo> {
        if (!weeksDir.exists()) weeksDir.mkdirs()
        return weeksDir.listFiles { file -> file.isFile && file.name.endsWith("_week.zip") }
            ?.sortedByDescending { it.name }
            ?.map {
                WeekPackageInfo(
                    zipPath = it.absolutePath,
                    displayName = it.nameWithoutExtension
                )
            }
            ?: emptyList()
    }

    @Throws(IOException::class)
    fun loadWeekManifest(zipFilePath: String): Pair<WeekManifest, File> {
        val zipFile = File(zipFilePath)
        if (!zipFile.exists()) throw IOException("ZIP file not found: ${zipFile.absolutePath}")

        val weekId = zipFile.nameWithoutExtension
        val extractDir = File(context.cacheDir, "weeks/$weekId")
        val metaFile = File(extractDir, ".meta.properties")

        if (shouldExtract(zipFile, extractDir, metaFile)) {
            if (extractDir.exists()) extractDir.deleteRecursively()
            extractDir.mkdirs()
            unzip(zipFile, extractDir)
            writeMeta(metaFile, zipFile.lastModified())
        }

        val manifestFile = File(extractDir, "manifest.json")
        if (!manifestFile.exists()) throw IOException("manifest.json missing in ${zipFile.name}")

        val manifest = manifestFile.bufferedReader().use { reader ->
            gson.fromJson(reader, WeekManifest::class.java)
        }

        return manifest to extractDir
    }

    private fun shouldExtract(zipFile: File, extractDir: File, metaFile: File): Boolean {
        if (!extractDir.exists()) return true
        val manifestExists = File(extractDir, "manifest.json").exists()
        if (!manifestExists) return true
        if (!metaFile.exists()) return true

        val props = Properties()
        FileInputStream(metaFile).use { props.load(it) }
        val lastExtractedSourceModified = props.getProperty("sourceLastModified")?.toLongOrNull()
        return lastExtractedSourceModified != zipFile.lastModified()
    }

    private fun writeMeta(metaFile: File, sourceLastModified: Long) {
        val props = Properties().apply {
            setProperty("sourceLastModified", sourceLastModified.toString())
        }
        FileOutputStream(metaFile).use { props.store(it, "Week extraction metadata") }
    }

    private fun unzip(zipFile: File, destination: File) {
        ZipInputStream(zipFile.inputStream().buffered()).use { zis ->
            var entry: ZipEntry? = zis.nextEntry
            while (entry != null) {
                val outFile = File(destination, entry.name)
                val canonicalDest = destination.canonicalPath
                val canonicalOut = outFile.canonicalPath
                if (!canonicalOut.startsWith(canonicalDest + File.separator)) {
                    throw IOException("Invalid ZIP entry path: ${entry.name}")
                }

                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    outFile.outputStream().use { fos ->
                        zis.copyTo(fos)
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
    }
}
