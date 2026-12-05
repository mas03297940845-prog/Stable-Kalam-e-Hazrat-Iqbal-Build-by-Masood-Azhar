package com.example.data.repository

import android.content.Context
import com.example.model.SourceDataset
import com.example.model.SourcesManifest
import org.json.JSONObject
import java.io.File

/**
 * Loads assets/sources_manifest.json so every dictionary, sharh, biography, and Quran record
 * can resolve its canonical dataset credit and licence proof.
 */
object SourcesManifestRepository {

    private const val ASSET_NAME = "sources_manifest.json"

    @Volatile
    private var cachedManifest: SourcesManifest? = null

    fun loadManifest(context: Context? = null): SourcesManifest {
        cachedManifest?.let { return it }
        val jsonText = readAssetText(context, ASSET_NAME)
        val parsed = if (jsonText.isNullOrBlank()) {
            SourcesManifest(
                manifestVersion = 1,
                appUrduName = "کلامِ حضرت اقبالؒ",
                appEnglishName = "Kalam-e-Hazrat Iqbal",
                kulliyatSourceEditionNote = "",
                datasets = emptyList()
            )
        } else {
            parseManifest(jsonText)
        }
        cachedManifest = parsed
        return parsed
    }

    fun getDataset(sourceId: String, context: Context? = null): SourceDataset? =
        loadManifest(context).findById(sourceId)

    internal fun parseManifest(jsonText: String): SourcesManifest {
        val root = JSONObject(jsonText)
        val arr = root.optJSONArray("datasets")
        val datasets = buildList {
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim()
                    if (id.isEmpty()) continue
                    add(
                        SourceDataset(
                            id = id,
                            title = obj.optString("title"),
                            titleUrdu = obj.optString("titleUrdu"),
                            author = obj.optString("author"),
                            edition = obj.optString("edition"),
                            year = obj.optString("year"),
                            licence = obj.optString("licence"),
                            proofRef = obj.optString("proofRef"),
                            url = obj.optString("url"),
                            bundledInApp = obj.optBoolean("bundledInApp", false),
                            datasetNoteUrdu = obj.optString("datasetNoteUrdu")
                        )
                    )
                }
            }
        }
        return SourcesManifest(
            manifestVersion = root.optInt("manifestVersion", 1),
            appUrduName = root.optString("appUrduName", "کلامِ حضرت اقبالؒ"),
            appEnglishName = root.optString("appEnglishName", "Kalam-e-Hazrat Iqbal"),
            kulliyatSourceEditionNote = root.optString("kulliyatSourceEditionNote"),
            datasets = datasets
        )
    }

    internal fun readAssetText(context: Context?, assetName: String): String? {
        if (context != null) {
            runCatching {
                return context.assets.open(assetName).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
        }
        val candidates = listOf(
            File("src/main/assets/$assetName"),
            File("app/src/main/assets/$assetName")
        )
        for (file in candidates) {
            if (file.exists() && file.isFile) {
                return file.readText(Charsets.UTF_8)
            }
        }
        return SourcesManifestRepository::class.java.classLoader
            ?.getResourceAsStream(assetName)
            ?.bufferedReader(Charsets.UTF_8)
            ?.use { it.readText() }
    }
}
