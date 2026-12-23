package me.tbsten.cream.ksp.feature.copyToChildren.scenario

import com.squareup.kotlinpoet.COMPARABLE
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier.DATA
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
                    name = "Child",
                    parent = classNameOf("Source").parameterizedBy(typeVariable),
                    overrides = listOf(item),
                    typeVariables = listOf(typeVariable),
                ),
            ),
        typeVariables = listOf(typeVariable),
    )
}

internal fun genericsScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "sharedTypeParam" labels copyToChildren(genericHierarchy(TypeVariableName("T"))),
        "boundedTypeParam" labels
            copyToChildren(
                genericHierarchy(
                    TypeVariableName(
                        name = "T",
                        COMPARABLE.parameterizedBy(TypeVariableName("T")),
                    ),
                ),
            ),
    )
