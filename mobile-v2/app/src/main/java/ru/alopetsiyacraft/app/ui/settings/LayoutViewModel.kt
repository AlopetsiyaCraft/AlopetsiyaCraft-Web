package ru.alopetsiyacraft.app.ui.settings

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.AlopetsiyaApp
import ru.alopetsiyacraft.app.core.net.ProfileLayoutItemDto

class LayoutViewModel(application: Application) : AndroidViewModel(application) {
    private val api = (application as AlopetsiyaApp).container.api

    var layout by mutableStateOf<List<ProfileLayoutItemDto>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun load(nick: String) {
        loading = true
        error = null
        viewModelScope.launch {
            runCatching { api.getMobileProfile(nick).layout }
                .onSuccess {
                    layout = it
                    loading = false
                }
                .onFailure {
                    error = it.message ?: "Не удалось загрузить раскладку"
                    loading = false
                }
        }
    }
}
