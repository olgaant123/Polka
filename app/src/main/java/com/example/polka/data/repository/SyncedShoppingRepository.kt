package com.example.polka.data.repository

import com.example.polka.data.remote.SupabaseUserData
import com.example.polka.domain.model.ShoppingItem
import com.example.polka.domain.repository.AccountRepository
import com.example.polka.domain.repository.ShoppingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * Список покупок: локальный раздел — то, что видно на устройстве; облако —
 * копия раздела аккаунта (обновление «данные по аккаунтам»).
 *
 * При входе в аккаунт (syncNow) действует ЗАМЕЩЕНИЕ: локальный раздел
 * аккаунта становится точной копией облачного списка. Гостевые покупки
 * не переносятся в аккаунт и не пропадают — они ждут выхода в гостевом
 * разделе.
 */
class SyncedShoppingRepository(
    private val local: ShoppingRepositoryImpl,    // локальный слой с разделами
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
            local.replaceForOwner(
                userId,
                remoteRows.map {
                    ShoppingItem(
                        id = 0, // id присвоит Room
                        name = it.name,
                        amount = it.amount.orEmpty(),
                        isChecked = it.checked,
                    )
                }
            )
        }
    }
}
