package me.tbsten.cream.test.combineFrom

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class VisibilityTest :
    FreeSpec({
        // The generated function being `internal` is verified at compile time: this test
        // (in the same module) can call it. A `public`-only caller would not compile.
        "visibility が INTERNAL のとき、同じモジュールから combine 関数を呼び出せる" {
            val source = InternalVisibilityCombineSource(shared = "value")
            val target: InternalVisibilityCombineTarget =
                source.copyToInternalVisibilityCombineTarget(extra = 42)

            target shouldBe
                InternalVisibilityCombineTarget(
                    shared = "value",
                    extra = 42,
                )
        }
    })
