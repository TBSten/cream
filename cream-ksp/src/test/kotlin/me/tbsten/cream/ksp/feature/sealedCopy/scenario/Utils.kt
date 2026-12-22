package me.tbsten.cream.ksp.feature.sealedCopy.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.KModifier.ABSTRACT
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.OVERRIDE
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.TypeVariableName
import me.tbsten.cream.CopyVisibility
import me.tbsten.cream.NonCopyableStrategy
import me.tbsten.cream.SealedCopy
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf

internal fun TypeSpec.withSealedCopy(
    nonCopyableStrategy: NonCopyableStrategy? = null,
    funName: CodeBlock? = null,
    visibility: CopyVisibility? = null,
    kdoc: CodeBlock? = null,
): TypeSpec =
    toBuilder()
        .addAnnotation(
            AnnotationSpec
                .builder(SealedCopy::class)
                .apply {
                    if (funName != null) {
                        addMember(
                            format = "%L = %L",
                            SealedCopy::funName.name,
                            funName,
                        )
                    }
                    if (nonCopyableStrategy != null) {
                        addMember(
                            format = "%L = %T.%L",
                            SealedCopy::nonCopyableStrategy.name,
                            NonCopyableStrategy::class,
                            nonCopyableStrategy.name,
                        )
                    }
                    if (kdoc != null) {
                        addMember(
                            format = "%L = %L",
                            SealedCopy::kdoc.name,
                            kdoc,
                        )
                    }
                    if (visibility != null) {
                        addMember(
                            format = "%L = %T.%L",
                            SealedCopy::visibility.name,
                            CopyVisibility::class,
                            visibility.name,
                        )
                    }
                }.build(),
        ).build()

internal fun sealedCopy(
    sealedParent: TypeSpec,
    vararg additionalTopLevel: TypeSpec,
    nonCopyableStrategy: NonCopyableStrategy? = null,
    funName: CodeBlock? = null,
    visibility: CopyVisibility? = null,
    kdoc: CodeBlock? = null,
): SnapshotScenario =
    SnapshotScenario(
        listOf(
            sealedParent.withSealedCopy(
                nonCopyableStrategy = nonCopyableStrategy,
                funName = funName,
                visibility = visibility,
                kdoc = kdoc,
            ),
        ) + additionalTopLevel,
    )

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

internal fun objectChild(
    name: String,
    parent: ClassName,
): TypeSpec =
    TypeSpec
        .objectBuilder(name)
        .addSuperinterface(parent)
        .build()

/** `name` を override した data class の leaf が 1 つだけの sealed interface。 */
internal fun singleChildParent(): TypeSpec =
    sealedInterfaceParent(
        name = "Source",
        abstractProps = listOf(Prop("name")),
        children =
            listOf(
                childClass(
                    name = "Child",
                    parent = classNameOf("Source"),
                    overrides = listOf(Prop("name")),
                ),
            ),
    )

/** `name` を override した data class の leaf が 1 つだけの sealed class。[visibility] で親の可視性を変えられる。 */
internal fun sealedClassParent(visibility: KModifier? = null): TypeSpec =
    TypeSpec
        .classBuilder("Source")
        .addModifiers(listOfNotNull(visibility) + SEALED)
        .addProperty(
            PropertySpec
                .builder(
                    name = "name",
                    type = STRING,
                ).addModifiers(ABSTRACT)
                .build(),
        ).addType(sealedClassChild())
        .build()

private fun sealedClassChild(): TypeSpec =
    TypeSpec
        .classBuilder("Child")
        .addModifiers(DATA)
        .superclass(classNameOf("Source"))
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameter(
                    name = "name",
                    type = STRING,
                ).build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = "name",
                    type = STRING,
                ).addModifiers(OVERRIDE)
                .initializer("name")
                .build(),
        ).build()

/** `name` を持ち、`copy` できない object の leaf。 */
internal fun overridingObject(
    name: String,
    parent: ClassName,
): TypeSpec =
    TypeSpec
        .objectBuilder(name)
        .addSuperinterface(parent)
        .addProperty(
            PropertySpec
                .builder(
                    name = "name",
                    type = STRING,
                ).addModifiers(OVERRIDE)
                .initializer(
                    format = "%S",
                    "empty",
                ).build(),
        ).build()
