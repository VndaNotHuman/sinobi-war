package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.CharacterId
import com.example.game.FighterAction
import com.example.game.FighterState
import com.example.game.SkillPhase
import com.example.ui.theme.GoldCoin
import kotlin.math.cos
import kotlin.math.sin

val S28_AKATSUKI_SET = setOf(
    CharacterId.ITACHI, CharacterId.PAIN, CharacterId.KONAN, CharacterId.KISAME,
    CharacterId.DEIDARA, CharacterId.HIDAN, CharacterId.KAKUZU, CharacterId.SASORI
)

fun shinobiBodyColor(id: CharacterId): Color = when {
    id == CharacterId.NARUTO -> Color(0xFFFF6D00)
    id == CharacterId.SASUKE -> Color(0xFF1E3A8A)
    id == CharacterId.SAKURA -> Color(0xFFBE185D)
    id == CharacterId.OBITO -> Color(0xFF111827)
    id == CharacterId.MADARA || id == CharacterId.HASHIRAMA || id == CharacterId.JIRAIYA -> Color(0xFF991B1B)
    id == CharacterId.KAKASHI || id == CharacterId.SHIKAMARU -> Color(0xFF166534)
    id in S28_AKATSUKI_SET -> Color(0xFF0A0A0E)
    id == CharacterId.TOBIRAMA -> Color(0xFF1E40AF)
    id == CharacterId.MINATO || id == CharacterId.KAGUYA || id == CharacterId.NEJI -> Color(0xFFF1F5F9)
    id == CharacterId.TSUNADE -> Color(0xFF4ADE80)
    id == CharacterId.OROCHIMARU -> Color(0xFFE2E8F0)
    id == CharacterId.GAARA -> Color(0xFF7F1D1D)
    id == CharacterId.ROCK_LEE || id == CharacterId.MIGHT_GUY -> Color(0xFF16A34A)
    id == CharacterId.HINATA -> Color(0xFFDDD6FE)
    id == CharacterId.BORUTO || id == CharacterId.KAWAKI -> Color(0xFF18181B)
    id == CharacterId.SARADA -> Color(0xFF18181B)
    id == CharacterId.MITSUKI -> Color(0xFF1E293B)
    id == CharacterId.HIMAWARI -> Color(0xFFF97316)
    id == CharacterId.SHISUI -> Color(0xFF1E293B)
    id == CharacterId.KILLER_BEE -> Color(0xFFF8FAFC)
    id == CharacterId.TEMARI -> Color(0xFF4C1D95)
    else -> Color(0xFF0E091A)
}

fun shinobiLegColor(id: CharacterId): Color = when {
    id == CharacterId.NARUTO || id in S28_AKATSUKI_SET || id == CharacterId.BORUTO || id == CharacterId.KAWAKI -> Color(0xFF0F172A)
    id == CharacterId.SASUKE || id == CharacterId.MITSUKI || id == CharacterId.SHISUI -> Color(0xFF1E293B)
    id == CharacterId.ROCK_LEE || id == CharacterId.MIGHT_GUY -> Color(0xFF15803D)
    id == CharacterId.KAGUYA || id == CharacterId.MINATO || id == CharacterId.NEJI -> Color(0xFFE2E8F0)
    id == CharacterId.GAARA -> Color(0xFF450A0A)
    id == CharacterId.TOBIRAMA -> Color(0xFF1E3A8A)
    id == CharacterId.TSUNADE -> Color(0xFF64748B)
    else -> shinobiBodyColor(id)
}

fun shinobiSkinColor(id: CharacterId): Color = when (id) {
    CharacterId.ITACHI, CharacterId.DEIDARA, CharacterId.HIDAN, CharacterId.SASORI,
    CharacterId.KAGUYA, CharacterId.KONAN, CharacterId.GAARA, CharacterId.TOBIRAMA,
    CharacterId.PAIN, CharacterId.NEJI, CharacterId.HINATA, CharacterId.HIMAWARI -> Color(0xFFF3E4DB)
    CharacterId.OROCHIMARU, CharacterId.MITSUKI -> Color(0xFFE7ECF2)
    CharacterId.KISAME -> Color(0xFF7CA5C8)
    CharacterId.KILLER_BEE -> Color(0xFF8C5A3C)
    CharacterId.KAKUZU -> Color(0xFF6B5344)
    CharacterId.HASHIRAMA, CharacterId.MADARA, CharacterId.KAWAKI, CharacterId.MIGHT_GUY,
    CharacterId.ROCK_LEE -> Color(0xFFD6A074)
    else -> Color(0xFFF2C9A5)
}

/**
 * Draws canon shinobi leg details (white calf bandages for Itachi, orange leg warmers for Lee/Guy, sandals).
 */
