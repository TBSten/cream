package me.tbsten.cream.test.copyFrom

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class SealedTargetTest :
    FreeSpec({
        "コピー先が sealed のとき、入れ子の sealed 型にある Done へ値が引き継がれる" {
            val source = SealedTargetSource(name = "name")

            source.copyToSealedTargetStateFirstSecondDone() shouldBe
                SealedTargetState.First.Second.Done(name = "name")
        }

        "コピー先が sealed のとき、入れ子の sealed 型にある Refreshing へ値が引き継がれ、固有のプロパティは引数の値になる" {
            val source = SealedTargetSource(name = "name")

            source.copyToSealedTargetStateFirstSecondRefreshing(extra = 42) shouldBe
                SealedTargetState.First.Second.Refreshing(
                    name = "name",
                    extra = 42,
                )
        }
    })
