package com.example.unipool.utils

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.logging.LogLevel
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import io.ktor.client.engine.okhttp.OkHttp
import kotlin.time.Duration.Companion.seconds

val supabaseUrl = "https://ygwgcwptipwwsauoypvz.supabase.co"
val supabaseKey =
    "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Inlnd2djd3B0aXB3d3NhdW95cHZ6Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTA2MDQzMjEsImV4cCI6MjA2NjE4MDMyMX0.JM7Kq1Fa67q2RLsT5KcXdy5K4jONS8sT0Hf8VHI16hU"

val supabaseClient = createSupabaseClient(
    supabaseUrl = supabaseUrl,
    supabaseKey = supabaseKey,
) {
    defaultLogLevel = LogLevel.DEBUG
    requestTimeout = 30.seconds
    httpEngine = OkHttp.create()
    install(Auth)
    install(Postgrest)
    install(Storage)
    install(Realtime)
}
