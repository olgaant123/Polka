package com.example.polka.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Синоним продукта: «томат» → канонический «помидор» из справочника. */
@Entity(
    tableName = "synonyms",
    foreignKeys = [
        ForeignKey(
            entity = IngredientEntity::class,
            parentColumns = ["id"],
            childColumns = ["canonicalId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("canonicalId")],
)
data class SynonymEntity(
    @PrimaryKey val synonym: String, // нормализованное имя синонима
    val canonicalId: Long,           // id канонического ингредиента
)

