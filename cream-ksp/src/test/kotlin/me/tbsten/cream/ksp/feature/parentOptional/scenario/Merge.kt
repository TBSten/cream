package me.tbsten.cream.ksp.feature.parentOptional.scenario

import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

/**
 * Children in a *subtype relation* merged into one accessor:
 * `sealed class Middle(@ParentOptional(propertyName = "acc") val x)` with
 * `class Leaf(x, @ParentOptional(propertyName = "acc") val y) : Middle(x)`. The generated
 * `when` must dispatch `is Leaf` *before* `is Middle`, or the `Middle` branch would shadow
 * `Leaf` and return `x` (wrong value) for `Leaf` instances. Declaration order intentionally
 * puts `Middle` first so discovery order alone would emit the shadowed (buggy) order.
 */
private fun subtypeChildrenHierarchy(): List<TypeSpec> =
    listOf(
        sealedInterfaceParent(name = "Source"),
        subtypeMiddle(),
        subtypeLeaf(),
    )

private fun subtypeMiddle(): TypeSpec =
    TypeSpec
        .classBuilder("Middle")
        .addModifiers(SEALED)
        .addSuperinterface(classNameOf("Source"))
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameter(mergedParameter("x"))
                .build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = "x",
                    type = STRING,
                ).initializer("x")
                .build(),
        ).build()

private fun subtypeLeaf(): TypeSpec =
    TypeSpec
        .classBuilder("Leaf")
        .superclass(classNameOf("Middle"))
        .addSuperclassConstructorParameter("x")
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameter(
                    name = "x",
                    type = STRING,
                ).addParameter(mergedParameter("y"))
                .build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = "y",
                    type = STRING,
                ).initializer("y")
                .build(),
        ).build()

/** `acc` という 1 つの accessor にまとめられる `@ParentOptional` 付きの引数。 */
private fun mergedParameter(name: String): ParameterSpec =
    ParameterSpec
        .builder(
            name = name,
            type = STRING,
        ).addAnnotation(parentOptional(propertyName = literalPropertyName("acc")))
        .build()

/**
 * Diamond-ish hierarchy: `Leaf` implements TWO sealed interfaces (`MidA`, `MidB`), both of which
 * declare a `@ParentOptional` abstract `val x` and both extend `Root`. The `Root` accessor merges
 * the two *unrelated* contributions (`is MidA` / `is MidB` in discovery order — neither shadows
 * the other, and a `Leaf` matches the first branch); `Leaf`'s single override serves both.
 */
private fun diamondHierarchy(): List<TypeSpec> =
    listOf(
        sealedInterfaceParent(name = "Root"),
        diamondMiddle("MidA"),
        diamondMiddle("MidB"),
        diamondLeaf(),
    )

private fun diamondMiddle(name: String): TypeSpec =
    TypeSpec
        .interfaceBuilder(name)
        .addModifiers(SEALED)
        .addSuperinterface(classNameOf("Root"))
        .addProperty(
            PropertySpec
                .builder(
                    name = "x",
                    type = STRING,
                ).addAnnotation(parentOptional())
                .build(),
        ).build()

private fun diamondLeaf(): TypeSpec =
    TypeSpec
        .classBuilder("Leaf")
        .addSuperinterface(classNameOf("MidA"))
        .addSuperinterface(classNameOf("MidB"))
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameter(
                    name = "x",
                    type = STRING,
                ).build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = "x",
                    type = STRING,
                ).addModifiers(KModifier.OVERRIDE)
                .initializer("x")
                .build(),
        ).build()

internal fun mergeScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "twoChildrenMerged" labels
            SnapshotScenario(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                props = listOf(parentOptionalProp("message")),
                            ),
                            childClass(
                                name = "Failure",
                                parent = classNameOf("Source"),
                                props = listOf(parentOptionalProp("message")),
                            ),
                            objectChild(
                                name = "Loading",
                                parent = classNameOf("Source"),
                            ),
                        ),
                ),
            ),
        "mergeAcrossIntermediateAncestors" labels
            SnapshotScenario(
                sealedInterfaceParent(
                    name = "Root",
                    children =
                        listOf(
                            childClass(
                                name = "Direct",
                                parent = classNameOf("Root"),
                                props = listOf(parentOptionalProp("id")),
                            ),
                            nestedSealed(
                                name = "Middle",
                                parent = classNameOf("Root"),
                                childClass(
                                    name = "Leaf",
                                    parent =
                                        classNameOf(
                                            "Root",
                                            "Middle",
                                        ),
                                    props = listOf(parentOptionalProp("id")),
                                ),
                            ),
                        ),
                ),
            ),
        "subtypeChildrenMostDerivedFirst" labels SnapshotScenario(subtypeChildrenHierarchy()),
        "diamondChildOfTwoSealedInterfaces" labels SnapshotScenario(diamondHierarchy()),
    )
