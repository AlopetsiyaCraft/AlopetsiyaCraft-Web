package ru.alopetsiyacraft.app.core.net

import android.content.Context
import android.util.Log
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Persistent OkHttp cookie jar. NextAuth session cookies survive app restarts,
 * so a logged-in user is not asked to log in again on launch.
 *
 * SharedPreferences is used deliberately: CookieJar is synchronous, while
 * DataStore is not. Base URL uses DataStore; cookies use the equivalent
 * synchronous store.
 */
class PersistentCookieJar(context: Context) : CookieJar {
    private val prefs = context.getSharedPreferences("alopetsiya_cookies", Context.MODE_PRIVATE)
    private val cookies = CopyOnWriteArrayList<Cookie>()

    init {
        restore()
    }

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        if (cookies.isEmpty()) return
        for (cookie in cookies) {
            this.cookies.removeAll {
                it.name == cookie.name && it.domain == cookie.domain && it.path == cookie.path
            }
            if (cookie.expiresAt > System.currentTimeMillis()) {
                this.cookies.add(cookie)
            }
        }
        persist()
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val now = System.currentTimeMillis()
        val valid = cookies.filter { it.expiresAt > now && it.matches(url) }
        if (valid.size != cookies.size) {
            cookies.removeAll { it.expiresAt <= now }
            persist()
        }
        return valid
    }

    fun clear() {
        cookies.clear()
        prefs.edit().clear().apply()
    }

    fun hasSessionCookie(): Boolean = cookies.any {
        it.name.contains("session-token") && it.expiresAt > System.currentTimeMillis()
    }

    private fun persist() {
        val encoded = cookies.joinToString("\n") { c ->
            listOf(
                c.name,
                c.value,
                c.domain,
                c.path,
                c.expiresAt.toString(),
                if (c.secure) "1" else "0",
                if (c.httpOnly) "1" else "0",
            ).joinToString("\u001F")
        }
        prefs.edit().putString(KEY_COOKIES, encoded).apply()
    }

    private fun restore() {
        val raw = prefs.getString(KEY_COOKIES, null) ?: return
        for (line in raw.lineSequence()) {
            if (line.isBlank()) continue
            val parts = line.split("\u001F")
            if (parts.size < 7) continue
            try {
                val built = Cookie.Builder()
                    .name(parts[0])
                    .value(parts[1])
                    .domain(parts[2])
                    .path(parts[3])
                    .expiresAt(parts[4].toLong())
                    .apply {
                        if (parts[5] == "1") secure()
                        if (parts[6] == "1") httpOnly()
                    }
                    .build()
                if (built.expiresAt > System.currentTimeMillis()) cookies.add(built)
            } catch (e: Exception) {
                Log.w("CookieJar", "Bad persisted cookie", e)
            }
        }
    }

    private companion object {
        const val KEY_COOKIES = "cookies"
    }
}
