package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.game.CharacterId
import com.example.game.GameData
import com.example.ui.theme.GoldCoin
import kotlin.math.cos
import kotlin.math.sin

private val AKATSUKI_PORTRAIT_SET = setOf(
    CharacterId.ITACHI, CharacterId.PAIN, CharacterId.KONAN, CharacterId.KISAME,
    CharacterId.DEIDARA, CharacterId.HIDAN, CharacterId.KAKUZU, CharacterId.SASORI
)

private val SKIN_PALE = Color(0xFFF3E4DB)
private val SKIN_WARM = Color(0xFFF2C9A5)
private val SKIN_TAN = Color(0xFFD6A074)
private val SKIN_DARK = Color(0xFF8C5A3C)
private val SKIN_BLUE = Color(0xFF7CA5C8)
private val SKIN_OROCHIMARU = Color(0xFFE7ECF2)

/**
 * Canon anime-accurate 2D portrait badge for all 35 final Naruto/Boruto shinobi.
 * Details match official anime hairstyles, skin tones, markings, headbands, collars, eyes & accessories.
 */
@Composable
fun CharacterPortraitBadge(
    characterId: CharacterId,
    borderColor: Color = GameData.getCharacter(characterId).glowColor,
    auraColor: Color = GameData.getCharacter(characterId).primaryColor,
    isSilhouette: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSilhouette) Brush.verticalGradient(listOf(Color(0xFF0A0614), Color(0xFF06030C)))
                else Brush.radialGradient(listOf(auraColor.copy(alpha = 0.55f), Color(0xFF0B0D18)))
            )
            .border(2.dp, if (isSilhouette) Color.DarkGray else borderColor, RoundedCornerShape(12.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.56f
            val u = w.coerceAtMost(h) / 64f
            val rimCol = if (isSilhouette) Color(0xFF201830) else borderColor

            if (!isSilhouette) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(auraColor.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = w * 0.54f
                    ),
                    radius = w * 0.54f,
                    center = Offset(cx, cy)
                )
            }

            if (isSilhouette) {
                val sil = Color(0xFF080510)
                drawOval(sil, Offset(cx - 22f * u, cy + 8f * u), Size(44f * u, 28f * u))
                drawCircle(rimCol, radius = 16.5f * u, center = Offset(cx, cy - 4f * u))
                drawCircle(sil, radius = 14.5f * u, center = Offset(cx, cy - 4f * u))
                return@Canvas
            }

            val headC = Offset(cx, cy - 4f * u)
            val headR = 14f * u

            // 1. Back hair (long hair silhouettes behind shoulders/head)
            drawPortraitBackHair(characterId, headC, u)

            // 2. Shoulders / canon outfit / high collars
            drawPortraitOutfit(characterId, cx, cy, u, rimCol)

            // 3. Neck & Head skin tone
            val skin = when (characterId) {
                CharacterId.ITACHI, CharacterId.DEIDARA, CharacterId.HIDAN, CharacterId.SASORI,
                CharacterId.KAGUYA, CharacterId.KONAN -> SKIN_PALE
                CharacterId.OROCHIMARU, CharacterId.MITSUKI -> SKIN_OROCHIMARU
                CharacterId.KISAME -> SKIN_BLUE
                CharacterId.KILLER_BEE -> SKIN_DARK
                CharacterId.KAKUZU -> Color(0xFF6B5344)
                CharacterId.GAARA, CharacterId.TOBIRAMA, CharacterId.PAIN, CharacterId.NEJI,
                CharacterId.HINATA, CharacterId.HIMAWARI -> SKIN_PALE
                CharacterId.HASHIRAMA, CharacterId.MADARA, CharacterId.KAWAKI, CharacterId.MIGHT_GUY,
                CharacterId.ROCK_LEE -> SKIN_TAN
                else -> SKIN_WARM
            }
            if (characterId != CharacterId.OBITO) {
                drawRect(skin.copy(alpha = 0.9f), Offset(cx - 5f * u, headC.y + 9f * u), Size(10f * u, 10f * u))
            }
            drawCircle(rimCol.copy(alpha = 0.55f), radius = headR + 1.8f * u, center = headC)
            drawCircle(skin, radius = headR, center = headC)

            // 4. Special face overlays (masks, tear troughs, scars, whiskers, piercings, markings)
            drawPortraitFaceMarkings(characterId, headC, headR, u)

            // 5. Eyes (Sharingan, Mangekyo, Rinnegan, Byakugan, Sage, Gold slit, Sunglasses)
            drawPortraitEyes(characterId, headC, u)

            // 6. Front hair, bangs, horns & headbands
            drawPortraitHairAndBand(characterId, headC, u)
        }
    }
}

