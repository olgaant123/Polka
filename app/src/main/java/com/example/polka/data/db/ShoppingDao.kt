package com.example.polka.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingDao {

    /** Позиции одного раздела данных (гость или конкретный аккаунт). */
    @Query("SELECT * FROM shopping_items WHERE ownerId = :ownerId ORDER BY addedAt")
    fun observeAll(ownerId: String): Flow<List<ShoppingItemEntity>>

    /** Дубликат по имени внутри раздела (уникальный индекс) не затирает количество. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<ShoppingItemEntity>)

    @Query("UPDATE shopping_items SET isChecked = :checked WHERE id = :id")
    suspend fun setChecked(id: Long, checked: Boolean)

    /** Очистка одного раздела: данные другого владельца не затрагиваются. */
    @Query("DELETE FROM shopping_items WHERE ownerId = :ownerId")
    suspend fun clear(ownerId: String)
}
