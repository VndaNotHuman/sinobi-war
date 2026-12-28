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
import com.example.game.ArenaProjectile
import com.example.game.CloneEntity
import com.example.game.FighterState
import com.example.game.ProjectileKind
import com.example.ui.theme.GoldCoin
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Anime-accurate global VFX overlays for the 28 Shippuden/Boruto heroes:
 * - Itachi Tsukuyomi: red-black sky + huge crimson moon + bound grid lines
 * - Kaguya Lava (amber magma tint) & Ice (frozen cyan sky tint) dimensions
 * - Pain Chibaku Tensei rocky gravity sphere
 * - Sarada Ohirume black gravity orbs
 */
fun DrawScope.drawS28GlobalEffects(
    fighters: List<FighterState>,
    scaleX: Float,
    groundY: Float,
    scaleY: Float,
    w: Float,
    h: Float,
    animTime: Float
) {
    // 1. Kaguya Dimension tint (Lava / Ice)
    val kaguyaLava = fighters.any { !it.isDead && it.s28ModeKind == "KAGUYA_LAVA" && it.s28ModeTimer > 0f }
    val kaguyaIce = fighters.any { !it.isDead && it.s28ModeKind == "KAGUYA_ICE" && it.s28ModeTimer > 0f }
    if (kaguyaLava) {
        drawRect(Brush.verticalGradient(listOf(Color(0xFF7C2D12).copy(alpha = 0.36f), Color(0xFFEA580C).copy(alpha = 0.42f))), size = Size(w, h))
        drawRect(Color(0xFFF97316).copy(alpha = 0.38f), Offset(0f, groundY - 4f), Size(w, h - groundY + 4f))
    } else if (kaguyaIce) {
        drawRect(Brush.verticalGradient(listOf(Color(0xFF0C4A6E).copy(alpha = 0.34f), Color(0xFF7DD3FC).copy(alpha = 0.30f))), size = Size(w, h))
    }

    // 2. Itachi Tsukuyomi: red-black inverted world + giant crimson moon!
    val tsukuyomiActive = fighters.any { !it.isDead && it.s28TsukuyomiTimer > 0f }
    if (tsukuyomiActive) {
        drawRect(Color(0xFF0A0003).copy(alpha = 0.56f), size = Size(w, h))
        val mx = w * 0.5f; val my = h * 0.25f; val mr = h * 0.22f
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFF1A1A), Color(0xFF7F1D1D), Color.Transparent), center = Offset(mx, my), radius = mr * 1.45f), radius = mr * 1.45f, center = Offset(mx, my))
        drawCircle(Color(0xFFDC2626), radius = mr, center = Offset(mx, my))
        drawCircle(Color(0xFF09090B), radius = mr, center = Offset(mx, my), style = Stroke(width = 5f))
        // Tsukuyomi perspective red grid lines
        for (i in 0..8) {
            val gx = w * (i / 8f)
            drawLine(Color(0xFFEF4444).copy(alpha = 0.28f), Offset(mx, groundY * 0.48f), Offset(gx, groundY), strokeWidth = 2f)
        }
    }

    // 3. Pain Chibaku Tensei gravity planetoid!
    val chibakuCaster = fighters.firstOrNull { !it.isDead && it.s28ChibakuVfxTimer > 0f }
    if (chibakuCaster != null) {
        val bx = w * 0.5f; val by = h * 0.28f; val r = h * 0.14f * (1f + sin(animTime * 8f) * 0.05f)
        drawCircle(Color.Black.copy(alpha = 0.65f), radius = r * 0.48f, center = Offset(bx, by))
        drawCircle(Color(0xFF57534E), radius = r, center = Offset(bx, by))
        drawCircle(Color(0xFFC084FC), radius = r * 1.08f, center = Offset(bx, by), style = Stroke(width = 5f))
        for (i in 0..10) {
            val a = animTime * 2.5f + i * (2f * PI.toFloat() / 11f)
            drawCircle(Color(0xFF78716C), radius = 12f + (i % 3) * 5f, center = Offset(bx + cos(a) * r * 1.25f, by + sin(a) * r * 1.05f))
        }
    }

    // 4. Sarada Ohirume floating black gravity spheres!
    val ohirumeCaster = fighters.firstOrNull { !it.isDead && it.s28OhirumeVfxTimer > 0f }
    if (ohirumeCaster != null) {
        val baseX = ohirumeCaster.x * scaleX
        for (i in -1..1) {
            val ox = baseX + i * 110f * scaleX
            val oy = groundY - (140f + sin(animTime * 5f + i) * 20f) * scaleY
            drawCircle(Brush.radialGradient(listOf(Color.Black, Color(0xFFDC2626).copy(alpha = 0.7f), Color.Transparent), center = Offset(ox, oy), radius = 58f * scaleY), radius = 58f * scaleY, center = Offset(ox, oy))
            drawCircle(Color.Black, radius = 24f * scaleY, center = Offset(ox, oy))
            drawCircle(Color(0xFFFF2E63), radius = 24f * scaleY, center = Offset(ox, oy), style = Stroke(width = 3.5f))
        }
    }
}

