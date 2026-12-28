package com.example.ui.components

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
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.CharacterId
import com.example.game.FighterAction
import com.example.game.FighterState
import com.example.game.GameData
import com.example.game.MinionEntity
import com.example.game.SkillPhase
import com.example.game.SkinRarity
import com.example.ui.theme.BimoGreen
import com.example.ui.theme.BossCrimson
import com.example.ui.theme.DewiYellow
import com.example.ui.theme.EzaMagentaRift
import com.example.ui.theme.EzaPurpleBright
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.RakaFlame
import com.example.ui.theme.SintaCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 2D Segmented Skeletal Rig Renderer — Upgraded for all 13 playable fighters + 6 monsters/boss.
 * - Real torso rotation / windup-active-recovery pose bending
 * - Active lunging spirit beasts (claw, bite, leap, crash, roar)
 * - Weapons clearly visible in hand in ALL poses!
 * - Skin rarity effects (Langka trails, Epik burning aura, Elite hover-glide + armored larger spirit + Eza wings)
 */
fun DrawScope.drawSegmentedFighter(
    f: FighterState,
    scaleX: Float,
    groundY: Float,
    scaleY: Float,
    animTime: Float,
    ox: Float,
    oy: Float,
    forcedKneelByEza: Boolean
) {
    val wobbleX = if (f.hitWobbleTimer > 0f) sin(animTime * 68f) * 9f * (f.hitWobbleTimer / 0.25f) else 0f
    val cx = f.x * scaleX + ox + wobbleX
    val feetY = groundY - f.y * scaleY + oy
    val baseUnit = 1.32f * scaleY.coerceIn(0.68f, 1.38f)

    val sizeMult = when (f.characterId) {
        CharacterId.NARUTO -> 0.96f
        CharacterId.SASUKE -> 1.02f
        CharacterId.SAKURA -> 0.94f
        CharacterId.OBITO -> 1.03f
        CharacterId.MADARA -> 1.06f
        CharacterId.KAKASHI -> 1.02f
        CharacterId.HASHIRAMA -> 1.05f
        CharacterId.KISAME, CharacterId.MIGHT_GUY, CharacterId.KILLER_BEE -> 1.05f
        CharacterId.HIMAWARI -> 0.88f
        CharacterId.PAIN -> if (f.bossPhase >= 3) 1.24f else 1.08f
        else -> 1.00f
    }
    val u = baseUnit * sizeMult
    val isElite = f.skinRarity == SkinRarity.ELITE && !f.characterId.isMonster
    val isEpic = f.skinRarity == SkinRarity.EPIC && !f.characterId.isMonster
    val isRare = f.skinRarity == SkinRarity.RARE && !f.characterId.isMonster
    val hoverOffset = when {
        f.characterId == CharacterId.MADARA && f.juubiModeTimer > 0f -> (18f + sin(animTime * 4.5f) * 4f) * u
        f.characterId == CharacterId.KAGUYA || f.characterId == CharacterId.KONAN -> (10f + sin(animTime * 3.5f + f.slot) * 3.5f) * u
        isElite && f.action != FighterAction.FALL && !f.isKneeling -> (13f + sin(animTime * 5.2f + f.slot) * 4.5f) * u
        else -> 0f
    }
    val drawFeetY = feetY - hoverOffset
    // Untargetable states: Kamui vanish / Banish!
    if (f.banishTimer > 0f || f.kamuiHideTimer > 0f) {
        val swirlR = (28f + sin(animTime * 18f) * 6f) * u
        val sc = Offset(cx, drawFeetY - 46f * u)
        drawCircle(Color(0xFF0F172A).copy(alpha = 0.65f), radius = swirlR, center = sc)
        drawCircle(if (f.kamuiHideTimer > 0f) Color(0xFFEA580C) else Color(0xFF38BDF8), radius = swirlR, center = sc, style = Stroke(width = 3.5f * u))
        return
    }

    // Strong grounded contact shadow beneath feet
    val shadowScale = (1f - ((f.y + hoverOffset / scaleY.coerceAtLeast(0.5f)) / 300f)).coerceIn(0.32f, 1f)
    drawOval(
        color = Color.Black.copy(alpha = 0.52f * shadowScale),
        topLeft = Offset(cx - 34f * u * shadowScale, groundY - 7f + oy),
        size = Size(68f * u * shadowScale, 14f)
    )

    // Light trails for dashes & Rare/Epic/Elite skins
    val trailActive = f.ghostPositions.isNotEmpty() || ((isRare || isEpic || isElite) &&
        (f.action == FighterAction.WALK || f.action == FighterAction.PUNCH || f.action == FighterAction.KICK || f.action == FighterAction.SKILL || f.action == FighterAction.DASH))
    for ((idx, pos) in f.ghostPositions.withIndex()) {
        val alpha = (if (isElite) 0.42f else if (isEpic) 0.34f else 0.28f) * (1f - idx / 6f)
        drawCircle(
            color = f.auraColor.copy(alpha = alpha),
            radius = (if (isElite) 26f else 22f) * u,
            center = Offset(pos.first * scaleX + ox, groundY - (pos.second + 54f) * scaleY + oy)
        )
    }
    if (trailActive && !f.characterId.isMonster) {
        val tDir = -f.facing.toFloat()
        for (i in 1..3) {
            val tx = cx + tDir * (14f + i * 14f) * u
            val ty = drawFeetY - (40f + sin(animTime * 14f + i) * 14f) * u
            drawCircle(color = f.auraColor.copy(alpha = 0.36f - i * 0.09f), radius = (11f - i * 2f) * u, center = Offset(tx, ty))
        }
    }

    // Floating active spirit beast (lunges forward & enlarges when attacking/skilling!)
    if (!f.characterId.isMonster) {
        drawFloatingSpirit(f, cx, drawFeetY, u, animTime)
    }

    // Aura flare around fighter (scales with auraTier every 5 upgrade levels!)
    val energyRatio = (f.energy / 100f).coerceIn(0f, 1f)
    val tierBoost = f.auraTier * 0.09f
    val rarityBoost = when {
        isElite -> 0.30f
        isEpic -> 0.18f
        isRare -> 0.08f
        else -> 0f
    }
    val auraPulse = 1f + sin(animTime * (if (energyRatio >= 1f || isElite) 14f else 7f) + f.slot) * 0.12f
    val auraR = (58f + energyRatio * 24f) * (1f + tierBoost + rarityBoost) * u * auraPulse
    val auraAlpha = (0.38f + energyRatio * 0.24f + f.auraTier * 0.04f + rarityBoost * 0.4f).coerceIn(0.32f, 0.85f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(f.auraColor.copy(alpha = auraAlpha), Color.Transparent),
            center = Offset(cx, drawFeetY - 52f * u),
            radius = auraR
        ),
        radius = auraR,
        center = Offset(cx, drawFeetY - 52f * u)
    )
    if (f.auraTier >= 1 && !f.characterId.isMonster) {
        drawCircle(
            color = f.scarfColor.copy(alpha = (0.28f + f.auraTier * 0.06f).coerceAtMost(0.75f)),
            radius = auraR * 0.78f,
            center = Offset(cx, drawFeetY - 52f * u),
            style = Stroke(width = (1.5f + f.auraTier * 0.45f) * u)
        )
    }

    // Continuous burning aura flames for Epik & Elite skins
    if (isEpic || isElite) {
        val flameCount = if (isElite) 6 else 4
        for (i in 0 until flameCount) {
            val phase = animTime * (7f + i) + i * 1.4f
            val fx = cx + sin(phase) * (24f + (i % 2) * 10f) * u
            val fy = drawFeetY - ((phase * 18f) % 92f) * u
            val r = (if (isElite) 9f else 6.5f) * u
            drawCircle(color = (if (isElite && i % 2 == 0) GoldCoin else f.auraColor).copy(alpha = 0.65f), radius = r, center = Offset(fx, fy))
        }
    }

    // All playable & ninja fighters use the segmented shinobi rig
    drawHumanSegmentedRig(cx, drawFeetY, u, f, animTime, forcedKneelByEza)

    // Fire shield dome (Raka S3)
    if (f.fireShieldTimer > 0f) {
        val shieldR = 56f * u * auraPulse
        drawCircle(color = f.auraColor.copy(alpha = 0.25f), radius = shieldR, center = Offset(cx, drawFeetY - 50f * u))
        drawCircle(color = f.auraColor.copy(alpha = 0.80f), radius = shieldR, center = Offset(cx, drawFeetY - 50f * u), style = Stroke(width = 5f * u))
        for (i in 0..5) {
            val a = animTime * 7.5f + i * (2f * PI.toFloat() / 6f)
            drawCircle(GoldCoin.copy(alpha = 0.85f), radius = 6.5f * u, center = Offset(cx + cos(a) * shieldR, (drawFeetY - 50f * u) + sin(a) * shieldR * 0.78f))
        }
    }
    // Naruto Mode Kurama yellow chakra cloak!
    if (f.kuramaModeTimer > 0f) {
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFACC15).copy(alpha = 0.42f), Color.Transparent), center = Offset(cx, drawFeetY - 54f * u), radius = 78f * u),
            radius = 78f * u, center = Offset(cx, drawFeetY - 54f * u)
        )
        drawCircle(Color(0xFFFDE047).copy(alpha = 0.75f), radius = 58f * u * auraPulse, center = Offset(cx, drawFeetY - 54f * u), style = Stroke(width = 4f * u))
    }
    // Sasuke Jubah Susanoo purple ribcage!
    if (f.susanooTimer > 0f) {
        for (r in -1..1) {
            val ry = drawFeetY - (42f + r * 14f) * u
            drawArc(Color(0xFFA855F7).copy(alpha = 0.78f), 190f, 160f, false, Offset(cx - 42f * u, ry - 18f * u), Size(84f * u, 36f * u), style = Stroke(width = 6f * u, cap = StrokeCap.Round))
        }
    }
    // Fusion Duo dual-color glowing ring!
    if (f.isFusion && f.fusionPartnerChar != null) {
        val partnerColor = GameData.getCharacter(f.fusionPartnerChar).glowColor
        drawCircle(partnerColor.copy(alpha = 0.65f), radius = 66f * u * auraPulse, center = Offset(cx, drawFeetY - 52f * u), style = Stroke(width = 5f * u))
        drawCircle(f.auraColor.copy(alpha = 0.55f), radius = 74f * u, center = Offset(cx, drawFeetY - 52f * u), style = Stroke(width = 3f * u))
    }
    // Madara BLUE Susanoo giant ribcage + aura!
    if (f.blueSusanooTimer > 0f) {
        for (r in -1..2) {
            val ry = drawFeetY - (40f + r * 16f) * u
            drawArc(Color(0xFF3B82F6).copy(alpha = 0.85f), 185f, 170f, false, Offset(cx - 56f * u, ry - 22f * u), Size(112f * u, 44f * u), style = Stroke(width = 8f * u, cap = StrokeCap.Round))
        }
    }
    // Madara Juubi floating black Gudodama orbs!
    if (f.juubiModeTimer > 0f) {
        drawCircle(Color.White.copy(alpha = 0.35f), radius = 64f * u * auraPulse, center = Offset(cx, drawFeetY - 54f * u))
        for (i in 0..5) {
            val ang = animTime * 2.4f + i * (2f * PI.toFloat() / 6f)
            drawCircle(Color(0xFF09090B), radius = 7.5f * u, center = Offset(cx + cos(ang) * 48f * u, drawFeetY - 58f * u + sin(ang) * 32f * u))
        }
    }
    // Generic Shield bubble
    if (f.genericShieldHp > 0f) {
        drawCircle(Color(0xFF7DD3FC).copy(alpha = 0.18f), radius = 56f * u, center = Offset(cx, drawFeetY - 50f * u))
        drawCircle(Color(0xFFE0F2FE).copy(alpha = 0.85f), radius = 56f * u, center = Offset(cx, drawFeetY - 50f * u), style = Stroke(width = 3.5f * u))
    }
    // Hashirama Sage Mode green-gold aura
    if (f.sageModeTimer > 0f) {
        drawCircle(Color(0xFF4ADE80).copy(alpha = 0.25f), radius = 68f * u * auraPulse, center = Offset(cx, drawFeetY - 54f * u))
        drawCircle(Color(0xFFD97706), radius = 60f * u, center = Offset(cx, drawFeetY - 54f * u), style = Stroke(width = 4f * u))
    }
    // Status markers above head!
    val markY = drawFeetY - 126f * u
    if (f.karmaMarkTimer > 0f) {
        drawCircle(Color(0xFF38BDF8), radius = 8f * u, center = Offset(cx, markY), style = Stroke(width = 2.5f * u))
    }
    if (f.graveLockTimer > 0f || f.seraChainTimer > 0f) {
        drawRect(GoldCoin, Offset(cx - 6f * u, markY - 8f * u), Size(12f * u, 14f * u), style = Stroke(width = 2.5f * u))
    }
    if (f.summonLockTimer > 0f) {
        drawLine(Color(0xFFEF4444), Offset(cx + 12f * u, markY - 6f * u), Offset(cx + 24f * u, markY + 6f * u), strokeWidth = 3f * u)
        drawLine(Color(0xFFEF4444), Offset(cx + 24f * u, markY - 6f * u), Offset(cx + 12f * u, markY + 6f * u), strokeWidth = 3f * u)
    }
    if (f.morvaRevivingTimer > 0f) {
        drawRect(Color(0xFF334155), Offset(cx - 32f * u, drawFeetY - 16f * u), Size(64f * u, 20f * u))
    }

    // Hexagonal Light Shield bubble (Fajar S2)
    if (f.lightShieldTimer > 0f) {
        val r = 58f * u * auraPulse
        val sc = Offset(cx, drawFeetY - 50f * u)
        val hex = Path().apply {
            for (i in 0..5) {
                val a = animTime * 1.4f + i * (PI.toFloat() / 3f)
                val pt = Offset(sc.x + cos(a) * r, sc.y + sin(a) * r)
                if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
            }
            close()
        }
        drawPath(hex, GoldCoin.copy(alpha = 0.20f))
        drawPath(hex, GoldCoin.copy(alpha = 0.92f), style = Stroke(width = 4.5f * u, join = StrokeJoin.Round))
    }

    // Healing rain drops (Sinta S3 / Sakura S3)
    if (f.rainHealTimer > 0f) {
        val rainCol = if (f.characterId == CharacterId.SAKURA) Color(0xFF4ADE80) else SintaCyan
        for (i in -3..3) {
            val dropX = cx + i * 13f * u
            val dropY = drawFeetY - 115f * u + ((animTime * 210f + (i + 4) * 29f) % 120f) * u
            drawLine(color = rainCol.copy(alpha = 0.85f), start = Offset(dropX, dropY), end = Offset(dropX - 2f * u, dropY + 14f * u), strokeWidth = 3f * u, cap = StrokeCap.Round)
        }
    }

    // Burn flames (Raka / Amaterasu black-purple flames!)
    if (f.burnTimer > 0f) {
        val outerCol = if (f.amaterasuBurn) Color(0xFF1A0526) else RakaFlame
        val innerCol = if (f.amaterasuBurn) Color(0xFFC026D3) else GoldCoin
        for (i in -1..1) {
            val fy = feetY - (28f + (i + 1) * 20f) * u + sin(animTime * 18f + i) * 6f
            drawCircle(outerCol.copy(alpha = 0.85f), radius = 12f * u, center = Offset(cx + i * 13f * u, fy))
            drawCircle(innerCol.copy(alpha = 0.9f), radius = 6f * u, center = Offset(cx + i * 13f * u, fy))
        }
    }

    // Poison bubbles (Tania!)
    if (f.poisonTimer > 0f) {
        for (i in -1..1) {
            val by = feetY - ((animTime * 60f + (i + 2) * 35f) % 85f) * u
            drawCircle(Color(0xFF4ADE80).copy(alpha = 0.72f), radius = 6f * u, center = Offset(cx + i * 16f * u, by))
            drawCircle(Color(0xFFA855F7).copy(alpha = 0.8f), radius = 6f * u, center = Offset(cx + i * 16f * u, by), style = Stroke(width = 1.6f * u))
        }
    }

    // Root vines around feet (Bimo)
    if (f.rootTimer > 0f) {
        val isIce = f.slowTimer > 0f && f.auraColor != BimoGreen
        for (i in -2..2) {
            val rx = cx + i * 11f * u
            val path = Path().apply {
                moveTo(rx, feetY + 2f)
                quadraticTo(rx + (if (i % 2 == 0) 9f else -9f) * u, feetY - 18f * u, rx - i * 4f * u, feetY - 36f * u)
            }
            drawPath(path, if (isIce) Color(0xFF0284C7) else Color(0xFF2D6A4F), style = Stroke(width = 6f * u, cap = StrokeCap.Round))
            drawPath(path, if (isIce) Color(0xFFE0F7FF) else BimoGreen, style = Stroke(width = 2.5f * u, cap = StrokeCap.Round))
        }
    }

    // Block shield arc
    if (f.isBlocking) {
        val shieldColor = f.auraColor
        drawArc(
            color = shieldColor.copy(alpha = 0.86f),
            startAngle = if (f.facing == 1) -75f else 105f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - 44f * u, feetY - 96f * u),
            size = Size(88f * u, 92f * u),
            style = Stroke(width = 7.5f * u, cap = StrokeCap.Round)
        )
    }

    // Speed boost golden aura ring
    if (f.speedBoostTimer > 0f) {
        drawCircle(GoldCoin.copy(alpha = 0.6f), radius = 48f * u * auraPulse, center = Offset(cx, feetY - 50f * u), style = Stroke(width = 2.5f))
    }

    // Stun spinning stars
    if (f.stunTimer > 0f) {
        val headY = feetY - 82f * u
        for (i in 0..2) {
            val a = animTime * 7f + i * (2f * PI.toFloat() / 3f)
            drawCircle(EzaMagentaRift, radius = 5.5f * u, center = Offset(cx + cos(a) * 24f * u, headY + sin(a) * 7f * u))
        }
    }
}

