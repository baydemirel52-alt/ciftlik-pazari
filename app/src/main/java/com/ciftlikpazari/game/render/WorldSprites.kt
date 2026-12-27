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
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

class WorldSprites(val atlas: SpriteAtlas) {
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val roadBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = 0xFFD49246.toInt()
    }
    private val roadFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = 0xFFECA95A.toInt()
    }
    private val roadHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = 0xFFF4BC72.toInt()
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(66, 22, 42, 16)
    }
    private val path = Path()
    private val roadPath = Path()
    private val rect = RectF()
    private val p0 = PointF()
    private val p1 = PointF()
    private val p2 = PointF()
    private val p3 = PointF()

    fun drawSoftShadow(canvas: Canvas, sx: Float, sy: Float, rx: Float, ry: Float) {
        canvas.drawOval(sx - rx, sy - ry, sx + rx, sy + ry, shadowPaint)
    }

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
        outlineColor: Int = 0xFF4E2A14.toInt(),
        baseZ: Float = 0f
    ) {
        val t0 = camera.worldToScreen(cx - halfW, cy - halfD, baseZ + height, PointF())
        val t1 = camera.worldToScreen(cx + halfW, cy - halfD, baseZ + height, PointF())
        val t2 = camera.worldToScreen(cx + halfW, cy + halfD, baseZ + height, PointF())
        val t3 = camera.worldToScreen(cx - halfW, cy + halfD, baseZ + height, PointF())

        val b1 = camera.worldToScreen(cx + halfW, cy - halfD, baseZ, PointF())
        val b2 = camera.worldToScreen(cx + halfW, cy + halfD, baseZ, PointF())
        val b3 = camera.worldToScreen(cx - halfW, cy + halfD, baseZ, PointF())

        path.reset()
        path.moveTo(t3.x, t3.y); path.lineTo(t2.x, t2.y); path.lineTo(b2.x, b2.y); path.lineTo(b3.x, b3.y); path.close()
        fillPaint.color = leftColor
        canvas.drawPath(path, fillPaint)
        strokePaint.color = outlineColor; strokePaint.strokeWidth = 2.6f
        canvas.drawPath(path, strokePaint)

        path.reset()
        path.moveTo(t2.x, t2.y); path.lineTo(t1.x, t1.y); path.lineTo(b1.x, b1.y); path.lineTo(b2.x, b2.y); path.close()
        fillPaint.color = rightColor
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)

        path.reset()
        path.moveTo(t0.x, t0.y); path.lineTo(t1.x, t1.y); path.lineTo(t2.x, t2.y); path.lineTo(t3.x, t3.y); path.close()
        fillPaint.color = topColor
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)
    }

    /**
     * Renders seamless edge-to-edge lush grass meadow + smooth curved golden-ochre dirt paths
     * (no empty green void triangles!).
     */
    fun drawGroundAndRoads(canvas: Canvas, camera: IsoCamera, timeSec: Float) {
        canvas.drawColor(0xFF68B639.toInt())

        // Dynamically tile the visible viewport so grass checkerboard fills 100% edge-to-edge!
        val tl = camera.screenToWorld(0f, 0f, PointF())
        val tr = camera.screenToWorld(camera.viewportWidth, 0f, PointF())
        val bl = camera.screenToWorld(0f, camera.viewportHeight, PointF())
        val br = camera.screenToWorld(camera.viewportWidth, camera.viewportHeight, PointF())

        val minX = floor(minOf(tl.x, tr.x, bl.x, br.x) - 1f).toInt()
        val maxX = ceil(maxOf(tl.x, tr.x, bl.x, br.x) + 1f).toInt()
        val minY = floor(minOf(tl.y, tr.y, bl.y, br.y) - 1f).toInt()
        val maxY = ceil(maxOf(tl.y, tr.y, bl.y, br.y) + 1f).toInt()

        for (gx in minX..maxX) {
            for (gy in minY..maxY) {
                val checker = ((gx + gy) and 1) == 0
                val col = if (checker) 0xFF72C240.toInt() else 0xFF66B538.toInt()
                drawIsoDiamond(canvas, camera, gx + 0.5f, gy + 0.5f, 0.515f, 0.515f, 0f, col)
            }
        }

        // Smooth organic curved ochre dirt paths connecting all farm hubs (matching ad screenshots!)
        drawCurvedDirtNetwork(canvas, camera)

        // Chicken pen warm dirt yard
        drawIsoDiamond(canvas, camera, 6.6f, 6.9f, 2.05f, 1.75f, 0f, 0xFFD99A52.toInt(), 0xFFA66B30.toInt(), 4f)
        // Cow pasture rich dark-emerald clover meadow
        drawIsoDiamond(canvas, camera, 19.2f, 11.4f, 1.95f, 1.95f, 0f, 0xFF4CA832.toInt(), 0xFF3A8A24.toInt(), 4f)

        // Swaying meadow wildflowers & clover tufts
        val sway = sin(timeSec * 2.4f) * 3f
        for ((idx, fl) in FarmWorld.FLOWER_POSITIONS.withIndex()) {
            camera.worldToScreen(fl.x, fl.y, 0f, p0)
            val s = camera.tileW * 0.048f
            fillPaint.color = 0xFF3E8E2E.toInt()
            canvas.drawCircle(p0.x, p0.y + s * 0.5f, s * 1.4f, fillPaint)
            fillPaint.color = if (idx % 2 == 0) 0xFFFFF59D.toInt() else 0xFFFFFFFF.toInt()
            canvas.drawCircle(p0.x - s * 1.1f + sway * 0.3f, p0.y - s * 0.3f, s * 0.72f, fillPaint)
            canvas.drawCircle(p0.x + s * 1.0f + sway * 0.3f, p0.y + s * 0.1f, s * 0.65f, fillPaint)
            fillPaint.color = 0xFFFFB300.toInt()
            canvas.drawCircle(p0.x - s * 1.1f + sway * 0.3f, p0.y - s * 0.3f, s * 0.3f, fillPaint)
            canvas.drawCircle(p0.x + s * 1.0f + sway * 0.3f, p0.y + s * 0.1f, s * 0.28f, fillPaint)
        }
    }

    private fun drawCurvedDirtNetwork(canvas: Canvas, camera: IsoCamera) {
        val baseW = camera.tileW * 1.08f
        roadBorderPaint.strokeWidth = baseW + 14f
        roadFillPaint.strokeWidth = baseW
        roadHighlightPaint.strokeWidth = baseW * 0.58f

        // Build continuous smooth rounded paths across the farm
        roadPath.reset()
        // 1. Main market plaza loop behind counter
        addCurve(roadPath, camera, listOf(
            7.4f to 15.0f, 7.6f to 12.6f, 9.6f to 12.8f, 12.8f to 13.0f, 16.4f to 12.6f, 16.6f to 11.4f
        ))
        // 2. Egg Coop -> Central Plaza -> Barn & Bakery
        addCurve(roadPath, camera, listOf(
            9.0f to 8.8f, 11.2f to 10.2f, 12.6f to 12.4f
        ))
        addCurve(roadPath, camera, listOf(
            11.4f to 7.4f, 14.4f to 7.8f, 14.8f to 10.6f, 13.2f to 13.0f
        ))
        // 3. Branch to Patisserie & Dairy
        addCurve(roadPath, camera, listOf(
            6.2f to 10.8f, 8.8f to 11.4f, 11.4f to 10.2f
        ))
        addCurve(roadPath, camera, listOf(
            14.8f to 7.8f, 17.6f to 8.4f, 16.8f to 11.2f
        ))

        canvas.drawPath(roadPath, roadBorderPaint)
        canvas.drawPath(roadPath, roadFillPaint)
        canvas.drawPath(roadPath, roadHighlightPaint)

        // Central plaza warm cobblestone-tinted open courtyard
        camera.worldToScreen(12.2f, 12.0f, 0f, p0)
        fillPaint.color = 0xFFECA95A.toInt()
        canvas.drawOval(p0.x - camera.tileW * 2.2f, p0.y - camera.tileH * 1.65f, p0.x + camera.tileW * 2.2f, p0.y + camera.tileH * 1.65f, fillPaint)

        // Southern sunny customer walkway promenade
        roadPath.reset()
        addCurve(roadPath, camera, listOf(
            4.2f to 18.2f, 8.6f to 16.9f, 13.2f to 16.7f, 17.6f to 16.9f, 21.8f to 18.2f
        ))
        roadBorderPaint.strokeWidth = baseW * 1.18f + 14f
        roadFillPaint.color = 0xFFF2CC88.toInt()
        roadFillPaint.strokeWidth = baseW * 1.18f
        canvas.drawPath(roadPath, roadBorderPaint)
        canvas.drawPath(roadPath, roadFillPaint)
        roadFillPaint.color = 0xFFECA95A.toInt()
    }

    private fun addCurve(target: Path, camera: IsoCamera, pts: List<Pair<Float, Float>>) {
        if (pts.size < 2) return
        val scr = pts.map { camera.worldToScreen(it.first, it.second, 0f, PointF()) }
        target.moveTo(scr[0].x, scr[0].y)
        if (scr.size == 2) {
            target.lineTo(scr[1].x, scr[1].y)
            return
        }
        for (i in 1 until scr.size - 1) {
            val midX = (scr[i].x + scr[i + 1].x) * 0.5f
            val midY = (scr[i].y + scr[i + 1].y) * 0.5f
            target.quadTo(scr[i].x, scr[i].y, midX, midY)
        }
        target.lineTo(scr.last().x, scr.last().y)
    }

    fun drawBarn(canvas: Canvas, camera: IsoCamera) {
        camera.worldToScreen(FarmWorld.BARN_X, FarmWorld.BARN_Y, 0f, p0)
        drawSoftShadow(canvas, p0.x, p0.y + camera.tileH * 0.25f, camera.tileW * 1.65f, camera.tileH * 1.05f)
        atlas.drawAnchored(canvas, atlas.barn, p0.x, p0.y + camera.tileH * 0.65f, camera.tileW * 3.15f, anchorYRatio = 0.88f)
    }

    fun drawFenceLine(canvas: Canvas, camera: IsoCamera, x1: Float, y1: Float, x2: Float, y2: Float, posts: Int = 4) {
        val rail1a = camera.worldToScreen(x1, y1, 0.42f, PointF())
        val rail1b = camera.worldToScreen(x2, y2, 0.42f, PointF())
        val rail2a = camera.worldToScreen(x1, y1, 0.20f, PointF())
        val rail2b = camera.worldToScreen(x2, y2, 0.20f, PointF())

        strokePaint.color = 0xFF5D3418.toInt()
        strokePaint.strokeWidth = (camera.tileW * 0.068f).coerceAtLeast(7f)
        canvas.drawLine(rail1a.x, rail1a.y, rail1b.x, rail1b.y, strokePaint)
        canvas.drawLine(rail2a.x, rail2a.y, rail2b.x, rail2b.y, strokePaint)

        strokePaint.color = 0xFFC0783E.toInt()
        strokePaint.strokeWidth = (camera.tileW * 0.042f).coerceAtLeast(4.5f)
        canvas.drawLine(rail1a.x, rail1a.y - 2f, rail1b.x, rail1b.y - 2f, strokePaint)
        canvas.drawLine(rail2a.x, rail2a.y - 2f, rail2b.x, rail2b.y - 2f, strokePaint)

        for (i in 0..posts) {
            val t = i.toFloat() / posts
            val px = x1 + (x2 - x1) * t
            val py = y1 + (y2 - y1) * t
            val bot = camera.worldToScreen(px, py, 0f, PointF())
            val top = camera.worldToScreen(px, py, 0.58f, PointF())
            strokePaint.color = 0xFF4E2A14.toInt()
            strokePaint.strokeWidth = (camera.tileW * 0.088f).coerceAtLeast(10f)
            canvas.drawLine(bot.x, bot.y, top.x, top.y, strokePaint)
            strokePaint.color = 0xFFA86432.toInt()
            strokePaint.strokeWidth = (camera.tileW * 0.058f).coerceAtLeast(6.5f)
            canvas.drawLine(bot.x, bot.y, top.x, top.y, strokePaint)
            fillPaint.color = 0xFFD99A5C.toInt()
            canvas.drawCircle(top.x, top.y, (camera.tileW * 0.045f).coerceAtLeast(5f), fillPaint)
        }
    }

    fun drawStation(canvas: Canvas, camera: IsoCamera, station: StationState, timeSec: Float) {
        if (!station.unlocked) return
        when (station.id) {
            "egg_coop" -> drawEggCoopStation(canvas, camera, station, timeSec)
            "wheat_field" -> drawWheatFieldStation(canvas, camera, station, timeSec)
            "cow_pasture" -> drawCowPastureStation(canvas, camera, station)
            "bakery" -> drawProcessorSpriteBuilding(canvas, camera, station, atlas.bakery, timeSec)
            "dairy" -> drawProcessorSpriteBuilding(canvas, camera, station, atlas.dairy, timeSec)
            "patisserie" -> drawProcessorSpriteBuilding(canvas, camera, station, atlas.patisserie, timeSec)
        }
    }

    private fun drawEggCoopStation(canvas: Canvas, camera: IsoCamera, station: StationState, timeSec: Float) {
        // Cozy 3D Wooden Chicken Coop House inside pen
        camera.worldToScreen(5.7f, 6.0f, 0f, p0)
        drawSoftShadow(canvas, p0.x, p0.y + 8f, camera.tileW * 0.85f, camera.tileH * 0.55f)
        atlas.drawAnchored(canvas, atlas.coop, p0.x, p0.y + camera.tileH * 0.35f, camera.tileW * 1.55f, anchorYRatio = 0.88f)

        // Iconic mound of glossy white eggs inside pen corner (like screenshot 1!)
        val moundCenter = camera.worldToScreen(7.7f, 6.2f, 0.08f, PointF())
        val eggR = camera.tileW * 0.068f
        for (row in 0..2) {
            for (col in -2..2) {
                val ox = col * eggR * 1.15f + (row % 2) * eggR * 0.5f
                val oy = row * eggR * 0.65f - (2 - kotlin.math.abs(col)) * eggR * 0.32f
                fillPaint.color = 0xFFD8D0C5.toInt()
                canvas.drawOval(moundCenter.x + ox - eggR, moundCenter.y + oy - eggR * 0.85f, moundCenter.x + ox + eggR, moundCenter.y + oy + eggR * 0.85f, fillPaint)
                fillPaint.color = 0xFFFFFFFF.toInt()
                canvas.drawOval(moundCenter.x + ox - eggR * 0.85f, moundCenter.y + oy - eggR * 0.9f, moundCenter.x + ox + eggR * 0.65f, moundCenter.y + oy + eggR * 0.52f, fillPaint)
            }
        }

        // Studio 3D Blue Egg Dispenser Machine (iconic from screenshot 2!)
        val machPulse = if (station.outputItems.size < station.maxOutputBuffer) sin(timeSec * 6f) * 0.025f else 0f
        camera.worldToScreen(station.pickupX - 0.85f, station.pickupY - 0.65f, 0f, p0)
        drawSoftShadow(canvas, p0.x, p0.y + 6f, camera.tileW * 0.62f, camera.tileH * 0.42f)
        atlas.drawAnchored(
            canvas, atlas.eggMachine, p0.x, p0.y + camera.tileH * 0.25f,
            camera.tileW * 1.25f, anchorYRatio = 0.90f,
            scaleX = 1f + machPulse, scaleY = 1f - machPulse
        )

        // Warm wooden pickup mat + stacked glossy egg crates
        drawIsoDiamond(canvas, camera, station.pickupX, station.pickupY, 0.78f, 0.68f, 0.03f, 0xFFA66B36.toInt(), 0xFF5D3418.toInt(), 4f)
        drawStackedProductsAt(canvas, camera, station.pickupX, station.pickupY, 0.08f, station.outputItems)
    }

    private fun drawWheatFieldStation(canvas: Canvas, camera: IsoCamera, station: StationState, timeSec: Float) {
        // Rich tilled dark farm earth
        drawIsoDiamond(canvas, camera, station.worldX, station.worldY, 1.75f, 1.55f, 0.02f, 0xFF8C5626.toInt(), 0xFF5D3414.toInt(), 4.5f)

        // Swaying golden wheat stalks with plump sunlit ears
        val wind = sin(timeSec * 2.8f) * camera.tileW * 0.045f
        for (ix in -2..2) {
            for (iy in -2..2) {
                val wx = station.worldX + ix * 0.58f
                val wy = station.worldY + iy * 0.52f
                camera.worldToScreen(wx, wy, 0.04f, p0)
                val h = camera.heightScale * 0.62f
                val lw = wind * (0.8f + 0.3f * cos(ix + timeSec * 2f))
                strokePaint.color = 0xFFB87812.toInt()
                strokePaint.strokeWidth = 6.5f
                canvas.drawLine(p0.x, p0.y, p0.x + lw, p0.y - h, strokePaint)
                fillPaint.color = 0xFFFFCA28.toInt()
                canvas.drawOval(p0.x + lw - 10f, p0.y - h - 16f, p0.x + lw + 10f, p0.y - h + 8f, fillPaint)
                fillPaint.color = 0xFFFFF176.toInt()
                canvas.drawOval(p0.x + lw - 5f, p0.y - h - 13f, p0.x + lw + 2f, p0.y - h - 2f, fillPaint)
            }
        }

        // Plump golden hay bales (like screenshot 1!)
        camera.worldToScreen(station.worldX + 1.35f, station.worldY + 1.15f, 0f, p0)
        drawSoftShadow(canvas, p0.x, p0.y + 4f, camera.tileW * 0.36f, camera.tileH * 0.22f)
        atlas.drawAnchored(canvas, atlas.haybale, p0.x, p0.y + 8f, camera.tileW * 0.72f)

        // Pickup mat + stacked wheat bundles
        drawIsoDiamond(canvas, camera, station.pickupX, station.pickupY, 0.74f, 0.68f, 0.03f, 0xFFA66B36.toInt(), 0xFF5D3418.toInt(), 4f)
        drawStackedProductsAt(canvas, camera, station.pickupX, station.pickupY, 0.08f, station.outputItems)
    }

    private fun drawCowPastureStation(canvas: Canvas, camera: IsoCamera, station: StationState) {
        // Golden hay bales in pasture
        camera.worldToScreen(18.0f, 10.2f, 0f, p0)
        drawSoftShadow(canvas, p0.x, p0.y + 4f, camera.tileW * 0.34f, camera.tileH * 0.20f)
        atlas.drawAnchored(canvas, atlas.haybale, p0.x, p0.y + 8f, camera.tileW * 0.68f)

        // Fresh blue-bordered milk pickup mat + milk bottles
        drawIsoDiamond(canvas, camera, station.pickupX, station.pickupY, 0.78f, 0.70f, 0.03f, 0xFF90CAF9.toInt(), 0xFF1565C0.toInt(), 4f)
        drawStackedProductsAt(canvas, camera, station.pickupX, station.pickupY, 0.08f, station.outputItems)
    }

    private fun drawProcessorSpriteBuilding(
        canvas: Canvas,
        camera: IsoCamera,
        station: StationState,
        buildingBmp: android.graphics.Bitmap,
        timeSec: Float
    ) {
        val active = station.hasAllInputs() && station.outputItems.size < station.maxOutputBuffer
        val wobble = if (active) sin(timeSec * 9.5f) * 0.035f else 0f

        // Input dropoff mat (warm amber)
        drawIsoDiamond(canvas, camera, station.dropoffX, station.dropoffY, 0.65f, 0.60f, 0.03f, 0xFFFFE082.toInt(), 0xFFEF6C00.toInt(), 4f)
        // Output pickup mat (fresh emerald)
        drawIsoDiamond(canvas, camera, station.pickupX, station.pickupY, 0.68f, 0.62f, 0.03f, 0xFFA5D6A7.toInt(), 0xFF2E7D32.toInt(), 4f)

        // Studio 3D Building Sprite with soft shadow & rhythmic squash-and-stretch while crafting!
        camera.worldToScreen(station.worldX, station.worldY, 0f, p0)
        drawSoftShadow(canvas, p0.x, p0.y + camera.tileH * 0.22f, camera.tileW * 1.18f, camera.tileH * 0.76f)
        atlas.drawAnchored(
            canvas, buildingBmp, p0.x, p0.y + camera.tileH * 0.55f,
            camera.tileW * 2.25f, anchorYRatio = 0.87f,
            scaleX = 1f + wobble, scaleY = 1f - wobble
        )

        // Crisp input stock badge on dropoff mat
        val totalIn = station.inputStock.values.sum()
        camera.worldToScreen(station.dropoffX, station.dropoffY, 0.22f, p0)
        if (totalIn > 0) {
            val pillW = camera.tileW * 0.52f
            rect.set(p0.x - pillW * 0.5f, p0.y - 18f, p0.x + pillW * 0.5f, p0.y + 18f)
            fillPaint.color = 0xE63E2723.toInt()
            canvas.drawRoundRect(rect, 14f, 14f, fillPaint)
            fillPaint.color = 0xFFFFE082.toInt()
            fillPaint.textAlign = Paint.Align.CENTER
            fillPaint.textSize = (camera.tileW * 0.13f).coerceIn(18f, 30f)
            fillPaint.isFakeBoldText = true
            canvas.drawText("Stok: $totalIn", p0.x, p0.y + 7f, fillPaint)
        } else {
            // Subtle icon of required input so player immediately sees what to drop!
            val req = station.inputRequirements.firstOrNull()
            if (req != null) {
                atlas.drawAnchored(canvas, atlas.productBitmap(req), p0.x, p0.y + 8f, camera.tileW * 0.34f, alpha = 155)
            }
        }

        // Output products stacked on pickup mat
        drawStackedProductsAt(canvas, camera, station.pickupX, station.pickupY, 0.08f, station.outputItems)

        // Sleek crafting progress bar floating cleanly above roof
        if (station.progress > 0.01f) {
            camera.worldToScreen(station.worldX, station.worldY, 1.85f, p0)
            val bw = camera.tileW * 0.78f
            val bh = 16f
            rect.set(p0.x - bw * 0.5f, p0.y, p0.x + bw * 0.5f, p0.y + bh)
            fillPaint.color = 0xDC2B1E16.toInt()
            canvas.drawRoundRect(rect, 8f, 8f, fillPaint)
            strokePaint.color = Color.WHITE
            strokePaint.strokeWidth = 2.5f
            canvas.drawRoundRect(rect, 8f, 8f, strokePaint)
            rect.set(p0.x - bw * 0.5f + 3f, p0.y + 3f, p0.x - bw * 0.5f + 3f + (bw - 6f) * station.progress.coerceIn(0f, 1f), p0.y + bh - 3f)
            fillPaint.color = 0xFF66BB6A.toInt()
            canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
        }
    }

    fun drawMarketCounter(canvas: Canvas, camera: IsoCamera, shelves: List<CounterShelf>, unlockedProducts: Set<ProductType>) {
        val midX = (FarmWorld.COUNTER_START_X + FarmWorld.COUNTER_END_X) * 0.5f
        val halfLen = (FarmWorld.COUNTER_END_X - FarmWorld.COUNTER_START_X) * 0.5f + 0.35f

        // Ground shadow under long market counter
        drawIsoDiamond(canvas, camera, midX + 0.12f, FarmWorld.COUNTER_Y + 0.28f, halfLen + 0.15f, 0.58f, 0f, Color.argb(68, 28, 22, 14))

        // Chunky oak-and-mahogany rustic market counter (matching screenshots 1 & 2!)
        drawIsoBox(
            canvas, camera,
            midX, FarmWorld.COUNTER_Y, halfLen, 0.44f, 0.62f,
            topColor = 0xFFD48948.toInt(),
            leftColor = 0xFFA45526.toInt(),
            rightColor = 0xFF7D3D19.toInt()
        )

        // Bright cyan POS cash register right at SELL pad
        drawIsoBox(
            canvas, camera,
            FarmWorld.SELL_PAD_X, FarmWorld.COUNTER_Y, 0.36f, 0.28f, 0.32f,
            topColor = 0xFF4FC3F7.toInt(),
            leftColor = 0xFF0288D1.toInt(),
            rightColor = 0xFF01579B.toInt(),
            baseZ = 0.62f
        )

        // Display trays & stacked 3D product sprites on the counter
        for (shelf in shelves) {
            if (shelf.product !in unlockedProducts) continue
            drawIsoDiamond(canvas, camera, shelf.worldX, shelf.worldY, 0.48f, 0.34f, 0.64f, 0xFF8C4920.toInt(), 0xFFFFE0B2.toInt(), 2.5f)
            if (shelf.items.isNotEmpty()) {
                drawStackedProductsAt(canvas, camera, shelf.worldX, shelf.worldY, 0.66f, shelf.items)
            } else {
                camera.worldToScreen(shelf.worldX, shelf.worldY, 0.72f, p0)
                atlas.drawAnchored(canvas, atlas.productBitmap(shelf.product), p0.x, p0.y + 4f, camera.tileW * 0.30f, alpha = 125)
            }
        }
    }

    fun drawCashBundle(canvas: Canvas, camera: IsoCamera, bundle: CashBundle) {
        val bounce = if (bundle.spawnAge < 0.35f) {
            sin((bundle.spawnAge / 0.35f) * PI).toFloat() * 0.35f
        } else 0f
        val z = bundle.stackHeight * 0.13f + bounce
        camera.worldToScreen(bundle.worldX, bundle.worldY, z, p0)
        if (bundle.stackHeight == 0) {
            drawSoftShadow(canvas, p0.x, p0.y + 4f, camera.tileW * 0.22f, camera.tileH * 0.14f)
        }
        atlas.drawAnchored(canvas, atlas.cashStack, p0.x, p0.y + 8f, camera.tileW * 0.42f, anchorYRatio = 0.78f)
    }

    fun drawTree(canvas: Canvas, camera: IsoCamera, wx: Float, wy: Float, timeSec: Float) {
        camera.worldToScreen(wx, wy, 0f, p0)
        val swayDeg = sin(timeSec * 1.4f + wx * 0.9f) * 1.8f
        drawSoftShadow(canvas, p0.x, p0.y + 6f, camera.tileW * 0.52f, camera.tileH * 0.34f)
        atlas.drawAnchored(canvas, atlas.tree, p0.x, p0.y + 12f, camera.tileW * 1.18f, anchorYRatio = 0.92f, rotationDeg = swayDeg)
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
            drawProductSprite(canvas, camera, wx + ox, wy + oy, baseZ + layer * 0.17f, visible[i], 1.0f)
        }
    }

    fun drawProductSprite(
        canvas: Canvas,
        camera: IsoCamera,
        wx: Float,
        wy: Float,
        wz: Float,
        type: ProductType,
        scale: Float = 1.0f
    ) {
        camera.worldToScreen(wx, wy, wz, p0)
        val w = if (type == ProductType.MILK) camera.tileW * 0.25f * scale else camera.tileW * 0.36f * scale
        atlas.drawAnchored(canvas, atlas.productBitmap(type), p0.x, p0.y + 6f, w, anchorYRatio = 0.78f)
    }
}
