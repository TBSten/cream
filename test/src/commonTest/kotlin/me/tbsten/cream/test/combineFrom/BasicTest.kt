package me.tbsten.cream.test.combineFrom

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class BasicTest :
    FreeSpec({
        "2 つのコピー元のプロパティの値が、1 つのコピー先にまとまる" {
            val sourceA = SourceStateA(propertyA = "sourceA")
            val sourceB = SourceStateB(propertyB = 42)

            val result: TargetState =
                sourceA.copyToTargetState(
                    sourceStateB = sourceB,
                    propertyC = true,
                )

            val expected =
                TargetState(
                    propertyA = "sourceA",
                    propertyB = 42,
                    propertyC = true,
                )

            result shouldBe expected
        }

        "どちらのコピー元のプロパティでも、引数で渡した値が優先される" {
            val sourceA = SourceStateA(propertyA = "sourceA")
            val sourceB = SourceStateB(propertyB = 42)

            val result: TargetState =
                sourceA.copyToTargetState(
                    sourceStateB = sourceB,
                    propertyA = "overridden",
                    propertyB = 100,
                    propertyC = true,
                )

            val expected =
                TargetState(
                    propertyA = "overridden",
                    propertyB = 100,
                    propertyC = true,
                )

            result shouldBe expected
        }
    })