private fun DrawScope.drawFloatingSpirit(
    f: FighterState,
    cx: Float,
    feetY: Float,
    u: Float,
    animTime: Float
) {
    val dir = f.facing.toFloat()
    val fullEnergy = f.energy >= 100f
    val isElite = f.skinRarity == SkinRarity.ELITE
    val isEpic = f.skinRarity == SkinRarity.EPIC
    val lunge = f.spiritLunge.coerceIn(0f, 1.2f)
    val tierScale = 1f + f.auraTier * 0.055f
    val rarityScale = when {
        isElite -> 1.26f
        isEpic -> 1.12f
        else -> 1f
    }
    val spiritScale = (if (fullEnergy) 1.32f else 0.94f) * (1f + lunge * 0.36f) * tierScale * rarityScale * (1f + sin(animTime * 4f) * 0.05f) * u
    val bob = sin(animTime * 3.8f + f.slot) * 7f * u
    // When lunging/attacking, spirit surges FORWARD ahead of fighter!
    val sx = cx - dir * (if (isElite) 66f else 56f) * u + dir * lunge * 112f * u
    val sy = feetY - (if (isElite) 108f else 94f) * u + bob + lunge * 12f * u
    val c = f.auraColor
    val alpha = (if (fullEnergy || isElite || lunge > 0.1f) 0.96f else 0.68f + f.auraTier * 0.04f).coerceAtMost(0.98f)

    if (f.auraTier >= 1 || isEpic || isElite || lunge > 0.2f) {
        val haloR = (38f + f.auraTier * 4f + lunge * 22f + (if (isElite) 14f else 0f)) * spiritScale
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf((if (isElite) GoldCoin else c).copy(alpha = if (isElite || lunge > 0.2f) 0.56f else 0.36f), Color.Transparent),
                center = Offset(sx, sy - 6f * spiritScale),
                radius = haloR
            ),
            radius = haloR,
            center = Offset(sx, sy - 6f * spiritScale)
        )
    }

    when (f.characterId) {
        CharacterId.NARUTO -> {
            // Roh Rubah Ekor Sembilan (KYUUBI — 9 sweeping fiery orange tails!)
            for (i in -4..4) {
                val wave = sin(animTime * 7f + i * 0.7f) * 8f * spiritScale
                val tail = Path().apply {
                    moveTo(sx - dir * 6f * spiritScale, sy + 8f * spiritScale)
                    quadraticTo(sx - dir * (34f + (4 - kotlin.math.abs(i)) * 5f) * spiritScale, sy + i * 10f * spiritScale + wave, sx - dir * 56f * spiritScale, sy + i * 13f * spiritScale - wave * 0.5f)
                }
                drawPath(tail, Color(0xFFFF6D00).copy(alpha = alpha * 0.78f), style = Stroke(width = 7.5f * spiritScale, cap = StrokeCap.Round))
            }
            val head = Path().apply {
                moveTo(sx - dir * 10f * spiritScale, sy - 16f * spiritScale)
                lineTo(sx - dir * 4f * spiritScale, sy - 38f * spiritScale)
                lineTo(sx + dir * 6f * spiritScale, sy - 18f * spiritScale)
                lineTo(sx + dir * 14f * spiritScale, sy - 36f * spiritScale)
                lineTo(sx + dir * 20f * spiritScale, sy - 14f * spiritScale)
                lineTo(sx + dir * 36f * spiritScale, sy - 4f * spiritScale)
                lineTo(sx - dir * 10f * spiritScale, sy + 8f * spiritScale)
                close()
            }
            drawPath(head, Color(0xFFFF8C00).copy(alpha = alpha * 0.94f))
            drawPath(head, Color(0xFFFFEA00), style = Stroke(width = 2.6f * spiritScale))
            drawCircle(Color.Red, radius = 3.5f * spiritScale, center = Offset(sx + dir * 14f * spiritScale, sy - 10f * spiritScale))
        }
        CharacterId.SASUKE -> {
            // Roh SUSANOO (giant armored purple samurai warrior!)
            val armor = Path().apply {
                moveTo(sx - 28f * spiritScale, sy + 24f * spiritScale)
                lineTo(sx - 34f * spiritScale, sy - 18f * spiritScale)
                lineTo(sx - 18f * spiritScale, sy - 42f * spiritScale)
                lineTo(sx, sy - 50f * spiritScale)
                lineTo(sx + 18f * spiritScale, sy - 42f * spiritScale)
                lineTo(sx + 34f * spiritScale, sy - 18f * spiritScale)
                lineTo(sx + 28f * spiritScale, sy + 24f * spiritScale)
                close()
            }
            drawPath(armor, Color(0xFF4C1D95).copy(alpha = alpha * 0.85f))
            drawPath(armor, c.copy(alpha = alpha), style = Stroke(width = 3.5f * spiritScale, join = StrokeJoin.Round))
            // Susanoo horned samurai helm
            drawLine(c, Offset(sx - 12f * spiritScale, sy - 34f * spiritScale), Offset(sx - 24f * spiritScale, sy - 56f * spiritScale), strokeWidth = 4f * spiritScale, cap = StrokeCap.Round)
            drawLine(c, Offset(sx + 12f * spiritScale, sy - 34f * spiritScale), Offset(sx + 24f * spiritScale, sy - 56f * spiritScale), strokeWidth = 4f * spiritScale, cap = StrokeCap.Round)
            drawCircle(Color(0xFFFFEA00), radius = 3.6f * spiritScale, center = Offset(sx + dir * 9f * spiritScale, sy - 26f * spiritScale))
            // Susanoo glowing sword on lunge
            if (lunge > 0.15f) {
                drawLine(Color(0xFFDDD6FE), Offset(sx + dir * 24f * spiritScale, sy - 12f * spiritScale), Offset(sx + dir * 74f * spiritScale, sy + 22f * spiritScale), strokeWidth = 8f * spiritScale, cap = StrokeCap.Round)
            }
        }
        CharacterId.SAKURA -> {
            // Roh Siput Katsuyu (cute giant white-blue healing slug!)
            drawOval(Color(0xFFE0F2FE).copy(alpha = alpha * 0.92f), Offset(sx - 24f * spiritScale, sy - 12f * spiritScale), Size(48f * spiritScale, 32f * spiritScale))
            drawOval(Color(0xFF38BDF8).copy(alpha = alpha * 0.88f), Offset(sx - 14f * spiritScale, sy - 6f * spiritScale), Size(18f * spiritScale, 14f * spiritScale))
            drawOval(Color(0xFF38BDF8).copy(alpha = alpha * 0.88f), Offset(sx - 2f * spiritScale, sy - 10f * spiritScale), Size(12f * spiritScale, 10f * spiritScale))
            // Antennae
            drawLine(Color(0xFF38BDF8), Offset(sx + dir * 18f * spiritScale, sy - 10f * spiritScale), Offset(sx + dir * 26f * spiritScale, sy - 26f * spiritScale), strokeWidth = 3f * spiritScale, cap = StrokeCap.Round)
            drawLine(Color(0xFF38BDF8), Offset(sx + dir * 14f * spiritScale, sy - 12f * spiritScale), Offset(sx + dir * 20f * spiritScale, sy - 28f * spiritScale), strokeWidth = 3f * spiritScale, cap = StrokeCap.Round)
        }
        else -> Unit
    }

    // Elite Spirit Armor crown & border
    if (isElite) {
        val crownY = sy - 46f * spiritScale
        val crown = Path().apply {
            moveTo(sx - 14f * spiritScale, crownY + 8f * spiritScale)
            lineTo(sx - 18f * spiritScale, crownY - 6f * spiritScale)
            lineTo(sx - 6f * spiritScale, crownY + 2f * spiritScale)
            lineTo(sx, crownY - 12f * spiritScale)
            lineTo(sx + 6f * spiritScale, crownY + 2f * spiritScale)
            lineTo(sx + 18f * spiritScale, crownY - 6f * spiritScale)
            lineTo(sx + 14f * spiritScale, crownY + 8f * spiritScale)
            close()
        }
        drawPath(crown, GoldCoin.copy(alpha = 0.95f))
    }
}