/**
 * Draws canon per-fighter active VFX:
 * - Itachi fiery translucent RED Susanoo w/ Totsuka sword & Yata mirror + Yasaka 3 connected beads
 * - Shisui EMERALD Susanoo
 * - Kisame Water Dome, Gaara Sand Ball dome, Konan white paper wings, Hidan Jashin ritual circle
 * - Might Guy Night Guy crimson dragon, Amaterasu black flames, Hiraishin kunai mark, Kibaku Fuda, Shadow Bind
 */
fun DrawScope.drawS28FighterVfx(
    f: FighterState,
    cx: Float,
    footY: Float,
    scaleY: Float,
    animTime: Float
) {
    val u = 1.32f * scaleY.coerceIn(0.68f, 1.38f)
    val dir = f.facing.toFloat()

    // Itachi Giant Fiery Translucent RED Susanoo w/ Totsuka Sword & Yata Mirror!
    if (f.s28SusanooRedTimer > 0f) {
        val sx = cx - dir * 12f * u
        val sy = footY - 82f * u
        val pulse = 1f + sin(animTime * 8f) * 0.05f
        // Giant glowing fiery aura
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFF2E63).copy(alpha = 0.44f), Color(0xFFDC2626).copy(alpha = 0.22f), Color.Transparent), center = Offset(sx, sy), radius = 115f * u * pulse), radius = 115f * u * pulse, center = Offset(sx, sy))
        // Translucent samurai ribcage & torso
        val body = Path().apply {
            moveTo(sx - 44f * u, footY - 6f * u)
            lineTo(sx - 56f * u, sy - 20f * u)
            lineTo(sx - 26f * u, sy - 62f * u)
            lineTo(sx, sy - 74f * u)
            lineTo(sx + 26f * u, sy - 62f * u)
            lineTo(sx + 56f * u, sy - 20f * u)
            lineTo(sx + 44f * u, footY - 6f * u)
            close()
        }
        drawPath(body, Color(0xFFDC2626).copy(alpha = 0.34f))
        drawPath(body, Color(0xFFFF5555).copy(alpha = 0.90f), style = Stroke(width = 4.5f * u, join = StrokeJoin.Round))
        // Susanoo horned fiery eyes
        drawCircle(Color(0xFFFDE047), radius = 5f * u, center = Offset(sx + dir * 12f * u, sy - 42f * u))
        // Totsuka Flaming Spirit Sword (held in front hand!)
        val swordBase = Offset(sx + dir * 38f * u, sy - 10f * u)
        val swordTip = Offset(sx + dir * 110f * u, sy - 62f * u)
        drawLine(Color(0xFFFF6D00).copy(alpha = 0.72f), swordBase, swordTip, strokeWidth = 14f * u, cap = StrokeCap.Round)
        drawLine(Color(0xFFFDE047), swordBase, swordTip, strokeWidth = 5f * u, cap = StrokeCap.Round)
        // Yata Octagonal Mirror Shield (held on other side!)
        val shieldC = Offset(sx - dir * 56f * u, sy - 6f * u)
        drawOval(Color(0xFFEF4444).copy(alpha = 0.50f), Offset(shieldC.x - 16f * u, shieldC.y - 28f * u), Size(32f * u, 56f * u))
        drawOval(Color(0xFFFCA5A5), Offset(shieldC.x - 16f * u, shieldC.y - 28f * u), Size(32f * u, 56f * u), style = Stroke(width = 3.5f * u))
    }

    // Itachi Yasaka Magatama: 3 connected glowing red beads halo!
    if (f.s28YasakaVfxTimer > 0f) {
        val hy = footY - 96f * u
        val hx = cx + dir * 48f * u
        drawCircle(Color(0xFFFF2E63), radius = 26f * u, center = Offset(hx, hy), style = Stroke(width = 3f * u))
        for (i in 0..2) {
            val a = animTime * 10f + i * (2f * PI.toFloat() / 3f)
            val bx = hx + cos(a) * 26f * u
            val by = hy + sin(a) * 26f * u
            drawCircle(Color(0xFFFF2E63), radius = 10f * u, center = Offset(bx, by))
            drawCircle(Color.White, radius = 4.5f * u, center = Offset(bx, by))
        }
    }

    // Shisui EMERALD GREEN Susanoo!
    if (f.s28SusanooGreenTimer > 0f) {
        val sx = cx - dir * 10f * u
        val sy = footY - 78f * u
        drawCircle(Brush.radialGradient(listOf(Color(0xFF4ADE80).copy(alpha = 0.42f), Color.Transparent), center = Offset(sx, sy), radius = 108f * u), radius = 108f * u, center = Offset(sx, sy))
        val body = Path().apply {
            moveTo(sx - 40f * u, footY - 8f * u)
            lineTo(sx - 50f * u, sy - 22f * u)
            lineTo(sx, sy - 68f * u)
            lineTo(sx + 50f * u, sy - 22f * u)
            lineTo(sx + 40f * u, footY - 8f * u)
            close()
        }
        drawPath(body, Color(0xFF16A34A).copy(alpha = 0.34f))
        drawPath(body, Color(0xFF86EFAC), style = Stroke(width = 4f * u))
        // Green drill lance
        drawLine(Color(0xFF86EFAC), Offset(sx + dir * 32f * u, sy - 6f * u), Offset(sx + dir * 104f * u, sy - 10f * u), strokeWidth = 10f * u, cap = StrokeCap.Round)
    }

    // Kisame Water Dome!
    if (f.s28DomeTimer > 0f) {
        drawCircle(Brush.radialGradient(listOf(Color(0xFF38BDF8).copy(alpha = 0.24f), Color(0xFF0284C7).copy(alpha = 0.42f)), center = Offset(cx, footY - 56f * u), radius = 135f * u), radius = 135f * u, center = Offset(cx, footY - 56f * u))
        drawCircle(Color(0xFF7DD3FC).copy(alpha = 0.78f), radius = 135f * u, center = Offset(cx, footY - 56f * u), style = Stroke(width = 4f * u))
    }

    // Gaara Bola Pasir dome!
    if (f.s28ModeKind == "GAARA_BALL" && f.s28ModeTimer > 0f) {
        drawCircle(Color(0xFFD6A86E).copy(alpha = 0.88f), radius = 58f * u, center = Offset(cx, footY - 46f * u))
        drawCircle(Color(0xFF78350F), radius = 58f * u, center = Offset(cx, footY - 46f * u), style = Stroke(width = 4.5f * u))
    }

    // Konan crisp white origami paper wings!
    if (f.s28FlyTimer > 0f) {
        val wy = footY - 76f * u
        val flap = sin(animTime * 10f) * 14f * u
        val leftW = Path().apply { moveTo(cx, wy); lineTo(cx - 72f * u, wy - 42f * u + flap); lineTo(cx - 58f * u, wy + 18f * u); close() }
        val rightW = Path().apply { moveTo(cx, wy); lineTo(cx + 72f * u, wy - 42f * u + flap); lineTo(cx + 58f * u, wy + 18f * u); close() }
        drawPath(leftW, Color.White.copy(alpha = 0.92f))
        drawPath(rightW, Color.White.copy(alpha = 0.92f))
        drawPath(leftW, Color(0xFF93C5FD), style = Stroke(width = 2.4f * u))
        drawPath(rightW, Color(0xFF93C5FD), style = Stroke(width = 2.4f * u))
    }

    // Hidan Jashin crimson blood ritual circle beneath feet!
    if (f.s28RitualMarkTimer > 0f) {
        drawOval(Color(0xFFDC2626).copy(alpha = 0.85f), Offset(cx - 46f * u, footY - 10f * u), Size(92f * u, 20f * u), style = Stroke(width = 4f * u))
        drawLine(Color(0xFFDC2626), Offset(cx - 32f * u, footY - 6f * u), Offset(cx + 32f * u, footY + 6f * u), strokeWidth = 2.8f * u)
        drawLine(Color(0xFFDC2626), Offset(cx + 32f * u, footY - 6f * u), Offset(cx - 32f * u, footY + 6f * u), strokeWidth = 2.8f * u)
    }

    // Might Guy 8th Gate Night Guy crimson dragon!
    if (f.s28GuyDragonVfxTimer > 0f) {
        val dragon = Path().apply {
            moveTo(cx - dir * 30f * u, footY - 56f * u)
            quadraticTo(cx + dir * 40f * u, footY - 110f * u, cx + dir * 135f * u, footY - 54f * u)
            quadraticTo(cx + dir * 60f * u, footY - 18f * u, cx - dir * 30f * u, footY - 56f * u)
            close()
        }
        drawPath(dragon, Color(0xFFDC2626).copy(alpha = 0.65f))
        drawPath(dragon, Color(0xFFFDE047), style = Stroke(width = 4f * u))
    }

    // Mode aura rings (Jiraiya Sage, Tsunade Byakugou, Boruto/Kawaki Karma, Himawari Kurama, Bee Hachibi, Mitsuki Sage)
    if (f.s28ModeTimer > 0f && f.s28ModeKind.isNotEmpty() && f.s28ModeKind != "GAARA_BALL" && f.s28ModeKind != "GUY_EXHAUST") {
        val mCol = when (f.s28ModeKind) {
            "JIRAIYA_SAGE", "HIMAWARI_KURAMA" -> Color(0xFFF97316)
            "TSUNADE_BYAKUGOU" -> Color(0xFFA855F7)
            "BORUTO_KARMA" -> Color(0xFF38BDF8)
            "KAWAKI_KARMA" -> Color(0xFFEF4444)
            "MITSUKI_SAGE" -> Color(0xFF2DD4BF)
            "BEE_HACHIBI" -> Color(0xFFDC2626)
            "LEE_WEIGHTS" -> Color(0xFF4ADE80)
            else -> f.auraColor
        }
        drawCircle(mCol.copy(alpha = 0.25f), radius = 64f * u, center = Offset(cx, footY - 52f * u))
        drawCircle(mCol.copy(alpha = 0.85f), radius = 60f * u, center = Offset(cx, footY - 52f * u), style = Stroke(width = 3.5f * u))
    }

    // Shikamaru Shadow Bind black tendrils on ground!
    if (f.s28ShadowBindTimer > 0f) {
        drawOval(Color(0xFF09090B).copy(alpha = 0.85f), Offset(cx - 38f * u, footY - 8f * u), Size(76f * u, 18f * u))
        for (i in -1..1) {
            drawLine(Color(0xFF09090B), Offset(cx + i * 16f * u, footY), Offset(cx + i * 10f * u, footY - 46f * u), strokeWidth = 5f * u, cap = StrokeCap.Round)
        }
    }

    // Hiraishin yellow kunai mark above marked enemy
    if (f.s28HiraishinMarkTimer > 0f) {
        val my = footY - 118f * u
        drawLine(Color(0xFFFACC15), Offset(cx, my - 10f * u), Offset(cx, my + 8f * u), strokeWidth = 4f * u, cap = StrokeCap.Round)
        drawLine(Color(0xFFFACC15), Offset(cx - 8f * u, my - 2f * u), Offset(cx + 8f * u, my - 2f * u), strokeWidth = 3f * u)
    }

    // Kibaku Fuda explosive tag blinking red on enemy!
    if (f.s28KibakuTimer > 0f) {
        val blink = if (((animTime * 14f).toInt() % 2) == 0) Color(0xFFEF4444) else Color(0xFFFDE047)
        drawRect(Color(0xFFF8FAFC), Offset(cx - 9f * u, footY - 62f * u), Size(18f * u, 26f * u))
        drawRect(blink, Offset(cx - 9f * u, footY - 62f * u), Size(18f * u, 26f * u), style = Stroke(width = 3f * u))
    }

    // Itachi / Sasuke Amaterasu thick black flames directly on body!
    if (f.amaterasuBurn && f.burnTimer > 0f) {
        for (i in -1..1) {
            val fx = cx + i * 14f * u
            val fy = footY - (34f + (i + 1) * 16f) * u + sin(animTime * 20f + i) * 5f
            val flame = Path().apply {
                moveTo(fx - 9f * u, fy + 8f * u)
                lineTo(fx, fy - 18f * u)
                lineTo(fx + 9f * u, fy + 8f * u)
                close()
            }
            drawPath(flame, Color(0xFF050507))
            drawPath(flame, Color(0xFFDC2626).copy(alpha = 0.72f), style = Stroke(width = 2f * u))
        }
    }
}

