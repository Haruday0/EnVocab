package io.github.haruday0.envocab.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.haruday0.envocab.R
import io.github.haruday0.envocab.data.DataManager
import io.github.haruday0.envocab.model.Screen
import io.github.haruday0.envocab.model.VocabBook
import io.github.haruday0.envocab.model.VocabItem
import io.github.haruday0.envocab.ui.components.AppBottomNavigationBar
import io.github.haruday0.envocab.ui.components.EmptyBookView
import io.github.haruday0.envocab.ui.components.FormattedMeaningText
import io.github.haruday0.envocab.ui.components.VocabItemDetailSheet
import io.github.haruday0.envocab.ui.components.VocabItemRow
import io.github.haruday0.envocab.ui.components.cardContainerColor
import io.github.haruday0.envocab.ui.components.cardInsetContainerColor
import io.github.haruday0.envocab.ui.components.screenBackgroundColor
import io.github.haruday0.envocab.ui.components.starAccentColor
import io.github.haruday0.envocab.ui.theme.EnVocabTheme
import io.github.haruday0.envocab.ui.theme.ThemePreviews

internal fun computeCardEndNo(startNo: Int, count: Int): Int {
    return (startNo + count.coerceAtLeast(1) - 1).coerceAtLeast(startNo)
}

internal fun computeCardStartNo(endNo: Int, count: Int): Int {
    return (endNo - count.coerceAtLeast(1) + 1).coerceAtLeast(1)
}

internal data class ExampleSentence(
    val sentence: String,
    val translation: String,
)

private val SpacedSlashRegex = Regex("""\s+[/／]\s+""")
private val CompactSlashRegex = Regex("""\s*[/／]\s*""")

/**
 * note（例: "have a dog / ある犬を飼っている"）および translation から例文と和訳を抽出します。
 */
internal fun parseExampleAndTranslation(
    note: String,
    translation: String = "",
): ExampleSentence? {
    val trimmedNote = note.trim()
    val trimmedTranslation = translation.trim()
    if (trimmedNote.isEmpty()) {
        return if (trimmedTranslation.isNotEmpty()) {
            ExampleSentence(sentence = "", translation = trimmedTranslation)
        } else {
            null
        }
    }

    val spacedParts = trimmedNote.split(SpacedSlashRegex, limit = 2)
    if (spacedParts.size == 2) {
        return ExampleSentence(
            sentence = spacedParts[0].trim(),
            translation = spacedParts[1].trim(),
        )
    }

    val compactParts = trimmedNote.split(CompactSlashRegex, limit = 2)
    if (compactParts.size == 2) {
        return ExampleSentence(
            sentence = compactParts[0].trim(),
            translation = compactParts[1].trim(),
        )
    }

    return ExampleSentence(
        sentence = trimmedNote,
        translation = trimmedTranslation,
    )
}

/**
 * 指定条件に一致するカード学習対象の単語リストを抽出します。
 */
internal fun filterCardItems(
    items: List<VocabItem>,
    selectedParts: Set<String>,
    masteryFilter: DataManager.CardMasteryFilter = DataManager.CardMasteryFilter.ALL,
    startNo: Int? = null,
    endNo: Int? = null,
): List<VocabItem> {
    return items.filter {
        val matchesMastery = when (masteryFilter) {
            DataManager.CardMasteryFilter.ALL -> true
            DataManager.CardMasteryFilter.UNMASTERED -> !it.isMastered
            DataManager.CardMasteryFilter.MASTERED -> it.isMastered
            DataManager.CardMasteryFilter.STARRED -> it.isStarred
        }
        (it.part in selectedParts) &&
            matchesMastery &&
            (startNo == null || it.no >= startNo) &&
            (endNo == null || it.no <= endNo)
    }
}

/**
 * カード学習セッション用の出題リストを構築します。
 */
