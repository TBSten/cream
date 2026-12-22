package me.tbsten.cream.test.combineTo

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class TypeAliasTest :
    FreeSpec({
        "typealias を指定しても、実際のクラス名の combine 関数が生成され、そのクラスのインスタンスが返る" {
            // Note: Typealiases are just alternative names for the same types.
            val sourceA: SourceAWithAlias = SourceA(propA = "value-a")
            val sourceB: SourceBWithAlias = SourceB(propB = 42)

            // Note: Function name and parameter names are based on the actual type (CombinedTarget, SourceB), not the alias
            val combined: CombinedTargetAlias =
                sourceA.copyToCombinedTarget(
                    sourceB = sourceB,
                    extra = "extra-value",
                )

            combined.propA shouldBe "value-a"
            combined.propB shouldBe 42
            combined.extra shouldBe "extra-value"

            combined.shouldBeInstanceOf<CombinedTarget>()
        }

        "typealias 型の変数から combine しても、プロパティの値がそれぞれのコピー元と等しい" {
            val sourceA: SourceAWithAlias = SourceA(propA = "test-prop-a")
            val sourceB: SourceBWithAlias = SourceB(propB = 100)

            val combined: CombinedTargetAlias =
                sourceA.copyToCombinedTarget(
                    sourceB = sourceB,
                    extra = "test-extra",
                )

            combined.propA shouldBe sourceA.propA
            combined.propB shouldBe sourceB.propB
        }
    })
