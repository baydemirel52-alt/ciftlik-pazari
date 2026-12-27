package com.ciftlikpazari.game.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import com.ciftlikpazari.game.engine.IsoCamera
import com.ciftlikpazari.game.model.CashBundle
import com.ciftlikpazari.game.model.CounterShelf
import com.ciftlikpazari.game.model.FarmWorld
import com.ciftlikpazari.game.model.ProductType
import com.ciftlikpazari.game.model.StationState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class WorldSprites {
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(62, 24, 38, 18)
    }
    private val path = Path()
    private val rect = RectF()
    private val p0 = PointF()
    private val p1 = PointF()
    private val p2 = PointF()
    private val p3 = PointF()

    fun drawIsoDiamond(
        canvas: Canvas,
        camera: IsoCamera,
        cx: Float,
        cy: Float,
        halfW: Float,
        halfH: Float,
        wz: Float,
        fillColor: Int,
        strokeColor: Int = 0,
        strokeWidth: Float = 0f
    ) {
        camera.worldToScreen(cx - halfW, cy - halfH, wz, p0)
        camera.worldToScreen(cx + halfW, cy - halfH, wz, p1)
        camera.worldToScreen(cx + halfW, cy + halfH, wz, p2)
        camera.worldToScreen(cx - halfW, cy + halfH, wz, p3)
        path.reset()
        path.moveTo(p0.x, p0.y)
        path.lineTo(p1.x, p1.y)
        path.lineTo(p2.x, p2.y)
        path.lineTo(p3.x, p3.y)
        path.close()
        fillPaint.color = fillColor
        canvas.drawPath(path, fillPaint)
        if (strokeColor != 0 && strokeWidth > 0f) {
            strokePaint.color = strokeColor
            strokePaint.strokeWidth = strokeWidth
            canvas.drawPath(path, strokePaint)
        }
    }

    fun drawIsoBox(
        canvas: Canvas,
        camera: IsoCamera,
        cx: Float,
        cy: Float,
        halfW: Float,
        halfD: Float,
        height: Float,
        topColor: Int,
        leftColor: Int,
        rightColor: Int,
        outlineColor: Int = 0xFF3E2723.toInt(),
        baseZ: Float = 0f
    ) {
        val t0 = camera.worldToScreen(cx - halfW, cy - halfD, baseZ + height, PointF())
        val t1 = camera.worldToScreen(cx + halfW, cy - halfD, baseZ + height, PointF())
        val t2 = camera.worldToScreen(cx + halfW, cy + halfD, baseZ + height, PointF())
        val t3 = camera.worldToScreen(cx - halfW, cy + halfD, baseZ + height, PointF())

        val b1 = camera.worldToScreen(cx + halfW, cy - halfD, baseZ, PointF())
        val b2 = camera.worldToScreen(cx + halfW, cy + halfD, baseZ, PointF())
        val b3 = camera.worldToScreen(cx - halfW, cy + halfD, baseZ, PointF())

        // Left-front face (t3 -> t2 -> b2 -> b3)
        path.reset()
        path.moveTo(t3.x, t3.y)
        path.lineTo(t2.x, t2.y)
        path.lineTo(b2.x, b2.y)
        path.lineTo(b3.x, b3.y)
        path.close()
        fillPaint.color = leftColor
        canvas.drawPath(path, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = 2.4f
        canvas.drawPath(path, strokePaint)

        // Right-front face (t2 -> t1 -> b1 -> b2)
        path.reset()
        path.moveTo(t2.x, t2.y)
        path.lineTo(t1.x, t1.y)
        path.lineTo(b1.x, b1.y)
        path.lineTo(b2.x, b2.y)
        path.close()
        fillPaint.color = rightColor
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)

        // Top face (t0 -> t1 -> t2 -> t3)
        path.reset()
        path.moveTo(t0.x, t0.y)
        path.lineTo(t1.x, t1.y)
        path.lineTo(t2.x, t2.y)
        path.lineTo(t3.x, t3.y)
        path.close()
        fillPaint.color = topColor
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)
    }

    fun drawGroundAndRoads(canvas: Canvas, camera: IsoCamera, timeSec: Float) {
        // Lush emerald grass backdrop
        canvas.drawColor(0xFF5FA836.toInt())

        // Subtle sunlit checkerboard grass tiles across the farm
        for (gx in 2..21) {
            for (gy in 2..21) {
                val checker = (gx + gy) % 2 == 0
                val col = if (checker) 0xFF69B83C.toInt() else 0xFF5FAF36.toInt()
                drawIsoDiamond(canvas, camera, gx + 0.5f, gy + 0.5f, 0.51f, 0.51f, 0f, col)
            }
        }

        // Warm ochre dirt courtyard & connecting farm roads (like the ad screenshots)
        val dirtMain = 0xFFE5A95E.toInt()
        val dirtEdge = 0xFFD49246.toInt()

        // Central plaza + main counter road
        drawRoadPatch(canvas, camera, 11.8f, 11.2f, 4.4f, 2.7f, dirtEdge, dirtMain)
        // Road to Egg Coop
        drawRoadPatch(canvas, camera, 8.8f, 9.2f, 2.1f, 1.8f, dirtEdge, dirtMain)
        // Road to Wheat Field
        drawRoadPatch(canvas, camera, 8.4f, 13.6f, 1.9f, 2.1f, dirtEdge, dirtMain)
        // Road to Cow Pasture
        drawRoadPatch(canvas, camera, 15.8f, 10.6f, 2.0f, 1.5f, dirtEdge, dirtMain)
        // Road up to Barn & Bakery
        drawRoadPatch(canvas, camera, 12.6f, 7.6f, 2.8f, 1.9f, dirtEdge, dirtMain)
        // Customer promenade south of counter
        drawRoadPatch(canvas, camera, 13.0f, 16.4f, 7.2f, 1.9f, 0xFFCFA567.toInt(), 0xFFEBC886.toInt())

        // Fenced chicken pen dirt floor
        drawIsoDiamond(canvas, camera, 6.8f, 7.2f, 1.95f, 1.65f, 0f, 0xFFD79C57.toInt(), 0xFFA66F33.toInt(), 3f)
        // Cow pasture rich meadow patch
        drawIsoDiamond(canvas, camera, 18.2f, 10.8f, 1.85f, 1.85f, 0f, 0xFF4CA832.toInt(), 0xFF3E8E26.toInt(), 3f)

        // Wildflowers gently swaying
        val sway = sin(timeSec * 2.2f) * 2.5f
        for ((idx, fl) in FarmWorld.FLOWER_POSITIONS.withIndex()) {
            camera.worldToScreen(fl.x, fl.y, 0f, p0)
            val s = camera.tileW * 0.06f
            fillPaint.color = 0xFF388E3C.toInt()
            canvas.drawCircle(p0.x, p0.y + s * 0.4f, s * 1.1f, fillPaint)
            fillPaint.color = if (idx % 2 == 0) 0xFFFFF59D.toInt() else 0xFFFFFFFF.toInt()
            canvas.drawCircle(p0.x - s + sway * 0.3f, p0.y - s * 0.4f, s * 0.65f, fillPaint)
            canvas.drawCircle(p0.x + s + sway * 0.3f, p0.y, s * 0.55f, fillPaint)
            fillPaint.color = 0xFFFFB300.toInt()
            canvas.drawCircle(p0.x - s + sway * 0.3f, p0.y - s * 0.4f, s * 0.25f, fillPaint)
        }
    }

    private fun drawRoadPatch(
        canvas: Canvas,
        camera: IsoCamera,
        cx: Float,
        cy: Float,
        halfW: Float,
        halfH: Float,
        borderColor: Int,
        fillColor: Int
    ) {
        drawIsoDiamond(canvas, camera, cx, cy, halfW + 0.18f, halfH + 0.18f, 0f, borderColor)
        drawIsoDiamond(canvas, camera, cx, cy, halfW, halfH, 0f, fillColor)
    }

    fun drawBarn(canvas: Canvas, camera: IsoCamera) {
        val cx = FarmWorld.BARN_X
        val cy = FarmWorld.BARN_Y

        // Soft barn ground shadow
        drawIsoDiamond(canvas, camera, cx + 0.2f, cy + 0.3f, 2.0f, 1.55f, 0f, Color.argb(55, 20, 35, 15))

        // Tall cylindrical-ish red silo on left of barn
        drawIsoBox(
            canvas, camera,
            cx - 2.15f, cy - 0.3f, 0.55f, 0.55f, 2.45f,
            topColor = 0xFFB0BEC5.toInt(),
            leftColor = 0xFFC62828.toInt(),
            rightColor = 0xFF9E1F1F.toInt()
        )
        // Silo dome cap
        camera.worldToScreen(cx - 2.15f, cy - 0.3f, 2.55f, p0)
        val siloR = camera.tileW * 0.38f
        fillPaint.color = 0xFFECEFF1.toInt()
        canvas.drawArc(p0.x - siloR, p0.y - siloR * 0.9f, p0.x + siloR, p0.y + siloR * 0.5f, 180f, 180f, true, fillPaint)
        strokePaint.color = 0xFF455A64.toInt()
        strokePaint.strokeWidth = 2.5f
        canvas.drawArc(p0.x - siloR, p0.y - siloR * 0.9f, p0.x + siloR, p0.y + siloR * 0.5f, 180f, 180f, false, strokePaint)

        // Main red barn body
        drawIsoBox(
            canvas, camera,
            cx, cy, 1.55f, 1.15f, 1.75f,
            topColor = 0xFF2E7D32.toInt(),
            leftColor = 0xFFD32F2F.toInt(),
            rightColor = 0xFFB71C1C.toInt()
        )

        // Pitched green gambrel roof ridge
        val rLeft = camera.worldToScreen(cx - 1.7f, cy, 1.75f, PointF())
        val rRight = camera.worldToScreen(cx + 1.7f, cy, 1.75f, PointF())
        val rFront = camera.worldToScreen(cx, cy + 1.3f, 1.72f, PointF())
        val rBack = camera.worldToScreen(cx, cy - 1.3f, 1.72f, PointF())
        val peakA = camera.worldToScreen(cx - 1.45f, cy, 2.85f, PointF())
        val peakB = camera.worldToScreen(cx + 1.45f, cy, 2.85f, PointF())

        // Roof front slope
        path.reset()
        path.moveTo(peakA.x, peakA.y)
        path.lineTo(peakB.x, peakB.y)
        path.lineTo(rRight.x, rRight.y)
        path.lineTo(rFront.x, rFront.y)
        path.lineTo(rLeft.x, rLeft.y)
        path.close()
        fillPaint.color = 0xFF388E3C.toInt()
        canvas.drawPath(path, fillPaint)
        strokePaint.color = 0xFF1B5E20.toInt()
        strokePaint.strokeWidth = 3f
        canvas.drawPath(path, strokePaint)

        // Roof back accent
        path.reset()
        path.moveTo(peakA.x, peakA.y)
        path.lineTo(peakB.x, peakB.y)
        path.lineTo(rBack.x, rBack.y)
        path.close()
        fillPaint.color = 0xFF2E7D32.toInt()
        canvas.drawPath(path, fillPaint)

        // White trim barn doors (classic X-framed double doors)
        val doorCenter = camera.worldToScreen(cx, cy + 1.16f, 0.65f, PointF())
        val dw = camera.tileW * 0.42f
        val dh = camera.heightScale * 0.56f
        rect.set(doorCenter.x - dw, doorCenter.y - dh, doorCenter.x + dw, doorCenter.y + dh * 0.85f)
        fillPaint.color = 0xFFB71C1C.toInt()
        canvas.drawRect(rect, fillPaint)
        strokePaint.color = 0xFFFFFFFF.toInt()
        strokePaint.strokeWidth = 4.5f
        canvas.drawRect(rect, strokePaint)
        canvas.drawLine(rect.centerX(), rect.top, rect.centerX(), rect.bottom, strokePaint)
        canvas.drawLine(rect.left, rect.top, rect.centerX(), rect.bottom, strokePaint)
        canvas.drawLine(rect.centerX(), rect.top, rect.right, rect.bottom, strokePaint)

        // Hay loft window above doors
        val loft = camera.worldToScreen(cx, cy + 1.15f, 1.55f, PointF())
        val lw = dw * 0.48f
        val lh = dh * 0.36f
        rect.set(loft.x - lw, loft.y - lh, loft.x + lw, loft.y + lh)
        fillPaint.color = 0xFF4E342E.toInt()
        canvas.drawRect(rect, fillPaint)
        fillPaint.color = 0xFFFBC02D.toInt()
        canvas.drawRect(rect.left + 4f, rect.centerY(), rect.right - 4f, rect.bottom - 3f, fillPaint)
        strokePaint.color = 0xFFFFFFFF.toInt()
        strokePaint.strokeWidth = 3f
        canvas.drawRect(rect, strokePaint)
    }

    fun drawFenceLine(canvas: Canvas, camera: IsoCamera, x1: Float, y1: Float, x2: Float, y2: Float, posts: Int = 4) {
        val rail1a = camera.worldToScreen(x1, y1, 0.38f, PointF())
        val rail1b = camera.worldToScreen(x2, y2, 0.38f, PointF())
        val rail2a = camera.worldToScreen(x1, y1, 0.18f, PointF())
        val rail2b = camera.worldToScreen(x2, y2, 0.18f, PointF())

        strokePaint.color = 0xFF6D4C41.toInt()
        strokePaint.strokeWidth = (camera.tileW * 0.055f).coerceAtLeast(4f)
        canvas.drawLine(rail1a.x, rail1a.y, rail1b.x, rail1b.y, strokePaint)
        canvas.drawLine(rail2a.x, rail2a.y, rail2b.x, rail2b.y, strokePaint)

        strokePaint.color = 0xFFA16B3E.toInt()
        strokePaint.strokeWidth = (camera.tileW * 0.032f).coerceAtLeast(2.5f)
        canvas.drawLine(rail1a.x, rail1a.y - 1.5f, rail1b.x, rail1b.y - 1.5f, strokePaint)
        canvas.drawLine(rail2a.x, rail2a.y - 1.5f, rail2b.x, rail2b.y - 1.5f, strokePaint)

        for (i in 0..posts) {
            val t = i.toFloat() / posts
            val px = x1 + (x2 - x1) * t
            val py = y1 + (y2 - y1) * t
            val bot = camera.worldToScreen(px, py, 0f, PointF())
            val top = camera.worldToScreen(px, py, 0.52f, PointF())
            strokePaint.color = 0xFF5D4037.toInt()
            strokePaint.strokeWidth = (camera.tileW * 0.07f).coerceAtLeast(6f)
            canvas.drawLine(bot.x, bot.y, top.x, top.y, strokePaint)
            fillPaint.color = 0xFFC68B59.toInt()
            canvas.drawCircle(top.x, top.y, (camera.tileW * 0.042f).coerceAtLeast(3.5f), fillPaint)
        }
    }

    fun drawStation(canvas: Canvas, camera: IsoCamera, station: StationState, timeSec: Float) {
        if (!station.unlocked) return
        when (station.id) {
            "egg_coop" -> drawEggCoopStation(canvas, camera, station)
            "wheat_field" -> drawWheatFieldStation(canvas, camera, station, timeSec)
            "cow_pasture" -> drawCowPastureStation(canvas, camera, station)
            "bakery" -> drawProcessorBuilding(canvas, camera, station, 0xFFD84315.toInt(), 0xFFBF360C.toInt(), 0xFFFFAB91.toInt(), "🍞", timeSec)
            "dairy" -> drawProcessorBuilding(canvas, camera, station, 0xFF29B6F6.toInt(), 0xFF0288D1.toInt(), 0xFFE1F5FE.toInt(), "🧀", timeSec)
            "patisserie" -> drawProcessorBuilding(canvas, camera, station, 0xFFEC407A.toInt(), 0xFFC2185B.toInt(), 0xFFFCE4EC.toInt(), "🎂", timeSec)
        }
    }

    private fun drawEggCoopStation(canvas: Canvas, camera: IsoCamera, station: StationState) {
        // Wooden coop house inside top corner of pen
        drawIsoBox(
            canvas, camera,
            5.7f, 6.2f, 0.72f, 0.65f, 0.85f,
            topColor = 0xFFB06D3B.toInt(),
            leftColor = 0xFFFFE0B2.toInt(),
            rightColor = 0xFFE6BE8A.toInt()
        )
        // Giant cute mound of white eggs in corner (iconic from screenshot 1!)
        val moundCenter = camera.worldToScreen(7.7f, 6.4f, 0.1f, PointF())
        val eggR = camera.tileW * 0.075f
        for (row in 0..2) {
            for (col in -2..2) {
                val ox = col * eggR * 1.15f + (row % 2) * eggR * 0.5f
                val oy = row * eggR * 0.65f - (2 - kotlin.math.abs(col)) * eggR * 0.35f
                fillPaint.color = 0xFFE0DDD5.toInt()
                canvas.drawOval(moundCenter.x + ox - eggR, moundCenter.y + oy - eggR * 0.85f, moundCenter.x + ox + eggR, moundCenter.y + oy + eggR * 0.85f, fillPaint)
                fillPaint.color = 0xFFFFFFFF.toInt()
                canvas.drawOval(moundCenter.x + ox - eggR * 0.85f, moundCenter.y + oy - eggR * 0.9f, moundCenter.x + ox + eggR * 0.65f, moundCenter.y + oy + eggR * 0.55f, fillPaint)
            }
        }

        // Blue egg-carton dispenser booth (iconic from screenshot 2!)
        drawIsoBox(
            canvas, camera,
            station.pickupX - 0.55f, station.pickupY - 0.45f, 0.48f, 0.38f, 0.88f,
            topColor = 0xFF42A5F5.toInt(),
            leftColor = 0xFF1E88E5.toInt(),
            rightColor = 0xFF1565C0.toInt()
        )
        // Pickup wooden pallet & stacked ready egg cartons
        drawIsoDiamond(canvas, camera, station.pickupX, station.pickupY, 0.72f, 0.62f, 0.04f, 0xFF9E6B3B.toInt(), 0xFF5D4037.toInt(), 3f)
        drawStackedProductsAt(canvas, camera, station.pickupX, station.pickupY, 0.08f, station.outputItems)
    }

    private fun drawWheatFieldStation(canvas: Canvas, camera: IsoCamera, station: StationState, timeSec: Float) {
        // Rich tilled soil plot
        drawIsoDiamond(canvas, camera, station.worldX, station.worldY, 1.55f, 1.35f, 0.02f, 0xFF8D5B2B.toInt(), 0xFF5D3A1A.toInt(), 3f)

        // Swaying golden wheat stalks
        val wind = sin(timeSec * 2.8f) * camera.tileW * 0.045f
        for (ix in -2..2) {
            for (iy in -2..2) {
                val wx = station.worldX + ix * 0.52f
                val wy = station.worldY + iy * 0.46f
                camera.worldToScreen(wx, wy, 0.04f, p0)
                val h = camera.heightScale * 0.56f
                val localWind = wind * (0.8f + 0.3f * cos(ix + timeSec * 2f))
                strokePaint.color = 0xFFC78A16.toInt()
                strokePaint.strokeWidth = 5f
                canvas.drawLine(p0.x, p0.y, p0.x + localWind, p0.y - h, strokePaint)
                fillPaint.color = 0xFFFFCA28.toInt()
                canvas.drawOval(p0.x + localWind - 7f, p0.y - h - 10f, p0.x + localWind + 7f, p0.y - h + 6f, fillPaint)
            }
        }

        // Cute golden hay bales (like screenshot 1!)
        drawIsoBox(canvas, camera, station.worldX + 1.2f, station.worldY + 1.0f, 0.38f, 0.28f, 0.36f, 0xFFFFD54F.toInt(), 0xFFF9A825.toInt(), 0xFFE68A00.toInt())

        // Pickup mat & ready wheat bundles
        drawIsoDiamond(canvas, camera, station.pickupX, station.pickupY, 0.68f, 0.62f, 0.04f, 0xFFA16F3A.toInt(), 0xFF5D4037.toInt(), 3f)
        drawStackedProductsAt(canvas, camera, station.pickupX, station.pickupY, 0.08f, station.outputItems)
    }

    private fun drawCowPastureStation(canvas: Canvas, camera: IsoCamera, station: StationState) {
        // Hay feeding trough
        drawIsoBox(canvas, camera, 17.6f, 9.6f, 0.65f, 0.26f, 0.32f, 0xFFFBC02D.toInt(), 0xFF8D6E63.toInt(), 0xFF6D4C41.toInt())
        // Pickup crate stand for milk bottles
        drawIsoDiamond(canvas, camera, station.pickupX, station.pickupY, 0.72f, 0.64f, 0.04f, 0xFF90CAF9.toInt(), 0xFF1976D2.toInt(), 3f)
        drawStackedProductsAt(canvas, camera, station.pickupX, station.pickupY, 0.08f, station.outputItems)
    }

    private fun drawProcessorBuilding(
        canvas: Canvas,
        camera: IsoCamera,
        station: StationState,
        wallLeft: Int,
        wallRight: Int,
        roofColor: Int,
        badge: String,
        timeSec: Float
    ) {
        // Soft shadow
        drawIsoDiamond(canvas, camera, station.worldX + 0.15f, station.worldY + 0.2f, 1.15f, 1.0f, 0f, Color.argb(55, 20, 35, 15))

        // Main workshop structure
        val pulse = if (station.hasAllInputs() && station.outputItems.size < station.maxOutputBuffer) {
            1f + sin(timeSec * 9f) * 0.03f
        } else 1f

        drawIsoBox(
            canvas, camera,
            station.worldX, station.worldY, 0.92f * pulse, 0.82f * pulse, 1.18f * pulse,
            topColor = roofColor,
            leftColor = wallLeft,
            rightColor = wallRight
        )

        // Small chimney on roof
        drawIsoBox(
            canvas, camera,
            station.worldX - 0.42f, station.worldY - 0.38f, 0.22f, 0.22f, 0.55f,
            topColor = 0xFF5D4037.toInt(),
            leftColor = 0xFF795548.toInt(),
            rightColor = 0xFF4E342E.toInt(),
            baseZ = 1.18f * pulse
        )

        // Badge sign above building
        camera.worldToScreen(station.worldX, station.worldY, 1.65f, p0)
        val r = camera.tileW * 0.24f
        fillPaint.color = 0xFFFFFFFF.toInt()
        canvas.drawCircle(p0.x, p0.y, r, fillPaint)
        strokePaint.color = wallRight
        strokePaint.strokeWidth = 3.5f
        canvas.drawCircle(p0.x, p0.y, r, strokePaint)
        fillPaint.color = 0xFF2B1E16.toInt()
        fillPaint.textAlign = Paint.Align.CENTER
        fillPaint.textSize = r * 1.18f
        canvas.drawText(badge, p0.x, p0.y + r * 0.42f, fillPaint)

        // Input dropoff mat (amber)
        drawIsoDiamond(canvas, camera, station.dropoffX, station.dropoffY, 0.58f, 0.54f, 0.04f, 0xFFFFE082.toInt(), 0xFFF57F17.toInt(), 3f)
        // Draw small input stock count pill
        val totalIn = station.inputStock.values.sum()
        if (totalIn > 0) {
            camera.worldToScreen(station.dropoffX, station.dropoffY, 0.25f, p0)
            fillPaint.color = 0xFF5D4037.toInt()
            fillPaint.textSize = camera.tileW * 0.17f
            fillPaint.isFakeBoldText = true
            canvas.drawText("Girdi: $totalIn", p0.x, p0.y, fillPaint)
        }

        // Output pickup mat (fresh green)
        drawIsoDiamond(canvas, camera, station.pickupX, station.pickupY, 0.62f, 0.56f, 0.04f, 0xFFA5D6A7.toInt(), 0xFF2E7D32.toInt(), 3f)
        drawStackedProductsAt(canvas, camera, station.pickupX, station.pickupY, 0.08f, station.outputItems)

        // Progress bar when actively crafting
        if (station.progress > 0.01f) {
            camera.worldToScreen(station.worldX, station.worldY, 1.15f, p0)
            val bw = camera.tileW * 0.68f
            val bh = 11f
            rect.set(p0.x - bw * 0.5f, p0.y, p0.x + bw * 0.5f, p0.y + bh)
            fillPaint.color = 0xCC2B1E16.toInt()
            canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
            rect.set(p0.x - bw * 0.5f + 2f, p0.y + 2f, p0.x - bw * 0.5f + 2f + (bw - 4f) * station.progress.coerceIn(0f, 1f), p0.y + bh - 2f)
            fillPaint.color = 0xFF66BB6A.toInt()
            canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
        }
    }

    fun drawMarketCounter(canvas: Canvas, camera: IsoCamera, shelves: List<CounterShelf>, unlockedProducts: Set<ProductType>) {
        // Long wooden market counter beam spanning from COUNTER_START_X to COUNTER_END_X
        val midX = (FarmWorld.COUNTER_START_X + FarmWorld.COUNTER_END_X) * 0.5f
        val halfLen = (FarmWorld.COUNTER_END_X - FarmWorld.COUNTER_START_X) * 0.5f + 0.35f

        drawIsoDiamond(canvas, camera, midX + 0.1f, FarmWorld.COUNTER_Y + 0.25f, halfLen + 0.1f, 0.55f, 0f, Color.argb(60, 20, 20, 15))
        drawIsoBox(
            canvas, camera,
            midX, FarmWorld.COUNTER_Y, halfLen, 0.42f, 0.58f,
            topColor = 0xFFC67C43.toInt(),
            leftColor = 0xFF9C5227.toInt(),
            rightColor = 0xFF7B3E1C.toInt()
        )

        // Cash register at SELL position
        drawIsoBox(
            canvas, camera,
            FarmWorld.SELL_PAD_X, FarmWorld.COUNTER_Y, 0.32f, 0.26f, 0.28f,
            topColor = 0xFF4FC3F7.toInt(),
            leftColor = 0xFF0288D1.toInt(),
            rightColor = 0xFF01579B.toInt(),
            baseZ = 0.58f
        )

        // Product shelves on top of counter
        for (shelf in shelves) {
            if (shelf.product !in unlockedProducts) continue
            // Subtle tray highlight
            drawIsoDiamond(canvas, camera, shelf.worldX, shelf.worldY, 0.42f, 0.32f, 0.60f, 0xFF8D4E24.toInt(), 0xFFFFE0B2.toInt(), 2f)
            if (shelf.items.isNotEmpty()) {
                drawStackedProductsAt(canvas, camera, shelf.worldX, shelf.worldY, 0.62f, shelf.items)
            } else {
                // Ghost icon hint on empty shelf so player knows what goes there
                camera.worldToScreen(shelf.worldX, shelf.worldY, 0.72f, p0)
                fillPaint.color = Color.argb(150, 255, 255, 255)
                fillPaint.textAlign = Paint.Align.CENTER
                fillPaint.textSize = camera.tileW * 0.20f
                canvas.drawText(shelf.product.emoji, p0.x, p0.y + 6f, fillPaint)
            }
        }
    }

    fun drawCashBundle(canvas: Canvas, camera: IsoCamera, bundle: CashBundle, timeSec: Float) {
        val bounce = if (bundle.spawnAge < 0.35f) {
            sin((bundle.spawnAge / 0.35f) * PI).toFloat() * 0.32f
        } else 0f
        val z = bundle.stackHeight * 0.11f + bounce
        drawIsoBox(
            canvas, camera,
            bundle.worldX, bundle.worldY, 0.26f, 0.16f, 0.11f,
            topColor = 0xFF43D16A.toInt(),
            leftColor = 0xFF2E9E4E.toInt(),
            rightColor = 0xFF1F7A38.toInt(),
            outlineColor = 0xFF145225.toInt(),
            baseZ = z
        )
        // White paper strap across top of banknote stack
        drawIsoDiamond(canvas, camera, bundle.worldX, bundle.worldY, 0.08f, 0.15f, z + 0.115f, 0xFFF1F8E9.toInt())
    }

    fun drawTree(canvas: Canvas, camera: IsoCamera, wx: Float, wy: Float, timeSec: Float) {
        camera.worldToScreen(wx, wy, 0f, p0)
        val r = camera.tileW * 0.42f
        // Shadow
        canvas.drawOval(p0.x - r * 0.9f, p0.y - r * 0.35f, p0.x + r * 0.9f, p0.y + r * 0.45f, shadowPaint)
        // Trunk
        val tw = r * 0.24f
        val th = r * 0.75f
        fillPaint.color = 0xFF6D4C41.toInt()
        rect.set(p0.x - tw, p0.y - th, p0.x + tw, p0.y + r * 0.1f)
        canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
        // Plump layered cartoon foliage puffs
        val sway = sin(timeSec * 1.6f + wx) * 3f
        val cy = p0.y - th * 1.05f
        fillPaint.color = 0xFF2E7D32.toInt()
        canvas.drawCircle(p0.x - r * 0.38f + sway, cy + r * 0.15f, r * 0.62f, fillPaint)
        canvas.drawCircle(p0.x + r * 0.38f + sway, cy + r * 0.12f, r * 0.58f, fillPaint)
        fillPaint.color = 0xFF43A047.toInt()
        canvas.drawCircle(p0.x + sway, cy - r * 0.22f, r * 0.74f, fillPaint)
        fillPaint.color = 0xFF66BB6A.toInt()
        canvas.drawCircle(p0.x - r * 0.16f + sway, cy - r * 0.42f, r * 0.44f, fillPaint)
    }

    fun drawStackedProductsAt(
        canvas: Canvas,
        camera: IsoCamera,
        wx: Float,
        wy: Float,
        baseZ: Float,
        items: List<ProductType>
    ) {
        val visible = items.take(12)
        for (i in visible.indices) {
            val col = i % 2
            val layer = i / 2
            val ox = (col - 0.5f) * 0.26f
            val oy = (col - 0.5f) * 0.10f
            drawProductIcon3D(canvas, camera, wx + ox, wy + oy, baseZ + layer * 0.16f, visible[i], 1.0f)
        }
    }

    fun drawProductIcon3D(
        canvas: Canvas,
        camera: IsoCamera,
        wx: Float,
        wy: Float,
        wz: Float,
        type: ProductType,
        scale: Float = 1.0f
    ) {
        camera.worldToScreen(wx, wy, wz, p0)
        val s = camera.tileW * 0.16f * scale
        when (type) {
            ProductType.EGG -> {
                // Wooden egg tray + white eggs on top
                rect.set(p0.x - s * 1.15f, p0.y - s * 0.45f, p0.x + s * 1.15f, p0.y + s * 0.55f)
                fillPaint.color = 0xFFB87A3D.toInt()
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
                strokePaint.color = 0xFF5D4037.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(rect, 5f, 5f, strokePaint)
                fillPaint.color = 0xFFFFFFFF.toInt()
                canvas.drawCircle(p0.x - s * 0.52f, p0.y - s * 0.22f, s * 0.36f, fillPaint)
                canvas.drawCircle(p0.x, p0.y - s * 0.28f, s * 0.38f, fillPaint)
                canvas.drawCircle(p0.x + s * 0.52f, p0.y - s * 0.22f, s * 0.36f, fillPaint)
            }
            ProductType.WHEAT -> {
                // Golden wheat sheaf tied with red band
                rect.set(p0.x - s * 1.15f, p0.y - s * 0.5f, p0.x + s * 1.15f, p0.y + s * 0.5f)
                fillPaint.color = 0xFFFFCA28.toInt()
                canvas.drawRoundRect(rect, s * 0.4f, s * 0.4f, fillPaint)
                strokePaint.color = 0xFFAD7410.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(rect, s * 0.4f, s * 0.4f, strokePaint)
                fillPaint.color = 0xFFE53935.toInt()
                canvas.drawRect(p0.x - s * 0.18f, p0.y - s * 0.5f, p0.x + s * 0.18f, p0.y + s * 0.5f, fillPaint)
            }
            ProductType.MILK -> {
                // Glass milk bottle with blue cap
                rect.set(p0.x - s * 0.58f, p0.y - s * 0.72f, p0.x + s * 0.58f, p0.y + s * 0.6f)
                fillPaint.color = 0xFFF2FAFF.toInt()
                canvas.drawRoundRect(rect, s * 0.35f, s * 0.35f, fillPaint)
                strokePaint.color = 0xFF1976D2.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(rect, s * 0.35f, s * 0.35f, strokePaint)
                fillPaint.color = 0xFF29B6F6.toInt()
                canvas.drawRect(p0.x - s * 0.48f, p0.y - s * 0.12f, p0.x + s * 0.48f, p0.y + s * 0.22f, fillPaint)
                fillPaint.color = 0xFF0288D1.toInt()
                canvas.drawRect(p0.x - s * 0.34f, p0.y - s * 0.92f, p0.x + s * 0.34f, p0.y - s * 0.68f, fillPaint)
            }
            ProductType.BREAD -> {
                // Warm crusty golden loaf with slash marks
                rect.set(p0.x - s * 1.05f, p0.y - s * 0.58f, p0.x + s * 1.05f, p0.y + s * 0.52f)
                fillPaint.color = 0xFFD9822B.toInt()
                canvas.drawRoundRect(rect, s * 0.45f, s * 0.45f, fillPaint)
                strokePaint.color = 0xFF7B3F00.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(rect, s * 0.45f, s * 0.45f, strokePaint)
                strokePaint.color = 0xFFFFE0B2.toInt()
                canvas.drawLine(p0.x - s * 0.4f, p0.y - s * 0.32f, p0.x - s * 0.1f, p0.y + s * 0.18f, strokePaint)
                canvas.drawLine(p0.x + s * 0.15f, p0.y - s * 0.32f, p0.x + s * 0.45f, p0.y + s * 0.18f, strokePaint)
            }
            ProductType.CHEESE -> {
                // Golden cheese wheel wedge with holes
                path.reset()
                path.moveTo(p0.x - s, p0.y + s * 0.45f)
                path.lineTo(p0.x + s, p0.y + s * 0.45f)
                path.lineTo(p0.x + s * 0.7f, p0.y - s * 0.55f)
                path.lineTo(p0.x - s * 0.75f, p0.y - s * 0.15f)
                path.close()
                fillPaint.color = 0xFFFFD54F.toInt()
                canvas.drawPath(path, fillPaint)
                strokePaint.color = 0xFFD48806.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawPath(path, strokePaint)
                fillPaint.color = 0xFFE69D14.toInt()
                canvas.drawCircle(p0.x - s * 0.2f, p0.y + s * 0.12f, s * 0.18f, fillPaint)
                canvas.drawCircle(p0.x + s * 0.35f, p0.y - s * 0.05f, s * 0.15f, fillPaint)
            }
            ProductType.CAKE -> {
                // Strawberry frosted farm cake
                rect.set(p0.x - s * 0.9f, p0.y - s * 0.4f, p0.x + s * 0.9f, p0.y + s * 0.55f)
                fillPaint.color = 0xFFFFF8E1.toInt()
                canvas.drawRoundRect(rect, s * 0.25f, s * 0.25f, fillPaint)
                rect.set(p0.x - s * 0.92f, p0.y - s * 0.56f, p0.x + s * 0.92f, p0.y - s * 0.02f)
                fillPaint.color = 0xFFF48FB1.toInt()
                canvas.drawRoundRect(rect, s * 0.3f, s * 0.3f, fillPaint)
                fillPaint.color = 0xFFE53935.toInt()
                canvas.drawCircle(p0.x, p0.y - s * 0.65f, s * 0.26f, fillPaint)
            }
        }
    }
}
