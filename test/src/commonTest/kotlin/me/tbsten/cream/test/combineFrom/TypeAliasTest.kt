package me.tbsten.cream.test.combineFrom

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class TypeAliasTest :
    FreeSpec({
        "typealias を指定しても、実際のクラス名の combine 関数が生成され、そのクラスのインスタンスが返る" {
            // Note: Typealiases are just alternative names for the same types.
            val sourceX: SourceXAlias = SourceX(propX = "x-value")
            val sourceY: SourceYAlias = SourceY(propY = 99)

            // Note: Function name and parameter names are based on the actual type (CombinedResult, SourceY), not the alias
            val result: CombinedResultAlias =
                sourceX.copyToCombinedResult(
                    sourceY = sourceY,
                    extraProp = "extra",
                )

            result.propX shouldBe "x-value"
            result.propY shouldBe 99
            result.extraProp shouldBe "extra"

            result.shouldBeInstanceOf<CombinedResult>()
        }

        "typealias 型の変数から combine しても、プロパティの値がそれぞれのコピー元と等しい" {
            val sourceX: SourceXAlias = SourceX(propX = "test-x")
            val sourceY: SourceYAlias = SourceY(propY = 200)

            val result: CombinedResultAlias =
                sourceX.copyToCombinedResult(
                    sourceY = sourceY,
                    extraProp = "test-extra",
                )

            result.propX shouldBe sourceX.propX
            result.propY shouldBe sourceY.propY
        }
    })
