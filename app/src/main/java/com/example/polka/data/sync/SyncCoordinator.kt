package com.example.polka.data.sync

import com.example.polka.data.repository.SyncedFavoritesRepository
import com.example.polka.data.repository.SyncedShoppingRepository
import com.example.polka.domain.model.Account
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Спринт 3: запускает слияние данных с облаком, когда появляется аккаунт.
 *
 * Событие «появился аккаунт» срабатывает дважды в жизни приложения:
 *  1) пользователь вошёл (или зарегистрировался) — синхронизируем сразу;
 *  2) приложение запустили на устройстве, где уже выполнен вход,
 *     и auth-kt восстановил сохранённую сессию — избранное и покупки
 *     подтянутся с облака к моменту открытия вкладок.
 *
 * Пока аккаунта нет (гость), синхронизация не нужна: приложение целиком
 * локальное. Ошибки сети внутри syncNow проглатываются: без облака
 * приложение продолжает работать.
 */
class SyncCoordinator(
    scope: kotlinx.coroutines.CoroutineScope,
    account: Flow<Account?>,
    private val favorites: SyncedFavoritesRepository,
    private val shopping: SyncedShoppingRepository,
) {
    init {
        scope.launch {
            account.collect { account ->
                if (account != null) {
                    favorites.syncNow(account.id)
                    shopping.syncNow(account.id)
                }
            }
        }
    }
}

