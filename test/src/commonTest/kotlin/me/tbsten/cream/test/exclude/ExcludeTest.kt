package me.tbsten.cream.test.exclude

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class ExcludeTest :
    FreeSpec({

        "@CopyFrom.Exclude を付けた引数には渡した値が使われ、他のプロパティは引き継がれる" {
            val source: CopyFromState =
                CopyFromState.Loading(
                    name = "alice",
                    count = 5,
                )
            val result = source.copyToCopyFromStateSuccess(count = 99)
            result.name shouldBe "alice"
            result.count shouldBe 99
        }

        "@CopyFrom.Exclude を付けた引数に 0 を渡しても、コピー元の値にはならない" {
            val source: CopyFromState =
                CopyFromState.Loading(
                    name = "bob",
                    count = 5,
                )
            val result = source.copyToCopyFromStateSuccess(count = 0)
            result.count shouldBe 0
        }

        "@CopyTo.Exclude を付けたプロパティは渡した値になり、他のプロパティは引き継がれる" {
            val source =
                CopyToSource(
                    name = "bob",
                    count = 3,
                )
            val result = source.copyToCopyToTarget(count = 42)
            result.name shouldBe "bob"
            result.count shouldBe 42
        }

        "@CombineFrom.Exclude を付けた引数には、同名プロパティがコピー元にあっても渡した値が使われる" {
            val loading = CombineFromLoading(itemId = "item-1")
            val action = CombineFromAction(data = "payload")
            val result =
                loading.copyToCombineFromSuccess(
                    combineFromAction = action,
                    data = "explicit-data",
                    extra = 7,
                )
            result.itemId shouldBe "item-1"
            result.data shouldBe "explicit-data"
            result.extra shouldBe 7
        }

        "@CombineTo.Exclude を付けたプロパティは渡した値になり、他のプロパティは引き継がれる" {
            val source =
                CombineToSource(
                    itemId = "item-2",
                    sessionId = "session-original",
                )
            val result =
                source.copyToCombineToTarget(
                    sessionId = "session-new",
                    extra = 0,
                )
            result.itemId shouldBe "item-2"
            result.sessionId shouldBe "session-new"
        }

        "@SealedCopy.Exclude を付けたプロパティは、渡した値に更新される" {
            val state: SealedCopyExcludeState =
                SealedCopyExcludeState.Loading(
                    name = "init",
                    count = 1,
                )
            val result = state.copy(count = 99)
            result shouldBe
                SealedCopyExcludeState.Loading(
                    name = "init",
                    count = 99,
                )
        }

        "@SealedCopy.Exclude を付けていないプロパティは、元の値のまま残る" {
            val state: SealedCopyExcludeState =
                SealedCopyExcludeState.Success(
                    name = "keep",
                    count = 0,
                    data = "d",
                )
            val result = state.copy(count = 5)
            result shouldBe
                SealedCopyExcludeState.Success(
                    name = "keep",
                    count = 5,
                    data = "d",
                )
        }

        "@CopyToChildren.Exclude を付けたプロパティは、同じ子へコピーしても渡した値になる" {
            val state: CopyToChildrenExcludeState =
                CopyToChildrenExcludeState.Loading(
                    sessionId = "s1",
                    count = 0,
                )
            val loading = state.copyToCopyToChildrenExcludeStateLoading(count = 10)
            loading.sessionId shouldBe "s1"
            loading.count shouldBe 10
        }

        "@CopyToChildren.Exclude を付けたプロパティは、別の子へコピーしても渡した値になる" {
            val state: CopyToChildrenExcludeState =
                CopyToChildrenExcludeState.Loading(
                    sessionId = "s2",
                    count = 0,
                )
            val success =
                state.copyToCopyToChildrenExcludeStateSuccess(
                    count = 20,
                    data = "payload",
                )
            success.sessionId shouldBe "s2"
            success.count shouldBe 20
        }
    })
