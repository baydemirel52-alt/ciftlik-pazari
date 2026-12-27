package com.ciftlikpazari.game.render

import android.content.Context
import android.graphics.Canvas
import com.ciftlikpazari.game.engine.IsoCamera
import com.ciftlikpazari.game.model.FarmWorld
import com.ciftlikpazari.game.simulation.GameSimulation

class FarmRenderer(context: Context) {
    val atlas = SpriteAtlas(context)
    val sprites = WorldSprites(atlas)
    val characters = CharacterRenderer(sprites)
    val hud = HudRenderer(sprites)

    private data class DrawItem(val depth: Float, val draw: () -> Unit)
    private val drawList = ArrayList<DrawItem>(160)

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

        // 1. Edge-to-edge lush meadow + organic curved ochre dirt paths
        sprites.drawGroundAndRoads(canvas, camera, t)

        // 2. Floor pads (SATIŞ, YÜKSELT, glossy unlock pads with sprite previews)
        hud.drawSpecialFloorPads(canvas, camera, t, sim.isPlayerOnSellPad())
        hud.drawUnlockPads(canvas, camera, sim.unlockPads, sim.unlockedPadIds(), sim.money, t)

        // 3. Directional glowing guide arrow around player
        val guide = sim.computeGuideTarget()
        hud.drawGuideArrow(canvas, camera, sim.player.x, sim.player.y, guide?.first, guide?.second, t)

        // 4. Depth-sorted 2.5D studio sprites & structures
        drawList.clear()

        // Iconic Red Barn + Silo
        drawList.add(DrawItem(camera.depthKey(FarmWorld.BARN_X, FarmWorld.BARN_Y, 0.5f)) {
            sprites.drawBarn(canvas, camera)
        })

        // Chicken Coop wooden fences (4.6..8.6, 5.2..8.6)
        drawList.add(DrawItem(camera.depthKey(6.6f, 5.2f)) {
            sprites.drawFenceLine(canvas, camera, 4.6f, 5.2f, 8.6f, 5.2f, 4)
        })
        drawList.add(DrawItem(camera.depthKey(4.6f, 6.9f)) {
            sprites.drawFenceLine(canvas, camera, 4.6f, 5.2f, 4.6f, 8.6f, 4)
        })
        drawList.add(DrawItem(camera.depthKey(6.3f, 8.6f)) {
            sprites.drawFenceLine(canvas, camera, 4.6f, 8.6f, 7.8f, 8.6f, 3)
        })
        drawList.add(DrawItem(camera.depthKey(8.6f, 6.6f)) {
            sprites.drawFenceLine(canvas, camera, 8.6f, 5.2f, 8.6f, 7.6f, 3)
        })

        // Cow Pasture wooden fences when unlocked (17.2..21.2, 9.5..13.3)
        if (sim.isStationUnlocked("cow_pasture")) {
            drawList.add(DrawItem(camera.depthKey(19.2f, 9.5f)) {
                sprites.drawFenceLine(canvas, camera, 17.2f, 9.5f, 21.2f, 9.5f, 4)
            })
            drawList.add(DrawItem(camera.depthKey(21.2f, 11.4f)) {
                sprites.drawFenceLine(canvas, camera, 21.2f, 9.5f, 21.2f, 13.3f, 4)
            })
            drawList.add(DrawItem(camera.depthKey(19.2f, 13.3f)) {
                sprites.drawFenceLine(canvas, camera, 17.2f, 13.3f, 21.2f, 13.3f, 4)
            })
        }

        // Production & Processing Stations
        for (st in sim.stations) {
            if (!st.unlocked) continue
            drawList.add(DrawItem(camera.depthKey(st.worldX, st.worldY, 0.2f)) {
                sprites.drawStation(canvas, camera, st, t)
            })
        }

        // Rustic Wooden Market Counter + Stacked Display Shelves
        val unlockedProducts = sim.unlockedProducts()
        drawList.add(DrawItem(camera.depthKey(13.1f, FarmWorld.COUNTER_Y, 0.35f)) {
            sprites.drawMarketCounter(canvas, camera, sim.shelves, unlockedProducts)
        })

        // 3D Green Cash Stacks piled beside register
        for (b in sim.cashBundles) {
            drawList.add(DrawItem(camera.depthKey(b.worldX, b.worldY, 0.05f + b.stackHeight * 0.01f)) {
                sprites.drawCashBundle(canvas, camera, b)
            })
        }

        // Chickens & Dairy Cows
        val cowsUnlocked = sim.isStationUnlocked("cow_pasture")
        for (animal in sim.animals) {
            if (animal.isCow && !cowsUnlocked) continue
            drawList.add(DrawItem(camera.depthKey(animal.x, animal.y)) {
                characters.drawAnimal(canvas, camera, animal)
            })
        }

        // Player Farmer (Elif / Kerem)
        drawList.add(DrawItem(camera.depthKey(sim.player.x, sim.player.y, 0.1f)) {
            characters.drawPlayer(canvas, camera, sim.player)
        })

        // AI Workers & Red Mini Tractor
        for (w in sim.workers) {
            if (!w.unlocked) continue
            drawList.add(DrawItem(camera.depthKey(w.x, w.y, 0.1f)) {
                characters.drawWorker(canvas, camera, w, t)
            })
        }

        // Customers & Golden-Crowned VIPs
        for (c in sim.customers) {
            drawList.add(DrawItem(camera.depthKey(c.x, c.y, 0.1f)) {
                characters.drawCustomer(canvas, camera, c)
            })
        }

        // Lush Perimeter Trees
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

        // 6. Clean compact customer order speech bubbles
        hud.drawCustomerBubbles(canvas, camera, sim.customers)

        // 7. Virtual joystick overlay
        hud.drawVirtualJoystick(canvas, joyActive, joyOx, joyOy, joyKx, joyKy, joyRadius)
    }
}
