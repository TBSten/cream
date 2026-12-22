package me.tbsten.cream.test.combineMapping

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class OverlapTest :
    FreeSpec({
        "同名プロパティが複数のコピー元にあるとき、最後のコピー元の値が使われる" {
            val libD =
                LibDModel(
                    sharedName = "FromD",
                    specificD = "ValueD",
                )
            val libE =
                LibEModel(
                    sharedName = "FromE", // This should take precedence
                    specificE = 100,
                )

            val result: OverlapTargetModel =
                libD.copyToOverlapTargetModel(
                    libEModel = libE,
                )

            val expected =
                OverlapTargetModel(
                    sharedName = "FromE", // Last source (LibE) takes precedence
                    valueA = "ValueD", // Mapped from specificD
                    valueB = 100, // Mapped from specificE
                )

            result shouldBe expected
        }

        "同名プロパティが複数のコピー元にあっても、引数で渡した値が優先される" {
            val libD =
                LibDModel(
                    sharedName = "FromD",
                    specificD = "ValueD",
                )
            val libE =
                LibEModel(
                    sharedName = "FromE",
                    specificE = 100,
                )

            val result: OverlapTargetModel =
                libD.copyToOverlapTargetModel(
                    libEModel = libE,
                    sharedName = "Overridden",
                )

            val expected =
                OverlapTargetModel(
                    sharedName = "Overridden",
                    valueA = "ValueD",
                    valueB = 100,
                )

            result shouldBe expected
        }
    })
