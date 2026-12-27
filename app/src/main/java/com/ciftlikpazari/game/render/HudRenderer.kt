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
import com.ciftlikpazari.game.model.UnlockPad
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class HudRenderer(private val sprites: WorldSprites) {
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
        strokeWidth = 5f
        color = 0xFF2B1E16.toInt()
    }
    private val pt = PointF()
    private val rect = RectF()
    private val path = Path()

    fun drawSpecialFloorPads(canvas: Canvas, camera: IsoCamera, timeSec: Float, playerOnSell: Boolean) {
        val pulse = 0.5f + 0.5f * sin(timeSec * 4.5f)

        // Glowing cyan SATIŞ pad (iconic from screenshot 1!)
        val sellFill = if (playerOnSell) Color.argb(215, 77, 208, 225) else Color.argb(165, 41, 182, 246)
        sprites.drawIsoDiamond(
            canvas, camera,
            FarmWorld.SELL_PAD_X, FarmWorld.SELL_PAD_Y,
            1.02f + pulse * 0.05f, 0.88f + pulse * 0.05f, 0.03f,
            sellFill, Color.WHITE, 5f
        )
        camera.worldToScreen(FarmWorld.SELL_PAD_X, FarmWorld.SELL_PAD_Y, 0.08f, pt)
        val sz = camera.tileW * 0.22f
        textOutline.textSize = sz
        textPaint.textSize = sz
        textPaint.color = Color.WHITE
        canvas.drawText("SATIŞ", pt.x, pt.y + sz * 0.32f, textOutline)
        canvas.drawText("SATIŞ", pt.x, pt.y + sz * 0.32f, textPaint)

        // Golden Upgrade Booth floor pad
        sprites.drawIsoDiamond(
            canvas, camera,
            FarmWorld.UPGRADE_BOOTH_X, FarmWorld.UPGRADE_BOOTH_Y,
            0.85f, 0.78f, 0.03f,
            Color.argb(165, 255, 193, 7), 0xFFFFF8E1.toInt(), 4.5f
        )
        camera.worldToScreen(FarmWorld.UPGRADE_BOOTH_X, FarmWorld.UPGRADE_BOOTH_Y, 0.08f, pt)
        val usz = camera.tileW * 0.17f
        textOutline.textSize = usz
        textPaint.textSize = usz
        textPaint.color = 0xFFFFF8E1.toInt()
        canvas.drawText("⬆ YÜKSELT", pt.x, pt.y + usz * 0.3f, textOutline)
        canvas.drawText("⬆ YÜKSELT", pt.x, pt.y + usz * 0.3f, textPaint)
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
            val glowBorder = if (affordable) 0xFF69F0AE.toInt() else Color.WHITE
            val bgColor = if (affordable) Color.argb(175, 46, 125, 50) else Color.argb(145, 55, 71, 79)

            // Outer white-bordered isometric pad
            val padSize = 0.92f + if (affordable) pulse * 0.06f else 0f
            sprites.drawIsoDiamond(canvas, camera, pad.worldX, pad.worldY, padSize, padSize * 0.9f, 0.03f, bgColor, glowBorder, 5f)

            // Progress fill inside pad as cash drains in
            if (pad.fillRatio > 0.01f) {
                val r = padSize * pad.fillRatio
                sprites.drawIsoDiamond(canvas, camera, pad.worldX, pad.worldY, r, r * 0.9f, 0.04f, Color.argb(200, 102, 187, 106))
            }

            // Icon + label + remaining price
            camera.worldToScreen(pad.worldX, pad.worldY, 0.12f, pt)
            val iconSz = camera.tileW * 0.26f
            textPaint.textSize = iconSz
            textPaint.color = Color.WHITE
            canvas.drawText(pad.icon, pt.x, pt.y - iconSz * 0.18f, textPaint)

            val priceText = EconomyConfig.formatCompact(pad.remainingCost)
            val priceSz = camera.tileW * 0.20f
            textOutline.textSize = priceSz
            textPaint.textSize = priceSz
            textPaint.color = if (affordable) 0xFFFFEB3B.toInt() else Color.WHITE
            canvas.drawText(priceText, pt.x, pt.y + priceSz * 0.82f, textOutline)
            canvas.drawText(priceText, pt.x, pt.y + priceSz * 0.82f, textPaint)

            val labelSz = camera.tileW * 0.135f
            textOutline.textSize = labelSz
            textPaint.textSize = labelSz
            textPaint.color = 0xFFFFF8E1.toInt()
            canvas.drawText(pad.label, pt.x, pt.y + priceSz * 1.45f, textOutline)
            canvas.drawText(pad.label, pt.x, pt.y + priceSz * 1.45f, textPaint)
        }
    }

    fun drawCustomerBubbles(canvas: Canvas, camera: IsoCamera, customers: List<CustomerState>) {
        for (c in customers) {
            if (c.phase != CustomerPhase.WAITING || c.remainingNeeded <= 0) continue
            camera.worldToScreen(c.x, c.y, 1.85f, pt)
            val bw = camera.tileW * 0.72f
            val bh = camera.tileW * 0.42f
            rect.set(pt.x - bw * 0.5f, pt.y - bh, pt.x + bw * 0.5f, pt.y)

            // Bubble shadow & card
            fill.color = if (c.isVip) 0xFFFFF8E1.toInt() else Color.WHITE
            canvas.drawRoundRect(rect, bh * 0.45f, bh * 0.45f, fill)
            stroke.color = if (c.isVip) 0xFFFFB300.toInt() else 0xFF4CAF50.toInt()
            stroke.strokeWidth = if (c.isVip) 5f else 3.5f
            canvas.drawRoundRect(rect, bh * 0.45f, bh * 0.45f, stroke)

            // Little pointer triangle
            path.reset()
            path.moveTo(pt.x - 10f, pt.y)
            path.lineTo(pt.x + 10f, pt.y)
            path.lineTo(pt.x, pt.y + 12f)
            path.close()
            canvas.drawPath(path, fill)

            // Order icon + quantity
            val sz = bh * 0.56f
            textPaint.textSize = sz
            textPaint.color = 0xFF2B1E16.toInt()
            val prefix = if (c.isVip) "👑" else ""
            canvas.drawText("$prefix${c.desiredProduct.emoji} x${c.remainingNeeded}", pt.x, pt.y - bh * 0.30f, textPaint)

            // Patience mini bar underneath
            val ratio = (c.patience / c.maxPatience).coerceIn(0f, 1f)
            val barW = bw * 0.78f
            val barY = pt.y - bh - 10f
            fill.color = 0x99000000.toInt()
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
        val orbit = camera.tileW * (0.62f + 0.06f * sin(timeSec * 6f))
        val ax = pScreen.x + cos(angle) * orbit
        val ay = pScreen.y + sin(angle) * orbit

        canvas.save()
        canvas.translate(ax, ay)
        canvas.rotate(Math.toDegrees(angle.toDouble()).toFloat())
        val s = camera.tileW * 0.17f
        path.reset()
        path.moveTo(s * 1.15f, 0f)
        path.lineTo(-s * 0.7f, -s * 0.78f)
        path.lineTo(-s * 0.32f, 0f)
        path.lineTo(-s * 0.7f, s * 0.78f)
        path.close()
        fill.color = 0xFF29E3FF.toInt()
        canvas.drawPath(path, fill)
        stroke.color = 0xFF004D66.toInt()
        stroke.strokeWidth = 3.5f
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
        fill.color = Color.argb(55, 255, 255, 255)
        canvas.drawCircle(originX, originY, radius, fill)
        stroke.color = Color.argb(150, 255, 255, 255)
        stroke.strokeWidth = 4f
        canvas.drawCircle(originX, originY, radius, stroke)

        fill.color = Color.argb(210, 255, 248, 225)
        canvas.drawCircle(knobX, knobY, radius * 0.42f, fill)
        stroke.color = Color.argb(220, 255, 179, 0)
        stroke.strokeWidth = 4f
        canvas.drawCircle(knobX, knobY, radius * 0.42f, stroke)
    }
}
