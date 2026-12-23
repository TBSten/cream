package me.tbsten.cream.ksp.options

@Suppress(
    "EnumEntryName",
    "RemoveRedundantBackticks",
)
internal enum class CopyFunNamingStrategy(
    val funName: (source: ClassDeclarationInfo, target: ClassDeclarationInfo) -> String,
) {
    `under-package`({ _, target ->
        target.fullName.replace(
            oldValue = target.packageName + ".",
            newValue = "",
        )
    }),
    `diff`(
        { source, target ->
            // target の名前から、source と共通する先頭部分を除いた残りを使う
            val sourceName = source.fullName
            val targetName = target.fullName
            var i = 0
            val minLength =
                minOf(
                    sourceName.length,
                    targetName.length,
                )

            while (i < minLength && sourceName[i] == targetName[i]) {
                i++
            }

            targetName.substring(i)
        },
    ),
    `simple-name`(
        { _, target -> target.simpleName },
    ),
    `full-name`(
        { _, target -> target.fullName },
    ),
    `inner-name`(
        { _, target ->
            val nestedNames = target.underPackageName.split(".")
            if (nestedNames.size <= 1) {
                // A top-level class has no inner name, so its own name is used.
                target.underPackageName
            } else {
                nestedNames.drop(1).joinToString(".")
            }
        },
    ),
    ;

    companion object {
        val default: CopyFunNamingStrategy = `under-package`
    }
}

internal interface ClassDeclarationInfo {
    val packageName: String
    val underPackageName: String
    val simpleName: String

    val fullName: String
}
