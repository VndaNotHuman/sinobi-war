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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.game.CharacterId
import com.example.game.GameData
import com.example.ui.theme.GoldCoin

private val AKATSUKI_SET = setOf(
    CharacterId.ITACHI, CharacterId.PAIN, CharacterId.KONAN, CharacterId.KISAME,
    CharacterId.DEIDARA, CharacterId.HIDAN, CharacterId.KAKUZU, CharacterId.SASORI
)

/**
 * Crisp anti-aliased shinobi portrait badge for all 35 final Naruto/Boruto heroes.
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
            val u = (w.coerceAtMost(h)) / 64f
            val bodyCol = if (isSilhouette) Color(0xFF080510) else Color(0xFF0E091A)
            val rimCol = if (isSilhouette) Color(0xFF201830) else borderColor

            if (!isSilhouette) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(auraColor.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = w * 0.52f
                    ),
                    radius = w * 0.52f,
                    center = Offset(cx, cy)
                )
            }

            // Shoulders / cloak / Konoha vest
            val shoulderCol = when {
                isSilhouette -> bodyCol
                characterId == CharacterId.NARUTO -> Color(0xFFFF6D00)
                characterId == CharacterId.SASUKE -> Color(0xFF1E3A8A)
                characterId == CharacterId.SAKURA -> Color(0xFFBE185D)
                characterId == CharacterId.OBITO -> Color(0xFF111827)
                characterId == CharacterId.MADARA -> Color(0xFFB91C1C)
                characterId == CharacterId.KAKASHI -> Color(0xFF15803D)
                characterId == CharacterId.HASHIRAMA -> Color(0xFF991B1B)
                characterId in AKATSUKI_SET -> Color(0xFF0F172A)
                characterId == CharacterId.KAGUYA -> Color(0xFFF1F5F9)
                characterId == CharacterId.MINATO -> Color(0xFFF8FAFC)
                characterId == CharacterId.TOBIRAMA -> Color(0xFF1E40AF)
                characterId == CharacterId.JIRAIYA -> Color(0xFF991B1B)
                characterId == CharacterId.TSUNADE -> Color(0xFF15803D)
                characterId == CharacterId.OROCHIMARU -> Color(0xFF334155)
                characterId == CharacterId.GAARA -> Color(0xFF7F1D1D)
                characterId == CharacterId.ROCK_LEE || characterId == CharacterId.MIGHT_GUY -> Color(0xFF16A34A)
                characterId == CharacterId.BORUTO || characterId == CharacterId.KAWAKI -> Color(0xFF18181B)
                else -> auraColor.copy(alpha = 0.85f)
            }
            drawOval(shoulderCol, Offset(cx - 22f * u, cy + 8f * u), Size(44f * u, 28f * u))
            drawOval(rimCol, Offset(cx - 22f * u, cy + 8f * u), Size(44f * u, 28f * u), style = Stroke(width = 2f * u))

            // Akatsuki red cloud mark on cloak
            if (!isSilhouette && characterId in AKATSUKI_SET) {
                drawCircle(Color(0xFFDC2626), radius = 4.2f * u, center = Offset(cx - 8f * u, cy + 19f * u))
                drawCircle(Color(0xFFDC2626), radius = 3.2f * u, center = Offset(cx - 3f * u, cy + 19.5f * u))
                drawCircle(Color(0xFFDC2626), radius = 3.8f * u, center = Offset(cx + 8f * u, cy + 20f * u))
            }

            val headC = Offset(cx, cy - 4f * u)
            val headR = 14.5f * u

            // Head circle
            drawCircle(rimCol, radius = headR + 2.2f * u, center = headC)
            drawCircle(bodyCol, radius = headR, center = headC)

            if (!isSilhouette) {
                when (characterId) {
                    CharacterId.NARUTO -> {
                        val yh = Path().apply {
                            moveTo(cx - 14f * u, headC.y - 6f * u)
                            lineTo(cx - 18f * u, headC.y - 20f * u)
                            lineTo(cx - 7f * u, headC.y - 14f * u)
                            lineTo(cx, headC.y - 26f * u)
                            lineTo(cx + 7f * u, headC.y - 14f * u)
                            lineTo(cx + 18f * u, headC.y - 20f * u)
                            lineTo(cx + 14f * u, headC.y - 6f * u)
                            close()
                        }
                        drawPath(yh, Color(0xFFFFD600))
                        drawPath(yh, Color(0xFFFF8C00), style = Stroke(width = 1.6f * u))
                        drawRect(Color(0xFF1E3A8A), Offset(cx - 14f * u, headC.y - 9f * u), Size(28f * u, 6f * u))
                        drawRect(Color(0xFFE2E8F0), Offset(cx - 8f * u, headC.y - 8.5f * u), Size(16f * u, 5f * u))
                        drawLine(Color(0xFF9A3412), Offset(cx - 10f * u, headC.y + 3f * u), Offset(cx - 4f * u, headC.y + 4f * u), strokeWidth = 1.3f * u)
                        drawLine(Color(0xFF9A3412), Offset(cx + 10f * u, headC.y + 3f * u), Offset(cx + 4f * u, headC.y + 4f * u), strokeWidth = 1.3f * u)
                    }
                    CharacterId.SASUKE -> {
                        val bh = Path().apply {
                            moveTo(cx - 16f * u, headC.y + 2f * u)
                            lineTo(cx - 21f * u, headC.y - 15f * u)
                            lineTo(cx - 8f * u, headC.y - 12f * u)
                            lineTo(cx, headC.y - 25f * u)
                            lineTo(cx + 10f * u, headC.y - 13f * u)
                            lineTo(cx + 21f * u, headC.y - 16f * u)
                            lineTo(cx + 15f * u, headC.y + 2f * u)
                            close()
                        }
                        drawPath(bh, Color(0xFF0F172A))
                        drawPath(bh, Color(0xFFA855F7), style = Stroke(width = 1.4f * u))
                        drawLine(Color(0xFFDDD6FE), Offset(cx + 12f * u, cy + 20f * u), Offset(cx + 26f * u, cy - 16f * u), strokeWidth = 3f * u, cap = StrokeCap.Round)
                    }
                    CharacterId.SAKURA -> {
                        val ph = Path().apply {
                            moveTo(cx - 16f * u, headC.y + 10f * u)
                            quadraticTo(cx - 18f * u, headC.y - 22f * u, cx, headC.y - 20f * u)
                            quadraticTo(cx + 18f * u, headC.y - 22f * u, cx + 16f * u, headC.y + 10f * u)
                            lineTo(cx + 11f * u, headC.y - 6f * u)
                            lineTo(cx - 11f * u, headC.y - 6f * u)
                            close()
                        }
                        drawPath(ph, Color(0xFFFF6BB5))
                        val seal = Path().apply {
                            moveTo(cx, headC.y - 10f * u)
                            lineTo(cx + 3f * u, headC.y - 6f * u)
                            lineTo(cx, headC.y - 2f * u)
                            lineTo(cx - 3f * u, headC.y - 6f * u)
                            close()
                        }
                        drawPath(seal, Color(0xFF9333EA))
                        drawCircle(Color(0xFFDC2626), radius = 6.5f * u, center = Offset(cx + 17f * u, cy + 16f * u))
                    }
                    CharacterId.OBITO -> {
                        drawCircle(Color(0xFFEA580C), radius = headR - 1f * u, center = headC)
                        drawCircle(Color(0xFF111827), radius = 9f * u, center = headC, style = Stroke(width = 1.8f * u))
                        drawCircle(Color(0xFF111827), radius = 4.5f * u, center = Offset(cx + 5f * u, headC.y + 1f * u))
                    }
                    CharacterId.MADARA -> {
                        drawPath(Path().apply {
                            moveTo(cx - 16f * u, headC.y + 8f * u); lineTo(cx - 22f * u, headC.y - 12f * u)
                            lineTo(cx - 6f * u, headC.y - 22f * u); lineTo(cx + 14f * u, headC.y - 18f * u)
                            lineTo(cx + 22f * u, headC.y + 6f * u); close()
                        }, Color(0xFF09090B))
                    }
                    CharacterId.KAKASHI -> {
                        drawPath(Path().apply {
                            moveTo(cx - 14f * u, headC.y - 6f * u); lineTo(cx - 6f * u, headC.y - 24f * u)
                            lineTo(cx + 8f * u, headC.y - 22f * u); lineTo(cx + 16f * u, headC.y - 6f * u); close()
                        }, Color(0xFFE2E8F0))
                        drawRect(Color(0xFF1E293B), Offset(cx - 13f * u, headC.y + 3f * u), Size(26f * u, 11f * u))
                        drawRect(Color(0xFF475569), Offset(cx - 14f * u, headC.y - 7f * u), Size(28f * u, 5f * u))
                    }
                    CharacterId.HASHIRAMA -> {
                        drawRect(Color(0xFF09090B), Offset(cx - 15f * u, headC.y - 8f * u), Size(5f * u, 28f * u))
                        drawRect(Color(0xFF09090B), Offset(cx + 10f * u, headC.y - 8f * u), Size(5f * u, 28f * u))
                        drawRect(Color(0xFF991B1B), Offset(cx - 14f * u, headC.y - 11f * u), Size(28f * u, 5f * u))
                    }
                    else -> {
                        // Clean ninja headband + signature hair/horns for the 28 hero slots
                        val hairCol = when (characterId) {
                            CharacterId.MINATO, CharacterId.DEIDARA, CharacterId.BORUTO -> Color(0xFFFACC15)
                            CharacterId.TOBIRAMA, CharacterId.JIRAIYA, CharacterId.HIDAN, CharacterId.KAGUYA, CharacterId.MITSUKI -> Color(0xFFE2E8F0)
                            CharacterId.PAIN, CharacterId.GAARA, CharacterId.SASORI -> Color(0xFFEA580C)
                            CharacterId.KONAN -> Color(0xFF3B82F6)
                            CharacterId.KISAME -> Color(0xFF1D4ED8)
                            CharacterId.TSUNADE, CharacterId.TEMARI -> Color(0xFFFDE047)
                            CharacterId.HINATA, CharacterId.HIMAWARI -> Color(0xFF1E1B4B)
                            else -> Color(0xFF0F172A)
                        }
                        val sp = Path().apply {
                            moveTo(cx - 14f * u, headC.y - 6f * u)
                            lineTo(cx - 17f * u, headC.y - 19f * u)
                            lineTo(cx - 5f * u, headC.y - 14f * u)
                            lineTo(cx, headC.y - 24f * u)
                            lineTo(cx + 6f * u, headC.y - 14f * u)
                            lineTo(cx + 17f * u, headC.y - 19f * u)
                            lineTo(cx + 14f * u, headC.y - 6f * u)
                            close()
                        }
                        drawPath(sp, hairCol)
                        if (characterId == CharacterId.KAGUYA) {
                            drawLine(Color(0xFFE2E8F0), Offset(cx - 8f * u, headC.y - 12f * u), Offset(cx - 14f * u, headC.y - 26f * u), strokeWidth = 4f * u, cap = StrokeCap.Round)
                            drawLine(Color(0xFFE2E8F0), Offset(cx + 8f * u, headC.y - 12f * u), Offset(cx + 14f * u, headC.y - 26f * u), strokeWidth = 4f * u, cap = StrokeCap.Round)
                        } else {
                            val bandCol = if (characterId in AKATSUKI_SET) Color(0xFF0F172A) else Color(0xFF1E3A8A)
                            drawRect(bandCol, Offset(cx - 14f * u, headC.y - 9f * u), Size(28f * u, 5.5f * u))
                            drawRect(Color(0xFFCBD5E1), Offset(cx - 7.5f * u, headC.y - 8.5f * u), Size(15f * u, 4.5f * u))
                            if (characterId in AKATSUKI_SET) {
                                // Rogue shinobi slashed headband
                                drawLine(Color(0xFF1E293B), Offset(cx - 6f * u, headC.y - 6.2f * u), Offset(cx + 6f * u, headC.y - 6.2f * u), strokeWidth = 1.5f * u)
                            }
                        }
                    }
                }

                // Glowing shinobi eyes
                val eyeCol = when (characterId) {
                    CharacterId.SASUKE, CharacterId.OBITO, CharacterId.ITACHI, CharacterId.SHISUI, CharacterId.SARADA -> Color(0xFFFF2E63)
                    CharacterId.PAIN, CharacterId.MADARA -> Color(0xFFC084FC)
                    CharacterId.NARUTO, CharacterId.KAKASHI, CharacterId.MINATO, CharacterId.BORUTO -> Color(0xFF38BDF8)
                    CharacterId.SAKURA, CharacterId.HASHIRAMA, CharacterId.KAKUZU -> Color(0xFF4ADE80)
                    CharacterId.NEJI, CharacterId.HINATA, CharacterId.HIMAWARI, CharacterId.KAGUYA -> Color(0xFFE0F2FE)
                    CharacterId.OROCHIMARU, CharacterId.MITSUKI -> GoldCoin
                    else -> borderColor
                }
                if (characterId == CharacterId.OBITO) {
                    drawCircle(eyeCol, radius = 2.8f * u, center = Offset(cx + 5f * u, headC.y + 1f * u))
                } else {
                    drawCircle(eyeCol, radius = 2.6f * u, center = Offset(cx - 5f * u, headC.y + 1f * u))
                    drawCircle(eyeCol, radius = 2.6f * u, center = Offset(cx + 5f * u, headC.y + 1f * u))
                }
            }
        }
    }
}
