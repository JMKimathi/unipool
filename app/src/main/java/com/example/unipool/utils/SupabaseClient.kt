package com.example.unipool.utils

import com.example.unipool.BuildConfig
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.logging.LogLevel
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import io.ktor.client.engine.okhttp.OkHttp
import kotlin.time.Duration.Companion.seconds

val supabaseUrl = BuildConfig.SUPABASE_URL
val supabaseKey = BuildConfig.SUPABASE_KEY

val supabaseClient = createSupabaseClient(
    supabaseUrl = supabaseUrl,
    supabaseKey = supabaseKey,
) {
    defaultLogLevel = if (BuildConfig.DEBUG) LogLevel.DEBUG else LogLevel.NONE
    requestTimeout = 30.seconds
    httpEngine = OkHttp.create()
    install(Auth)
    install(Postgrest)
    install(Storage)
    install(Realtime)
}
