package ru.alopetsiyacraft.app.ui.shop

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.AlopetsiyaApp
import ru.alopetsiyacraft.app.core.net.DailyPrizeDto
import ru.alopetsiyacraft.app.core.net.ShopOrderDto
import ru.alopetsiyacraft.app.core.net.ShopProductDto
import java.time.Instant

data class ShopProductView(
    val id: Long,
    val title: String,
    val description: String,
    val category: String,
    val icon: String,
    val priceBld: Long,
    val kind: String,
    val maxPerUser: Int?,
    val casePrizes: List<ShopPrize>,
)

data class ShopPrize(val label: String, val chance: Double)

data class ShopState(
    val products: List<ShopProductView>,
    val orders: List<ShopOrderDto>,
    val purchaseCounts: Map<Long, Int>,
    val bld: Long,
    val chips: Long,
    val nextSpinAt: Long?,
    val prizes: List<DailyPrizeDto>,
)

class ShopViewModel(application: Application) : AndroidViewModel(application) {
    private val api = (application as AlopetsiyaApp).container.api
    var state by mutableStateOf<ShopState?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun load() {
        loading = true
        error = null
        viewModelScope.launch {
            runCatching {
                val products = async { api.getMobileShopProducts() }
                val shopState = async { api.getMobileShopState() }
                val orderRows = loadAllOrders()
                val productRows = products.await()
                val stateRow = shopState.await()
                val counts = buildMap {
                    orderRows
                        .filter { it.productId != null && it.status in setOf("pending", "delivered") }
                        .forEach { order ->
                            val id = order.productId ?: return@forEach
                            put(id, (get(id) ?: 0) + 1)
                        }
                }
                ShopState(
                    products = productRows.map(::toProductView),
                    orders = orderRows,
                    purchaseCounts = counts,
                    bld = stateRow.bld,
                    chips = stateRow.chips,
                    nextSpinAt = if (stateRow.dailySpin.available) {
                        null
                    } else {
                        stateRow.dailySpin.nextAt?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() }
                    },
                    prizes = stateRow.dailySpin.prizes,
                )
            }.onSuccess {
                state = it
                loading = false
            }.onFailure {
                error = it.message ?: "Не удалось загрузить магазин"
                loading = false
            }
        }
    }

    fun applyPurchase(bld: Long, order: ShopOrderDto, productId: Long) {
        val current = state ?: return
        state = current.copy(
            bld = bld,
            orders = listOf(order) + current.orders,
            purchaseCounts = current.purchaseCounts + (productId to ((current.purchaseCounts[productId] ?: 0) + 1)),
        )
    }

    fun applySpin(bld: Long, chips: Long, nextSpinAt: Long) {
        val current = state ?: return
        state = current.copy(bld = bld, chips = chips, nextSpinAt = nextSpinAt)
    }

    private suspend fun loadAllOrders(): List<ShopOrderDto> {
        val all = mutableListOf<ShopOrderDto>()
        var offset = 0
        var total = Int.MAX_VALUE
        while (offset < total) {
            val page = api.getMobileShopOrders(limit = 50, offset = offset)
            all += page.orders
            total = page.total
            if (page.orders.isEmpty()) break
            offset += page.orders.size
        }
        return all
    }

    private fun toProductView(product: ShopProductDto) = ShopProductView(
        id = product.id,
        title = product.name,
        description = product.description,
        category = product.category.ifBlank { "custom" },
        icon = product.icon.ifBlank { "📦" },
        priceBld = product.priceBld,
        kind = product.kind,
        maxPerUser = product.maxPerUser,
        casePrizes = product.casePrizes.map { ShopPrize(it.label, it.chance) },
    )
}
