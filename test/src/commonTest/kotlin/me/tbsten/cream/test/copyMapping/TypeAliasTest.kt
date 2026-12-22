package me.tbsten.cream.test.copyMapping

import io.kotest.assertions.assertSoftly
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class TypeAliasTest :
    FreeSpec({
        "typealias を指定しても、実際のクラス名のコピー関数が生成され、そのクラスのインスタンスが返る" {
            // Source/target are declared via type aliases (LibAliasASource / LibAliasBTarget),
            // but the generated function is named after the resolved class (LibAliasBModel).
            val source: LibAliasASource =
                LibAliasAModel(
                    shareProp = "shared",
                    aProp = 7,
                )

            val result: LibAliasBTarget = source.copyToLibAliasBModel(bProp = 100)

            assertSoftly {
                result.shareProp shouldBe "shared"
                result.bProp shouldBe 100
                result.shouldBeInstanceOf<LibAliasBModel>()
            }
        }

        "typealias を指定したときも、引数で渡した値が優先される" {
            val source: LibAliasASource =
                LibAliasAModel(
                    shareProp = "shared",
                    aProp = 7,
                )

            val result =
                source.copyToLibAliasBModel(
                    shareProp = "overridden",
                    bProp = 100,
                )

            val expected =
                LibAliasBModel(
                    shareProp = "overridden",
                    bProp = 100,
                )

            result shouldBe expected
        }
    })
