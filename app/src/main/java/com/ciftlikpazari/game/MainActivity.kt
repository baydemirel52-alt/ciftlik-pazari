package com.ciftlikpazari.game

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.ciftlikpazari.game.data.SaveManager
import com.ciftlikpazari.game.databinding.ActivityMainBinding
import com.ciftlikpazari.game.engine.HapticEngine
import com.ciftlikpazari.game.engine.SoundEngine
import com.ciftlikpazari.game.model.CharacterStyle
import com.ciftlikpazari.game.model.EconomyConfig
import com.ciftlikpazari.game.model.HudSnapshot
import com.ciftlikpazari.game.model.UpgradeType
import com.ciftlikpazari.game.simulation.GameSimulation

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var soundEngine: SoundEngine
    private lateinit var hapticEngine: HapticEngine
    private lateinit var saveManager: SaveManager
    private lateinit var simulation: GameSimulation

    private var upgradeDialog: Dialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableImmersiveMode()

        soundEngine = SoundEngine()
        hapticEngine = HapticEngine(this)
        saveManager = SaveManager(this)
        simulation = GameSimulation(soundEngine, hapticEngine)

        val loadResult = saveManager.load(simulation)
        soundEngine.enabled = loadResult.soundEnabled
        soundEngine.musicEnabled = loadResult.musicEnabled
        hapticEngine.enabled = loadResult.hapticsEnabled

        simulation.onUpgradeBoothEntered = {
            runOnUiThread {
                if (upgradeDialog?.isShowing != true) {
                    showUpgradesDialog()
                }
            }
        }

        binding.gameView.simulation = simulation
        binding.gameView.onHudUpdate = { snapshot ->
            runOnUiThread { updateHud(snapshot) }
        }
        binding.gameView.onAutoSaveTick = { saveGame() }

        binding.btnUpgrades.setOnClickListener { showUpgradesDialog() }
        binding.btnSettings.setOnClickListener { showSettingsDialog() }
        binding.btnZoom.setOnClickListener {
            binding.gameView.toggleCameraZoom()
            hapticEngine.lightTick()
        }

        setupWelcomeOverlay(loadResult.isFirstLaunch)

        if (!loadResult.isFirstLaunch && loadResult.offlineReward > 0L) {
            showOfflineEarningsDialog(loadResult.offlineSeconds, loadResult.offlineReward)
        }
    }

    private fun saveGame() {
        synchronized(simulation) {
            saveManager.save(simulation, soundEngine.enabled, soundEngine.musicEnabled, hapticEngine.enabled)
        }
    }

    private fun enableImmersiveMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, binding.root)
        controller.hide(WindowInsetsCompat.Type.navigationBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun setupWelcomeOverlay(isFirstLaunch: Boolean) {
        if (!isFirstLaunch) {
            binding.welcomeOverlay.visibility = View.GONE
            return
        }
        binding.welcomeOverlay.visibility = View.VISIBLE
        fun refreshPickButtons() {
            val isFemale = simulation.player.style == CharacterStyle.FEMALE
            binding.btnPickFemale.setBackgroundResource(if (isFemale) R.drawable.bg_btn_gold else R.drawable.bg_upgrade_item)
            binding.btnPickMale.setBackgroundResource(if (!isFemale) R.drawable.bg_btn_gold else R.drawable.bg_upgrade_item)
        }
        refreshPickButtons()

        binding.btnPickFemale.setOnClickListener {
            synchronized(simulation) { simulation.player.style = CharacterStyle.FEMALE }
            hapticEngine.lightTick()
            refreshPickButtons()
        }
        binding.btnPickMale.setOnClickListener {
            synchronized(simulation) { simulation.player.style = CharacterStyle.MALE }
            hapticEngine.lightTick()
            refreshPickButtons()
        }
        binding.btnStartPlay.setOnClickListener {
            soundEngine.playUnlock()
            soundEngine.startMusic()
            hapticEngine.mediumPulse()
            binding.welcomeOverlay.visibility = View.GONE
            saveGame()
        }
    }

    private fun updateHud(s: HudSnapshot) {
        binding.tvMoney.text = EconomyConfig.formatMoney(s.money)
        binding.tvCarry.text = "${s.carryCount}/${s.carryMax}"
        binding.tvObjective.text = s.objectiveText
        binding.upgradeDot.visibility = if (s.canAffordAnyUpgrade) View.VISIBLE else View.GONE

        if (s.comboCount >= 4) {
            binding.comboContainer.visibility = View.VISIBLE
            binding.tvCombo.text = "🔥 BEREKET MODU x2! (${s.comboCount} Seri)"
        } else {
            binding.comboContainer.visibility = View.GONE
        }
    }

    private fun showUpgradesDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_upgrades, null)
        dialog.setContentView(view)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.92f).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        val tvMoney = view.findViewById<TextView>(R.id.tvDialogMoney)
        val container = view.findViewById<LinearLayout>(R.id.upgradeListContainer)
        val btnClose = view.findViewById<TextView>(R.id.btnCloseUpgrades)

        fun rebuildList() {
            container.removeAllViews()
            val money = synchronized(simulation) { simulation.money }
            tvMoney.text = EconomyConfig.formatMoney(money)

            val density = resources.displayMetrics.density
            for (type in UpgradeType.entries) {
                val lvl = synchronized(simulation) { simulation.upgradeLevel(type) }
                val isMax = lvl >= type.maxLevel
                val cost = EconomyConfig.upgradeCost(type, lvl)
                val canAfford = !isMax && money >= cost

                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setBackgroundResource(R.drawable.bg_upgrade_item)
                    val pad = (12 * density).toInt()
                    setPadding(pad, pad, pad, pad)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin = (9 * density).toInt()
                    }
                }

                val iconTv = TextView(this).apply {
                    text = type.icon
                    textSize = 24f
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { marginEnd = (10 * density).toInt() }
                }

                val infoCol = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }

                val titleTv = TextView(this).apply {
                    text = "${type.title}  (Sv. $lvl/${type.maxLevel})"
                    textSize = 14f
                    setTextColor(getColor(R.color.text_dark))
                    setTypeface(null, android.graphics.Typeface.BOLD)
                }
                val descTv = TextView(this).apply {
                    text = type.description
                    textSize = 11.5f
                    setTextColor(getColor(R.color.text_muted))
                }
                infoCol.addView(titleTv)
                infoCol.addView(descTv)

                val buyBtn = TextView(this).apply {
                    text = if (isMax) "MAKS" else EconomyConfig.formatCompact(cost)
                    textSize = 13f
                    gravity = Gravity.CENTER
                    setTextColor(if (isMax) getColor(R.color.text_muted) else Color.WHITE)
                    setTypeface(null, android.graphics.Typeface.BOLD)
                    setBackgroundResource(
                        when {
                            isMax -> R.drawable.bg_upgrade_item
                            canAfford -> R.drawable.bg_btn_green
                            else -> R.drawable.bg_hud_pill
                        }
                    )
                    alpha = if (canAfford || isMax) 1.0f else 0.65f
                    layoutParams = LinearLayout.LayoutParams((84 * density).toInt(), (40 * density).toInt()).apply {
                        marginStart = (8 * density).toInt()
                    }
                    setOnClickListener {
                        val bought = synchronized(simulation) { simulation.buyUpgrade(type) }
                        if (bought) {
                            saveGame()
                            rebuildList()
                        }
                    }
                }

                row.addView(iconTv)
                row.addView(infoCol)
                row.addView(buyBtn)
                container.addView(row)
            }
        }

        rebuildList()
        btnClose.setOnClickListener { dialog.dismiss() }
        upgradeDialog = dialog
        dialog.show()
    }

    private fun showSettingsDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_settings, null)
        dialog.setContentView(view)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90f).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        val btnFemale = view.findViewById<TextView>(R.id.btnSetFemale)
        val btnMale = view.findViewById<TextView>(R.id.btnSetMale)
        val switchSound = view.findViewById<SwitchCompat>(R.id.switchSound)
        val switchMusic = view.findViewById<SwitchCompat>(R.id.switchMusic)
        val switchHaptics = view.findViewById<SwitchCompat>(R.id.switchHaptics)
        val btnReset = view.findViewById<TextView>(R.id.btnResetGame)
        val btnClose = view.findViewById<TextView>(R.id.btnCloseSettings)

        fun refreshCharButtons() {
            val isFemale = synchronized(simulation) { simulation.player.style == CharacterStyle.FEMALE }
            btnFemale.setBackgroundResource(if (isFemale) R.drawable.bg_btn_gold else R.drawable.bg_upgrade_item)
            btnMale.setBackgroundResource(if (!isFemale) R.drawable.bg_btn_gold else R.drawable.bg_upgrade_item)
        }
        refreshCharButtons()

        btnFemale.setOnClickListener {
            synchronized(simulation) { simulation.player.style = CharacterStyle.FEMALE }
            hapticEngine.lightTick()
            refreshCharButtons()
        }
        btnMale.setOnClickListener {
            synchronized(simulation) { simulation.player.style = CharacterStyle.MALE }
            hapticEngine.lightTick()
            refreshCharButtons()
        }

        switchSound.isChecked = soundEngine.enabled
        switchSound.setOnCheckedChangeListener { _, isChecked ->
            soundEngine.enabled = isChecked
            if (isChecked) soundEngine.playPickup()
        }

        switchMusic.isChecked = soundEngine.musicEnabled
        switchMusic.setOnCheckedChangeListener { _, isChecked ->
            soundEngine.musicEnabled = isChecked
        }

        switchHaptics.isChecked = hapticEngine.enabled
        switchHaptics.setOnCheckedChangeListener { _, isChecked ->
            hapticEngine.enabled = isChecked
            if (isChecked) hapticEngine.lightTick()
        }

        btnReset.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.confirm_reset_title)
                .setMessage(R.string.confirm_reset_msg)
                .setPositiveButton(R.string.btn_yes_reset) { _, _ ->
                    synchronized(simulation) {
                        simulation.resetAll()
                        saveManager.clear()
                    }
                    saveGame()
                    dialog.dismiss()
                }
                .setNegativeButton(R.string.btn_cancel, null)
                .show()
        }

        btnClose.setOnClickListener {
            saveGame()
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun showOfflineEarningsDialog(elapsedSeconds: Long, reward: Long) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_offline, null)
        dialog.setContentView(view)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.88f).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        val mins = (elapsedSeconds / 60L).coerceAtLeast(1L)
        val timeText = if (mins >= 60L) "${mins / 60L} saat ${mins % 60L} dakika" else "$mins dakika"
        view.findViewById<TextView>(R.id.tvOfflineSubtitle).text =
            "Sen $timeText yokken işçilerin ve çiftliğin çalışmaya devam etti!"
        view.findViewById<TextView>(R.id.tvOfflineAmount).text = "+${EconomyConfig.formatMoney(reward)}"
        view.findViewById<TextView>(R.id.btnCollectOffline).setOnClickListener {
            synchronized(simulation) {
                simulation.money += reward
                simulation.particles.spawnConfetti(simulation.player.x, simulation.player.y, 24)
            }
            saveGame()
            soundEngine.playCash()
            hapticEngine.celebrationPulse()
            dialog.dismiss()
        }
        dialog.show()
    }

    override fun onPause() {
        super.onPause()
        saveGame()
        soundEngine.stopMusic()
        binding.gameView.stopLoop()
    }

    override fun onResume() {
        super.onResume()
        enableImmersiveMode()
        if (binding.welcomeOverlay.visibility != View.VISIBLE && soundEngine.musicEnabled) {
            soundEngine.startMusic()
        }
        binding.gameView.startLoop()
    }
}
