package me.tbsten.cream.ksp.feature.copyTo.scenario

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
import me.tbsten.cream.CopyTo
import me.tbsten.cream.CopyVisibility
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.topLevelClassNameOrThrow

/** [this] を source として `@CopyTo([targets]…)`（任意で `visibility = ...` / `kdoc = ...` / `funName = ...`）を付与する。 */
internal fun TypeSpec.withCopyTo(
    vararg targets: ClassName,
    visibility: CopyVisibility? = null,
    kdoc: CodeBlock? = null,
    funName: CodeBlock? = null,
): TypeSpec =
    toBuilder()
        .addAnnotation(
            AnnotationSpec
                .builder(CopyTo::class)
                .apply {
                    targets.forEach {
                        addMember(
                            format = "%T::class",
                            it,
                        )
                    }
                    if (visibility != null) {
                        addMember(
                            format = "%L = %T.%L",
                            CopyTo::visibility.name,
                            CopyVisibility::class,
                            visibility.name,
                        )
                    }
                    if (kdoc != null) {
                        addMember(
                            format = "%L = %L",
                            CopyTo::kdoc.name,
                            kdoc,
                        )
                    }
                    if (funName != null) {
                        addMember(
                            format = "%L = %L",
                            CopyTo::funName.name,
                            funName,
                        )
                    }
                }.build(),
        ).build()

/**
 * source（@CopyTo 未付与・top-level）と target から、source に `@CopyTo(target)`（任意で `visibility` /
 * `kdoc` / `funName`）を付けた scenario を作る。@CopyTo の参照は `target.name`（= top-level の単純名）。
 */
internal fun copyTo(
    source: TypeSpec,
    target: TypeSpec,
    visibility: CopyVisibility? = null,
    kdoc: CodeBlock? = null,
    funName: CodeBlock? = null,
): SnapshotScenario =
    SnapshotScenario(
        source.withCopyTo(
            target.topLevelClassNameOrThrow(),
            visibility = visibility,
            kdoc = kdoc,
            funName = funName,
        ),
        target,
    )

internal val EXCLUDE = AnnotationSpec.builder(CopyTo.Exclude::class).build()

/** `@CopyTo.Map([targetPropertyNames]…)`。 */
internal fun mapAnno(vararg targetPropertyNames: String): AnnotationSpec =
    AnnotationSpec
        .builder(CopyTo.Map::class)
        .apply {
            targetPropertyNames.forEach {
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
