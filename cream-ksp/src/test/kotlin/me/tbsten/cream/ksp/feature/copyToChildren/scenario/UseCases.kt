package me.tbsten.cream.ksp.feature.copyToChildren.scenario

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.OVERRIDE
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.LIST
import com.squareup.kotlinpoet.LONG
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.clazz
import me.tbsten.cream.ksp.testing.poet.dataClass

private fun phaseInterface(
    name: String,
    parent: ClassName,
    abstractProps: List<Prop>,
    vararg leaves: TypeSpec,
): TypeSpec =
    TypeSpec
        .interfaceBuilder(name)
        .addModifiers(SEALED)
        .addSuperinterface(parent)
        .apply {
            abstractProps.forEach {
                addProperty(
                    PropertySpec
                        .builder(
                            it.name,
                            it.type,
                        ).build(),
                )
            }
        }.apply { leaves.forEach { addType(it) } }
        .build()

private fun idleObject(parent: ClassName): TypeSpec =
    TypeSpec
        .objectBuilder("Idle")
        .addModifiers(DATA)
        .addSuperinterface(parent)
        .addProperty(
            PropertySpec
                .builder(
                    "sessionId",
                    STRING,
                ).addModifiers(OVERRIDE)
                .getter(
                    FunSpec
                        .getterBuilder()
                        .addStatement(
                            "return %S",
                            "",
                        ).build(),
                ).build(),
        ).build()

internal fun checkoutStateMachineUseCase(): SnapshotScenario {
    val root = classNameOf("CheckoutUiState")
    val cart = root.nestedClass("Cart")
    val payment = root.nestedClass("Payment")
    val sessionId = Prop("sessionId")
    val items =
        Prop(
            name = "items",
            type = LIST.parameterizedBy(classNameOf("CartItem")),
        )
    val address =
        Prop(
            name = "address",
            type = classNameOf("Address"),
        )
    return copyToChildren(
        sealedParent =
            sealedInterfaceParent(
                name = "CheckoutUiState",
                abstractProps = listOf(sessionId),
                children =
                    listOf(
                        idleObject(root),
                        phaseInterface(
                            name = "Cart",
                            parent = root,
                            abstractProps = listOf(items),
                            childClass(
                                name = "Editing",
                                parent = cart,
                                overrides =
                                    listOf(
                                        sessionId,
                                        items,
                                    ),
                            ),
                            childClass(
                                name = "Validating",
                                parent = cart,
                                overrides =
                                    listOf(
                                        sessionId,
                                        items,
                                    ),
                            ),
                        ),
                        phaseInterface(
                            name = "Payment",
                            parent = root,
                            abstractProps =
                                listOf(
                                    items,
                                    address,
                                ),
                            childClass(
                                name = "SelectingMethod",
                                parent = payment,
                                overrides =
                                    listOf(
                                        sessionId,
                                        items,
                                        address,
                                    ),
                            ),
                            childClass(
                                name = "Processing",
                                parent = payment,
                                overrides =
                                    listOf(
                                        sessionId,
                                        items,
                                        address,
                                    ),
                                extras =
                                    listOf(
                                        Prop(
                                            name = "method",
                                            type = classNameOf("PaymentMethod"),
                                        ),
                                    ),
                            ),
                            childClass(
                                name = "Completed",
                                parent = payment,
                                overrides =
                                    listOf(
                                        sessionId,
                                        items,
                                        address,
                                    ),
                                extras = listOf(Prop("orderId")),
                            ),
                        ),
                    ),
            ),
        dataClass(
            name = "CartItem",
            Prop("name"),
        ),
        dataClass(
            name = "Address",
            Prop("line"),
        ),
        dataClass(
            name = "PaymentMethod",
            Prop("name"),
        ),
    )
}

internal fun counterReducerUseCase(): SnapshotScenario {
    val parent = classNameOf("CounterUiState")
    val shared =
        listOf(
            Prop("userId"),
            Prop(
                name = "sessionStartedAt",
                type = LONG,
            ),
        )
    return copyToChildren(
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

internal fun komaSearchStateUseCase(): SnapshotScenario {
    val parent = classNameOf("SearchState")
    val shared =
        listOf(
            Prop("query"),
            Prop(
                name = "sortOrder",
                type = classNameOf("SortOrder"),
            ),
            Prop(
                name = "searchedAt",
                type =
                    ClassName(
                        "java.time",
                        "Instant",
                    ).copy(nullable = true),
            ),
        )
    return copyToChildren(
        sealedParent =
            sealedInterfaceParent(
                name = "SearchState",
                abstractProps = shared,
                children =
                    listOf(
                        childClass(
                            name = "Loading",
                            parent = parent,
                            overrides = shared,
                        ),
                        childClass(
                            name = "Content",
                            parent = parent,
                            overrides = shared,
                            extras =
                                listOf(
                                    Prop(
                                        name = "results",
                                        type = LIST.parameterizedBy(classNameOf("Item")),
                                    ),
                                ),
                        ),
                        childClass(
                            name = "Error",
                            parent = parent,
                            overrides = shared,
                            extras = listOf(Prop("message")),
                        ),
                    ),
            ).toBuilder().addSuperinterface(classNameOf("State")).build(),
        TypeSpec.interfaceBuilder("State").build(),
        dataClass(
            name = "Item",
            Prop("id"),
        ),
        clazz(
            name = "SortOrder",
            Prop("key"),
        ),
    )
}
