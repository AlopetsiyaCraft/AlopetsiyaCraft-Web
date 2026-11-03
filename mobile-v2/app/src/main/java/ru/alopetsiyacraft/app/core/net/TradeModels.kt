package ru.alopetsiyacraft.app.core.net

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class MobileMarketItemDto(
    val id: Long = 0,
    val itemKey: String = "",
    val itemName: String = "",
    val count: Int = 1,
    val priceBld: Long = 0,
    val seller: String = "",
    val sellerSkinUrl: String? = null,
    val createdAt: String = "",
    val icon: String? = null,
    val isOwn: Boolean = false,
    val canBuy: Boolean = false,
)

@Serializable
data class TradeActionResponse(
    val message: String? = null,
    val error: String? = null,
    val bld: Long? = null,
    val status: String? = null,
    val orderId: Long? = null,
    val listingId: Long? = null,
    val soldTo: String? = null,
    val refundedBld: Long? = null,
    val refundBld: Long? = null,
    val feeBld: Long? = null,
    val sellerGain: Long? = null,
)

@Serializable
data class MarketListingRequest(
    val container: String,
    val slot: Int,
    val priceBld: Int,
)

@Serializable
data class MarketOrderRequest(val itemKey: String, val priceBld: Int)

@Serializable
data class ShopBuyRequest(val productId: Long)

@Serializable
data class ShopOrderDto(
    val id: Long = 0,
    val productId: Long? = null,
    val title: String = "",
    val kind: String = "",
    val priceBld: Long = 0,
    val status: String = "",
    val createdAt: String = "",
    val error: String? = null,
)

@Serializable
data class ShopRewardDto(
    val label: String? = null,
    val kind: String = "",
)

@Serializable
data class ShopBuyResponse(
    val bld: Long? = null,
    val chips: Long? = null,
    val order: ShopOrderDto? = null,
    val reward: ShopRewardDto? = null,
    val error: String? = null,
)

@Serializable
data class DailySpinResponse(
    val index: Int = 0,
    val kind: String = "",
    val amount: Int = 0,
    val bld: Long = 0,
    val chips: Long = 0,
    val nextSpinAt: Long = 0,
    val error: String? = null,
)

/* ------------------------------------------------------------------ */
/* Market JSON API                                                     */
/* ------------------------------------------------------------------ */

@Serializable
data class MobileMarketListingDto(
    val id: Long = 0,
    val itemKey: String = "",
    val sellerId: Long = 0,
    val sellerNickname: String = "",
    val sellerSkinUrl: String? = null,
    val title: String = "",
    val icon: String? = null,
    val itemCount: Int = 1,
    val priceBld: Long = 0,
    val createdAt: String = "",
    val isOwn: Boolean = false,
    val canBuy: Boolean = false,
    val canCancel: Boolean = false,
)

@Serializable
data class MobileMarketOrderDto(
    val id: Long = 0,
    val itemKey: String = "",
    val userId: Long = 0,
    val nickname: String = "",
    val title: String = "",
    val icon: String? = null,
    val priceBld: Long = 0,
    val status: String = "",
    val createdAt: String = "",
    val isOwn: Boolean = false,
    val canCancel: Boolean = false,
)

@Serializable
data class MobileMarketSaleDto(
    val id: Long = 0,
    val itemKey: String = "",
    val title: String = "",
    val icon: String? = null,
    val sellerId: Long = 0,
    val sellerNickname: String = "",
    val buyerId: Long = 0,
    val buyerNickname: String = "",
    val priceBld: Long = 0,
    val feeBld: Long = 0,
    val createdAt: String = "",
    val role: String = "",
    val counterparty: String = "",
    val amountBld: Long = 0,
)

@Serializable
data class MobileMarketStatsDto(
    val listingTotal: Int = 0,
    val orderTotal: Int = 0,
    val recentSalesCount: Int = 0,
    val averageSale: Long = 0,
    val volume: Long = 0,
)

