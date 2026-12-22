package me.tbsten.cream.test.copyToChildren

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class NestedTest :
    FreeSpec({
        "別のクラスを型に持つプロパティの値が、別の子へそのまま引き継がれる" {
            val parent =
                ParentClass(
                    name = "test",
                    value = 100,
                )
            val source =
                NestedChild1(
                    parent = parent,
                    name = "test name",
                )
            val target: NestedChild2 = source.copyToNestedChild2(value = 0)

            target shouldBe
                NestedChild2(
                    parent = parent,
                    value = 0,
                )
        }
    })