private fun DrawScope.drawHumanSegmentedRig(
    cx: Float,
    feetY: Float,
    u: Float,
    f: FighterState,
    animTime: Float,
    forcedKneelByEza: Boolean
) {
    val dir = f.facing.toFloat()
    val bodyColor = when {
        f.hitFlashTimer > 0f -> Color.White
        f.characterId == CharacterId.NARUTO -> Color(0xFFFF6D00)
        f.characterId == CharacterId.SASUKE -> Color(0xFF1E3A8A)
        f.characterId == CharacterId.SAKURA -> Color(0xFFBE185D)
        else -> Color(0xFF0E091A)
    }
    val rimColor = if (f.hitFlashTimer > 0f) Color.White else f.auraColor
    val isKneel = f.isKneeling || forcedKneelByEza
    val isCrouch = f.isCrouching || isKneel || f.skillPhase == SkillPhase.WINDUP
    val fallen = f.action == FighterAction.FALL

    val torsoWidth = when (f.characterId) {
        CharacterId.KISAME, CharacterId.MIGHT_GUY, CharacterId.KILLER_BEE -> 20f * u
        CharacterId.SAKURA, CharacterId.HINATA, CharacterId.HIMAWARI, CharacterId.KONAN, CharacterId.TEMARI, CharacterId.SARADA, CharacterId.TSUNADE -> 13f * u
        else -> 16f * u
    }
    val torsoHeight = when (f.characterId) {
        CharacterId.NARUTO, CharacterId.SAKURA, CharacterId.HIMAWARI -> 25f * u
        else -> 30f * u
    }
    val legLength = when (f.characterId) {
        CharacterId.NARUTO, CharacterId.SAKURA, CharacterId.HIMAWARI -> 29f * u
        else -> 34f * u
    }

    val crouchDrop = if (isKneel) legLength * 0.56f else if (f.skillPhase == SkillPhase.WINDUP) 10f * u else if (isCrouch) legLength * 0.45f else 0f
    val stride = if (f.action == FighterAction.WALK) sin(f.walkPhase) * 16f * u else 0f
    val breath = sin(animTime * 4f + f.slot) * 2.2f * u

    // Dynamic body lean from windup -> lunge -> recovery + hit wobble!
    val dynamicLean = f.torsoLeanDeg + (if (f.hitWobbleTimer > 0f) -dir * 16f * (f.hitWobbleTimer / 0.25f) else 0f)

    val hipY = if (fallen) feetY - 10f * u else feetY - legLength + crouchDrop + breath * 0.4f
    val hip = Offset(cx, hipY)

    fun drawPart(a: Offset, b: Offset, width: Float, customCol: Color = bodyColor) {
        drawLine(rimColor, a, b, strokeWidth = width + 4.2f * u, cap = StrokeCap.Round)
        drawLine(customCol, a, b, strokeWidth = width, cap = StrokeCap.Round)
    }

    // Legs (with wide attack stance when attacking or in skill phase!)
    val wideStance = f.action == FighterAction.PUNCH || f.action == FighterAction.KICK || f.action == FighterAction.SKILL || f.skillPhase != SkillPhase.NONE
    val footL = when {
        fallen -> Offset(cx + dir * 32f * u, feetY - 4f * u)
        isKneel -> Offset(cx - dir * 16f * u, feetY)
        f.action == FighterAction.KICK -> Offset(cx - dir * 14f * u, feetY)
        wideStance -> Offset(cx - dir * 20f * u, feetY)
        else -> Offset(cx - 12f * u - stride, feetY)
    }
    val footR = when {
        fallen -> Offset(cx + dir * 20f * u, feetY - 12f * u)
        isKneel -> Offset(cx + dir * 16f * u, feetY)
        f.action == FighterAction.KICK -> Offset(cx + dir * 52f * u, hipY - 6f * u)
        wideStance -> Offset(cx + dir * 20f * u, feetY)
        else -> Offset(cx + 12f * u + stride, feetY)
    }
    val legThick = if (f.characterId == CharacterId.MIGHT_GUY || f.characterId == CharacterId.KISAME) 10f * u else 8f * u
    val legCol = if (f.characterId == CharacterId.NARUTO) Color(0xFF111827) else if (f.characterId == CharacterId.SASUKE) Color(0xFF1E293B) else bodyColor
    drawPart(hip, footL, legThick, legCol)
    drawPart(hip, footR, legThick, legCol)

    // Rotate upper body (torso, scarf, arms, weapon, head!) around the hip pivot!
    rotate(degrees = if (fallen) 0f else dynamicLean, pivot = hip) {
        val shoulder = Offset(if (fallen) cx - dir * 32f * u else cx, if (fallen) feetY - 14f * u else hipY - torsoHeight)
        val head = Offset(if (fallen) cx - dir * 48f * u else shoulder.x + (if (isKneel) dir * 6f * u else 0f), if (fallen) feetY - 18f * u else shoulder.y - 18f * u)

        // Back accessories (flowing shinobi scarf / Konan paper wings)
        when (f.characterId) {
            CharacterId.MINATO, CharacterId.TOBIRAMA, CharacterId.KONAN -> {
                val wave = sin(animTime * 10f + f.slot) * 8f * u
                drawPath(Path().apply { moveTo(shoulder.x, shoulder.y + 2f * u); quadraticTo(shoulder.x - dir * 26f * u, shoulder.y + 8f * u + wave, shoulder.x - dir * 52f * u, shoulder.y + 18f * u - wave * 0.5f) }, f.scarfColor, style = Stroke(width = 9f * u, cap = StrokeCap.Round))
            }
            else -> Unit
        }

        // Solid Torso
        if (!fallen) {
            val torsoRect = Path().apply {
                moveTo(shoulder.x - torsoWidth * 0.6f, shoulder.y)
                lineTo(shoulder.x + torsoWidth * 0.6f, shoulder.y)
                lineTo(hip.x + torsoWidth * 0.45f, hip.y + 4f * u)
                lineTo(hip.x - torsoWidth * 0.45f, hip.y + 4f * u)
                close()
            }
            drawPath(torsoRect, bodyColor)
            drawPath(torsoRect, rimColor, style = Stroke(width = 3f * u, join = StrokeJoin.Round))

            // Sakura Seratus Segel black marks spreading over body!
            if (f.sealTimer > 0f) {
                for (i in -1..1) {
                    drawLine(Color(0xFF1A0526), Offset(shoulder.x + i * 6f * u, shoulder.y + 4f * u), Offset(hip.x + i * 5f * u, hip.y), strokeWidth = 2.6f * u)
                }
            }
            if (f.characterId == CharacterId.SASUKE) {
                // Purple rope belt!
                drawLine(Color(0xFFA855F7), Offset(hip.x - 12f * u, hip.y - 2f * u), Offset(hip.x + 12f * u, hip.y - 2f * u), strokeWidth = 6f * u, cap = StrokeCap.Round)
            }
        } else {
            drawPart(shoulder, hip, torsoWidth * 0.8f)
        }

        // Arms positioned by Attack / SkillPhase (Windup -> Active -> Recovery!)
        val isWindup = f.skillPhase == SkillPhase.WINDUP
        val isActive = f.skillPhase == SkillPhase.ACTIVE || f.action == FighterAction.PUNCH
        val frontHand = when {
            f.action == FighterAction.ULTIMATE -> Offset(shoulder.x + dir * 32f * u, shoulder.y - 26f * u)
            isWindup -> Offset(shoulder.x - dir * 24f * u, shoulder.y + 6f * u)
            isActive -> Offset(shoulder.x + dir * 50f * u, shoulder.y + 2f * u)
            f.action == FighterAction.BLOCK -> Offset(shoulder.x + dir * 26f * u, shoulder.y + 10f * u)
            else -> Offset(shoulder.x + dir * 24f * u - stride * 0.35f, shoulder.y + 14f * u)
        }
        val backHand = when {
            f.action == FighterAction.ULTIMATE -> Offset(shoulder.x - dir * 32f * u, shoulder.y - 26f * u)
            isWindup -> Offset(shoulder.x + dir * 18f * u, shoulder.y + 2f * u)
            isActive -> Offset(shoulder.x - dir * 18f * u, shoulder.y + 14f * u)
            f.action == FighterAction.BLOCK -> Offset(shoulder.x + dir * 20f * u, shoulder.y - 4f * u)
            else -> Offset(shoulder.x - dir * 18f * u + stride * 0.35f, shoulder.y + 20f * u)
        }
        val armThick = if (f.characterId == CharacterId.MIGHT_GUY || f.characterId == CharacterId.KISAME) 9.5f * u else 7.5f * u
        drawPart(shoulder, backHand, armThick)
        drawPart(shoulder, frontHand, armThick)

        // === ALWAYS-VISIBLE CHARACTER WEAPON IN HAND ===
        drawFighterWeapon(f, frontHand, backHand, dir, u, animTime)

        // Head
        val headR = if (f.characterId == CharacterId.NARUTO) 16f * u else 15f * u
        drawCircle(rimColor, radius = headR + 2.8f * u, center = head)
        drawCircle(Color(0xFF0E091A), radius = headR, center = head)

        // Hairstyles & headgear
        when (f.characterId) {
            CharacterId.NARUTO -> {
                // Yellow spiky hair + blue ninja headband!
                val yh = Path().apply {
                    moveTo(head.x - 14f * u, head.y - 6f * u); lineTo(head.x - 19f * u, head.y - 24f * u)
                    lineTo(head.x - 6f * u, head.y - 16f * u); lineTo(head.x + 1f * u, head.y - 30f * u)
                    lineTo(head.x + 8f * u, head.y - 16f * u); lineTo(head.x + 19f * u, head.y - 24f * u)
                    lineTo(head.x + 14f * u, head.y - 6f * u); close()
                }
                drawPath(yh, Color(0xFFFFD600))
                drawPath(yh, Color(0xFFFF8C00), style = Stroke(width = 1.8f * u))
                drawRect(Color(0xFF1E3A8A), Offset(head.x - 15f * u, head.y - 10f * u), Size(30f * u, 6f * u))
                drawRect(Color(0xFFE2E8F0), Offset(head.x - 6f * u, head.y - 9.5f * u), Size(14f * u, 5f * u))
            }
            CharacterId.SASUKE -> {
                val bh = Path().apply {
                    moveTo(head.x - 16f * u, head.y - 2f * u); lineTo(head.x - 22f * u, head.y - 19f * u)
                    lineTo(head.x - 8f * u, head.y - 15f * u); lineTo(head.x + 2f * u, head.y - 29f * u)
                    lineTo(head.x + 10f * u, head.y - 15f * u); lineTo(head.x + 22f * u, head.y - 19f * u)
                    lineTo(head.x + 15f * u, head.y - 2f * u); close()
                }
                drawPath(bh, Color(0xFF0F172A))
                drawPath(bh, Color(0xFFA855F7), style = Stroke(width = 1.6f * u))
            }
            CharacterId.SAKURA -> {
                val ph = Path().apply {
                    moveTo(head.x - 16f * u, head.y + 8f * u)
                    quadraticTo(head.x - 18f * u, head.y - 22f * u, head.x, head.y - 21f * u)
                    quadraticTo(head.x + 18f * u, head.y - 22f * u, head.x + 16f * u, head.y + 8f * u)
                    lineTo(head.x + 12f * u, head.y - 8f * u)
                    lineTo(head.x - 12f * u, head.y - 8f * u)
                    close()
                }
                drawPath(ph, Color(0xFFFF6BB5))
                if (f.sealTimer > 0f || f.byakugouHits >= 3) {
                    // Glowing dark Byakugo diamond on forehead!
                    drawCircle(Color(0xFF1A0526), radius = 4f * u, center = Offset(head.x + dir * 2f * u, head.y - 9f * u))
                    drawCircle(Color(0xFF00F5D4), radius = 2f * u, center = Offset(head.x + dir * 2f * u, head.y - 9f * u))
                }
            }
            CharacterId.OBITO -> {
                // Full orange swirl mask!
                drawCircle(Color(0xFFEA580C), radius = 14f * u, center = head)
                drawCircle(Color(0xFF111827), radius = 9f * u, center = head, style = Stroke(width = 2f * u))
            }
            CharacterId.MADARA -> {
                val hairCol = if (f.juubiModeTimer > 0f) Color(0xFFF8FAFC) else Color(0xFF09090B)
                drawPath(Path().apply { moveTo(head.x - 18f * u, head.y + 12f * u); lineTo(head.x - dir * 28f * u, head.y - 10f * u); lineTo(head.x, head.y - 24f * u); lineTo(head.x + dir * 14f * u, head.y - 14f * u); close() }, hairCol)
            }
            CharacterId.KAKASHI -> {
                drawPath(Path().apply { moveTo(head.x - 12f * u, head.y - 8f * u); lineTo(head.x - dir * 10f * u, head.y - 26f * u); lineTo(head.x + dir * 14f * u, head.y - 20f * u); lineTo(head.x + 12f * u, head.y - 6f * u); close() }, Color(0xFFE2E8F0))
                drawRect(Color(0xFF1E293B), Offset(head.x - 12f * u, head.y + 2f * u), Size(24f * u, 10f * u))
            }
            CharacterId.HASHIRAMA -> {
                drawRect(Color(0xFF09090B), Offset(head.x - 14f * u, head.y - 6f * u), Size(5f * u, 28f * u))
                drawRect(Color(0xFF991B1B), Offset(head.x - 13f * u, head.y - 12f * u), Size(26f * u, 5f * u))
            }
            else -> {
                // Default shinobi headband for the 28 hero slots
                drawRect(Color(0xFF1E3A8A), Offset(head.x - 14f * u, head.y - 10f * u), Size(28f * u, 5f * u))
                drawRect(Color(0xFFCBD5E1), Offset(head.x - 6f * u, head.y - 9.5f * u), Size(12f * u, 4f * u))
            }
        }

        // Glowing anime eye facing opponent
        val ex = head.x + dir * 5f * u
        val ey = head.y - 1f * u
        drawPath(Path().apply { moveTo(ex - dir * 2f * u, ey - 4.5f * u); lineTo(ex + dir * 8.5f * u, ey + 1f * u); lineTo(ex - dir * 1f * u, ey + 3.5f * u); close() }, f.eyeColor)
    }
}

