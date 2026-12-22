package me.tbsten.cream.test.combineTo

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class FunNameTest :
    FreeSpec({
        "funName にトークンを使うと、コピー先の名前を含む combine 関数が生成される" {
            FunNameSrc("x").toFunNameDst(extra = 1) shouldBe
                FunNameDst(
                    a = "x",
                    extra = 1,
                )
        }
    })
