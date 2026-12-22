package me.tbsten.cream.ksp.feature.sealedCopy

import com.tschuchort.compiletesting.KotlinCompilation
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldContainOnlyOnce
import me.tbsten.cream.ksp.testing.compile.compileWithCream
import me.tbsten.cream.ksp.testing.compile.normalizedCompilerOutput
import me.tbsten.cream.ksp.testing.snapshot.assertMatchesSnapshot

/**
 * Diagnostics for invalid `@SealedCopy` usage. The generator-driven [SealedCopySnapshotTest] only feeds
 * VALID scenarios, so misuse of `@SealedCopy.Via` (the delegate marker) has no other home. cream validates a
 * `@Via` delegate with the same strictness as the default `copy` path: every abstract property must be supplied
 * and every parameter must bind or default. A gap is a clean positioned `COMPILATION_ERROR` (never silently
 * mis-generated code — the bug behind issue #162, where a subset delegate produced an infinitely-recursing call).
 */
internal class SealedCopyInvalidUsageTest :
    FreeSpec({
        "@SealedCopy.Via の関数が受け取らない抽象プロパティがあるとき、コンパイルエラーになる" {
            val source =
                """
                package sealed.diag

                import me.tbsten.cream.SealedCopy

                @SealedCopy
                sealed interface State {
                    val id: String
                    val count: Int

                    class Custom(
                        override val id: String,
                        override val count: Int,
                    ) : State {
                        @SealedCopy.Via
                        fun cloneWith(id: String): Custom = Custom(id = id, count = this.count)
                    }
                }
                """.trimIndent()
            val result = compileWithCream(source)

            withClue(result.messages) {
                result.exitCode shouldNotBe KotlinCompilation.ExitCode.OK
                result.normalizedCompilerOutput() shouldContain "count"
            }
            assertMatchesSnapshot(name = "SealedCopyInvalidUsageTest.viaMissingAbstractProperty.output") {
                facet(
                    name = "Compiler output",
                    content = result.normalizedCompilerOutput(),
                    lang = "text",
                )
                "Input" facetOf source
            }
        }

        "@SealedCopy.Via の関数に、対応するプロパティもデフォルト値も無い引数があるとき、コンパイルエラーになる" {
            val source =
                """
                package sealed.diag

                import me.tbsten.cream.SealedCopy

                @SealedCopy
                sealed interface State {
                    val id: String

                    class Custom(
                        override val id: String,
                    ) : State {
                        @SealedCopy.Via
                        fun cloneWith(id: String, extra: Int): Custom = Custom(id = id)
                    }
                }
                """.trimIndent()
            val result = compileWithCream(source)

            withClue(result.messages) {
                result.exitCode shouldNotBe KotlinCompilation.ExitCode.OK
                result.normalizedCompilerOutput() shouldContain "extra"
            }
            assertMatchesSnapshot(name = "SealedCopyInvalidUsageTest.viaUnmappedParameterWithoutDefault.output") {
                facet(
                    name = "Compiler output",
                    content = result.normalizedCompilerOutput(),
                    lang = "text",
                )
                "Input" facetOf source
            }
        }

        "@SealedCopy.Via の関数の戻り値の型が子の型に代入できないとき、コンパイルエラーになる" {
            val source =
                """
                package sealed.diag

                import me.tbsten.cream.SealedCopy

                @SealedCopy
                sealed interface State {
                    val id: String

                    class Custom(
                        override val id: String,
                    ) : State {
                        @SealedCopy.Via
                        fun cloneWith(id: String): String = id
                    }
                }
                """.trimIndent()
            val result = compileWithCream(source)

            withClue(result.messages) {
                result.exitCode shouldNotBe KotlinCompilation.ExitCode.OK
                result.normalizedCompilerOutput() shouldContain "not assignable"
            }
            assertMatchesSnapshot(name = "SealedCopyInvalidUsageTest.viaReturnTypeNotAssignable.output") {
                facet(
                    name = "Compiler output",
                    content = result.normalizedCompilerOutput(),
                    lang = "text",
                )
                "Input" facetOf source
            }
        }

        "1 つの子に @SealedCopy.Via の関数が複数あるとき、コンパイルエラーになる" {
            val source =
                """
                package sealed.diag

                import me.tbsten.cream.SealedCopy

                @SealedCopy
                sealed interface State {
                    val id: String

                    class Custom(
                        override val id: String,
                    ) : State {
                        @SealedCopy.Via
                        fun cloneA(id: String): Custom = Custom(id = id)

                        @SealedCopy.Via
                        fun cloneB(id: String): Custom = Custom(id = id)
                    }
                }
                """.trimIndent()
            val result = compileWithCream(source)

            withClue(result.messages) {
                result.exitCode shouldNotBe KotlinCompilation.ExitCode.OK
                result.normalizedCompilerOutput() shouldContain "@SealedCopy.Via"
            }
            assertMatchesSnapshot(name = "SealedCopyInvalidUsageTest.multipleViaFunctions.output") {
                facet(
                    name = "Compiler output",
                    content = result.normalizedCompilerOutput(),
                    lang = "text",
                )
                "Input" facetOf source
            }
        }

        "@SealedCopy を重ねて付けたとき、@SealedCopy.Via のエラーは sealed 型ごとに 1 回だけ報告される" {
            val source =
                """
                package sealed.diag

                import me.tbsten.cream.SealedCopy

                @SealedCopy
                @SealedCopy(funName = "copyOrNull")
                sealed interface State {
                    val id: String
                    val count: Int

                    class Custom(
                        override val id: String,
                        override val count: Int,
                    ) : State {
                        @SealedCopy.Via
                        fun cloneWith(id: String): Custom = Custom(id = id, count = this.count)
                    }
                }
                """.trimIndent()
            val result = compileWithCream(source)

            withClue(result.messages) {
                result.exitCode shouldNotBe KotlinCompilation.ExitCode.OK
                result.normalizedCompilerOutput() shouldContainOnlyOnce "does not supply every abstract property"
            }
            assertMatchesSnapshot(name = "SealedCopyInvalidUsageTest.viaErrorReportedOncePerSealedClass.output") {
                facet(
                    name = "Compiler output",
                    content = result.normalizedCompilerOutput(),
                    lang = "text",
                )
                "Input" facetOf source
            }
        }
    })
