package com.example.polka.domain.usecase

/**
 * Спринт 3, US 6.2: локальная валидация формы входа/регистрации.
 *
 * Проверки простые и объяснимые (аудитория 55+): пустое поле, формат почты,
 * длина пароля. Возвращает текст ошибки по-русски или null, если поле верно.
 */
object ValidateCredentials {

    private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    /** Имя — только при регистрации. */
    fun nameError(name: String): String? =
        if (name.isBlank()) "Введите имя" else null

    fun emailError(email: String): String? = when {
        email.isBlank() -> "Введите почту"
        !EMAIL_REGEX.matches(email.trim()) -> "Проверьте адрес: например, name@mail.ru"
        else -> null
    }

    fun passwordError(password: String): String? = when {
        password.isBlank() -> "Введите пароль"
        password.length < 6 -> "Не менее 6 символов"
        else -> null
    }
}

