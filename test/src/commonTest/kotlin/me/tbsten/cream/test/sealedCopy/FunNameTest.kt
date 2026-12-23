package me.tbsten.cream.test.sealedCopy

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class FunNameTest :
    FreeSpec({
        "DefaultCopyFunctionName は copy に展開され、接頭辞も関数名に入る" {
            val state: FunNameSealed = FunNameSealed.A("i")
            state.mycopy(id = "j") shouldBe FunNameSealed.A("j")
        }

        "CopyTargetSimpleName は sealed 型の名前に展開される" {
            val state: FunNameSealed =
                FunNameSealed.B(
                    id = "i",
                    x = 5,
                )
            state.toFunNameSealed(id = "k") shouldBe
                FunNameSealed.B(
                    id = "k",
                    x = 5,
                )
        }
    })
