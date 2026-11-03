package ru.alopetsiyacraft.app.core.net

import kotlinx.serialization.Serializable

/**
 * `GET /api/mobile/inventory` (docs/api/mobile-contracts.md §4).
 *
 * Container arrays keep the in-game slot order and may contain `null` for an
 * empty slot: main 36, armor 4 (0 boots … 3 helmet), offhand 1, ender chest 27.
 */
@Serializable
data class MobileInventoryEnchantmentDto(
    val id: String = "",
    val lvl: Int = 1,
    val name: String? = null,
)

@Serializable
data class MobileInventoryItemDto(
    val slot: Int = 0,
    val key: String = "",
    val name: String = "",
    val count: Int = 1,
    val icon: String? = null,
    val lore: List<String> = emptyList(),
    val damage: Int? = null,
    val maxDamage: Int? = null,
    val enchantments: List<MobileInventoryEnchantmentDto> = emptyList(),
)

@Serializable
data class MobileInventoryContainersDto(
    val main: List<MobileInventoryItemDto?> = List(36) { null },
    val armor: List<MobileInventoryItemDto?> = List(4) { null },
    val offhand: List<MobileInventoryItemDto?> = List(1) { null },
    val enderChest: List<MobileInventoryItemDto?> = List(27) { null },
)

@Serializable
data class MobileInventoryDto(
    val nickname: String = "",
    val displayNickname: String = "",
    val updatedAt: String? = null,
    val hasSnapshot: Boolean = false,
    val containers: MobileInventoryContainersDto = MobileInventoryContainersDto(),
    val xpLevel: Int? = null,
    val health: Int? = null,
    val healthMax: Int? = null,
    val food: Int? = null,
    val saturation: Double? = null,
)