private fun DrawScope.drawPortraitBackHair(id: CharacterId, hc: Offset, u: Float) {
    when (id) {
        CharacterId.ITACHI -> {
            // Shoulder-length black hair + low small ponytail tie
            drawOval(Color(0xFF0A0A0F), Offset(hc.x - 17f * u, hc.y - 10f * u), Size(34f * u, 34f * u))
            drawRoundRect(Color(0xFF0A0A0F), Offset(hc.x - 16f * u, hc.y + 8f * u), Size(32f * u, 18f * u), CornerRadius(6f * u))
        }
        CharacterId.MADARA -> {
            drawPath(Path().apply {
                moveTo(hc.x - 22f * u, hc.y - 10f * u)
                lineTo(hc.x - 25f * u, hc.y + 20f * u)
                lineTo(hc.x + 25f * u, hc.y + 20f * u)
                lineTo(hc.x + 22f * u, hc.y - 10f * u)
                close()
            }, Color(0xFF09090B))
        }
        CharacterId.HASHIRAMA -> {
            drawRoundRect(Color(0xFF0D0D12), Offset(hc.x - 17f * u, hc.y - 8f * u), Size(34f * u, 32f * u), CornerRadius(8f * u))
        }
        CharacterId.JIRAIYA -> {
            // Long wild spiky white hair
            drawPath(Path().apply {
                moveTo(hc.x - 20f * u, hc.y - 14f * u)
                lineTo(hc.x - 27f * u, hc.y + 12f * u)
                lineTo(hc.x - 18f * u, hc.y + 24f * u)
                lineTo(hc.x + 18f * u, hc.y + 24f * u)
                lineTo(hc.x + 27f * u, hc.y + 12f * u)
                lineTo(hc.x + 20f * u, hc.y - 14f * u)
                close()
            }, Color(0xFFF1F5F9))
        }
        CharacterId.TSUNADE -> {
            // Twin low blonde ponytails
            drawRoundRect(Color(0xFFFDE047), Offset(hc.x - 21f * u, hc.y + 4f * u), Size(9f * u, 20f * u), CornerRadius(4f * u))
            drawRoundRect(Color(0xFFFDE047), Offset(hc.x + 12f * u, hc.y + 4f * u), Size(9f * u, 20f * u), CornerRadius(4f * u))
        }
        CharacterId.OROCHIMARU -> {
            drawRoundRect(Color(0xFF09090B), Offset(hc.x - 17f * u, hc.y - 10f * u), Size(34f * u, 34f * u), CornerRadius(8f * u))
        }
        CharacterId.KAGUYA -> {
            // Floor-length pale silvery-white hair
            drawRoundRect(Color(0xFFF1F5F9), Offset(hc.x - 21f * u, hc.y - 12f * u), Size(42f * u, 44f * u), CornerRadius(12f * u))
        }
        CharacterId.NEJI -> {
            drawRoundRect(Color(0xFF271F1B), Offset(hc.x - 16f * u, hc.y - 6f * u), Size(32f * u, 30f * u), CornerRadius(8f * u))
        }
        CharacterId.HINATA -> {
            drawRoundRect(Color(0xFF1E1B4B), Offset(hc.x - 17f * u, hc.y - 6f * u), Size(34f * u, 28f * u), CornerRadius(10f * u))
        }
        CharacterId.TEMARI -> {
            // 4 signature blonde spiky ponytails
            val bl = Color(0xFFFDE047)
            drawOval(bl, Offset(hc.x - 25f * u, hc.y - 22f * u), Size(14f * u, 11f * u))
            drawOval(bl, Offset(hc.x + 11f * u, hc.y - 22f * u), Size(14f * u, 11f * u))
            drawOval(bl, Offset(hc.x - 26f * u, hc.y - 5f * u), Size(12f * u, 10f * u))
            drawOval(bl, Offset(hc.x + 14f * u, hc.y - 5f * u), Size(12f * u, 10f * u))
        }
        CharacterId.DEIDARA -> {
            drawRoundRect(Color(0xFFFACC15), Offset(hc.x - 17f * u, hc.y - 12f * u), Size(34f * u, 30f * u), CornerRadius(8f * u))
        }
        else -> Unit
    }
}

