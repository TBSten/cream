package me.tbsten.cream.ksp.feature.copyTo.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.OVERRIDE
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.CopyTo
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.dataClass

private val itemId = Prop("itemId")
private val isBookmarked =
    Prop(
        name = "isBookmarked",
        type = BOOLEAN,
    )
private val snackbarMessage =
    Prop(
        name = "snackbarMessage",
        type = STRING.copy(nullable = true),
    )
private val sharedProps =
    listOf(
        itemId,
        isBookmarked,
        snackbarMessage,
    )

/** [parent] の子。[props] のうち [sharedProps] は親のプロパティの override にする。 */
private fun uiStateChild(
    name: String,
    parent: ClassName,
    props: List<Prop>,
): TypeSpec =
    TypeSpec
        .classBuilder(name)
        .addModifiers(DATA)
        .addSuperinterface(parent)
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameters(
                    props.map {
                        ParameterSpec
                            .builder(
                                name = it.name,
                                type = it.type,
                            ).build()
                    },
                ).build(),
        ).addProperties(
            props.map { prop ->
                PropertySpec
                    .builder(
                        name = prop.name,
                        type = prop.type,
                    ).apply { if (prop in sharedProps) addModifiers(OVERRIDE) }
                    .initializer(prop.name)
                    .build()
            },
        ).build()

internal fun itemDetailTransitionsUseCase(): SnapshotScenario {
    val parent = classNameOf("ItemDetailUiState")
    return SnapshotScenario(
        TypeSpec
            .interfaceBuilder("ItemDetailUiState")
            .addModifiers(SEALED)
            .addProperties(
                sharedProps.map {
                    PropertySpec
                        .builder(
                            name = it.name,
                            type = it.type,
                        ).build()
                },
            ).addType(
                uiStateChild(
                    name = "Loading",
                    parent = parent,
                    props = sharedProps,
                ).withCopyTo(
                    parent.nestedClass("Success"),
                    parent.nestedClass("Error"),
                ),
            ).addType(
                uiStateChild(
                    name = "Success",
                    parent = parent,
                    props =
                        listOf(
                            itemId,
                            Prop(
                                name = "item",
                                type = classNameOf("Item"),
                            ),
                            isBookmarked,
                            snackbarMessage,
                        ),
                ),
            ).addType(
                uiStateChild(
                    name = "Error",
                    parent = parent,
                    props =
                        listOf(
                            itemId,
                            Prop("message"),
                            isBookmarked,
                            snackbarMessage,
                        ),
                ),
            ).build(),
        dataClass(
            name = "Item",
            Prop("id"),
        ),
    )
}
