package ru.alopetsiyacraft.app.ui.market

import ru.alopetsiyacraft.app.core.net.MobileMarketDetailDto
import ru.alopetsiyacraft.app.core.net.MobileMarketMainDto
import ru.alopetsiyacraft.app.core.net.MobileMarketMyDto
import ru.alopetsiyacraft.app.core.net.MobileMarketSaleDto
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class MarketStat(val label: String, val value: String)

data class MarketSaleView(
    val title: String,
    val itemKey: String,
    val iconUrl: String?,
    val seller: String,
    val buyer: String,
    val priceBld: Long,
    val dateText: String,
    val counterparty: String = "",
    val soldByMe: Boolean? = null,
)

data class MarketMainSnapshot(
    val stats: List<MarketStat>,
    val sales: List<MarketSaleView>,
)

data class MarketDetailSnapshot(
    val title: String,
    val itemKey: String,
    val material: String,
    val iconUrl: String?,
    val stats: List<MarketStat>,
    val sales: List<MarketSaleView>,
    val orderCount: Int,
    val bestOrder: Long?,
)

data class MarketMySnapshot(
    val stats: List<MarketStat>,
    val lotsEmptyText: String?,
    val ordersEmptyText: String?,
    val historyEmptyText: String?,
    val saleRows: List<MarketSaleView>,
)

fun mainSnapshot(dto: MobileMarketMainDto): MarketMainSnapshot =
    MarketMainSnapshot(
        stats = listOf(
            MarketStat("Лотов", dto.stats.listingTotal.toString()),
            MarketStat("Заявок", dto.stats.orderTotal.toString()),
            MarketStat("Сделок (лента)", dto.stats.recentSalesCount.toString()),
            MarketStat("Средняя сделка", if (dto.stats.averageSale > 0) "${dto.stats.averageSale} BLD" else "—"),
        ),
        sales = dto.recentSales.map { sale ->
            MarketSaleView(
                title = sale.title,
                itemKey = sale.itemKey,
                iconUrl = sale.icon,
                seller = sale.sellerNickname,
                buyer = sale.buyerNickname,
                priceBld = sale.priceBld,
                dateText = saleDate(sale.createdAt),
            )
        },
    )

fun detailSnapshot(dto: MobileMarketDetailDto): MarketDetailSnapshot =
    MarketDetailSnapshot(
        title = dto.name,
        itemKey = dto.itemKey,
        material = dto.material,
        iconUrl = dto.icon,
        stats = listOf(
            MarketStat("Минимальная цена", dto.floorPrice?.let { "$it BLD" } ?: "—"),
            MarketStat("Последняя сделка", dto.lastSalePrice?.let { "$it BLD" } ?: "—"),
            MarketStat("Средняя", dto.averagePrice?.let { "$it BLD" } ?: "—"),
            MarketStat("Максимум", dto.maxPrice?.let { "$it BLD" } ?: "—"),
        ),
        sales = dto.sales.map(::saleView),
        orderCount = dto.orders.size,
        bestOrder = dto.bestOrderPrice,
    )

fun mySnapshot(dto: MobileMarketMyDto): MarketMySnapshot =
    MarketMySnapshot(
        stats = listOf(
            MarketStat("Активных лотов", dto.counts.activeListings.toString()),
            MarketStat("Активных заявок", dto.counts.activeOrders.toString()),
            MarketStat("Заработано", "${dto.totalEarned} BLD"),
            MarketStat("Потрачено", "${dto.totalSpent} BLD"),
        ),
        lotsEmptyText = if (dto.listings.isEmpty()) "Активных лотов нет." else null,
        ordersEmptyText = if (dto.orders.active.isEmpty()) "Активных заявок нет." else null,
        historyEmptyText = if (dto.sales.isEmpty()) "Сделок пока не было." else null,
        saleRows = dto.sales.map { sale ->
            val sold = sale.role == "sold"
            MarketSaleView(
                title = sale.title,
                itemKey = sale.itemKey,
                iconUrl = sale.icon,
                seller = if (sold) "" else sale.sellerNickname,
                buyer = if (sold) sale.buyerNickname else "",
                priceBld = sale.amountBld,
                dateText = saleDate(sale.createdAt),
                counterparty = sale.counterparty,
                soldByMe = sold,
            )
        },
    )

private fun saleView(sale: MobileMarketSaleDto): MarketSaleView =
    MarketSaleView(
        title = sale.title,
        itemKey = sale.itemKey,
        iconUrl = sale.icon,
        seller = sale.sellerNickname,
        buyer = sale.buyerNickname,
        priceBld = sale.priceBld,
        dateText = saleDateTime(sale.createdAt),
    )

private fun saleDate(iso: String): String = runCatching {
    Instant.parse(iso).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
}.getOrDefault("")

private fun saleDateTime(iso: String): String = runCatching {
    Instant.parse(iso).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm:ss"))
}.getOrDefault("")