fun DrawScope.drawShinobiLegDetails(f: FighterState, footL: Offset, footR: Offset, hip: Offset, u: Float) {
    when (f.characterId) {
        CharacterId.ITACHI -> {
            // Iconic white calf bandages & black ninja sandals
            for (ft in listOf(footL, footR)) {
                val mid = Offset((hip.x + ft.x) * 0.45f + ft.x * 0.55f - (hip.x + ft.x) * 0.0f, (hip.y * 0.35f + ft.y * 0.65f))
                drawLine(Color(0xFFF1F5F9), mid, Offset(ft.x, ft.y - 3f * u), strokeWidth = 7.5f * u, cap = StrokeCap.Butt)
            }
        }
        CharacterId.ROCK_LEE, CharacterId.MIGHT_GUY -> {
            // Iconic orange leg warmers!
            for (ft in listOf(footL, footR)) {
                val mid = Offset(hip.x * 0.38f + ft.x * 0.62f, hip.y * 0.38f + ft.y * 0.62f)
                drawLine(Color(0xFFF97316), mid, Offset(ft.x, ft.y - 2f * u), strokeWidth = 9.5f * u, cap = StrokeCap.Round)
            }
        }
        CharacterId.NARUTO -> {
            drawLine(Color(0xFF1E3A8A), Offset(footL.x, footL.y - 2f * u), Offset(footL.x + f.facing * 4f * u, footL.y - 2f * u), strokeWidth = 5f * u, cap = StrokeCap.Round)
            drawLine(Color(0xFF1E3A8A), Offset(footR.x, footR.y - 2f * u), Offset(footR.x + f.facing * 4f * u, footR.y - 2f * u), strokeWidth = 5f * u, cap = StrokeCap.Round)
        }
        else -> Unit
    }
}

/**
 * Draws canon torso gear: Akatsuki high red-lined cloak + white-trimmed red clouds, Itachi mesh + 3-bead necklace,
 * Hokage flame cloak, Tobirama white fur collar, Gaara sand gourd, Boruto TBV pink-lined cloak, etc.
 */
