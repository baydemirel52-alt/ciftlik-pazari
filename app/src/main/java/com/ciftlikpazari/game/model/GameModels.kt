package com.ciftlikpazari.game.model

enum class ProductType(
    val displayName: String,
    val emoji: String,
    val basePrice: Int,
    val primaryColor: Int,
    val accentColor: Int
) {
    EGG("Yumurta", "🥚", 8, 0xFFFDFBF7.toInt(), 0xFFD7A86E.toInt()),
    WHEAT("Buğday", "🌾", 12, 0xFFF4C542.toInt(), 0xFFD4921A.toInt()),
    MILK("Süt", "🥛", 20, 0xFFE8F6FF.toInt(), 0xFF42A5F5.toInt()),
    BREAD("Ekmek", "🍞", 42, 0xFFD98B38.toInt(), 0xFF8D4E17.toInt()),
    CHEESE("Peynir", "🧀", 75, 0xFFFFD54F.toInt(), 0xFFE69D14.toInt()),
    CAKE("Kek", "🎂", 150, 0xFFF8BBD0.toInt(), 0xFFD81B60.toInt())
}

enum class CharacterStyle {
    FEMALE, // Elif - kızıl saçlı kot tulumlu
    MALE    // Kerem - hasır şapkalı kot tulumlu
}

enum class StationKind {
    PRODUCER,  // Generates raw items over time (Egg, Wheat, Milk)
    PROCESSOR  // Consumes input items to craft higher-value items (Bread, Cheese, Cake)
}

enum class UnlockTargetKind {
    STATION,
    WORKER_COLLECTOR_1,
    WORKER_CASHIER,
    TRACTOR,
    WORKER_COLLECTOR_2
}

enum class UpgradeType(
    val title: String,
    val description: String,
    val icon: String,
    val maxLevel: Int,
    val baseCost: Int,
    val costMultiplier: Double
) {
    PLAYER_SPEED(
        title = "Yürüme Hızı",
        description = "Çiftçinin koşma hızını artırır",
        icon = "👟",
        maxLevel = 10,
        baseCost = 35,
        costMultiplier = 1.42
    ),
    CARRY_CAPACITY(
        title = "Taşıma Kapasitesi",
        description = "Elde taşınabilecek maksimum ürün sayısı",
        icon = "🧺",
        maxLevel = 10,
        baseCost = 40,
        costMultiplier = 1.45
    ),
    PRODUCTION_SPEED(
        title = "Üretim Hızı",
        description = "Hayvan ve makineler daha hızlı üretir",
        icon = "⚡",
        maxLevel = 8,
        baseCost = 65,
        costMultiplier = 1.50
    ),
    MARKET_PRICES(
        title = "Pazar Fiyatları",
        description = "Tüm ürün satış gelirini %18 artırır",
        icon = "💰",
        maxLevel = 10,
        baseCost = 80,
        costMultiplier = 1.52
    ),
    WORKER_EFFICIENCY(
        title = "İşçi & Traktör Hızı",
        description = "Yardımcı işçiler ve traktör hızlanır, daha çok taşır",
        icon = "🚜",
        maxLevel = 8,
        baseCost = 100,
        costMultiplier = 1.55
    ),
    CASH_MAGNET(
        title = "Kasa & Mıknatıs",
        description = "Nakit toplama menzili ve satış hızını artırır",
        icon = "🧲",
        maxLevel = 6,
        baseCost = 75,
        costMultiplier = 1.48
    )
}

data class Vec2(var x: Float = 0f, var y: Float = 0f) {
    fun distTo(ox: Float, oy: Float): Float {
        val dx = x - ox
        val dy = y - oy
        return kotlin.math.sqrt(dx * dx + dy * dy)
    }
}

data class StationState(
    val id: String,
    val name: String,
    val kind: StationKind,
    val outputProduct: ProductType,
    val inputRequirements: List<ProductType> = emptyList(),
    val worldX: Float,
    val worldY: Float,
    val pickupX: Float,
    val pickupY: Float,
    val dropoffX: Float = worldX,
    val dropoffY: Float = worldY,
    val baseCycleSeconds: Float,
    val maxOutputBuffer: Int = 10,
    val maxInputBuffer: Int = 8,
    var unlocked: Boolean = false,
    var progress: Float = 0f,
    val outputItems: MutableList<ProductType> = mutableListOf(),
    val inputStock: MutableMap<ProductType, Int> = mutableMapOf()
) {
    fun hasAllInputs(): Boolean {
        if (kind == StationKind.PRODUCER) return true
        for (req in inputRequirements) {
            if ((inputStock[req] ?: 0) <= 0) return false
        }
        return true
    }

    fun needsInput(type: ProductType): Boolean {
        if (!unlocked || kind != StationKind.PROCESSOR) return false
        if (type !in inputRequirements) return false
        return (inputStock[type] ?: 0) < maxInputBuffer
    }
}

