package me.tbsten.cream.test.copyTo

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class FunNameTest :
    FreeSpec({
        "funName にトークンを使うと、コピー先の名前を含むコピー関数が生成される" {
            FunNameSource("x").toFunNameTarget(extra = 1) shouldBe
                FunNameTarget(
                    shared = "x",
                    extra = 1,
                )
        }

        "funName がバッククォートで囲んだ名前のとき、空白を含む名前のコピー関数を呼び出せる" {
            FunNameBacktickSource("x").`to backtick`() shouldBe FunNameBacktickTarget("x")
        }

        "コピー先が sealed のとき、子ごとの関数名がそれぞれの子の名前から決まる" {
            val source = FunNameStateSource("i")
            source.intoA() shouldBe FunNameState.A("i")
            source.intoB(x = 5) shouldBe
                FunNameState.B(
                    id = "i",
                    x = 5,
                )
        }
    })
