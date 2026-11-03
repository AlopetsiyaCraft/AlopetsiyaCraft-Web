package ru.alopetsiyacraft.app.ui.wallet

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import ru.alopetsiyacraft.app.AlopetsiyaApp
import ru.alopetsiyacraft.app.core.net.ApiError
import ru.alopetsiyacraft.app.core.net.ApiException
import ru.alopetsiyacraft.app.core.net.MobileWalletEntryDto

enum class WalletDirection(val apiValue: String) {
    BLD_TO_CHIPS("bld"),
    CHIPS_TO_BLD("chips"),
}

data class WalletState(
    val bld: Long,
    val chips: Long,
    val entries: List<MobileWalletEntryDto>,
    val total: Int,
)

data class WalletPreview(
    val label: String,
    val value: Long,
    val unit: String,
)

class WalletViewModel(application: Application) : AndroidViewModel(application) {
    private val api = (application as AlopetsiyaApp).container.api

    var state by mutableStateOf<WalletState?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    var page by mutableStateOf(0)
        private set
    var direction by mutableStateOf(WalletDirection.BLD_TO_CHIPS)
        private set
    var amount by mutableStateOf("")
        private set
    var busy by mutableStateOf(false)
        private set
    var exchangeError by mutableStateOf<String?>(null)
        private set
    var exchangeSuccess by mutableStateOf<String?>(null)
        private set

    private var loadJob: Job? = null
    val pageSize = 20

    val amountValue: Long get() = amount.toLongOrNull() ?: 0L
    val valid: Boolean get() = amountValue > 0L

    val totalPages: Int
        get() = ((state?.total ?: 0) + pageSize - 1) / pageSize

    val canGoBack: Boolean get() = page > 0
    val canGoForward: Boolean get() = page + 1 < totalPages

    /** Site rules: 25 chips per BLD, chips→BLD only in whole 25-chip packs. */
    val preview: WalletPreview?
        get() {
            val num = amountValue
            if (num <= 0L) return null
            return when (direction) {
                WalletDirection.BLD_TO_CHIPS -> WalletPreview(
                    label = "Фишек получишь",
                    value = num * 25,
                    unit = "фишек",
                )
                WalletDirection.CHIPS_TO_BLD -> {
                    val bld = num / 25
                    if (bld == 0L) {
                        WalletPreview(label = "Минимум для обмена", value = 25, unit = "фишек")
                    } else {
                        WalletPreview(label = "Болдов получишь", value = bld, unit = "BLD")
                    }
                }
            }
        }

    fun ensureLoaded() {
        if (state == null && !loading) load(0)
    }

    fun reset() {
        loadJob?.cancel()
        state = null
        loading = false
        error = null
        page = 0
        direction = WalletDirection.BLD_TO_CHIPS
        amount = ""
        busy = false
        exchangeError = null
        exchangeSuccess = null
    }

    fun retry() {
        load(page * pageSize)
    }

    fun goToPage(target: Int) {
        if (target < 0 || target >= totalPages || target == page) return
        exchangeError = null
        exchangeSuccess = null
        load(target * pageSize)
    }

    fun selectDirection(value: WalletDirection) {
        if (direction == value) return
        direction = value
        exchangeError = null
        exchangeSuccess = null
    }

    fun updateAmount(value: String) {
        val digits = value.filter { it.isDigit() }.take(9)
        if (digits == amount) return
        amount = digits
        exchangeError = null
        exchangeSuccess = null
    }

    fun submit() {
        if (!valid || busy) return
        val num = amountValue
        val from = direction
        busy = true
        exchangeError = null
        exchangeSuccess = null
        viewModelScope.launch {
            runCatching { api.exchangeWallet(from.apiValue, num) }
                .onSuccess { result ->
                    val current = state
                    if (current != null) {
                        state = current.copy(bld = result.bld, chips = result.chips)
                    } else {
                        state = WalletState(result.bld, result.chips, emptyList(), 0)
                    }
                    exchangeSuccess = when (from) {
                        WalletDirection.BLD_TO_CHIPS ->
                            "Обменяно ${formatWalletAmount(num)} BLD → ${formatWalletAmount(num * 25)} фишек"
                        WalletDirection.CHIPS_TO_BLD -> {
                            val spent = (num / 25) * 25
                            "Обменяно ${formatWalletAmount(spent)} фишек → ${formatWalletAmount(num / 25)} BLD"
                        }
                    }
                    amount = ""
                    busy = false
                    // Refresh the ledger and both balances from the server.
                    load(0)
                }
                .onFailure {
                    exchangeError = errorText(it)
                    busy = false
                }
        }
    }

    private fun load(offset: Int) {
        loadJob?.cancel()
        loading = true
        error = null
        loadJob = viewModelScope.launch {
            runCatching { api.getMobileWallet(limit = pageSize, offset = offset) }
                .onSuccess { wallet ->
                    page = offset / pageSize
                    state = WalletState(
                        bld = wallet.bld,
                        chips = wallet.chips,
                        entries = wallet.entries,
                        total = wallet.total,
                    )
                    loading = false
                }
                .onFailure {
                    error = errorText(it)
                    loading = false
                }
        }
    }

    private fun errorText(throwable: Throwable): String {
        if (throwable is ApiException) {
            val apiError = runCatching {
                api.json.decodeFromString<ApiError>(throwable.body).error
            }.getOrNull()
            if (!apiError.isNullOrBlank()) return apiError
            if (throwable.status == 401) return "Необходима авторизация"
        }
        return throwable.message ?: "Не удалось загрузить кошелёк"
    }
}
