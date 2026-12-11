package com.example.polka.data.repository

import com.example.polka.data.db.ShoppingDao
import com.example.polka.data.db.ShoppingItemEntity
import com.example.polka.data.local.OwnerProvider
import com.example.polka.domain.model.ShoppingItem
import com.example.polka.domain.repository.ShoppingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

/**
 * Список покупок в Room (US 4.2; данные по разделам владельца).
 *
 * Гость и каждый аккаунт имеют собственные позиции в одной таблице;
 * очистка списка после входа в аккаунт не удаляет гостевые покупки.
 */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ShoppingRepositoryImpl(
    private val dao: ShoppingDao,
    private val ownerProvider: OwnerProvider,
) : ShoppingRepository {

    override val items: Flow<List<ShoppingItem>> =
        ownerProvider.owner.flatMapLatest { ownerId ->
            dao.observeAll(ownerId).map { list ->
                list.map { ShoppingItem(it.id, it.name, it.amount, it.isChecked) }
            }
        }

    override suspend fun add(items: List<ShoppingItem>) {
        if (items.isEmpty()) return
        val ownerId = ownerProvider.current()
        dao.insertAll(
            items.map { ShoppingItemEntity(ownerId = ownerId, name = it.name, amount = it.amount) }
        )
    }

    override suspend fun setChecked(id: Long, checked: Boolean) {
        dao.setChecked(id, checked)
    }

    override suspend fun clear() {
        dao.clear(ownerProvider.current())
    }

    /**
     * Полная замена раздела владельца данными из облака (вход в аккаунт).
     * Гостевой раздел остаётся нетронутым и вернётся после выхода.
     */
    suspend fun replaceForOwner(ownerId: String, items: List<ShoppingItem>) {
        dao.clear(ownerId)
        dao.insertAll(
            items.map {
                ShoppingItemEntity(
                    ownerId = ownerId,
                    name = it.name,
                    amount = it.amount,
                    isChecked = it.isChecked,
                )
            }
        )
    }
}
