package me.tbsten.cream.test.combineFrom

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class MultiSourceTest :
    FreeSpec({
        "4 つのコピー元のプロパティの値が、1 つのコピー先にまとまる" {
            val sourceA = MultiSourceA(propertyA = "A")
            val sourceB = MultiSourceB(propertyB = 42)
            val sourceC = MultiSourceC(propertyC = true)
            val sourceD = MultiSourceD(propertyD = 3.14)

            val result: MultiSourceTarget =
                sourceA.copyToMultiSourceTarget(
                    multiSourceB = sourceB,
                    multiSourceC = sourceC,
                    multiSourceD = sourceD,
                    extraProperty = "extra",
                )

            result.propertyA shouldBe "A"
            result.propertyB shouldBe 42
            result.propertyC shouldBe true
            result.propertyD shouldBe 3.14
            result.extraProperty shouldBe "extra"
        }

        "4 つのどのコピー元のプロパティでも、引数で渡した値が優先される" {
            val sourceA = MultiSourceA(propertyA = "A")
            val sourceB = MultiSourceB(propertyB = 42)
            val sourceC = MultiSourceC(propertyC = true)
            val sourceD = MultiSourceD(propertyD = 3.14)

            val result: MultiSourceTarget =
                sourceA.copyToMultiSourceTarget(
                    multiSourceB = sourceB,
                    multiSourceC = sourceC,
                    multiSourceD = sourceD,
                    propertyA = "Overridden",
                    propertyB = 100,
                    propertyC = false,
                    propertyD = 2.71,
                    extraProperty = "extra",
                )

            result.propertyA shouldBe "Overridden"
            result.propertyB shouldBe 100
            result.propertyC shouldBe false
            result.propertyD shouldBe 2.71
            result.extraProperty shouldBe "extra"
        }
    })
