package me.tbsten.cream.ksp.feature.copyMapping.scenario

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.ABSTRACT
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.OVERRIDE
import com.squareup.kotlinpoet.KModifier.PRIVATE
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.ParameterSpec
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
import me.tbsten.cream.ksp.testing.poet.containing
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.sealedInterface
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

/** `Target` > `First` > `Second` と sealed interface が続き、leaf は `Second` の下にだけある target。 */
private fun sealedInterfaceTarget(): TypeSpec =
    sealedInterface(
        name = "Target",
        "name",
    ).containing(
        nestedSealed(
            name = "First",
            parent = classNameOf("Target"),
            nestedSealed(
                name = "Second",
                parent =
                    classNameOf(
                        "Target",
                        "First",
                    ),
                sealedTargetLeaf(
                    name = "Done",
                    parent =
                        classNameOf(
                            "Target",
                            "First",
                            "Second",
                        ),
                ),
                sealedTargetLeaf(
                    name = "Refreshing",
                    parent =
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
            ),
        ),
    )

private fun nestedSealed(
    name: String,
    parent: ClassName,
    vararg children: TypeSpec,
): TypeSpec =
    TypeSpec
        .interfaceBuilder(name)
        .addModifiers(SEALED)
        .addSuperinterface(parent)
        .addTypes(children.asList())
        .build()

/** [parent] の `name` を override し、[extras] を追加で持つ data class。 */
private fun sealedTargetLeaf(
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

internal fun targetKindScenarios(): Generator<SnapshotScenario> {
    val source =
        dataClass(
            name = "Source",
            Prop("name"),
        )
    return Generator.snapshotScenarios(
        "objectTarget" labels
            copyMapping(
                holder = mappingHolder(),
                source = source,
                target = TypeSpec.objectBuilder("Target").build(),
            ),
        "sealedInterfaceTarget" labels
            copyMapping(
                holder = mappingHolder(),
                source = source,
                target = sealedInterfaceTarget(),
            ),
        "abstractTarget" labels
            copyMapping(
                holder = mappingHolder(),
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
        "nonSealedInterfaceTarget" labels
            copyMapping(
                holder = mappingHolder(),
                source = source,
                target =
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
            copyMapping(
                holder = mappingHolder(),
                source = source,
                target =
                    TypeSpec
                        .enumBuilder("Target")
                        .addEnumConstant("A")
                        .addEnumConstant("B")
                        .build(),
            ),
        "innerTarget" labels
            SnapshotScenario(
                mappingHolder().withCopyMapping(
                    source = classNameOf("Source"),
                    target =
                        classNameOf(
                            "Outer",
                            "Target",
                        ),
                ),
                source,
                classWithNested(
                    name = "Outer",
                    clazz(
                        name = "Target",
                        Prop("name"),
                    ).asInner(),
                ),
            ),
        "privateConstructorTarget" labels
            copyMapping(
                holder = mappingHolder(),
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
    )
}
