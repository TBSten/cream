package me.tbsten.cream.test.copyFrom

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class FunNameTest :
    FreeSpec({
        "funName にトークンを使うと、コピー先の名前を含むコピー関数が生成される" {
            FunNameSrc("x").buildFunNameDst(extra = 1) shouldBe
                FunNameDst(
                    shared = "x",
                    extra = 1,
                )
        }
    })
