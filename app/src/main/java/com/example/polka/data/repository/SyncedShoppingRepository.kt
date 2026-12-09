package com.example.polka.data.repository

import com.example.polka.data.remote.SupabaseUserData
import com.example.polka.domain.model.ShoppingItem
import com.example.polka.domain.repository.AccountRepository
import com.example.polka.domain.repository.ShoppingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * Спринт 3, US 6.3: список покупок — локально Room, зеркально в Supabase.
 *
 * Правила слияния при входе (syncNow): позиции с облака, которых нет
 * локально по имени, добавляются на устройство; затем весь локальный
 * список выгружается в облако замещением (clear + insert) — облако
 * становится точной копией устройства. Локальная позиция всегда важнее.
 */
class SyncedShoppingRepository(
    private val local: ShoppingRepository,       // ShoppingRepositoryImpl из спринта 2
    private val remote: SupabaseUserData,
    private val accountRepository: AccountRepository,
) : ShoppingRepository {

    override val items: Flow<List<ShoppingItem>> get() = local.items

    override suspend fun add(items: List<ShoppingItem>) {
        local.add(items)
        val uid = accountRepository.currentUserId() ?: return // гость — только локально
        runCatching {
            items.forEach { remote.insertShoppingItem(uid, it.name, it.amount, it.isChecked) }
        }
    }

    override suspend fun setChecked(id: Long, checked: Boolean) {
        local.setChecked(id, checked)
        // id локальный и облачный не совпадают — сверяемся по имени
        val name = local.items.first().find { it.id == id }?.name ?: return
        val uid = accountRepository.currentUserId() ?: return
        runCatching { remote.updateShoppingChecked(uid, name, checked) }
    }

    override suspend fun clear() {
        local.clear()
        val uid = accountRepository.currentUserId() ?: return
        runCatching { remote.clearShopping(uid) }
    }

    /** Вызывается SyncCoordinator при входе/восстановлении сессии. */
    suspend fun syncNow(userId: String) {
        runCatching {
            val remoteRows = remote.fetchShopping(userId)
            val localNames = local.items.first().map { it.name }.toSet()

            // с облака на устройство: позиции, которых нет локально
            remoteRows.filter { it.name !in localNames }.forEach { row ->
                local.add(
                    listOf(
                        ShoppingItem(
                            id = 0, // id присвоит Room
                            name = row.name,
                            amount = row.amount.orEmpty(),
                            isChecked = row.checked,
                        )
                    )
                )
            }

            // с устройства в облако: локальный список замещает облачный
            remote.clearShopping(userId)
            local.items.first().forEach { row ->
                remote.insertShoppingItem(userId, row.name, row.amount, row.isChecked)
            }
        }
    }
}

