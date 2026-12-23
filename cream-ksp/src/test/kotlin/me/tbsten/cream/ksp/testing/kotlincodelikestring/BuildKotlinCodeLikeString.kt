package me.tbsten.cream.ksp.testing.kotlincodelikestring

/** [value] を、Kotlin のコードとして読める文字列にする。サポートしていない値は [Fallback.throwError] で例外になる。 */
internal fun buildKotlinCodeLikeString(value: Any?): String =
    buildKotlinCodeLikeString(
        value = value,
        indent = " ".repeat(4),
        className = Any::underPackageClassName,
        fallback = Fallback.throwError(),
        transform = Transform.None,
    )

/**
 * [value] を、[transform] → 標準の変換（[transformBuiltIns]）→ [fallback] の順に試して文字列にする。
 * 入れ子の値にも同じ設定が使われる。
 */
internal fun buildKotlinCodeLikeString(
    value: Any?,
    indent: String,
    className: (Any) -> String,
    fallback: Fallback,
    transform: Transform,
): String =
    transform(value)
        ?: transformBuiltIns(
            value = value,
            indent = indent,
            className = className,
            transform = transform,
            serializeNested = { nested ->
                buildKotlinCodeLikeString(
                    value = nested,
                    indent = indent,
                    className = className,
                    fallback = fallback,
                    transform = transform,
                )
            },
        )
        ?: fallback(value)
