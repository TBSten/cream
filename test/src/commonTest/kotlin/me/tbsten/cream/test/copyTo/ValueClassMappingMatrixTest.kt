package me.tbsten.cream.test.copyTo

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class ValueClassMappingMatrixTest :
    FreeSpec({
        "nullable の組み合わせ" - {
            "コピー先だけが nullable のとき、non-null の値が value class に包まれて入る" {
                WrapIntoNullableSource(id = "id-1").copyToWrapIntoNullableTarget() shouldBe
                    WrapIntoNullableTarget(id = AutoMappedId("id-1"))
            }

            "コピー元もコピー先も nullable のとき、値があれば value class に包まれて入る" {
                WrapNullableSourceSource(id = "id-1").copyToWrapNullableSourceTarget() shouldBe
                    WrapNullableSourceTarget(id = AutoMappedId("id-1"))
            }

            "コピー元の値が null のとき、value class に包まれず null のまま引き継がれる" {
                WrapNullableSourceSource(id = null).copyToWrapNullableSourceTarget() shouldBe
                    WrapNullableSourceTarget(id = null)
            }

            "コピー先だけが nullable のとき、value class から取り出した値が入る" {
                UnwrapIntoNullableSource(id = AutoMappedId("id-2")).copyToUnwrapIntoNullableTarget() shouldBe
                    UnwrapIntoNullableTarget(id = "id-2")
            }

            "コピー元もコピー先も nullable のとき、値があれば value class から取り出されて入る" {
                UnwrapNullableSourceSource(id = AutoMappedId("id-2")).copyToUnwrapNullableSourceTarget() shouldBe
                    UnwrapNullableSourceTarget(id = "id-2")
            }

            "コピー元の value class が null のとき、取り出した値も null になる" {
                UnwrapNullableSourceSource(id = null).copyToUnwrapNullableSourceTarget() shouldBe
                    UnwrapNullableSourceTarget(id = null)
            }
        }

        "中の値が nullable な value class" - {
            "コピー元の値が null でも、null を包んだ value class になる" {
                NullableInnerWrapSource(id = null).copyToNullableInnerWrapTarget() shouldBe
                    NullableInnerWrapTarget(id = NullableInnerId(null))
            }

            "取り出した値が、コピー先の nullable なプロパティに入る" {
                NullableInnerUnwrapSource(id = NullableInnerId("id-3")).copyToNullableInnerUnwrapTarget() shouldBe
                    NullableInnerUnwrapTarget(id = "id-3")
            }
        }

        "value class を包む value class" - {
            "内側の value class から順に、すべての層で包まれる" {
                ChainedWrapSource(id = "id-4").copyToChainedWrapTarget() shouldBe
                    ChainedWrapTarget(id = ChainedUserId(ChainedRawId("id-4")))
            }

            "外側の value class から順に、一番内側の値まで取り出される" {
                ChainedUnwrapSource(id = ChainedUserId(ChainedRawId("id-4"))).copyToChainedUnwrapTarget() shouldBe
                    ChainedUnwrapTarget(id = "id-4")
            }

            "コピー元が nullable のとき、null は null のまま、値があればすべての層で包まれる" {
                ChainedNullableWrapSource(id = null).copyToChainedNullableWrapTarget() shouldBe
                    ChainedNullableWrapTarget(id = null)
                ChainedNullableWrapSource(id = "id-4").copyToChainedNullableWrapTarget() shouldBe
                    ChainedNullableWrapTarget(id = ChainedUserId(ChainedRawId("id-4")))
            }
        }

        "typealias の解決" - {
            "コピー先の型が value class の typealias でも、その value class に包まれる" {
                TypealiasWrapSource(id = "id-5").copyToTypealiasWrapTarget() shouldBe
                    TypealiasWrapTarget(id = AutoMappedId("id-5"))
            }

            "コピー元の型が value class の typealias でも、中の値が取り出される" {
                TypealiasUnwrapSource(id = AutoMappedId("id-5")).copyToTypealiasUnwrapTarget() shouldBe
                    TypealiasUnwrapTarget(id = "id-5")
            }
        }

        "@CopyTo.Map との組み合わせ" - {
            "名前の異なるプロパティに対応付けたときも、value class に包まれる" {
                MapRenamedWrapSource(rawId = "id-6").copyToMapRenamedWrapTarget() shouldBe
                    MapRenamedWrapTarget(id = AutoMappedId("id-6"))
            }
        }

        "@CopyTo.Exclude との組み合わせ" - {
            "変換できるプロパティでも、変換した値ではなく渡した値が使われる" {
                val source =
                    ExcludedWrapSource(
                        id = "ignored",
                        name = "keep",
                    )

                // `id = ...` is REQUIRED here: @CopyTo.Exclude suppressed the conversion default.
                val target = source.copyToExcludedWrapTarget(id = AutoMappedId("explicit"))

                target shouldBe
                    ExcludedWrapTarget(
                        id = AutoMappedId("explicit"),
                        name = "keep",
                    )
            }
        }

        "value class のコンストラクタの可視性" - {
            "同じモジュールの internal コンストラクタなら、value class に包まれる" {
                InternalCtorWrapSource(id = "id-7").copyToInternalCtorWrapTarget() shouldBe
                    InternalCtorWrapTarget(id = InternalCtorId("id-7"))
            }
        }

        "変換の向きの決定" - {
            "包むことも取り出すこともできるとき、取り出すほうが選ばれる" {
                val wrapper = AmbiguousWrapper(raw = "id-8")
                val source = UnwrapWinsSource(item = AmbiguousHolder(wrapper = wrapper))

                // Wrap would have produced AmbiguousWrapper(raw = AmbiguousHolder(...)) instead.
                source.copyToUnwrapWinsTarget() shouldBe UnwrapWinsTarget(item = wrapper)
            }
        }
    })
