package com.example.data.curriculum

import android.content.Context
import com.example.data.model.ArticleGender
import com.example.data.model.VocabItem
import org.json.JSONArray

object GlossarLoader {

    private val assetFiles = listOf(
        "glossar/glossar_k01_03.json",
        "glossar/glossar_k04_06.json",
        "glossar/glossar_k07_09.json",
        "glossar/glossar_k10_12.json",
    )

    fun loadAll(context: Context): List<VocabItem> {
        val result = mutableListOf<VocabItem>()
        assetFiles.forEach { filePath ->
            val rawJson = context.assets.open(filePath).bufferedReader().use { it.readText() }
            val array = JSONArray(rawJson)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val baseId = obj.getString("id")
                val ch = obj.getInt("ch")
                val sec = obj.getString("sec")
                val rawDe = obj.getString("de")
                val rawArt = obj.getString("art")
                val rawPl = obj.optString("pl", "")
                val rawVf = obj.optString("vf", "")
                val rawEn = obj.optString("en", "")
                val exDe = obj.optString("exDe", "")
                val exEn = obj.optString("exEn", "")
                val cat = obj.optString("cat", "Allgemein")

                // Split slash-grouped entries with matching counts so every noun gets exact der/die/das color coding
                val deParts = rawDe.split(" / ").map { it.trim() }
                val enParts = rawEn.split(" / ").map { it.trim() }
                val artParts = rawArt.split("/").map { it.trim() }
                val plParts = rawPl.split(" / ").map { it.trim() }

                if (deParts.size > 1 && deParts.size == enParts.size) {
                    deParts.forEachIndexed { idx, singleDe ->
                        val resolvedArt = resolveArticle(
                            raw = when {
                                artParts.size == deParts.size -> artParts[idx]
                                artParts.size == 1 -> artParts[0]
                                else -> "none"
                            },
                            pluralHint = plParts.getOrElse(idx) { plParts.firstOrNull().orEmpty() },
                        )
                        result.add(
                            VocabItem(
                                id = "${baseId}_$idx",
                                chapterId = ch,
                                sectionRef = sec,
                                german = singleDe,
                                article = resolvedArt,
                                pluralForm = plParts.getOrElse(idx) { plParts.firstOrNull().orEmpty() },
                                verbForms = rawVf,
                                english = enParts[idx],
                                exampleGerman = exDe,
                                exampleEnglish = exEn,
                                themeCategory = cat,
                            ),
                        )
                    }
                } else {
                    result.add(
                        VocabItem(
                            id = baseId,
                            chapterId = ch,
                            sectionRef = sec,
                            german = rawDe,
                            article = resolveArticle(rawArt, rawPl),
                            pluralForm = rawPl,
                            verbForms = rawVf,
                            english = rawEn,
                            exampleGerman = exDe,
                            exampleEnglish = exEn,
                            themeCategory = cat,
                        ),
                    )
                }
            }
        }
        return result
    }

    private fun resolveArticle(raw: String, pluralHint: String): ArticleGender {
        if (pluralHint.contains("(Pl.)")) return ArticleGender.PLURAL
        return when (raw.lowercase()) {
            "der" -> ArticleGender.DER
            "die" -> ArticleGender.DIE
            "das" -> ArticleGender.DAS
            "pl" -> ArticleGender.PLURAL
            else -> ArticleGender.NONE
        }
    }
}
