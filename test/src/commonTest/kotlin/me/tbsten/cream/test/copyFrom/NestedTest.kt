package me.tbsten.cream.test.copyFrom

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class NestedTest :
    FreeSpec({
        "別のクラスを型に持つプロパティの値がそのまま引き継がれる" {
            val parent =
                ParentClass(
                    name = "parent",
                    value = 100,
                )
            val source = NestedSource(parent)
            val target: NestedTarget = source.copyToNestedTarget(newProperty = "new")

            target shouldBe
                NestedTarget(
                    parent = parent,
                    newProperty = "new",
                )
        }
    })
