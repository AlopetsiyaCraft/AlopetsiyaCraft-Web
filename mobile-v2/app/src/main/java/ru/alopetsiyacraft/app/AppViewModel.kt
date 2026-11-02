package ru.alopetsiyacraft.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.core.net.MeDto
import ru.alopetsiyacraft.app.core.net.SessionState

class AppViewModel(application: Application) : AndroidViewModel(application) {
    val container = (application as AlopetsiyaApp).container
    private val api = container.api

    var session by mutableStateOf(SessionState())
        private set
    var me by mutableStateOf<MeDto?>(null)
        private set
    var sessionReady by mutableStateOf(false)
        private set
    var baseUrl by mutableStateOf(container.baseUrlStore.current)
        private set

    init {
        viewModelScope.launch {
            runCatching { container.baseUrlStore.load() }
            baseUrl = container.baseUrlStore.current
            refreshSession()
        }
    }

    fun refreshSession() {
        viewModelScope.launch {
            session = runCatching { api.getSession() }.getOrDefault(SessionState())
            me = if (session.isLoggedIn) {
                runCatching { api.getMe() }.getOrNull()
            } else {
                null
            }
            sessionReady = true
        }
    }

    suspend fun login(nickname: String, password: String): Result<SessionState> {
        return runCatching {
            val result = api.login(nickname.trim(), password)
            session = result
            sessionReady = true
            me = runCatching { api.getMe() }.getOrNull()
            result
        }
    }

    suspend fun register(nickname: String, password: String): Result<SessionState> {
        return runCatching {
            api.register(nickname.trim(), password)
            val result = api.login(nickname.trim(), password)
            session = result
            sessionReady = true
            me = runCatching { api.getMe() }.getOrNull()
            result
        }
    }

    fun logout() {
        viewModelScope.launch {
            runCatching { api.signOut() }
            session = SessionState()
            me = null
        }
    }

    suspend fun setBaseUrl(value: String): Result<Unit> {
        return runCatching {
            container.baseUrlStore.set(value)
            baseUrl = container.baseUrlStore.current
            session = api.getSession()
            me = if (session.isLoggedIn) runCatching { api.getMe() }.getOrNull() else null
        }
    }
}
