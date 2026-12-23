package me.tbsten.cream.test.combineFrom

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class OverlapTest :
    FreeSpec({
        "同名プロパティが複数のコピー元にあるとき、最後のコピー元の値が使われる" {
            val sourceA =
                OverlapSourceA(
                    shared = "from A",
                    uniqueA = "unique A",
                )
            val sourceB =
                OverlapSourceB(
                    shared = "from B",
                    uniqueB = 42,
                )

            val result: OverlapTarget =
                sourceA.copyToOverlapTarget(
                    overlapSourceB = sourceB,
                )

            result.shared shouldBe "from B"
            result.uniqueA shouldBe "unique A"
            result.uniqueB shouldBe 42
        }

        "同名プロパティが複数のコピー元にあっても、引数で渡した値が優先される" {
            val sourceA =
                OverlapSourceA(
                    shared = "from A",
                    uniqueA = "unique A",
                )
            val sourceB =
                OverlapSourceB(
                    shared = "from B",
                    uniqueB = 42,
                )

            val result: OverlapTarget =
                sourceA.copyToOverlapTarget(
                    overlapSourceB = sourceB,
                    shared = "explicitly set",
                )

            result.shared shouldBe "explicitly set"
            result.uniqueA shouldBe "unique A"
            result.uniqueB shouldBe 42
        }
    })