private fun DrawScope.drawPortraitOutfit(id: CharacterId, cx: Float, cy: Float, u: Float, rim: Color) {
    val isAkatsuki = id in AKATSUKI_PORTRAIT_SET
    val cloakCol = when {
        id == CharacterId.NARUTO -> Color(0xFFFF6D00)
        id == CharacterId.SASUKE -> Color(0xFF1E3A8A)
        id == CharacterId.SAKURA -> Color(0xFFBE185D)
        id == CharacterId.OBITO -> Color(0xFF111827)
        id == CharacterId.MADARA || id == CharacterId.HASHIRAMA -> Color(0xFF991B1B)
        id == CharacterId.KAKASHI || id == CharacterId.SHIKAMARU -> Color(0xFF166534)
        isAkatsuki -> Color(0xFF0A0A0E)
        id == CharacterId.TOBIRAMA -> Color(0xFF1E40AF)
        id == CharacterId.MINATO -> Color(0xFFF8FAFC)
        id == CharacterId.JIRAIYA -> Color(0xFF991B1B)
        id == CharacterId.TSUNADE -> Color(0xFF4ADE80)
        id == CharacterId.OROCHIMARU -> Color(0xFFE2E8F0)
        id == CharacterId.GAARA -> Color(0xFF7F1D1D)
        id == CharacterId.ROCK_LEE || id == CharacterId.MIGHT_GUY -> Color(0xFF16A34A)
        id == CharacterId.NEJI -> Color(0xFFE2E8F0)
        id == CharacterId.HINATA -> Color(0xFFDDD6FE)
        id == CharacterId.KAGUYA -> Color(0xFFF1F5F9)
        id == CharacterId.BORUTO -> Color(0xFF111827)
        id == CharacterId.SARADA -> Color(0xFF18181B)
        id == CharacterId.MITSUKI -> Color(0xFF1E293B)
        id == CharacterId.KAWAKI -> Color(0xFF18181B)
        id == CharacterId.HIMAWARI -> Color(0xFFF97316)
        id == CharacterId.SHISUI -> Color(0xFF1E293B)
        id == CharacterId.KILLER_BEE -> Color(0xFFF8FAFC)
        id == CharacterId.TEMARI -> Color(0xFF4C1D95)
        else -> Color(0xFF1E293B)
    }
    drawOval(cloakCol, Offset(cx - 22f * u, cy + 9f * u), Size(44f * u, 28f * u))
    drawOval(rim.copy(alpha = 0.7f), Offset(cx - 22f * u, cy + 9f * u), Size(44f * u, 28f * u), style = Stroke(width = 1.6f * u))

    // Specific iconic collars & chest details
    when {
        isAkatsuki -> {
            // High Akatsuki collar lined RED inside
            drawPath(Path().apply {
                moveTo(cx - 15f * u, cy + 12f * u)
                lineTo(cx - 17f * u, cy + 1f * u)
                lineTo(cx - 8f * u, cy + 6f * u)
                lineTo(cx + 8f * u, cy + 6f * u)
                lineTo(cx + 17f * u, cy + 1f * u)
                lineTo(cx + 15f * u, cy + 12f * u)
                close()
            }, Color(0xFF0A0A0E))
            drawLine(Color(0xFFDC2626), Offset(cx - 15f * u, cy + 2.5f * u), Offset(cx - 7f * u, cy + 7.5f * u), strokeWidth = 2.6f * u)
            drawLine(Color(0xFFDC2626), Offset(cx + 15f * u, cy + 2.5f * u), Offset(cx + 7f * u, cy + 7.5f * u), strokeWidth = 2.6f * u)
            // Akatsuki red cloud with white rim
            drawCircle(Color.White, radius = 4.6f * u, center = Offset(cx - 9f * u, cy + 20f * u))
            drawCircle(Color(0xFFDC2626), radius = 3.7f * u, center = Offset(cx - 9f * u, cy + 20f * u))
            drawCircle(Color.White, radius = 3.9f * u, center = Offset(cx - 4f * u, cy + 21f * u))
            drawCircle(Color(0xFFDC2626), radius = 3.0f * u, center = Offset(cx - 4f * u, cy + 21f * u))
            // Itachi mesh shirt + 3-bead necklace
            if (id == CharacterId.ITACHI) {
                drawRect(Color(0xFF1E293B), Offset(cx - 5f * u, cy + 8f * u), Size(10f * u, 11f * u))
                drawCircle(Color(0xFFCBD5E1), radius = 1.6f * u, center = Offset(cx - 3.5f * u, cy + 10.5f * u))
                drawCircle(Color(0xFFCBD5E1), radius = 1.6f * u, center = Offset(cx, cy + 12f * u))
                drawCircle(Color(0xFFCBD5E1), radius = 1.6f * u, center = Offset(cx + 3.5f * u, cy + 10.5f * u))
            }
        }
        id == CharacterId.TOBIRAMA -> {
            // Iconic white fur collar
            for (i in -3..3) {
                drawCircle(Color(0xFFF8FAFC), radius = 4.4f * u, center = Offset(cx + i * 5f * u, cy + 11f * u))
            }
        }
        id == CharacterId.MINATO -> {
            // Hokage white cloak with red flames at bottom
            drawLine(Color(0xFFDC2626), Offset(cx - 16f * u, cy + 22f * u), Offset(cx - 9f * u, cy + 15f * u), strokeWidth = 3f * u)
            drawLine(Color(0xFFDC2626), Offset(cx + 16f * u, cy + 22f * u), Offset(cx + 9f * u, cy + 15f * u), strokeWidth = 3f * u)
        }
        id == CharacterId.BORUTO -> {
            // TBV black cloak with hot-pink lining
            drawLine(Color(0xFFEC4899), Offset(cx - 14f * u, cy + 9f * u), Offset(cx - 6f * u, cy + 24f * u), strokeWidth = 3f * u)
            drawLine(Color(0xFFEC4899), Offset(cx + 14f * u, cy + 9f * u), Offset(cx + 6f * u, cy + 24f * u), strokeWidth = 3f * u)
        }
        id == CharacterId.SARADA -> {
            // Cropped jacket red accent
            drawLine(Color(0xFFEF4444), Offset(cx - 10f * u, cy + 11f * u), Offset(cx + 10f * u, cy + 11f * u), strokeWidth = 2.6f * u)
        }
        id == CharacterId.OROCHIMARU -> {
            // Giant purple rope belt peeking at bottom
            drawLine(Color(0xFF9333EA), Offset(cx - 16f * u, cy + 21f * u), Offset(cx + 16f * u, cy + 21f * u), strokeWidth = 4.5f * u, cap = StrokeCap.Round)
        }
        id == CharacterId.MIGHT_GUY || id == CharacterId.ROCK_LEE -> {
            // Guy red scarf / Lee green jumpsuit collar
            if (id == CharacterId.MIGHT_GUY) {
                drawLine(Color(0xFFDC2626), Offset(cx - 13f * u, cy + 11f * u), Offset(cx + 13f * u, cy + 11f * u), strokeWidth = 5f * u, cap = StrokeCap.Round)
            }
        }
        id == CharacterId.KAGUYA -> {
            // Black magatama collar necklace
            for (i in -2..2) {
                drawCircle(Color(0xFF09090B), radius = 2.2f * u, center = Offset(cx + i * 5f * u, cy + 12f * u))
            }
        }
        id == CharacterId.KILLER_BEE -> {
            drawRect(Color(0xFF1E3A8A), Offset(cx - 7f * u, cy + 10f * u), Size(14f * u, 14f * u))
            drawLine(Color(0xFFF8FAFC), Offset(cx - 16f * u, cy + 11f * u), Offset(cx + 16f * u, cy + 11f * u), strokeWidth = 4f * u, cap = StrokeCap.Round)
        }
        id == CharacterId.GAARA -> {
            // Sand gourd strap across chest
            drawLine(Color(0xFFE2E8F0), Offset(cx - 14f * u, cy + 10f * u), Offset(cx + 14f * u, cy + 24f * u), strokeWidth = 4f * u)
        }
    }
}

