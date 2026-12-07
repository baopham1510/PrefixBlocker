package com.example.prefixblocker

import android.content.Context

object BlockLog {
    private const val PREF = "blocklog"
    private const val KEY = "entries"
    private const val MAX = 500

    data class Entry(val time: Long, val number: String, val prefix: String)

    @Synchronized
    fun add(ctx: Context, number: String, prefix: String) {
        val sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val old = sp.getString(KEY, "") ?: ""
        val line = "${System.currentTimeMillis()}|$number|$prefix"
        val lines = (listOf(line) + old.split("\n").filter { it.isNotBlank() }).take(MAX)
        sp.edit().putString(KEY, lines.joinToString("\n")).commit()
    }

    @Synchronized
    fun getAll(ctx: Context): List<Entry> {
        val raw = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getString(KEY, "") ?: ""
        return raw.split("\n").mapNotNull { line ->
            val p = line.split("|")
            val t = p.getOrNull(0)?.toLongOrNull()
            if (p.size >= 3 && t != null) Entry(t, p[1], p[2]) else null
        }
    }

    @Synchronized
    fun clear(ctx: Context) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().remove(KEY).commit()
    }
}
