package me.tbsten.cream.ksp.feature.sealedCopy.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier.OVERRIDE
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.SealedCopy
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

/** A non-`data class` child that delegates via `@SealedCopy.Via`, accepting every abstract property by name. */
private fun mappedChild(
    parent: ClassName,
    self: ClassName,
    prop: Prop,
): TypeSpec =
    childClass(
        name = self.simpleName,
        parent = parent,
        overrides = listOf(prop),
        modifiers = emptyList(),
    ).toBuilder()
        .addFunction(
            FunSpec
                .builder("cloneWith")
                .addAnnotation(SealedCopy.Via::class)
                .addParameter(
                    ParameterSpec
                        .builder(
                            name = prop.name,
                            type = prop.type,
                        ).defaultValue(
                            format = "this.%N",
                            prop.name,
                        ).build(),
                ).returns(self)
                .addStatement(
                    format = "return %T(%N)",
                    self,
                    prop.name,
                ).build(),
        ).build()

/**
 * A non-`data class` child whose `@SealedCopy.Via` delegate takes [renamedProp] under a different parameter name
 * ([renamedParamName]), bound back to the abstract property via `@SealedCopy.Map`. This is the case that used to
 * mis-generate an infinitely-recursing call: the delegate does not accept every abstract property under its own
 * name, so the call must use the delegate's parameter names (`... = <abstract property>`).
 */
private fun mappedRenamedChild(
    parent: ClassName,
    self: ClassName,
    matchedProp: Prop,
    renamedProp: Prop,
    renamedParamName: String,
): TypeSpec =
    childClass(
        name = self.simpleName,
        parent = parent,
        overrides =
            listOf(
                matchedProp,
                renamedProp,
            ),
        modifiers = emptyList(),
    ).toBuilder()
        .addFunction(
            FunSpec
                .builder("cloneWith")
                .addAnnotation(SealedCopy.Via::class)
                .addParameter(
                    name = matchedProp.name,
                    type = matchedProp.type,
                ).addParameter(
                    ParameterSpec
                        .builder(
                            name = renamedParamName,
                            type = renamedProp.type,
                        ).addAnnotation(
                            AnnotationSpec
                                .builder(SealedCopy.Map::class)
                                .addMember(
                                    format = "%S",
                                    renamedProp.name,
                                ).build(),
                        ).build(),
                ).returns(self)
                .addStatement(
                    format = "return %T(%N = %N, %N = %N)",
                    self,
                    matchedProp.name,
                    matchedProp.name,
                    renamedProp.name,
                    renamedParamName,
                ).build(),
        ).build()

internal fun mapScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "mappedNonDataChild" labels
            sealedCopy(
                sealedInterfaceParent(
                    name = "Source",
                    abstractProps = listOf(Prop("name")),
                    children =
                        listOf(
                            mappedChild(
                                parent = classNameOf("Source"),
                                self =
                                    classNameOf(
                                        "Source",
                                        "Custom",
                                    ),
                                prop = Prop("name"),
                            ),
                        ),
                ),
            ),
        "mappedAmongDataChildren" labels
            sealedCopy(
                sealedInterfaceParent(
                    name = "Source",
                    abstractProps = listOf(Prop("name")),
                    children =
                        listOf(
                            childClass(
                                name = "Loading",
                                parent = classNameOf("Source"),
                                overrides = listOf(Prop("name")),
                            ),
                            mappedChild(
                                parent = classNameOf("Source"),
                                self =
                                    classNameOf(
                                        "Source",
                                        "Custom",
                                    ),
                                prop = Prop("name"),
                            ),
                        ),
                ),
            ),
        // The delegate accepts a differently-named parameter for one abstract property (`label` -> `newLabel`),
        // exercising the fix for the infinitely-recursing subset-signature delegate (issue #162).
        "mappedRenamedSubsetChild" labels
            sealedCopy(
                sealedInterfaceParent(
                    name = "Source",
                    abstractProps =
                        listOf(
                            Prop("name"),
                            Prop("label"),
                        ),
                    children =
                        listOf(
                            childClass(
                                name = "Loading",
                                parent = classNameOf("Source"),
                                overrides =
                                    listOf(
                                        Prop("name"),
                                        Prop("label"),
                                    ),
                            ),
                            mappedRenamedChild(
                                parent = classNameOf("Source"),
                                self =
                                    classNameOf(
                                        "Source",
                                        "Custom",
                                    ),
                                matchedProp = Prop("name"),
                                renamedProp = Prop("label"),
                                renamedParamName = "newLabel",
                            ),
                        ),
                ),
            ),
    )
