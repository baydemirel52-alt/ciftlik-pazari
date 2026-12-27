package com.ciftlikpazari.game.render

import android.graphics.Canvas
import com.ciftlikpazari.game.engine.IsoCamera
import com.ciftlikpazari.game.model.FarmWorld
import com.ciftlikpazari.game.simulation.GameSimulation

class FarmRenderer {
    val sprites = WorldSprites()
    val characters = CharacterRenderer(sprites)
    val hud = HudRenderer(sprites)

    private data class DrawItem(val depth: Float, val draw: () -> Unit)
    private val drawList = ArrayList<DrawItem>(128)

    fun render(
        canvas: Canvas,
        camera: IsoCamera,
        sim: GameSimulation,
        joyActive: Boolean,
        joyOx: Float,
        joyOy: Float,
        joyKx: Float,
        joyKy: Float,
        joyRadius: Float
    ) {
        val t = sim.elapsedTime

        // 1. Ground, grass tiles, dirt paths, flowers
        sprites.drawGroundAndRoads(canvas, camera, t)

        // 2. Floor pads (SATIŞ, YÜKSELT, unlock pads)
        hud.drawSpecialFloorPads(canvas, camera, t, sim.isPlayerOnSellPad())
        hud.drawUnlockPads(canvas, camera, sim.unlockPads, sim.unlockedPadIds(), sim.money, t)

        // 3. Directional guide arrow on ground around player
        val guide = sim.computeGuideTarget()
        hud.drawGuideArrow(canvas, camera, sim.player.x, sim.player.y, guide?.first, guide?.second, t)

        // 4. Y-sorted 2.5D entities & structures
        drawList.clear()

        // Barn landmark
        drawList.add(DrawItem(camera.depthKey(FarmWorld.BARN_X, FarmWorld.BARN_Y, 0.5f)) {
            sprites.drawBarn(canvas, camera)
        })

        // Coop wooden fences (enclosing 5.0..8.6, 5.5..8.7)
        drawList.add(DrawItem(camera.depthKey(6.8f, 5.5f)) {
            sprites.drawFenceLine(canvas, camera, 5.0f, 5.5f, 8.6f, 5.5f, 4)
        })
        drawList.add(DrawItem(camera.depthKey(5.0f, 7.1f)) {
            sprites.drawFenceLine(canvas, camera, 5.0f, 5.5f, 5.0f, 8.7f, 4)
        })
        drawList.add(DrawItem(camera.depthKey(6.8f, 8.7f)) {
            sprites.drawFenceLine(canvas, camera, 5.0f, 8.7f, 7.9f, 8.7f, 3)
        })
        drawList.add(DrawItem(camera.depthKey(8.6f, 6.8f)) {
            sprites.drawFenceLine(canvas, camera, 8.6f, 5.5f, 8.6f, 7.8f, 3)
        })

        // Cow pasture wooden fences when unlocked (16.4..20.0, 9.0..12.6)
        if (sim.isStationUnlocked("cow_pasture")) {
            drawList.add(DrawItem(camera.depthKey(18.2f, 9.0f)) {
                sprites.drawFenceLine(canvas, camera, 16.5f, 9.0f, 20.0f, 9.0f, 4)
            })
            drawList.add(DrawItem(camera.depthKey(20.0f, 10.8f)) {
                sprites.drawFenceLine(canvas, camera, 20.0f, 9.0f, 20.0f, 12.5f, 4)
            })
            drawList.add(DrawItem(camera.depthKey(18.2f, 12.5f)) {
                sprites.drawFenceLine(canvas, camera, 16.5f, 12.5f, 20.0f, 12.5f, 4)
            })
        }

        // Stations
        for (st in sim.stations) {
            if (!st.unlocked) continue
            drawList.add(DrawItem(camera.depthKey(st.worldX, st.worldY, 0.2f)) {
                sprites.drawStation(canvas, camera, st, t)
            })
        }

        // Market counter + shelves
        val unlockedProducts = sim.unlockedProducts()
        drawList.add(DrawItem(camera.depthKey(13.1f, FarmWorld.COUNTER_Y, 0.35f)) {
            sprites.drawMarketCounter(canvas, camera, sim.shelves, unlockedProducts)
        })

        // Cash bundles piled near register
        for (b in sim.cashBundles) {
            drawList.add(DrawItem(camera.depthKey(b.worldX, b.worldY, 0.05f + b.stackHeight * 0.01f)) {
                sprites.drawCashBundle(canvas, camera, b, t)
            })
        }

        // Ambient chickens & cows
        val cowsUnlocked = sim.isStationUnlocked("cow_pasture")
        for (animal in sim.animals) {
            if (animal.isCow && !cowsUnlocked) continue
            drawList.add(DrawItem(camera.depthKey(animal.x, animal.y)) {
                characters.drawAnimal(canvas, camera, animal)
            })
        }

        // Player
        drawList.add(DrawItem(camera.depthKey(sim.player.x, sim.player.y, 0.1f)) {
            characters.drawPlayer(canvas, camera, sim.player)
        })

        // AI Workers & Tractor
        for (w in sim.workers) {
            if (!w.unlocked) continue
            drawList.add(DrawItem(camera.depthKey(w.x, w.y, 0.1f)) {
                characters.drawWorker(canvas, camera, w, t)
            })
        }

        // Customers
        for (c in sim.customers) {
            drawList.add(DrawItem(camera.depthKey(c.x, c.y, 0.1f)) {
                characters.drawCustomer(canvas, camera, c)
            })
        }

        // Decorative trees around farm perimeter
        for (tree in FarmWorld.TREE_POSITIONS) {
            drawList.add(DrawItem(camera.depthKey(tree.x, tree.y)) {
                sprites.drawTree(canvas, camera, tree.x, tree.y, t)
            })
        }

        drawList.sortBy { it.depth }
        for (item in drawList) {
            item.draw()
        }

        // 5. Particles, flying items, floating +₺ text
        sim.particles.render(canvas, camera)

        // 6. Customer order speech bubbles on top
        hud.drawCustomerBubbles(canvas, camera, sim.customers)

        // 7. Virtual joystick overlay
        hud.drawVirtualJoystick(canvas, joyActive, joyOx, joyOy, joyKx, joyKy, joyRadius)
    }
}
