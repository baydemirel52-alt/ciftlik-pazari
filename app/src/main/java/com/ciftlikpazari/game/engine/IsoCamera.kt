package com.ciftlikpazari.game.engine

import android.graphics.PointF
import kotlin.math.min

/**
 * Close-up commercial arcade-idle 2.5D Isometric Camera with smooth follow and zoom toggle.
 */
class IsoCamera {
    var viewportWidth: Float = 1080f
    var viewportHeight: Float = 1920f
    var camWorldX: Float = 11.8f
    var camWorldY: Float = 11.4f
    var zoom: Float = 1.0f
    var targetZoom: Float = 1.0f

    // Much closer, vibrant, chunky framing matching the Township ad screenshots!
    val tileW: Float get() = baseScale * 204f * zoom
    val tileH: Float get() = baseScale * 110f * zoom
    val heightScale: Float get() = baseScale * 98f * zoom

    private val baseScale: Float
        get() = (min(viewportWidth, viewportHeight) / 1080f).coerceIn(0.65f, 1.9f)

    fun updateViewport(width: Float, height: Float) {
        if (width > 0 && height > 0) {
            viewportWidth = width
            viewportHeight = height
        }
    }

    fun toggleZoom() {
        targetZoom = if (targetZoom > 0.88f) 0.72f else 1.0f
    }

    fun follow(targetX: Float, targetY: Float, dt: Float) {
        val t = (dt * 5.6f).coerceIn(0f, 1f)
        camWorldX += (targetX - camWorldX) * t
        camWorldY += (targetY - camWorldY) * t
        zoom += (targetZoom - zoom) * (dt * 6.5f).coerceIn(0f, 1f)
    }

    fun snapTo(targetX: Float, targetY: Float) {
        camWorldX = targetX
        camWorldY = targetY
    }

    fun worldToScreen(wx: Float, wy: Float, wz: Float = 0f, out: PointF = PointF()): PointF {
        val dx = wx - camWorldX
        val dy = wy - camWorldY
        out.x = viewportWidth * 0.5f + (dx - dy) * (tileW * 0.5f)
        out.y = viewportHeight * 0.50f + (dx + dy) * (tileH * 0.5f) - wz * heightScale
        return out
    }

    /**
     * Converts screen coordinates back to world coordinates at ground plane (wz = 0).
     */
    fun screenToWorld(sx: Float, sy: Float, out: PointF = PointF()): PointF {
        val rx = (sx - viewportWidth * 0.5f) / (tileW * 0.5f)
        val ry = (sy - viewportHeight * 0.50f) / (tileH * 0.5f)
        out.x = camWorldX + (rx + ry) * 0.5f
        out.y = camWorldY + (ry - rx) * 0.5f
        return out
    }

    /**
     * Converts normalized screen-space joystick vector into isometric world-space direction.
     */
    fun screenDirToWorld(sx: Float, sy: Float): Pair<Float, Float> {
        val wx = sx / tileW + sy / tileH
        val wy = sy / tileH - sx / tileW
        val len = kotlin.math.sqrt(wx * wx + wy * wy)
        return if (len > 0.0001f) (wx / len) to (wy / len) else 0f to 0f
    }

    fun depthKey(wx: Float, wy: Float, bias: Float = 0f): Float = wx + wy + bias
}
