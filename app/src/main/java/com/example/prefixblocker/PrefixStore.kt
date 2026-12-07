package com.example.prefixblocker

import android.content.Context

object PrefixStore {
    private const val PREF = "prefixes"
    private const val KEY = "list"

    /** Chuẩn hoá số: bỏ ký tự thừa, +84xxxx -> 0xxxx */
    fun normalize(raw: String): String {
        var s = raw.filter { it.isDigit() || it == '+' }
        if (s.startsWith("+84")) s = "0" + s.substring(3)
        else if (s.startsWith("0084")) s = "0" + s.substring(4)
        return s.filter { it.isDigit() }
    }

    fun getAll(ctx: Context): List<String> =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getStringSet(KEY, emptySet())!!.toList().sorted()

    fun add(ctx: Context, prefix: String): Boolean {
        val p = normalize(prefix)
        if (p.length < 3) return false
        val sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val set = sp.getStringSet(KEY, emptySet())!!.toMutableSet()
        set.add(p)
        sp.edit().putStringSet(KEY, set).apply()
        return true
    }

    fun remove(ctx: Context, prefix: String) {
        val sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val set = sp.getStringSet(KEY, emptySet())!!.toMutableSet()
        set.remove(prefix)
        sp.edit().putStringSet(KEY, set).apply()
    }

    fun isBlocked(ctx: Context, number: String): Boolean {
        val n = normalize(number)
        if (n.isEmpty()) return false
        return getAll(ctx).any { n.startsWith(it) }
    }
}
