package com.example.data.curriculum

import android.content.Context
import com.example.data.model.ArticleGender
import com.example.data.model.VocabItem
import com.example.data.model.WordType
import org.json.JSONArray

object GlossarLoader {

    private val assetFiles = listOf(
        "glossar/glossar_k01_03.json",
        "glossar/glossar_k04_06.json",
        "glossar/glossar_k07_09.json",
        "glossar/glossar_k10_12.json",
    )

    private val categoryMap = mapOf(
        "Länder & Sprachen" to "Countries & Languages",
        "Begrüßung & Alltag" to "Greetings & Everyday",
        "Kurssprache" to "Classroom Phrases",
        "Stadt & Verkehr" to "City & Transport",
        "Essen & Trinken" to "Food & Drink",
        "Wohnung & Alltag" to "Home & Living",
        "Familie & Alltag" to "Family & Routine",
        "Urlaub & Reisen" to "Travel & Holidays",
        "Gesundheit & Körper" to "Health & Body",
        "Hobbys & Freizeit" to "Hobbies & Free Time",
        "Berufe & Arbeit" to "Jobs & Work",
        "Kleidung & Einkauf" to "Clothing & Shopping",
        "Wetter & Natur" to "Weather & Nature",
        "Urlaub & Wetter" to "Travel & Weather",
        "Allgemein" to "General",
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
                val cat = translateCategory(obj.optString("cat", "General"))

                // Normalize "/ -in" suffix patterns (e.g., "Reiseführer / -in" -> "Reiseführer")
                if (rawDe.endsWith("/ -in")) {
                    val cleanBaseDe = rawDe.removeSuffix("/ -in").trim()
                    val cleanArt = resolveArticle(rawArt.split("/").firstOrNull().orEmpty(), rawPl)
                    val cleanPl = rawPl.split(" / ").firstOrNull().orEmpty().trim()
                    result.add(
                        buildItem(
                            id = baseId,
                            chapterId = ch,
                            sectionRef = sec,
                            german = cleanBaseDe,
                            article = cleanArt,
                            pluralForm = cleanPl,
                            verbForms = rawVf,
                            english = rawEn,
                            exampleGerman = exDe,
                            exampleEnglish = exEn,
                            themeCategory = cat,
                        ),
                    )
                    continue
                }

                // Handle separated slash groups (keep paired entries cleanly split)
                val deParts = rawDe.split(" / ").map { it.trim() }.filter { it.isNotEmpty() }
                val enParts = rawEn.split(" / ").map { it.trim() }.filter { it.isNotEmpty() }
                val artParts = rawArt.split("/").map { it.trim() }.filter { it.isNotEmpty() }
                val plParts = rawPl.split(" / ").map { it.trim() }

                if (deParts.size > 1 && deParts.size == enParts.size) {
                    deParts.forEachIndexed { idx, singleDe ->
                        val resolvedArt = resolveArticleForPart(singleDe, artParts, idx, deParts.size, plParts.getOrElse(idx) { "" })
                        result.add(
                            buildItem(
                                id = "${baseId}_$idx",
                                chapterId = ch,
                                sectionRef = sec,
                                german = stripLeadingArticleIfDuplicate(singleDe, resolvedArt),
                                article = resolvedArt,
                                pluralForm = plParts.getOrElse(idx) { if (plParts.size == 1) plParts[0] else "" },
                                verbForms = rawVf,
                                english = enParts[idx],
                                exampleGerman = exDe,
                                exampleEnglish = exEn,
                                themeCategory = cat,
                            ),
                        )
                    }
                } else if (deParts.size > 1 && !rawDe.contains("(")) {
                    // Multi-item group where English had fewer segments: split cleanly into individual entries
                    deParts.forEachIndexed { idx, singleDe ->
                        val resolvedArt = resolveArticleForPart(singleDe, artParts, idx, deParts.size, plParts.getOrElse(idx) { "" })
                        val singleEn = enParts.getOrElse(idx) { rawEn }
                        result.add(
                            buildItem(
                                id = "${baseId}_$idx",
                                chapterId = ch,
                                sectionRef = sec,
                                german = stripLeadingArticleIfDuplicate(singleDe, resolvedArt),
                                article = resolvedArt,
                                pluralForm = plParts.getOrElse(idx) { "" },
                                verbForms = rawVf,
                                english = singleEn,
                                exampleGerman = exDe,
                                exampleEnglish = exEn,
                                themeCategory = cat,
                            ),
                        )
                    }
                } else {
                    val resolvedArt = resolveArticle(rawArt, rawPl)
                    result.add(
                        buildItem(
                            id = baseId,
                            chapterId = ch,
                            sectionRef = sec,
                            german = stripLeadingArticleIfDuplicate(rawDe, resolvedArt),
                            article = resolvedArt,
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

    private fun buildItem(
        id: String,
        chapterId: Int,
        sectionRef: String,
        german: String,
        article: ArticleGender,
        pluralForm: String,
        verbForms: String,
        english: String,
        exampleGerman: String,
        exampleEnglish: String,
        themeCategory: String,
    ): VocabItem {
        val cleanDe = german.trim()
        return VocabItem(
            id = id,
            chapterId = chapterId,
            sectionRef = sectionRef,
            german = cleanDe,
            article = article,
            pluralForm = pluralForm.trim(),
            verbForms = verbForms.trim(),
            english = english.trim(),
            exampleGerman = exampleGerman.trim(),
            exampleEnglish = exampleEnglish.trim(),
            themeCategory = themeCategory,
            wordType = inferWordType(cleanDe, article, verbForms, english),
        )
    }

    private fun inferWordType(
        german: String,
        article: ArticleGender,
        verbForms: String,
        english: String,
    ): WordType {
        val lowerDe = german.lowercase().replace("|", "")
        val lowerEn = english.lowercase().trim()
        if (article != ArticleGender.NONE) return WordType.NOUN
        if (verbForms.isNotBlank() || german.contains("|")) return WordType.VERB
        if (lowerEn.startsWith("to ") && !lowerDe.contains(" ")) return WordType.VERB
        if (lowerDe in setOf("wer", "was", "wo", "woher", "wohin", "wann", "wie", "warum", "welche", "welcher")) {
            return WordType.QUESTION
        }
        if (lowerDe in setOf("ich", "du", "er", "sie", "es", "wir", "ihr", "dir", "ihnen", "mich", "dich", "mir", "mein", "dein", "sein", "unser", "euer")) {
            return WordType.PRONOUN
        }
        if (lowerDe in setOf("und", "oder", "aber", "denn", "also", "als", "weil")) {
            return WordType.CONJUNCTION
        }
        if (lowerDe in setOf("aus", "in", "auf", "bei", "mit", "nach", "von", "zu", "ab", "vor", "für", "durch", "ohne", "gegen", "um", "hinter", "neben", "über", "unter", "zwischen", "seit", "bis")) {
            return WordType.PREPOSITION
        }
        if (lowerDe in setOf("null", "eins", "zwei", "drei", "vier", "fünf", "sechs", "sieben", "acht", "neun", "zehn", "elf", "zwölf", "zwanzig", "hundert", "tausend")) {
            return WordType.NUMBER
        }
        if (lowerDe.contains(" ") || lowerDe.endsWith("!") || lowerDe.endsWith("?")) {
            return WordType.PHRASE
        }
        if (lowerDe in setOf("gern", "heute", "morgen", "gestern", "jetzt", "bald", "oft", "nie", "immer", "schon", "noch", "hier", "dort", "sehr", "leider", "vielleicht", "manchmal", "morgens", "abends", "mittags", "nachts", "zusammen", "allein", "oben", "unten", "links", "rechts", "geradeaus", "sofort", "draußen", "überall", "zurück")) {
            return WordType.ADVERB
        }
        if (lowerDe.firstOrNull()?.isUpperCase() == true) {
            return WordType.NOUN
        }
        return WordType.ADJECTIVE
    }

    private fun resolveArticleForPart(
        singleDe: String,
        artParts: List<String>,
        idx: Int,
        totalParts: Int,
        pluralHint: String,
    ): ArticleGender {
        val lower = singleDe.lowercase()
        if (lower.startsWith("der ")) return ArticleGender.DER
        if (lower.startsWith("die ")) return ArticleGender.DIE
        if (lower.startsWith("das ")) return ArticleGender.DAS
        val raw = when {
            artParts.size == totalParts -> artParts[idx]
            artParts.size == 1 -> artParts[0]
            singleDe.firstOrNull()?.isLowerCase() == true -> "none"
            idx < artParts.size -> artParts[idx]
            else -> artParts.firstOrNull { it != "none" } ?: "none"
        }
        return resolveArticle(raw, pluralHint)
    }

    private fun stripLeadingArticleIfDuplicate(german: String, article: ArticleGender): String {
        val prefix = when (article) {
            ArticleGender.DER -> "der "
            ArticleGender.DIE, ArticleGender.PLURAL -> "die "
            ArticleGender.DAS -> "das "
            ArticleGender.NONE -> return german
        }
        return if (german.startsWith(prefix, ignoreCase = true)) {
            german.drop(prefix.length).trim()
        } else {
            german
        }
    }

    private fun translateCategory(cat: String): String {
        return categoryMap[cat] ?: cat
    }

    private fun resolveArticle(raw: String, pluralHint: String): ArticleGender {
        if (pluralHint.contains("(Pl.)")) return ArticleGender.PLURAL
        return when (raw.lowercase()) {
            "der" -> ArticleGender.DER
            "die" -> ArticleGender.DIE
            "das" -> ArticleGender.DAS
            "pl" -> ArticleGender.PLURAL
            "der/die" -> ArticleGender.DER
            "der/das" -> ArticleGender.DER
            "die/das" -> ArticleGender.DIE
            else -> ArticleGender.NONE
        }
    }
}
