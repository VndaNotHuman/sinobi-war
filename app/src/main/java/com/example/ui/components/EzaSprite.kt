package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.game.FighterAction
import com.example.game.FighterState
import kotlin.math.roundToInt

private const val CELL = 96
private const val FRAMES = 8

private object EzaSheets {
    private val cache = HashMap<String, ImageBitmap?>()

    fun get(name: String): ImageBitmap? = cache.getOrPut(name) {
        EzaSheets::class.java.classLoader?.getResourceAsStream("sprites/$name.png")
            ?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
    }
}

/** Menggambar Eza dari sprite sheet. Mengembalikan false kalau gambarnya gagal dimuat. */
fun DrawScope.drawEzaSprite(cx: Float, feetY: Float, u: Float, f: FighterState, animTime: Float): Boolean {
    val name = when (f.action) {
        FighterAction.WALK, FighterAction.DASH -> "run"
        FighterAction.JUMP -> "jump"
        FighterAction.CROUCH, FighterAction.BLOCK -> "crouch"
        FighterAction.PUNCH, FighterAction.SKILL, FighterAction.ULTIMATE -> "jab_combo"
        FighterAction.KICK -> "ftilt"
        FighterAction.HIT, FighterAction.STUN, FighterAction.FALL -> "hitstun"
        FighterAction.IDLE -> if (f.isCrouching || f.isKneeling) "crouch" else "idle"
    }
    val sheet = EzaSheets.get(name) ?: return false

    val frame = if (f.actionDuration > 0f) {
        (f.actionTimer / f.actionDuration * FRAMES).toInt().coerceIn(0, FRAMES - 1)
    } else {
        (animTime * 10f).toInt() % FRAMES
    }

    // Tinggi berdiri sprite 50 px, disamakan dengan tinggi karakter lama (sekitar 97u).
    val px = 1.95f * u
    val size = (CELL * px).roundToInt()
    val tint = if (f.hitFlashTimer > 0f) Color.White else Color(0xFFB388FF)

    scale(scaleX = f.facing.toFloat(), scaleY = 1f, pivot = Offset(cx, feetY)) {
        drawImage(
            image = sheet,
            srcOffset = IntOffset(frame * CELL, 0),
            srcSize = IntSize(CELL, CELL),
            dstOffset = IntOffset((cx - 48 * px).roundToInt(), (feetY - 84 * px).roundToInt()),
            dstSize = IntSize(size, size),
            colorFilter = ColorFilter.tint(tint, BlendMode.Modulate),
            filterQuality = FilterQuality.None,
        )
    }
    return true
}