/**
 * Custom visuals for all 16 Shippuden/Boruto ProjectileKind entries.
 */
fun DrawScope.drawS28Projectile(
    pr: ArenaProjectile,
    cx: Float,
    cy: Float,
    r: Float,
    dir: Float,
    animTime: Float
): Boolean {
    when (pr.kind) {
        ProjectileKind.SUIDANHA_WATER -> {
            drawLine(Color(0xFF0284C7), Offset(cx - dir * r * 2.4f, cy), Offset(cx + dir * r * 1.6f, cy), strokeWidth = r * 0.9f, cap = StrokeCap.Round)
            drawLine(Color(0xFFE0F2FE), Offset(cx - dir * r * 1.8f, cy), Offset(cx + dir * r * 1.4f, cy), strokeWidth = r * 0.35f, cap = StrokeCap.Round)
        }
        ProjectileKind.HIRAISHIN_KUNAI -> {
            drawLine(Color(0xFFE2E8F0), Offset(cx - dir * r * 1.5f, cy), Offset(cx + dir * r * 1.5f, cy), strokeWidth = 6f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFACC15), Offset(cx - dir * r * 1.2f, cy - 6f), Offset(cx - dir * r * 1.2f, cy + 6f), strokeWidth = 4f)
        }
        ProjectileKind.EXPLOSIVE_TAG -> {
            drawRect(Color(0xFFF8FAFC), Offset(cx - r * 0.6f, cy - r * 0.9f), Size(r * 1.2f, r * 1.8f))
            drawRect(Color(0xFFEF4444), Offset(cx - r * 0.6f, cy - r * 0.9f), Size(r * 1.2f, r * 1.8f), style = Stroke(width = 3f))
        }
        ProjectileKind.PAPER_SHURIKEN -> {
            rotate(degrees = animTime * 900f, pivot = Offset(cx, cy)) {
                drawRect(Color.White, Offset(cx - r, cy - r), Size(r * 2f, r * 2f), style = Stroke(width = 4f))
                drawCircle(Color(0xFF38BDF8), radius = r * 0.4f, center = Offset(cx, cy))
            }
        }
        ProjectileKind.WATER_SHARK -> {
            val shark = Path().apply {
                moveTo(cx + dir * r * 1.8f, cy)
                lineTo(cx - dir * r * 0.4f, cy - r * 1.1f)
                lineTo(cx - dir * r * 1.6f, cy - r * 0.3f)
                lineTo(cx - dir * r * 1.2f, cy + r * 0.7f)
                close()
            }
            drawPath(shark, Color(0xFF0284C7))
            drawPath(shark, Color(0xFFBAE6FD), style = Stroke(width = 3f))
        }
        ProjectileKind.CLAY_BIRD -> {
            val bird = Path().apply {
                moveTo(cx + dir * r * 1.6f, cy)
                lineTo(cx - dir * r * 0.8f, cy - r * 1.2f)
                lineTo(cx - dir * r * 0.4f, cy)
                lineTo(cx - dir * r * 0.8f, cy + r * 1.2f)
                close()
            }
            drawPath(bird, Color(0xFFF8FAFC))
            drawPath(bird, Color(0xFFFACC15), style = Stroke(width = 2.6f))
        }
        ProjectileKind.CLAY_SPIDER -> {
            drawCircle(Color(0xFFF8FAFC), radius = r * 0.7f, center = Offset(cx, cy))
            for (i in -2..2) {
                drawLine(Color(0xFFE2E8F0), Offset(cx, cy), Offset(cx + i * r * 0.55f, cy + r * 0.9f), strokeWidth = 3f)
            }
        }
        ProjectileKind.ASH_BONE -> {
            drawLine(Color(0xFFE2E8F0), Offset(cx - dir * r * 1.6f, cy), Offset(cx + dir * r * 1.6f, cy), strokeWidth = 7f, cap = StrokeCap.Round)
            drawCircle(Color(0xFF64748B), radius = r * 0.35f, center = Offset(cx - dir * r * 1.4f, cy))
        }
        ProjectileKind.YASAKA_MAGATAMA -> {
            // Iconic glowing red Yasaka beads!
            drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFFF2E63), Color.Transparent), center = Offset(cx, cy), radius = r * 1.9f), radius = r * 1.9f, center = Offset(cx, cy))
            drawCircle(Color(0xFFFF2E63), radius = r * 0.95f, center = Offset(cx, cy))
            drawCircle(Color.White, radius = r * 0.42f, center = Offset(cx, cy))
        }
        ProjectileKind.UZUHIKO_ORB -> {
            drawCircle(Color(0xFF0EA5E9).copy(alpha = 0.55f), radius = r * 1.7f, center = Offset(cx, cy))
            rotate(degrees = animTime * 720f, pivot = Offset(cx, cy)) {
                drawArc(Color.White, 0f, 240f, false, Offset(cx - r, cy - r), Size(r * 2f, r * 2f), style = Stroke(width = 4.5f, cap = StrokeCap.Round))
            }
        }
        ProjectileKind.VANISHING_RASENGAN -> {
            drawCircle(Color(0xFF93C5FD).copy(alpha = 0.38f), radius = r * 1.4f, center = Offset(cx, cy))
            drawCircle(Color.White.copy(alpha = 0.6f), radius = r * 0.65f, center = Offset(cx, cy), style = Stroke(width = 2.5f))
        }
        ProjectileKind.DAIKOKUTEN_CUBE -> {
            drawRoundRect(Color(0xFF09090B), Offset(cx - r, cy - r), Size(r * 2f, r * 2f), CornerRadius(4f))
            drawRoundRect(Color(0xFFEF4444), Offset(cx - r, cy - r), Size(r * 2f, r * 2f), CornerRadius(4f), style = Stroke(width = 3.5f))
        }
        ProjectileKind.BLACK_ROD -> {
            drawLine(Color(0xFF09090B), Offset(cx - dir * r * 2.2f, cy), Offset(cx + dir * r * 2.2f, cy), strokeWidth = 6.5f, cap = StrokeCap.Round)
            drawLine(Color(0xFFEF4444), Offset(cx - dir * r, cy), Offset(cx + dir * r, cy), strokeWidth = 2.2f)
        }
        ProjectileKind.INK_BLAST -> {
            drawCircle(Color(0xFF0F172A), radius = r * 1.15f, center = Offset(cx, cy))
            drawCircle(Color(0xFF94A3B8), radius = r * 1.15f, center = Offset(cx, cy), style = Stroke(width = 3f))
        }
        ProjectileKind.WIND_FAN_WAVE -> {
            for (i in -1..1) {
                drawArc(Color(0xFF4ADE80), if (dir > 0) -60f else 120f, 120f, false, Offset(cx - r * 1.5f + i * 8f, cy - r * 1.4f), Size(r * 3f, r * 2.8f), style = Stroke(width = 6f, cap = StrokeCap.Round))
            }
        }
        ProjectileKind.FIRE_SHURIKEN -> {
            rotate(degrees = animTime * 960f, pivot = Offset(cx, cy)) {
                drawCircle(Color(0xFFFB923C), radius = r, center = Offset(cx, cy))
                drawCircle(GoldCoin, radius = r * 0.55f, center = Offset(cx, cy))
            }
        }
        else -> return false
    }
    return true
}

