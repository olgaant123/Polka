package com.example.polka.data.local

import com.example.polka.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Идентификаторы разделов данных: у каждого владельца свои избранное,
 * список покупок и статистика.
 */
object DataOwner {

    /** Гостевой раздел — только на устройстве, облаком не владеет. */
    const val GUEST = "guest"
}

/**
 * Обновление «данные по аккаунтам»: единая точка, решающая, чьи данные
 * сейчас показывает приложение.
 *
 * Владелец = UUID вошедшего пользователя либо «guest». Поток [owner]
 * пересчитывается при входе, выходе и восстановлении сессии — Room-запросы
 * и счётчики статистики подписаны на него через flatMapLatest и мгновенно
 * переключаются на другой раздел.
 *
 * Иными словами: гость работает с гостевым разделом, вошедший — со своим;
 * при входе/выходе ничего вручную перезагружать не нужно.
 */
class OwnerProvider(
    private val accounts: AccountRepository,
) {

    /** Поток текущего владельца: "guest" или UUID аккаунта Supabase. */
    val owner: Flow<String> = accounts.account
        .map { it?.id ?: DataOwner.GUEST }
        .distinctUntilChanged()

    /** Разовый опрос владельца для точечных записей. */
    suspend fun current(): String =
        accounts.currentUserId() ?: DataOwner.GUEST
}
