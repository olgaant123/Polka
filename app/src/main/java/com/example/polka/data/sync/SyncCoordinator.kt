package com.example.polka.data.sync

import com.example.polka.data.repository.SyncedFavoritesRepository
import com.example.polka.data.repository.SyncedShoppingRepository
import com.example.polka.data.repository.SyncedStatsRepository
import com.example.polka.domain.model.Account
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Обновление «данные по аккаунтам»: при появлении аккаунта его разделы
 * избранного, покупок и статистики ЗАМЕЩАЮТСЯ облачными данными.
 *
 * Событие «появился аккаунт» срабатывает дважды в жизни приложения:
 *  1) пользователь вошёл (или зарегистрировался) — гостевые данные
 *     на экранах сменяются данными аккаунта;
 *  2) приложение запустили на устройстве с уже сохранённой сессией —
 *     данные аккаунта подтянутся с облака к моменту открытия вкладок.
 *
 * Выход из аккаунта ничего не синхронизирует: локальный гостевой раздел
 * остался на устройстве, и UI сам переключается на него.
 *
 * Ошибки сети внутри syncNow проглатываются: без облака приложение
 * продолжает работать (вход выполнен, разделы переключаются локально).
 */
class SyncCoordinator(
    scope: kotlinx.coroutines.CoroutineScope,
    account: Flow<Account?>,
    private val favorites: SyncedFavoritesRepository,
    private val shopping: SyncedShoppingRepository,
    private val stats: SyncedStatsRepository,
) {
    init {
        scope.launch {
            account.collect { account ->
                if (account != null) {
                    favorites.syncNow(account.id)
                    shopping.syncNow(account.id)
                    stats.syncNow(account.id)
                }
            }
        }
    }
}
