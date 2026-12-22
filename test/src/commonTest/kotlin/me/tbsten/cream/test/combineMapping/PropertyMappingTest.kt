package me.tbsten.cream.test.combineMapping

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class PropertyMappingTest :
    FreeSpec({
        "CombineMapping.Map で対応付けた、名前の異なるプロパティに値が引き継がれる" {
            val libA =
                LibAModel(
                    nameA = "SourceNameA",
                    valueA = 42,
                )
            val libB =
                LibBModel(
                    nameB = "SourceNameB",
                    valueB = 2.71,
                )

            val result: RenamedTargetModel =
                libA.copyToRenamedTargetModel(
                    libBModel = libB,
                    extra = "Extra",
                )

            val expected =
                RenamedTargetModel(
                    targetNameA = "SourceNameA",
                    targetValueA = 42,
                    targetNameB = "SourceNameB",
                    targetValueB = 2.71,
                    extra = "Extra",
                )

            result shouldBe expected
        }

        "CombineMapping.Map で対応付けた引数でも、渡した値が優先される" {
            val libA =
                LibAModel(
                    nameA = "SourceNameA",
                    valueA = 42,
                )
            val libB =
                LibBModel(
                    nameB = "SourceNameB",
                    valueB = 2.71,
                )

            val result: RenamedTargetModel =
                libA.copyToRenamedTargetModel(
                    libBModel = libB,
                    targetNameA = "Overridden",
                    targetValueB = 999.0,
                    extra = "Extra",
                )

            val expected =
                RenamedTargetModel(
                    targetNameA = "Overridden",
                    targetValueA = 42,
                    targetNameB = "SourceNameB",
                    targetValueB = 999.0,
                    extra = "Extra",
                )

            result shouldBe expected
        }
    })
