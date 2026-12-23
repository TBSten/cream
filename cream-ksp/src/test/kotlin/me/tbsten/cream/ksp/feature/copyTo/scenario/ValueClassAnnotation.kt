package me.tbsten.cream.ksp.feature.copyTo.scenario

import com.squareup.kotlinpoet.ANY
import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeAliasSpec
import me.tbsten.cream.CopyTo
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.generator.clazz.GeneratedPackage
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.inputFileSpec
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.plusDeclarations
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios
import me.tbsten.cream.ksp.testing.poet.valueClass

/** How `@CopyTo.Map` / `@CopyTo.Exclude` interact with the conversion. */
internal fun valueClassAnnotationScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        // @CopyTo.Map renames rawId -> id AND the types differ by the value class: the `.Map`
        // resolution converts too, `id: DomainId = DomainId(this.rawId)`.
        "mapRenamedWrap" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "rawId",
                            paramAnnotation = mapAnno("id"),
                        ),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = DOMAIN_ID,
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
        // @CopyTo.Exclude wins over the conversion: id stays required, no default, and NO
        // "@Exclude ... has no effect" warning (suppressing a conversion default IS effective).
        "excludeSuppressesConversion" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "id",
                            paramAnnotation = EXCLUDE,
                        ),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = DOMAIN_ID,
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
    )
