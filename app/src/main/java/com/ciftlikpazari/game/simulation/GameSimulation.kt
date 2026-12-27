package com.ciftlikpazari.game.simulation

import com.ciftlikpazari.game.engine.HapticEngine
import com.ciftlikpazari.game.engine.ParticleSystem
import com.ciftlikpazari.game.engine.SoundEngine
import com.ciftlikpazari.game.model.AmbientAnimal
import com.ciftlikpazari.game.model.CashBundle
import com.ciftlikpazari.game.model.CounterShelf
import com.ciftlikpazari.game.model.CustomerPhase
import com.ciftlikpazari.game.model.CustomerState
import com.ciftlikpazari.game.model.EconomyConfig
import com.ciftlikpazari.game.model.FarmWorld
import com.ciftlikpazari.game.model.HudSnapshot
import com.ciftlikpazari.game.model.PlayerState
import com.ciftlikpazari.game.model.ProductType
import com.ciftlikpazari.game.model.StationKind
import com.ciftlikpazari.game.model.StationState
import com.ciftlikpazari.game.model.UnlockPad
import com.ciftlikpazari.game.model.UnlockTargetKind
import com.ciftlikpazari.game.model.UpgradeType
import com.ciftlikpazari.game.model.WorkerState
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sqrt
import kotlin.random.Random

