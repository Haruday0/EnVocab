package io.github.haruday0.envocab

import io.github.haruday0.envocab.audio.extractJapaneseSpeechText
import io.github.haruday0.envocab.data.DataManager
import io.github.haruday0.envocab.model.VocabItem
import io.github.haruday0.envocab.ui.screens.ExampleSentence
import io.github.haruday0.envocab.ui.screens.ReviewCountBucket
import io.github.haruday0.envocab.ui.screens.buildCardSessionItems
import io.github.haruday0.envocab.ui.screens.calculateReviewCountDistribution
import io.github.haruday0.envocab.ui.screens.computeCardEndNo
import io.github.haruday0.envocab.ui.screens.computeCardStartNo
import io.github.haruday0.envocab.ui.screens.filterCardItems
import io.github.haruday0.envocab.ui.screens.parseExampleAndTranslation
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](https://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun vocabItem_instantiation() {
        val item = VocabItem(id = "1", bookId = "b1", no = 1, part = "1", word = "test", meaning = "テスト")
        assertEquals("test", item.word)
        assertEquals("1", item.part)
    }

    @Test
    fun vocabItem_plusAlphaPart() {
        val item = VocabItem(id = "2", bookId = "b1", no = 2001, part = "+α", word = "roam", meaning = "[自] {歩き回る}")
        assertEquals("+α", item.part)
    }

    @Test
    fun extractJapaneseSpeechText_redTextOnly() {
        // 品詞タグと赤文字 { ... }、通常の黒文字が混在する場合
        val meaning = "[動] {〜を放棄する}、見捨てる"
        assertEquals("を放棄する", extractJapaneseSpeechText(meaning))
    }

    @Test
    fun extractJapaneseSpeechText_multipleRedTexts() {
        // 複数の赤文字がある場合
        val meaning = "[名] {リンゴ} / [動] {食べる}"
        assertEquals("リンゴ、食べる", extractJapaneseSpeechText(meaning))
    }

    @Test
    fun extractJapaneseSpeechText_fallbackWhenNoRedText() {
        // 赤文字がない場合はタグを除去してフォールバック
        val meaning = "[動] あきらめる"
        assertEquals("あきらめる", extractJapaneseSpeechText(meaning))
    }

    @Test
    fun mergeItems_preservesMasteredStatusAndExistingItems() {
        val existingItems = listOf(
            VocabItem(id = "item1", bookId = "b1", no = 1, part = "1", word = "apple", meaning = "りんご", isMastered = true, reviewCount = 5, isStarred = true),
            VocabItem(id = "item2", bookId = "b1", no = 2, part = "1", word = "banana", meaning = "バナナ", isMastered = false),
            VocabItem(id = "other1", bookId = "b2", no = 1, part = "1", word = "car", meaning = "車", isMastered = true)
        )

        val csvContent = """
            # Part 1
            ## 果物
            1, apple, リンゴ（林檎）
            3, orange, オレンジ
        """.trimIndent()

        val parsed = DataManager.parseTextData("b1", csvContent)
        val (merged, result) = DataManager.mergeItems(existingItems, parsed, "b1")

        // b1 のアイテム
        val b1Items = merged.filter { it.bookId == "b1" }
        assertEquals(3, b1Items.size) // apple(更新), orange(新規), banana(既存保持)
        assertEquals(1, result.updatedCount)
        assertEquals(1, result.addedCount)

        // apple の検証: 意味が更新され、isMastered=true, reviewCount=5, isStarred=true と元の id が引き継がれていること
        val apple = b1Items.find { it.word == "apple" }!!
        assertEquals("item1", apple.id)
        assertEquals("リンゴ（林檎）", apple.meaning)
        assertEquals(true, apple.isMastered)
        assertEquals(5, apple.reviewCount)
        assertEquals(true, apple.isStarred)
        assertEquals("果物", apple.group)

        // orange の検証: 新規追加
        val orange = b1Items.find { it.word == "orange" }!!
        assertEquals(3, orange.no)
        assertEquals("オレンジ", orange.meaning)
        assertEquals(false, orange.isMastered)
        assertEquals(0, orange.reviewCount)
        assertEquals(false, orange.isStarred)

        // banana の検証: CSV にないが保持されていること
        val banana = b1Items.find { it.word == "banana" }!!
        assertEquals("item2", banana.id)
        assertEquals("バナナ", banana.meaning)
        assertEquals(false, banana.isMastered)

        // 他のブック (b2) のアイテムが影響を受けていないこと
        val b2Items = merged.filter { it.bookId == "b2" }
        assertEquals(1, b2Items.size)
        assertEquals("car", b2Items[0].word)
    }

    @Test
    fun cardConfig_defaultStartAndEndNo() {
        val config = DataManager.CardConfig()
        assertEquals("1", config.startNoText)
        assertEquals("20", config.endNoText)
        assertEquals(true, config.isAudioEnabled)
        assertEquals(false, config.copy(isAudioEnabled = false).isAudioEnabled)
    }

    @Test
    fun computeCardRange_syncsWithQuestionCount() {
        assertEquals(20, computeCardEndNo(startNo = 1, count = 20))
        assertEquals(120, computeCardEndNo(startNo = 101, count = 20))
        assertEquals(181, computeCardStartNo(endNo = 200, count = 20))
        assertEquals(1, computeCardStartNo(endNo = 10, count = 20))
    }

    @Test
    fun buildCardSessionItems_respectsRangeAndShuffleMode() {
        val items = listOf(
            VocabItem(id = "3", bookId = "b1", no = 30, part = "1", word = "c", meaning = "C", isMastered = false),
            VocabItem(id = "1", bookId = "b1", no = 10, part = "1", word = "a", meaning = "A", isMastered = false),
            VocabItem(id = "2", bookId = "b1", no = 20, part = "1", word = "b", meaning = "B", isMastered = true),
            VocabItem(id = "4", bookId = "b1", no = 40, part = "2", word = "d", meaning = "D", isMastered = false),
            VocabItem(id = "5", bookId = "b1", no = 50, part = "2", word = "e", meaning = "E", isMastered = false),
        )

        val filteredRange = filterCardItems(
            items = items,
            selectedParts = setOf("1", "2"),
            masteryFilter = DataManager.CardMasteryFilter.ALL,
            startNo = 20,
            endNo = 40,
        )
        assertEquals(listOf(30, 20, 40), filteredRange.map { it.no })

        val sequentialSession = buildCardSessionItems(
            items = items,
            selectedParts = setOf("1", "2"),
            masteryFilter = DataManager.CardMasteryFilter.UNMASTERED,
            startNo = 20,
            endNo = 40,
            isShuffle = false,
            count = 10,
        )
        assertEquals(listOf(30, 40), sequentialSession.map { it.no })

        val masteredOnlySession = buildCardSessionItems(
            items = items,
            selectedParts = setOf("1", "2"),
            masteryFilter = DataManager.CardMasteryFilter.MASTERED,
            startNo = 1,
            endNo = 100,
            isShuffle = false,
            count = 10,
        )
        assertEquals(listOf(20), masteredOnlySession.map { it.no })

        val shuffledSession = buildCardSessionItems(
            items = items,
            selectedParts = setOf("2"),
            masteryFilter = DataManager.CardMasteryFilter.ALL,
            startNo = 999,
            endNo = 999,
            isShuffle = true,
            count = 10,
        )
        assertEquals(setOf(40, 50), shuffledSession.map { it.no }.toSet())
    }

    @Test
    fun calculateCardReviewStats_mondayStartAndMonthBoundary() {
        // 2026-11-18 は水曜日。今週の月曜日は 2026-11-16
        val today = LocalDate.of(2026, 11, 18)
        val dailyCounts = mapOf(
            "2026-10-31" to 10, // 先月（累計のみ）
            "2026-11-01" to 5,  // 今月・先々週
            "2026-11-15" to 7,  // 先週日曜（今月・累計に入るが今週には入らない）
            "2026-11-16" to 3,  // 今週月曜
            "2026-11-18" to 4,  // 今日（水曜）
        )

        val stats = DataManager.calculateCardReviewStats(dailyCounts, today)
        assertEquals(4, stats.today)
        assertEquals(7, stats.thisWeek)   // 3 + 4
        assertEquals(19, stats.thisMonth) // 5 + 7 + 3 + 4
        assertEquals(29, stats.total)     // 10 + 5 + 7 + 3 + 4
    }

    @Test
    fun calculateCardReviewStats_weekCrossingMonthStart() {
        // 2026-12-02 は水曜日。今週の月曜日は 2026-11-30（前月を含む週）
        val today = LocalDate.of(2026, 12, 2)
        val dailyCounts = mapOf(
            "2026-11-29" to 8, // 前週日曜（累計のみ）
            "2026-11-30" to 6, // 今週月曜（今週と累計に入るが今月には入らない）
            "2026-12-01" to 2, // 今週火曜・今月
            "2026-12-02" to 5, // 今日
        )

        val stats = DataManager.calculateCardReviewStats(dailyCounts, today)
        assertEquals(5, stats.today)
        assertEquals(13, stats.thisWeek) // 6 + 2 + 5
        assertEquals(7, stats.thisMonth) // 2 + 5
        assertEquals(21, stats.total)    // 8 + 6 + 2 + 5
    }

    @Test
    fun parseExampleAndTranslation_handlesVariousFormats() {
        assertEquals(
            ExampleSentence("have a dog", "ある犬を飼っている"),
            parseExampleAndTranslation("have a dog / ある犬を飼っている")
        )
        assertEquals(
            ExampleSentence("Let's go.", "行こう。"),
            parseExampleAndTranslation("Let's go. ／ 行こう。")
        )
        assertEquals(
            ExampleSentence("He/She is kind.", "彼/彼女は優しい。"),
            parseExampleAndTranslation("He/She is kind. / 彼/彼女は優しい。")
        )
        assertEquals(
            ExampleSentence("have a dog", "ある犬を飼っている"),
            parseExampleAndTranslation("have a dog/ある犬を飼っている")
        )
        assertEquals(
            ExampleSentence("メモのみ", ""),
            parseExampleAndTranslation("メモのみ", "")
        )
        assertEquals(
            ExampleSentence("", "訳のみ"),
            parseExampleAndTranslation("", "訳のみ")
        )
        assertEquals(
            null,
            parseExampleAndTranslation("", "")
        )
    }

    @Test
    fun buildCardSessionItems_shuffleDeckPrioritizesUnseenAndRefills() {
        val items = (1..5).map { idx ->
            VocabItem(id = "id_$idx", bookId = "b1", no = idx, part = "1", word = "w$idx", meaning = "m$idx")
        }
        val seenIds = setOf("id_1", "id_2", "id_3")

        val onlyUnseen = buildCardSessionItems(
            items = items,
            selectedParts = setOf("1"),
            masteryFilter = DataManager.CardMasteryFilter.ALL,
            startNo = 1,
            endNo = 5,
            isShuffle = true,
            count = 2,
            shuffleSeenIds = seenIds,
        )
        assertEquals(setOf("id_4", "id_5"), onlyUnseen.map { it.id }.toSet())

        val unseenPlusRefill = buildCardSessionItems(
            items = items,
            selectedParts = setOf("1"),
            masteryFilter = DataManager.CardMasteryFilter.ALL,
            startNo = 1,
            endNo = 5,
            isShuffle = true,
            count = 4,
            shuffleSeenIds = seenIds,
        )
        assertEquals(4, unseenPlusRefill.size)
        assertEquals(4, unseenPlusRefill.map { it.id }.toSet().size)
        assertEquals(setOf("id_4", "id_5"), unseenPlusRefill.take(2).map { it.id }.toSet())
        assertEquals(true, unseenPlusRefill.drop(2).all { it.id in seenIds })
    }

    @Test
    fun updateShuffleSeenIds_resetsScopeOnlyWhenAllItemsSeen() {
        val scopeIds = setOf("id_1", "id_2", "id_3")
        val afterSecond = DataManager.updateShuffleSeenIds(
            currentSeenIds = setOf("id_1", "other_part_99"),
            itemId = "id_2",
            scopeIds = scopeIds,
        )
        assertEquals(setOf("id_1", "id_2", "other_part_99"), afterSecond)

        val afterThird = DataManager.updateShuffleSeenIds(
            currentSeenIds = afterSecond,
            itemId = "id_3",
            scopeIds = scopeIds,
        )
        assertEquals(setOf("other_part_99"), afterThird)
    }

    @Test
    fun buildCardSessionItems_starredFilterSelectsOnlyStarredItems() {
        val items = listOf(
            VocabItem(id = "1", bookId = "b1", no = 1, part = "1", word = "a", meaning = "A", isStarred = true),
            VocabItem(id = "2", bookId = "b1", no = 2, part = "1", word = "b", meaning = "B", isStarred = false),
            VocabItem(id = "3", bookId = "b1", no = 3, part = "2", word = "c", meaning = "C", isMastered = true, isStarred = true),
            VocabItem(id = "4", bookId = "b1", no = 4, part = "2", word = "d", meaning = "D", isMastered = true, isStarred = false),
        )

        val sequential = buildCardSessionItems(
            items = items,
            selectedParts = setOf("1", "2"),
            masteryFilter = DataManager.CardMasteryFilter.STARRED,
            startNo = 1,
            endNo = 10,
            isShuffle = false,
            count = 10,
        )
        assertEquals(listOf("1", "3"), sequential.map { it.id })

        val shuffled = buildCardSessionItems(
            items = items,
            selectedParts = setOf("1", "2"),
            masteryFilter = DataManager.CardMasteryFilter.STARRED,
            startNo = 99,
            endNo = 99,
            isShuffle = true,
            count = 10,
        )
        assertEquals(setOf("1", "3"), shuffled.map { it.id }.toSet())
    }

    @Test
    fun buildCardSessionItems_shuffleAllowsRepeatWhenAvoidRepeatDisabled() {
        val items = (1..5).map { idx ->
            VocabItem(id = "id_$idx", bookId = "b1", no = idx, part = "1", word = "w$idx", meaning = "m$idx")
        }
        val seenIds = setOf("id_1", "id_2", "id_3", "id_4")

        val pickedWithAvoidRepeat = (1..20).map {
            buildCardSessionItems(
                items = items,
                selectedParts = setOf("1"),
                masteryFilter = DataManager.CardMasteryFilter.ALL,
                startNo = 1,
                endNo = 5,
                isShuffle = true,
                count = 1,
                shuffleSeenIds = seenIds,
                avoidRepeatInShuffle = true,
            ).single().id
        }
        assertEquals(true, pickedWithAvoidRepeat.all { it == "id_5" })

        val pickedWithRepeatAllowed = (1..100).map {
            buildCardSessionItems(
                items = items,
                selectedParts = setOf("1"),
                masteryFilter = DataManager.CardMasteryFilter.ALL,
                startNo = 1,
                endNo = 5,
                isShuffle = true,
                count = 1,
                shuffleSeenIds = seenIds,
                avoidRepeatInShuffle = false,
            ).single().id
        }
        assertEquals(true, pickedWithRepeatAllowed.any { it in seenIds })
    }

    @Test
    fun calculateReviewCountDistribution_groupsByBuckets() {
        val items = listOf(0, 2, 0, 1, 5, 2).mapIndexed { idx, count ->
            VocabItem(id = "id_$idx", bookId = "b1", no = idx + 1, word = "w$idx", meaning = "m$idx", reviewCount = count)
        }

        val result = calculateReviewCountDistribution(items)
        assertEquals(
            listOf(
                ReviewCountBucket(0, "0回", 2),
                ReviewCountBucket(1, "1回", 1),
                ReviewCountBucket(2, "2回", 2),
                ReviewCountBucket(5, "5回", 1),
            ),
            result,
        )
    }
}