private fun DrawScope.drawFighterWeapon(
    f: FighterState,
    frontHand: Offset,
    backHand: Offset,
    dir: Float,
    u: Float,
    animTime: Float
) {
    val c = f.auraColor
    when (f.characterId) {
        CharacterId.NARUTO -> {
            // Spinning Chakra Rasengan glow in hand during skill/attack!
            if (f.skillPhase != SkillPhase.NONE || f.action == FighterAction.PUNCH) {
                drawCircle(Color(0xFF38BDF8).copy(alpha = 0.85f), radius = 14f * u, center = frontHand)
                drawCircle(Color.White, radius = 6.5f * u, center = frontHand)
            }
        }
        CharacterId.SASUKE -> {
            // Glowing Purple/Blue Katana Blade ALWAYS visible!
            val tip = Offset(frontHand.x + dir * 56f * u, frontHand.y - 18f * u)
            drawLine(c, frontHand, tip, strokeWidth = 6.5f * u, cap = StrokeCap.Round)
            drawLine(Color.White, frontHand, tip, strokeWidth = 2.4f * u, cap = StrokeCap.Round)
            // Hilt guard
            drawLine(Color(0xFF1E293B), frontHand - Offset(0f, 7f * u), frontHand + Offset(0f, 7f * u), strokeWidth = 4f * u)
        }
        CharacterId.SAKURA -> {
            // Iconic RED COMBAT GLOVES clearly visible!
            for (h in listOf(frontHand, backHand)) {
                drawCircle(Color(0xFFDC2626), radius = 9.5f * u, center = h)
                drawCircle(Color(0xFFFF8A8A), radius = 4f * u, center = h + Offset(0f, -2f * u))
            }
        }

        CharacterId.MADARA -> {
            // Large Gunbai war fan or Rikudo black staff in Juubi mode!
            if (f.juubiModeTimer > 0f) {
                drawLine(Color(0xFF09090B), Offset(frontHand.x - dir * 16f * u, frontHand.y + 26f * u), Offset(frontHand.x + dir * 24f * u, frontHand.y - 30f * u), strokeWidth = 4.5f * u)
            } else {
                drawOval(Color(0xFFF8FAFC), Offset(frontHand.x + dir * 4f * u - 12f * u, frontHand.y - 26f * u), Size(24f * u, 30f * u))
                drawOval(Color(0xFFB91C1C), Offset(frontHand.x + dir * 4f * u - 12f * u, frontHand.y - 26f * u), Size(24f * u, 30f * u), style = Stroke(width = 2.5f * u))
            }
        }
        CharacterId.KAKASHI -> {
            // Blue crackling Raikiri orb on hand!
            drawCircle(Color(0xFF38BDF8).copy(alpha = 0.72f), radius = 10f * u, center = frontHand)
            drawCircle(Color.White, radius = 5f * u, center = frontHand)
        }
        else -> Unit
    }
}

