package me.tbsten.cream.test.copyMapping

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class CopyMappingTest :
    FreeSpec({
        "LibXModel から LibYModel へ、同名プロパティの値が引き継がれる" {
            val libXModel =
                LibXModel(
                    shareProp = "shared",
                    xProp = 42,
                )

            val result =
                libXModel.copyToLibYModel(
                    yProp = 100,
                )

            val expected =
                LibYModel(
                    shareProp = "shared",
                    yProp = 100,
                )

            result shouldBe expected
        }

        "LibXModel から LibYModel へのコピーで、同名プロパティより引数で渡した値が優先される" {
            val libXModel =
                LibXModel(
                    shareProp = "shared",
                    xProp = 42,
                )

            val result =
                libXModel.copyToLibYModel(
                    shareProp = "overridden",
                    yProp = 100,
                )

            val expected =
                LibYModel(
                    shareProp = "overridden",
                    yProp = 100,
                )

            result shouldBe expected
        }

        "1 つの object に @CopyMapping を複数付けると、2 つ目の LibYModel から LibZModel へのコピーもできる" {
            val libYModel =
                LibYModel(
                    shareProp = "shared",
                    yProp = 200,
                )

            val result =
                libYModel.copyToLibZModel(
                    zProp = 300,
                )

            val expected =
                LibZModel(
                    shareProp = "shared",
                    zProp = 300,
                )

            result shouldBe expected
        }

        "LibYModel から LibZModel へのコピーで、同名プロパティより引数で渡した値が優先される" {
            val libYModel =
                LibYModel(
                    shareProp = "shared",
                    yProp = 200,
                )

            val result =
                libYModel.copyToLibZModel(
                    shareProp = "new-shared",
                    zProp = 400,
                )

            val expected =
                LibZModel(
                    shareProp = "new-shared",
                    zProp = 400,
                )

            result shouldBe expected
        }

        "CopyMapping.Map で対応付けた、名前の異なるプロパティに値が引き継がれる" {
            val libXModel =
                LibXModel(
                    shareProp = "shared",
                    xProp = 42,
                )

            val result: LibYModel = libXModel.copyToLibYModel()

            val expected =
                LibYModel(
                    shareProp = "shared",
                    yProp = 42,
                )

            result shouldBe expected
        }

        "CopyMapping.Map で対応付けた引数でも、渡した値が優先される" {
            val libXModel =
                LibXModel(
                    shareProp = "shared",
                    xProp = 42,
                )

            val result =
                libXModel.copyToLibYModel(
                    yProp = 999,
                )

            val expected =
                LibYModel(
                    shareProp = "shared",
                    yProp = 999,
                )

            result shouldBe expected
        }

        "canReverse のとき、source から target へコピーできる" {
            val libWModel =
                LibWModel(
                    shareProp = "shared",
                    wProp = 3.14,
                )

            val result =
                libWModel.copyToLibVModel(
                    vProp = true,
                )

            val expected =
                LibVModel(
                    shareProp = "shared",
                    vProp = true,
                )

            result shouldBe expected
        }

        "canReverse のとき、target から source へもコピーできる" {
            val libVModel =
                LibVModel(
                    shareProp = "shared",
                    vProp = false,
                )

            val result =
                libVModel.copyToLibWModel(
                    wProp = 2.71,
                )

            val expected =
                LibWModel(
                    shareProp = "shared",
                    wProp = 2.71,
                )

            result shouldBe expected
        }

        "canReverse のときも、引数で渡した値が優先される" {
            val libWModel =
                LibWModel(
                    shareProp = "shared",
                    wProp = 3.14,
                )

            val result =
                libWModel.copyToLibVModel(
                    shareProp = "overridden",
                    vProp = true,
                )

            val expected =
                LibVModel(
                    shareProp = "overridden",
                    vProp = true,
                )

            result shouldBe expected
        }
    })