class GameSimulation(
    val sound: SoundEngine? = null,
    val haptics: HapticEngine? = null
) {
    var money: Long = 25L
    var totalSales: Int = 0
    var elapsedTime: Float = 0f

    val player = PlayerState()
    val stations: MutableList<StationState> = FarmWorld.createInitialStations()
    val shelves: MutableList<CounterShelf> = FarmWorld.createCounterShelves()
    val unlockPads: MutableList<UnlockPad> = FarmWorld.createUnlockPads()
    val workers: MutableList<WorkerState> = FarmWorld.createWorkers()
    val customers: MutableList<CustomerState> = mutableListOf()
    val cashBundles: MutableList<CashBundle> = mutableListOf()
    val animals: MutableList<AmbientAnimal> = FarmWorld.createAmbientAnimals()
    val particles = ParticleSystem()

    val upgradeLevels: MutableMap<UpgradeType, Int> = UpgradeType.entries.associateWith { 0 }.toMutableMap()
    val completedQuests: MutableSet<String> = mutableSetOf()

    // Combo / Bereket Modu
    var comboCount: Int = 0
    var comboTimer: Float = 0f
    val comboMultiplier: Float get() = if (comboCount >= 4) 2.0f else 1.0f

    // Upgrade booth trigger callback
    var onUpgradeBoothEntered: (() -> Unit)? = null
    private var wasOnUpgradeBooth = false

    private val workerAI = WorkerAI()
    private val customerAI = CustomerAI()

    private var sellCooldown = 0f
    private var nextCashId = 1
    private var smokeTimer = 0f

    // Input direction in world coordinates (set by GameLoopView from joystick)
    var inputWorldX: Float = 0f
    var inputWorldY: Float = 0f
    var inputMagnitude: Float = 0f

    init {
        // Start with 4 fresh eggs ready to pick up immediately for instant gratification!
        val coop = stations.first { it.id == "egg_coop" }
        repeat(4) { coop.outputItems.add(ProductType.EGG) }
    }

    fun resetAll() {
        money = 25L
        totalSales = 0
        comboCount = 0
        comboTimer = 0f
        completedQuests.clear()
        player.x = 11.4f
        player.y = 12.2f
        player.carriedItems.clear()
        stations.clear()
        stations.addAll(FarmWorld.createInitialStations())
        shelves.clear()
        shelves.addAll(FarmWorld.createCounterShelves())
        unlockPads.clear()
        unlockPads.addAll(FarmWorld.createUnlockPads())
        workers.clear()
        workers.addAll(FarmWorld.createWorkers())
        customers.clear()
        cashBundles.clear()
        upgradeLevels.keys.forEach { upgradeLevels[it] = 0 }
        customerAI.reset()
        repeat(4) { stations.first { s -> s.id == "egg_coop" }.outputItems.add(ProductType.EGG) }
    }

    fun upgradeLevel(type: UpgradeType): Int = upgradeLevels[type] ?: 0

    fun buyUpgrade(type: UpgradeType): Boolean {
        val current = upgradeLevel(type)
        if (current >= type.maxLevel) return false
        val cost = EconomyConfig.upgradeCost(type, current)
        if (money < cost) return false
        money -= cost
        upgradeLevels[type] = current + 1
        sound?.playUpgrade()
        haptics?.mediumPulse()
        particles.spawnConfetti(player.x, player.y, 14)
        particles.spawnFloatingText(player.x, player.y, "${type.icon} Seviye ${current + 1}!", 0xFFFFD54F.toInt(), 1.15f)
        return true
    }

    fun canAffordAnyUpgrade(): Boolean {
        return UpgradeType.entries.any { type ->
            val lvl = upgradeLevel(type)
            lvl < type.maxLevel && money >= EconomyConfig.upgradeCost(type, lvl)
        }
    }

    fun isStationUnlocked(id: String): Boolean = stations.any { it.id == id && it.unlocked }

    fun unlockedProducts(): Set<ProductType> = stations.filter { it.unlocked }.map { it.outputProduct }.toSet()

    fun unlockedPadIds(): Set<String> = unlockPads.filter { it.unlocked }.map { it.id }.toSet()

    fun isPlayerOnSellPad(): Boolean =
        hypot((player.x - FarmWorld.SELL_PAD_X).toDouble(), (player.y - FarmWorld.SELL_PAD_Y).toDouble()) <= FarmWorld.SELL_PAD_RADIUS

    fun update(dtRaw: Float) {
        val dt = dtRaw.coerceIn(0f, 0.05f)
        elapsedTime += dt

        updatePlayerMovement(dt)
        updateStations(dt)
        updatePlayerInteractions(dt)
        workerAI.updateWorkers(this, dt)
        customerAI.update(this, dt)
        updateAnimals(dt)
        updateCashBundles(dt)
        updateCombo(dt)
        checkMilestoneQuests()
        particles.update(dt)
    }

    private fun checkMilestoneQuests() {
        fun reward(id: String, title: String, bonus: Long, cond: Boolean) {
            if (!cond || id in completedQuests) return
            completedQuests.add(id)
            money += bonus
            particles.spawnConfetti(player.x, player.y, 24)
            particles.spawnFloatingText(player.x, player.y, "🏆 $title +$bonus₺!", 0xFFFFD54F.toInt(), 1.25f)
            sound?.playVip()
            haptics?.celebrationPulse()
        }
        reward("q_sales_5", "İlk 5 Satış", 40L, totalSales >= 5)
        reward("q_sales_25", "Pazar Ustası", 120L, totalSales >= 25)
        reward("q_sales_75", "Köy Zengini", 350L, totalSales >= 75)
        reward("q_wheat", "Buğday Hasadı", 50L, isStationUnlocked("wheat_field"))
        reward("q_cows", "Süt Çiftliği", 100L, isStationUnlocked("cow_pasture"))
        reward("q_bakery", "Sıcak Ekmek", 200L, isStationUnlocked("bakery"))
        reward("q_dairy", "Peynir Ustası", 350L, isStationUnlocked("dairy"))
        reward("q_patisserie", "Pastane Şefi", 650L, isStationUnlocked("patisserie"))
    }

    private fun updatePlayerMovement(dt: Float) {
        if (inputMagnitude > 0.05f) {
            val speed = EconomyConfig.playerSpeed(upgradeLevel(UpgradeType.PLAYER_SPEED))
            val moveSpd = speed * inputMagnitude.coerceIn(0f, 1f)
            player.vx = inputWorldX * moveSpd
            player.vy = inputWorldY * moveSpd
            val (nx, ny) = FarmWorld.clampPlayerPosition(player.x + player.vx * dt, player.y + player.vy * dt)
            player.x = nx
            player.y = ny
            player.facingAngle = atan2(player.vy, player.vx)
            player.walkCycle += dt * (moveSpd * 0.42f)
            player.isMoving = true
            if (elapsedTime % 0.22f < dt) {
                particles.spawnDust(player.x, player.y)
            }
        } else {
            player.vx = 0f
            player.vy = 0f
            player.isMoving = false
        }
    }

    private fun updateStations(dt: Float) {
        val prodMult = EconomyConfig.productionSpeedMultiplier(upgradeLevel(UpgradeType.PRODUCTION_SPEED))
        smokeTimer += dt

        for (st in stations) {
            if (!st.unlocked) continue
            if (st.outputItems.size >= st.maxOutputBuffer) {
                st.progress = 0f
                continue
            }

            if (st.kind == StationKind.PRODUCER) {
                st.progress += (dt * prodMult) / st.baseCycleSeconds
                if (st.progress >= 1f) {
                    st.progress -= 1f
                    st.outputItems.add(st.outputProduct)
                }
            } else {
                // Processor requires all inputs
                if (st.hasAllInputs()) {
                    st.progress += (dt * prodMult) / st.baseCycleSeconds
                    if (smokeTimer > 0.65f) {
                        particles.spawnSmoke(st.worldX - 0.42f, st.worldY - 0.38f, 1.75f)
                    }
                    if (st.progress >= 1f) {
                        st.progress -= 1f
                        for (req in st.inputRequirements) {
                            st.inputStock[req] = ((st.inputStock[req] ?: 1) - 1).coerceAtLeast(0)
                        }
                        st.outputItems.add(st.outputProduct)
                    }
                } else {
                    st.progress = 0f
                }
            }
        }
        if (smokeTimer > 0.65f) smokeTimer = 0f
    }

    private fun updatePlayerInteractions(dt: Float) {
        player.transferCooldown = (player.transferCooldown - dt).coerceAtLeast(0f)
        val carryCap = EconomyConfig.carryCapacity(upgradeLevel(UpgradeType.CARRY_CAPACITY))

        // 1. Pick up from unlocked stations & feed processors
        if (player.transferCooldown <= 0f) {
            for (st in stations) {
                if (!st.unlocked) continue
                // Pickup ready outputs
                if (player.carriedItems.size < carryCap && st.outputItems.isNotEmpty()) {
                    val d = hypot((player.x - st.pickupX).toDouble(), (player.y - st.pickupY).toDouble())
                    if (d <= 1.25) {
                        val item = st.outputItems.removeAt(st.outputItems.lastIndex)
                        player.carriedItems.add(item)
                        player.transferCooldown = 0.085f
                        particles.spawnItemArc(st.pickupX, st.pickupY, 0.25f, player.x, player.y, 1.0f, item.primaryColor, item.accentColor)
                        sound?.playPickup()
                        haptics?.lightTick()
                        break
                    }
                }
                // Drop raw ingredients into processors
                if (st.kind == StationKind.PROCESSOR && player.carriedItems.isNotEmpty()) {
                    val d = hypot((player.x - st.dropoffX).toDouble(), (player.y - st.dropoffY).toDouble())
                    if (d <= 1.2) {
                        val matchIdx = player.carriedItems.indexOfLast { st.needsInput(it) }
                        if (matchIdx >= 0) {
                            val item = player.carriedItems.removeAt(matchIdx)
                            st.inputStock[item] = (st.inputStock[item] ?: 0) + 1
                            player.transferCooldown = 0.09f
                            particles.spawnItemArc(player.x, player.y, 1.0f, st.dropoffX, st.dropoffY, 0.3f, item.primaryColor, item.accentColor)
                            sound?.playDrop()
                            haptics?.lightTick()
                            break
                        }
                    }
                }
            }
        }

        // 2. Place carried products onto matching market counter shelves
        if (player.transferCooldown <= 0f && player.carriedItems.isNotEmpty()) {
            for (shelf in shelves) {
                if (shelf.items.size >= shelf.maxCapacity) continue
                val d = hypot((player.x - shelf.worldX).toDouble(), (player.y - (FarmWorld.COUNTER_Y - 0.9f)).toDouble())
                if (d <= 1.35) {
                    val matchIdx = player.carriedItems.indexOfLast { it == shelf.product }
                    if (matchIdx >= 0) {
                        val item = player.carriedItems.removeAt(matchIdx)
                        shelf.items.add(item)
                        player.transferCooldown = 0.075f
                        particles.spawnItemArc(player.x, player.y, 1.0f, shelf.worldX, shelf.worldY, 0.7f, item.primaryColor, item.accentColor)
                        sound?.playDrop()
                        haptics?.lightTick()
                        break
                    }
                }
            }
        }

        // 3. Sell from glowing SATIŞ pad
        sellCooldown = (sellCooldown - dt).coerceAtLeast(0f)
        if (isPlayerOnSellPad() && sellCooldown <= 0f) {
            if (tryServeCustomerFromCounter(isPlayer = true)) {
                val magLvl = upgradeLevel(UpgradeType.CASH_MAGNET)
                sellCooldown = EconomyConfig.sellIntervalSeconds(magLvl)
            }
        }

        // 4. Pay into Floor Unlock Pads when standing on them
        val unlockedIds = unlockedPadIds()
        for (pad in unlockPads) {
            if (pad.unlocked) continue
            if (pad.prerequisiteId != null && pad.prerequisiteId !in unlockedIds) continue
            val d = hypot((player.x - pad.worldX).toDouble(), (player.y - pad.worldY).toDouble())
            if (d <= 1.2 && money > 0L && pad.remainingCost > 0) {
                // Smooth rapid cash drain proportional to pad total cost (~1.1s to fill)
                val drainPerSec = maxOf(60f, pad.totalCost * 1.15f)
                pad.payAccumulator += drainPerSec * dt
                val chunk = pad.payAccumulator.toInt()
                if (chunk > 0) {
                    pad.payAccumulator -= chunk
                    val actual = minOf(chunk.toLong(), money, pad.remainingCost.toLong()).toInt()
                    if (actual > 0) {
                        money -= actual
                        pad.paidAmount += actual
                        particles.spawnItemArc(player.x, player.y, 0.9f, pad.worldX, pad.worldY, 0.2f, 0xFF43D16A.toInt(), 0xFF1F7A38.toInt())
                        sound?.playPickup()
                        if (pad.remainingCost <= 0) {
                            completeUnlockPad(pad)
                        }
                    }
                }
            } else {
                pad.payAccumulator = 0f
            }
        }

        // 5. Upgrade Booth Pad trigger
        val onUpgrade = hypot((player.x - FarmWorld.UPGRADE_BOOTH_X).toDouble(), (player.y - FarmWorld.UPGRADE_BOOTH_Y).toDouble()) <= 1.05
        if (onUpgrade && !wasOnUpgradeBooth) {
            onUpgradeBoothEntered?.invoke()
        }
        wasOnUpgradeBooth = onUpgrade
    }

    fun tryServeCustomerFromCounter(isPlayer: Boolean): Boolean {
        val waiting = customers.filter { it.phase == CustomerPhase.WAITING && it.remainingNeeded > 0 }
        if (waiting.isEmpty()) return false

        for (c in waiting) {
            val shelf = shelves.firstOrNull { it.product == c.desiredProduct && it.items.isNotEmpty() }
            if (shelf != null) {
                val item = shelf.items.removeAt(shelf.items.lastIndex)
                c.receivedQuantity++
                totalSales++

                // Combo tracking
                comboCount++
                comboTimer = 5.2f

                val priceLvl = upgradeLevel(UpgradeType.MARKET_PRICES)
                val payout = EconomyConfig.itemSaleValue(item, priceLvl, c.isVip, comboMultiplier)
                spawnCashBundle(payout)

                particles.spawnItemArc(shelf.worldX, shelf.worldY, 0.72f, c.x, c.y, 1.0f, item.primaryColor, item.accentColor)

                if (c.remainingNeeded <= 0) {
                    if (c.isVip) {
                        particles.spawnConfetti(c.x, c.y, 26)
                        particles.spawnFloatingText(c.x, c.y, "👑 VIP +${payout}₺!", 0xFFFFD54F.toInt(), 1.3f)
                        sound?.playVip()
                        haptics?.celebrationPulse()
                    } else {
                        particles.spawnFloatingText(c.x, c.y, "😊", 0xFFFFFFFF.toInt(), 1.0f)
                        if (isPlayer) {
                            sound?.playSell()
                            haptics?.lightTick()
                        }
                    }
                } else if (isPlayer) {
                    sound?.playSell()
                }
                return true
            }
        }
        return false
    }

    private fun spawnCashBundle(amount: Int) {
        // Organize cash neatly in a 3x2 grid of growing stacks next to the register
        val index = cashBundles.size
        val col = index % 3
        val row = (index / 3) % 2
        val height = index / 6
        if (cashBundles.size >= 36) {
            // Merge into existing top bundle so screen stays clean and performant
            val last = cashBundles.last()
            cashBundles[cashBundles.lastIndex] = last.copy(amount = last.amount + amount, spawnAge = 0f)
            return
        }
        val bx = FarmWorld.CASH_PILE_X + (col - 1) * 0.48f
        val by = FarmWorld.CASH_PILE_Y + (row - 0.5f) * 0.36f
        cashBundles.add(CashBundle(nextCashId++, bx, by, amount, stackHeight = height))
    }

    private fun updateCashBundles(dt: Float) {
        val magnetRadius = EconomyConfig.cashMagnetRadius(upgradeLevel(UpgradeType.CASH_MAGNET))
        var collectedTotal = 0L
        var lastX = player.x
        var lastY = player.y

        val it = cashBundles.iterator()
        while (it.hasNext()) {
            val b = it.next()
            b.spawnAge += dt
            val d = hypot((player.x - b.worldX).toDouble(), (player.y - b.worldY).toDouble())
            if (d <= magnetRadius) {
                collectedTotal += b.amount
                lastX = b.worldX
                lastY = b.worldY
                it.remove()
            }
        }

        if (collectedTotal > 0L) {
            money += collectedTotal
            particles.spawnCashBurst(lastX, lastY, 7)
            particles.spawnFloatingText(player.x, player.y, "+$collectedTotal ₺", 0xFF69F0AE.toInt(), 1.15f)
            sound?.playCash()
            haptics?.lightTick()
        }
    }

    private fun completeUnlockPad(pad: UnlockPad) {
        pad.unlocked = true
        when (pad.targetKind) {
            UnlockTargetKind.STATION -> {
                val st = stations.firstOrNull { it.id == pad.targetStationId }
                if (st != null) {
                    st.unlocked = true
                    // Give 3 starter products when unlocking a raw producer!
                    if (st.kind == StationKind.PRODUCER) {
                        repeat(3) { st.outputItems.add(st.outputProduct) }
                    }
                }
            }
            UnlockTargetKind.WORKER_COLLECTOR_1 -> workers.firstOrNull { it.id == "worker_ali" }?.unlocked = true
            UnlockTargetKind.WORKER_CASHIER -> workers.firstOrNull { it.id == "worker_ayse" }?.unlocked = true
            UnlockTargetKind.WORKER_COLLECTOR_2 -> workers.firstOrNull { it.id == "worker_zeynep" }?.unlocked = true
            UnlockTargetKind.TRACTOR -> workers.firstOrNull { it.id == "worker_tractor" }?.unlocked = true
        }
        particles.spawnConfetti(pad.worldX, pad.worldY, 32)
        particles.spawnFloatingText(pad.worldX, pad.worldY, "🎉 ${pad.label} Açıldı!", 0xFFFFD54F.toInt(), 1.3f)
        sound?.playUnlock()
        haptics?.celebrationPulse()
    }

    private fun updateCombo(dt: Float) {
        if (comboTimer > 0f) {
            comboTimer -= dt
            if (comboTimer <= 0f) {
                comboCount = 0
                comboTimer = 0f
            }
        }
    }

    private fun updateAnimals(dt: Float) {
        for (a in animals) {
            if (a.waitTimer > 0f) {
                a.waitTimer -= dt
                if (a.waitTimer <= 0f) {
                    a.targetX = a.minX + Random.nextFloat() * (a.maxX - a.minX)
                    a.targetY = a.minY + Random.nextFloat() * (a.maxY - a.minY)
                    a.facingRight = a.targetX >= a.x
                }
            } else {
                val dx = a.targetX - a.x
                val dy = a.targetY - a.y
                val dist = sqrt(dx * dx + dy * dy)
                val spd = if (a.isCow) 0.55f else 1.05f
                if (dist <= 0.1f) {
                    a.waitTimer = if (a.isCow) 2.2f + Random.nextFloat() * 2.5f else 0.9f + Random.nextFloat() * 1.6f
                } else {
                    a.x += (dx / dist) * spd * dt
                    a.y += (dy / dist) * spd * dt
                    a.walkPhase += dt * (if (a.isCow) 0.9f else 1.5f)
                }
            }
        }
    }

    fun computeGuideTarget(): Pair<Float, Float>? {
        // 1. If cash pile is waiting and player is low on cash, guide to cash!
        if (cashBundles.size >= 4) {
            return FarmWorld.CASH_PILE_X to FarmWorld.CASH_PILE_Y
        }
        // 2. If carrying products, point to matching shelf or processor
        if (player.carriedItems.isNotEmpty()) {
            val top = player.carriedItems.last()
            val proc = stations.firstOrNull { it.unlocked && it.kind == StationKind.PROCESSOR && it.needsInput(top) }
            val shelf = shelves.firstOrNull { it.product == top && it.items.size < it.maxCapacity }
            if (shelf != null && shelf.items.size < 3) return shelf.worldX to (FarmWorld.COUNTER_Y - 0.9f)
            if (proc != null) return proc.dropoffX to proc.dropoffY
            if (shelf != null) return shelf.worldX to (FarmWorld.COUNTER_Y - 0.9f)
        }
        // 3. If customer is waiting, shelf has items, and cashier isn't unlocked, point to SELL pad!
        val cashierUnlocked = workers.any { it.id == "worker_ayse" && it.unlocked }
        val waitingNeedsStock = customers.any { c ->
            c.phase == CustomerPhase.WAITING && shelves.any { s -> s.product == c.desiredProduct && s.items.isNotEmpty() }
        }
        if (!cashierUnlocked && waitingNeedsStock) {
            return FarmWorld.SELL_PAD_X to FarmWorld.SELL_PAD_Y
        }
        // 4. If player can afford an unlock pad, point to cheapest affordable pad!
        val unlockedIds = unlockedPadIds()
        val affordablePad = unlockPads
            .filter { !it.unlocked && (it.prerequisiteId == null || it.prerequisiteId in unlockedIds) && money >= it.remainingCost }
            .minByOrNull { it.remainingCost }
        if (affordablePad != null) {
            return affordablePad.worldX to affordablePad.worldY
        }
        // 5. Otherwise point to fullest unlocked pickup station
        val bestStation = stations.filter { it.unlocked && it.outputItems.isNotEmpty() }.maxByOrNull { it.outputItems.size }
        return bestStation?.let { it.pickupX to it.pickupY }
    }

    fun buildHudSnapshot(): HudSnapshot {
        val cap = EconomyConfig.carryCapacity(upgradeLevel(UpgradeType.CARRY_CAPACITY))
        val objective = buildObjectiveHint()
        return HudSnapshot(
            money = money,
            carryCount = player.carriedItems.size,
            carryMax = cap,
            comboCount = comboCount,
            comboMultiplier = comboMultiplier,
            comboTimeRemaining = comboTimer,
            objectiveText = objective,
            canAffordAnyUpgrade = canAffordAnyUpgrade(),
            onUpgradeBooth = wasOnUpgradeBooth
        )
    }

    private fun buildObjectiveHint(): String {
        val unlockedIds = unlockedPadIds()
        val affordablePad = unlockPads
            .filter { !it.unlocked && (it.prerequisiteId == null || it.prerequisiteId in unlockedIds) && money >= it.remainingCost }
            .minByOrNull { it.remainingCost }
        if (affordablePad != null) {
            return "${affordablePad.icon} ${affordablePad.label} açabilirsin! (${affordablePad.remainingCost} ₺)"
        }
        if (cashBundles.size >= 3) {
            return "💵 Tezgah yanındaki paraları topla!"
        }
        if (player.carriedItems.isNotEmpty()) {
            return "📦 Ürünleri satış tezgahına veya makinelere bırak!"
        }
        val cashierUnlocked = workers.any { it.id == "worker_ayse" && it.unlocked }
        val waitingReady = customers.any { c ->
            c.phase == CustomerPhase.WAITING && shelves.any { s -> s.product == c.desiredProduct && s.items.isNotEmpty() }
        }
        if (!cashierUnlocked && waitingReady) {
            return "🛒 Mavi SATIŞ alanında durup müşterilere sat!"
        }
        val nextLocked = unlockPads
            .filter { !it.unlocked && (it.prerequisiteId == null || it.prerequisiteId in unlockedIds) }
            .minByOrNull { it.remainingCost }
        return if (nextLocked != null) {
            "🎯 Sıradaki hedef: ${nextLocked.icon} ${nextLocked.label} (${nextLocked.remainingCost} ₺)"
        } else {
            "🏆 Tüm çiftlik açık! Yükseltmelerle rekor kır!"
        }
    }

    /**
     * Estimates offline passive earnings per minute based on unlocked stations, workers, and upgrades.
     */
    fun estimateOfflineEarnings(elapsedSeconds: Long): Long {
        if (elapsedSeconds < 60L) return 0L
        val unlockedWorkers = workers.count { it.unlocked }
        val unlockedStations = stations.count { it.unlocked }
        if (unlockedWorkers == 0 && unlockedStations <= 1) return 0L

        val cappedSeconds = elapsedSeconds.coerceAtMost(8L * 3600L) // Max 8 hours
        val avgPrice = stations.filter { it.unlocked }.map { it.outputProduct.basePrice }.average().toFloat()
        val priceMult = EconomyConfig.priceMultiplier(upgradeLevel(UpgradeType.MARKET_PRICES))
        val prodMult = EconomyConfig.productionSpeedMultiplier(upgradeLevel(UpgradeType.PRODUCTION_SPEED))
        val workerFactor = 0.35f + unlockedWorkers * 0.45f

        val perMinute = (avgPrice * priceMult * prodMult * workerFactor * 2.2f)
        return ((cappedSeconds / 60.0) * perMinute).toLong().coerceAtLeast(10L)
    }
}
