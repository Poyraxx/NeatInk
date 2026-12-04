package com.xaser.note.json

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray as KArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject as KObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.longOrNull

/**
 * org.json ile aynı davranan küçük, platformdan bağımsız JSON sınıfları.
 * Eski kayıtlar aynen okunur, yazılan biçim değişmez (Android ve iOS aynı dosyaları kullanır).
 */
class JSONException(msg: String) : RuntimeException(msg)

private fun toValue(e: JsonElement): Any? = when (e) {
    is JsonNull -> null
    is KObject -> JSONObject(e)
    is KArray -> JSONArray(e)
    is JsonPrimitive -> if (e.isString) e.content else e.booleanOrNull ?: e.longOrNull?.let { if (it in Int.MIN_VALUE..Int.MAX_VALUE) it.toInt() else it } ?: e.doubleOrNull ?: e.content
}

private fun toElement(v: Any?): JsonElement = when (v) {
    null -> JsonNull
    is JSONObject -> KObject(v.map.mapValues { toElement(it.value) })
    is JSONArray -> KArray(v.list.map { toElement(it) })
    is String -> JsonPrimitive(v)
    is Boolean -> JsonPrimitive(v)
    is Double -> if (v.isFinite() && v == kotlin.math.floor(v) && kotlin.math.abs(v) < 1e15) JsonPrimitive(v.toLong()) else JsonPrimitive(v)
    is Float -> toElement(v.toDouble())
    is Number -> JsonPrimitive(v)
    else -> JsonPrimitive(v.toString())
}

private fun asInt(v: Any?): Int? = when (v) {
    is Number -> v.toInt()
    is String -> v.toIntOrNull() ?: v.toDoubleOrNull()?.toInt()
    else -> null
}
private fun asLong(v: Any?): Long? = when (v) {
    is Number -> v.toLong()
    is String -> v.toLongOrNull() ?: v.toDoubleOrNull()?.toLong()
    else -> null
}
private fun asDouble(v: Any?): Double? = when (v) {
    is Number -> v.toDouble()
    is String -> v.toDoubleOrNull()
    else -> null
}
private fun asBool(v: Any?): Boolean? = when (v) {
    is Boolean -> v
    is String -> v.lowercase().let { if (it == "true") true else if (it == "false") false else null }
    else -> null
}
private fun asString(v: Any?): String? = when (v) {
    null -> null
    is String -> v
    else -> toElement(v).toString()
}

class JSONObject internal constructor(internal val map: LinkedHashMap<String, Any?>) {
    constructor() : this(LinkedHashMap())
    constructor(text: String) : this(parseObj(text))
    internal constructor(o: KObject) : this(LinkedHashMap<String, Any?>().apply { o.forEach { (k, v) -> put(k, toValue(v)) } })

    fun put(key: String, value: Any?): JSONObject { if (value == null) map.remove(key) else map[key] = value; return this }
    fun has(key: String) = map.containsKey(key)
    fun isNull(key: String) = map[key] == null
    fun keys(): Iterator<String> = map.keys.toList().iterator()
    fun length() = map.size
    fun remove(key: String) = map.remove(key)
    fun opt(key: String): Any? = map[key]

    private fun req(key: String): Any = map[key] ?: throw JSONException("JSONObject[\"$key\"] not found.")
    fun get(key: String): Any = req(key)
    fun getString(key: String): String = asString(req(key))!!
    fun getInt(key: String): Int = asInt(req(key)) ?: throw JSONException("JSONObject[\"$key\"] is not an int.")
    fun getLong(key: String): Long = asLong(req(key)) ?: throw JSONException("JSONObject[\"$key\"] is not a long.")
    fun getDouble(key: String): Double = asDouble(req(key)) ?: throw JSONException("JSONObject[\"$key\"] is not a number.")
    fun getBoolean(key: String): Boolean = asBool(req(key)) ?: throw JSONException("JSONObject[\"$key\"] is not a boolean.")
    fun getJSONObject(key: String): JSONObject = req(key) as? JSONObject ?: throw JSONException("JSONObject[\"$key\"] is not a JSONObject.")
    fun getJSONArray(key: String): JSONArray = req(key) as? JSONArray ?: throw JSONException("JSONObject[\"$key\"] is not a JSONArray.")

    fun optString(key: String, fallback: String = ""): String = map[key]?.let { asString(it) } ?: fallback
    fun optInt(key: String, fallback: Int = 0): Int = asInt(map[key]) ?: fallback
    fun optLong(key: String, fallback: Long = 0L): Long = asLong(map[key]) ?: fallback
    fun optDouble(key: String, fallback: Double = Double.NaN): Double = asDouble(map[key]) ?: fallback
    fun optBoolean(key: String, fallback: Boolean = false): Boolean = asBool(map[key]) ?: fallback
    fun optJSONObject(key: String): JSONObject? = map[key] as? JSONObject
    fun optJSONArray(key: String): JSONArray? = map[key] as? JSONArray

    override fun toString(): String = toElement(this).toString()

    private companion object {
        fun parseObj(text: String): LinkedHashMap<String, Any?> {
            val e = runCatching { Json.parseToJsonElement(text) }.getOrElse { throw JSONException(it.message ?: "bad json") }
            val o = e as? KObject ?: throw JSONException("A JSONObject text must begin with '{'")
            return JSONObject(o).map
        }
    }
}

class JSONArray internal constructor(internal val list: MutableList<Any?>) {
    constructor() : this(mutableListOf())
    constructor(text: String) : this(parseArr(text))
    internal constructor(a: KArray) : this(a.map { toValue(it) }.toMutableList())

    fun put(value: Any?): JSONArray { list.add(value); return this }
    fun length() = list.size
    fun opt(i: Int): Any? = list.getOrNull(i)
    fun get(i: Int): Any = list.getOrNull(i) ?: throw JSONException("JSONArray[$i] not found.")
    fun getString(i: Int): String = asString(get(i))!!
    fun getInt(i: Int): Int = asInt(get(i)) ?: throw JSONException("JSONArray[$i] is not an int.")
    fun getLong(i: Int): Long = asLong(get(i)) ?: throw JSONException("JSONArray[$i] is not a long.")
    fun getDouble(i: Int): Double = asDouble(get(i)) ?: throw JSONException("JSONArray[$i] is not a number.")
    fun getBoolean(i: Int): Boolean = asBool(get(i)) ?: throw JSONException("JSONArray[$i] is not a boolean.")
    fun getJSONObject(i: Int): JSONObject = get(i) as? JSONObject ?: throw JSONException("JSONArray[$i] is not a JSONObject.")
    fun getJSONArray(i: Int): JSONArray = get(i) as? JSONArray ?: throw JSONException("JSONArray[$i] is not a JSONArray.")
    fun optString(i: Int, fallback: String = ""): String = list.getOrNull(i)?.let { asString(it) } ?: fallback
    fun optInt(i: Int, fallback: Int = 0): Int = asInt(list.getOrNull(i)) ?: fallback
    fun optDouble(i: Int, fallback: Double = Double.NaN): Double = asDouble(list.getOrNull(i)) ?: fallback
    fun optJSONObject(i: Int): JSONObject? = list.getOrNull(i) as? JSONObject

    override fun toString(): String = toElement(this).toString()

    private companion object {
        fun parseArr(text: String): MutableList<Any?> {
            val e = runCatching { Json.parseToJsonElement(text) }.getOrElse { throw JSONException(it.message ?: "bad json") }
            val a = e as? KArray ?: throw JSONException("A JSONArray text must start with '['")
            return JSONArray(a).list
        }
    }
}
