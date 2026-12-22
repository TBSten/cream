package me.tbsten.cream.test.combineFrom

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class PropertyMappingTest :
    FreeSpec({
        "@CombineFrom.Map で対応付けた、名前の異なるプロパティから値が引き継がれる" {
            val sourceA = MappingSourceA(sourcePropertyA = "Hello")
            val sourceB = MappingSourceB(sourcePropertyB = 42)

            val result: MappedTarget =
                sourceA.copyToMappedTarget(
                    mappingSourceB = sourceB,
                    normalProperty = "World",
                )

            result.targetPropertyA shouldBe "Hello"
            result.targetPropertyB shouldBe 42
            result.normalProperty shouldBe "World"
        }

        "1 つのプロパティを複数の引数に @CombineFrom.Map で対応付けると、そのすべてに同じ値が入る" {
            val source = MultiMappingSource(sourceName = "SharedValue")
            val sourceB = MultiMappingSourceB(otherProp = 100)

            val result: MultiMappedTarget =
                source.copyToMultiMappedTarget(
                    multiMappingSourceB = sourceB,
                )

            result.targetName1 shouldBe "SharedValue"
            result.targetName2 shouldBe "SharedValue"
            result.otherProp shouldBe 100
        }

        "同名のプロパティと @CombineFrom.Map で対応付けたプロパティを、同時に引き継げる" {
            val sourceA = MixedMappingSourceA(directMatch = "Direct")
            val sourceB = MixedMappingSourceB(originalProperty = 999)

            val result: MixedMappingTarget =
                sourceA.copyToMixedMappingTarget(
                    mixedMappingSourceB = sourceB,
                    extraProperty = true,
                )

            result.directMatch shouldBe "Direct"
            result.renamedProperty shouldBe 999
            result.extraProperty shouldBe true
        }

        "同名のプロパティと @CombineFrom.Map の対応付けが重なるとき、最後のコピー元の値が使われる" {
            val sourceA = MergeMappingSourceA(sourcePropertyA = "SourceA")
            val sourceB = MergeMappingSourceB(sourcePropertyB = "SourceB")

            val result: MergeMappingTarget =
                sourceA.copyToMergeMappingTarget(
                    mergeMappingSourceB = sourceB,
                )

            // When both sources map to the same property,
            // the last source class (SourceB) should take precedence
            result.sourcePropertyA shouldBe "SourceB"
        }
    })