internal fun buildCardSessionItems(
    items: List<VocabItem>,
    selectedParts: Set<String>,
    masteryFilter: DataManager.CardMasteryFilter = DataManager.CardMasteryFilter.ALL,
    startNo: Int,
    endNo: Int? = null,
    isShuffle: Boolean,
    count: Int,
    shuffleSeenIds: Set<String> = emptySet(),
    avoidRepeatInShuffle: Boolean = true,
): List<VocabItem> {
    val filtered = filterCardItems(
        items = items,
        selectedParts = selectedParts,
        masteryFilter = masteryFilter,
        startNo = if (isShuffle) null else startNo,
        endNo = if (isShuffle) null else endNo,
    )
    return if (isShuffle) {
        if (avoidRepeatInShuffle && shuffleSeenIds.isNotEmpty()) {
            val (seen, unseen) = filtered.partition { it.id in shuffleSeenIds }
            (unseen.shuffled() + seen.shuffled()).take(count)
        } else {
            filtered.shuffled().take(count)
        }
    } else {
        filtered.sortedBy { it.no }
    }
}

/**
 * カード学習の設定画面（ボトムナビゲーションバーのあるメインタブ内に配置）
 */
@Composable
fun CardSetupScreen(
    activeBook: VocabBook?,
    items: List<VocabItem>,
    shuffleSeenIds: Set<String> = emptySet(),
    isAudioEnabled: Boolean = true,
    onAudioEnabledChange: (Boolean) -> Unit = {},
    onStartSession: (items: List<VocabItem>, isShuffle: Boolean, scopeItemIds: Set<String>) -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val savedConfig = remember { DataManager.loadCardConfig(context) }

    val availableParts = remember(items) {
        items.map { it.part }.distinct().sortedWith(Comparator { a, b ->
            val numA = a.toIntOrNull()
            val numB = b.toIntOrNull()
            when {
                numA != null && numB != null -> numA.compareTo(numB)
                numA != null -> -1
                numB != null -> 1
                else -> a.compareTo(b)
            }
        })
    }
    val presetCounts = remember { listOf(10, 20, 50, 100) }

    var isCustomCount by remember { mutableStateOf(savedConfig.isCustomCount) }
    var selectedPreset by remember {
        val count = savedConfig.questionCountText.toIntOrNull() ?: 20
        mutableStateOf(if (savedConfig.isCustomCount) null else if (count in presetCounts) count else 20)
    }
    var customCountText by remember {
        mutableStateOf(if (savedConfig.isCustomCount) savedConfig.questionCountText else "20")
    }

    var selectedParts by remember(availableParts) {
        mutableStateOf(
            if (savedConfig.selectedParts.isNotEmpty()) {
                val valid = savedConfig.selectedParts.intersect(availableParts.toSet())
                valid.ifEmpty { availableParts.toSet() }
            } else {
                availableParts.toSet()
            }
        )
    }
    var masteryFilter by remember { mutableStateOf(savedConfig.masteryFilter) }
    var isShuffle by remember { mutableStateOf(savedConfig.isShuffle) }
    var avoidRepeatInShuffle by remember { mutableStateOf(savedConfig.avoidRepeatInShuffle) }
    val startNoState = rememberTextFieldState(initialText = savedConfig.startNoText)
    val endNoState = rememberTextFieldState(initialText = savedConfig.endNoText)
    val startNoText = startNoState.text.toString()
    val endNoText = endNoState.text.toString()
    var isStartNoFocused by remember { mutableStateOf(false) }
    var isEndNoFocused by remember { mutableStateOf(false) }

    val effectiveCount = if (isCustomCount) {
        customCountText.toIntOrNull()?.coerceAtLeast(1) ?: 20
    } else {
        selectedPreset ?: 20
    }

    val syncEndNoFromCount = { count: Int ->
        val start = startNoText.toIntOrNull() ?: 1
        endNoState.setTextAndPlaceCursorAtEnd(computeCardEndNo(start, count).toString())
    }
    LaunchedEffect(startNoText, isStartNoFocused, effectiveCount) {
        if (isStartNoFocused) {
            startNoText.toIntOrNull()?.let { start ->
                val computed = computeCardEndNo(start, effectiveCount).toString()
                if (endNoState.text.toString() != computed) {
                    endNoState.setTextAndPlaceCursorAtEnd(computed)
                }
            }
        }
    }
    LaunchedEffect(endNoText, isEndNoFocused, effectiveCount) {
        if (isEndNoFocused) {
            endNoText.toIntOrNull()?.let { end ->
                val computed = computeCardStartNo(end, effectiveCount).toString()
                if (startNoState.text.toString() != computed) {
                    startNoState.setTextAndPlaceCursorAtEnd(computed)
                }
            }
        }
    }

    // 設定変更時の永続化
    LaunchedEffect(
        selectedParts,
        masteryFilter,
        isShuffle,
        avoidRepeatInShuffle,
        isCustomCount,
        selectedPreset,
        customCountText,
        startNoText,
        endNoText,
        isAudioEnabled
    ) {
        val countStr = if (isCustomCount) customCountText else (selectedPreset?.toString() ?: "20")
        val safeStart = startNoText.ifBlank { "1" }
        val fallbackEnd = computeCardEndNo(safeStart.toIntOrNull() ?: 1, effectiveCount).toString()
        DataManager.saveCardConfig(
            context,
            DataManager.CardConfig(
                selectedParts = selectedParts,
                masteryFilter = masteryFilter,
                isShuffle = isShuffle,
                avoidRepeatInShuffle = avoidRepeatInShuffle,
                questionCountText = countStr,
                isCustomCount = isCustomCount,
                startNoText = safeStart,
                endNoText = endNoText.ifBlank { fallbackEnd },
                isAudioEnabled = isAudioEnabled
            )
        )
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        containerColor = screenBackgroundColor(),
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                title = {
                    Text(
                        "カード",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = screenBackgroundColor(),
                    scrolledContainerColor = screenBackgroundColor()
                )
            )
        }
    ) { innerPadding ->
        if (activeBook == null) {
            EmptyBookView(
                modifier = Modifier.padding(innerPadding),
                onNavigateToSettings = onNavigateToSettings
            )
        } else if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "単語が登録されていません",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        } else {
            val startNo = startNoText.toIntOrNull() ?: 1
            val endNo = endNoText.toIntOrNull() ?: (startNo + effectiveCount - 1)
            val matchingCount = remember(items, selectedParts, masteryFilter, startNo, endNo, isShuffle) {
                filterCardItems(
                    items = items,
                    selectedParts = selectedParts,
                    masteryFilter = masteryFilter,
                    startNo = if (isShuffle) null else startNo,
                    endNo = if (isShuffle) null else endNo,
                ).size
            }

            Column(
                modifier = Modifier
                    .padding(top = innerPadding.calculateTopPadding())
                    .fillMaxSize()
                    .imePadding()
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            focusManager.clearFocus()
                        }
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("出題範囲", style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableParts.forEach { part ->
                            val isPartSelected = selectedParts.contains(part)
                            FilterChip(
                                selected = isPartSelected,
                                onClick = {
                                    selectedParts = if (isPartSelected) {
                                        selectedParts - part
                                    } else {
                                        selectedParts + part
                                    }
                                },
                                label = { Text(if (part.all { it.isDigit() }) "Part $part" else part) }
                            )
                        }
                    }

                    val rangeInSelectedParts = remember(items, selectedParts) {
                        val inParts = items.filter { it.part in selectedParts }
                        val minNo = inParts.minOfOrNull { it.no }
                        val maxNo = inParts.maxOfOrNull { it.no }
                        if (minNo != null && maxNo != null) minNo to maxNo else null
                    }

                    Text("出題対象", style = MaterialTheme.typography.titleMedium)

                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val filterOptions = listOf(
                            DataManager.CardMasteryFilter.ALL to "すべて",
                            DataManager.CardMasteryFilter.UNMASTERED to "未習得",
                            DataManager.CardMasteryFilter.MASTERED to "習得済み",
                            DataManager.CardMasteryFilter.STARRED to "スター",
                        )
                        filterOptions.forEachIndexed { index, (filter, label) ->
                            SegmentedButton(
                                selected = masteryFilter == filter,
                                onClick = { masteryFilter = filter },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = filterOptions.size,
                                ),
                                icon = {},
                                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            )
                        }
                    }

                    Text("出題数（問）", style = MaterialTheme.typography.titleMedium)

                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val totalOptions = presetCounts.size + 1
                        presetCounts.forEachIndexed { index, count ->
                            val isSelected = !isCustomCount && selectedPreset == count
                            SegmentedButton(
                                selected = isSelected,
                                onClick = {
                                    isCustomCount = false
                                    selectedPreset = count
                                    syncEndNoFromCount(count)
                                    focusManager.clearFocus()
                                },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = totalOptions,
                                ),
                                icon = {},
                                label = { Text("$count", maxLines = 1) },
                            )
                        }
                        SegmentedButton(
                            selected = isCustomCount,
                            onClick = {
                                isCustomCount = true
                                selectedPreset = null
                                customCountText.toIntOrNull()?.takeIf { it >= 1 }?.let(syncEndNoFromCount)
                            },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = presetCounts.size,
                                count = totalOptions,
                            ),
                            icon = {},
                            label = { Text("カスタム", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }

                    if (isCustomCount) {
                        OutlinedTextField(
                            value = customCountText,
                            onValueChange = { value ->
                                if (value.all(Char::isDigit) && value.length <= 4) {
                                    customCountText = value
                                    value.toIntOrNull()?.takeIf { it >= 1 }?.let(syncEndNoFromCount)
                                }
                            },
                            label = { Text("出題数を入力") },
                            suffix = {
                                Text(
                                    "問",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SegmentedListItem(
                            onClick = { isShuffle = !isShuffle },
                            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 2),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ListItemDefaults.segmentedColors(
                                containerColor = cardContainerColor()
                            ),
                            supportingContent = { Text("ランダムに出題します") },
                            trailingContent = {
                                Switch(checked = isShuffle, onCheckedChange = { isShuffle = it })
                            }
                        ) {
                            Text("ランダム出題")
                        }

                        AnimatedContent(
                            targetState = isShuffle,
                            label = "shuffleSubOption",
                        ) { targetShuffle ->
                            if (targetShuffle) {
                                SegmentedListItem(
                                    onClick = { avoidRepeatInShuffle = !avoidRepeatInShuffle },
                                    shapes = ListItemDefaults.segmentedShapes(index = 1, count = 2),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ListItemDefaults.segmentedColors(
                                        containerColor = cardContainerColor()
                                    ),
                                    supportingContent = { Text("未出題の単語を優先して出題します") },
                                    trailingContent = {
                                        Switch(
                                            checked = avoidRepeatInShuffle,
                                            onCheckedChange = { avoidRepeatInShuffle = it },
                                        )
                                    }
                                ) {
                                    Text("1周するまで重複しない")
                                }
                            } else {
                                val bottomShape = ListItemDefaults.segmentedShapes(index = 1, count = 2).shape
                                Surface(
                                    color = cardContainerColor(),
                                    shape = bottomShape,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "出題番号",
                                                style = MaterialTheme.typography.titleSmall,
                                            )
                                            if (rangeInSelectedParts != null) {
                                                val (minNo, maxNo) = rangeInSelectedParts
                                                Text(
                                                    text = "No. $minNo 〜 $maxNo",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            CardNumberInputBox(
                                                state = startNoState,
                                                label = "最初",
                                                placeholder = "1",
                                                imeAction = ImeAction.Next,
                                                onFocusChanged = { isStartNoFocused = it },
                                                onKeyboardAction = {},
                                                modifier = Modifier.weight(1f),
                                            )

                                            Box(
                                                modifier = Modifier.height(60.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = "〜",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }

                                            CardNumberInputBox(
                                                state = endNoState,
                                                label = "最後",
                                                placeholder = effectiveCount.toString(),
                                                imeAction = ImeAction.Done,
                                                onFocusChanged = { isEndNoFocused = it },
                                                onKeyboardAction = { focusManager.clearFocus() },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SegmentedListItem(
                        onClick = { onAudioEnabledChange(!isAudioEnabled) },
                        shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ListItemDefaults.segmentedColors(
                            containerColor = cardContainerColor()
                        ),
                        supportingContent = { Text("単語や意味を自動で読み上げます") },
                        trailingContent = {
                            Switch(checked = isAudioEnabled, onCheckedChange = onAudioEnabledChange)
                        }
                    ) {
                        Text("音声を再生")
                    }
                }

                Surface(
                    color = screenBackgroundColor(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (matchingCount == 0 && items.isNotEmpty()) {
                            Text(
                                text = "選択した条件に一致する単語がありません",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }

                        Button(
                            onClick = {
                                val trackShuffleDeck = isShuffle && avoidRepeatInShuffle
                                val scopeItemIds = if (trackShuffleDeck) {
                                    filterCardItems(
                                        items = items,
                                        selectedParts = selectedParts,
                                        masteryFilter = masteryFilter,
                                    ).mapTo(mutableSetOf()) { it.id }
                                } else {
                                    emptySet()
                                }
                                val filtered = buildCardSessionItems(
                                    items = items,
                                    selectedParts = selectedParts,
                                    masteryFilter = masteryFilter,
                                    startNo = startNo,
                                    endNo = endNo,
                                    isShuffle = isShuffle,
                                    count = effectiveCount,
                                    shuffleSeenIds = shuffleSeenIds,
                                    avoidRepeatInShuffle = avoidRepeatInShuffle,
                                )

                                if (filtered.isNotEmpty()) {
                                    onStartSession(filtered, trackShuffleDeck, scopeItemIds)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            enabled = matchingCount > 0
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_play_arrow),
                                contentDescription = null,
                                modifier = Modifier.size(ButtonDefaults.IconSize),
                            )
                            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                            Text(
                                "学習を開始",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * カード学習画面 & 完了一覧画面（独立したフルスクリーンとして遷移）
 */
@Composable
fun CardPlayScreen(
    sessionItems: List<VocabItem>,
    isAudioEnabled: Boolean = true,
    onToggleAudio: (Boolean) -> Unit = {},
    onPlayAudio: (Int, String) -> Unit,
    onToggleMastered: (VocabItem, Boolean) -> Unit,
    onToggleStarred: (VocabItem, Boolean) -> Unit = { _, _ -> },
    onCardReviewed: (VocabItem) -> Unit = {},
    onDismiss: () -> Unit
) {
    var currentItems by remember { mutableStateOf(sessionItems) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var isMaskRevealed by remember { mutableStateOf(false) }
    var showQuitDialog by remember { mutableStateOf(false) }
    var selectedItemForDetail by remember { mutableStateOf<VocabItem?>(null) }

    // 開始時に最初の英単語音声を再生
    LaunchedEffect(Unit) {
        if (currentItems.isNotEmpty() && isAudioEnabled) {
            onPlayAudio(currentItems[0].no, "en")
        }
    }

    if (currentItems.isEmpty() || currentIndex >= currentItems.size) {
        // 学習完了画面：解いた単語が順番にずらっと並ぶ一覧画面
        BackHandler {
            onDismiss()
        }

        Scaffold(
            containerColor = screenBackgroundColor(),
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = screenBackgroundColor(),
                        scrolledContainerColor = screenBackgroundColor()
                    ),
                    title = {
                        Text("学習完了")
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = "閉じる"
                            )
                        }
                    }
                )
            },
            bottomBar = {
                Surface(
                    color = screenBackgroundColor(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Text(
                                "終了",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = cardContainerColor()
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "${currentItems.size} 個の単語を完了しました",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            val masteredCount = currentItems.count { it.isMastered }
                            Text(
                                "習得: $masteredCount 個 / 未習得: ${currentItems.size - masteredCount} 個",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "今回の単語 (${currentItems.size}語)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                itemsIndexed(
                    currentItems,
                    key = { _, item -> item.id }
                ) { index, item ->
                    VocabItemRow(
                        item = item,
                        index = index,
                        count = currentItems.size,
                        onClick = {
                            selectedItemForDetail = item
                        }
                    )
                }
            }

            if (selectedItemForDetail != null) {
                VocabItemDetailSheet(
                    item = selectedItemForDetail,
                    onDismiss = { selectedItemForDetail = null },
                    onEdit = {},
                    onDelete = {},
                    onToggleMastered = { item, isMastered ->
                        onToggleMastered(item, isMastered)
                        currentItems = currentItems.map {
                            if (it.id == item.id) it.copy(isMastered = isMastered) else it
                        }
                        selectedItemForDetail = selectedItemForDetail?.copy(isMastered = isMastered)
                    },
                    onToggleStarred = { item, isStarred ->
                        onToggleStarred(item, isStarred)
                        currentItems = currentItems.map {
                            if (it.id == item.id) it.copy(isStarred = isStarred) else it
                        }
                        selectedItemForDetail = selectedItemForDetail?.copy(isStarred = isStarred)
                    },
                    onPlayAudio = { item, lang ->
                        onPlayAudio(item.no, lang)
                    }
                )
            }
        }
    } else {
        val currentItem = currentItems[currentIndex]

        BackHandler {
            showQuitDialog = true
        }

        if (showQuitDialog) {
            AlertDialog(
                onDismissRequest = { showQuitDialog = false },
                title = {
                    Text("学習を中断しますか？")
                },
                text = {
                    Text("現在の学習の進行状況は破棄されます。")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showQuitDialog = false
                            onDismiss()
                        }
                    ) {
                        Text("中断する")
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showQuitDialog = false }
                    ) {
                        Text("続ける")
                    }
                }
            )
        }

        Scaffold(
            containerColor = screenBackgroundColor(),
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = screenBackgroundColor(),
                        scrolledContainerColor = screenBackgroundColor()
                    ),
                    title = {
                        Text("${currentIndex + 1} / ${currentItems.size}")
                    },
                    navigationIcon = {
                        IconButton(onClick = { showQuitDialog = true }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = "戻る"
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                val nextStarred = !currentItem.isStarred
                                onToggleStarred(currentItem, nextStarred)
                                currentItems = currentItems.toMutableList().also {
                                    it[currentIndex] = it[currentIndex].copy(isStarred = nextStarred)
                                }
                            },
                        ) {
                            Icon(
                                imageVector = if (currentItem.isStarred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = if (currentItem.isStarred) "スターを外す" else "スターを付ける",
                                tint = if (currentItem.isStarred) {
                                    starAccentColor()
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                        IconButton(onClick = { onToggleAudio(!isAudioEnabled) }) {
                            if (isAudioEnabled) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_volume_up),
                                    contentDescription = "音声をオフにする"
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.VolumeOff,
                                    contentDescription = "音声をオンにする"
                                )
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedContent(
                    targetState = currentIndex,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally { it } + fadeIn()) togetherWith (slideOutHorizontally { -it } + fadeOut())
                        } else {
                            (slideInHorizontally { -it } + fadeIn()) togetherWith (slideOutHorizontally { it } + fadeOut())
                        }
                    },
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    label = "cardFlipTransition"
                ) { targetIndex ->
                    val item = currentItems.getOrNull(targetIndex) ?: return@AnimatedContent
                    val isRevealed = targetIndex != currentIndex || isMaskRevealed
                    val exampleData = remember(item.id, item.note, item.translation) {
                        parseExampleAndTranslation(item.note, item.translation)
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable {
                                if (!isMaskRevealed) {
                                    isMaskRevealed = true
                                    if (isAudioEnabled) {
                                        onPlayAudio(item.no, "ja")
                                    }
                                }
                            },
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(
                            containerColor = cardContainerColor(),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "${item.no}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = item.word,
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )

                            Spacer(Modifier.height(24.dp))

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant
                            )

                            Spacer(Modifier.height(24.dp))

                            FormattedMeaningText(
                                meaning = item.meaning,
                                isMasked = !isRevealed,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )

                            if (exampleData != null) {
                                val exampleAlpha by animateFloatAsState(
                                    targetValue = if (isRevealed) 1f else 0f,
                                    animationSpec = tween(
                                        durationMillis = if (isRevealed) 240 else 120,
                                        delayMillis = if (isRevealed) 60 else 0,
                                        easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f),
                                    ),
                                    label = "exampleAlpha",
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .graphicsLayer { alpha = exampleAlpha },
                                ) {
                                    Spacer(Modifier.height(24.dp))

                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.large,
                                        color = cardInsetContainerColor(),
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            if (exampleData.sentence.isNotBlank()) {
                                                Text(
                                                    text = exampleData.sentence,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                            }

                                            if (exampleData.translation.isNotBlank()) {
                                                if (exampleData.sentence.isBlank()) {
                                                    Text(
                                                        text = "訳",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.primary,
                                                    )
                                                }
                                                Text(
                                                    text = exampleData.translation,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                if (!isMaskRevealed) {
                    Button(
                        onClick = {
                            isMaskRevealed = true
                            if (isAudioEnabled) {
                                onPlayAudio(currentItem.no, "ja")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                    ) {
                        Text(
                            "意味を確認",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 覚えたら押すボタン (左、weight 1f)
                        if (currentItem.isMastered) {
                            FilledTonalButton(
                                onClick = {
                                    onToggleMastered(currentItem, false)
                                    currentItems = currentItems.toMutableList().also {
                                        it[currentIndex] = it[currentIndex].copy(isMastered = false)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_check_circle),
                                    contentDescription = null,
                                    modifier = Modifier.size(ButtonDefaults.IconSize),
                                )
                                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                                Text(
                                    "覚えた",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    onToggleMastered(currentItem, true)
                                    currentItems = currentItems.toMutableList().also {
                                        it[currentIndex] = it[currentIndex].copy(isMastered = true)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_check),
                                    contentDescription = null,
                                    modifier = Modifier.size(ButtonDefaults.IconSize),
                                )
                                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                                Text(
                                    "覚えた",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }

                        // 次に進むボタン (右、weight 1.3f)
                        Button(
                            onClick = {
                                onCardReviewed(currentItem)
                                currentItems = currentItems.toMutableList().also {
                                    it[currentIndex] = it[currentIndex].copy(
                                        reviewCount = currentItem.reviewCount + 1
                                    )
                                }
                                currentIndex++
                                isMaskRevealed = false
                                if (currentIndex < currentItems.size && isAudioEnabled) {
                                    onPlayAudio(currentItems[currentIndex].no, "en")
                                }
                            },
                            modifier = Modifier
                                .weight(1.3f)
                                .height(56.dp),
                        ) {
                            Text(
                                "次に進む",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_forward),
                                contentDescription = null,
                                modifier = Modifier.size(ButtonDefaults.IconSize),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardNumberInputBox(
    state: TextFieldState,
    label: String,
    placeholder: String,
    imeAction: ImeAction,
    onFocusChanged: (Boolean) -> Unit,
    onKeyboardAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }
    val containerColor = if (isFocused) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val borderColor = if (isFocused) {
        MaterialTheme.colorScheme.primary
    } else {
        Color.Transparent
    }
    val textColor = if (isFocused) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        BasicTextField(
            state = state,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(containerColor)
                .border(width = 2.dp, color = borderColor, shape = RoundedCornerShape(12.dp))
                .onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                    onFocusChanged(focusState.isFocused)
                },
            textStyle = MaterialTheme.typography.headlineSmall.copy(
                color = textColor,
                textAlign = TextAlign.Center,
            ),
            lineLimits = TextFieldLineLimits.SingleLine,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            inputTransformation = {
                val filtered = asCharSequence().filter(Char::isDigit).take(5)
                if (filtered.toString() != asCharSequence().toString()) {
                    replace(0, length, filtered.toString())
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = imeAction,
            ),
            onKeyboardAction = { onKeyboardAction() },
            decorator = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (state.text.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center,
                        )
                    }
                    innerTextField()
                }
            },
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@ThemePreviews
@Composable
fun CardSessionScreenPreview() {
    EnVocabTheme {
        Scaffold(
            bottomBar = {
                AppBottomNavigationBar(
                    currentScreen = Screen.Card,
                    onSelectScreen = {}
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())) {
                CardSetupScreen(
                    activeBook = VocabBook(id = "1", name = "Forget 810"),
                    items = listOf(
                        VocabItem(id = "1", bookId = "1", no = 1, part = "1", word = "apple", meaning = "[名] りんご", isMastered = false),
                        VocabItem(id = "2", bookId = "1", no = 2, part = "2", word = "banana", meaning = "[名] バナナ", isMastered = true),
                        VocabItem(id = "3", bookId = "1", no = 3, part = "3", word = "cherry", meaning = "[名] さくらんぼ", isMastered = false)
                    ),
                    onStartSession = { _, _, _ -> },
                    onNavigateToSettings = {}
                )
            }
        }
    }
}

@ThemePreviews
@Composable
fun CardPlayScreenPreview() {
    EnVocabTheme {
        CardPlayScreen(
            sessionItems = listOf(
                VocabItem(
                    id = "4",
                    bookId = "1",
                    no = 4,
                    part = "1",
                    word = "someone",
                    meaning = "（ある）{人}",
                    note = "Someone is singing and their singing voice is wonderful. / 誰かが歌っている．そして，その歌声はすばらしい．",
                    isMastered = false,
                )
            ),
            onPlayAudio = { _, _ -> },
            onToggleMastered = { _, _ -> },
            onDismiss = {},
        )
    }
}
