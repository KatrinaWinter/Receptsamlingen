package com.example.receptsamlingen

import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    val importer = RecipeImporter()

    val url = "https://www.ica.se/recept/pannkakor-med-osynliga-linser-725198/"

    val html = importer.fetchHtml(url)

    if (html != null) {
        val jsonLd = importer.extractJsonLd(html)

        println("Antal JSON-LD-block: ${jsonLd.size}")

        jsonLd.forEachIndexed { index, block ->
            println("JSON-LD block $index:")
            println(block)
        }
    } else {
        println("Kunde inte hämta webbsidan.")
    }
}

