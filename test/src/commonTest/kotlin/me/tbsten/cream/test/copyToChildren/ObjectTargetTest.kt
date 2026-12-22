package me.tbsten.cream.test.copyToChildren

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class ObjectTargetTest :
    FreeSpec({
        "コピー先の子が data object のとき、その object が返る" {
            val source = EmptyChild1
            val target: EmptyChild2 = source.copyToEmptyChild2()

            target shouldBe EmptyChild2
        }
    })