private fun DrawScope.drawPortraitFaceMarkings(id: CharacterId, hc: Offset, hr: Float, u: Float) {
    when (id) {
        CharacterId.OBITO -> {
            // Full orange swirl mask
            drawCircle(Color(0xFFEA580C), radius = hr, center = hc)
            drawCircle(Color(0xFF111827), radius = 9.5f * u, center = hc, style = Stroke(width = 1.8f * u))
            drawCircle(Color(0xFF111827), radius = 4.2f * u, center = Offset(hc.x + 4.8f * u, hc.y + 1f * u))
        }
        CharacterId.NARUTO, CharacterId.BORUTO, CharacterId.HIMAWARI -> {
            // Whisker marks (3 Naruto, 2 Boruto/Himawari)
            val wc = Color(0xFF9A3412)
            val lines = if (id == CharacterId.NARUTO) listOf(1.5f, 3.8f, 6.1f) else listOf(2.5f, 5.2f)
            for (dy in lines) {
                drawLine(wc, Offset(hc.x - 10.5f * u, hc.y + dy * u), Offset(hc.x - 5f * u, hc.y + (dy + 0.5f) * u), strokeWidth = 1.1f * u)
                drawLine(wc, Offset(hc.x + 10.5f * u, hc.y + dy * u), Offset(hc.x + 5f * u, hc.y + (dy + 0.5f) * u), strokeWidth = 1.1f * u)
            }
            if (id == CharacterId.BORUTO) {
                // Vertical TBV right-eye scar
                drawLine(Color(0xFF991B1B), Offset(hc.x - 5.2f * u, hc.y - 6.5f * u), Offset(hc.x - 4.8f * u, hc.y + 7.5f * u), strokeWidth = 1.5f * u, cap = StrokeCap.Round)
            }
        }
        CharacterId.ITACHI -> {
            // Iconic tear-trough stress lines from inner eyes down cheeks
            drawLine(Color(0xFF52525B), Offset(hc.x - 3.5f * u, hc.y + 3f * u), Offset(hc.x - 7.5f * u, hc.y + 9f * u), strokeWidth = 1.3f * u)
            drawLine(Color(0xFF52525B), Offset(hc.x + 3.5f * u, hc.y + 3f * u), Offset(hc.x + 7.5f * u, hc.y + 9f * u), strokeWidth = 1.3f * u)
        }
        CharacterId.TOBIRAMA -> {
            // 3 Senju red facial stripes (cheeks + chin)
            val rc = Color(0xFFDC2626)
            drawLine(rc, Offset(hc.x - 9f * u, hc.y + 3.5f * u), Offset(hc.x - 5f * u, hc.y + 6.5f * u), strokeWidth = 1.5f * u)
            drawLine(rc, Offset(hc.x + 9f * u, hc.y + 3.5f * u), Offset(hc.x + 5f * u, hc.y + 6.5f * u), strokeWidth = 1.5f * u)
            drawLine(rc, Offset(hc.x, hc.y + 8f * u), Offset(hc.x, hc.y + 12f * u), strokeWidth = 1.6f * u)
        }
        CharacterId.JIRAIYA -> {
            // Red teardrop streaks from eyes
            drawLine(Color(0xFFDC2626), Offset(hc.x - 6f * u, hc.y + 3f * u), Offset(hc.x - 8f * u, hc.y + 10.5f * u), strokeWidth = 2f * u)
            drawLine(Color(0xFFDC2626), Offset(hc.x + 6f * u, hc.y + 3f * u), Offset(hc.x + 8f * u, hc.y + 10.5f * u), strokeWidth = 2f * u)
        }
        CharacterId.OROCHIMARU -> {
            // Purple eyeshadow markings
            drawLine(Color(0xFF7E22CE), Offset(hc.x - 8.5f * u, hc.y - 0.5f * u), Offset(hc.x - 3f * u, hc.y - 0.5f * u), strokeWidth = 2f * u)
            drawLine(Color(0xFF7E22CE), Offset(hc.x + 3f * u, hc.y - 0.5f * u), Offset(hc.x + 8.5f * u, hc.y - 0.5f * u), strokeWidth = 2f * u)
        }
        CharacterId.PAIN -> {
            // Nose bridge & cheek black chakra piercings
            val pc = Color(0xFF1E293B)
            drawCircle(pc, radius = 1.1f * u, center = Offset(hc.x - 2f * u, hc.y + 3.5f * u))
            drawCircle(pc, radius = 1.1f * u, center = Offset(hc.x + 2f * u, hc.y + 3.5f * u))
            drawCircle(pc, radius = 1.1f * u, center = Offset(hc.x - 7.5f * u, hc.y + 5f * u))
            drawCircle(pc, radius = 1.1f * u, center = Offset(hc.x + 7.5f * u, hc.y + 5f * u))
            drawCircle(pc, radius = 1.1f * u, center = Offset(hc.x - 5.5f * u, hc.y + 7.5f * u))
            drawCircle(pc, radius = 1.1f * u, center = Offset(hc.x + 5.5f * u, hc.y + 7.5f * u))
        }
        CharacterId.KISAME -> {
            // Shark gill marks on cheeks
            val gc = Color(0xFF1E3A8A)
            for (dy in listOf(2f, 4.5f, 7f)) {
                drawLine(gc, Offset(hc.x - 10.5f * u, hc.y + dy * u), Offset(hc.x - 6f * u, hc.y + (dy + 0.8f) * u), strokeWidth = 1.4f * u)
                drawLine(gc, Offset(hc.x + 10.5f * u, hc.y + dy * u), Offset(hc.x + 6f * u, hc.y + (dy + 0.8f) * u), strokeWidth = 1.4f * u)
            }
        }
        CharacterId.GAARA -> {
            // Iconic black eyeliner rings + red "Love" kanji mark
            drawCircle(Color(0xFF09090B), radius = 4.2f * u, center = Offset(hc.x - 5.2f * u, hc.y + 1f * u))
            drawCircle(Color(0xFF09090B), radius = 4.2f * u, center = Offset(hc.x + 5.2f * u, hc.y + 1f * u))
            drawCircle(Color(0xFFDC2626), radius = 2f * u, center = Offset(hc.x - 5f * u, hc.y - 7.5f * u))
        }
        CharacterId.KAKASHI -> {
            // Iconic dark navy face mask covering lower face
            drawRoundRect(Color(0xFF1E293B), Offset(hc.x - 13.5f * u, hc.y + 3f * u), Size(27f * u, 12f * u), CornerRadius(6f * u))
        }
        CharacterId.KAKUZU -> {
            // Full dark lower mask covering nose & mouth
            drawRoundRect(Color(0xFF0F172A), Offset(hc.x - 13.5f * u, hc.y + 2.5f * u), Size(27f * u, 12.5f * u), CornerRadius(6f * u))
            drawLine(Color(0xFF475569), Offset(hc.x - 11f * u, hc.y + 3f * u), Offset(hc.x + 11f * u, hc.y + 3f * u), strokeWidth = 1.4f * u)
        }
        CharacterId.KILLER_BEE -> {
            // Blonde goatee
            drawOval(Color(0xFFFDE047), Offset(hc.x - 3f * u, hc.y + 9f * u), Size(6f * u, 5f * u))
        }
        CharacterId.TSUNADE, CharacterId.SAKURA -> {
            // Purple Byakugou diamond on forehead
            val s = Path().apply {
                moveTo(hc.x, hc.y - 9.5f * u)
                lineTo(hc.x + 2.6f * u, hc.y - 6.2f * u)
                lineTo(hc.x, hc.y - 2.9f * u)
                lineTo(hc.x - 2.6f * u, hc.y - 6.2f * u)
                close()
            }
            drawPath(s, Color(0xFF7E22CE))
        }
        CharacterId.KAGUYA -> {
            // Forehead Rinne-Sharingan red third eye
            drawOval(Color(0xFFDC2626), Offset(hc.x - 3.5f * u, hc.y - 9.5f * u), Size(7f * u, 4.5f * u))
            drawCircle(Color(0xFF09090B), radius = 1.1f * u, center = Offset(hc.x, hc.y - 7.2f * u))
        }
        CharacterId.ROCK_LEE, CharacterId.MIGHT_GUY -> {
            // Thick iconic bushy eyebrows
            drawLine(Color(0xFF09090B), Offset(hc.x - 9.5f * u, hc.y - 3.5f * u), Offset(hc.x - 2f * u, hc.y - 2.5f * u), strokeWidth = 3f * u, cap = StrokeCap.Round)
            drawLine(Color(0xFF09090B), Offset(hc.x + 9.5f * u, hc.y - 3.5f * u), Offset(hc.x + 2f * u, hc.y - 2.5f * u), strokeWidth = 3f * u, cap = StrokeCap.Round)
        }
        CharacterId.KAWAKI -> {
            // Karma diamond mark on left cheek
            drawLine(Color(0xFF1E293B), Offset(hc.x + 6f * u, hc.y + 4.5f * u), Offset(hc.x + 9f * u, hc.y + 8f * u), strokeWidth = 1.5f * u)
        }
        else -> Unit
    }
}

