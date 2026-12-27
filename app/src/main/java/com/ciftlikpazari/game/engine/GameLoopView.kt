package com.ciftlikpazari.game.engine

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.ciftlikpazari.game.model.HudSnapshot
import com.ciftlikpazari.game.render.FarmRenderer
import com.ciftlikpazari.game.simulation.GameSimulation
import kotlin.math.min
import kotlin.math.sqrt

class GameLoopView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : SurfaceView(context, attrs), SurfaceHolder.Callback, Runnable {

    val camera = IsoCamera()
    private val renderer = FarmRenderer(context)

    fun toggleCameraZoom() {
        camera.toggleZoom()
    }

    var simulation: GameSimulation? = null
    var onHudUpdate: ((HudSnapshot) -> Unit)? = null
    var onAutoSaveTick: (() -> Unit)? = null

    @Volatile
    private var running = false
    private var loopThread: Thread? = null

    // Touch virtual joystick state
    private var joyPointerId = -1
    private var joyActive = false
    private var joyOriginX = 0f
    private var joyOriginY = 0f
    private var joyKnobX = 0f
    private var joyKnobY = 0f
    private val joyRadius = 118f

    init {
        holder.addCallback(this)
        isFocusable = true
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        camera.updateViewport(width.toFloat(), height.toFloat())
        simulation?.let { camera.snapTo(it.player.x, it.player.y) }
        startLoop()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        camera.updateViewport(width.toFloat(), height.toFloat())
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        stopLoop()
    }

    fun startLoop() {
        if (running) return
        running = true
        loopThread = Thread(this, "CiftlikPazariGameLoop").apply { start() }
    }

    fun stopLoop() {
        running = false
        try {
            loopThread?.join(500)
        } catch (_: InterruptedException) {
        }
        loopThread = null
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                if (joyPointerId == -1) {
                    val idx = event.actionIndex
                    joyPointerId = event.getPointerId(idx)
                    joyOriginX = event.getX(idx)
                    joyOriginY = event.getY(idx)
                    joyKnobX = joyOriginX
                    joyKnobY = joyOriginY
                    joyActive = true
                    updateJoystickVector(0f, 0f)
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (joyPointerId != -1) {
                    val idx = event.findPointerIndex(joyPointerId)
                    if (idx >= 0) {
                        val dx = event.getX(idx) - joyOriginX
                        val dy = event.getY(idx) - joyOriginY
                        val dist = sqrt(dx * dx + dy * dy)
                        if (dist > joyRadius) {
                            joyKnobX = joyOriginX + (dx / dist) * joyRadius
                            joyKnobY = joyOriginY + (dy / dist) * joyRadius
                        } else {
                            joyKnobX = joyOriginX + dx
                            joyKnobY = joyOriginY + dy
                        }
                        val mag = min(1f, dist / joyRadius)
                        updateJoystickVector(if (dist > 6f) dx / dist else 0f, if (dist > 6f) dy / dist else 0f, mag)
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                val idx = event.actionIndex
                if (event.getPointerId(idx) == joyPointerId || event.actionMasked == MotionEvent.ACTION_CANCEL) {
                    joyPointerId = -1
                    joyActive = false
                    updateJoystickVector(0f, 0f, 0f)
                }
            }
        }
        return true
    }

    private fun updateJoystickVector(sx: Float, sy: Float, mag: Float = 0f) {
        val sim = simulation ?: return
        if (mag <= 0.05f) {
            sim.inputWorldX = 0f
            sim.inputWorldY = 0f
            sim.inputMagnitude = 0f
        } else {
            val (wx, wy) = camera.screenDirToWorld(sx, sy)
            sim.inputWorldX = wx
            sim.inputWorldY = wy
            sim.inputMagnitude = mag
        }
    }

    override fun run() {
        var lastTimeNs = System.nanoTime()
        var hudTimer = 0f
        var saveTimer = 0f

        while (running) {
            val nowNs = System.nanoTime()
            val dt = ((nowNs - lastTimeNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastTimeNs = nowNs

            val sim = simulation
            if (sim != null) {
                synchronized(sim) {
                    sim.update(dt)
                    camera.follow(sim.player.x, sim.player.y + 0.45f, dt)
                }

                var canvas: Canvas? = null
                try {
                    canvas = holder.lockCanvas()
                    if (canvas != null) {
                        synchronized(sim) {
                            renderer.render(
                                canvas, camera, sim,
                                joyActive, joyOriginX, joyOriginY, joyKnobX, joyKnobY, joyRadius
                            )
                        }
                    }
                } catch (_: Exception) {
                } finally {
                    if (canvas != null) {
                        try {
                            holder.unlockCanvasAndPost(canvas)
                        } catch (_: Exception) {
                        }
                    }
                }

                hudTimer += dt
                if (hudTimer >= 0.12f) {
                    hudTimer = 0f
                    val snapshot = synchronized(sim) { sim.buildHudSnapshot() }
                    onHudUpdate?.invoke(snapshot)
                }

                saveTimer += dt
                if (saveTimer >= 5.0f) {
                    saveTimer = 0f
                    onAutoSaveTick?.invoke()
                }
            }

            // Cap cleanly to ~60 FPS
            val frameMs = (System.nanoTime() - nowNs) / 1_000_000L
            val sleepMs = 16L - frameMs
            if (sleepMs > 1L) {
                try {
                    Thread.sleep(sleepMs)
                } catch (_: InterruptedException) {
                }
            }
        }
    }
}
