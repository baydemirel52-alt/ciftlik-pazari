package com.ciftlikpazari.game.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.RectF
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class FloatingText(
    var wx: Float,
    var wy: Float,
    var wz: Float,
    val text: String,
    val color: Int,
    var age: Float = 0f,
    val duration: Float = 1.05f,
    val scale: Float = 1.0f
)

data class WorldParticle(
    var wx: Float,
    var wy: Float,
    var wz: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    val color: Int,
    val size: Float,
    var age: Float = 0f,
    val duration: Float = 0.7f,
    val gravity: Float = 4.5f,
    val isBill: Boolean = false
)

data class FlyingItemArc(
    val startX: Float,
    val startY: Float,
    val startZ: Float,
    val endX: Float,
    val endY: Float,
    val endZ: Float,
    val color: Int,
    val accentColor: Int,
    var progress: Float = 0f,
    val duration: Float = 0.24f
)

class ParticleSystem {
    val floatingTexts = mutableListOf<FloatingText>()
    val particles = mutableListOf<WorldParticle>()
    val flyingArcs = mutableListOf<FlyingItemArc>()

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
        style = Paint.Style.STROKE
        strokeWidth = 5f
        color = Color.argb(210, 35, 22, 12)
    }
    private val shapePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pt = PointF()
    private val rect = RectF()

    fun spawnFloatingText(wx: Float, wy: Float, text: String, color: Int, scale: Float = 1.0f) {
        if (floatingTexts.size > 40) floatingTexts.removeAt(0)
        floatingTexts.add(FloatingText(wx, wy, 1.35f, text, color, scale = scale))
    }

    fun spawnCashBurst(wx: Float, wy: Float, count: Int = 8) {
        repeat(count) {
            val ang = Random.nextFloat() * 6.283f
            val spd = 1.1f + Random.nextFloat() * 1.8f
            particles.add(
                WorldParticle(
                    wx = wx,
                    wy = wy,
                    wz = 0.5f,
                    vx = cos(ang) * spd,
                    vy = sin(ang) * spd,
                    vz = 2.2f + Random.nextFloat() * 1.8f,
                    color = 0xFF2ECC71.toInt(),
                    size = 13f,
                    duration = 0.65f,
                    gravity = 6.0f,
                    isBill = true
                )
            )
        }
    }

    fun spawnConfetti(wx: Float, wy: Float, count: Int = 26) {
        val colors = intArrayOf(
            0xFFFFD54F.toInt(), 0xFFFF7043.toInt(), 0xFF42A5F5.toInt(),
            0xFF66BB6A.toInt(), 0xFFEC407A.toInt(), 0xFFFFFFFF.toInt()
        )
        repeat(count) {
            val ang = Random.nextFloat() * 6.283f
            val spd = 1.2f + Random.nextFloat() * 3.0f
            particles.add(
                WorldParticle(
                    wx = wx,
                    wy = wy,
                    wz = 0.8f,
                    vx = cos(ang) * spd,
                    vy = sin(ang) * spd,
                    vz = 2.8f + Random.nextFloat() * 2.8f,
                    color = colors[it % colors.size],
                    size = 9f + Random.nextFloat() * 6f,
                    duration = 1.0f + Random.nextFloat() * 0.4f,
                    gravity = 5.2f
                )
            )
        }
    }

    fun spawnDust(wx: Float, wy: Float) {
        if (particles.size > 160) return
        particles.add(
            WorldParticle(
                wx = wx + (Random.nextFloat() - 0.5f) * 0.25f,
                wy = wy + (Random.nextFloat() - 0.5f) * 0.25f,
                wz = 0.08f,
                vx = (Random.nextFloat() - 0.5f) * 0.4f,
                vy = (Random.nextFloat() - 0.5f) * 0.4f,
                vz = 0.5f,
                color = 0xFFE6C99E.toInt(),
                size = 7f + Random.nextFloat() * 5f,
                duration = 0.35f,
                gravity = 0.2f
            )
        )
    }

    fun spawnSmoke(wx: Float, wy: Float, wz: Float) {
        if (particles.size > 160) return
        particles.add(
            WorldParticle(
                wx = wx + (Random.nextFloat() - 0.5f) * 0.15f,
                wy = wy + (Random.nextFloat() - 0.5f) * 0.15f,
                wz = wz,
                vx = 0.15f,
                vy = -0.25f,
                vz = 1.1f,
                color = 0xCCFFFFFF.toInt(),
                size = 11f + Random.nextFloat() * 6f,
                duration = 0.9f,
                gravity = -0.3f
            )
        )
    }

    fun spawnItemArc(
        startX: Float, startY: Float, startZ: Float,
        endX: Float, endY: Float, endZ: Float,
        color: Int, accentColor: Int
    ) {
        if (flyingArcs.size > 32) flyingArcs.removeAt(0)
        flyingArcs.add(FlyingItemArc(startX, startY, startZ, endX, endY, endZ, color, accentColor))
    }

    fun update(dt: Float) {
        val textIt = floatingTexts.iterator()
        while (textIt.hasNext()) {
            val ft = textIt.next()
            ft.age += dt
            ft.wz += dt * 1.45f
            if (ft.age >= ft.duration) textIt.remove()
        }

        val pIt = particles.iterator()
        while (pIt.hasNext()) {
            val p = pIt.next()
            p.age += dt
            p.wx += p.vx * dt
            p.wy += p.vy * dt
            p.wz = (p.wz + p.vz * dt).coerceAtLeast(0.02f)
            p.vz -= p.gravity * dt
            if (p.age >= p.duration) pIt.remove()
        }

        val aIt = flyingArcs.iterator()
        while (aIt.hasNext()) {
            val a = aIt.next()
            a.progress += dt / a.duration
            if (a.progress >= 1f) aIt.remove()
        }
    }

    fun render(canvas: Canvas, camera: IsoCamera) {
        // Flying item transfer arcs
        for (a in flyingArcs) {
            val t = a.progress.coerceIn(0f, 1f)
            val wx = a.startX + (a.endX - a.startX) * t
            val wy = a.startY + (a.endY - a.startY) * t
            val arcLift = 4f * t * (1f - t) * 1.1f
            val wz = a.startZ + (a.endZ - a.startZ) * t + arcLift
            camera.worldToScreen(wx, wy, wz, pt)
            val r = camera.tileW * 0.11f
            shapePaint.color = a.accentColor
            canvas.drawCircle(pt.x, pt.y + 3f, r, shapePaint)
            shapePaint.color = a.color
            canvas.drawCircle(pt.x, pt.y, r * 0.85f, shapePaint)
        }

        // Particles & flying bills
        for (p in particles) {
            val alpha = ((1f - (p.age / p.duration)) * 255).toInt().coerceIn(0, 255)
            camera.worldToScreen(p.wx, p.wy, p.wz, pt)
            shapePaint.color = (p.color and 0x00FFFFFF) or (alpha shl 24)
            if (p.isBill) {
                rect.set(pt.x - p.size, pt.y - p.size * 0.55f, pt.x + p.size, pt.y + p.size * 0.55f)
                canvas.drawRoundRect(rect, 4f, 4f, shapePaint)
            } else {
                canvas.drawCircle(pt.x, pt.y, p.size * (0.5f + 0.5f * (1f - p.age / p.duration)), shapePaint)
            }
        }

        // Floating cash & feedback texts
        for (ft in floatingTexts) {
            val t = (ft.age / ft.duration).coerceIn(0f, 1f)
            val alpha = ((1f - t * t) * 255).toInt().coerceIn(0, 255)
            camera.worldToScreen(ft.wx, ft.wy, ft.wz, pt)
            val sz = (camera.tileW * 0.24f * ft.scale).coerceIn(26f, 52f)
            strokePaint.textSize = sz
            strokePaint.alpha = alpha
            textPaint.textSize = sz
            textPaint.color = ft.color
            textPaint.alpha = alpha
            canvas.drawText(ft.text, pt.x, pt.y, strokePaint)
            canvas.drawText(ft.text, pt.x, pt.y, textPaint)
        }
    }
}
