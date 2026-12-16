package com.example.receptsamlingen

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject


data class CleanedRecipeLink(
    val url: String,
    val suggestedName: String
)
class RecipeImporter {

    private val client = OkHttpClient()

    fun cleanRecipeLink(input: String): CleanedRecipeLink? {

        val urlPattern = Regex("""https?://\S+""")

        val match = urlPattern.find(input) ?: return null

        val url = match.value.trimEnd('.', ',', ')')

        val suggestedName = input
            .substring(0, match.range.first)
            .substringBefore("|")
            .trim()

        return CleanedRecipeLink(
            url = url,
            suggestedName = suggestedName
        )
    }

    suspend fun fetchHtml(url: String): String? =
        withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0")
                    .build()

                client.newCall(request).execute().use { response ->

                    Log.d(
                        "RecipeImport",
                        "HTTP-status: ${response.code}"
                    )

                    Log.d(
                        "RecipeImport",
                        "Slutadress: ${response.request.url}"
                    )

                    if (response.isSuccessful) {
                        response.body?.string()
                    } else {
                        Log.e(
                            "RecipeImport",
                            "Serverfel: ${response.message}"
                        )
                        null
                    }
                }
            } catch (e: Exception) {
                Log.e(
                    "RecipeImport",
                    "Nätverksfel vid hämtning",
                    e
                )
                null
            }
        }

    fun extractJsonLd(html: String): List<String> {
        val document = Jsoup.parse(html)

        return document
            .select("script[type=application/ld+json]")
            .map { it.data() }
    }


    fun findRecipeObject(jsonLdBlocks: List<String>): JSONObject? {

        for (block in jsonLdBlocks) {

            try {
                val trimmedBlock = block.trim()

                if (trimmedBlock.startsWith("[")) {

                    val array = JSONArray(trimmedBlock)

                    for (i in 0 until array.length()) {
                        val item = array.optJSONObject(i)

                        if (item != null) {
                            val recipe = findRecipeInObject(item)

                            if (recipe != null) {
                                return recipe
                            }
                        }
                    }

                } else if (trimmedBlock.startsWith("{")) {

                    val item = JSONObject(trimmedBlock)
                    val recipe = findRecipeInObject(item)

                    if (recipe != null) {
                        return recipe
                    }
                }

            } catch (e: Exception) {
                Log.e("RecipeImport", "Kunde inte läsa ett JSON-LD-block", e)
            }
        }

        return null
    }
    private fun findRecipeInObject(item: JSONObject): JSONObject? {

        // Kontrollera om objektet är ett recept
        val type = item.opt("@type")

        val isRecipe = when (type) {
            is String -> type == "Recipe"

            is JSONArray -> (0 until type.length()).any {
                type.optString(it) == "Recipe"
            }

            else -> false
        }

        if (isRecipe) {
            return item
        }

        // Leta även i objektets @graph
        val graph = item.optJSONArray("@graph")

        if (graph != null) {
            for (i in 0 until graph.length()) {
                val graphItem = graph.optJSONObject(i)

                if (graphItem != null) {
                    val recipe = findRecipeInObject(graphItem)

                    if (recipe != null) {
                        return recipe
                    }
                }
            }
        }

        return null
    }


    fun parseRecipe(
        jsonLdBlocks: List<String>,
        sourceUrl: String
    ): ImportedRecipe? {

        val recipe = findRecipeObject(jsonLdBlocks)
            ?: return null

        Log.d("RecipeImport", "Hittade recept: ${recipe.optString("name")}")
        Log.d("RecipeImport", "TotalTime: ${recipe.optString("totalTime")}")

        val name = recipe.optString("name")
        val imageUrl = recipe.optString("image")

        val totalTime = recipe.optString("totalTime")

        val minutes = parseDuration(totalTime) ?: 0

        return ImportedRecipe(
            name = name,
            imageUrl = imageUrl,
            minutes = minutes,
            sourceUrl = sourceUrl
        )
    }

    private fun parseDuration(duration: String): Int? {
        val pattern = Regex("""PT(?:(\d+)H)?(?:(\d+)M)?""")
        val match = pattern.matchEntire(duration) ?: return null

        val hours = match.groupValues[1].toIntOrNull() ?: 0
        val minutes = match.groupValues[2].toIntOrNull() ?: 0

        return hours * 60 + minutes
    }
}

