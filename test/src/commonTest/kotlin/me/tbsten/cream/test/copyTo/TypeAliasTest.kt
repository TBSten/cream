package me.tbsten.cream.test.copyTo

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class TypeAliasTest :
    FreeSpec({
        "typealias を指定しても、実際のクラス名のコピー関数が生成され、そのクラスのインスタンスが返る" {
            // Note: DomainModelAlias is just a type alias for DomainModel.
            val domainModel: DomainModelAlias = DomainModel(id = "test-id-123")

            // Note: Function name is based on the actual type (DataModel), not the alias
            val dataModel: DataModelAlias = domainModel.copyToDataModel()

            dataModel.id shouldBe "test-id-123"

            dataModel.shouldBeInstanceOf<DataModel>()
        }

        "typealias 型の変数からコピーしても、プロパティの値がコピー元と等しい" {
            val original: DomainModelAlias = DomainModel(id = "original-id")
            val copied: DataModelAlias = original.copyToDataModel()

            copied.id shouldBe original.id
        }
    })
