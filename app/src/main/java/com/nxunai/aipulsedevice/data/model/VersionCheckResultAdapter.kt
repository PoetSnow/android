package com.nxunai.aipulsedevice.data.model

import com.google.gson.*
import java.lang.reflect.Type

/**
 * VersionCheckResult 的自定义 TypeAdapter
 * 处理 result 可能是对象或空数组的情况
 */
class VersionCheckResultAdapter : JsonDeserializer<VersionCheckResult?> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): VersionCheckResult? {
        if (json == null || json.isJsonNull) {
            return null
        }
        
        // 如果是数组（空数组或非空数组），返回 null
        if (json.isJsonArray) {
            return null
        }
        
        // 如果是对象，正常解析
        if (json.isJsonObject) {
            try {
                val gson = Gson()
                return gson.fromJson(json, VersionCheckResult::class.java)
            } catch (e: Exception) {
                return null
            }
        }
        
        return null
    }
}
