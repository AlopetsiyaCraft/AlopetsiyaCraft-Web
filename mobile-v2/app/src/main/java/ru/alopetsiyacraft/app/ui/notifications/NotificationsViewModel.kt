package ru.alopetsiyacraft.app.ui.notifications

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.AlopetsiyaApp
import ru.alopetsiyacraft.app.core.net.NotificationDto
import java.time.Instant

/**
 * Shared by the header bell on every screen (activity-scoped, provided through
 * [LocalNotifications]). The site keeps the last 20 notifications and refreshes
 * them when the panel opens; the same optimistic mark-read flow is used here.
 */
class NotificationsViewModel(application: Application) : AndroidViewModel(application) {
    private val api = (application as AlopetsiyaApp).container.api

    var items by mutableStateOf<List<NotificationDto>>(emptyList())
        private set
    var unread by mutableStateOf(0)
        private set
    var total by mutableStateOf(0)
        private set
    var loading by mutableStateOf(false)
        private set
    var loaded by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    /**
     * Loads the first page. A cached list stays visible while it is refreshed,
     * matching the site, which only shows `Загрузка…` on the first request.
     */
    fun refresh() {
        if (loading) return
        val firstLoad = !loaded
        if (firstLoad) loading = true
        error = null
        viewModelScope.launch {
            runCatching { api.getMobileNotifications(limit = PAGE_SIZE, offset = 0) }
                .onSuccess { data ->
                    items = data.items
                    unread = data.unread
                    total = data.total
                    loaded = true
                }
                .onFailure {
                    // Keep an already-loaded list; only the first-load failure is visible.
                    if (!loaded && items.isEmpty()) {
                        error = "Не удалось загрузить уведомления"
                    }
                }
            loading = false
        }
    }

    fun markAllRead() {
        if (unread == 0) return
        val previousItems = items
        val previousUnread = unread
        val now = Instant.now().toString()
        items = items.map { if (it.isUnread) it.copy(readAt = now) else it }
        unread = 0
        viewModelScope.launch {
            runCatching { api.markNotificationsRead(all = true) }
                .onFailure {
                    items = previousItems
                    unread = previousUnread
                }
        }
    }

    fun markRead(id: Long) {
        val target = items.firstOrNull { it.id == id } ?: return
        if (!target.isUnread) return
        val previousItems = items
        val previousUnread = unread
        val now = Instant.now().toString()
        items = items.map { if (it.id == id) it.copy(readAt = now) else it }
        unread = (unread - 1).coerceAtLeast(0)
        viewModelScope.launch {
            runCatching { api.markNotificationsRead(ids = listOf(id)) }
                .onFailure {
                    items = previousItems
                    unread = previousUnread
                }
        }
    }

    /** Called when the session becomes a guest. */
    fun clear() {
        items = emptyList()
        unread = 0
        total = 0
        loading = false
        loaded = false
        error = null
    }

    private companion object {
        const val PAGE_SIZE = 20
    }
}
