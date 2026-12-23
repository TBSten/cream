package me.tbsten.cream.ksp.feature.childOptionals.scenario

import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.PRIVATE
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.TypeVariableName
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun propertyFilteringScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "parentVisiblePropertiesSkipped" labels
            childOptionals(
                sealedInterfaceParent(
                    name = "Source",
                    abstractProps = listOf(Prop("shared")),
                    children =
                        listOf(
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                overrides = listOf(Prop("shared")),
                                props = listOf(Prop("data")),
                            ),
                            childClass(
                                name = "Failure",
                                parent = classNameOf("Source"),
                                overrides = listOf(Prop("shared")),
                            ),
                        ),
                ),
            ),
        "privatePropertiesSkippedSilently" labels
            childOptionals(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                props =
                                    listOf(
                                        Prop("data"),
                                        Prop(
                                            name = "secret",
                                            visibility = PRIVATE,
                                        ),
                                    ),
                            ),
                            objectChild(
                                name = "Loading",
                                parent = classNameOf("Source"),
                            ),
                        ),
                ),
            ),
        "privateChildClassSkippedSilently" labels
            childOptionals(
                sealedParent =
                    sealedInterfaceParent(
                        name = "Source",
                        children =
                            listOf(
                                childClass(
                                    name = "Success",
                                    parent = classNameOf("Source"),
                                    props = listOf(Prop("data")),
                                ),
                            ),
                    ),
                // A file-private leaf: the generated `is` branch could not reference it, so the
                // blanket sweep skips the whole leaf silently (its `secret` gets no accessor).
                childClass(
                    name = "Hidden",
                    parent = classNameOf("Source"),
                    props = listOf(Prop("secret")),
                    modifiers =
                        listOf(
                            PRIVATE,
                            DATA,
                        ),
                ),
            ),
        "bodyPropertiesIncluded" labels
            childOptionals(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                props = listOf(Prop("data")),
                                bodyProps =
                                    listOf(
                                        PropertySpec
                                            .builder(
                                                name = "note",
                                                type = STRING,
                                            ).initializer(
                                                format = "%S",
                                                "memo",
                                            ).build(),
                                    ),
                            ),
                            objectChild(
                                name = "Loading",
                                parent = classNameOf("Source"),
                            ),
                        ),
                ),
            ),
        // `Tagged<M>`'s `meta: M` references a type parameter the parent does not pin: the sweep
        // skips it WITH a warning (pinned in the Console facet) while `label` still generates —
        // an explicit @ParentOptional on such a property errors instead (see
        // the golden ParentOptionalInvalidUsageTest/typeParameterNotPinnedByParent.output.md).
        "unpinnedGenericPropertySkippedWithWarning" labels
            childOptionals(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Tagged",
                                parent = classNameOf("Source"),
                                props =
                                    listOf(
                                        Prop(
                                            name = "meta",
                                            type = TypeVariableName("M"),
                                        ),
                                        Prop("label"),
                                    ),
                            ).toBuilder()
                                .addTypeVariable(TypeVariableName("M"))
                                .build(),
                            objectChild(
                                name = "Loading",
                                parent = classNameOf("Source"),
                            ),
                        ),
                ),
            ),
        // A member *extension* property (`val String.suffix`) cannot be read by an accessor
        // (no extension receiver to supply) — the sweep skips it silently; `data` still generates.
        "extensionPropertiesSkippedSilently" labels
            childOptionals(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                props = listOf(Prop("data")),
                                bodyProps =
                                    listOf(
                                        PropertySpec
                                            .builder(
                                                name = "suffix",
                                                type = STRING,
                                            ).receiver(STRING)
                                            .getter(FunSpec.getterBuilder().addStatement("return takeLast(1)").build())
                                            .build(),
                                    ),
                            ),
                            objectChild(
                                name = "Loading",
                                parent = classNameOf("Source"),
                            ),
                        ),
                ),
            ),
    )
