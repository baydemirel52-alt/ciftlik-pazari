package com.ciftlikpazari.game.simulation

import com.ciftlikpazari.game.model.CustomerPhase
import com.ciftlikpazari.game.model.CustomerState
import com.ciftlikpazari.game.model.FarmWorld
import kotlin.math.atan2
import kotlin.math.sqrt
import kotlin.random.Random

class CustomerAI {
    private var nextCustomerId = 1
    private var spawnTimer = 0.8f
    private var spawnedCount = 0

    private val outfitColors = intArrayOf(
        0xFFE53935.toInt(), 0xFF1E88E5.toInt(), 0xFF43A047.toInt(),
        0xFFFB8C00.toInt(), 0xFF8E24AA.toInt(), 0xFF00897B.toInt(),
        0xFFEC407A.toInt()
    )
    private val hairColors = intArrayOf(
        0xFF3E2723.toInt(), 0xFF5D4037.toInt(), 0xFFD4921A.toInt(),
        0xFF212121.toInt(), 0xFFA14020.toInt()
    )

    fun reset() {
        nextCustomerId = 1
        spawnTimer = 0.6f
        spawnedCount = 0
    }

    fun update(sim: GameSimulation, dt: Float) {
        // Spawn new customers if queue slots are open
        spawnTimer -= dt
        if (spawnTimer <= 0f) {
            val usedSlots = sim.customers.filter { it.phase != CustomerPhase.LEAVING }.map { it.queueSlot }.toSet()
            val freeSlot = FarmWorld.CUSTOMER_QUEUE_SPOTS.indices.firstOrNull { it !in usedSlots }
            if (freeSlot != null) {
                spawnCustomer(sim, freeSlot)
                val unlockedCount = sim.unlockedProducts().size
                spawnTimer = (2.8f - unlockedCount * 0.25f).coerceAtLeast(1.3f)
            } else {
                spawnTimer = 1.0f
            }
        }

        val it = sim.customers.iterator()
        while (it.hasNext()) {
            val c = it.next()
            when (c.phase) {
                CustomerPhase.ENTERING -> {
                    val arrived = moveCustomer(c, c.targetX, c.targetY, 3.4f, dt)
                    if (arrived) {
                        c.phase = CustomerPhase.WAITING
                    }
                }
                CustomerPhase.WAITING -> {
                    c.patience -= dt
                    if (c.remainingNeeded <= 0) {
                        c.phase = CustomerPhase.LEAVING
                        c.targetX = FarmWorld.CUSTOMER_EXIT.x
                        c.targetY = FarmWorld.CUSTOMER_EXIT.y
                    } else if (c.patience <= 0f) {
                        // Customer leaves politely if waited too long
                        sim.particles.spawnFloatingText(c.x, c.y, "⏳", 0xFFFFAB91.toInt(), 0.9f)
                        c.phase = CustomerPhase.LEAVING
                        c.targetX = FarmWorld.CUSTOMER_EXIT.x
                        c.targetY = FarmWorld.CUSTOMER_EXIT.y
                    }
                }
                CustomerPhase.LEAVING -> {
                    val arrived = moveCustomer(c, c.targetX, c.targetY, 3.8f, dt)
                    if (arrived) {
                        it.remove()
                    }
                }
            }
        }
    }

    private fun spawnCustomer(sim: GameSimulation, slot: Int) {
        val available = sim.unlockedProducts().toList()
        if (available.isEmpty()) return

        spawnedCount++
        val isVip = spawnedCount >= 4 && spawnedCount % 5 == 0
        val desired = if (isVip && available.size > 1) {
            // VIP prefers higher value unlocked products!
            available.maxByOrNull { it.basePrice } ?: available.random()
        } else {
            available.random()
        }

        val qty = if (isVip) Random.nextInt(3, 6) else Random.nextInt(1, 4)
        val spot = FarmWorld.CUSTOMER_QUEUE_SPOTS[slot]

        sim.customers.add(
            CustomerState(
                id = nextCustomerId++,
                x = FarmWorld.CUSTOMER_SPAWN.x,
                y = FarmWorld.CUSTOMER_SPAWN.y + (Random.nextFloat() - 0.5f) * 0.8f,
                targetX = spot.x,
                targetY = spot.y,
                queueSlot = slot,
                phase = CustomerPhase.ENTERING,
                desiredProduct = desired,
                desiredQuantity = qty,
                isVip = isVip,
                patience = if (isVip) 55f else 48f,
                maxPatience = if (isVip) 55f else 48f,
                outfitColor = if (isVip) 0xFF6A1B9A.toInt() else outfitColors.random(),
                hairColor = hairColors.random(),
                hasHat = Random.nextFloat() < 0.35f
            )
        )
    }

    private fun moveCustomer(c: CustomerState, tx: Float, ty: Float, speed: Float, dt: Float): Boolean {
        val dx = tx - c.x
        val dy = ty - c.y
        val dist = sqrt(dx * dx + dy * dy)
        if (dist <= 0.16f) {
            return true
        }
        val step = (speed * dt).coerceAtMost(dist)
        c.x += (dx / dist) * step
        c.y += (dy / dist) * step
        c.facingAngle = atan2(dy, dx)
        c.walkCycle += dt * 1.8f
        return false
    }
}
