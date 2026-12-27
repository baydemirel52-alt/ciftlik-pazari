package com.ciftlikpazari.game.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import com.ciftlikpazari.game.engine.IsoCamera
import com.ciftlikpazari.game.model.AmbientAnimal
import com.ciftlikpazari.game.model.CharacterStyle
import com.ciftlikpazari.game.model.CustomerPhase
import com.ciftlikpazari.game.model.CustomerState
import com.ciftlikpazari.game.model.PlayerState
import com.ciftlikpazari.game.model.ProductType
import com.ciftlikpazari.game.model.WorkerRole
import com.ciftlikpazari.game.model.WorkerState
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

class CharacterRenderer(private val sprites: WorldSprites) {
    private val atlas = sprites.atlas
    private val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 5f
        color = 0xFFFFD54F.toInt()
    }
    private val pt = PointF()

    fun drawPlayer(canvas: Canvas, camera: IsoCamera, player: PlayerState) {
        val bmp = if (player.style == CharacterStyle.FEMALE) atlas.playerFemale else atlas.playerMale
        val flipX = cos(player.facingAngle) < -0.15f
        drawCharacterSprite(
            canvas = canvas,
            camera = camera,
            bmp = bmp,
            wx = player.x,
            wy = player.y,
            walkCycle = player.walkCycle,
            isMoving = player.isMoving,
            flipX = flipX,
            widthTiles = 0.68f,
            carriedItems = player.carriedItems,
            isVip = false
        )
    }

    fun drawWorker(canvas: Canvas, camera: IsoCamera, worker: WorkerState, timeSec: Float) {
        if (!worker.unlocked) return
        if (worker.role == WorkerRole.TRACTOR) {
            drawTractor(canvas, camera, worker, timeSec)
            return
        }
        val bmp = when (worker.id) {
            "worker_ali" -> atlas.workerAli
            "worker_ayse" -> atlas.cashier
            "worker_zeynep" -> atlas.workerZeynep
            else -> atlas.workerAli
        }
        val flipX = cos(worker.facingAngle) < -0.15f
        drawCharacterSprite(
            canvas = canvas,
            camera = camera,
            bmp = bmp,
            wx = worker.x,
            wy = worker.y,
            walkCycle = worker.walkCycle,
            isMoving = worker.isMoving,
            flipX = flipX,
            widthTiles = 0.64f,
            carriedItems = worker.carriedItems,
            isVip = false
        )
    }

    fun drawCustomer(canvas: Canvas, camera: IsoCamera, customer: CustomerState) {
        val bmp = atlas.customerBitmap(customer.id, customer.isVip)
        val moving = customer.phase != CustomerPhase.WAITING
        val flipX = cos(customer.facingAngle) < -0.15f
        drawCharacterSprite(
            canvas = canvas,
            camera = camera,
            bmp = bmp,
            wx = customer.x,
            wy = customer.y,
            walkCycle = customer.walkCycle,
            isMoving = moving,
            flipX = flipX,
            widthTiles = if (customer.isVip) 0.78f else 0.64f,
            carriedItems = emptyList(),
            isVip = customer.isVip
        )
    }

    private fun drawCharacterSprite(
        canvas: Canvas,
        camera: IsoCamera,
        bmp: Bitmap,
        wx: Float,
        wy: Float,
        walkCycle: Float,
        isMoving: Boolean,
        flipX: Boolean,
        widthTiles: Float,
        carriedItems: List<ProductType>,
        isVip: Boolean
    ) {
        camera.worldToScreen(wx, wy, 0f, pt)
        val u = camera.tileW * widthTiles

        // Soft ground shadow
        sprites.drawSoftShadow(canvas, pt.x, pt.y + 4f, u * 0.42f, u * 0.19f)

        // VIP glowing golden ring on floor
        if (isVip) {
            auraPaint.color = Color.argb(220, 255, 213, 79)
            canvas.drawOval(pt.x - u * 0.58f, pt.y - u * 0.24f, pt.x + u * 0.58f, pt.y + u * 0.30f, auraPaint)
        }

        // Lively squash-and-stretch + playful waddle tilt while walking!
        val hop = if (isMoving) abs(sin(walkCycle * 8.5f)) * u * 0.13f else 0f
        val tilt = if (isMoving) sin(walkCycle * 8.5f) * 5.2f else 0f
        val sx = if (isMoving) 1f + sin(walkCycle * 17f) * 0.045f else 1f
        val sy = if (isMoving) 1f - sin(walkCycle * 17f) * 0.045f else 1f

        atlas.drawAnchored(
            canvas = canvas,
            bmp = bmp,
            anchorX = pt.x,
            anchorY = pt.y - hop + 6f,
            targetWidth = u,
            anchorYRatio = 0.94f,
            flipX = flipX,
            scaleX = sx,
            scaleY = sy,
            rotationDeg = tilt
        )

        // Swaying tower of real 3D product sprites carried in front of character!
        if (carriedItems.isNotEmpty()) {
            val maxDraw = carriedItems.size.coerceAtMost(14)
            val handOffsetX = if (flipX) -0.22f else 0.22f
            for (i in 0 until maxDraw) {
                val swayX = if (isMoving) sin(walkCycle * 8.5f - i * 0.28f) * 0.045f * i else 0f
                val itemZ = 0.55f + i * 0.18f
                sprites.drawProductSprite(
                    canvas, camera,
                    wx + handOffsetX + swayX,
                    wy + 0.18f,
                    itemZ,
                    carriedItems[i],
                    scale = 0.92f
                )
            }
        }
    }

    private fun drawTractor(canvas: Canvas, camera: IsoCamera, tractor: WorkerState, timeSec: Float) {
        camera.worldToScreen(tractor.x, tractor.y, 0f, pt)
        val vib = if (tractor.isMoving) sin(timeSec * 28f) * 3.5f else sin(timeSec * 8f) * 1.2f
        val flipX = cos(tractor.facingAngle) > 0.15f

        sprites.drawSoftShadow(canvas, pt.x, pt.y + 8f, camera.tileW * 0.62f, camera.tileH * 0.36f)
        atlas.drawAnchored(
            canvas = canvas,
            bmp = atlas.tractor,
            anchorX = pt.x,
            anchorY = pt.y + 12f + vib,
            targetWidth = camera.tileW * 1.28f,
            anchorYRatio = 0.90f,
            flipX = flipX,
            scaleX = 1f + (if (tractor.isMoving) sin(timeSec * 24f) * 0.025f else 0f),
            scaleY = 1f - (if (tractor.isMoving) sin(timeSec * 24f) * 0.025f else 0f)
        )

        // Stacked harvested cargo on rear tractor rack!
        if (tractor.carriedItems.isNotEmpty()) {
            sprites.drawStackedProductsAt(canvas, camera, tractor.x - 0.35f, tractor.y - 0.25f, 0.72f, tractor.carriedItems)
        }
    }

    fun drawAnimal(canvas: Canvas, camera: IsoCamera, animal: AmbientAnimal) {
        camera.worldToScreen(animal.x, animal.y, 0f, pt)
        val hop = abs(sin(animal.walkPhase * 9f)) * 9f
        val tilt = sin(animal.walkPhase * 9f) * 4f

        if (!animal.isCow) {
            sprites.drawSoftShadow(canvas, pt.x, pt.y + 3f, camera.tileW * 0.20f, camera.tileH * 0.12f)
            // Studio chicken faces left by default -> flipX when moving right
            atlas.drawAnchored(
                canvas, atlas.chicken, pt.x, pt.y - hop + 5f,
                camera.tileW * 0.44f, anchorYRatio = 0.92f,
                flipX = animal.facingRight, rotationDeg = tilt
            )
        } else {
            sprites.drawSoftShadow(canvas, pt.x, pt.y + 5f, camera.tileW * 0.42f, camera.tileH * 0.24f)
            atlas.drawAnchored(
                canvas, atlas.cow, pt.x, pt.y - hop * 0.45f + 8f,
                camera.tileW * 0.92f, anchorYRatio = 0.90f,
                flipX = !animal.facingRight, rotationDeg = tilt * 0.45f
            )
        }
    }
}
