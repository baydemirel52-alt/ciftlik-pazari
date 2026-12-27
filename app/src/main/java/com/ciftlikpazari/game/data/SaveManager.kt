package com.ciftlikpazari.game.data

import android.content.Context
import com.ciftlikpazari.game.model.CharacterStyle
import com.ciftlikpazari.game.model.UpgradeType
import com.ciftlikpazari.game.simulation.GameSimulation
import org.json.JSONArray
import org.json.JSONObject

data class LoadResult(
    val isFirstLaunch: Boolean,
    val offlineSeconds: Long,
    val offlineReward: Long,
    val soundEnabled: Boolean,
    val musicEnabled: Boolean,
    val hapticsEnabled: Boolean
)

class SaveManager(context: Context) {
    private val prefs = context.getSharedPreferences("ciftlik_pazari_save_v1", Context.MODE_PRIVATE)

    fun save(sim: GameSimulation, soundEnabled: Boolean, musicEnabled: Boolean, hapticsEnabled: Boolean) {
        val root = JSONObject().apply {
            put("money", sim.money)
            put("totalSales", sim.totalSales)
            put("characterStyle", sim.player.style.name)
            put("soundEnabled", soundEnabled)
            put("musicEnabled", musicEnabled)
            put("hapticsEnabled", hapticsEnabled)
            put("lastSavedMs", System.currentTimeMillis())

            val questsArr = JSONArray()
            for (q in sim.completedQuests) questsArr.put(q)
            put("completedQuests", questsArr)

            val padsObj = JSONObject()
            for (pad in sim.unlockPads) {
                padsObj.put(pad.id, JSONObject().apply {
                    put("unlocked", pad.unlocked)
                    put("paid", pad.paidAmount)
                })
            }
            put("pads", padsObj)

            val stationsObj = JSONObject()
            for (st in sim.stations) stationsObj.put(st.id, st.unlocked)
            put("stations", stationsObj)

            val workersObj = JSONObject()
            for (w in sim.workers) workersObj.put(w.id, w.unlocked)
            put("workers", workersObj)

            val upgradesObj = JSONObject()
            for (u in UpgradeType.entries) upgradesObj.put(u.name, sim.upgradeLevel(u))
            put("upgrades", upgradesObj)
        }
        prefs.edit().putString("state_json", root.toString()).apply()
    }

    fun load(sim: GameSimulation): LoadResult {
        val raw = prefs.getString("state_json", null)
            ?: return LoadResult(
                isFirstLaunch = true,
                offlineSeconds = 0L,
                offlineReward = 0L,
                soundEnabled = true,
                musicEnabled = true,
                hapticsEnabled = true
            )

        return try {
            val root = JSONObject(raw)
            sim.money = root.optLong("money", 25L)
            sim.totalSales = root.optInt("totalSales", 0)
            sim.player.style = runCatching {
                CharacterStyle.valueOf(root.optString("characterStyle", CharacterStyle.FEMALE.name))
            }.getOrDefault(CharacterStyle.FEMALE)

            val soundEnabled = root.optBoolean("soundEnabled", true)
            val musicEnabled = root.optBoolean("musicEnabled", true)
            val hapticsEnabled = root.optBoolean("hapticsEnabled", true)

            root.optJSONArray("completedQuests")?.let { arr ->
                sim.completedQuests.clear()
                for (i in 0 until arr.length()) {
                    sim.completedQuests.add(arr.optString(i))
                }
            }

            root.optJSONObject("pads")?.let { padsObj ->
                for (pad in sim.unlockPads) {
                    padsObj.optJSONObject(pad.id)?.let { p ->
                        pad.unlocked = p.optBoolean("unlocked", false)
                        pad.paidAmount = p.optInt("paid", 0)
                    }
                }
            }

            root.optJSONObject("stations")?.let { stObj ->
                for (st in sim.stations) {
                    st.unlocked = stObj.optBoolean(st.id, st.id == "egg_coop")
                }
            }

            root.optJSONObject("workers")?.let { wObj ->
                for (w in sim.workers) {
                    w.unlocked = wObj.optBoolean(w.id, false)
                }
            }

            root.optJSONObject("upgrades")?.let { upObj ->
                for (u in UpgradeType.entries) {
                    sim.upgradeLevels[u] = upObj.optInt(u.name, 0).coerceIn(0, u.maxLevel)
                }
            }

            val lastMs = root.optLong("lastSavedMs", System.currentTimeMillis())
            val elapsedSec = ((System.currentTimeMillis() - lastMs) / 1000L).coerceAtLeast(0L)
            val reward = sim.estimateOfflineEarnings(elapsedSec)

            LoadResult(
                isFirstLaunch = false,
                offlineSeconds = elapsedSec,
                offlineReward = reward,
                soundEnabled = soundEnabled,
                musicEnabled = musicEnabled,
                hapticsEnabled = hapticsEnabled
            )
        } catch (_: Exception) {
            LoadResult(true, 0L, 0L, soundEnabled = true, musicEnabled = true, hapticsEnabled = true)
        }
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
