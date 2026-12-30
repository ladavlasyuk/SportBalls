package com.sportballs.app.mkwsmz.entry

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.routeStore by preferencesDataStore(name = "entry_routes")

internal class RouteStorage(private val store: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.routeStore)
    private val ticketKey = stringPreferencesKey("route_ticket")
    private val addressKey = stringPreferencesKey("last_page_address")

    suspend fun resolve(fetch: suspend () -> String?): EntryRoute {
        storedAddress()?.let { return EntryRoute.Web(it) }
        val payload = fetch()
        if (payload.isNullOrBlank()) return EntryRoute.Retry
        val landing = parseDestination(payload) ?: return EntryRoute.Game
        rememberLanding(landing)
        return EntryRoute.Web(landing.address)
    }

    private suspend fun storedAddress(): String? {
        val values = store.data.first()
        return values[addressKey]?.takeIf { it.isNotBlank() }
    }

    private suspend fun rememberLanding(landing: Destination) {
        store.edit { values ->
            val ticket = landing.ticket
            if (ticket == null) values.remove(ticketKey) else values[ticketKey] = ticket
            values[addressKey] = landing.address
        }
    }
}

internal sealed interface EntryRoute {
    data class Web(val address: String) : EntryRoute
    data object Game : EntryRoute
    data object Retry : EntryRoute
}
