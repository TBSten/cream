package me.tbsten.cream.ksp.feature.copyToChildren.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.OVERRIDE
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.TypeVariableName
import me.tbsten.cream.CopyToChildren
import me.tbsten.cream.CopyVisibility
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf

/** [this] を sealed parent として `@CopyToChildren`（任意で `notCopyToObject` / `visibility` / `kdoc` / `funName`）を付与する。 */
internal fun TypeSpec.withCopyToChildren(
    notCopyToObject: Boolean? = null,
    visibility: CopyVisibility? = null,
    kdoc: CodeBlock? = null,
    funName: CodeBlock? = null,
): TypeSpec =
    toBuilder()
        .addAnnotation(
            AnnotationSpec
                .builder(CopyToChildren::class)
                .apply {
                    if (notCopyToObject != null) {
                        addMember(
                            format = "%L = %L",
                            CopyToChildren::notCopyToObject.name,
                            notCopyToObject,
                        )
                    }
                    if (visibility != null) {
                        addMember(
                            format = "%L = %T.%L",
                            CopyToChildren::visibility.name,
                            CopyVisibility::class,
                            visibility.name,
                        )
                    }
                    if (kdoc != null) {
                        addMember(
                            format = "%L = %L",
                            CopyToChildren::kdoc.name,
                            kdoc,
                        )
                    }
                    if (funName != null) {
                        addMember(
                            format = "%L = %L",
                            CopyToChildren::funName.name,
                            funName,
                        )
                    }
                }.build(),
        ).build()

/**
 * sealed parent（第 1 引数 = アノテーション付与先）に `@CopyToChildren` を付け、[additionalTopLevel]（外部の
 * sibling 宣言: enum leaf / customType など）を同ファイルに並べた scenario を作る。
 */
internal fun copyToChildren(
    sealedParent: TypeSpec,
    vararg additionalTopLevel: TypeSpec,
    notCopyToObject: Boolean? = null,
    visibility: CopyVisibility? = null,
    kdoc: CodeBlock? = null,
    funName: CodeBlock? = null,
): SnapshotScenario =
    SnapshotScenario(
        listOf(
            sealedParent.withCopyToChildren(
                notCopyToObject = notCopyToObject,
                visibility = visibility,
                kdoc = kdoc,
                funName = funName,
            ),
        ) + additionalTopLevel,
    )

/** [abstractProps]（注釈/可視性も保持）を持ち [children] を入れ子にした sealed interface。 */
internal fun sealedInterfaceParent(
    name: String,
    abstractProps: List<Prop> = emptyList(),
    children: List<TypeSpec> = emptyList(),
    typeVariables: List<TypeVariableName> = emptyList(),
): TypeSpec =
    TypeSpec
        .interfaceBuilder(name)
        .addModifiers(SEALED)
        .addTypeVariables(typeVariables)
        .addProperties(
            abstractProps.map {
                PropertySpec
                    .builder(
                        name = it.name,
                        type = it.type,
                    ).addModifiers(listOfNotNull(it.visibility))
                    .addAnnotations(listOfNotNull(it.paramAnnotation))
                    .build()
            },
        ).addTypes(children)
        .build()

/** [parent] の data class child。[overrides] を `override`、[extras] を追加プロパティにする。 */
internal fun childClass(
    name: String,
    parent: TypeName,
    overrides: List<Prop> = emptyList(),
    extras: List<Prop> = emptyList(),
    modifiers: List<KModifier> = listOf(DATA),
    typeVariables: List<TypeVariableName> = emptyList(),
): TypeSpec =
    TypeSpec
        .classBuilder(name)
        .addModifiers(modifiers)
        .addTypeVariables(typeVariables)
        .addSuperinterface(parent)
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameters(
                    (overrides + extras).map {
                        ParameterSpec
                            .builder(
                                name = it.name,
                                type = it.type,
                            ).build()
                    },
                ).build(),
        ).addProperties(
            overrides.map {
                PropertySpec
                    .builder(
                        name = it.name,
                        type = it.type,
                    ).addModifiers(OVERRIDE)
                    .initializer(it.name)
                    .build()
            },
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

/** [parent] を実装する（プロパティを持たない）object child。 */
internal fun objectChild(
    name: String,
    parent: ClassName,
): TypeSpec =
    TypeSpec
        .objectBuilder(name)
        .addSuperinterface(parent)
        .build()

/** [parent] を実装し、[abstractProps] を持ち [leaves] を入れ子にする中間 sealed interface。 */
internal fun nestedSealed(
    name: String,
    parent: ClassName,
    vararg leaves: TypeSpec,
    abstractProps: List<Prop> = emptyList(),
): TypeSpec =
    TypeSpec
        .interfaceBuilder(name)
        .addModifiers(SEALED)
        .addSuperinterface(parent)
        .addProperties(
            abstractProps.map {
                PropertySpec
                    .builder(
                        name = it.name,
                        type = it.type,
                    ).build()
            },
        ).addTypes(leaves.asList())
        .build()

/** data class の leaf が 1 つだけの sealed parent。 */
internal fun singleChildParent(): TypeSpec =
    sealedInterfaceParent(
        name = "Source",
        children =
            listOf(
                childClass(
                    name = "Child",
                    parent = classNameOf("Source"),
                    extras = listOf(Prop("name")),
                ),
            ),
    )

/** data class の leaf と object の leaf が 1 つずつの sealed parent。 */
internal fun dataAndObjectParent(): TypeSpec =
    sealedInterfaceParent(
        name = "Source",
        children =
            listOf(
                childClass(
                    name = "DataChild",
                    parent = classNameOf("Source"),
                    extras = listOf(Prop("a")),
                ),
                objectChild(
                    name = "ObjectChild",
                    parent = classNameOf("Source"),
                ),
            ),
    )

internal val EXCLUDE = AnnotationSpec.builder(CopyToChildren.Exclude::class).build()
