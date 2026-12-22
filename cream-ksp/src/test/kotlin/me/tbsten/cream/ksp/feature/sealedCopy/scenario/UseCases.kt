package me.tbsten.cream.ksp.feature.sealedCopy.scenario

import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.OVERRIDE
import com.squareup.kotlinpoet.LIST
import com.squareup.kotlinpoet.LONG
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.THROWABLE
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.NonCopyableStrategy
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.dataClass

private val NULLABLE_STRING = STRING.copy(nullable = true)

private fun feedLoadingObject(parent: ClassName): TypeSpec =
    TypeSpec
        .objectBuilder("Loading")
        .addModifiers(DATA)
        .addSuperinterface(parent)
        .addProperty(
            PropertySpec
                .builder(
                    name = "isRefreshing",
                    type = BOOLEAN,
                ).addModifiers(OVERRIDE)
                .getter(FunSpec.getterBuilder().addStatement("return false").build())
                .build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = "bannerMessage",
                    type = NULLABLE_STRING,
                ).addModifiers(OVERRIDE)
                .getter(FunSpec.getterBuilder().addStatement("return null").build())
                .build(),
        ).build()

internal fun feedRefreshUseCase(): SnapshotScenario {
    val parent = classNameOf("FeedUiState")
    val shared =
        listOf(
            Prop(
                name = "isRefreshing",
                type = BOOLEAN,
            ),
            Prop(
                name = "bannerMessage",
                type = NULLABLE_STRING,
            ),
        )
    return sealedCopy(
        sealedParent =
            sealedInterfaceParent(
                name = "FeedUiState",
                abstractProps = shared,
                children =
                    listOf(
                        feedLoadingObject(parent),
                        childClass(
                            name = "Content",
                            parent = parent,
                            overrides = shared,
                            extras =
                                listOf(
                                    Prop(
                                        name = "posts",
                                        type = LIST.parameterizedBy(classNameOf("Post")),
                                    ),
                                ),
                        ),
                        childClass(
                            name = "Error",
                            parent = parent,
                            overrides = shared,
                            extras =
                                listOf(
                                    Prop(
                                        name = "throwable",
                                        type = THROWABLE,
                                    ),
                                ),
                        ),
                    ),
            ),
        dataClass(
            name = "Post",
            Prop("id"),
        ),
        nonCopyableStrategy = NonCopyableStrategy.RETURN_AS_IS,
    )
}

internal fun counterSharedContextUseCase(): SnapshotScenario {
    val parent = classNameOf("CounterUiState")
    val shared =
        listOf(
            Prop("userId"),
            Prop(
                name = "sessionStartedAt",
                type = LONG,
            ),
        )
    return sealedCopy(
        sealedInterfaceParent(
            name = "CounterUiState",
            abstractProps = shared,
            children =
                listOf(
                    childClass(
                        name = "Idle",
                        parent = parent,
                        overrides = shared,
                    ),
                    childClass(
                        name = "Counting",
                        parent = parent,
                        overrides = shared,
                        extras =
                            listOf(
                                Prop(
                                    name = "count",
                                    type = INT,
                                ),
                            ),
                    ),
                    childClass(
                        name = "Finished",
                        parent = parent,
                        overrides = shared,
                        extras =
                            listOf(
                                Prop(
                                    name = "total",
                                    type = INT,
                                ),
                            ),
                    ),
                ),
        ),
    )
}
