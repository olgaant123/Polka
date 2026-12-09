package com.example.polka.data.repository

import com.example.polka.data.db.ShoppingDao
import com.example.polka.data.db.ShoppingItemEntity
import com.example.polka.domain.model.ShoppingItem
import com.example.polka.domain.repository.ShoppingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Список покупок в Room (US 4.2). */
class ShoppingRepositoryImpl(
    private val dao: ShoppingDao,
) : ShoppingRepository {

    override val items: Flow<List<ShoppingItem>> =
        dao.observeAll().map { list ->
            list.map { ShoppingItem(it.id, it.name, it.amount, it.isChecked) }
        }

    override suspend fun add(items: List<ShoppingItem>) {
        if (items.isEmpty()) return
        dao.insertAll(items.map { ShoppingItemEntity(name = it.name, amount = it.amount) })
    }

    override suspend fun setChecked(id: Long, checked: Boolean) {
        dao.setChecked(id, checked)
    }

    override suspend fun clear() {
        dao.clear()
    }
}