private fun DrawScope.drawPortraitEyes(id: CharacterId, hc: Offset, u: Float) {
    val lx = hc.x - 5.2f * u
    val rx = hc.x + 5.2f * u
    val ey = hc.y + 1f * u

    when (id) {
        CharacterId.OBITO -> {
            drawCircle(Color(0xFFEF4444), radius = 2.6f * u, center = Offset(rx, ey))
        }
        CharacterId.KILLER_BEE -> {
            // Iconic cool oval sunglasses
            drawRoundRect(Color(0xFF09090B), Offset(hc.x - 11.5f * u, ey - 3.2f * u), Size(23f * u, 6.4f * u), CornerRadius(3f * u))
            drawLine(Color(0xFF64748B), Offset(hc.x - 9f * u, ey - 1.4f * u), Offset(hc.x - 4f * u, ey - 1.4f * u), strokeWidth = 1.2f * u)
        }
        CharacterId.ITACHI, CharacterId.SHISUI, CharacterId.SARADA, CharacterId.SASUKE -> {
            // Red Sharingan / Mangekyo eyes
            for (ex in listOf(lx, rx)) {
                drawCircle(Color(0xFFDC2626), radius = 2.9f * u, center = Offset(ex, ey))
                drawCircle(Color(0xFF09090B), radius = 1.1f * u, center = Offset(ex, ey))
                if (id == CharacterId.ITACHI || id == CharacterId.SHISUI) {
                    // Subtle 3-blade pinwheel hint
                    for (k in 0..2) {
                        val a = k * 2.094f
                        drawLine(Color(0xFF09090B), Offset(ex, ey), Offset(ex + cos(a) * 2.4f * u, ey + sin(a) * 2.4f * u), strokeWidth = 0.8f * u)
                    }
                }
            }
            if (id == CharacterId.SARADA) {
                // Iconic red glasses!
                drawRect(Color(0xFFDC2626), Offset(lx - 4.2f * u, ey - 3.4f * u), Size(8.4f * u, 6.2f * u), style = Stroke(width = 1.4f * u))
                drawRect(Color(0xFFDC2626), Offset(rx - 4.2f * u, ey - 3.4f * u), Size(8.4f * u, 6.2f * u), style = Stroke(width = 1.4f * u))
                drawLine(Color(0xFFDC2626), Offset(lx + 4.2f * u, ey - 0.5f * u), Offset(rx - 4.2f * u, ey - 0.5f * u), strokeWidth = 1.4f * u)
            }
        }
        CharacterId.PAIN, CharacterId.MADARA -> {
            // Purple Rinnegan concentric rings
            for (ex in listOf(lx, rx)) {
                drawCircle(Color(0xFFC084FC), radius = 3.1f * u, center = Offset(ex, ey))
                drawCircle(Color(0xFF3B0764), radius = 2.0f * u, center = Offset(ex, ey), style = Stroke(width = 0.8f * u))
                drawCircle(Color(0xFF09090B), radius = 0.9f * u, center = Offset(ex, ey))
            }
        }
        CharacterId.KAKUZU -> {
            // Red sclera + glowing neon green iris
            for (ex in listOf(lx, rx)) {
                drawCircle(Color(0xFF991B1B), radius = 3.0f * u, center = Offset(ex, ey))
                drawCircle(Color(0xFF4ADE80), radius = 1.6f * u, center = Offset(ex, ey))
            }
        }
        CharacterId.NEJI, CharacterId.HINATA, CharacterId.KAGUYA -> {
            // Lavender-white Byakugan
            for (ex in listOf(lx, rx)) {
                drawCircle(Color(0xFFF1F5F9), radius = 2.9f * u, center = Offset(ex, ey))
                drawCircle(Color(0xFFC4B5FD), radius = 2.9f * u, center = Offset(ex, ey), style = Stroke(width = 0.9f * u))
            }
        }
        CharacterId.OROCHIMARU, CharacterId.MITSUKI -> {
            // Gold snake slit eyes
            for (ex in listOf(lx, rx)) {
                drawCircle(GoldCoin, radius = 2.7f * u, center = Offset(ex, ey))
                drawLine(Color(0xFF09090B), Offset(ex, ey - 2.2f * u), Offset(ex, ey + 2.2f * u), strokeWidth = 1.1f * u)
            }
        }
        CharacterId.DEIDARA -> {
            // Scope over left eye + blue right eye
            drawCircle(Color(0xFF38BDF8), radius = 2.6f * u, center = Offset(lx, ey))
            drawCircle(Color(0xFF475569), radius = 3.8f * u, center = Offset(rx, ey))
            drawCircle(Color(0xFF94A3B8), radius = 2.4f * u, center = Offset(rx, ey))
        }
        else -> {
            val eyeCol = when (id) {
                CharacterId.NARUTO, CharacterId.MINATO, CharacterId.BORUTO, CharacterId.HIMAWARI, CharacterId.KAKASHI -> Color(0xFF38BDF8)
                CharacterId.SAKURA, CharacterId.HASHIRAMA, CharacterId.TEMARI -> Color(0xFF4ADE80)
                CharacterId.TOBIRAMA -> Color(0xFFEF4444)
                CharacterId.TSUNADE, CharacterId.KONAN, CharacterId.SASORI -> Color(0xFFF59E0B)
                CharacterId.HIDAN -> Color(0xFFA855F7)
                CharacterId.GAARA -> Color(0xFF2DD4BF)
                else -> Color(0xFF1E293B)
            }
            for (ex in listOf(lx, rx)) {
                drawCircle(Color.White, radius = 2.7f * u, center = Offset(ex, ey))
                drawCircle(eyeCol, radius = 1.8f * u, center = Offset(ex, ey))
            }
        }
    }
}

