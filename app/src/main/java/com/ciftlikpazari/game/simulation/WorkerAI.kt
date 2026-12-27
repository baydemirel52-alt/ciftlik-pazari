package com.ciftlikpazari.game.simulation

import com.ciftlikpazari.game.model.EconomyConfig
import com.ciftlikpazari.game.model.FarmWorld
import com.ciftlikpazari.game.model.ProductType
import com.ciftlikpazari.game.model.StationKind
import com.ciftlikpazari.game.model.StationState
import com.ciftlikpazari.game.model.WorkerRole
import com.ciftlikpazari.game.model.WorkerState
import kotlin.math.atan2
import kotlin.math.sqrt

class WorkerAI {

    fun updateWorkers(sim: GameSimulation, dt: Float) {
        val effLevel = sim.upgradeLevel(com.ciftlikpazari.game.model.UpgradeType.WORKER_EFFICIENCY)
        val workerSpeed = EconomyConfig.workerSpeed(effLevel)
        val workerCap = EconomyConfig.workerCapacity(effLevel)
        val tractorSpeed = EconomyConfig.tractorSpeed(effLevel)
        val tractorCap = EconomyConfig.tractorCapacity(effLevel)

        for (w in sim.workers) {
            if (!w.unlocked) continue
            when (w.role) {
                WorkerRole.CASHIER -> updateCashier(sim, w, dt)
                WorkerRole.COLLECTOR -> updateCollector(sim, w, dt, workerSpeed, workerCap)
                WorkerRole.TRACTOR -> updateTractor(sim, w, dt, tractorSpeed, tractorCap)
            }
        }
    }

    private fun updateCashier(sim: GameSimulation, w: WorkerState, dt: Float) {
        moveToward(w, w.homeX, w.homeY, 3.0f, dt)
        w.actionTimer -= dt
        if (w.actionTimer <= 0f) {
            val sold = sim.tryServeCustomerFromCounter(isPlayer = false)
            val magLevel = sim.upgradeLevel(com.ciftlikpazari.game.model.UpgradeType.CASH_MAGNET)
            w.actionTimer = if (sold) EconomyConfig.sellIntervalSeconds(magLevel) * 1.15f else 0.25f
        }
    }

    private fun updateCollector(sim: GameSimulation, w: WorkerState, dt: Float, speed: Float, capacity: Int) {
        w.actionTimer = (w.actionTimer - dt).coerceAtLeast(0f)

        if (w.carriedItems.isEmpty()) {
            // Find unlocked station with available outputs
            val source = pickBestSourceStation(sim, w)
            if (source != null) {
                val arrived = moveToward(w, source.pickupX, source.pickupY, speed, dt)
                if (arrived && w.actionTimer <= 0f) {
                    while (w.carriedItems.size < capacity && source.outputItems.isNotEmpty()) {
                        val item = source.outputItems.removeAt(source.outputItems.lastIndex)
                        w.carriedItems.add(item)
                        sim.particles.spawnItemArc(source.pickupX, source.pickupY, 0.3f, w.x, w.y, 1.0f, item.primaryColor, item.accentColor)
                    }
                    w.actionTimer = 0.25f
                }
            } else {
                moveToward(w, w.homeX, w.homeY, speed * 0.7f, dt)
            }
        } else {
            val item = w.carriedItems.last()
            // First check if a processor needs this raw ingredient (especially for Zeynep or when shelf is stocked)
            val processor = sim.stations.firstOrNull { st ->
                st.unlocked && st.kind == StationKind.PROCESSOR && st.needsInput(item)
            }
            val shelf = sim.shelves.firstOrNull { it.product == item && it.items.size < it.maxCapacity }

            val preferProcessor = processor != null && (
                w.id == "worker_zeynep" ||
                    (shelf != null && shelf.items.size >= 4) ||
                    shelf == null
                )

            if (preferProcessor) {
                val targetProc = processor!!
                val arrived = moveToward(w, targetProc.dropoffX, targetProc.dropoffY, speed, dt)
                if (arrived && w.actionTimer <= 0f) {
                    val it = w.carriedItems.listIterator(w.carriedItems.size)
                    while (it.hasPrevious()) {
                        val p = it.previous()
                        if (targetProc.needsInput(p)) {
                            it.remove()
                            targetProc.inputStock[p] = (targetProc.inputStock[p] ?: 0) + 1
                            sim.particles.spawnItemArc(w.x, w.y, 1.0f, targetProc.dropoffX, targetProc.dropoffY, 0.3f, p.primaryColor, p.accentColor)
                        }
                    }
                    w.actionTimer = 0.22f
                }
            } else if (shelf != null) {
                val arrived = moveToward(w, shelf.worldX, FarmWorld.COUNTER_Y - 1.05f, speed, dt)
                if (arrived && w.actionTimer <= 0f) {
                    val it = w.carriedItems.listIterator(w.carriedItems.size)
                    while (it.hasPrevious()) {
                        val p = it.previous()
                        val targetShelf = sim.shelves.firstOrNull { s -> s.product == p && s.items.size < s.maxCapacity }
                        if (targetShelf != null) {
                            it.remove()
                            targetShelf.items.add(p)
                            sim.particles.spawnItemArc(w.x, w.y, 1.0f, targetShelf.worldX, targetShelf.worldY, 0.7f, p.primaryColor, p.accentColor)
                        }
                    }
                    w.actionTimer = 0.22f
                }
            } else {
                moveToward(w, w.homeX, w.homeY, speed * 0.6f, dt)
            }
        }
    }

