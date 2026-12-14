package tn.transportitn.app.data.data_sources.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import tn.transportitn.app.domain.models.Ticket

class TicketLocalDataSource(context: Context) {
    private val prefs = context.getSharedPreferences("transportitn_tickets_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getSavedTickets(): List<Ticket> {
        val json = prefs.getString("saved_tickets_json", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<Ticket>>() {}.type
            gson.fromJson<List<Ticket>>(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveTickets(tickets: List<Ticket>) {
        try {
            val json = gson.toJson(tickets)
            prefs.edit().putString("saved_tickets_json", json).apply()
        } catch (_: Exception) {
            // Ignore
        }
    }
}
