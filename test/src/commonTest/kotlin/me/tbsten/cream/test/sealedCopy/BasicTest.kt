package me.tbsten.cream.test.sealedCopy

import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldNotBeSameInstanceAs

class BasicTest :
    FreeSpec({
        "sealed 型のまま copy すると、subtype を保って共通プロパティだけが更新される" {
            val loading: BasicState =
                BasicState.Loading(
                    sessionId = "abc",
                    attempt = 1,
                )
            val updated = loading.copy(attempt = 2)

            updated shouldBe
                BasicState.Loading(
                    sessionId = "abc",
                    attempt = 2,
                )
        }

        "引数なしの copy は、元と等しい値を返す" {
            val success: BasicState =
                BasicState.Success(
                    sessionId = "abc",
                    attempt = 1,
                    payload = "hi",
                )

            val updated = success.copy()

            updated shouldBe success
        }

        "異なる subtype をまとめて copy しても、それぞれの subtype と固有のプロパティが保たれる" {
            val states: List<BasicState> =
                listOf(
                    BasicState.Loading(
                        sessionId = "a",
                        attempt = 1,
                    ),
                    BasicState.Success(
                        sessionId = "b",
                        attempt = 2,
                        payload = "x",
                    ),
                )

            val updated = states.map { it.copy(sessionId = "z") }

            // Each branch must round-trip through *its own* data class .copy(), not
            // collapse to a single supertype instance.
            updated shouldBe
                listOf(
                    BasicState.Loading(
                        sessionId = "z",
                        attempt = 1,
                    ),
                    BasicState.Success(
                        sessionId = "z",
                        attempt = 2,
                        payload = "x",
                    ),
                )
        }

        "data class の copy は、元と等しい別のインスタンスを返す" {
            val loading =
                BasicState.Loading(
                    sessionId = "abc",
                    attempt = 1,
                )

            val updated = loading.copy()

            // data class .copy() always allocates — sanity-check that we're delegating
            // and not accidentally returning `this`.
            updated shouldBe loading
            withClue("copy() must not return the same instance") {
                loading shouldNotBeSameInstanceAs updated
            }
        }
    })
