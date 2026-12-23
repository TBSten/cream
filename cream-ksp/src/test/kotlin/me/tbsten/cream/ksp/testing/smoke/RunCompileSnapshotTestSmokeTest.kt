package me.tbsten.cream.ksp.testing.smoke

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.TypeSpec
import com.tschuchort.compiletesting.KotlinCompilation
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import me.tbsten.cream.CopyTo
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.testing.compile.CreamCompilationResult
import me.tbsten.cream.ksp.testing.compile.generatedSourceText
import me.tbsten.cream.ksp.testing.compile.runCompileSnapshotTest
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.clazz
import me.tbsten.cream.ksp.testing.poet.dataClass

/**
 * Smoke test for [runCompileSnapshotTest]: proves the snapshot wrapper actually compiles a KotlinPoet
 * [FileSpec] input through cream's KSP processor, exposes the [CreamCompilationResult] to `assertions`,
 * and returns it. Complements [CreamCompilationSmokeTest], which covers the lower-level
 * `compileWithCream`. The golden it writes (`Input` / `KSP options` / `Output:*` facets) is generated
 * with `-Dcream.snapshot.update=true` like every other snapshot.
 */
internal class RunCompileSnapshotTestSmokeTest :
    FreeSpec({
        "compiles a @CopyTo FileSpec, exposes the result to assertions, and returns it" {
            var observed: CreamCompilationResult? = null

            val result =
                runCompileSnapshotTest(
                    input = copyToInput(),
                    options = CreamOptions.default,
                    assertions = { compiled ->
                        withClue(compiled.messages) {
                            compiled.exitCode shouldBe KotlinCompilation.ExitCode.OK
                        }
                        withClue("generated:\n${compiled.generatedSourceText()}") {
                            compiled.generatedSourceText() shouldContain "copyToTarget"
                        }
                        observed = compiled
                    },
                )

            observed shouldBe result
            result.exitCode shouldBe KotlinCompilation.ExitCode.OK
        }
    })

private const val InputPackage = "smoke.compile"

private fun copyToInput(): FileSpec =
    FileSpec
        .builder(
            packageName = InputPackage,
            fileName = "Input",
        ).addType(sourceClass())
        .addType(targetClass())
        .build()

private fun sourceClass(): TypeSpec =
    clazz(
        name = "Source",
        Prop("shared"),
        modifiers = listOf(KModifier.DATA),
        annotations =
            listOf(
                AnnotationSpec
                    .builder(CopyTo::class)
                    .addMember(
                        "%T::class",
                        ClassName(
                            packageName = InputPackage,
                            "Target",
                        ),
                    ).build(),
            ),
    )

private fun targetClass(): TypeSpec =
    dataClass(
        name = "Target",
        Prop("shared"),
        Prop(
            name = "extra",
            type = INT,
        ),
    )