    private fun updateTractor(sim: GameSimulation, w: WorkerState, dt: Float, speed: Float, capacity: Int) {
        w.actionTimer = (w.actionTimer - dt).coerceAtLeast(0f)

        if (w.isMoving && sim.elapsedTime % 0.14f < dt) {
            sim.particles.spawnDust(w.x, w.y)
        }

        if (w.carriedItems.size < capacity) {
            // Tractor harvests raw producer stations (Wheat, Eggs, Milk)
            val producers = sim.stations.filter { it.unlocked && it.kind == StationKind.PRODUCER && it.outputItems.isNotEmpty() }
            if (producers.isNotEmpty()) {
                val target = producers[w.waypointIndex % producers.size]
                val arrived = moveToward(w, target.pickupX, target.pickupY, speed, dt)
                if (arrived && w.actionTimer <= 0f) {
                    while (w.carriedItems.size < capacity && target.outputItems.isNotEmpty()) {
                        val item = target.outputItems.removeAt(target.outputItems.lastIndex)
                        w.carriedItems.add(item)
                        sim.particles.spawnItemArc(target.pickupX, target.pickupY, 0.3f, w.x, w.y, 0.8f, item.primaryColor, item.accentColor)
                    }
                    w.waypointIndex++
                    w.actionTimer = 0.3f
                }
                return
            }
        }

        if (w.carriedItems.isNotEmpty()) {
            // Deliver to counter shelves along the market plaza
            val item = w.carriedItems.last()
            val shelf = sim.shelves.firstOrNull { it.product == item && it.items.size < it.maxCapacity }
            if (shelf != null) {
                val arrived = moveToward(w, shelf.worldX, FarmWorld.COUNTER_Y - 1.15f, speed, dt)
                if (arrived && w.actionTimer <= 0f) {
                    val it = w.carriedItems.listIterator(w.carriedItems.size)
                    while (it.hasPrevious()) {
                        val p = it.previous()
                        val s = sim.shelves.firstOrNull { sh -> sh.product == p && sh.items.size < sh.maxCapacity }
                        if (s != null) {
                            it.remove()
                            s.items.add(p)
                            sim.particles.spawnItemArc(w.x, w.y, 0.8f, s.worldX, s.worldY, 0.7f, p.primaryColor, p.accentColor)
                        }
                    }
                    w.actionTimer = 0.3f
                }
            } else {
                moveToward(w, FarmWorld.BARN_DEPOT_X, FarmWorld.BARN_DEPOT_Y, speed * 0.7f, dt)
            }
        } else {
            moveToward(w, FarmWorld.BARN_DEPOT_X, FarmWorld.BARN_DEPOT_Y, speed * 0.6f, dt)
        }
    }

    private fun pickBestSourceStation(sim: GameSimulation, w: WorkerState): StationState? {
        val candidates = sim.stations.filter { it.unlocked && it.outputItems.isNotEmpty() }
        if (candidates.isEmpty()) return null
        // Prioritize processor outputs (higher value), then biggest output piles
        return candidates.maxByOrNull { st ->
            val valueBonus = if (st.kind == StationKind.PROCESSOR) 5 else 0
            val distPenalty = kotlin.math.hypot((st.pickupX - w.x).toDouble(), (st.pickupY - w.y).toDouble()).toFloat() * 0.25f
            st.outputItems.size + valueBonus - distPenalty
        }
    }

    private fun moveToward(w: WorkerState, tx: Float, ty: Float, speed: Float, dt: Float): Boolean {
        val dx = tx - w.x
        val dy = ty - w.y
        val dist = sqrt(dx * dx + dy * dy)
        if (dist <= 0.22f) {
            w.isMoving = false
            return true
        }
        val step = (speed * dt).coerceAtMost(dist)
        w.x += (dx / dist) * step
        w.y += (dy / dist) * step
        w.facingAngle = atan2(dy, dx)
        w.walkCycle += dt * (speed * 0.55f)
        w.isMoving = true
        return false
    }
}
