package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.FighterAction
import com.example.game.FighterState
import com.example.game.MonsterCatalog
import com.example.game.MonsterDef
import com.example.game.MonsterTier
import kotlin.math.sin

/**
 * Procedural Canvas renderer for all 50 Naruto/Boruto enemy shinobi
 * (White Zetsu, Rogue Ninja, ANBU Dark, Edo Tensei, Akatsuki, Otsutsuki, Pain Tendo Boss).
 */
@Composable
fun MonsterBadge(
    monster: MonsterDef,
    discovered: Boolean,
    modifier: Modifier = Modifier
) {
    val tierCol = Color(monster.tier.colorHex)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (!discovered) Brush.verticalGradient(listOf(Color(0xFF0A0614), Color(0xFF05020A)))
                else Brush.radialGradient(listOf(monster.glowColor.copy(alpha = 0.45f), Color(0xFF0B0D18)))
            )
            .border(1.5.dp, if (!discovered) Color.DarkGray else tierCol, RoundedCornerShape(12.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val u = (size.minDimension / 68f)
            drawMonsterShape(
                shape = monster.shape,
                cx = size.width * 0.5f,
                groundY = size.height * 0.80f,
                u = u,
                facing = 1,
                primary = if (!discovered) Color(0xFF07040D) else monster.primaryColor,
                glow = if (!discovered) Color(0xFF1F1630) else monster.glowColor,
                animTime = 0f,
                isSilhouette = !discovered,
                isFlash = false
            )
        }
        if (!discovered) {
            Text(
                text = "?",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}

fun DrawScope.drawMonsterFighter(
    f: FighterState,
    scaleX: Float,
    groundY: Float,
    scaleY: Float,
    animTime: Float,
    shakeX: Float,
    shakeY: Float
) {
    if (f.isDead) return
    val m = MonsterCatalog.getById(f.monsterId) ?: return
    val cx = f.x * scaleX + shakeX
    val baseFootY = groundY - f.y * scaleY + shakeY
    val u = (scaleY * 1.15f) * when (m.tier) {
        MonsterTier.BOS -> 1.38f
        MonsterTier.ELITE -> 1.20f
        MonsterTier.KUAT -> 1.10f
        MonsterTier.SEDANG -> 1.0f
        MonsterTier.LEMAH -> 0.90f
    }

    // Ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(cx - 26f * u, groundY - 6f + shakeY),
        size = Size(52f * u, 13f)
    )

    // Chakra aura glow
    val pulse = 0.85f + 0.15f * sin(animTime * 4f)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(m.glowColor.copy(alpha = 0.34f * pulse), Color.Transparent),
            center = Offset(cx, baseFootY - 46f * u),
            radius = 52f * u
        ),
        radius = 52f * u,
        center = Offset(cx, baseFootY - 46f * u)
    )

    val lunge = when (f.action) {
        FighterAction.PUNCH, FighterAction.KICK, FighterAction.SKILL, FighterAction.ULTIMATE -> f.facing * 12f * u
        else -> 0f
    }
    val bob = if (f.action == FighterAction.WALK) sin(animTime * 11f) * 3.5f * u else sin(animTime * 3.5f) * 2f * u

    drawMonsterShape(
        shape = m.shape,
        cx = cx + lunge,
        groundY = baseFootY - bob,
        u = u,
        facing = f.facing,
        primary = m.primaryColor,
        glow = m.glowColor,
        animTime = animTime,
        isSilhouette = false,
        isFlash = f.hitFlashTimer > 0f
    )

    drawFighterStatusOverlays(f, cx, baseFootY, scaleY)
}

