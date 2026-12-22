package me.tbsten.cream.ksp.feature.combineFrom

import io.kotest.core.spec.style.FreeSpec

// TODO(#127): reimplement — 不正利用 → エラー (diagnostic)。
internal class CombineFromInvalidUsageTest :
    FreeSpec({
        "TODO(#127): 未実装".config(enabled = false) { /* 書き直すべきテストが残っていることを、無効なテストとして実行結果に出し続ける */ }
    })
