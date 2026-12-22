package me.tbsten.cream.ksp.feature.copyFrom.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.OVERRIDE
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.CopyFrom
import me.tbsten.cream.CopyVisibility
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.topLevelClassNameOrThrow

/** [this] を target として `@CopyFrom([source])`（任意で `visibility = ...` / `kdoc = ...` / `funName = ...`）を付与する。 */
internal fun TypeSpec.withCopyFrom(
    source: ClassName,
    visibility: CopyVisibility? = null,
    kdoc: CodeBlock? = null,
    funName: CodeBlock? = null,
): TypeSpec =
    toBuilder()
        .addAnnotation(
            AnnotationSpec
                .builder(CopyFrom::class)
                .addMember(
                    format = "%T::class",
                    source,
                ).apply {
                    if (visibility != null) {
                        addMember(
                            format = "%L = %T.%L",
                            CopyFrom::visibility.name,
                            CopyVisibility::class,
                            visibility.name,
                        )
                    }
                    if (kdoc != null) {
                        addMember(
                            format = "%L = %L",
                            CopyFrom::kdoc.name,
                            kdoc,
                        )
                    }
                    if (funName != null) {
                        addMember(
                            format = "%L = %L",
                            CopyFrom::funName.name,
                            funName,
                        )
                    }
                }.build(),
        ).build()

/**
 * target（@CopyFrom 未付与・top-level）と source から、target に `@CopyFrom(source)`（任意で `visibility` /
 * `kdoc`）を付けた scenario を作る。@CopyFrom の参照は `source.name`（= top-level の単純名）。第 1 引数が常に
 * 注釈の付く宣言（= ファイル先頭に出る）になるよう target を先に取る。
 */
internal fun copyFrom(
    target: TypeSpec,
    source: TypeSpec,
    visibility: CopyVisibility? = null,
    kdoc: CodeBlock? = null,
    funName: CodeBlock? = null,
): SnapshotScenario =
    SnapshotScenario(
        target.withCopyFrom(
            source = source.topLevelClassNameOrThrow(),
            visibility = visibility,
            kdoc = kdoc,
            funName = funName,
        ),
        source,
    )

internal val EXCLUDE = AnnotationSpec.builder(CopyFrom.Exclude::class).build()

/** `@CopyFrom.Map([sourcePropertyNames]…)`。 */
internal fun mapAnno(vararg sourcePropertyNames: String): AnnotationSpec =
    AnnotationSpec
        .builder(CopyFrom.Map::class)
        .apply {
            sourcePropertyNames.forEach {
                addMember(
                    format = "%S",
                    it,
                )
            }
        }.build()

/** [parent] の `name` を override し、[extras] を追加で持つ data class。 */
internal fun sealedTargetLeaf(
    name: String,
    parent: ClassName,
    vararg extras: Prop,
): TypeSpec =
    TypeSpec
        .classBuilder(name)
        .addModifiers(DATA)
        .addSuperinterface(parent)
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameter(
                    name = "name",
                    type = STRING,
                ).addParameters(
                    extras.map {
                        ParameterSpec
                            .builder(
                                name = it.name,
                                type = it.type,
                            ).build()
                    },
                ).build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = "name",
                    type = STRING,
                ).addModifiers(OVERRIDE)
                .initializer("name")
                .build(),
        ).addProperties(
            extras.map {
                PropertySpec
                    .builder(
                        name = it.name,
                        type = it.type,
                    ).initializer(it.name)
                    .build()
            },
        ).build()