fun DrawScope.drawFighterStatusOverlays(
    f: FighterState,
    cx: Float,
    footY: Float,
    scaleY: Float
) {
    val u = scaleY.coerceIn(0.7f, 1.4f)
    if (f.regenTimer > 0f) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF4ADE80).copy(alpha = 0.32f), Color.Transparent),
                center = Offset(cx, footY - 48f * u),
                radius = 52f * u
            ),
            radius = 52f * u,
            center = Offset(cx, footY - 48f * u)
        )
    }
    if (f.armorTimer > 0f) {
        drawCircle(
            color = Color(0xFFFFC93C).copy(alpha = 0.72f),
            radius = 48f * u,
            center = Offset(cx, footY - 50f * u),
            style = Stroke(width = 4.5f * u)
        )
    }
    if (f.bimoShieldHp > 0f) {
        drawCircle(
            color = Color(0xFFB45309).copy(alpha = 0.75f),
            radius = 46f * u,
            center = Offset(cx, footY - 48f * u),
            style = Stroke(width = 4f * u)
        )
        val frac = (f.bimoShieldHp / f.bimoShieldMaxHp.coerceAtLeast(1f)).coerceIn(0f, 1f)
        drawRect(Color.Black.copy(alpha = 0.65f), Offset(cx - 28f * u, footY - 118f * u), Size(56f * u, 7f * u))
        drawRect(Color(0xFFD97706), Offset(cx - 28f * u, footY - 118f * u), Size(56f * u * frac, 7f * u))
    }
    if (f.freezeTimer > 0f) {
        val icePath = Path().apply {
            moveTo(cx - 28f * u, footY)
            lineTo(cx - 34f * u, footY - 58f * u)
            lineTo(cx - 12f * u, footY - 102f * u)
            lineTo(cx + 22f * u, footY - 96f * u)
            lineTo(cx + 34f * u, footY - 46f * u)
            lineTo(cx + 28f * u, footY)
            close()
        }
        drawPath(icePath, Color(0xFF7DD3FC).copy(alpha = 0.48f))
        drawPath(icePath, Color(0xFFE0F7FF).copy(alpha = 0.90f), style = Stroke(width = 2.6f * u))
    }
    if (f.rootTimer > 0f) {
        drawLine(Color(0xFF15803D), Offset(cx - 26f * u, footY - 2f), Offset(cx + 26f * u, footY - 14f * u), strokeWidth = 5f * u, cap = StrokeCap.Round)
        drawLine(Color(0xFF22C55E), Offset(cx + 24f * u, footY - 2f), Offset(cx - 24f * u, footY - 16f * u), strokeWidth = 4f * u, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawMonsterShape(
    shape: String,
    cx: Float,
    groundY: Float,
    u: Float,
    facing: Int,
    primary: Color,
    glow: Color,
    animTime: Float,
    isSilhouette: Boolean,
    isFlash: Boolean
) {
    val body = if (isFlash) Color.White else primary
    val rim = if (isFlash) Color.White else glow
    val dir = facing.toFloat()
    val sway = sin(animTime * 6f) * 3f * u

    when (shape) {
        "WHITE_ZETSU" -> {
            // Pale humanoid White Zetsu with plant-like green collar fins
            val legCol = if (isFlash) Color.White else Color(0xFFE2E8F0)
            drawLine(legCol, Offset(cx - 8f * u, groundY - 24f * u), Offset(cx - 12f * u, groundY), strokeWidth = 7f * u, cap = StrokeCap.Round)
            drawLine(legCol, Offset(cx + 8f * u, groundY - 24f * u), Offset(cx + 12f * u, groundY), strokeWidth = 7f * u, cap = StrokeCap.Round)
            drawRoundRect(body, Offset(cx - 15f * u, groundY - 64f * u), Size(30f * u, 42f * u), CornerRadius(10f * u, 10f * u))
            drawRoundRect(rim, Offset(cx - 15f * u, groundY - 64f * u), Size(30f * u, 42f * u), CornerRadius(10f * u, 10f * u), style = Stroke(width = 2.2f * u))
            // Flytrap collar flare around neck/head
            val collar = Path().apply {
                moveTo(cx - 24f * u, groundY - 78f * u)
                lineTo(cx - 12f * u, groundY - 62f * u)
                lineTo(cx + 12f * u, groundY - 62f * u)
                lineTo(cx + 24f * u, groundY - 78f * u)
            }
            drawPath(collar, Color(0xFF4ADE80), style = Stroke(width = 4.5f * u, join = StrokeJoin.Round, cap = StrokeCap.Round))
            drawCircle(body, 13f * u, Offset(cx, groundY - 76f * u))
            drawCircle(rim, 13f * u, Offset(cx, groundY - 76f * u), style = Stroke(width = 2f * u))
            if (!isSilhouette) {
                drawCircle(Color(0xFFFDE047), 2.8f * u, Offset(cx + dir * 5f * u, groundY - 76f * u))
            }
        }
        "AKATSUKI", "BOSS_AKATSUKI" -> {
            // Iconic Akatsuki black cloak with tall collar + red clouds + slashed headband
            val isBoss = shape == "BOSS_AKATSUKI"
            val cloakCol = if (isFlash) Color.White else Color(0xFF0F172A)
            val cloudCol = if (isFlash) Color.White else Color(0xFFDC2626)
            val cloak = Path().apply {
                moveTo(cx - 16f * u, groundY - 68f * u)
                lineTo(cx + 16f * u, groundY - 68f * u)
                lineTo(cx + 26f * u - sway * 0.4f, groundY - 4f * u)
                lineTo(cx - 26f * u - sway * 0.4f, groundY - 4f * u)
                close()
            }
            drawPath(cloak, cloakCol)
            drawPath(cloak, cloudCol, style = Stroke(width = (if (isBoss) 3.2f else 2.2f) * u, join = StrokeJoin.Round))
            // Tall collar
            drawRect(cloakCol, Offset(cx - 17f * u, groundY - 76f * u), Size(34f * u, 12f * u))
            drawRect(cloudCol, Offset(cx - 17f * u, groundY - 76f * u), Size(34f * u, 12f * u), style = Stroke(width = 1.6f * u))
            // Red cloud motifs
            if (!isSilhouette) {
                drawCircle(cloudCol, 4.5f * u, Offset(cx - 8f * u, groundY - 44f * u))
                drawCircle(cloudCol, 3.8f * u, Offset(cx - 3f * u, groundY - 43f * u))
                drawCircle(cloudCol, 4.2f * u, Offset(cx + 9f * u, groundY - 26f * u))
                drawCircle(cloudCol, 3.4f * u, Offset(cx + 13f * u, groundY - 25f * u))
            }
            // Head + spiky hair
            val hy = groundY - 82f * u
            drawCircle(if (isFlash) Color.White else Color(0xFFFDE68A), 13f * u, Offset(cx, hy))
            val hair = Path().apply {
                moveTo(cx - 14f * u, hy - 2f * u)
                lineTo(cx - 18f * u, hy - 18f * u)
                lineTo(cx - 6f * u, hy - 12f * u)
                lineTo(cx, hy - 24f * u)
                lineTo(cx + 7f * u, hy - 12f * u)
                lineTo(cx + 18f * u, hy - 17f * u)
                lineTo(cx + 14f * u, hy - 2f * u)
                close()
            }
            drawPath(hair, if (isBoss) Color(0xFFEA580C) else body)
            // Slashed Akatsuki headband
            drawRect(Color(0xFF1E293B), Offset(cx - 13f * u, hy - 8f * u), Size(26f * u, 5f * u))
            drawRect(Color(0xFFCBD5E1), Offset(cx - 7f * u, hy - 7.5f * u), Size(14f * u, 4f * u))
            if (!isSilhouette) {
                val eyeCol = if (isBoss) Color(0xFFC084FC) else rim
                drawCircle(eyeCol, if (isBoss) 3.8f * u else 2.8f * u, Offset(cx + dir * 5f * u, hy + 1f * u))
                if (isBoss) {
                    // Rinnegan outer ring & floating chakra rod
                    drawCircle(Color(0xFF1E1B4B), 4.2f * u, Offset(cx + dir * 5f * u, hy + 1f * u), style = Stroke(width = 1.2f * u))
                    drawLine(Color(0xFF09090B), Offset(cx + dir * 18f * u, groundY - 62f * u), Offset(cx + dir * 32f * u, groundY - 22f * u), strokeWidth = 3.5f * u, cap = StrokeCap.Round)
                }
            }
        }
        "EDO_TENSEI" -> {
            // Cracked reanimated shinobi with dark sclera eyes and rising ash aura
            val legCol = if (isFlash) Color.White else Color(0xFF334155)
            drawLine(legCol, Offset(cx - 9f * u, groundY - 26f * u), Offset(cx - 13f * u, groundY), strokeWidth = 7f * u, cap = StrokeCap.Round)
            drawLine(legCol, Offset(cx + 9f * u, groundY - 26f * u), Offset(cx + 13f * u, groundY), strokeWidth = 7f * u, cap = StrokeCap.Round)
            drawRoundRect(body, Offset(cx - 16f * u, groundY - 66f * u), Size(32f * u, 44f * u), CornerRadius(6f * u, 6f * u))
            drawRoundRect(rim, Offset(cx - 16f * u, groundY - 66f * u), Size(32f * u, 44f * u), CornerRadius(6f * u, 6f * u), style = Stroke(width = 2.2f * u))
            val hy = groundY - 79f * u
            drawCircle(if (isFlash) Color.White else Color(0xFFCBD5E1), 13.5f * u, Offset(cx, hy))
            drawCircle(Color(0xFF475569), 13.5f * u, Offset(cx, hy), style = Stroke(width = 2f * u))
            // Edo Tensei face cracks
            if (!isSilhouette) {
                drawLine(Color(0xFF1E293B), Offset(cx - 7f * u, hy - 7f * u), Offset(cx - 2f * u, hy + 8f * u), strokeWidth = 1.4f * u)
                drawLine(Color(0xFF1E293B), Offset(cx + 6f * u, hy - 6f * u), Offset(cx + 9f * u, hy + 6f * u), strokeWidth = 1.3f * u)
                drawCircle(Color(0xFF09090B), 3.4f * u, Offset(cx + dir * 5f * u, hy))
                drawCircle(rim, 1.8f * u, Offset(cx + dir * 5f * u, hy))
            }
            // Flowing cracked hair
            drawPath(Path().apply {
                moveTo(cx - 15f * u, hy + 4f * u)
                lineTo(cx - 18f * u, hy - 14f * u)
                lineTo(cx, hy - 22f * u)
                lineTo(cx + 18f * u, hy - 14f * u)
                lineTo(cx + 15f * u, hy + 4f * u)
                close()
            }, Color(0xFF1E293B))
        }
        "ANBU_DARK" -> {
            // Black ops ANBU shinobi with porcelain mask & katana on back
            drawLine(Color(0xFF09090B), Offset(cx - 20f * u, groundY - 88f * u), Offset(cx + 18f * u, groundY - 34f * u), strokeWidth = 4f * u, cap = StrokeCap.Round)
            drawLine(body, Offset(cx - 9f * u, groundY - 26f * u), Offset(cx - 14f * u, groundY), strokeWidth = 7f * u, cap = StrokeCap.Round)
            drawLine(body, Offset(cx + 9f * u, groundY - 26f * u), Offset(cx + 14f * u, groundY), strokeWidth = 7f * u, cap = StrokeCap.Round)
            drawRoundRect(body, Offset(cx - 15f * u, groundY - 64f * u), Size(30f * u, 40f * u), CornerRadius(6f * u, 6f * u))
            drawRoundRect(rim, Offset(cx - 15f * u, groundY - 64f * u), Size(30f * u, 40f * u), CornerRadius(6f * u, 6f * u), style = Stroke(width = 2f * u))
            val hy = groundY - 76f * u
            // White ANBU porcelain mask
            drawCircle(if (isFlash) Color.White else Color(0xFFF8FAFC), 13f * u, Offset(cx, hy))
            drawCircle(rim, 13f * u, Offset(cx, hy), style = Stroke(width = 2f * u))
            if (!isSilhouette) {
                drawLine(Color(0xFFDC2626), Offset(cx - 7f * u, hy - 5f * u), Offset(cx + 7f * u, hy + 5f * u), strokeWidth = 1.8f * u)
                drawCircle(Color(0xFF09090B), 2.5f * u, Offset(cx + dir * 5f * u, hy - 2f * u))
            }
        }
        "OTSU" -> {
            // Celestial Otsutsuki silhouette with twin horns & white flowing robe
            val robe = Path().apply {
                moveTo(cx - 16f * u, groundY - 70f * u)
                lineTo(cx + 16f * u, groundY - 70f * u)
                lineTo(cx + 28f * u - sway * 0.5f, groundY - 2f * u)
                lineTo(cx - 28f * u - sway * 0.5f, groundY - 2f * u)
                close()
            }
            drawPath(robe, if (isFlash) Color.White else Color(0xFFF1F5F9))
            drawPath(robe, rim, style = Stroke(width = 2.4f * u))
            val hy = groundY - 84f * u
            drawCircle(if (isFlash) Color.White else Color(0xFFE2E8F0), 14f * u, Offset(cx, hy))
            // Twin Otsutsuki horns
            drawLine(rim, Offset(cx - 8f * u, hy - 10f * u), Offset(cx - 18f * u, hy - 28f * u), strokeWidth = 4.2f * u, cap = StrokeCap.Round)
            drawLine(rim, Offset(cx + 8f * u, hy - 10f * u), Offset(cx + 18f * u, hy - 28f * u), strokeWidth = 4.2f * u, cap = StrokeCap.Round)
            if (!isSilhouette) {
                drawCircle(Color(0xFFEF4444), 2.8f * u, Offset(cx, hy - 8f * u))
                drawCircle(Color(0xFF93C5FD), 2.8f * u, Offset(cx + dir * 5f * u, hy))
            }
        }
        else -> {
            // ROGUE_NINJA — agile ninja with village vest, flying headband tails & kunai
            val scar = Path().apply {
                moveTo(cx - dir * 10f * u, groundY - 76f * u)
                quadraticTo(cx - dir * 24f * u, groundY - 82f * u + sway, cx - dir * 32f * u, groundY - 70f * u - sway * 0.4f)
            }
            drawPath(scar, rim, style = Stroke(width = 3.5f * u, cap = StrokeCap.Round))
            drawLine(body, Offset(cx - 9f * u, groundY - 25f * u), Offset(cx - 14f * u, groundY), strokeWidth = 7f * u, cap = StrokeCap.Round)
            drawLine(body, Offset(cx + 9f * u, groundY - 25f * u), Offset(cx + 14f * u, groundY), strokeWidth = 7f * u, cap = StrokeCap.Round)
            drawRoundRect(body, Offset(cx - 15f * u, groundY - 62f * u), Size(30f * u, 39f * u), CornerRadius(6f * u, 6f * u))
            drawRoundRect(rim, Offset(cx - 15f * u, groundY - 62f * u), Size(30f * u, 39f * u), CornerRadius(6f * u, 6f * u), style = Stroke(width = 2.2f * u))
            val hy = groundY - 75f * u
            drawCircle(if (isFlash) Color.White else Color(0xFF1E293B), 13f * u, Offset(cx, hy))
            drawCircle(rim, 13f * u, Offset(cx, hy), style = Stroke(width = 2f * u))
            // Headband plate
            drawRect(Color(0xFFCBD5E1), Offset(cx - 7f * u, hy - 8f * u), Size(14f * u, 4.5f * u))
            // Kunai blade held forward
            drawLine(Color(0xFFE2E8F0), Offset(cx + dir * 12f * u, groundY - 46f * u), Offset(cx + dir * 30f * u, groundY - 42f * u), strokeWidth = 3f * u, cap = StrokeCap.Round)
            if (!isSilhouette) {
                drawCircle(rim, 2.8f * u, Offset(cx + dir * 5f * u, hy + 1f * u))
            }
        }
    }
}
