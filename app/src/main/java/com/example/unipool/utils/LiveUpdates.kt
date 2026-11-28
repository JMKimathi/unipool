package com.example.unipool.utils

import android.util.Log
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

// Calls onChange whenever a row in the table is inserted, updated or deleted.
// Pass column/value to only hear about rows where column = value.
fun CoroutineScope.listenToTable(
    channelName: String,
    tableName: String,
    column: String? = null,
    value: String? = null,
    onChange: () -> Unit
): RealtimeChannel {
    val channel = supabaseClient.channel(channelName)
    channel.postgresChangeFlow<PostgresAction>(schema = "public") {
        table = tableName
        if (column != null && value != null) {
            filter(column, FilterOperator.EQ, value)
        }
    }.onEach { onChange() }.launchIn(this)

    launch {
        try {
            channel.subscribe()
        } catch (e: Exception) {
            Log.e("LiveUpdates", "Could not subscribe to $tableName: ${e.message}")
        }
    }
    return channel
}

fun stopListening(channel: RealtimeChannel?) {
    if (channel == null) return
    CoroutineScope(Dispatchers.IO).launch {
        runCatching { supabaseClient.realtime.removeChannel(channel) }
    }
}
