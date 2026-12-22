package me.tbsten.cream.ksp.feature.copyTo.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.OVERRIDE
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.CopyTo
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.dataClass

private val NULLABLE_STRING = STRING.copy(nullable = true)

private fun copyToTargets(vararg targets: ClassName): AnnotationSpec =
    AnnotationSpec
        .builder(CopyTo::class)
        .apply {
            targets.forEach {
                addMember(
                    "%T::class",
                    it,
                )
            }
        }.build()

private fun uiStateChild(
    name: String,
    parent: ClassName,
    props: List<Prop>,
    overrides: Set<String>,
    annotations: List<AnnotationSpec> = emptyList(),
): TypeSpec {
    val constructor = FunSpec.constructorBuilder()
    props.forEach {
        constructor.addParameter(
            it.name,
            it.type,
        )
    }
    return TypeSpec
        .classBuilder(name)
        .addModifiers(DATA)
        .addSuperinterface(parent)
        .apply { annotations.forEach { addAnnotation(it) } }
        .primaryConstructor(constructor.build())
        .apply {
            props.forEach { p ->
                addProperty(
                    PropertySpec
                        .builder(
                            p.name,
                            p.type,
                        ).apply { if (p.name in overrides) addModifiers(OVERRIDE) }
                        .initializer(p.name)
                        .build(),
                )
            }
        }.build()
}

internal fun itemDetailTransitionsUseCase(): SnapshotScenario {
    val parent = classNameOf("ItemDetailUiState")
    val shared =
        listOf(
            Prop("itemId"),
            Prop(
                name = "isBookmarked",
                type = BOOLEAN,
            ),
            Prop(
                name = "snackbarMessage",
                type = NULLABLE_STRING,
            ),
        )
    val sharedNames = shared.map { it.name }.toSet()
    return SnapshotScenario(
        TypeSpec
            .interfaceBuilder("ItemDetailUiState")
            .addModifiers(SEALED)
            .apply {
                shared.forEach {
                    addProperty(
                        PropertySpec
                            .builder(
                                it.name,
                                it.type,
                            ).build(),
                    )
                }
            }.addType(
                uiStateChild(
                    name = "Loading",
                    parent = parent,
                    props = shared,
                    overrides = sharedNames,
                    annotations =
                        listOf(
                            copyToTargets(
                                parent.nestedClass("Success"),
                                parent.nestedClass("Error"),
                            ),
                        ),
                ),
            ).addType(
                uiStateChild(
                    name = "Success",
                    parent = parent,
                    props =
                        listOf(
                            shared[0],
                            Prop(
                                name = "item",
                                type = classNameOf("Item"),
                            ),
                            shared[1],
                            shared[2],
                        ),
                    overrides = sharedNames,
                ),
            ).addType(
                uiStateChild(
                    name = "Error",
                    parent = parent,
                    props =
                        listOf(
                            shared[0],
                            Prop("message"),
                            shared[1],
                            shared[2],
                        ),
                    overrides = sharedNames,
                ),
            ).build(),
        dataClass(
            name = "Item",
            Prop("id"),
        ),
    )
}
