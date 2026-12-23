package me.tbsten.cream.ksp.feature.parentOptional.scenario

import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.DOUBLE
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.LATEINIT
import com.squareup.kotlinpoet.LIST
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeAliasSpec
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.generator.clazz.GeneratedPackage
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun singleChildScenario(vararg props: Prop): SnapshotScenario =
    SnapshotScenario(
        sealedInterfaceParent(
            name = "Source",
            children =
                listOf(
                    childClass(
                        name = "Child",
                        parent = classNameOf("Source"),
                        props = props.asList(),
                    ),
                    objectChild(
                        name = "Empty",
                        parent = classNameOf("Source"),
                    ),
                ),
        ),
    )

/** A `Child` with `@ParentOptional` **body** properties instead of constructor `val`s. */
private fun bodyPropChildScenario(vararg bodyProps: PropertySpec): SnapshotScenario =
    SnapshotScenario(
        sealedInterfaceParent(
            name = "Source",
            children =
                listOf(
                    TypeSpec
                        .classBuilder("Child")
                        .addSuperinterface(classNameOf("Source"))
                        .addProperties(bodyProps.asList())
                        .build(),
                    objectChild(
                        name = "Empty",
                        parent = classNameOf("Source"),
                    ),
                ),
        ),
    )

/**
 * `typealias UserId = String` as the property type: the alias must be *preserved* in the
 * generated signature (not expanded to `String`) — see the merge-mismatch counterpart in the
 * golden `ParentOptionalInvalidUsageTest/mergedTypealiasVsExpandedType.output.md`.
 */
private fun typealiasScenario(): SnapshotScenario =
    SnapshotScenario(
        listOf(
            FileSpec
                .builder(
                    packageName = GeneratedPackage,
                    fileName = "$GeneratedPackage.Source",
                ).addTypeAlias(
                    TypeAliasSpec
                        .builder(
                            name = "UserId",
                            type = STRING,
                        ).build(),
                ).addType(
                    sealedInterfaceParent(
                        name = "Source",
                        children =
                            listOf(
                                childClass(
                                    name = "Child",
                                    parent = classNameOf("Source"),
                                    props =
                                        listOf(
                                            parentOptionalProp(
                                                name = "id",
                                                type = classNameOf("UserId"),
                                            ),
                                        ),
                                ),
                                objectChild(
                                    name = "Empty",
                                    parent = classNameOf("Source"),
                                ),
                            ),
                    ),
                ).build(),
        ),
    )

/** A `data object` child declaring its own `@ParentOptional` body property. */
private fun objectChildPropertyScenario(): SnapshotScenario =
    SnapshotScenario(
        sealedInterfaceParent(
            name = "Source",
            children =
                listOf(
                    TypeSpec
                        .objectBuilder("Fixed")
                        .addSuperinterface(classNameOf("Source"))
                        .addProperty(
                            PropertySpec
                                .builder(
                                    name = "note",
                                    type = STRING,
                                ).addAnnotation(parentOptional())
                                .initializer(
                                    format = "%S",
                                    "memo",
                                ).build(),
                        ).build(),
                    objectChild(
                        name = "Empty",
                        parent = classNameOf("Source"),
                    ),
                ),
        ),
    )

internal fun propertyShapeScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "mixedPrimitives" labels
            singleChildScenario(
                parentOptionalProp("name"),
                parentOptionalProp(
                    name = "age",
                    type = INT,
                ),
                parentOptionalProp(
                    name = "active",
                    type = BOOLEAN,
                ),
                parentOptionalProp(
                    name = "score",
                    type = DOUBLE,
                ),
            ),
        "nullableProp" labels
            singleChildScenario(
                parentOptionalProp(
                    name = "name",
                    type = STRING.copy(nullable = true),
                ),
            ),
        "collectionProp" labels
            singleChildScenario(
                parentOptionalProp(
                    name = "tags",
                    type = LIST.parameterizedBy(STRING),
                ),
            ),
        "customTypeProp" labels
            SnapshotScenario(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Child",
                                parent = classNameOf("Source"),
                                props =
                                    listOf(
                                        parentOptionalProp(
                                            name = "data",
                                            type = classNameOf("Data"),
                                        ),
                                    ),
                            ),
                        ),
                ),
                dataClass(
                    name = "Data",
                    Prop("value"),
                ),
            ),
        "typealiasPreserved" labels typealiasScenario(),
        "lateinitVarProp" labels
            bodyPropChildScenario(
                PropertySpec
                    .builder(
                        name = "token",
                        type = STRING,
                    ).mutable()
                    .addModifiers(LATEINIT)
                    .addAnnotation(parentOptional())
                    .build(),
            ),
        "delegatedProp" labels
            bodyPropChildScenario(
                PropertySpec
                    .builder(
                        name = "lazyValue",
                        type = INT,
                    ).delegate("lazy { 42 }")
                    .addAnnotation(parentOptional())
                    .build(),
            ),
        "objectChildProperty" labels objectChildPropertyScenario(),
        "hardKeywordPropertyName" labels singleChildScenario(parentOptionalProp("object")),
    )
