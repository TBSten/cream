package me.tbsten.cream.ksp.testing.compile

import me.tbsten.cream.ksp.options.CreamOptions

/**
 * [CreamOptions] を KSP の arg（`cream.<プロパティ名>` キー）Map に変換する。[Map.toCreamOptions] の逆。
 * 値は enum なら [Enum.name]（= `under-package` 等の serialized 名）、それ以外は `toString()`。
 * [CreamOptions.properties] を回すので、option を追加しても自動で追従する。
 */
internal fun CreamOptions.toKspArgs(): Map<String, String> =
    CreamOptions.properties.associate { property ->
        val value = property.get(this)
        "cream.${property.name}" to if (value is Enum<*>) value.name else value.toString()
    }
