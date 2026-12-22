package me.tbsten.cream.ksp.feature

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.poet.classNameOf

/**
 * scenario のアノテーションから top-level 宣言の [this] を参照するための [ClassName]。
 *
 * @throws UnnamedTypeSpecException 名前の無い宣言 (匿名 object) のとき。
 */
internal fun TypeSpec.topLevelClassNameOrThrow(): ClassName = classNameOf(name ?: throw UnnamedTypeSpecException(typeSpec = this))

/** [typeSpec] に名前が無く、アノテーションの引数から参照できない。 */
internal class UnnamedTypeSpecException(
    val typeSpec: TypeSpec,
) : IllegalStateException(
        "The declaration `$typeSpec` has no name. " +
            "The annotation of a scenario refers to its source and target by name, so an anonymous declaration cannot be used. " +
            "Build it with `TypeSpec.classBuilder(name)` or another builder that takes a name.",
    )
