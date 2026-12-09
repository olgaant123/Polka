package com.example.polka.data

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.json.Json

/**
 * Спринт 3: единый клиент Supabase на всё приложение.
 *
 * URL и anon-ключ — Project Settings → API консоли Supabase (руководство
 * по настройке, листинг 3). Anon-ключ не секрет при включённом RLS,
 * но в репозиторий его не публикуем. К полю Postgrest добавился serializer
 * с ignoreUnknownKeys: облако возвращает служебные колонки (created_at,
 * updated_at), которых нет в наших @Serializable-моделях.
 */
object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://hvnvazemfcfvwzmqziqp.supabase.co",  // свой URL
        supabaseKey = "sb_publishable_ov6ij69bMF8cE4WcZJrGJQ_CJeqeJwx",              // свой anon-ключ
    ) {
        install(Auth)
        install(Postgrest) {
            serializer = KotlinXSerializer(Json { ignoreUnknownKeys = true })
        }
    }
}