fun DrawScope.drawShinobiTorsoDetails(
    f: FighterState,
    shoulder: Offset,
    hip: Offset,
    torsoW: Float,
    dir: Float,
    u: Float
) {
    val id = f.characterId
    if (id in S28_AKATSUKI_SET) {
        // Long Akatsuki cloak skirt extending below hip
        val skirt = Path().apply {
            moveTo(hip.x - torsoW * 0.55f, hip.y - 2f * u)
            lineTo(hip.x + torsoW * 0.55f, hip.y - 2f * u)
            lineTo(hip.x + torsoW * 0.85f, hip.y + 24f * u)
            lineTo(hip.x - torsoW * 0.85f, hip.y + 24f * u)
            close()
        }
        drawPath(skirt, Color(0xFF0A0A0E))
        drawPath(skirt, Color(0xFFDC2626).copy(alpha = 0.55f), style = Stroke(width = 1.6f * u))
        // High Akatsuki collar lined RED inside
        drawLine(Color(0xFF0A0A0E), Offset(shoulder.x - 10f * u, shoulder.y + 2f * u), Offset(shoulder.x - 13f * u, shoulder.y - 8f * u), strokeWidth = 5f * u, cap = StrokeCap.Round)
        drawLine(Color(0xFF0A0A0E), Offset(shoulder.x + 10f * u, shoulder.y + 2f * u), Offset(shoulder.x + 13f * u, shoulder.y - 8f * u), strokeWidth = 5f * u, cap = StrokeCap.Round)
        drawLine(Color(0xFFDC2626), Offset(shoulder.x - 8f * u, shoulder.y + 1f * u), Offset(shoulder.x - 10.5f * u, shoulder.y - 7f * u), strokeWidth = 2.4f * u)
        drawLine(Color(0xFFDC2626), Offset(shoulder.x + 8f * u, shoulder.y + 1f * u), Offset(shoulder.x + 10.5f * u, shoulder.y - 7f * u), strokeWidth = 2.4f * u)
        // Iconic red clouds with white rim!
        val cloudPts = listOf(Offset(shoulder.x + dir * 2f * u, shoulder.y + 14f * u), Offset(hip.x - dir * 5f * u, hip.y + 12f * u))
        for (cp in cloudPts) {
            drawCircle(Color.White, radius = 4.6f * u, center = cp)
            drawCircle(Color(0xFFDC2626), radius = 3.6f * u, center = cp)
            drawCircle(Color.White, radius = 3.6f * u, center = cp + Offset(3.8f * u, 1f * u))
            drawCircle(Color(0xFFDC2626), radius = 2.7f * u, center = cp + Offset(3.8f * u, 1f * u))
        }
        // Itachi: black mesh shirt opening + 3-bead necklace
        if (id == CharacterId.ITACHI) {
            drawRect(Color(0xFF1E293B), Offset(shoulder.x - 3.5f * u, shoulder.y), Size(7f * u, 10f * u))
            drawCircle(Color(0xFFCBD5E1), radius = 1.4f * u, center = Offset(shoulder.x - 2.6f * u, shoulder.y + 2.5f * u))
            drawCircle(Color(0xFFCBD5E1), radius = 1.4f * u, center = Offset(shoulder.x, shoulder.y + 4.2f * u))
            drawCircle(Color(0xFFCBD5E1), radius = 1.4f * u, center = Offset(shoulder.x + 2.6f * u, shoulder.y + 2.5f * u))
        }
        return
    }

    when (id) {
        CharacterId.TOBIRAMA -> {
            // Iconic white fur collar + blue Senju armor plates
            for (i in -2..2) {
                drawCircle(Color(0xFFF8FAFC), radius = 4.6f * u, center = Offset(shoulder.x + i * 5f * u, shoulder.y))
            }
            drawLine(Color(0xFF0F172A), Offset(shoulder.x - 7f * u, shoulder.y + 10f * u), Offset(shoulder.x + 7f * u, shoulder.y + 10f * u), strokeWidth = 2f * u)
        }
        CharacterId.MINATO -> {
            // White Hokage flame cloak flapping behind!
            val cloak = Path().apply {
                moveTo(shoulder.x - dir * 6f * u, shoulder.y)
                lineTo(shoulder.x - dir * 24f * u, hip.y + 18f * u)
                lineTo(hip.x + dir * 10f * u, hip.y + 14f * u)
                lineTo(shoulder.x + dir * 6f * u, shoulder.y)
                close()
            }
            drawPath(cloak, Color(0xFFF8FAFC))
            drawPath(cloak, Color(0xFFDC2626), style = Stroke(width = 2.6f * u))
            // Red flame tips along bottom
            drawLine(Color(0xFFDC2626), Offset(shoulder.x - dir * 20f * u, hip.y + 17f * u), Offset(shoulder.x - dir * 13f * u, hip.y + 6f * u), strokeWidth = 3.5f * u)
        }
        CharacterId.JIRAIYA -> {
            // Big summoning scroll strapped horizontally on back!
            drawRoundRect(Color(0xFFB91C1C), Offset(shoulder.x - dir * 24f * u, shoulder.y + 4f * u), Size(20f * u, 10f * u), CornerRadius(4f * u))
            drawRect(Color(0xFFFDE047), Offset(shoulder.x - dir * 18f * u, shoulder.y + 4f * u), Size(8f * u, 10f * u))
        }
        CharacterId.OROCHIMARU -> {
            // Giant purple rope belt + bow!
            drawLine(Color(0xFF9333EA), Offset(hip.x - 13f * u, hip.y - 2f * u), Offset(hip.x + 13f * u, hip.y - 2f * u), strokeWidth = 7f * u, cap = StrokeCap.Round)
            drawCircle(Color(0xFFA855F7), radius = 6f * u, center = Offset(hip.x - dir * 12f * u, hip.y - 3f * u))
        }
        CharacterId.GAARA -> {
            // Huge iconic sand gourd on back!
            drawOval(Color(0xFFE7D3B7), Offset(shoulder.x - dir * 24f * u, shoulder.y - 2f * u), Size(18f * u, 28f * u))
            drawOval(Color(0xFF78350F), Offset(shoulder.x - dir * 24f * u, shoulder.y - 2f * u), Size(18f * u, 28f * u), style = Stroke(width = 2f * u))
            drawLine(Color(0xFFDC2626), Offset(shoulder.x - dir * 16f * u, shoulder.y + 10f * u), Offset(shoulder.x + dir * 6f * u, hip.y), strokeWidth = 4f * u)
        }
        CharacterId.MIGHT_GUY -> {
            // Iconic red scarf around neck!
            drawLine(Color(0xFFDC2626), Offset(shoulder.x - 12f * u, shoulder.y + 1f * u), Offset(shoulder.x + 12f * u, shoulder.y + 1f * u), strokeWidth = 5f * u, cap = StrokeCap.Round)
        }
        CharacterId.BORUTO -> {
            // TBV black cloak with hot-pink inner lining!
            val cloak = Path().apply {
                moveTo(shoulder.x - dir * 6f * u, shoulder.y)
                lineTo(shoulder.x - dir * 22f * u, hip.y + 18f * u)
                lineTo(hip.x + dir * 8f * u, hip.y + 14f * u)
                lineTo(shoulder.x + dir * 6f * u, shoulder.y)
                close()
            }
            drawPath(cloak, Color(0xFF09090B))
            drawLine(Color(0xFFEC4899), Offset(shoulder.x, shoulder.y + 2f * u), Offset(shoulder.x - dir * 10f * u, hip.y + 16f * u), strokeWidth = 3f * u)
        }
        CharacterId.SARADA -> {
            // Cropped dark jacket with red accent sash
            drawLine(Color(0xFFEF4444), Offset(shoulder.x - 9f * u, shoulder.y + 2f * u), Offset(shoulder.x + 9f * u, shoulder.y + 2f * u), strokeWidth = 3f * u)
            drawLine(Color(0xFFEF4444), Offset(hip.x - 9f * u, hip.y - 2f * u), Offset(hip.x + 9f * u, hip.y - 2f * u), strokeWidth = 2.6f * u)
        }
        CharacterId.KAGUYA -> {
            // White flowing kimono robe + black magatama necklace
            val robe = Path().apply {
                moveTo(hip.x - torsoW * 0.6f, hip.y)
                lineTo(hip.x + torsoW * 0.6f, hip.y)
                lineTo(hip.x + torsoW * 0.9f, hip.y + 26f * u)
                lineTo(hip.x - torsoW * 0.9f, hip.y + 26f * u)
                close()
            }
            drawPath(robe, Color(0xFFF1F5F9))
            for (i in -2..2) {
                drawCircle(Color(0xFF09090B), radius = 1.9f * u, center = Offset(shoulder.x + i * 4f * u, shoulder.y + 4f * u))
            }
        }
        CharacterId.KILLER_BEE -> {
            // 7 sword hilts fan on back + white cloud scarf!
            for (i in -2..2) {
                drawLine(Color(0xFFFACC15), Offset(shoulder.x - dir * 10f * u, shoulder.y + 6f * u), Offset(shoulder.x - dir * (22f + i * 4f) * u, shoulder.y - (8f + i * 3f) * u), strokeWidth = 2.6f * u)
            }
            drawLine(Color(0xFFF8FAFC), Offset(shoulder.x - 10f * u, shoulder.y), Offset(shoulder.x + 10f * u, shoulder.y), strokeWidth = 5f * u, cap = StrokeCap.Round)
        }
        CharacterId.TEMARI -> {
            // Giant closed purple-white 3-moon fan strapped across back!
            drawOval(Color(0xFFE2E8F0), Offset(shoulder.x - dir * 24f * u, shoulder.y - 12f * u), Size(14f * u, 34f * u))
            drawCircle(Color(0xFF9333EA), radius = 3.2f * u, center = Offset(shoulder.x - dir * 17f * u, shoulder.y + 5f * u))
        }
        CharacterId.SHISUI -> {
            // Tanto strap across back
            drawLine(Color(0xFFCBD5E1), Offset(shoulder.x - dir * 18f * u, shoulder.y - 8f * u), Offset(hip.x + dir * 8f * u, hip.y + 4f * u), strokeWidth = 3f * u)
        }
        CharacterId.TSUNADE -> {
            // Light green haori coat trim
            drawLine(Color(0xFF15803D), Offset(shoulder.x - 8f * u, shoulder.y + 1f * u), Offset(hip.x - 8f * u, hip.y + 10f * u), strokeWidth = 3f * u)
            drawLine(Color(0xFF15803D), Offset(shoulder.x + 8f * u, shoulder.y + 1f * u), Offset(hip.x + 8f * u, hip.y + 10f * u), strokeWidth = 3f * u)
        }
        else -> Unit
    }
}

