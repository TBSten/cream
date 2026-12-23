package me.tbsten.cream.test.combineMapping

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class FunNameTest :
    FreeSpec({
        "funName にトークンを使うと、コピー先の名前を含む combine 関数が生成される" {
            FunNameCmA("x").toFunNameCmDst(
                funNameCmB = FunNameCmB(1),
                extra = 2L,
            ) shouldBe
                FunNameCmDst(
                    a = "x",
                    b = 1,
                    extra = 2L,
                )
        }
    })
