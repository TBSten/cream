package me.tbsten.cream.test.copyToChildren

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class FunNameTest :
    FreeSpec({
        "funName にトークンを使うと、leaf ごとの関数名がそれぞれの leaf の名前から決まる" {
            val state: FunNameState = FunNameState.Loading("s")
            state.intoLoading() shouldBe FunNameState.Loading("s")
            state.intoSuccess(data = "d") shouldBe
                FunNameState.Success(
                    id = "s",
                    data = "d",
                )
        }

        "DefaultCopyFunctionName に接尾辞を付けても、leaf ごとの関数名は重複しない" {
            val state: FunNameSuffixState = FunNameSuffixState.A("s")
            state.copyToFunNameSuffixStateAOrNull() shouldBe FunNameSuffixState.A("s")
            state.copyToFunNameSuffixStateBOrNull(x = 7) shouldBe
                FunNameSuffixState.B(
                    id = "s",
                    x = 7,
                )
        }
    })
