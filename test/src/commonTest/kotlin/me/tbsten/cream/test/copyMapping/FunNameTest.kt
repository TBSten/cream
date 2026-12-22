package me.tbsten.cream.test.copyMapping

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class FunNameTest :
    FreeSpec({
        "funName にトークンを使うと、コピー先の名前を含むコピー関数が生成される" {
            FunNameMapA("x").toFunNameMapB(extra = 1) shouldBe
                FunNameMapB(
                    shared = "x",
                    extra = 1,
                )
        }

        "canReverse のとき、双方向の関数名がそれぞれのコピー先の名前から決まる" {
            FunNameRevA("x").toFunNameRevB() shouldBe FunNameRevB("x")
            FunNameRevB("y").toFunNameRevA() shouldBe FunNameRevA("y")
        }
    })
