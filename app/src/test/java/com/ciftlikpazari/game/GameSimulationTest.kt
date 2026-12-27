package com.ciftlikpazari.game

import com.ciftlikpazari.game.model.CustomerPhase
import com.ciftlikpazari.game.model.CustomerState
import com.ciftlikpazari.game.model.EconomyConfig
import com.ciftlikpazari.game.model.FarmWorld
import com.ciftlikpazari.game.model.ProductType
import com.ciftlikpazari.game.model.UpgradeType
import com.ciftlikpazari.game.simulation.GameSimulation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameSimulationTest {

    @Test
    fun initialFarmStartsWithEggCoopAndStarterEggs() {
        val sim = GameSimulation()
        assertTrue(sim.isStationUnlocked("egg_coop"))
        assertFalse(sim.isStationUnlocked("wheat_field"))
        val coop = sim.stations.first { it.id == "egg_coop" }
        assertEquals(4, coop.outputItems.size)
    }

    @Test
    fun playerPicksUpPlacesSellsAndCollectsCash() {
        val sim = GameSimulation()
        val coop = sim.stations.first { it.id == "egg_coop" }

        // Move player onto Egg Coop pickup mat
        sim.player.x = coop.pickupX
        sim.player.y = coop.pickupY
        repeat(10) { sim.update(0.05f) }
        assertTrue("Player should carry picked-up eggs", sim.player.carriedItems.contains(ProductType.EGG))

        // Move player to Egg Counter shelf
        val eggShelf = sim.shelves.first { it.product == ProductType.EGG }
        sim.player.x = eggShelf.worldX
        sim.player.y = FarmWorld.COUNTER_Y - 0.9f
        repeat(15) { sim.update(0.05f) }
        assertTrue("Egg shelf should receive carried eggs", eggShelf.items.isNotEmpty())

        // Add a waiting customer requesting eggs
        sim.customers.add(
            CustomerState(
                id = 99,
                x = FarmWorld.CUSTOMER_QUEUE_SPOTS[0].x,
                y = FarmWorld.CUSTOMER_QUEUE_SPOTS[0].y,
                targetX = FarmWorld.CUSTOMER_QUEUE_SPOTS[0].x,
                targetY = FarmWorld.CUSTOMER_QUEUE_SPOTS[0].y,
                queueSlot = 0,
                phase = CustomerPhase.WAITING,
                desiredProduct = ProductType.EGG,
                desiredQuantity = 1,
                outfitColor = 0xFF000000.toInt(),
                hairColor = 0xFF000000.toInt()
            )
        )

        // Move player onto SELL pad
        sim.player.x = FarmWorld.SELL_PAD_X
        sim.player.y = FarmWorld.SELL_PAD_Y
        repeat(10) { sim.update(0.05f) }
        assertTrue("Sale should complete and spawn cash bundle", sim.totalSales >= 1)
        assertTrue("Cash bundle should be spawned", sim.cashBundles.isNotEmpty())

        // Walk to cash pile to vacuum money
        val moneyBefore = sim.money
        sim.player.x = FarmWorld.CASH_PILE_X
        sim.player.y = FarmWorld.CASH_PILE_Y
        sim.update(0.05f)
        assertTrue("Money should increase after collecting cash", sim.money > moneyBefore)
    }

    @Test
    fun standingOnUnlockPadDrainsMoneyAndUnlocksWorker() {
        val sim = GameSimulation()
        sim.money = 100L
        val workerPad = sim.unlockPads.first { it.id == "pad_worker_1" }

        sim.player.x = workerPad.worldX
        sim.player.y = workerPad.worldY
        repeat(50) { sim.update(0.05f) }

        assertTrue("Worker pad should be unlocked", workerPad.unlocked)
        assertTrue("Worker Ali should be unlocked", sim.workers.first { it.id == "worker_ali" }.unlocked)
        assertEquals(50L, sim.money)
    }

    @Test
    fun bakeryProcessesWheatIntoBread() {
        val sim = GameSimulation()
        val bakery = sim.stations.first { it.id == "bakery" }
        bakery.unlocked = true
        bakery.inputStock[ProductType.WHEAT] = 1

        repeat(70) { sim.update(0.05f) }
        assertTrue("Bakery should produce bread from wheat", bakery.outputItems.contains(ProductType.BREAD))
    }

    @Test
    fun upgradesIncreaseStatsAndDeductMoney() {
        val sim = GameSimulation()
        val cost = EconomyConfig.upgradeCost(UpgradeType.CARRY_CAPACITY, 0)
        sim.money = cost.toLong() + 10L

        assertTrue(sim.buyUpgrade(UpgradeType.CARRY_CAPACITY))
        assertEquals(1, sim.upgradeLevel(UpgradeType.CARRY_CAPACITY))
        assertEquals(10L, sim.money)
        assertTrue(EconomyConfig.carryCapacity(1) > EconomyConfig.carryCapacity(0))
    }

    @Test
    fun offlineEarningsCalculateWhenProgressExists() {
        val sim = GameSimulation()
        sim.workers.first { it.id == "worker_ali" }.unlocked = true
        val reward = sim.estimateOfflineEarnings(3600L) // 1 hour
        assertTrue("Offline reward should be positive after 1 hour with worker", reward > 0L)
    }

    @Test
    fun milestoneQuestAwardsBonusMoneyOnce() {
        val sim = GameSimulation()
        val startMoney = sim.money
        sim.totalSales = 5
        sim.update(0.05f)
        assertTrue("First 5 sales quest should be completed", "q_sales_5" in sim.completedQuests)
        assertEquals(startMoney + 40L, sim.money)
        sim.update(0.05f)
        assertEquals("Quest reward should only be granted once", startMoney + 40L, sim.money)
    }
}
