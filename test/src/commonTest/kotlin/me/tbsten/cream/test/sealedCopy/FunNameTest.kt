package me.tbsten.cream.test.sealedCopy

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class FunNameTest :
    FreeSpec({
        "DefaultCopyFunctionName resolves to copy and the prefix applies" {
            val state: FunNameSealed = FunNameSealed.A("i")
            state.mycopy(id = "j") shouldBe FunNameSealed.A("j")
        }

        "a CopyTarget token renders the sealed type name" {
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
