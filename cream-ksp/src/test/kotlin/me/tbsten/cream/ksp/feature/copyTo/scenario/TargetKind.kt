package me.tbsten.cream.ksp.feature.copyTo.scenario

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.ABSTRACT
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.OVERRIDE
import com.squareup.kotlinpoet.KModifier.PRIVATE
import com.squareup.kotlinpoet.KModifier.PROTECTED
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.asInner
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.classWithNested
import me.tbsten.cream.ksp.testing.poet.clazz
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun sealedInterfaceTarget(): TypeSpec {
    fun leaf(
        name: String,
        superInterface: ClassName,
        vararg extra: Prop,
    ): TypeSpec =
        TypeSpec
            .classBuilder(name)
            .addModifiers(DATA)
            .addSuperinterface(superInterface)
            .primaryConstructor(
                FunSpec
                    .constructorBuilder()
                    .addParameter(
                        "name",
                        STRING,
                    ).apply {
                        extra.forEach {
                            addParameter(
                                it.name,
                                it.type,
                            )
                        }
                    }.build(),
            ).addProperty(
                PropertySpec
                    .builder(
                        "name",
                        STRING,
                    ).addModifiers(OVERRIDE)
                    .initializer("name")
                    .build(),
            ).apply {
                extra.forEach {
                    addProperty(
                        PropertySpec
                            .builder(
                                it.name,
                                it.type,
                            ).initializer(it.name)
                            .build(),
                    )
                }
            }.build()

    val second =
        TypeSpec
            .interfaceBuilder("Second")
            .addModifiers(SEALED)
            .addSuperinterface(
                classNameOf(
                    "Target",
                    "First",
                ),
            ).addType(
                leaf(
                    name = "Done",
                    superInterface =
                        classNameOf(
                            "Target",
                            "First",
                            "Second",
                        ),
                ),
            ).addType(
                leaf(
                    name = "Refreshing",
                    superInterface =
                        classNameOf(
                            "Target",
                            "First",
                            "Second",
                        ),
                    Prop(
                        name = "extra",
                        type = INT,
                    ),
                ),
            ).build()
    val first =
        TypeSpec
            .interfaceBuilder("First")
            .addModifiers(SEALED)
            .addSuperinterface(classNameOf("Target"))
            .addType(second)
            .build()
    return TypeSpec
        .interfaceBuilder("Target")
        .addModifiers(SEALED)
        .addProperty(
            PropertySpec
                .builder(
                    "name",
                    STRING,
                ).build(),
        ).addType(first)
        .build()
}

internal fun targetKindScenarios(): Generator<SnapshotScenario> {
    val source =
        dataClass(
            name = "Source",
            Prop("name"),
        )
    return Generator.snapshotScenarios(
        "objectTarget" to
            copyTo(
                source = source,
                target = TypeSpec.objectBuilder("Target").build(),
            ),
        "sealedInterfaceTarget" to
            copyTo(
                source = source,
                target = sealedInterfaceTarget(),
            ),
        "abstractTarget" to
            copyTo(
                source = source,
                target =
                    clazz(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                        modifiers = listOf(ABSTRACT),
                    ),
            ),
        "nonSealedInterfaceTarget" to
            copyTo(
                source = source,
                target =
                    TypeSpec
                        .interfaceBuilder("Target")
                        .addProperty(
                            PropertySpec
                                .builder(
                                    "name",
                                    STRING,
                                ).build(),
                        ).build(),
            ),
        "enumTarget" to
            copyTo(
                source = source,
                target =
                    TypeSpec
                        .enumBuilder("Target")
                        .addEnumConstant("A")
                        .addEnumConstant("B")
                        .build(),
            ),
        "innerTarget" to
            SnapshotScenario(
                source.withCopyTo(
                    classNameOf(
                        "Outer",
                        "Target",
                    ),
                ),
                classWithNested(
                    name = "Outer",
                    clazz(
                        name = "Target",
                        Prop("name"),
                    ).asInner(),
                ),
            ),
        "privateConstructorTarget" to
            copyTo(
                source = source,
                target =
                    clazz(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                        constructorVisibility = PRIVATE,
                    ),
            ),
        "protectedConstructorTarget" to
            copyTo(
                source = source,
                target =
                    clazz(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                        constructorVisibility = PROTECTED,
                    ),
            ),
        "annotationClassTarget" to
            copyTo(
                source = source,
                target = TypeSpec.annotationBuilder("Target").build(),
            ),
    )
}
