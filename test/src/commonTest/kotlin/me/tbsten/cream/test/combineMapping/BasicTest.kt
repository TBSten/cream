package me.tbsten.cream.test.combineMapping

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class BasicTest :
    FreeSpec({
        "2 つのコピー元のプロパティの値が、1 つのコピー先にまとまる" {
            val libA =
                LibAModel(
                    nameA = "NameA",
                    valueA = 100,
                )
            val libB =
                LibBModel(
                    nameB = "NameB",
                    valueB = 3.14,
                )

            val result: CombinedModel =
                libA.copyToCombinedModel(
                    libBModel = libB,
                    extraProperty = "Extra",
                )

            val expected =
                CombinedModel(
                    nameA = "NameA",
                    valueA = 100,
                    nameB = "NameB",
                    valueB = 3.14,
                    extraProperty = "Extra",
                )

            result shouldBe expected
        }

        "どちらのコピー元のプロパティでも、引数で渡した値が優先される" {
            val libA =
                LibAModel(
                    nameA = "NameA",
                    valueA = 100,
                )
            val libB =
                LibBModel(
                    nameB = "NameB",
                    valueB = 3.14,
                )

            val result: CombinedModel =
                libA.copyToCombinedModel(
                    libBModel = libB,
                    nameA = "OverriddenNameA",
                    valueB = 9.99,
                    extraProperty = "Extra",
                )

            val expected =
                CombinedModel(
                    nameA = "OverriddenNameA",
                    valueA = 100,
                    nameB = "NameB",
                    valueB = 9.99,
                    extraProperty = "Extra",
                )

            result shouldBe expected
        }
    })
