package ru.alopetsiyacraft.app.core.net

import kotlinx.serialization.Serializable

/** GET /api/mobile/wallet — balances plus one page of ledger entries. */
@Serializable
data class MobileWalletDto(
    val bld: Long = 0,
    val chips: Long = 0,
    val entries: List<MobileWalletEntryDto> = emptyList(),
    val total: Int = 0,
)

@Serializable
data class MobileWalletEntryDto(
    val id: Long = 0,
    /** "bld" | "chips" */
    val currency: String = "bld",
    val amount: Long = 0,
    val balanceAfter: Long = 0,
    val reason: String = "",
    val createdAt: String = "",
)

@Serializable
data class WalletExchangeRequest(
    /** "bld" | "chips" — what the user gives away. */
    val from: String,
    val amount: Long,
)

/** POST /api/wallet/exchange returns the new balances. */
@Serializable
data class WalletExchangeResponse(
    val bld: Long = 0,
    val chips: Long = 0,
    val error: String? = null,
)