/**
 * Draws canon head, hair, headbands (slashed for Akatsuki/Boruto), scars, tear troughs, face markings, horns,
 * glasses, sunglasses, and eyes (including Itachi Mangekyo 3-blade pinwheel & left-eye bleeding tear!).
 */
fun DrawScope.drawShinobiHeadAndHair(
    f: FighterState,
    head: Offset,
    dir: Float,
    u: Float
) {
    val id = f.characterId
    val skin = shinobiSkinColor(id)
    val headR = if (id == CharacterId.NARUTO || id == CharacterId.HIMAWARI) 15.5f * u else 14.5f * u

    // Back hair silhouettes
    when (id) {
        CharacterId.ITACHI -> {
            // Shoulder-length black hair + low small ponytail tied at back!
            drawRoundRect(Color(0xFF0A0A0F), Offset(head.x - 14f * u, head.y - 8f * u), Size(28f * u, 26f * u), CornerRadius(6f * u))
            // Low small ponytail behind head
            drawLine(Color(0xFF0A0A0F), Offset(head.x - dir * 13f * u, head.y + 8f * u), Offset(head.x - dir * 24f * u, head.y + 18f * u), strokeWidth = 7f * u, cap = StrokeCap.Round)
        }
        CharacterId.MADARA -> {
            val hc = if (f.juubiModeTimer > 0f) Color(0xFFF8FAFC) else Color(0xFF09090B)
            drawPath(Path().apply {
                moveTo(head.x - 17f * u, head.y + 10f * u)
                lineTo(head.x - dir * 28f * u, head.y - 8f * u)
                lineTo(head.x, head.y - 24f * u)
                lineTo(head.x + dir * 15f * u, head.y - 12f * u)
                close()
            }, hc)
        }
        CharacterId.JIRAIYA -> {
            drawRoundRect(Color(0xFFF1F5F9), Offset(head.x - 20f * u, head.y - 14f * u), Size(40f * u, 36f * u), CornerRadius(10f * u))
        }
        CharacterId.KAGUYA -> {
            drawRoundRect(Color(0xFFF1F5F9), Offset(head.x - 18f * u, head.y - 12f * u), Size(36f * u, 42f * u), CornerRadius(10f * u))
        }
        CharacterId.OROCHIMARU -> {
            drawRoundRect(Color(0xFF09090B), Offset(head.x - 15f * u, head.y - 8f * u), Size(30f * u, 32f * u), CornerRadius(8f * u))
        }
        CharacterId.TSUNADE -> {
            drawLine(Color(0xFFFDE047), Offset(head.x - dir * 12f * u, head.y + 6f * u), Offset(head.x - dir * 18f * u, head.y + 24f * u), strokeWidth = 8f * u, cap = StrokeCap.Round)
        }
        CharacterId.DEIDARA -> {
            drawRoundRect(Color(0xFFFACC15), Offset(head.x - 15f * u, head.y - 10f * u), Size(30f * u, 28f * u), CornerRadius(8f * u))
        }
        CharacterId.NEJI -> {
            drawRoundRect(Color(0xFF271F1B), Offset(head.x - 14f * u, head.y - 6f * u), Size(28f * u, 26f * u), CornerRadius(7f * u))
        }
        CharacterId.HINATA -> {
            drawRoundRect(Color(0xFF1E1B4B), Offset(head.x - 14f * u, head.y - 6f * u), Size(28f * u, 24f * u), CornerRadius(7f * u))
        }
        else -> Unit
    }

    // Face circle with crisp rim
    drawCircle(f.auraColor.copy(alpha = 0.72f), radius = headR + 2.2f * u, center = head)
    drawCircle(if (f.hitFlashTimer > 0f) Color.White else skin, radius = headR, center = head)

    // Face masks / markings
    when (id) {
        CharacterId.OBITO -> {
            drawCircle(Color(0xFFEA580C), radius = headR, center = head)
            drawCircle(Color(0xFF111827), radius = 9f * u, center = head, style = Stroke(width = 2f * u))
        }
        CharacterId.KAKASHI -> {
            drawRoundRect(Color(0xFF1E293B), Offset(head.x - 13f * u, head.y + 2f * u), Size(26f * u, 12f * u), CornerRadius(5f * u))
        }
        CharacterId.KAKUZU -> {
            drawRoundRect(Color(0xFF0F172A), Offset(head.x - 13.5f * u, head.y + 2f * u), Size(27f * u, 12.5f * u), CornerRadius(5f * u))
        }
        CharacterId.ITACHI -> {
            // Iconic tear-trough stress line on cheek
            drawLine(Color(0xFF52525B), Offset(head.x + dir * 2.5f * u, head.y + 2.5f * u), Offset(head.x + dir * 5.8f * u, head.y + 8.5f * u), strokeWidth = 1.3f * u)
            // Bleeding left eye red tear stream during Amaterasu / Yasaka!
            if (f.s28AmaterasuEyeBleedTimer > 0f || f.s28YasakaVfxTimer > 0f) {
                drawLine(Color(0xFF991B1B), Offset(head.x + dir * 5f * u, head.y + 1.5f * u), Offset(head.x + dir * 5.5f * u, head.y + 11.5f * u), strokeWidth = 2.6f * u, cap = StrokeCap.Round)
                drawCircle(Color(0xFFDC2626), radius = 2f * u, center = Offset(head.x + dir * 5.5f * u, head.y + 11.5f * u))
            }
        }
        CharacterId.TOBIRAMA -> {
            drawLine(Color(0xFFDC2626), Offset(head.x + dir * 3f * u, head.y + 4f * u), Offset(head.x + dir * 7f * u, head.y + 7f * u), strokeWidth = 1.6f * u)
            drawLine(Color(0xFFDC2626), Offset(head.x, head.y + 9f * u), Offset(head.x, head.y + 12f * u), strokeWidth = 1.6f * u)
        }
        CharacterId.JIRAIYA -> {
            drawLine(Color(0xFFDC2626), Offset(head.x + dir * 4f * u, head.y + 2.5f * u), Offset(head.x + dir * 6f * u, head.y + 10.5f * u), strokeWidth = 2f * u)
        }
        CharacterId.PAIN -> {
            drawCircle(Color(0xFF1E293B), radius = 1.3f * u, center = Offset(head.x + dir * 6f * u, head.y + 4f * u))
            drawCircle(Color(0xFF1E293B), radius = 1.3f * u, center = Offset(head.x + dir * 2f * u, head.y + 5.5f * u))
        }
        CharacterId.KISAME -> {
            for (dy in listOf(2f, 4.5f, 7f)) {
                drawLine(Color(0xFF1E3A8A), Offset(head.x - dir * 1f * u, head.y + dy * u), Offset(head.x + dir * 4f * u, head.y + (dy + 0.6f) * u), strokeWidth = 1.4f * u)
            }
        }
        CharacterId.GAARA -> {
            drawCircle(Color(0xFF09090B), radius = 4.2f * u, center = Offset(head.x + dir * 5f * u, head.y))
        }
        CharacterId.BORUTO -> {
            drawLine(Color(0xFF991B1B), Offset(head.x + dir * 5f * u, head.y - 6f * u), Offset(head.x + dir * 5.2f * u, head.y + 8f * u), strokeWidth = 1.6f * u)
        }
        CharacterId.ROCK_LEE, CharacterId.MIGHT_GUY -> {
            drawLine(Color(0xFF09090B), Offset(head.x + dir * 1f * u, head.y - 3.6f * u), Offset(head.x + dir * 9f * u, head.y - 2.4f * u), strokeWidth = 3f * u, cap = StrokeCap.Round)
        }
        else -> Unit
    }

    // Front hair & headgear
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
        CharacterId.OBITO -> Unit
        CharacterId.ITACHI -> {
            // Center-parted bangs framing face down to jaw
            drawPath(Path().apply {
                moveTo(head.x - 14f * u, head.y - 4f * u)
                quadraticTo(head.x, head.y - 22f * u, head.x + 14f * u, head.y - 4f * u)
                lineTo(head.x + dir * 11f * u, head.y + 13f * u)
                lineTo(head.x + dir * 9f * u, head.y - 4f * u)
                lineTo(head.x, head.y - 9f * u)
                lineTo(head.x - dir * 8f * u, head.y - 4f * u)
                lineTo(head.x - dir * 10f * u, head.y + 12f * u)
                close()
            }, Color(0xFF0A0A0F))
        }
        CharacterId.ROCK_LEE, CharacterId.MIGHT_GUY -> {
            drawArc(Color(0xFF09090B), 180f, 180f, true, Offset(head.x - 15.5f * u, head.y - 19f * u), Size(31f * u, 26f * u))
        }
        CharacterId.KAWAKI -> {
            drawOval(Color(0xFFFDE047), Offset(head.x - 15f * u, head.y - 12f * u), Size(30f * u, 16f * u))
            drawArc(Color(0xFF09090B), 180f, 180f, true, Offset(head.x - 12f * u, head.y - 21f * u), Size(24f * u, 18f * u))
        }
        CharacterId.KAGUYA -> {
            drawArc(Color(0xFFF1F5F9), 180f, 180f, true, Offset(head.x - 15f * u, head.y - 18f * u), Size(30f * u, 22f * u))
            drawLine(Color(0xFFE2E8F0), Offset(head.x - 6f * u, head.y - 12f * u), Offset(head.x - 14f * u, head.y - 27f * u), strokeWidth = 4f * u, cap = StrokeCap.Round)
            drawLine(Color(0xFFE2E8F0), Offset(head.x + 6f * u, head.y - 12f * u), Offset(head.x + 14f * u, head.y - 27f * u), strokeWidth = 4f * u, cap = StrokeCap.Round)
            // Forehead Rinne-Sharingan third eye!
            drawOval(Color(0xFFDC2626), Offset(head.x + dir * 1f * u - 3.2f * u, head.y - 9.5f * u), Size(6.4f * u, 4.2f * u))
        }
        CharacterId.SHIKAMARU -> {
            drawPath(Path().apply {
                moveTo(head.x - 14f * u, head.y - 5f * u)
                lineTo(head.x - dir * 12f * u, head.y - 28f * u)
                lineTo(head.x + dir * 4f * u, head.y - 18f * u)
                lineTo(head.x + 14f * u, head.y - 5f * u)
                close()
            }, Color(0xFF0A0A0F))
        }
        CharacterId.TEMARI -> {
            for (dy in listOf(-17f, -4f)) {
                drawOval(Color(0xFFFDE047), Offset(head.x - dir * 21f * u, head.y + dy * u), Size(14f * u, 11f * u))
            }
            drawArc(Color(0xFFFDE047), 180f, 180f, true, Offset(head.x - 14f * u, head.y - 17f * u), Size(28f * u, 22f * u))
        }
        CharacterId.SAKURA -> {
            drawPath(Path().apply {
                moveTo(head.x - 15f * u, head.y + 8f * u)
                quadraticTo(head.x - 17f * u, head.y - 22f * u, head.x, head.y - 20f * u)
                quadraticTo(head.x + 17f * u, head.y - 22f * u, head.x + 15f * u, head.y + 8f * u)
                lineTo(head.x + 11f * u, head.y - 7f * u)
                lineTo(head.x - 11f * u, head.y - 7f * u)
                close()
            }, Color(0xFFFF6BB5))
        }
        else -> {
            drawPath(Path().apply {
                moveTo(head.x - 14f * u, head.y - 5f * u)
                lineTo(head.x - 19f * u, head.y - 21f * u)
                lineTo(head.x - 5f * u, head.y - 15f * u)
                lineTo(head.x + dir * 2f * u, head.y - 27f * u)
                lineTo(head.x + 8f * u, head.y - 15f * u)
                lineTo(head.x + 19f * u, head.y - 21f * u)
                lineTo(head.x + 14f * u, head.y - 5f * u)
                close()
            }, hairCol)
            if (id == CharacterId.KONAN) {
                drawCircle(Color(0xFFE0F2FE), radius = 4.6f * u, center = Offset(head.x - dir * 8f * u, head.y - 14f * u))
                drawCircle(Color(0xFF38BDF8), radius = 2.2f * u, center = Offset(head.x - dir * 8f * u, head.y - 14f * u))
            }
        }
    }

    // Headbands (with rogue slashed mark on Akatsuki + Boruto TBV!)
    if (id in setOf(
            CharacterId.NARUTO, CharacterId.KAKASHI, CharacterId.HASHIRAMA, CharacterId.TOBIRAMA,
            CharacterId.JIRAIYA, CharacterId.ITACHI, CharacterId.PAIN, CharacterId.KISAME,
            CharacterId.DEIDARA, CharacterId.KAKUZU, CharacterId.SASORI, CharacterId.NEJI,
            CharacterId.BORUTO, CharacterId.KILLER_BEE, CharacterId.TEMARI
        )
    ) {
        val isSlashed = id in S28_AKATSUKI_SET || id == CharacterId.BORUTO
        val bandCol = if (id == CharacterId.HASHIRAMA || id == CharacterId.JIRAIYA) Color(0xFF991B1B)
        else if (isSlashed) Color(0xFF0F172A) else Color(0xFF1E3A8A)
        drawRect(bandCol, Offset(head.x - 14.5f * u, head.y - 10f * u), Size(29f * u, 5.2f * u))
        drawRect(Color(0xFFCBD5E1), Offset(head.x + dir * 2f * u - 6f * u, head.y - 9.5f * u), Size(12f * u, 4.2f * u))
        if (isSlashed) {
            drawLine(Color(0xFF1E293B), Offset(head.x + dir * 2f * u - 5.5f * u, head.y - 7.4f * u), Offset(head.x + dir * 2f * u + 5.5f * u, head.y - 7.4f * u), strokeWidth = 1.6f * u)
        }
    }

    // Anime eye facing opponent (with Mangekyo pinwheel when Itachi/Shisui/Sarada use skills!)
    val ex = head.x + dir * 5.2f * u
    val ey = head.y - 0.5f * u
    when (id) {
        CharacterId.KILLER_BEE -> {
            drawRoundRect(Color(0xFF09090B), Offset(ex - 6.5f * u, ey - 3f * u), Size(13f * u, 6f * u), CornerRadius(3f * u))
        }
        CharacterId.ITACHI, CharacterId.SHISUI, CharacterId.SARADA, CharacterId.SASUKE -> {
            val isMangekyo = (id == CharacterId.ITACHI && (f.action == FighterAction.SKILL || f.action == FighterAction.ULTIMATE || f.s28SusanooRedTimer > 0f || f.s28AmaterasuEyeBleedTimer > 0f)) ||
                (id == CharacterId.SHISUI && f.s28SusanooGreenTimer > 0f)
            drawCircle(Color(0xFFDC2626), radius = 3.2f * u, center = Offset(ex, ey))
            if (isMangekyo) {
                for (k in 0..2) {
                    val a = k * 2.094f
                    drawLine(Color(0xFF09090B), Offset(ex, ey), Offset(ex + cos(a) * 2.8f * u, ey + sin(a) * 2.8f * u), strokeWidth = 1.1f * u)
                }
            } else {
                drawCircle(Color(0xFF09090B), radius = 1.2f * u, center = Offset(ex, ey))
            }
            if (id == CharacterId.SARADA) {
                drawRect(Color(0xFFDC2626), Offset(ex - 4.5f * u, ey - 3.6f * u), Size(9f * u, 6.4f * u), style = Stroke(width = 1.5f * u))
            }
        }
        CharacterId.PAIN, CharacterId.MADARA -> {
            drawCircle(Color(0xFFC084FC), radius = 3.2f * u, center = Offset(ex, ey))
            drawCircle(Color(0xFF3B0764), radius = 1.8f * u, center = Offset(ex, ey), style = Stroke(width = 0.9f * u))
        }
        else -> {
            drawPath(Path().apply {
                moveTo(ex - dir * 2f * u, ey - 4f * u)
                lineTo(ex + dir * 7.5f * u, ey + 0.8f * u)
                lineTo(ex - dir * 1f * u, ey + 3f * u)
                close()
            }, f.eyeColor)
        }
    }
}