data class CounterShelf(
    val product: ProductType,
    val worldX: Float,
    val worldY: Float,
    val maxCapacity: Int = 12,
    val items: MutableList<ProductType> = mutableListOf()
)

data class UnlockPad(
    val id: String,
    val label: String,
    val icon: String,
    val worldX: Float,
    val worldY: Float,
    val totalCost: Int,
    var paidAmount: Int = 0,
    val targetKind: UnlockTargetKind,
    val targetStationId: String? = null,
    val prerequisiteId: String? = null,
    var unlocked: Boolean = false,
    var payAccumulator: Float = 0f
) {
    val remainingCost: Int get() = (totalCost - paidAmount).coerceAtLeast(0)
    val fillRatio: Float get() = if (totalCost <= 0) 1f else (paidAmount.toFloat() / totalCost).coerceIn(0f, 1f)
}

data class CashBundle(
    val id: Int,
    val worldX: Float,
    val worldY: Float,
    val amount: Int,
    var stackHeight: Int = 0,
    var spawnAge: Float = 0f
)

data class PlayerState(
    var x: Float = 11.4f,
    var y: Float = 11.4f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingAngle: Float = 0.7f,
    var walkCycle: Float = 0f,
    var isMoving: Boolean = false,
    val carriedItems: MutableList<ProductType> = mutableListOf(),
    var transferCooldown: Float = 0f,
    var style: CharacterStyle = CharacterStyle.FEMALE
)

enum class WorkerRole {
    COLLECTOR,
    CASHIER,
    TRACTOR
}

data class WorkerState(
    val id: String,
    val name: String,
    val role: WorkerRole,
    var unlocked: Boolean = false,
    var x: Float,
    var y: Float,
    var homeX: Float,
    var homeY: Float,
    var facingAngle: Float = 0f,
    var walkCycle: Float = 0f,
    var isMoving: Boolean = false,
    val carriedItems: MutableList<ProductType> = mutableListOf(),
    var targetX: Float = x,
    var targetY: Float = y,
    var aiState: String = "IDLE",
    var actionTimer: Float = 0f,
    var shirtColor: Int = 0xFF42A5F5.toInt(),
    var waypointIndex: Int = 0
)

enum class CustomerPhase {
    ENTERING,
    WAITING,
    LEAVING
}

data class CustomerState(
    val id: Int,
    var x: Float,
    var y: Float,
    var targetX: Float,
    var targetY: Float,
    var queueSlot: Int,
    var phase: CustomerPhase = CustomerPhase.ENTERING,
    val desiredProduct: ProductType,
    val desiredQuantity: Int,
    var receivedQuantity: Int = 0,
    val isVip: Boolean = false,
    var patience: Float = 45f,
    val maxPatience: Float = 45f,
    var walkCycle: Float = 0f,
    var facingAngle: Float = -1.5f,
    val outfitColor: Int,
    val hairColor: Int,
    val hasHat: Boolean = false,
    var serveProgress: Float = 0f
) {
    val remainingNeeded: Int get() = (desiredQuantity - receivedQuantity).coerceAtLeast(0)
}

data class AmbientAnimal(
    val isCow: Boolean,
    var x: Float,
    var y: Float,
    val minX: Float,
    val maxX: Float,
    val minY: Float,
    val maxY: Float,
    var targetX: Float = x,
    var targetY: Float = y,
    var waitTimer: Float = 1f,
    var walkPhase: Float = 0f,
    var facingRight: Boolean = true
)

data class HudSnapshot(
    val money: Long,
    val carryCount: Int,
    val carryMax: Int,
    val comboCount: Int,
    val comboMultiplier: Float,
    val comboTimeRemaining: Float,
    val objectiveText: String,
    val canAffordAnyUpgrade: Boolean,
    val onUpgradeBooth: Boolean
)