private fun DrawScope.drawPortraitHairAndBand(id: CharacterId, hc: Offset, u: Float) {
    val hairCol = when (id) {
        CharacterId.NARUTO, CharacterId.MINATO, CharacterId.DEIDARA, CharacterId.BORUTO -> Color(0xFFFACC15)
        CharacterId.TSUNADE, CharacterId.TEMARI -> Color(0xFFFDE047)
        CharacterId.TOBIRAMA, CharacterId.KAKASHI, CharacterId.JIRAIYA, CharacterId.HIDAN, CharacterId.KAGUYA -> Color(0xFFE2E8F0)
        CharacterId.MITSUKI -> Color(0xFFBAE6FD)
        CharacterId.PAIN, CharacterId.GAARA, CharacterId.SASORI -> Color(0xFFEA580C)
        CharacterId.KONAN -> Color(0xFF3B82F6)
        CharacterId.KISAME -> Color(0xFF1D4ED8)
        CharacterId.HINATA, CharacterId.HIMAWARI -> Color(0xFF1E1B4B)
        CharacterId.SAKURA -> Color(0xFFFF6BB5)
        CharacterId.NEJI -> Color(0xFF271F1B)
        else -> Color(0xFF0A0A0F)
    }

    when (id) {
        CharacterId.OBITO -> Unit // Mask covers full head
        CharacterId.ITACHI -> {
            // Center-parted black hair with long face-framing bangs down BOTH cheeks!
            drawPath(Path().apply {
                moveTo(hc.x - 16f * u, hc.y + 8f * u)
                lineTo(hc.x - 17f * u, hc.y - 12f * u)
                quadraticTo(hc.x, hc.y - 23f * u, hc.x + 17f * u, hc.y - 12f * u)
                lineTo(hc.x + 16f * u, hc.y + 8f * u)
                lineTo(hc.x + 10.5f * u, hc.y + 13f * u)
                lineTo(hc.x + 9.5f * u, hc.y - 5f * u)
                lineTo(hc.x, hc.y - 9f * u)
                lineTo(hc.x - 9.5f * u, hc.y - 5f * u)
                lineTo(hc.x - 10.5f * u, hc.y + 13f * u)
                close()
            }, Color(0xFF0A0A0F))
        }
        CharacterId.ROCK_LEE, CharacterId.MIGHT_GUY -> {
            // Iconic shiny black bowl cut
            drawArc(Color(0xFF09090B), 180f, 180f, true, Offset(hc.x - 16f * u, hc.y - 19f * u), Size(32f * u, 28f * u))
            drawLine(Color(0xFF475569), Offset(hc.x - 9f * u, hc.y - 11f * u), Offset(hc.x + 9f * u, hc.y - 11f * u), strokeWidth = 2f * u)
        }
        CharacterId.KAWAKI -> {
            // Black hair on top, blonde undercut sides
            drawOval(Color(0xFFFDE047), Offset(hc.x - 16f * u, hc.y - 12f * u), Size(32f * u, 16f * u))
            drawPath(Path().apply {
                moveTo(hc.x - 13f * u, hc.y - 8f * u)
                lineTo(hc.x - 10f * u, hc.y - 22f * u)
                lineTo(hc.x, hc.y - 18f * u)
                lineTo(hc.x + 9f * u, hc.y - 23f * u)
                lineTo(hc.x + 14f * u, hc.y - 8f * u)
                close()
            }, Color(0xFF09090B))
        }
        CharacterId.KAGUYA -> {
            // Iconic twin white rabbit-like horns + center-parted bangs
            drawPath(Path().apply {
                moveTo(hc.x - 16f * u, hc.y - 4f * u)
                quadraticTo(hc.x, hc.y - 22f * u, hc.x + 16f * u, hc.y - 4f * u)
                lineTo(hc.x + 12f * u, hc.y - 10f * u)
                lineTo(hc.x, hc.y - 14f * u)
                lineTo(hc.x - 12f * u, hc.y - 10f * u)
                close()
            }, Color(0xFFF1F5F9))
            drawLine(Color(0xFFE2E8F0), Offset(hc.x - 8f * u, hc.y - 13f * u), Offset(hc.x - 15f * u, hc.y - 27f * u), strokeWidth = 4.2f * u, cap = StrokeCap.Round)
            drawLine(Color(0xFFE2E8F0), Offset(hc.x + 8f * u, hc.y - 13f * u), Offset(hc.x + 15f * u, hc.y - 27f * u), strokeWidth = 4.2f * u, cap = StrokeCap.Round)
        }
        CharacterId.SHIKAMARU -> {
            // High spiky ponytail pointing straight up-back
            drawPath(Path().apply {
                moveTo(hc.x - 14f * u, hc.y - 6f * u)
                lineTo(hc.x - 8f * u, hc.y - 16f * u)
                lineTo(hc.x + 2f * u, hc.y - 28f * u)
                lineTo(hc.x + 11f * u, hc.y - 24f * u)
                lineTo(hc.x + 6f * u, hc.y - 14f * u)
                lineTo(hc.x + 14f * u, hc.y - 6f * u)
                close()
            }, Color(0xFF0A0A0F))
        }
        CharacterId.SAKURA -> {
            drawPath(Path().apply {
                moveTo(hc.x - 16f * u, hc.y + 9f * u)
                quadraticTo(hc.x - 18f * u, hc.y - 21f * u, hc.x, hc.y - 20f * u)
                quadraticTo(hc.x + 18f * u, hc.y - 21f * u, hc.x + 16f * u, hc.y + 9f * u)
                lineTo(hc.x + 11f * u, hc.y - 7f * u)
                lineTo(hc.x - 11f * u, hc.y - 7f * u)
                close()
            }, Color(0xFFFF6BB5))
        }
        else -> {
            val sp = Path().apply {
                moveTo(hc.x - 15f * u, hc.y - 4f * u)
                lineTo(hc.x - 20f * u, hc.y - 18f * u)
                lineTo(hc.x - 7f * u, hc.y - 14f * u)
                lineTo(hc.x, hc.y - 25f * u)
                lineTo(hc.x + 7f * u, hc.y - 14f * u)
                lineTo(hc.x + 20f * u, hc.y - 18f * u)
                lineTo(hc.x + 15f * u, hc.y - 4f * u)
                close()
            }
            drawPath(sp, hairCol)
            if (id == CharacterId.KONAN) {
                // Iconic light blue paper rose flower in hair!
                drawCircle(Color(0xFFE0F2FE), radius = 5f * u, center = Offset(hc.x + 11f * u, hc.y - 13f * u))
                drawCircle(Color(0xFF38BDF8), radius = 2.4f * u, center = Offset(hc.x + 11f * u, hc.y - 13f * u))
            }
            if (id == CharacterId.KAKUZU) {
                // Full dark hood covering head
                drawArc(Color(0xFF0F172A), 180f, 180f, true, Offset(hc.x - 16f * u, hc.y - 19f * u), Size(32f * u, 28f * u))
            }
        }
    }

    // Headbands (exact village/slashed style!)
    val hasBand = id in setOf(
        CharacterId.NARUTO, CharacterId.KAKASHI, CharacterId.HASHIRAMA, CharacterId.TOBIRAMA,
        CharacterId.JIRAIYA, CharacterId.ITACHI, CharacterId.PAIN, CharacterId.KISAME,
        CharacterId.DEIDARA, CharacterId.KAKUZU, CharacterId.SASORI, CharacterId.NEJI,
        CharacterId.BORUTO, CharacterId.KILLER_BEE, CharacterId.TEMARI
    )
    if (hasBand) {
        val isSlashed = id in AKATSUKI_PORTRAIT_SET || id == CharacterId.BORUTO
        val bandCol = when {
            id == CharacterId.HASHIRAMA || id == CharacterId.JIRAIYA -> Color(0xFF991B1B)
            id in AKATSUKI_PORTRAIT_SET || id == CharacterId.BORUTO -> Color(0xFF0F172A)
            id == CharacterId.TOBIRAMA -> Color(0xFF64748B)
            else -> Color(0xFF1E3A8A)
        }
        drawRect(bandCol, Offset(hc.x - 14.5f * u, hc.y - 9.5f * u), Size(29f * u, 5.6f * u))
        drawRect(Color(0xFFCBD5E1), Offset(hc.x - 7.5f * u, hc.y - 9f * u), Size(15f * u, 4.6f * u))
        if (isSlashed) {
            // Slashed rogue shinobi line across metal plate
            drawLine(Color(0xFF1E293B), Offset(hc.x - 6.5f * u, hc.y - 6.7f * u), Offset(hc.x + 6.5f * u, hc.y - 6.7f * u), strokeWidth = 1.6f * u)
        }
        if (id == CharacterId.JIRAIYA) {
            // Red "Oil" kanji dot
            drawCircle(Color(0xFFDC2626), radius = 1.8f * u, center = Offset(hc.x, hc.y - 6.7f * u))
        }
    }
}
