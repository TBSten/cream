package me.tbsten.cream.test.combineFrom

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class FunNameTest :
    FreeSpec({
        "funName にトークンを使うと、コピー先の名前を含む combine 関数が生成される" {
            FunNameA("x").buildFunNameDst(
                funNameB = FunNameB(1),
                extra = 2L,
            ) shouldBe
                FunNameDst(
                    a = "x",
                    b = 1,
                    extra = 2L,
                )
        }
    })
