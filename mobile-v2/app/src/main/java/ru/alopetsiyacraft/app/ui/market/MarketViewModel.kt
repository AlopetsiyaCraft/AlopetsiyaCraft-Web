package ru.alopetsiyacraft.app.ui.market

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import ru.alopetsiyacraft.app.AlopetsiyaApp
import ru.alopetsiyacraft.app.core.net.MobileMarketItemDto
import ru.alopetsiyacraft.app.core.net.MobileMarketCatalogRowDto
import ru.alopetsiyacraft.app.core.net.MobileMarketListingDto
import ru.alopetsiyacraft.app.core.net.MobileMarketOrderDto

data class SellItem(
    val container: String,
    val slot: Int,
    val material: String,
    val title: String,
    val iconUrl: String?,
    val count: Int,
)

data class MarketMainState(
    val snapshot: MarketMainSnapshot,
    val catalog: List<MobileMarketCatalogRowDto>,
    val bld: Long,
)

data class MarketDetailState(
    val snapshot: MarketDetailSnapshot,
    val lots: List<MobileMarketItemDto>,
    val bld: Long,
)

data class MarketMyState(
    val snapshot: MarketMySnapshot,
    val lots: List<MobileMarketItemDto>,
    val activeOrders: List<MobileMarketOrderDto>,
    val bld: Long,
)

class MarketViewModel(application: Application) : AndroidViewModel(application) {
    private val api = (application as AlopetsiyaApp).container.api
    private val json = Json { ignoreUnknownKeys = true }

    var main by mutableStateOf<MarketMainState?>(null)
        private set
    var detail by mutableStateOf<MarketDetailState?>(null)
        private set
    var my by mutableStateOf<MarketMyState?>(null)
        private set
    var sellItems by mutableStateOf<List<SellItem>?>(null)
        private set
    var sellHasSnapshot by mutableStateOf(false)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun loadMain(q: String = "", sort: String = "supply") {
        loading = true
        error = null
        viewModelScope.launch {
            runCatching {
                val dto = api.getMobileMarketMain(q, sort)
                MarketMainState(
                    snapshot = mainSnapshot(dto),
                    catalog = dto.catalog,
                    bld = dto.viewer?.bld ?: 0,
                )
            }.onSuccess { main = it; loading = false }
                .onFailure { error = it.message ?: "Не удалось загрузить маркет"; loading = false }
        }
    }

    fun loadDetail(key: String) {
        loading = true
        error = null
        detail = null
        viewModelScope.launch {
            runCatching {
                val dto = api.getMobileMarketDetail(key)
                val lots = dto.listings.map { it.toMarketItem() }
                MarketDetailState(detailSnapshot(dto), lots, dto.bld)
            }.onSuccess { detail = it; loading = false }
                .onFailure { error = it.message ?: "Не удалось загрузить предмет"; loading = false }
        }
    }

    fun loadMy() {
        loading = true
        error = null
        viewModelScope.launch {
            runCatching {
                val dto = api.getMobileMarketMy()
                MarketMyState(
                    snapshot = mySnapshot(dto),
                    lots = dto.listings.map { it.toMarketItem() },
                    activeOrders = dto.orders.active,
                    bld = dto.bld,
                )
            }.onSuccess { my = it; loading = false }
                .onFailure { error = it.message ?: "Не удалось загрузить мои лоты"; loading = false }
        }
    }

    fun loadSell() {
        loading = true
        error = null
        viewModelScope.launch {
            runCatching {
                val raw = api.getMobileInventoryJson()
                val root = json.parseToJsonElement(raw) as JsonObject
                sellHasSnapshot = (root["hasSnapshot"] as? JsonPrimitive)?.contentOrNull == "true"
                val items = mutableListOf<SellItem>()
                val containers = root["containers"] as? JsonObject ?: JsonObject(emptyMap())
                listOf("main", "armor", "offhand", "enderChest").forEach { container ->
                    val array = containers[container] as? JsonArray ?: return@forEach
                    array.forEachIndexed { slot, element ->
                        val stack = element as? JsonObject ?: return@forEachIndexed
                        val material = ((stack["id"] ?: stack["key"]) as? JsonPrimitive)?.contentOrNull.orEmpty()
                        if (material.isBlank()) return@forEachIndexed
                        val title = (stack["name"] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
                            ?: material.substringAfter(':').replace('_', ' ')
                        val count = (stack["count"] as? JsonPrimitive)?.intOrNull ?: 1
                        val iconUrl = (stack["icon"] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
                        items += SellItem(container, slot, material, title, iconUrl, count)
                    }
                }
                sellItems = items
            }.onSuccess { loading = false }
                .onFailure { error = it.message ?: "Не удалось загрузить инвентарь"; loading = false }
        }
    }

    fun reset() {
        main = null
        detail = null
        my = null
        sellItems = null
        sellHasSnapshot = false
        error = null
    }
}

private fun MobileMarketListingDto.toMarketItem() = MobileMarketItemDto(
    id = id,
    itemKey = itemKey,
    itemName = title,
    count = itemCount,
    priceBld = priceBld,
    seller = sellerNickname,
    sellerSkinUrl = sellerSkinUrl,
    createdAt = createdAt,
    icon = icon,
    isOwn = isOwn,
    canBuy = canBuy,
)
