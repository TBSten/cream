package me.tbsten.cream.test.copyToChildren

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class VisibilityTest :
    FreeSpec({
        "public と internal のプロパティの値が、どちらも別の子へ引き継がれる" {
            val source =
                VisibilityChild1(
                    publicProp = "public",
                    internalProp = "internal",
                )
            val target: VisibilityChild2 = source.copyToVisibilityChild2(newProperty = "new")

            target shouldBe
                VisibilityChild2(
                    publicProp = "public",
                    internalProp = "internal",
                    newProperty = "new",
                )
        }
    })
