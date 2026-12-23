package me.tbsten.cream.ksp.feature.sealedCopy.scenario

import com.squareup.kotlinpoet.CHAR_SEQUENCE
import com.squareup.kotlinpoet.COMPARABLE
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.OUT
import com.squareup.kotlinpoet.KModifier.OVERRIDE
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.TypeVariableName
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun genericHierarchy(typeVariable: TypeVariableName): TypeSpec {
    val item =
        Prop(
            name = "item",
            type = typeVariable,
        )
    return sealedInterfaceParent(
        name = "Source",
        abstractProps = listOf(item),
        children =
            listOf(
                childClass(
                    name = "Filled",
                    parent = classNameOf("Source").parameterizedBy(typeVariable),
                    overrides = listOf(item),
                    typeVariables = listOf(typeVariable),
                ),
            ),
        typeVariables = listOf(typeVariable),
    )
}

private fun extraTypeParamHierarchy(): TypeSpec {
    val t = TypeVariableName("T")
    val m = TypeVariableName("M")
    val item =
        Prop(
            name = "item",
            type = t,
        )
    return sealedInterfaceParent(
        name = "Source",
        abstractProps = listOf(item),
        children =
            listOf(
                childClass(
                    name = "Tagged",
                    parent = classNameOf("Source").parameterizedBy(t),
                    overrides = listOf(item),
                    extras =
                        listOf(
                            Prop(
                                name = "meta",
                                type = m,
                            ),
                        ),
                    typeVariables =
                        listOf(
                            t,
                            m,
                        ),
                ),
            ),
        typeVariables = listOf(t),
    )
}

private fun concreteFixedHierarchy(): TypeSpec {
    val t = TypeVariableName("T")
    val item =
        Prop(
            name = "item",
            type = t,
        )
    return sealedInterfaceParent(
        name = "Source",
        abstractProps = listOf(item),
        children =
            listOf(
                childClass(
                    name = "Box",
                    parent = classNameOf("Source").parameterizedBy(t),
                    overrides = listOf(item),
                    typeVariables = listOf(t),
                ),
                childClass(
                    name = "IntBox",
                    parent = classNameOf("Source").parameterizedBy(INT),
                    overrides =
                        listOf(
                            Prop(
                                name = "item",
                                type = INT,
                            ),
                        ),
                ),
            ),
        typeVariables = listOf(t),
    )
}

private fun multiTypeParamHierarchy(): TypeSpec {
    val k = TypeVariableName("K")
    val v = TypeVariableName("V")
    val keyAndValue =
        listOf(
            Prop(
                name = "key",
                type = k,
            ),
            Prop(
                name = "value",
                type = v,
            ),
        )
    return sealedInterfaceParent(
        name = "Source",
        abstractProps = keyAndValue,
        children =
            listOf(
                childClass(
                    name = "Pair2",
                    parent =
                        classNameOf("Source").parameterizedBy(
                            k,
                            v,
                        ),
                    overrides = keyAndValue,
                    typeVariables =
                        listOf(
                            k,
                            v,
                        ),
                ),
            ),
        typeVariables =
            listOf(
                k,
                v,
            ),
    )
}

internal fun genericsScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "sharedTypeParam" labels sealedCopy(genericHierarchy(TypeVariableName("T"))),
        "boundedTypeParam" labels
            sealedCopy(
                genericHierarchy(
                    TypeVariableName(
                        name = "T",
                        COMPARABLE.parameterizedBy(TypeVariableName("T")),
                    ),
                ),
            ),
        "extraTypeParamStarProjected" labels sealedCopy(extraTypeParamHierarchy()),
        "varianceOutTypeParam" labels
            sealedCopy(
                genericHierarchy(
                    TypeVariableName(
                        name = "T",
                        variance = OUT,
                    ),
                ),
            ),
        "multipleBoundsWhere" labels
            sealedCopy(
                genericHierarchy(
                    TypeVariableName(
                        name = "T",
                        COMPARABLE.parameterizedBy(TypeVariableName("T")),
                        CHAR_SEQUENCE,
                    ),
                ),
            ),
        "concreteFixedTypeParam" labels sealedCopy(concreteFixedHierarchy()),
        "multiTypeParamParent" labels sealedCopy(multiTypeParamHierarchy()),
    )
