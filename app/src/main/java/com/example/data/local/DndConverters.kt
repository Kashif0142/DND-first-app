package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.Combatant
import org.json.JSONArray
import org.json.JSONObject

class DndConverters {

    @TypeConverter
    fun fromStringList(list: List<String>?): String {
        val arr = JSONArray()
        list.orEmpty().forEach { arr.put(it) }
        return arr.toString()
    }

    @TypeConverter
    fun toStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    add(arr.optString(i))
                }
            }
        }.getOrDefault(emptyList())
    }

    @TypeConverter
    fun fromCombatantList(list: List<Combatant>?): String {
        val arr = JSONArray()
        list.orEmpty().forEach { c ->
            arr.put(
                JSONObject().apply {
                    put("name", c.name)
                    put("initiative", c.initiative)
                    put("hp", c.hp)
                    put("maxHp", c.maxHp)
                    put("ac", c.ac)
                    put("playerControlled", c.playerControlled)
                    put("condition", c.condition)
                }
            )
        }
        return arr.toString()
    }

    @TypeConverter
    fun toCombatantList(raw: String?): List<Combatant> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        Combatant(
                            name = obj.optString("name", "Combatant"),
                            initiative = obj.optInt("initiative", 10),
                            hp = obj.optInt("hp", 10),
                            maxHp = obj.optInt("maxHp", 10),
                            ac = obj.optInt("ac", 12),
                            playerControlled = obj.optBoolean("playerControlled", false),
                            condition = obj.optString("condition", "None")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
