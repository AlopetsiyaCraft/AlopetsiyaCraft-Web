package ru.alopetsiyacraft.app.ui.inventory

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.AlopetsiyaApp
import ru.alopetsiyacraft.app.core.net.MobileInventoryDto

class InventoryViewModel(application: Application) : AndroidViewModel(application) {
    private val api = (application as AlopetsiyaApp).container.api

    var data by mutableStateOf<MobileInventoryDto?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    /** Loads the last snapshot once; [force] is used by the retry button. */
    fun load(force: Boolean = false) {
        if (loading) return
        if (data != null && !force) return
        loading = true
        error = null
        viewModelScope.launch {
            runCatching { api.getMobileInventory() }
                .onSuccess { data = it }
                .onFailure { error = it.message ?: "Не удалось загрузить инвентарь" }
            loading = false
        }
    }
}