@Serializable
data class MobileMarketCatalogRowDto(
    val itemKey: String = "",
    val title: String = "",
    val icon: String? = null,
    val material: String = "",
    val supply: Int = 0,
    val floor: Long = 0,
    val lastSale: Long? = null,
    val demand: Int = 0,
)

@Serializable
data class MobileMarketRecentSaleDto(
    val id: Long = 0,
    val itemKey: String = "",
    val title: String = "",
    val icon: String? = null,
    val sellerNickname: String = "",
    val buyerNickname: String = "",
    val priceBld: Long = 0,
    val createdAt: String = "",
)

@Serializable
data class MobileMarketMainDto(
    val q: String = "",
    val sort: String = "supply",
    val stats: MobileMarketStatsDto = MobileMarketStatsDto(),
    val catalog: List<MobileMarketCatalogRowDto> = emptyList(),
    val recentSales: List<MobileMarketRecentSaleDto> = emptyList(),
    val viewer: MobileMarketViewerDto? = null,
)

@Serializable
data class MobileMarketViewerDto(val bld: Long = 0)

@Serializable
data class MobileMarketDetailDto(
    val itemKey: String = "",
    val name: String = "",
    val icon: String? = null,
    val material: String = "",
    val category: String? = null,
    val description: String? = null,
    val activeListingCount: Int = 0,
    val floorPrice: Long? = null,
    val lastSalePrice: Long? = null,
    val averagePrice: Long? = null,
    val maxPrice: Long? = null,
    val bestOrderPrice: Long? = null,
    val feePercent: Int = 5,
    val bld: Long = 0,
    val listings: List<MobileMarketListingDto> = emptyList(),
    val sales: List<MobileMarketSaleDto> = emptyList(),
    val orders: List<MobileMarketOrderDto> = emptyList(),
)

@Serializable
data class MobileMarketMyOrdersDto(
    val active: List<MobileMarketOrderDto> = emptyList(),
    val cancelled: List<MobileMarketOrderDto> = emptyList(),
)

@Serializable
data class MobileMarketMyCountsDto(
    val activeListings: Int = 0,
    val activeOrders: Int = 0,
    val cancelledOrders: Int = 0,
    val sold: Int = 0,
    val bought: Int = 0,
)

@Serializable
data class MobileMarketMyDto(
    val bld: Long = 0,
    val listings: List<MobileMarketListingDto> = emptyList(),
    val orders: MobileMarketMyOrdersDto = MobileMarketMyOrdersDto(),
    val sales: List<MobileMarketSaleDto> = emptyList(),
    val totalEarned: Long = 0,
    val totalSpent: Long = 0,
    val counts: MobileMarketMyCountsDto = MobileMarketMyCountsDto(),
)

/* ------------------------------------------------------------------ */
/* Shop JSON API                                                       */
/* ------------------------------------------------------------------ */

@Serializable
data class ShopProductDto(
    val id: Long = 0,
    val name: String = "",
    val description: String = "",
    val priceChips: Long? = null,
    val priceBld: Long = 0,
    val imageUrl: String? = null,
    val kind: String = "",
    val icon: String = "",
    val category: String = "",
    val maxPerUser: Int? = null,
    val casePrizes: List<ShopCasePrizeDto> = emptyList(),
)

@Serializable
data class ShopCasePrizeDto(
    val label: String = "",
    val chance: Double = 0.0,
)

@Serializable
data class DailyPrizeDto(
    val index: Int = 0,
    val kind: String = "",
    val amount: Int = 0,
    val label: String = "",
    val weight: Int = 0,
)

@Serializable
data class DailySpinStateDto(
    val available: Boolean = false,
    val nextAt: String? = null,
    val streak: Int? = null,
    val prizes: List<DailyPrizeDto> = emptyList(),
)

@Serializable
data class ShopStateDto(
    val bld: Long = 0,
    val chips: Long = 0,
    val dailySpin: DailySpinStateDto = DailySpinStateDto(),
)

@Serializable
data class ShopOrdersDto(
    val orders: List<ShopOrderDto> = emptyList(),
    val total: Int = 0,
    val totalSpent: Long = 0,
    val limit: Int = 50,
    val offset: Int = 0,
)
