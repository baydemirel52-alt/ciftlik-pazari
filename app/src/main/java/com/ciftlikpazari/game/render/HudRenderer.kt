package com.ciftlikpazari.game.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import com.ciftlikpazari.game.engine.IsoCamera
import com.ciftlikpazari.game.model.CustomerPhase
import com.ciftlikpazari.game.model.CustomerState
import com.ciftlikpazari.game.model.EconomyConfig
import com.ciftlikpazari.game.model.FarmWorld
import com.ciftlikpazari.game.model.ProductType
import com.ciftlikpazari.game.model.UnlockPad
import com.ciftlikpazari.game.model.UnlockTargetKind
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class HudRenderer(private val sprites: WorldSprites) {
    private val atlas = sprites.atlas
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val textOutline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = 0xFF2B1E16.toInt()
    }
    private val pt = PointF()
    private val rect = RectF()
    private val path = Path()

    fun drawSpecialFloorPads(canvas: Canvas, camera: IsoCamera, timeSec: Float, playerOnSell: Boolean) {
        val pulse = 0.5f + 0.5f * sin(timeSec * 4.5f)

        // Glowing cyan SATIŞ floor pad (straight from screenshot 1!)
        val sellFill = if (playerOnSell) Color.argb(225, 77, 232, 245) else Color.argb(180, 41, 198, 246)
        sprites.drawIsoDiamond(
            canvas, camera,
            FarmWorld.SELL_PAD_X, FarmWorld.SELL_PAD_Y,
            1.02f + pulse * 0.06f, 0.90f + pulse * 0.06f, 0.03f,
            sellFill, Color.WHITE, 6f
        )
        camera.worldToScreen(FarmWorld.SELL_PAD_X, FarmWorld.SELL_PAD_Y, 0.08f, pt)
        val sz = (camera.tileW * 0.21f).coerceIn(26f, 52f)
        textOutline.textSize = sz
        textPaint.textSize = sz
        textPaint.color = Color.WHITE
        canvas.drawText("SATIŞ", pt.x, pt.y + sz * 0.34f, textOutline)
        canvas.drawText("SATIŞ", pt.x, pt.y + sz * 0.34f, textPaint)

        // Dedicated Golden Upgrade Booth floor pad
        sprites.drawIsoDiamond(
            canvas, camera,
            FarmWorld.UPGRADE_BOOTH_X, FarmWorld.UPGRADE_BOOTH_Y,
            0.88f, 0.80f, 0.03f,
            Color.argb(185, 255, 193, 7), 0xFFFFF8E1.toInt(), 5.5f
        )
        camera.worldToScreen(FarmWorld.UPGRADE_BOOTH_X, FarmWorld.UPGRADE_BOOTH_Y, 0.08f, pt)
        val usz = (camera.tileW * 0.16f).coerceIn(22f, 40f)
        textOutline.textSize = usz
        textPaint.textSize = usz
        textPaint.color = 0xFFFFF8E1.toInt()
        canvas.drawText("⬆ YÜKSELT", pt.x, pt.y + usz * 0.32f, textOutline)
        canvas.drawText("⬆ YÜKSELT", pt.x, pt.y + usz * 0.32f, textPaint)
    }

    fun drawUnlockPads(
        canvas: Canvas,
        camera: IsoCamera,
        pads: List<UnlockPad>,
        unlockedPadIds: Set<String>,
        playerMoney: Long,
        timeSec: Float
    ) {
        val pulse = 0.5f + 0.5f * sin(timeSec * 3.8f)
        for (pad in pads) {
            if (pad.unlocked) continue
            if (pad.prerequisiteId != null && pad.prerequisiteId !in unlockedPadIds) continue

            val affordable = playerMoney >= pad.remainingCost
            val border = if (affordable) 0xFF69F0AE.toInt() else Color.WHITE
            val bgColor = if (affordable) Color.argb(190, 56, 142, 60) else Color.argb(155, 48, 66, 76)

            val padSize = 0.98f + if (affordable) pulse * 0.07f else 0f
            sprites.drawIsoDiamond(canvas, camera, pad.worldX, pad.worldY, padSize, padSize * 0.90f, 0.03f, bgColor, border, 6f)

            // Smooth green fill progress while paying
            if (pad.fillRatio > 0.01f) {
                val r = padSize * pad.fillRatio
                sprites.drawIsoDiamond(canvas, camera, pad.worldX, pad.worldY, r, r * 0.90f, 0.04f, Color.argb(215, 102, 224, 118))
            }

            // Crisp preview sprite icon right inside the floor unlock pad!
            camera.worldToScreen(pad.worldX, pad.worldY, 0.10f, pt)
            val previewBmp = padPreviewBitmap(pad)
            atlas.drawAnchored(canvas, previewBmp, pt.x, pt.y + 4f, camera.tileW * 0.44f, anchorYRatio = 0.85f)

            // Clean price pill underneath
            val priceText = EconomyConfig.formatCompact(pad.remainingCost)
            val priceSz = (camera.tileW * 0.17f).coerceIn(24f, 40f)
            textOutline.textSize = priceSz
            textPaint.textSize = priceSz
            textPaint.color = if (affordable) 0xFFFFEB3B.toInt() else Color.WHITE
            canvas.drawText(priceText, pt.x, pt.y + priceSz * 0.95f, textOutline)
            canvas.drawText(priceText, pt.x, pt.y + priceSz * 0.95f, textPaint)

            val labelSz = (camera.tileW * 0.12f).coerceIn(17f, 28f)
            textOutline.textSize = labelSz
            textPaint.textSize = labelSz
            textPaint.color = 0xFFFFF8E1.toInt()
            canvas.drawText(pad.label, pt.x, pt.y + priceSz * 1.65f, textOutline)
            canvas.drawText(pad.label, pt.x, pt.y + priceSz * 1.65f, textPaint)
        }
    }

    private fun padPreviewBitmap(pad: UnlockPad) = when (pad.targetKind) {
        UnlockTargetKind.WORKER_COLLECTOR_1 -> atlas.workerAli
        UnlockTargetKind.WORKER_CASHIER -> atlas.cashier
        UnlockTargetKind.WORKER_COLLECTOR_2 -> atlas.workerZeynep
        UnlockTargetKind.TRACTOR -> atlas.tractor
        UnlockTargetKind.STATION -> when (pad.targetStationId) {
            "wheat_field" -> atlas.productBitmap(ProductType.WHEAT)
            "cow_pasture" -> atlas.cow
            "bakery" -> atlas.bakery
            "dairy" -> atlas.dairy
            "patisserie" -> atlas.patisserie
            else -> atlas.productBitmap(ProductType.EGG)
        }
    }

    /**
     * Clean, compact, non-overlapping speech bubbles with REAL 3D product sprites inside (matching Screenshot 2!).
     */
    fun drawCustomerBubbles(canvas: Canvas, camera: IsoCamera, customers: List<CustomerState>) {
        for (c in customers) {
            if (c.phase != CustomerPhase.WAITING || c.remainingNeeded <= 0) continue
            camera.worldToScreen(c.x, c.y, 1.55f, pt)
            val bw = (camera.tileW * 0.62f).coerceIn(92f, 155f)
            val bh = (camera.tileW * 0.34f).coerceIn(50f, 82f)
            rect.set(pt.x - bw * 0.5f, pt.y - bh, pt.x + bw * 0.5f, pt.y)

            // Crisp rounded bubble card
            fill.color = if (c.isVip) 0xFFFFF8DC.toInt() else Color.WHITE
            canvas.drawRoundRect(rect, bh * 0.42f, bh * 0.42f, fill)
            stroke.color = if (c.isVip) 0xFFFFB300.toInt() else 0xFF43A047.toInt()
            stroke.strokeWidth = if (c.isVip) 5.5f else 4f
            canvas.drawRoundRect(rect, bh * 0.42f, bh * 0.42f, stroke)

            // Pointer tail
            path.reset()
            path.moveTo(pt.x - 10f, pt.y - 1f)
            path.lineTo(pt.x + 10f, pt.y - 1f)
            path.lineTo(pt.x, pt.y + 12f)
            path.close()
            canvas.drawPath(path, fill)

            // Real 3D product sprite on left side of bubble
            val prodBmp = atlas.productBitmap(c.desiredProduct)
            val iconW = if (c.desiredProduct == ProductType.MILK) bh * 0.48f else bh * 0.72f
            atlas.drawAnchored(canvas, prodBmp, pt.x - bw * 0.21f, pt.y - bh * 0.14f, iconW, anchorYRatio = 0.85f)

            // Crisp bold quantity text on right side
            val sz = bh * 0.50f
            textPaint.textSize = sz
            textPaint.color = if (c.isVip) 0xFFE65100.toInt() else 0xFF2B1E16.toInt()
            canvas.drawText("x${c.remainingNeeded}", pt.x + bw * 0.20f, pt.y - bh * 0.31f, textPaint)

            // Slim patience bar just above bubble
            val ratio = (c.patience / c.maxPatience).coerceIn(0f, 1f)
            val barW = bw * 0.76f
            val barY = pt.y - bh - 11f
            fill.color = 0xAA2B1E16.toInt()
            canvas.drawRoundRect(pt.x - barW * 0.5f, barY, pt.x + barW * 0.5f, barY + 7f, 4f, 4f, fill)
            fill.color = when {
                ratio > 0.5f -> 0xFF66BB6A.toInt()
                ratio > 0.25f -> 0xFFFFCA28.toInt()
                else -> 0xFFEF5350.toInt()
            }
            canvas.drawRoundRect(pt.x - barW * 0.5f, barY, pt.x - barW * 0.5f + barW * ratio, barY + 7f, 4f, 4f, fill)
        }
    }

    fun drawGuideArrow(
        canvas: Canvas,
        camera: IsoCamera,
        playerX: Float,
        playerY: Float,
        targetX: Float?,
        targetY: Float?,
        timeSec: Float
    ) {
        if (targetX == null || targetY == null) return
        val pScreen = camera.worldToScreen(playerX, playerY, 0.08f, PointF())
        val tScreen = camera.worldToScreen(targetX, targetY, 0.08f, PointF())
        val dx = tScreen.x - pScreen.x
        val dy = tScreen.y - pScreen.y
        val dist = kotlin.math.sqrt(dx * dx + dy * dy)
        if (dist < camera.tileW * 0.85f) return

        val angle = atan2(dy, dx)
        val orbit = camera.tileW * (0.52f + 0.05f * sin(timeSec * 6f))
        val ax = pScreen.x + cos(angle) * orbit
        val ay = pScreen.y + sin(angle) * orbit

        canvas.save()
        canvas.translate(ax, ay)
        canvas.rotate(Math.toDegrees(angle.toDouble()).toFloat())
        val s = camera.tileW * 0.14f
        path.reset()
        path.moveTo(s * 1.15f, 0f)
        path.lineTo(-s * 0.7f, -s * 0.78f)
        path.lineTo(-s * 0.30f, 0f)
        path.lineTo(-s * 0.7f, s * 0.78f)
        path.close()
        fill.color = 0xFF29E3FF.toInt()
        canvas.drawPath(path, fill)
        stroke.color = 0xFF004D66.toInt()
        stroke.strokeWidth = 4f
        canvas.drawPath(path, stroke)
        canvas.restore()
    }

    fun drawVirtualJoystick(
        canvas: Canvas,
        active: Boolean,
        originX: Float,
        originY: Float,
        knobX: Float,
        knobY: Float,
        radius: Float
    ) {
        if (!active) return
        fill.color = Color.argb(58, 255, 255, 255)
        canvas.drawCircle(originX, originY, radius, fill)
        stroke.color = Color.argb(165, 255, 255, 255)
        stroke.strokeWidth = 4.5f
        canvas.drawCircle(originX, originY, radius, stroke)

        fill.color = Color.argb(225, 255, 248, 225)
        canvas.drawCircle(knobX, knobY, radius * 0.42f, fill)
        stroke.color = Color.argb(235, 255, 179, 0)
        stroke.strokeWidth = 4.5f
        canvas.drawCircle(knobX, knobY, radius * 0.42f, stroke)
    }
}
