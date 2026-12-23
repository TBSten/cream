package me.tbsten.cream.test.combineTo

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class OverlapTest :
    FreeSpec({
        "同名プロパティが複数のコピー元にあるとき、最後のコピー元の値が使われる" {
            val sourceA =
                OverlapSourceA(
                    sharedProperty = "from A",
                    uniqueA = 42,
                )
            val sourceB =
                OverlapSourceB(
                    sharedProperty = "from B",
                    uniqueB = true,
                )

            val result: OverlapTarget =
                sourceA.copyToOverlapTarget(
                    overlapSourceB = sourceB,
                )

            val expected =
                OverlapTarget(
                    sharedProperty = "from B", // SourceB is prioritized for overlapping properties
                    uniqueA = 42,
                    uniqueB = true,
                )

            result shouldBe expected
        }

        "同名プロパティが複数のコピー元にあっても、引数で渡した値が優先される" {
            val sourceA =
                OverlapSourceA(
                    sharedProperty = "from A",
                    uniqueA = 42,
                )
            val sourceB =
                OverlapSourceB(
                    sharedProperty = "from B",
                    uniqueB = true,
                )

            val result =
                sourceA.copyToOverlapTarget(
                    overlapSourceB = sourceB,
                    sharedProperty = "overridden",
                    uniqueA = 42,
                    uniqueB = true,
                )

            val expected =
                OverlapTarget(
                    sharedProperty = "overridden",
                    uniqueA = 42,
                    uniqueB = true,
                )

            result shouldBe expected
        }
    })
