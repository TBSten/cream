package me.tbsten.cream.ksp.feature.copyTo.scenario

import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun escapingScenario(propertyName: String): SnapshotScenario =
    copyTo(
        source =
            dataClass(
                name = "Source",
                Prop(propertyName),
            ),
        target =
            dataClass(
                name = "Target",
                Prop(propertyName),
            ),
    )

internal fun escapingScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "keywordProperty" labels escapingScenario(propertyName = "in"),
        "spaceInName" labels escapingScenario(propertyName = "my value"),
        "nonAsciiProperty" labels escapingScenario(propertyName = "税込金額"),
    )
