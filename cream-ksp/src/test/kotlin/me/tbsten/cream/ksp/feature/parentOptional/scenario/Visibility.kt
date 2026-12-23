package me.tbsten.cream.ksp.feature.parentOptional.scenario

import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.INTERNAL
import me.tbsten.cream.CopyVisibility
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun childScenario(
    childModifiers: List<KModifier> = listOf(DATA),
    propVisibility: KModifier? = null,
    annotationVisibility: CopyVisibility? = null,
): SnapshotScenario {
    val prop =
        Prop(
            name = "data",
            visibility = propVisibility,
            paramAnnotation = parentOptional(visibility = annotationVisibility),
        )
    return SnapshotScenario(
        sealedInterfaceParent(
            name = "Source",
            children =
                listOf(
                    objectChild(
                        name = "Empty",
                        parent = classNameOf("Source"),
                    ),
                ),
        ),
        childClass(
            name = "Child",
            parent = classNameOf("Source"),
            props = listOf(prop),
            modifiers = childModifiers,
        ),
    )
}

internal fun visibilityScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "internalChildClass" labels
            childScenario(
                childModifiers =
                    listOf(
                        INTERNAL,
                        DATA,
                    ),
            ),
        "internalProperty" labels childScenario(propVisibility = INTERNAL),
        "visibilityOverrideInternal" labels childScenario(annotationVisibility = CopyVisibility.INTERNAL),
        "visibilityOverridePublicOnInternalChild" labels
            childScenario(
                childModifiers =
                    listOf(
                        INTERNAL,
                        DATA,
                    ),
                annotationVisibility = CopyVisibility.PUBLIC,
            ),
        // A public accessor may *read* an internal property (the getter body is not part of the
        // signature); only signature exposure (internal receiver / property type) is rejected —
        // see the goldens ParentOptionalInvalidUsageTest/forcedPublic*.output.md.
        "visibilityOverridePublicOnInternalProperty" labels
            childScenario(
                propVisibility = INTERNAL,
                annotationVisibility = CopyVisibility.PUBLIC,
            ),
        "mergedNarrowestAnnotationWins" labels
            SnapshotScenario(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                props =
                                    listOf(
                                        parentOptionalProp(
                                            name = "message",
                                            visibility = CopyVisibility.INTERNAL,
                                        ),
                                    ),
                            ),
                            childClass(
                                name = "Failure",
                                parent = classNameOf("Source"),
                                props = listOf(parentOptionalProp("message")),
                            ),
                        ),
                ),
            ),
    )
