package me.tbsten.cream.ksp.testing.snapshot

import io.kotest.assertions.fail
import io.kotest.assertions.withClue
import io.kotest.core.test.TestScope
import io.kotest.core.test.parents
import io.kotest.matchers.shouldBe
import java.io.File

/**
 * Run with `-Dcream.snapshot.update=true` to (re-)generate snapshot files.
 */
private val updateSnapshots: Boolean
    get() =
        System.getProperty("cream.snapshot.update")?.equals(
            other = "true",
            ignoreCase = true,
        ) == true

private val snapshotRoot: File by lazy { File("src/test/resources/snapshots").apply { mkdirs() } }

/**
 * Map a dotted snapshot [name] to its golden file path relative to [snapshotRoot].
 *
 * The first `.` is the test-class/test-case boundary and becomes a directory
 * separator, giving the `<TestName>/<testCase>.md` layout:
 *
 * - `"BasicSnapshotTest.copyTo"` → `BasicSnapshotTest/copyTo.md`
 * - `"CopyToDiagnosticTest.enumTarget.output"` → `CopyToDiagnosticTest/enumTarget.output.md`
 *
 * Only the first `.` is rewritten, so dotted suffixes/variants in the test case
 * (`.output`, `.default`, …) stay part of the file name. An `edgeCase` segment is
 * expressed with a `/` in [name] and survives verbatim. The convention is to group
 * edge cases under the test directory:
 *
 * - `"<TestName>.edgeCase/<case>"` → `<TestName>/edgeCase/<case>.md`
 *
 * (`replaceFirst` here is the literal `String` overload, so the `.` is a literal dot,
 * not a regex wildcard.)
 */
private fun snapshotRelativePath(name: String): String {
    val path =
        name.replaceFirst(
            oldValue = ".",
            newValue = "/",
        )
    return "$path.md"
}

/**
 * Compare a Markdown golden snapshot against the facets declared in [block].
 *
 * The golden file lives under `src/test/resources/snapshots/` in a per-test-class
 * directory derived from [name]: the first `.` separates the test class from the
 * test case and becomes a directory boundary. So `"MyTest.scenario"` resolves to
 * `snapshots/MyTest/scenario.md` (see [snapshotRelativePath]). Edge-case scenarios
 * embed an `edgeCase` path segment in [name], e.g. `"MyTest.edgeCase/scenario"` →
 * `snapshots/MyTest/edgeCase/scenario.md`.
 *
 * Every captured value is a facet — there is no special "main" content. Each facet
 * becomes a `## <facet name>` section in declaration order, followed by a single
 * fenced code block. Fence lengths are computed per section so embedded backtick
 * runs (e.g. cream emits KDoc with ` ```kt ... ``` ` examples) never collide with
 * the wrapping. Comparison is whole-file (headings + fences included), so any drift
 * in the wrapping itself is also caught.
 *
 * ```kt
 * assertMatchesSnapshot("MyTest.scenario") {
 *     "Output" facetOf result.generatedSourceText()
 *     "Input" facetOf source
 *     facet("Compiler messages", result.messages, lang = "text")
 * }
 * ```
 *
 * At least one facet is required. The infix [SnapshotFacetBuilder.facetOf] form
 * defaults `lang` to `"kt"`; use [SnapshotFacetBuilder.facet] to pick a different
 * fence language.
 */
internal fun assertMatchesSnapshot(
    name: String,
    block: SnapshotFacetBuilder.() -> Unit,
) {
    val facets = SnapshotFacetBuilderImpl().apply(block).build()
    if (facets.isEmpty()) throw SnapshotWithoutFacetException(snapshotName = name)

    val file =
        File(
            snapshotRoot,
            snapshotRelativePath(name),
        )
    val actual = renderFacets(facets)
    if (updateSnapshots) {
        updateSnapshotFile(
            file = file,
            actual = actual,
        )
    } else {
        compareWithSnapshotFile(
            file = file,
            actual = actual,
        )
    }
}

