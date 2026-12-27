package com.ciftlikpazari.game.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.RectF
import com.ciftlikpazari.game.engine.IsoCamera
import com.ciftlikpazari.game.model.AmbientAnimal
import com.ciftlikpazari.game.model.CharacterStyle
import com.ciftlikpazari.game.model.CustomerState
import com.ciftlikpazari.game.model.PlayerState
import com.ciftlikpazari.game.model.ProductType
import com.ciftlikpazari.game.model.WorkerRole
import com.ciftlikpazari.game.model.WorkerState
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

class CharacterRenderer(private val sprites: WorldSprites) {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(68, 22, 30, 18) }
    private val pt = PointF()
    private val rect = RectF()

    fun drawPlayer(canvas: Canvas, camera: IsoCamera, player: PlayerState) {
        val isFemale = player.style == CharacterStyle.FEMALE
        drawHumanoid(
            canvas = canvas,
            camera = camera,
            wx = player.x,
            wy = player.y,
            walkCycle = player.walkCycle,
            isMoving = player.isMoving,
            shirtColor = if (isFemale) 0xFFE53935.toInt() else 0xFFFF7043.toInt(),
            overallsColor = 0xFF1E64B5.toInt(),
            hairColor = if (isFemale) 0xFFB84A24.toInt() else 0xFF5D4037.toInt(),
            hasStrawHat = !isFemale,
            hasPonytail = isFemale,
            isVip = false,
            scale = 1.08f,
            carriedItems = player.carriedItems
        )
    }

    fun drawWorker(canvas: Canvas, camera: IsoCamera, worker: WorkerState, timeSec: Float) {
        if (!worker.unlocked) return
        if (worker.role == WorkerRole.TRACTOR) {
            drawTractor(canvas, camera, worker, timeSec)
            return
        }
        drawHumanoid(
            canvas = canvas,
            camera = camera,
            wx = worker.x,
            wy = worker.y,
            walkCycle = worker.walkCycle,
            isMoving = worker.isMoving,
            shirtColor = worker.shirtColor,
            overallsColor = 0xFF37474F.toInt(),
            hairColor = if (worker.id.contains("ayse") || worker.id.contains("zeynep")) 0xFF4E342E.toInt() else 0xFF263238.toInt(),
            hasStrawHat = false,
            hasPonytail = worker.id.contains("ayse") || worker.id.contains("zeynep"),
            isVip = false,
            scale = 0.96f,
            carriedItems = worker.carriedItems,
            hasWorkerCap = true
        )
    }

    fun drawCustomer(canvas: Canvas, camera: IsoCamera, customer: CustomerState) {
        drawHumanoid(
            canvas = canvas,
            camera = camera,
            wx = customer.x,
            wy = customer.y,
            walkCycle = customer.walkCycle,
            isMoving = customer.phase != com.ciftlikpazari.game.model.CustomerPhase.WAITING,
            shirtColor = customer.outfitColor,
            overallsColor = 0xFF455A64.toInt(),
            hairColor = customer.hairColor,
            hasStrawHat = customer.hasHat && !customer.isVip,
            hasPonytail = false,
            isVip = customer.isVip,
            scale = if (customer.isVip) 1.06f else 0.96f,
            carriedItems = emptyList(),
            hasShoppingBag = true
        )
    }

    private fun drawHumanoid(
        canvas: Canvas,
        camera: IsoCamera,
        wx: Float,
        wy: Float,
        walkCycle: Float,
        isMoving: Boolean,
        shirtColor: Int,
        overallsColor: Int,
        hairColor: Int,
        hasStrawHat: Boolean,
        hasPonytail: Boolean,
        isVip: Boolean,
        scale: Float,
        carriedItems: List<ProductType>,
        hasWorkerCap: Boolean = false,
        hasShoppingBag: Boolean = false
    ) {
        camera.worldToScreen(wx, wy, 0f, pt)
        val u = camera.tileW * 0.145f * scale
        val bob = if (isMoving) abs(sin(walkCycle * 8f)) * u * 0.42f else 0f
        val legSwing = if (isMoving) sin(walkCycle * 8f) * u * 0.36f else 0f

        // Ground shadow
        canvas.drawOval(pt.x - u * 1.1f, pt.y - u * 0.42f, pt.x + u * 1.1f, pt.y + u * 0.5f, shadow)

        // VIP golden aura ring on ground
        if (isVip) {
            stroke.color = 0xFFFFD54F.toInt()
            stroke.strokeWidth = 4f
            canvas.drawOval(pt.x - u * 1.45f, pt.y - u * 0.65f, pt.x + u * 1.45f, pt.y + u * 0.65f, stroke)
        }

        // Legs / Boots
        fill.color = 0xFF4E342E.toInt()
        canvas.drawCircle(pt.x - u * 0.35f, pt.y - u * 0.15f + legSwing * 0.4f, u * 0.32f, fill)
        canvas.drawCircle(pt.x + u * 0.35f, pt.y - u * 0.15f - legSwing * 0.4f, u * 0.32f, fill)

        // Torso / Overalls
        val torsoTop = pt.y - u * 2.25f - bob
        val torsoBot = pt.y - u * 0.32f - bob
        rect.set(pt.x - u * 0.78f, torsoTop, pt.x + u * 0.78f, torsoBot)
        fill.color = shirtColor
        canvas.drawRoundRect(rect, u * 0.45f, u * 0.45f, fill)

        // Denim overalls front bib
        rect.set(pt.x - u * 0.66f, torsoTop + u * 0.55f, pt.x + u * 0.66f, torsoBot)
        fill.color = overallsColor
        canvas.drawRoundRect(rect, u * 0.35f, u * 0.35f, fill)

        // Outline torso
        stroke.color = 0xFF2B1E16.toInt()
        stroke.strokeWidth = 2.6f
        rect.set(pt.x - u * 0.78f, torsoTop, pt.x + u * 0.78f, torsoBot)
        canvas.drawRoundRect(rect, u * 0.45f, u * 0.45f, stroke)

        // Shopping bag for customers
        if (hasShoppingBag) {
            fill.color = 0xFF8D5A36.toInt()
            rect.set(pt.x + u * 0.68f, torsoBot - u * 0.9f, pt.x + u * 1.32f, torsoBot + u * 0.1f)
            canvas.drawRoundRect(rect, 5f, 5f, fill)
            canvas.drawRoundRect(rect, 5f, 5f, stroke)
        }

        // Arms
        val armLift = if (carriedItems.isNotEmpty()) -u * 0.45f else 0f
        fill.color = 0xFFFFCC99.toInt()
        canvas.drawCircle(pt.x - u * 0.9f, torsoTop + u * 0.85f + armLift, u * 0.28f, fill)
        canvas.drawCircle(pt.x + u * 0.9f, torsoTop + u * 0.85f + armLift, u * 0.28f, fill)

        // Head
        val headY = torsoTop - u * 0.65f
        val headR = u * 0.78f
        if (hasPonytail) {
            fill.color = hairColor
            canvas.drawCircle(pt.x - headR * 0.82f, headY + headR * 0.15f, headR * 0.48f, fill)
        }
        fill.color = 0xFFFFD6A8.toInt()
        canvas.drawCircle(pt.x, headY, headR, fill)
        stroke.color = 0xFF2B1E16.toInt()
        stroke.strokeWidth = 2.6f
        canvas.drawCircle(pt.x, headY, headR, stroke)

        // Hair cap
        fill.color = hairColor
        canvas.drawArc(
            pt.x - headR * 1.03f,
            headY - headR * 1.06f,
            pt.x + headR * 1.03f,
            headY + headR * 0.55f,
            190f,
            160f,
            true,
            fill
        )

        // Cute eyes & rosy smile
        fill.color = 0xFF2B1E16.toInt()
        canvas.drawCircle(pt.x - headR * 0.28f, headY + headR * 0.08f, headR * 0.11f, fill)
        canvas.drawCircle(pt.x + headR * 0.28f, headY + headR * 0.08f, headR * 0.11f, fill)
        fill.color = 0x66FF5252.toInt()
        canvas.drawCircle(pt.x - headR * 0.46f, headY + headR * 0.24f, headR * 0.14f, fill)
        canvas.drawCircle(pt.x + headR * 0.46f, headY + headR * 0.24f, headR * 0.14f, fill)

        // Hats / Crowns
        if (hasStrawHat) {
            fill.color = 0xFFFBC02D.toInt()
            canvas.drawOval(pt.x - headR * 1.48f, headY - headR * 0.92f, pt.x + headR * 1.48f, headY - headR * 0.34f, fill)
            stroke.color = 0xFF9E6B15.toInt()
            stroke.strokeWidth = 2.4f
            canvas.drawOval(pt.x - headR * 1.48f, headY - headR * 0.92f, pt.x + headR * 1.48f, headY - headR * 0.34f, stroke)
            fill.color = 0xFFFFD54F.toInt()
            canvas.drawArc(pt.x - headR * 0.85f, headY - headR * 1.48f, pt.x + headR * 0.85f, headY - headR * 0.38f, 180f, 180f, true, fill)
            fill.color = 0xFFD32F2F.toInt()
            canvas.drawRect(pt.x - headR * 0.78f, headY - headR * 0.82f, pt.x + headR * 0.78f, headY - headR * 0.65f, fill)
        } else if (hasWorkerCap) {
            fill.color = shirtColor
            canvas.drawArc(pt.x - headR * 0.95f, headY - headR * 1.25f, pt.x + headR * 0.95f, headY - headR * 0.25f, 180f, 180f, true, fill)
            canvas.drawOval(pt.x - headR * 0.2f, headY - headR * 0.78f, pt.x + headR * 1.25f, headY - headR * 0.46f, fill)
        } else if (isVip) {
            // Golden VIP Crown
            fill.color = 0xFFFFD54F.toInt()
            val cy = headY - headR * 0.92f
            val path = android.graphics.Path().apply {
                moveTo(pt.x - headR * 0.65f, cy)
                lineTo(pt.x - headR * 0.78f, cy - headR * 0.62f)
                lineTo(pt.x - headR * 0.28f, cy - headR * 0.28f)
                lineTo(pt.x, cy - headR * 0.78f)
                lineTo(pt.x + headR * 0.28f, cy - headR * 0.28f)
                lineTo(pt.x + headR * 0.78f, cy - headR * 0.62f)
                lineTo(pt.x + headR * 0.65f, cy)
                close()
            }
            canvas.drawPath(path, fill)
            stroke.color = 0xFFE65100.toInt()
            stroke.strokeWidth = 2.4f
            canvas.drawPath(path, stroke)
        }

        // Physical swaying stack of carried items!
        if (carriedItems.isNotEmpty()) {
            val maxDraw = carriedItems.size.coerceAtMost(14)
            for (i in 0 until maxDraw) {
                val swayX = if (isMoving) sin(walkCycle * 8f - i * 0.25f) * 0.045f * i else 0f
                val itemZ = 0.85f + i * 0.19f
                sprites.drawProductIcon3D(canvas, camera, wx + 0.16f + swayX, wy + 0.16f, itemZ, carriedItems[i], 0.95f)
            }
        }
    }

    private fun drawTractor(canvas: Canvas, camera: IsoCamera, tractor: WorkerState, timeSec: Float) {
        val bounce = if (tractor.isMoving) sin(timeSec * 22f) * 0.03f else 0f
        // Ground shadow
        sprites.drawIsoDiamond(canvas, camera, tractor.x + 0.08f, tractor.y + 0.12f, 0.72f, 0.56f, 0f, Color.argb(65, 20, 20, 15))
        // Red tractor engine hood
        sprites.drawIsoBox(
            canvas, camera,
            tractor.x, tractor.y, 0.58f, 0.42f, 0.54f,
            topColor = 0xFFEF5350.toInt(),
            leftColor = 0xFFD32F2F.toInt(),
            rightColor = 0xFFB71C1C.toInt(),
            baseZ = 0.16f + bounce
        )
        // Cab / canopy frame
        sprites.drawIsoBox(
            canvas, camera,
            tractor.x - 0.16f, tractor.y - 0.10f, 0.34f, 0.34f, 0.44f,
            topColor = 0xFFFFD54F.toInt(),
            leftColor = 0xFF90CAF9.toInt(),
            rightColor = 0xFF64B5F6.toInt(),
            baseZ = 0.68f + bounce
        )
        // Big chunky rubber tractor wheels
        camera.worldToScreen(tractor.x - 0.28f, tractor.y + 0.44f, 0.20f, pt)
        val wr = camera.tileW * 0.16f
        fill.color = 0xFF263238.toInt()
        canvas.drawCircle(pt.x, pt.y, wr, fill)
        fill.color = 0xFFFFCA28.toInt()
        canvas.drawCircle(pt.x, pt.y, wr * 0.45f, fill)

        camera.worldToScreen(tractor.x + 0.34f, tractor.y + 0.42f, 0.14f, pt)
        fill.color = 0xFF263238.toInt()
        canvas.drawCircle(pt.x, pt.y, wr * 0.72f, fill)
        fill.color = 0xFFFFCA28.toInt()
        canvas.drawCircle(pt.x, pt.y, wr * 0.32f, fill)

        // Stacked harvested cargo on rear rack!
        if (tractor.carriedItems.isNotEmpty()) {
            sprites.drawStackedProductsAt(canvas, camera, tractor.x - 0.45f, tractor.y - 0.25f, 0.56f + bounce, tractor.carriedItems)
        }
    }

    fun drawAnimal(canvas: Canvas, camera: IsoCamera, animal: AmbientAnimal) {
        camera.worldToScreen(animal.x, animal.y, 0f, pt)
        val hop = abs(sin(animal.walkPhase * 9f)) * 7f
        val dir = if (animal.facingRight) 1f else -1f

        if (!animal.isCow) {
            // Plump cute white chicken
            val s = camera.tileW * 0.115f
            canvas.drawOval(pt.x - s, pt.y - s * 0.35f, pt.x + s, pt.y + s * 0.45f, shadow)
            fill.color = 0xFFFFFFFF.toInt()
            canvas.drawOval(pt.x - s * 1.05f, pt.y - s * 1.35f - hop, pt.x + s * 1.05f, pt.y - s * 0.05f - hop, fill)
            stroke.color = 0xFF5D4037.toInt()
            stroke.strokeWidth = 2f
            canvas.drawOval(pt.x - s * 1.05f, pt.y - s * 1.35f - hop, pt.x + s * 1.05f, pt.y - s * 0.05f - hop, stroke)
            // Red comb
            fill.color = 0xFFE53935.toInt()
            canvas.drawCircle(pt.x + dir * s * 0.45f, pt.y - s * 1.48f - hop, s * 0.28f, fill)
            // Yellow beak
            fill.color = 0xFFFFB300.toInt()
            canvas.drawCircle(pt.x + dir * s * 1.02f, pt.y - s * 0.92f - hop, s * 0.22f, fill)
            // Eye
            fill.color = 0xFF2B1E16.toInt()
            canvas.drawCircle(pt.x + dir * s * 0.55f, pt.y - s * 1.05f - hop, s * 0.12f, fill)
        } else {
            // Cute plump black-and-white dairy cow
            val s = camera.tileW * 0.19f
            canvas.drawOval(pt.x - s * 1.2f, pt.y - s * 0.45f, pt.x + s * 1.2f, pt.y + s * 0.45f, shadow)
            // Body
            fill.color = 0xFFFAFAFA.toInt()
            rect.set(pt.x - s * 1.1f, pt.y - s * 1.4f - hop * 0.5f, pt.x + s * 1.1f, pt.y - s * 0.15f - hop * 0.5f)
            canvas.drawRoundRect(rect, s * 0.55f, s * 0.55f, fill)
            // Black Holstein spots
            fill.color = 0xFF263238.toInt()
            canvas.drawCircle(pt.x - dir * s * 0.3f, pt.y - s * 0.95f - hop * 0.5f, s * 0.34f, fill)
            canvas.drawCircle(pt.x + dir * s * 0.22f, pt.y - s * 0.55f - hop * 0.5f, s * 0.25f, fill)
            stroke.color = 0xFF37474F.toInt()
            stroke.strokeWidth = 2.4f
            canvas.drawRoundRect(rect, s * 0.55f, s * 0.55f, stroke)
            // Head + pink muzzle
            val hx = pt.x + dir * s * 0.98f
            val hy = pt.y - s * 1.02f - hop * 0.5f
            fill.color = 0xFFFAFAFA.toInt()
            canvas.drawCircle(hx, hy, s * 0.48f, fill)
            canvas.drawCircle(hx, hy, s * 0.48f, stroke)
            fill.color = 0xFFF8BBD0.toInt()
            canvas.drawOval(hx - s * 0.35f, hy + s * 0.05f, hx + s * 0.35f, hy + s * 0.46f, fill)
            fill.color = 0xFF263238.toInt()
            canvas.drawCircle(hx + dir * s * 0.12f, hy - s * 0.12f, s * 0.09f, fill)
        }
    }
}
