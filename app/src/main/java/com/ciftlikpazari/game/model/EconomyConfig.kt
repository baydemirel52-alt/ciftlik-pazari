package com.ciftlikpazari.game.model

import kotlin.math.pow
import kotlin.math.roundToInt

object EconomyConfig {

    fun upgradeCost(type: UpgradeType, currentLevel: Int): Int {
        if (currentLevel >= type.maxLevel) return Int.MAX_VALUE
        return (type.baseCost * type.costMultiplier.pow(currentLevel.toDouble())).roundToInt()
    }

    fun playerSpeed(level: Int): Float = 4.2f + level * 0.42f

    fun carryCapacity(level: Int): Int = 5 + level * 2

    fun productionSpeedMultiplier(level: Int): Float = 1f + level * 0.22f

    fun priceMultiplier(level: Int): Float = 1f + level * 0.18f

    fun workerSpeed(level: Int): Float = 3.0f + level * 0.38f

    fun workerCapacity(level: Int): Int = 4 + level * 2

    fun tractorSpeed(level: Int): Float = 3.6f + level * 0.45f

    fun tractorCapacity(level: Int): Int = 8 + level * 3

    fun cashMagnetRadius(level: Int): Float = 1.85f + level * 0.35f

    fun sellIntervalSeconds(level: Int): Float = (0.34f - level * 0.032f).coerceAtLeast(0.11f)

    fun itemSaleValue(product: ProductType, priceLevel: Int, isVip: Boolean, comboMultiplier: Float): Int {
        val base = product.basePrice * priceMultiplier(priceLevel)
        val vipBonus = if (isVip) 3.0f else 1.0f
        return (base * vipBonus * comboMultiplier).roundToInt().coerceAtLeast(1)
    }

    fun formatMoney(amount: Long): String {
        return when {
            amount >= 1_000_000_000L -> String.format("%.2f Mr ₺", amount / 1_000_000_000.0)
            amount >= 1_000_000L -> String.format("%.2f Mn ₺", amount / 1_000_000.0)
            amount >= 10_000L -> String.format("%.1f B ₺", amount / 1_000.0)
            else -> "$amount ₺"
        }
    }

    fun formatCompact(amount: Int): String {
        return when {
            amount >= 1_000_000 -> String.format("%.1fM₺", amount / 1_000_000.0)
            amount >= 10_000 -> String.format("%.1fB₺", amount / 1_000.0)
            else -> "$amount₺"
        }
    }
}
