package me.tbsten.cream.ksp.feature.combineMapping.scenario

import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.ABSTRACT
import com.squareup.kotlinpoet.KModifier.PRIVATE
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
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.sealedInterface
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private val sourceA =
    dataClass(
        name = "SourceA",
        Prop("name"),
    )

private fun toTarget(target: TypeSpec): SnapshotScenario =
    combineMapping(
        holder = mappingHolder(),
        sources =
            listOf(
                sourceA,
                partnerSource,
            ),
        target = target,
    )

internal fun targetKindScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "objectTarget" labels toTarget(TypeSpec.objectBuilder("Target").build()),
        "sealedInterfaceTarget" labels
            toTarget(
                sealedInterface(
                    name = "Target",
                    "name",
                ),
            ),
        // TODO(#132): combine reuses appendCombineToFunction, which lacks copy's concreteClassRejection, so
        // abstract/inner/privateConstructor targets emit uncompilable generated code (error on the generated
        // file) instead of a clean cream rejection. These goldens freeze that known bug until #132 is fixed.
        "abstractTarget" labels
            toTarget(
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
        "nonSealedInterfaceTarget" labels
            toTarget(
                TypeSpec
                    .interfaceBuilder("Target")
                    .addProperty(
                        PropertySpec
                            .builder(
                                name = "name",
                                type = STRING,
                            ).build(),
                    ).build(),
            ),
        "enumTarget" labels
            toTarget(
                TypeSpec
                    .enumBuilder("Target")
                    .addEnumConstant("A")
                    .addEnumConstant("B")
                    .build(),
            ),
        "innerTarget" labels
            SnapshotScenario(
                listOf(
                    mappingHolder().withCombineMapping(
                        sources =
                            listOf(
                                classNameOf("SourceA"),
                                classNameOf("SourceB"),
                            ),
                        target =
                            classNameOf(
                                "Outer",
                                "Target",
                            ),
                    ),
                    sourceA,
                    partnerSource,
                    classWithNested(
                        name = "Outer",
                        clazz(
                            name = "Target",
                            Prop("name"),
                            Prop(
                                name = "extra",
                                type = INT,
                            ),
                        ).asInner(),
                    ),
                ),
            ),
        "privateConstructorTarget" labels
            toTarget(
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
    )