// === Boss Phase 2 Minion: White Zetsu clone ===
fun DrawScope.drawMinionKecoa(
    m: MinionEntity,
    scaleX: Float,
    groundY: Float,
    scaleY: Float,
    ox: Float,
    oy: Float
) {
    val cx = m.x * scaleX + ox
    val feetY = groundY - m.y * scaleY + oy
    val u = 0.72f * scaleY.coerceIn(0.65f, 1.35f)
    val body = if (m.hitFlashTimer > 0f) Color.White else Color(0xFFE2E8F0)
    drawOval(Color.Black.copy(alpha = 0.4f), Offset(cx - 14f * u, groundY - 4f + oy), Size(28f * u, 8f))
    drawRoundRect(body, Offset(cx - 10f * u, feetY - 38f * u), Size(20f * u, 28f * u), CornerRadius(6f * u, 6f * u))
    drawCircle(body, radius = 10f * u, center = Offset(cx, feetY - 46f * u))
    drawCircle(Color(0xFF4ADE80), radius = 11.5f * u, center = Offset(cx, feetY - 46f * u), style = Stroke(width = 2.4f * u))
    drawCircle(Color(0xFFFDE047), radius = 2.2f * u, center = Offset(cx + m.facing * 4f * u, feetY - 46f * u))
}
