package com.example.polka.data.repository

import com.example.polka.data.remote.SupabaseUserData
import com.example.polka.domain.model.Account
import com.example.polka.domain.repository.AccountRepository
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.map

/**
 * Спринт 3, US 6.1–6.3: аккаунт через Supabase Auth (email + пароль).
 *
 * Гостевой режим — это просто «нет аккаунта»: sessionStatus отдаёт
 * NotAuthenticated, и приложение работает только с локальными данными.
 *
 * Токен и сессия хранятся в самом auth-kt (encrypted storage на устройстве),
 * при старте приложения сессия восстанавливается автоматически.
 */
class AccountRepositoryImpl(
    private val auth: Auth,
    private val remote: SupabaseUserData,
) : AccountRepository {

    /**
     * Поток аккаунта. Эмиссии sessionStatus срабатывают при входе, выходе,
     * восстановлении сессии и обновлении токена; distinctUntilChangedBy id
 * убирает повторы токен-обновлений, чтобы не дёргать профиль лишний раз.
     */
    override val account: Flow<Account?> = auth.sessionStatus
        .map { status -> status as? SessionStatus.Authenticated }
        .distinctUntilChangedBy { it?.session?.user?.id }
        .map { status ->
            status?.let { st ->
                st.session.user?.let { user ->
                    val uid = user.id.toString()
                    // Имя живёт в таблице profiles; пока не загрузилось — почта без домена.
                    val name = remote.fetchProfile(uid)
                        ?: user.email?.substringBefore('@')
                        ?: "Пользователь"
                    Account(id = uid, email = user.email.orEmpty(), displayName = name)
                }
            }
        }


    override suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
        Unit
    }

    override suspend fun signUp(email: String, password: String, displayName: String): Result<Unit> = runCatching {
        auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
        // При включённом подтверждении почты сессии сразу нет — попросим подтвердить.
        val session = auth.currentSessionOrNull()
            ?: error("Аккаунт создан. Подтвердите адрес почты по письму и войдите.")
        val user = session.user
            ?: error("Аккаунт создан, но профиль записать не удалось — войдите и попробуйте ещё раз.")
        remote.upsertProfile(user.id.toString(), displayName)
    }


    override suspend fun signOut() {
        auth.signOut()
    }

    override suspend fun currentUserId(): String? =
        auth.currentSessionOrNull()?.user?.id?.toString()
}