/**
 * Draws canon weapons clearly in hand for ALL 35 shinobi!
 */
fun DrawScope.drawShinobiWeapon(
    f: FighterState,
    frontHand: Offset,
    backHand: Offset,
    dir: Float,
    u: Float,
    animTime: Float
) {
    when (f.characterId) {
        CharacterId.NARUTO -> {
            if (f.skillPhase != SkillPhase.NONE || f.action == FighterAction.PUNCH) {
                drawCircle(Color(0xFF38BDF8).copy(alpha = 0.85f), radius = 14f * u, center = frontHand)
                drawCircle(Color.White, radius = 6.5f * u, center = frontHand)
            }
        }
        CharacterId.SASUKE, CharacterId.BORUTO -> {
            val bladeCol = if (f.characterId == CharacterId.BORUTO) Color(0xFF38BDF8) else f.auraColor
            val tip = Offset(frontHand.x + dir * 56f * u, frontHand.y - 18f * u)
            drawLine(bladeCol, frontHand, tip, strokeWidth = 6f * u, cap = StrokeCap.Round)
            drawLine(Color.White, frontHand, tip, strokeWidth = 2.2f * u, cap = StrokeCap.Round)
            drawLine(Color(0xFF1E293B), frontHand - Offset(0f, 6f * u), frontHand + Offset(0f, 6f * u), strokeWidth = 4f * u)
        }
        CharacterId.SAKURA -> {
            for (h in listOf(frontHand, backHand)) {
                drawCircle(Color(0xFFDC2626), radius = 9.5f * u, center = h)
                drawCircle(Color(0xFFFF8A8A), radius = 4f * u, center = h + Offset(0f, -2f * u))
            }
        }
        CharacterId.ITACHI -> {
            // Iconic dark purple fingernails + subtle black Amaterasu spark during skill!
            drawCircle(Color(0xFF581C87), radius = 4.2f * u, center = frontHand)
            if (f.action == FighterAction.SKILL || f.s28AmaterasuEyeBleedTimer > 0f) {
                drawCircle(Color(0xFF09090B), radius = 7f * u, center = frontHand)
                drawCircle(Color(0xFFDC2626), radius = 7f * u, center = frontHand, style = Stroke(width = 2f * u))
            }
        }
        CharacterId.KISAME -> {
            // Huge bandaged shark-skin sword SAMEHADA!
            val tip = Offset(frontHand.x + dir * 52f * u, frontHand.y - 26f * u)
            drawLine(Color(0xFF1E3A8A), frontHand, tip, strokeWidth = 14f * u, cap = StrokeCap.Round)
            drawLine(Color(0xFFE2E8F0), frontHand + Offset(dir * 8f * u, -4f * u), frontHand + Offset(dir * 26f * u, -13f * u), strokeWidth = 14.5f * u, cap = StrokeCap.Butt)
        }
        CharacterId.HIDAN -> {
            // Iconic giant crimson TRIPLE-BLADED scythe!
            val top = Offset(frontHand.x + dir * 32f * u, frontHand.y - 42f * u)
            drawLine(Color(0xFF64748B), Offset(frontHand.x - dir * 18f * u, frontHand.y + 18f * u), top, strokeWidth = 3.5f * u)
            for (k in 0..2) {
                val bY = top.y + k * 10f * u
                drawLine(Color(0xFFDC2626), Offset(top.x, bY), Offset(top.x - dir * (28f - k * 4f) * u, bY + 8f * u), strokeWidth = 5f * u, cap = StrokeCap.Round)
            }
        }
        CharacterId.TEMARI -> {
            // Open giant 3-moon war fan during attack/skill!
            if (f.action == FighterAction.SKILL || f.action == FighterAction.ULTIMATE || f.action == FighterAction.PUNCH) {
                drawArc(Color(0xFFF1F5F9), if (dir > 0) -60f else 120f, 120f, true, Offset(frontHand.x - 32f * u, frontHand.y - 32f * u), Size(64f * u, 64f * u))
                drawCircle(Color(0xFF9333EA), radius = 4f * u, center = Offset(frontHand.x + dir * 18f * u, frontHand.y - 6f * u))
            }
        }
        CharacterId.MINATO, CharacterId.TOBIRAMA -> {
            // 3-pronged Hiraishin Kunai!
            val tip = Offset(frontHand.x + dir * 24f * u, frontHand.y - 6f * u)
            drawLine(Color(0xFFE2E8F0), frontHand, tip, strokeWidth = 5f * u, cap = StrokeCap.Round)
            if (f.characterId == CharacterId.MINATO) {
                drawLine(Color(0xFFFACC15), frontHand - Offset(dir * 4f * u, 0f), frontHand + Offset(dir * 4f * u, 0f), strokeWidth = 6f * u)
            }
        }
        CharacterId.OROCHIMARU -> {
            // Pale Kusanagi sword
            drawLine(Color(0xFFE2E8F0), frontHand, Offset(frontHand.x + dir * 48f * u, frontHand.y - 8f * u), strokeWidth = 4.5f * u, cap = StrokeCap.Round)
        }
        CharacterId.KAWAKI -> {
            // Black Kokugan rod!
            drawLine(Color(0xFF09090B), frontHand, Offset(frontHand.x + dir * 46f * u, frontHand.y - 10f * u), strokeWidth = 4f * u, cap = StrokeCap.Round)
            drawLine(Color(0xFFEF4444), frontHand, Offset(frontHand.x + dir * 12f * u, frontHand.y - 2f * u), strokeWidth = 4.2f * u)
        }
        CharacterId.KILLER_BEE -> {
            // Twin yellow-lightning chakra blades!
            for (h in listOf(frontHand, backHand)) {
                drawLine(Color(0xFFFDE047), h, Offset(h.x + dir * 38f * u, h.y - 14f * u), strokeWidth = 5f * u, cap = StrokeCap.Round)
            }
        }
        CharacterId.KONAN -> {
            // White origami shuriken hovering near hand
            rotate(degrees = animTime * 220f, pivot = frontHand) {
                drawRect(Color.White, Offset(frontHand.x - 8f * u, frontHand.y - 8f * u), Size(16f * u, 16f * u), style = Stroke(width = 2.4f * u))
            }
        }
        CharacterId.MADARA -> {
            if (f.juubiModeTimer > 0f) {
                drawLine(Color(0xFF09090B), Offset(frontHand.x - dir * 16f * u, frontHand.y + 26f * u), Offset(frontHand.x + dir * 24f * u, frontHand.y - 30f * u), strokeWidth = 4.5f * u)
            } else {
                drawOval(Color(0xFFF8FAFC), Offset(frontHand.x + dir * 4f * u - 12f * u, frontHand.y - 26f * u), Size(24f * u, 30f * u))
                drawOval(Color(0xFFB91C1C), Offset(frontHand.x + dir * 4f * u - 12f * u, frontHand.y - 26f * u), Size(24f * u, 30f * u), style = Stroke(width = 2.5f * u))
            }
        }
        CharacterId.KAKASHI -> {
            drawCircle(Color(0xFF38BDF8).copy(alpha = 0.72f), radius = 10f * u, center = frontHand)
            drawCircle(Color.White, radius = 5f * u, center = frontHand)
        }
        CharacterId.SASORI -> {
            // Glowing pale chakra puppet threads from fingertips!
            drawLine(Color(0xFF7DD3FC).copy(alpha = 0.8f), frontHand, Offset(frontHand.x + dir * 56f * u, frontHand.y + 12f * u), strokeWidth = 1.6f * u)
            drawLine(Color(0xFF7DD3FC).copy(alpha = 0.8f), frontHand, Offset(frontHand.x + dir * 48f * u, frontHand.y - 16f * u), strokeWidth = 1.6f * u)
        }
        CharacterId.DEIDARA -> {
            // White explosive clay bird held ready in hand
            drawOval(Color(0xFFF8FAFC), Offset(frontHand.x - 9f * u, frontHand.y - 6f * u), Size(18f * u, 11f * u))
        }
        else -> Unit
    }
}