private fun updateSnapshotFile(
    file: File,
    actual: String,
) {
    // An unchanged golden is left alone, so an update run only touches the files it really changes.
    if (file.exists() && file.readText() == actual) return

    file.parentFile.mkdirs()
    file.writeText(actual)
}

private fun compareWithSnapshotFile(
    file: File,
    actual: String,
) {
    if (file.exists()) {
        withClue(
            """
            Snapshot mismatch for ${file.path}
            Run with -Dcream.snapshot.update=true to update.
            """.trimIndent(),
        ) {
            actual shouldBe file.readText()
        }
    } else {
        fail(
            buildString {
                appendLine("Snapshot file not found: ${file.path}")
                appendLine("Run with -Dcream.snapshot.update=true to create it.")
                appendLine("Actual content:")
                append(actual)
            },
        )
    }
}

/**
 * [TestScope] convenience: derive the snapshot [name] from the running test, so callers inside a
 * `test("...") { }` block need not repeat it. The path is `<SpecName>/<testName>.md` — the spec's
 * simple name becomes the directory (first `.` boundary), the test name the file. An optional
 * [nameSuffix] appends a `/`-separated segment (e.g. a facet variant).
 *
 * Note: use `testCase.name.name` (the `TestName`'s string), not the `TestName` object whose
 * `toString()` is `TestName(name=..., focus=..., ...)` and would leak into the file name.
 */
internal fun TestScope.assertMatchesSnapshot(
    nameSuffix: String? = null,
    block: SnapshotFacetBuilder.() -> Unit,
) {
    val specName =
        "${testCase.spec::class.simpleName ?: "Unknown Test Spec"}/" +
            testCase.parents().joinToString(separator = "/") { it.name.name }
    assertMatchesSnapshot(
        name = "$specName/${testCase.name.name}${nameSuffix?.let { "/$it" } ?: ""}",
        block = block,
    )
}

/**
 * Builder for the facets block of [assertMatchesSnapshot]. Each facet becomes a
 * `## <name>` section in the golden file, in declaration order.
 */
internal interface SnapshotFacetBuilder {
    /**
     * Add a facet whose fence language is `kt`. Equivalent to `facet(this, content)`.
     * Use the long form [facet] when a non-Kotlin language is needed.
     */
    infix fun String.facetOf(content: String)

    /** Add a facet with an explicit fence language (e.g. `"text"`, `"properties"`). */
    fun facet(
        name: String,
        content: String,
        lang: String = "kt",
    )
}

private class SnapshotFacetBuilderImpl : SnapshotFacetBuilder {
    private val facets = mutableListOf<Facet>()

    override infix fun String.facetOf(content: String) {
        facets +=
            Facet(
                name = this,
                content = content,
                lang = "kt",
            )
    }

    override fun facet(
        name: String,
        content: String,
        lang: String,
    ) {
        facets +=
            Facet(
                name = name,
                content = content,
                lang = lang,
            )
    }

    fun build(): List<Facet> = facets.toList()
}

private data class Facet(
    val name: String,
    val content: String,
    val lang: String,
)

private fun renderFacets(facets: List<Facet>): String =
    buildString {
        for ((index, facet) in facets.withIndex()) {
            if (0 < index) append('\n')
            append("## ").append(facet.name).append("\n\n")
            append(
                renderFencedBlock(
                    content = facet.content,
                    lang = facet.lang,
                ),
            ).append('\n')
        }
    }

/**
 * Wrap [content] in a fenced Markdown code block. To stay correct when the body
 * itself contains backtick runs (e.g. cream emits KDoc with embedded
 * ` ```kt ` examples), the outer fence is one backtick longer than the longest
 * backtick run inside the body, with a minimum of 3.
 */
private fun renderFencedBlock(
    content: String,
    lang: String,
): String {
    val trimmed = content.trimEnd()
    val longestInternalRun =
        Regex("`+").findAll(trimmed).maxOfOrNull { it.value.length } ?: 0
    val fence = "`".repeat((longestInternalRun + 1).coerceAtLeast(3))
    return buildString {
        append(fence)
        append(lang)
        append('\n')
        append(trimmed)
        append('\n')
        append(fence)
    }
}
