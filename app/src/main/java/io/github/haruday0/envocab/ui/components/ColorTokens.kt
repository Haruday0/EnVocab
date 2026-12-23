package io.github.haruday0.envocab.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

/**
 * 画面のキャンバス背景色
 * ライトテーマ: surfaceContainer (Tone 94)
 * ダークテーマ: surface (Tone 6)
 */
@Composable
fun screenBackgroundColor(): Color =
    if (isSystemInDarkTheme()) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainer

/**
 * カードおよびグルーピングされたリストアイテムの背景色
 * ライトテーマ: surface (Tone 98 / 白)
 * ダークテーマ: surfaceContainerHighest (Tone 22)
 */
@Composable
fun cardContainerColor(): Color =
    if (isSystemInDarkTheme()) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surface

/**
 * カード内の補助セクション（例文ボックス等）の背景色
 * ライトテーマ: surfaceContainer (Tone 94)
 * ダークテーマ: surfaceContainerHigh (Tone 17)
 */
@Composable
fun cardInsetContainerColor(): Color =
    if (isSystemInDarkTheme()) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainer

/**
 * 検索画面の初期表示バッジに使用するスカラップ形状
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun searchEmptyBadgeShape(): Shape =
    MaterialShapes.Cookie9Sided.toShape()

/**
 * スター付き単語のアクセントカラー
 */
@Composable
fun starAccentColor(): Color =
    if (isSystemInDarkTheme()) Color(0xFFFBBF24) else Color(0xFFD97706)

/**
 * 単語ごとの学習回数ドーナツグラフ用の配色（0回はグレー、1回以上は8色パレットを循環）
 */
@Composable
fun reviewCountSegmentColor(reviewCount: Int): Color {
    if (reviewCount <= 0) {
        return MaterialTheme.colorScheme.outlineVariant
    }
    val palette = if (isSystemInDarkTheme()) {
        listOf(
            Color(0xFF60A5FA),
            Color(0xFF34D399),
            Color(0xFFFBBF24),
            Color(0xFFA78BFA),
            Color(0xFFF472B6),
            Color(0xFF2DD4BF),
            Color(0xFFFB923C),
            Color(0xFF818CF8),
        )
    } else {
        listOf(
            Color(0xFF2563EB),
            Color(0xFF059669),
            Color(0xFFD97706),
            Color(0xFF7C3AED),
            Color(0xFFDB2777),
            Color(0xFF0D9488),
            Color(0xFFEA580C),
            Color(0xFF4F46E5),
        )
    }
    return palette[(reviewCount - 1) % palette.size]
}
