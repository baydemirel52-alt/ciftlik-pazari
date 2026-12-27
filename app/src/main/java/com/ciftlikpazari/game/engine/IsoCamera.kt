package com.ciftlikpazari.game.engine

import android.graphics.PointF
import kotlin.math.min

/**
 * Smooth 2.5D Isometric Camera with screen-density scaling and spring follow.
 */
class IsoCamera {
    var viewportWidth: Float = 1080f
    var viewportHeight: Float = 1920f
    var camWorldX: Float = 11.5f
    var camWorldY: Float = 11.5f
    var zoom: Float = 1.0f

    // Base isometric diamond tile proportions (at zoom = 1.0, scaled by viewport width)
    val tileW: Float get() = baseScale * 124f * zoom
    val tileH: Float get() = baseScale * 66f * zoom
    val heightScale: Float get() = baseScale * 64f * zoom

    private val baseScale: Float
        get() = (min(viewportWidth, viewportHeight) / 1080f).coerceIn(0.65f, 1.8f)

    fun updateViewport(width: Float, height: Float) {
        if (width > 0 && height > 0) {
            viewportWidth = width
            viewportHeight = height
        }
    }

    fun follow(targetX: Float, targetY: Float, dt: Float) {
        val t = (dt * 5.2f).coerceIn(0f, 1f)
        camWorldX += (targetX - camWorldX) * t
        camWorldY += (targetY - camWorldY) * t
    }

    fun snapTo(targetX: Float, targetY: Float) {
        camWorldX = targetX
        camWorldY = targetY
    }

    fun worldToScreen(wx: Float, wy: Float, wz: Float = 0f, out: PointF = PointF()): PointF {
        val dx = wx - camWorldX
        val dy = wy - camWorldY
        out.x = viewportWidth * 0.5f + (dx - dy) * (tileW * 0.5f)
        out.y = viewportHeight * 0.49f + (dx + dy) * (tileH * 0.5f) - wz * heightScale
        return out
    }

    /**
     * Converts a normalized screen-space joystick vector (jx, jy) into world-space movement direction
     * so dragging right on screen moves right visually in isometric space!
     */
    fun screenDirToWorld(sx: Float, sy: Float): Pair<Float, Float> {
        val wx = sx / tileW + sy / tileH
        val wy = sy / tileH - sx / tileW
        val len = kotlin.math.sqrt(wx * wx + wy * wy)
        return if (len > 0.0001f) (wx / len) to (wy / len) else 0f to 0f
    }

    fun depthKey(wx: Float, wy: Float, bias: Float = 0f): Float = wx + wy + bias
}
