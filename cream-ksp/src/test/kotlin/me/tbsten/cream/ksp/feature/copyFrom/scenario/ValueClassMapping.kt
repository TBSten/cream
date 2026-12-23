package me.tbsten.cream.ksp.feature.copyFrom.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.INT
import me.tbsten.cream.CopyFrom
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.plusDeclarations
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios
import me.tbsten.cream.ksp.testing.poet.valueClass

/**
 * Automatic value class mapping (issue #21, opt-in via `cream.autoValueClassMapping`) through `@CopyFrom`: wrap / unwrap
 * defaults for a name-matched property whose type differs only by a `value class` wrapper, the
 * type-mismatch case that pins when NO conversion happens (the parameter stays required), plus
 * the `@CopyFrom`-specific `.Map` (target-parameter side) and `.Exclude` (target-parameter side)
 * interactions. The full core semantics matrix (nullability, chains, typealias, visibility,
 * direction determinism) is pinned once in CopyToSnapshotTest's family — the conversion core is
 * annotation-independent. The first declaration is the annotated target, mirroring
 * `copyFrom(...)` in Utils.kt.
 */
internal fun valueClassMappingScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        // String -> DomainId(value: String): id gets `= DomainId(this.id)`.
        "wrapIntoValueClass" labels
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = classNameOf("DomainId"),
                        ),
                        Prop("name"),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop("id"),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
        // DomainId(value: String) -> String: id gets `= this.id.value`.
        "unwrapFromValueClass" labels
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop("id"),
                        Prop("name"),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "id",
                            type = classNameOf("DomainId"),
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
        // Source `id: Int` vs DomainId(value: String): underlying type mismatch, id stays required.
        "underlyingTypeMismatch" labels
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = classNameOf("DomainId"),
                        ),
                        Prop("name"),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "id",
                            type = INT,
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
        // @CopyFrom.Map("rawId") on the target parameter renames AND the types differ by the value
        // class: the `.Map` resolution converts too, `id: DomainId = DomainId(this.rawId)`.
        "mapRenamedWrap" labels
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = classNameOf("DomainId"),
                            paramAnnotation = mapAnno("rawId"),
                        ),
                        Prop("name"),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop("rawId"),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
        // @CopyFrom.Exclude wins over the conversion: id stays required, no default, and NO
        // "@Exclude ... has no effect" warning (suppressing a conversion default IS effective).
        "excludeSuppressesConversion" labels
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = classNameOf("DomainId"),
                            paramAnnotation = EXCLUDE,
                        ),
                        Prop("name"),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop("id"),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
    )
