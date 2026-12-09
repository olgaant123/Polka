package com.example.polka.data.seed

import android.content.res.AssetManager
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Формат файла assets/synonyms.json. */
@Serializable
data class SynonymSeedFile(val synonyms: List<SynonymSeedEntry>)

@Serializable
data class SynonymSeedEntry(val synonym: String, val canonical: String)

object SynonymSeed {

    private val json = Json { ignoreUnknownKeys = true }

    fun parse(assets: AssetManager): SynonymSeedFile =
        assets.open("synonyms.json").bufferedReader().use { reader ->
            json.decodeFromString(SynonymSeedFile.serializer(), reader.readText())
        }
}

