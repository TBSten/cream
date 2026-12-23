package me.tbsten.cream.ksp.options

@Suppress("EnumEntryName")
internal enum class EscapeDot(
    val escape: (String) -> String,
) {
    `lower-camel-case`({
        it
            .split(".")
            .joinToString("") { it.replaceFirstChar { it.uppercase() } }
            .replaceFirstChar { it.lowercase() }
    }),
    `replace-to-underscore`({
        val underscored =
            it.replace(
                oldValue = ".",
                newValue = "_",
            )
        "_$underscored".replace(
            regex = Regex("_+"),
            replacement = "_",
        )
    }),
    ;

    companion object {
        val default: EscapeDot = `lower-camel-case`
    }
}
