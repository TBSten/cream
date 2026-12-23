package me.tbsten.cream.ksp.testing.compile

import com.squareup.kotlinpoet.FileSpec
import io.kotest.core.test.TestScope
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.testing.kotlincodelikestring.cream.toKspConfigString
import me.tbsten.cream.ksp.testing.snapshot.SnapshotFacetBuilder
import me.tbsten.cream.ksp.testing.snapshot.assertMatchesSnapshot

/**
 * cream の KSP プロセッサで [inputs] を実コンパイルし、その結果を 1 つの golden に snapshot する。facet:
 * - `Input:<file>`             : 入力ソース（[FileSpec] ごと）
 * - `KSP options`              : [options] を `ksp { arg(...) }` 形式で
 * - `Output:ExitCode`          : コンパイルの終了コード
 * - `Output:Console`           : 正規化したコンパイラ / KSP 出力（[normalizedCompilerOutput]）
 * - `Output:Generated sources` : 生成された全ソースを連結（[generatedSourceText]）
 *
 * [additionalFacets] で facet を追加できる。[CreamCompilationResult] を返すので、コンパイル結果への
 * 追加検証は呼び出し側で行える。
 */
internal inline fun TestScope.runCompileSnapshotTest(
    inputs: List<FileSpec>,
    options: CreamOptions,
    crossinline additionalFacets: SnapshotFacetBuilder.(CreamCompilationResult) -> Unit = { /* 上の facet だけで足りるテストが大半 */ },
): CreamCompilationResult {
    val compileResult =
        compileWithCream(options = options.toKspArgs()) {
            inputs.forEach { input ->
                "${input.name}.kt" source input.toString()
            }
        }

    assertMatchesSnapshot {
        inputs.forEach { input ->
            "Input:${input.name}" facetOf input.toString()
        }
        "KSP options" facetOf options.toKspConfigString()
        "Output:ExitCode" facetOf compileResult.exitCode.name
        "Output:Console" facetOf compileResult.normalizedCompilerOutput()
        "Output:Generated sources" facetOf compileResult.generatedSourceText()
        additionalFacets(compileResult)
    }

    return compileResult
}

/** 単一入力版の [runCompileSnapshotTest]。golden との比較のあとに [assertions] で追加検証をする。 */
internal inline fun TestScope.runCompileSnapshotTest(
    input: FileSpec,
    options: CreamOptions,
    assertions: (CreamCompilationResult) -> Unit,
    crossinline additionalFacets: SnapshotFacetBuilder.(CreamCompilationResult) -> Unit = { /* 標準の facet だけで足りるテストが大半 */ },
): CreamCompilationResult =
    runCompileSnapshotTest(
        inputs = listOf(input),
        options = options,
        additionalFacets = additionalFacets,
    ).also(assertions)
