package me.tbsten.cream.test.copyFrom

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class ObjectTargetTest :
    FreeSpec({
        "コピー先が data object のとき、その object が返る" {
            val source = EmptySource
            val target: EmptyTarget = source.copyToEmptyTarget()

            target shouldBe EmptyTarget
        }
    })
