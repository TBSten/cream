package me.tbsten.cream.test.copyFrom

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class TypeAliasTest :
    FreeSpec({
        "typealias を指定しても、実際のクラス名のコピー関数が生成され、そのクラスのインスタンスが返る" {
            // Note: SourceModelAlias is just a type alias for SourceModel.
            val sourceModel: SourceModelAlias = SourceModel(value = "test-value")

            // Note: Function name is based on the actual type (TargetModel), not the alias
            val targetModel: TargetModelAlias = sourceModel.copyToTargetModel()

            targetModel.value shouldBe "test-value"

            targetModel.shouldBeInstanceOf<TargetModel>()
        }

        "typealias 型の変数からコピーしても、プロパティの値がコピー元と等しい" {
            val original: SourceModelAlias = SourceModel(value = "original-value")
            val copied: TargetModelAlias = original.copyToTargetModel()

            copied.value shouldBe original.value
        }
    })