/**
 * Custom 2D summon artwork for the 7 new Shippuden/Boruto summons!
 */
fun DrawScope.drawS28Summon(
    clone: CloneEntity,
    cx: Float,
    feetY: Float,
    scaleY: Float,
    animTime: Float
): Boolean {
    val u = scaleY.coerceIn(0.68f, 1.35f)
    val dir = clone.facing.toFloat()
    when (clone.kind) {
        "GAMATSU_TOAD" -> {
            // Giant red-orange toad Gamabunta/Katak
            drawOval(Color(0xFFEA580C), Offset(cx - 34f * u, feetY - 52f * u), Size(68f * u, 50f * u))
            drawOval(Color(0xFF1E3A8A), Offset(cx - 26f * u, feetY - 30f * u), Size(52f * u, 24f * u))
            drawCircle(Color(0xFFFDE047), radius = 5.5f * u, center = Offset(cx + dir * 16f * u, feetY - 40f * u))
        }
        "KATSUYU_SLUG" -> {
            drawOval(Color(0xFFE0F2FE), Offset(cx - 32f * u, feetY - 38f * u), Size(64f * u, 36f * u))
            drawOval(Color(0xFF38BDF8), Offset(cx - 18f * u, feetY - 30f * u), Size(22f * u, 16f * u))
            drawLine(Color(0xFF38BDF8), Offset(cx + dir * 24f * u, feetY - 30f * u), Offset(cx + dir * 32f * u, feetY - 48f * u), strokeWidth = 3f * u)
        }
        "MANDA_SNAKE" -> {
            val wave = sin(animTime * 8f) * 8f * u
            val snake = Path().apply {
                moveTo(cx - dir * 36f * u, feetY - 6f * u)
                quadraticTo(cx, feetY - 62f * u + wave, cx + dir * 36f * u, feetY - 42f * u)
            }
            drawPath(snake, Color(0xFF6B21A8), style = Stroke(width = 18f * u, cap = StrokeCap.Round))
            drawCircle(GoldCoin, radius = 4f * u, center = Offset(cx + dir * 36f * u, feetY - 44f * u))
        }
        "RINNEGAN_DOG" -> {
            drawRoundRect(Color(0xFF475569), Offset(cx - 28f * u, feetY - 38f * u), Size(56f * u, 26f * u), CornerRadius(8f * u))
            drawCircle(Color(0xFF64748B), radius = 14f * u, center = Offset(cx + dir * 22f * u, feetY - 42f * u))
            drawCircle(Color(0xFFC084FC), radius = 3.5f * u, center = Offset(cx + dir * 26f * u, feetY - 44f * u))
        }
        "CLAY_DRAGON" -> {
            val flap = sin(animTime * 9f) * 12f * u
            drawOval(Color(0xFFF8FAFC), Offset(cx - 32f * u, feetY - 24f * u), Size(64f * u, 24f * u))
            drawLine(Color(0xFFF1F5F9), Offset(cx, feetY - 18f * u), Offset(cx - dir * 28f * u, feetY - 46f * u + flap), strokeWidth = 10f * u, cap = StrokeCap.Round)
            drawCircle(Color(0xFFFACC15), radius = 3.5f * u, center = Offset(cx + dir * 22f * u, feetY - 18f * u))
        }
        "SASORI_PUPPET" -> {
            drawRoundRect(Color(0xFF78350F), Offset(cx - 14f * u, feetY - 56f * u), Size(28f * u, 38f * u), CornerRadius(5f * u))
            drawCircle(Color(0xFFDC2626), radius = 12f * u, center = Offset(cx, feetY - 68f * u))
            drawLine(Color(0xFF7DD3FC).copy(alpha = 0.7f), Offset(cx, feetY - 120f * u), Offset(cx, feetY - 56f * u), strokeWidth = 2f)
        }
        "MITSUKI_SNAKE" -> {
            val wave = sin(animTime * 11f) * 6f * u
            val snake = Path().apply {
                moveTo(cx - dir * 26f * u, feetY - 10f * u)
                quadraticTo(cx, feetY - 46f * u + wave, cx + dir * 28f * u, feetY - 28f * u)
            }
            drawPath(snake, Color(0xFF5EEAD4), style = Stroke(width = 12f * u, cap = StrokeCap.Round))
            drawCircle(GoldCoin, radius = 3f * u, center = Offset(cx + dir * 28f * u, feetY - 30f * u))
        }
        else -> return false
    }
    return true
}
