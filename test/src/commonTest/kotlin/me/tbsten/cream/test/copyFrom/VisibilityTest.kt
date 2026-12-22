package me.tbsten.cream.test.copyFrom

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class VisibilityTest :
    FreeSpec({
        "コピー先に無い internal・private のプロパティがあっても、public のプロパティの値が引き継がれる" {
            val source =
                VisibilitySource(
                    publicProp = "public",
                    internalProp = 42,
                    privateProp = true,
                )
            val target: VisibilityTarget = source.copyToVisibilityTarget(newProperty = "new")

            target shouldBe
                VisibilityTarget(
                    publicProp = "public",
                    newProperty = "new",
                )
        }
    })
