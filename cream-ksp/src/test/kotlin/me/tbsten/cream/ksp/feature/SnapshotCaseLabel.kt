package me.tbsten.cream.ksp.feature

import me.tbsten.cream.ksp.testing.generator.GeneratorValue

/**
 * snapshot テストの case 名にする label。case 名は golden のファイル名になるので、label の無い値は受け付けない。
 *
 * @throws UnlabeledSnapshotCaseException label が無いとき。
 */
internal fun GeneratorValue<*>.labelOrThrow(): String = label ?: throw UnlabeledSnapshotCaseException(snapshotCase = this)

/** [snapshotCase] に label が無く、golden のファイル名を決められない。 */
internal class UnlabeledSnapshotCaseException(
    val snapshotCase: GeneratorValue<*>,
) : IllegalStateException(
        "The snapshot case `${snapshotCase.value}` has no label. " +
            "The label becomes the test name and the golden file name, so the case cannot be compared without it. " +
            "Register the case with a label, as in `\"label\" case value`.",
    )
