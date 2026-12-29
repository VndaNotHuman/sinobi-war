package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.GoldCoin
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Complete combat logic, passives, summons, timers, and ultimates for the 28 Shippuden/Boruto heroes:
 * 8 Tobirama, 9 Minato, 10 Jiraiya, 11 Tsunade, 12 Orochimaru, 13 Itachi, 14 Pain, 15 Konan,
 * 16 Kisame, 17 Deidara, 18 Hidan, 19 Kakuzu, 20 Sasori, 21 Gaara, 22 Rock Lee, 23 Neji,
 * 24 Hinata, 25 Shikamaru, 26 Might Guy, 27 Kaguya, 28 Boruto TBV, 29 Sarada, 30 Mitsuki,
 * 31 Kawaki, 32 Himawari, 33 Shisui, 34 Killer Bee, 35 Temari.
 */
object Shippuden28Kit {

    const val WORLD_MIN_X = 76f
    const val WORLD_MAX_X = 924f

    val HERO_SET: Set<CharacterId> = setOf(
        CharacterId.TOBIRAMA, CharacterId.MINATO, CharacterId.JIRAIYA, CharacterId.TSUNADE,
        CharacterId.OROCHIMARU, CharacterId.ITACHI, CharacterId.PAIN, CharacterId.KONAN,
        CharacterId.KISAME, CharacterId.DEIDARA, CharacterId.HIDAN, CharacterId.KAKUZU,
        CharacterId.SASORI, CharacterId.GAARA, CharacterId.ROCK_LEE, CharacterId.NEJI,
        CharacterId.HINATA, CharacterId.SHIKAMARU, CharacterId.MIGHT_GUY, CharacterId.KAGUYA,
        CharacterId.BORUTO, CharacterId.SARADA, CharacterId.MITSUKI, CharacterId.KAWAKI,
        CharacterId.HIMAWARI, CharacterId.SHISUI, CharacterId.KILLER_BEE, CharacterId.TEMARI,
        CharacterId.EZA
    )

    val S28_SUMMON_KINDS: Set<String> = setOf(
        "GAMATSU_TOAD", "KATSUYU_SLUG", "MANDA_SNAKE", "RINNEGAN_DOG",
        "CLAY_DRAGON", "SASORI_PUPPET", "MITSUKI_SNAKE"
    )

    private fun isBoss(f: FighterState): Boolean = NewEightHeroesKit.isBoss(f)

    private fun isGenjutsuImmune(f: FighterState): Boolean =
        f.characterId == CharacterId.KILLER_BEE || f.characterId == CharacterId.HASHIRAMA

    private fun isPoisonBurnImmune(f: FighterState): Boolean = f.characterId == CharacterId.SASORI

    private fun isPoisonImmune(f: FighterState): Boolean =
        f.characterId == CharacterId.SASORI || f.characterId == CharacterId.MITSUKI

    private fun nearestEnemySlot(ownerSlot: Int, fighters: Array<FighterState?>): Int? {
        val me = fighters.getOrNull(ownerSlot) ?: return null
        return fighters.indices.filter { s ->
            val f = fighters[s]
            f != null && !f.isDead && f.team != me.team && !isTargetHiddenFrom(f, me)
        }.minByOrNull { s -> abs((fighters[s]?.x ?: 0f) - me.x) }
    }

    private fun allySlotOf(slot: Int): Int = when (slot) { 0 -> 2; 2 -> 0; 1 -> 3; else -> 1 }

    fun isTargetHiddenFrom(target: FighterState, viewer: FighterState): Boolean {
        if (!NewEightHeroesKit.isUntargetable(target)) return false
        // Tobirama Sensor & Neji Byakugan can see/hit hidden enemies (except Kamui dimension banish)
        val hasSensor = viewer.characterId == CharacterId.TOBIRAMA || viewer.characterId == CharacterId.NEJI
        return !(hasSensor && target.banishTimer <= 0f)
    }

    private fun spawnSummonNoStack(
        clones: MutableList<CloneEntity>,
        owner: FighterState,
        kind: String,
        displayName: String,
        hp: Float,
        life: Float,
        dmg: Float,
        color: Color,
        nextId: () -> Int,
        offsetX: Float = 56f,
        maxCount: Int = 1
    ) {
        if (owner.summonLockTimer > 0f) return
        val existing = clones.filter { it.ownerSlot == owner.slot && it.kind == kind }
        if (existing.size >= maxCount) {
            clones.removeAll { it.ownerSlot == owner.slot && it.kind == kind }
        }
        val count = if (maxCount > 1) maxCount else 1
        repeat(count) { idx ->
            val spread = if (count == 1) offsetX else (38f + idx * 34f)
            clones.add(
                CloneEntity(
                    id = nextId(),
                    x = (owner.x + owner.facing * spread).coerceIn(WORLD_MIN_X, WORLD_MAX_X),
                    y = 0f, vx = 0f, vy = 0f, facing = owner.facing,
                    ownerSlot = owner.slot, ownerTeam = owner.team,
                    color = color, life = life, maxLife = life,
                    kind = kind, hp = hp, maxHp = hp,
                    attackCooldown = 0.6f, skillCooldown = 3.0f,
                    damage = dmg, displayName = displayName
                )
            )
        }
    }

    private fun dealS28Dmg(
        attackerSlot: Int,
        targetSlot: Int,
        fighters: Array<FighterState?>,
        rawDmg: Float,
        texts: MutableList<FloatingText>,
        particles: MutableList<Particle>,
        nextId: () -> Int,
        label: String? = null,
        color: Color = Color.White,
        piercesShield: Boolean = false,
        isDot: Boolean = false,
        isUltimate: Boolean = false,
        isRanged: Boolean = false,
        isExplosion: Boolean = false,
        knockVx: Float = 0f,
        knockVy: Float = 0f,
        cannotDodge: Boolean = false
    ): Float {
        val target = fighters.getOrNull(targetSlot) ?: return 0f
        val attacker = fighters.getOrNull(attackerSlot)
        if (target.isDead) return 0f
        if (attacker != null && isTargetHiddenFrom(target, attacker)) return 0f
        // Konan flying: immune to non-ranged non-ult hits
        if (target.s28FlyTimer > 0f && !isRanged && !isUltimate && !isDot && attackerSlot != targetSlot) {
            texts.add(FloatingText(nextId(), "TERBANG!", target.x, target.y + 132f, Color(0xFF93C5FD), 0.9f))
            return 0f
        }
        // Gaara Sand Ball invulnerability
        if (target.s28ModeKind == "GAARA_BALL" && target.s28ModeTimer > 0f && !isDot) {
            texts.add(FloatingText(nextId(), "BOLA PASIR!", target.x, target.y + 132f, Color(0xFFFCD34D), 0.95f))
            return 0f
        }
        // Passive dodges (Konan 20% non-ult, Rock Lee weights 20%, Sarada 20%, Shisui 25%)
        if (!isDot && !cannotDodge && attackerSlot != targetSlot) {
            val dodgeChance = when {
                target.characterId == CharacterId.KONAN && !isUltimate -> 0.20f
                target.characterId == CharacterId.SHISUI -> 0.25f
                target.characterId == CharacterId.SARADA -> 0.20f
                target.s28ModeKind == "LEE_WEIGHTS" && target.s28ModeTimer > 0f -> 0.20f
                else -> 0f
            }
            if (dodgeChance > 0f && Random.nextFloat() < dodgeChance) {
                var dodged = target
                if (target.characterId == CharacterId.SARADA) {
                    dodged = dodged.copy(s28NextHitBoostPct = 0.40f, s28NextHitBoostTimer = 4.0f)
                }
                fighters[targetSlot] = dodged
                texts.add(FloatingText(nextId(), "HINDAR!", target.x, target.y + 136f, Color(0xFFE0F2FE), 0.95f))
                return 0f
            }
            // Gaara passive: every 8s negate 1 hit completely
            if (target.characterId == CharacterId.GAARA && target.s28PassiveCd <= 0f && !isUltimate) {
                fighters[targetSlot] = target.copy(s28PassiveCd = 8.0f)
                texts.add(FloatingText(nextId(), "PASIR TAHAN!", target.x, target.y + 136f, Color(0xFFFCD34D), 0.95f))
                return 0f
            }
        }
        var dmg = rawDmg
        if (attacker != null && !isDot && attackerSlot != targetSlot) {
            if (attacker.s28ModeTimer > 0f && attacker.s28BuffDmgPct > 0f) dmg *= (1f + attacker.s28BuffDmgPct)
            if (attacker.characterId == CharacterId.HINATA && attacker.hp < attacker.maxHp * 0.40f) dmg *= 1.40f
            if (isExplosion && attacker.characterId == CharacterId.DEIDARA && attacker.s28Stacks > 0) {
                dmg *= (1f + (attacker.s28Stacks * 0.10f).coerceAtMost(0.30f))
            }
            // Consume next-hit boost (Tobirama/Minato/Sarada)
            if (attacker.s28NextHitBoostTimer > 0f && attacker.s28NextHitBoostPct > 0f) {
                dmg *= (1f + attacker.s28NextHitBoostPct)
                fighters[attackerSlot] = attacker.copy(s28NextHitBoostPct = 0f, s28NextHitBoostTimer = 0f)
            }
        }
        // Defender passive damage reductions
        if (!isDot && attackerSlot != targetSlot) {
            if (target.characterId == CharacterId.GAARA) dmg *= 0.75f
            if (target.characterId == CharacterId.TEMARI && isRanged) dmg *= 0.70f
            if (target.s28DmgReduceTimer > 0f && target.s28DmgReducePct > 0f) dmg *= (1f - target.s28DmgReducePct)
            if (target.s28SusanooRedTimer > 0f) dmg *= 0.50f
            if (target.s28ShikamaruIqTimer > 0f && !isUltimate) {
                dmg *= 0.70f
                fighters[targetSlot] = target.copy(s28ShikamaruIqTimer = 0f)
            }
        }
        // Tsunade Byakugou passive: store 20% of incoming dmg (max 400)
        if (!isDot && target.characterId == CharacterId.TSUNADE && attackerSlot != targetSlot) {
            val stored = (target.s28StoredChakra + dmg * 0.20f).coerceAtMost(400f)
            fighters[targetSlot] = (fighters[targetSlot] ?: target).copy(s28StoredChakra = stored)
        }
        // Might Guy Semangat passive: +5% melee dmg per hit taken (max +40%, reset 5s)
        if (!isDot && target.characterId == CharacterId.MIGHT_GUY && attackerSlot != targetSlot) {
            val tNow = fighters[targetSlot] ?: target
            fighters[targetSlot] = tNow.copy(s28Stacks = (tNow.s28Stacks + 1).coerceAtMost(8), s28StackDecayTimer = 5.0f)
        }
        // Itachi Genjutsu Mata passive: front melee gives attacker 30% miss (blind) for 3s (CD 6s)
        if (!isDot && !isRanged && attacker != null && attackerSlot != targetSlot && target.characterId == CharacterId.ITACHI && target.s28PassiveCd <= 0f) {
            val fromFront = (target.facing == 1 && attacker.x >= target.x) || (target.facing == -1 && attacker.x <= target.x)
            if (fromFront) {
                fighters[targetSlot] = (fighters[targetSlot] ?: target).copy(s28PassiveCd = 6.0f)
                fighters[attackerSlot] = (fighters[attackerSlot] ?: attacker).copy(blindTimer = max(attacker.blindTimer, 3.0f))
                texts.add(FloatingText(nextId(), "GENJUTSU MATA!", target.x, target.y + 138f, Color(0xFFFF2E63), 0.95f))
            }
        }
        // Jiraiya Hari Jizo reflect melee 40
        if (!isDot && !isRanged && attacker != null && attackerSlot != targetSlot && target.s28ReflectMeleeDmg > 0f) {
            val ref = target.s28ReflectMeleeDmg
            NewEightHeroesKit.applySmartDamage(targetSlot, attackerSlot, fighters, ref, isReflected = true, texts = texts, particles = particles, nextId = nextId)
            texts.add(FloatingText(nextId(), "JARUM -${ref.toInt()}", attacker.x, attacker.y + 130f, Color(0xFFE2E8F0), 0.85f))
        }
        // Deidara passive explosion stack on hit
        if (isExplosion && attacker != null && attacker.characterId == CharacterId.DEIDARA && attackerSlot != targetSlot) {
            val aNow = fighters[attackerSlot] ?: attacker
            fighters[attackerSlot] = aNow.copy(s28Stacks = (aNow.s28Stacks + 1).coerceAtMost(3))
        }
        // Orochimaru Ganti Kulit (1x HP < 300) / Sasori Inti Boneka (1x HP < 200)
        val effectivePierces = piercesShield || (attacker?.characterId == CharacterId.NEJI && !isDot)
        val dealt = NewEightHeroesKit.applySmartDamage(
            attackerSlot = attackerSlot,
            targetSlot = targetSlot,
            fighters = fighters,
            rawDamage = dmg,
            piercesShield = effectivePierces,
            isDot = isDot,
            texts = texts,
            particles = particles,
            nextId = nextId
        )
        // Enforce Hidan Abadi (1 HP vs normal dmg), Tsunade Byakugou 1 HP, Kakuzu 5 Hearts, Orochimaru/Sasori low-HP trigger
        var after = fighters.getOrNull(targetSlot) ?: return dealt
        if (!isUltimate && after.characterId == CharacterId.HIDAN && after.hp <= 0f) {
            after = after.copy(hp = 1f, isDead = false)
            texts.add(FloatingText(nextId(), "ABADI 1 HP!", after.x, after.y + 140f, Color(0xFFFCA5A5), 1.05f))
        } else if (after.characterId == CharacterId.HIDAN && isUltimate && after.hp <= 0f && target.hp >= 100f) {
            after = after.copy(hp = 1f, isDead = false)
            texts.add(FloatingText(nextId(), "ABADI 1 HP!", after.x, after.y + 140f, Color(0xFFFCA5A5), 1.05f))
        }
        if (after.s28ImmortalOneHpTimer > 0f && after.hp <= 0f) {
            after = after.copy(hp = 1f, isDead = false)
            texts.add(FloatingText(nextId(), "BYAKUGOU 1 HP!", after.x, after.y + 140f, Color(0xFF86EFAC), 1.0f))
        }
        if (after.characterId == CharacterId.KAKUZU && after.hp <= 0f && after.s28HeartsLeft > 1) {
            after = after.copy(hp = 400f, isDead = false, s28HeartsLeft = after.s28HeartsLeft - 1)
            texts.add(FloatingText(nextId(), "JANTUNG PECAH! (${after.s28HeartsLeft}/5)", after.x, after.y + 148f, Color(0xFFBEF264), 1.15f))
        }
        if (after.characterId == CharacterId.OROCHIMARU && !after.s28OneTimePassiveUsed && after.hp in 1f..299f) {
            after = NewEightHeroesKit.applyCleanse(after).copy(
                hp = (after.hp + 250f).coerceAtMost(after.maxHp),
                s28OneTimePassiveUsed = true
            )
            texts.add(FloatingText(nextId(), "GANTI KULIT +250!", after.x, after.y + 145f, Color(0xFFD8B4FE), 1.1f))
        }
        if (after.characterId == CharacterId.SASORI && !after.s28OneTimePassiveUsed && after.hp in 1f..199f) {
            after = after.copy(
                hp = (after.hp + 200f).coerceAtMost(after.maxHp),
                s28OneTimePassiveUsed = true
            )
            texts.add(FloatingText(nextId(), "INTI BONEKA +200!", after.x, after.y + 145f, Color(0xFFFB7185), 1.1f))
        }
        if (knockVx != 0f || knockVy != 0f) {
            after = after.copy(vx = knockVx, vy = max(after.vy, knockVy))
        }
        fighters[targetSlot] = after
        if (label != null && dealt > 0f) {
            texts.add(FloatingText(nextId(), label, after.x, after.y + 124f, color, if (isUltimate) 1.3f else 1.0f))
        }
        return dealt
    }

    /**
     * Self-damage that NEVER kills Hidan or Might Guy Yagai.
     */
    private fun applySafeSelfDmg(f: FighterState, dmg: Float, minHp: Float = 1f): FighterState =
        f.copy(hp = (f.hp - dmg).coerceAtLeast(minHp))

    /**
     * Applies poison/burn safely honoring Sasori & Mitsuki immunities.
     */
    private fun applyDotSafe(target: FighterState, burnDur: Float = 0f, amaterasu: Boolean = false, poisonDur: Float = 0f, bleedDur: Float = 0f, bleedDps: Float = 0f): FighterState {
        var t = target
        if (burnDur > 0f && !isPoisonBurnImmune(t)) {
            t = t.copy(burnTimer = max(t.burnTimer, burnDur), amaterasuBurn = t.amaterasuBurn || amaterasu)
        }
        if (poisonDur > 0f && !isPoisonImmune(t)) {
            t = t.copy(poisonTimer = max(t.poisonTimer, poisonDur))
        }
        if (bleedDur > 0f) {
            t = t.copy(s28BleedTimer = max(t.s28BleedTimer, bleedDur), s28BleedDps = max(t.s28BleedDps, bleedDps))
        }
        return t
    }

    private fun applyStunOrBossSlow(
        targetSlot: Int,
        fighters: Array<FighterState?>,
        stunDur: Float,
        bossSlowDur: Float,
        texts: MutableList<FloatingText>,
        particles: MutableList<Particle>,
        nextId: () -> Int,
        isGenjutsu: Boolean = false
    ) {
        val t = fighters.getOrNull(targetSlot) ?: return
        if (isGenjutsu && isGenjutsuImmune(t)) {
            texts.add(FloatingText(nextId(), "KEBAL GENJUTSU!", t.x, t.y + 135f, GoldCoin, 0.9f))
            return
        }
        if (isBoss(t)) {
            fighters[targetSlot] = t.copy(slowTimer = max(t.slowTimer, bossSlowDur))
        } else {
            fighters[targetSlot] = NewEightHeroesKit.applyStunSmart(t, stunDur, true, texts, particles, nextId)
        }
    }

    private fun drainEnergy(targetSlot: Int, casterSlot: Int, fighters: Array<FighterState?>, pct: Float, transfer: Boolean) {
        val t = fighters.getOrNull(targetSlot) ?: return
        val amount = min(t.energy, pct)
        fighters[targetSlot] = t.copy(energy = (t.energy - amount).coerceAtLeast(0f))
        if (transfer) {
            fighters.getOrNull(casterSlot)?.let { fighters[casterSlot] = NewEightHeroesKit.addEnergySafe(it, amount) }
        }
    }

    /**
     * Notify Shikamaru 200 IQ, Boruto Karma absorb, Kawaki Karma absorb whenever an enemy uses a skill.
     */
    fun notifyEnemySkillCast(casterSlot: Int, fighters: Array<FighterState?>, texts: MutableList<FloatingText>, nextId: () -> Int) {
        val caster = fighters.getOrNull(casterSlot) ?: return
        for (s in fighters.indices) {
            val f = fighters[s] ?: continue
            if (f.isDead || f.team == caster.team) continue
            if (f.characterId == CharacterId.SHIKAMARU && f.s28PassiveCd <= 0f) {
                fighters[s] = f.copy(s28ShikamaruIqTimer = 6.0f, s28PassiveCd = 6.0f)
                texts.add(FloatingText(nextId(), "200 IQ! -30% DMG", f.x, f.y + 140f, Color(0xFF94A3B8), 0.9f))
            }
            if (f.characterId == CharacterId.BORUTO && f.s28PassiveCd <= 0f && abs(f.x - caster.x) < 420f) {
                val gained = NewEightHeroesKit.addEnergySafe(f.copy(s28PassiveCd = 6.0f, s28DmgReducePct = 0.50f, s28DmgReduceTimer = 0.6f), 20f)
                fighters[s] = gained
                texts.add(FloatingText(nextId(), "KARMA SERAP +20%!", f.x, f.y + 144f, Color(0xFF38BDF8), 0.95f))
            }
            if (f.characterId == CharacterId.KAWAKI && f.s28PassiveCd <= 0f && abs(f.x - caster.x) < 420f) {
                val gained = NewEightHeroesKit.addEnergySafe(NewEightHeroesKit.healSafe(f.copy(s28PassiveCd = 6.0f), 80f), 15f)
                fighters[s] = gained
                texts.add(FloatingText(nextId(), "KARMA +80 HP!", f.x, f.y + 144f, Color(0xFFEF4444), 0.95f))
            }
        }
    }

    /**
     * Adjusts incoming damage from the main BattleEngine melee/basic hit path.
     */
    fun modifyMeleeHit(attacker: FighterState, defender: FighterState, rawDmg: Float): Pair<Float, Boolean> {
        var dmg = rawDmg
        if (attacker.characterId == CharacterId.ROCK_LEE) dmg *= 1.30f
        if (attacker.s28ModeKind == "LEE_WEIGHTS" && attacker.s28ModeTimer > 0f) dmg *= 1.50f
        if (attacker.s28ModeKind == "TSUNADE_BYAKUGOU" && attacker.s28ModeTimer > 0f) dmg *= 1.50f
        if (attacker.s28SusanooRedTimer > 0f) dmg += 50f
        if (attacker.characterId == CharacterId.MIGHT_GUY && attacker.s28Stacks > 0) {
            dmg *= (1f + (attacker.s28Stacks * 0.05f).coerceAtMost(0.40f))
        }
        val pierce = attacker.characterId == CharacterId.NEJI
        return dmg to pierce
    }

    /**
     * Called on successful melee hit for Kisame Samehada & Kawaki Karma Ult energy drain.
     */
    fun onMeleeHitDealt(attackerSlot: Int, defenderSlot: Int, fighters: Array<FighterState?>, texts: MutableList<FloatingText>, nextId: () -> Int) {
        val a = fighters.getOrNull(attackerSlot) ?: return
        val d = fighters.getOrNull(defenderSlot) ?: return
        if (a.characterId == CharacterId.KISAME) {
            drainEnergy(defenderSlot, attackerSlot, fighters, 5f, true)
            fighters[attackerSlot] = NewEightHeroesKit.healSafe(fighters[attackerSlot] ?: a, 20f)
        }
        if (a.characterId == CharacterId.KAWAKI && a.s28ModeKind == "KAWAKI_KARMA" && a.s28ModeTimer > 0f) {
            drainEnergy(defenderSlot, attackerSlot, fighters, 10f, true)
        }
    }

    /**
     * Called once per frame for each slot to tick all timers, passives, modes, Kibaku explosions, bleed, etc.
     */
    fun tickEffects(
        slot: Int,
        fighters: Array<FighterState?>,
        clones: MutableList<CloneEntity>,
        particles: MutableList<Particle>,
        texts: MutableList<FloatingText>,
        dt: Float,
        nextId: () -> Int
    ) {
        var f = fighters.getOrNull(slot) ?: return
        if (f.isDead) {
            // Remove this owner's summons on death!
            clones.removeAll { it.ownerSlot == slot && it.kind in S28_SUMMON_KINDS }
            return
        }
        // Tick timers
        f = f.copy(
            s28PassiveCd = max(0f, f.s28PassiveCd - dt),
            s28HiraishinMarkTimer = max(0f, f.s28HiraishinMarkTimer - dt),
            s28HiraishinPendingTimer = max(0f, f.s28HiraishinPendingTimer - dt),
            s28HiraishinPendingX = if (f.s28HiraishinPendingTimer - dt <= 0f) -1f else f.s28HiraishinPendingX,
            s28RitualMarkTimer = max(0f, f.s28RitualMarkTimer - dt),
            s28NoSkillTimer = max(0f, f.s28NoSkillTimer - dt),
            s28NoUltTimer = max(0f, f.s28NoUltTimer - dt),
            s28DmgReduceTimer = max(0f, f.s28DmgReduceTimer - dt),
            s28DmgReducePct = if (f.s28DmgReduceTimer - dt <= 0f) 0f else f.s28DmgReducePct,
            s28ReflectMeleeDmg = if (f.s28DmgReduceTimer - dt <= 0f) 0f else f.s28ReflectMeleeDmg,
            s28NextHitBoostTimer = max(0f, f.s28NextHitBoostTimer - dt),
            s28NextHitBoostPct = if (f.s28NextHitBoostTimer - dt <= 0f) 0f else f.s28NextHitBoostPct,
            s28AmaterasuEyeBleedTimer = max(0f, f.s28AmaterasuEyeBleedTimer - dt),
            s28TsukuyomiTimer = max(0f, f.s28TsukuyomiTimer - dt),
            s28SusanooRedTimer = max(0f, f.s28SusanooRedTimer - dt),
            s28SusanooGreenTimer = max(0f, f.s28SusanooGreenTimer - dt),
            s28ShadowBindTimer = max(0f, f.s28ShadowBindTimer - dt),
            s28ShikamaruIqTimer = max(0f, f.s28ShikamaruIqTimer - dt),
            s28FlyTimer = max(0f, f.s28FlyTimer - dt),
            s28ImmortalOneHpTimer = max(0f, f.s28ImmortalOneHpTimer - dt),
            s28YasakaVfxTimer = max(0f, f.s28YasakaVfxTimer - dt),
            s28GuyDragonVfxTimer = max(0f, f.s28GuyDragonVfxTimer - dt),
            s28ChibakuVfxTimer = max(0f, f.s28ChibakuVfxTimer - dt),
            s28OhirumeVfxTimer = max(0f, f.s28OhirumeVfxTimer - dt)
        )
        // Guy Semangat decay after 5s no hit; Deidara reset on stun
        if (f.characterId == CharacterId.MIGHT_GUY && f.s28Stacks > 0) {
            val nd = f.s28StackDecayTimer - dt
            f = if (nd <= 0f) f.copy(s28Stacks = 0, s28StackDecayTimer = 0f) else f.copy(s28StackDecayTimer = nd)
        }
        if (f.characterId == CharacterId.DEIDARA && f.stunTimer > 0f && f.s28Stacks > 0) {
            f = f.copy(s28Stacks = 0)
        }
        // Passive regen / energy ticks
        var pHeal = f.passiveHealAcc + dt
        var pEn = f.passiveEnergyAcc + dt
        if (pHeal >= 1.0f) {
            pHeal -= 1.0f
            val hAmt = when {
                f.characterId == CharacterId.KAGUYA -> 15f
                f.characterId == CharacterId.KILLER_BEE -> 18f
                f.characterId == CharacterId.HINATA && f.hp < f.maxHp * 0.40f -> 15f
                f.characterId == CharacterId.HIMAWARI && f.hp < f.maxHp * 0.50f -> 20f
                else -> 0f
            }
            if (hAmt > 0f) f = NewEightHeroesKit.healSafe(f, hAmt)
        }
        if (pEn >= 1.0f) {
            pEn -= 1.0f
            if (f.characterId == CharacterId.KAGUYA) f = NewEightHeroesKit.addEnergySafe(f, 2f)
        }
        f = f.copy(passiveHealAcc = pHeal, passiveEnergyAcc = pEn)

        // Active mode ticks
        if (f.s28ModeTimer > 0f) {
            val nm = max(0f, f.s28ModeTimer - dt)
            var mAcc = f.s28ModeTickAcc + dt
            if (mAcc >= 1.0f) {
                mAcc -= 1.0f
                if (f.s28ModeHealPerSec > 0f) f = NewEightHeroesKit.healSafe(f, f.s28ModeHealPerSec)
                if (f.s28ModeKind == "KAGUYA_LAVA") {
                    for (es in fighters.indices) {
                        val en = fighters[es] ?: continue
                        if (!en.isDead && en.team != f.team) {
                            dealS28Dmg(slot, es, fighters, 30f, texts, particles, nextId, "LAVA -30", Color(0xFFEA580C), isDot = true)
                        }
                    }
                }
                if (f.s28ModeKind == "KAGUYA_ICE") {
                    for (es in fighters.indices) {
                        val en = fighters[es] ?: continue
                        if (!en.isDead && en.team != f.team) fighters[es] = en.copy(slowTimer = max(en.slowTimer, 1.4f))
                    }
                }
            }
            f = f.copy(
                s28ModeTimer = nm,
                s28ModeTickAcc = mAcc,
                s28ModeKind = if (nm <= 0f) "" else f.s28ModeKind,
                s28BuffDmgPct = if (nm <= 0f) 0f else f.s28BuffDmgPct,
                s28ModeHealPerSec = if (nm <= 0f) 0f else f.s28ModeHealPerSec
            )
        }

        // Kisame Water Dome tick
        if (f.s28DomeTimer > 0f) {
            val nd = max(0f, f.s28DomeTimer - dt)
            var dAcc = f.s28DomeTickAcc + dt
            if (dAcc >= 1.0f) {
                dAcc -= 1.0f
                f = NewEightHeroesKit.healSafe(f, 30f)
                fighters[slot] = f
                for (es in fighters.indices) {
                    val en = fighters[es] ?: continue
                    if (!en.isDead && en.team != f.team && abs(en.x - f.x) < 280f) {
                        drainEnergy(es, slot, fighters, 5f, true)
                        fighters[es] = (fighters[es] ?: en).copy(slowTimer = max(en.slowTimer, 1.5f))
                    }
                }
                f = fighters[slot] ?: f
            }
            f = f.copy(s28DomeTimer = nd, s28DomeTickAcc = dAcc)
        }

        // Bleed DoT tick
        if (f.s28BleedTimer > 0f) {
            val nb = max(0f, f.s28BleedTimer - dt)
            var bAcc = f.s28BleedTickAcc + dt
            if (bAcc >= 1.0f) {
                bAcc -= 1.0f
                f = f.copy(hp = (f.hp - f.s28BleedDps).coerceAtLeast(1f))
                texts.add(FloatingText(nextId(), "DARAH -${f.s28BleedDps.toInt()}", f.x, f.y + 118f, Color(0xFFEF4444), 0.85f))
            }
            f = f.copy(s28BleedTimer = nb, s28BleedTickAcc = bAcc)
        }

        // Kibaku Fuda / Kertas Peledak delayed bomb on target
        if (f.s28KibakuTimer > 0f) {
            val nk = f.s28KibakuTimer - dt
            if (f.banishTimer > 0f || f.kamuiHideTimer > 0f) {
                // Dimensional teleport clears explosive tags!
                f = f.copy(s28KibakuTimer = 0f, s28KibakuDmg = 0f, s28KibakuSplash = 0f)
                texts.add(FloatingText(nextId(), "KERTAS HILANG!", f.x, f.y + 132f, Color(0xFF38BDF8), 0.85f))
            } else if (nk <= 0f) {
                val bySlot = f.s28KibakuBySlot
                val mainDmg = f.s28KibakuDmg
                val splashDmg = f.s28KibakuSplash
                f = f.copy(s28KibakuTimer = 0f, s28KibakuDmg = 0f, s28KibakuSplash = 0f)
                fighters[slot] = f
                dealS28Dmg(bySlot, slot, fighters, mainDmg, texts, particles, nextId, "BOOM! -${mainDmg.toInt()}", Color(0xFFFB923C), isExplosion = true)
                for (es in fighters.indices) {
                    if (es == slot) continue
                    val other = fighters[es] ?: continue
                    if (!other.isDead && other.team == f.team && abs(other.x - f.x) < 160f) {
                        dealS28Dmg(bySlot, es, fighters, splashDmg, texts, particles, nextId, "LEDAK -${splashDmg.toInt()}", Color(0xFFFB923C), isExplosion = true)
                    }
                }
                repeat(12) {
                    val a = Random.nextFloat() * 6.28f
                    particles.add(Particle(f.x, f.y + 42f, cos(a) * 160f, sin(a) * 160f, Color(0xFFEA580C), 6f, 0.45f, 0.45f))
                }
                return
            } else {
                f = f.copy(s28KibakuTimer = nk)
            }
        }

        // Write updated fighter
        fighters[slot] = f

        // Tick this owner's S28 summons (special heal/slow/poison effects every 3s)
        val cIter = clones.listIterator()
        while (cIter.hasNext()) {
            val cl = cIter.next()
            if (cl.ownerSlot != slot || cl.kind !in S28_SUMMON_KINDS) continue
            if (cl.skillCooldown <= dt) {
                val enSlot = nearestEnemySlot(slot, fighters)
                val en = enSlot?.let { fighters[it] }
                when (cl.kind) {
                    "KATSUYU_SLUG" -> {
                        val me = fighters[slot]
                        if (me != null) fighters[slot] = NewEightHeroesKit.healSafe(me, 40f)
                        fighters.getOrNull(allySlotOf(slot))?.let { if (!it.isDead && it.team == f.team) fighters[allySlotOf(slot)] = NewEightHeroesKit.healSafe(it, 40f) }
                        if (enSlot != null && en != null && abs(en.x - cl.x) < 220f) {
                            dealS28Dmg(slot, enSlot, fighters, 80f, texts, particles, nextId, "ASAM -80", Color(0xFF86EFAC), isRanged = true)
                        }
                    }
                    "GAMATSU_TOAD" -> {
                        if (enSlot != null && en != null) {
                            dealS28Dmg(slot, enSlot, fighters, 90f, texts, particles, nextId, "TIMPA -90", Color(0xFFFB923C))
                            fighters[enSlot]?.let { fighters[enSlot] = it.copy(slowTimer = max(it.slowTimer, 2.0f)) }
                        }
                    }
                    "MANDA_SNAKE" -> {
                        if (enSlot != null && en != null) {
                            dealS28Dmg(slot, enSlot, fighters, 100f, texts, particles, nextId, "MANDA -100", Color(0xFFA855F7))
                            fighters[enSlot]?.let { fighters[enSlot] = it.copy(slowTimer = max(it.slowTimer, 2.0f)) }
                        }
                    }
                    "RINNEGAN_DOG" -> {
                        if (enSlot != null && en != null) dealS28Dmg(slot, enSlot, fighters, 90f, texts, particles, nextId, "GIGIT -90", Color(0xFFC084FC))
                    }
                    "CLAY_DRAGON" -> {
                        if (enSlot != null && en != null) dealS28Dmg(slot, enSlot, fighters, 80f, texts, particles, nextId, "BOM -80", Color(0xFFFDE047), isRanged = true, isExplosion = true)
                    }
                    "SASORI_PUPPET" -> {
                        if (enSlot != null && en != null) dealS28Dmg(slot, enSlot, fighters, 50f, texts, particles, nextId, "BONEKA -50", Color(0xFFFB7185))
                    }
                    "MITSUKI_SNAKE" -> {
                        if (enSlot != null && en != null) {
                            dealS28Dmg(slot, enSlot, fighters, 60f, texts, particles, nextId, "ULAR -60", Color(0xFF99F6E4))
                            fighters[enSlot]?.let { fighters[enSlot] = applyDotSafe(it, poisonDur = 2.0f) }
                        }
                    }
                }
                cIter.set(cl.copy(skillCooldown = 3.0f))
            }
        }
    }

    /**
     * Handles Skill 1/2/3 for all 28 Shippuden/Boruto heroes. Returns true if handled.
     */
    fun handleSkill(
        slot: Int,
        skillSlot: Int,
        fighters: Array<FighterState?>,
        clones: MutableList<CloneEntity>,
        projectiles: MutableList<ArenaProjectile>,
        beams: MutableList<BeamEffect>,
        particles: MutableList<Particle>,
        texts: MutableList<FloatingText>,
        nextId: () -> Int
    ): Boolean {
        var f = fighters.getOrNull(slot) ?: return false
        if (f.characterId !in HERO_SET) return false
        if (f.s28NoSkillTimer > 0f) {
            texts.add(FloatingText(nextId(), "SKILL TERKUNCI!", f.x, f.y + 132f, Color(0xFFE2E8F0), 0.9f))
            return true
        }
        val tSlot = nearestEnemySlot(slot, fighters) ?: return true
        val t = fighters[tSlot] ?: return true
        val def = GameData.getCharacter(f.characterId)
        val rawCd = def.skills.getOrNull(skillSlot - 1)?.cooldown ?: 5f
        val dir = if (t.x >= f.x) 1 else -1

        // Skill damage boost multipliers (Jiraiya 3-stack +50%, Konan flying +30%)
        var skillMult = 1f
        if (f.characterId == CharacterId.JIRAIYA && f.s28SkillBoostNextPct > 0f) {
            skillMult += f.s28SkillBoostNextPct
            f = f.copy(s28SkillBoostNextPct = 0f)
        }
        if (f.characterId == CharacterId.KONAN && f.s28FlyTimer > 0f) skillMult += 0.30f

        // Base cast state
        f = f.copy(
            facing = dir,
            action = FighterAction.SKILL, actionTimer = 0f, actionDuration = 0.42f,
            skillPhase = SkillPhase.ACTIVE, skillSlotActive = skillSlot,
            skillAnimTimer = 0f, skillAnimDuration = 0.42f,
            energy = if (NewEightHeroesKit.isEnergyGainSealed(f)) f.energy else (f.energy + 9f * f.energyGainMult).coerceAtMost(100f)
        )
        // Mitsuki passive: heal 30 HP on every skill cast
        if (f.characterId == CharacterId.MITSUKI) f = NewEightHeroesKit.healSafe(f, 30f)
        // Jiraiya Energi Alam passive: +1 stack (max 3), next skill at 3 gets +50%
        if (f.characterId == CharacterId.JIRAIYA) {
            val nextStacks = f.s28Stacks + 1
            if (nextStacks >= 3) {
                f = f.copy(s28Stacks = 0, s28SkillBoostNextPct = 0.50f)
                texts.add(FloatingText(nextId(), "ENERGI ALAM +50%!", f.x, f.y + 148f, Color(0xFFFB923C), 1.05f))
            } else {
                f = f.copy(s28Stacks = nextStacks)
            }
        }
        // Apply cooldown
        f = when (skillSlot) {
            1 -> f.copy(skill1Cooldown = rawCd)
            2 -> f.copy(skill2Cooldown = rawCd)
            else -> f.copy(skill3Cooldown = rawCd)
        }
        fighters[slot] = f

        // Pain Enam Jalan passive: extra Path strikes for 50 dmg on every skill!
        if (f.characterId == CharacterId.PAIN) {
            dealS28Dmg(slot, tSlot, fighters, 50f, texts, particles, nextId, "JALAN PAIN -50", Color(0xFFC084FC))
        }

        val allySlot = allySlotOf(slot)
        when (f.characterId) {
            // 8. TOBIRAMA
            CharacterId.TOBIRAMA -> when (skillSlot) {
                1 -> {
                    beams.add(BeamEffect(f.x + dir * 24f, f.y + 52f, t.x, t.y + 50f, Color(0xFF60A5FA), 18f, 0.35f, 0.35f))
                    dealS28Dmg(slot, tSlot, fighters, 170f * skillMult, texts, particles, nextId, "SUIDANHA -170", Color(0xFF60A5FA), isRanged = true, knockVx = dir * 280f)
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(slowTimer = max(it.slowTimer, 2.0f)) }
                }
                2 -> {
                    if (f.s28HiraishinPendingTimer > 0f && f.s28HiraishinPendingX >= 0f) {
                        val dest = (t.x - dir * 48f).coerceIn(WORLD_MIN_X, WORLD_MAX_X)
                        fighters[slot] = (fighters[slot] ?: f).copy(x = dest, s28HiraishinPendingTimer = 0f, s28HiraishinPendingX = -1f)
                        dealS28Dmg(slot, tSlot, fighters, 180f * skillMult, texts, particles, nextId, "HIRAISHIN -180", Color(0xFF93C5FD))
                    } else {
                        fighters[slot] = (fighters[slot] ?: f).copy(s28HiraishinPendingX = t.x, s28HiraishinPendingTimer = 6.0f, skill2Cooldown = 0.8f)
                        dealS28Dmg(slot, tSlot, fighters, 80f * skillMult, texts, particles, nextId, "TANDA -80", Color(0xFF93C5FD), isRanged = true)
                        fighters[tSlot]?.let { fighters[tSlot] = it.copy(s28HiraishinMarkTimer = 6.0f, s28HiraishinBySlot = slot) }
                    }
                }
                3 -> {
                    fighters[tSlot]?.let {
                        fighters[tSlot] = it.copy(s28KibakuTimer = 2.0f, s28KibakuBySlot = slot, s28KibakuDmg = 240f * skillMult, s28KibakuSplash = 120f * skillMult)
                    }
                    texts.add(FloatingText(nextId(), "KIBAKU FUDA!", t.x, t.y + 140f, Color(0xFFFB923C), 1.0f))
                }
            }
            // 9. MINATO
            CharacterId.MINATO -> when (skillSlot) {
                1 -> {
                    val marked = t.s28HiraishinMarkTimer > 0f
                    val dmg = (if (marked) 240f else 190f) * skillMult
                    dealS28Dmg(slot, tSlot, fighters, dmg, texts, particles, nextId, "RASENGAN -${dmg.toInt()}", Color(0xFFFEF08A), knockVx = dir * 320f)
                }
                2 -> {
                    if (f.s28HiraishinPendingTimer > 0f && f.s28HiraishinPendingX >= 0f) {
                        val dest = (t.x - dir * 48f).coerceIn(WORLD_MIN_X, WORLD_MAX_X)
                        fighters[slot] = (fighters[slot] ?: f).copy(
                            x = dest, s28HiraishinPendingTimer = 0f, s28HiraishinPendingX = -1f,
                            s28NextHitBoostPct = 0.40f, s28NextHitBoostTimer = 3.0f, slowImmuneTimer = 3.0f
                        )
                        texts.add(FloatingText(nextId(), "KILAT KUNING!", dest, f.y + 140f, Color(0xFFFACC15), 1.0f))
                    } else {
                        fighters[slot] = (fighters[slot] ?: f).copy(s28HiraishinPendingX = t.x, s28HiraishinPendingTimer = 8.0f, skill2Cooldown = 0.8f)
                        repeat(3) {
                            dealS28Dmg(slot, tSlot, fighters, 60f * skillMult, texts, particles, nextId, "KUNAI -60", Color(0xFFFACC15), isRanged = true)
                        }
                        fighters[tSlot]?.let { fighters[tSlot] = it.copy(s28HiraishinMarkTimer = 6.0f, s28HiraishinBySlot = slot) }
                    }
                }
                3 -> {
                    val dest = (t.x - dir * 36f).coerceIn(WORLD_MIN_X, WORLD_MAX_X)
                    fighters[slot] = (fighters[slot] ?: f).copy(x = dest, s28NextHitBoostPct = 0.40f, s28NextHitBoostTimer = 3.0f, slowImmuneTimer = 3.0f)
                    dealS28Dmg(slot, tSlot, fighters, 220f * skillMult, texts, particles, nextId, "HIRAISHIN LV.2 -220", Color(0xFFFDE047), piercesShield = true)
                    applyStunOrBossSlow(tSlot, fighters, 1.0f, 1.5f, texts, particles, nextId)
                }
            }
            // 10. JIRAIYA
            CharacterId.JIRAIYA -> when (skillSlot) {
                1 -> {
                    val isSage = f.s28ModeKind == "JIRAIYA_SAGE" && f.s28ModeTimer > 0f
                    val dmg = (if (isSage) 300f else 200f) * skillMult
                    dealS28Dmg(slot, tSlot, fighters, dmg, texts, particles, nextId, if (isSage) "RASENGAN RAKSASA -${dmg.toInt()}" else "RASENGAN -${dmg.toInt()}", Color(0xFFFB923C), knockVx = dir * 380f)
                }
                2 -> {
                    spawnSummonNoStack(clones, f, "GAMATSU_TOAD", "Katak Myoboku", 300f, 8.0f, 90f, Color(0xFFDC2626), nextId)
                    texts.add(FloatingText(nextId(), "KUCHIYOSE KATAK!", f.x, f.y + 140f, Color(0xFFFB923C), 1.0f))
                }
                3 -> {
                    fighters[slot] = (fighters[slot] ?: f).copy(s28DmgReducePct = 0.40f, s28DmgReduceTimer = 4.0f, s28ReflectMeleeDmg = 40f)
                    texts.add(FloatingText(nextId(), "HARI JIZO!", f.x, f.y + 140f, Color(0xFFE2E8F0), 1.0f))
                }
            }
            // 11. TSUNADE
            CharacterId.TSUNADE -> when (skillSlot) {
                1 -> {
                    dealS28Dmg(slot, tSlot, fighters, 210f * skillMult, texts, particles, nextId, "SHANNARO -210", Color(0xFF86EFAC))
                    applyStunOrBossSlow(tSlot, fighters, 1.0f, 1.5f, texts, particles, nextId)
                    for (es in fighters.indices) {
                        if (es == tSlot) continue
                        val other = fighters[es] ?: continue
                        if (!other.isDead && other.team != f.team && abs(other.x - t.x) < 150f) {
                            dealS28Dmg(slot, es, fighters, 120f * skillMult, texts, particles, nextId, "GEMA -120", Color(0xFF86EFAC))
                        }
                    }
                }
                2 -> {
                    spawnSummonNoStack(clones, f, "KATSUYU_SLUG", "Katsuyu", 350f, 8.0f, 80f, Color(0xFF38BDF8), nextId)
                    texts.add(FloatingText(nextId(), "KATSUYU!", f.x, f.y + 140f, Color(0xFF86EFAC), 1.0f))
                }
                3 -> {
                    val stored = f.s28StoredChakra
                    if (stored <= 0f) {
                        fighters[slot] = (fighters[slot] ?: f).copy(skill3Cooldown = 0.5f)
                        texts.add(FloatingText(nextId(), "CHAKRA KOSONG!", f.x, f.y + 132f, Color(0xFF94A3B8), 0.9f))
                    } else {
                        fighters[slot] = NewEightHeroesKit.healSafe((fighters[slot] ?: f).copy(s28StoredChakra = 0f), stored)
                        texts.add(FloatingText(nextId(), "BYAKUGOU +${stored.toInt()} HP!", f.x, f.y + 144f, Color(0xFF4ADE80), 1.15f))
                    }
                }
            }
            // 12. OROCHIMARU
            CharacterId.OROCHIMARU -> when (skillSlot) {
                1 -> {
                    dealS28Dmg(slot, tSlot, fighters, 160f * skillMult, texts, particles, nextId, "ULAR -160", Color(0xFFD8B4FE), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = applyDotSafe(it, poisonDur = 4.0f) }
                }
                2 -> {
                    spawnSummonNoStack(clones, f, "MANDA_SNAKE", "Manda", 350f, 8.0f, 100f, Color(0xFF7E22CE), nextId)
                    texts.add(FloatingText(nextId(), "MANDA!", f.x, f.y + 140f, Color(0xFFD8B4FE), 1.05f))
                }
                3 -> {
                    dealS28Dmg(slot, tSlot, fighters, 200f * skillMult, texts, particles, nextId, "KUSANAGI -200", Color(0xFF93C5FD), piercesShield = true)
                    fighters[tSlot]?.let { fighters[tSlot] = applyDotSafe(it, bleedDur = 3.0f, bleedDps = 20f) }
                }
            }
            // 13. ITACHI (anime-accurate bleeding left eye + Amaterasu + Tsukuyomi + Red Susanoo!)
            CharacterId.ITACHI -> when (skillSlot) {
                1 -> {
                    fighters[slot] = (fighters[slot] ?: f).copy(s28AmaterasuEyeBleedTimer = 1.6f)
                    dealS28Dmg(slot, tSlot, fighters, 120f * skillMult, texts, particles, nextId, "AMATERASU -120", Color(0xFFFF2E63), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = applyDotSafe(it, burnDur = 4.0f, amaterasu = true) }
                }
                2 -> {
                    fighters[slot] = (fighters[slot] ?: f).copy(s28TsukuyomiTimer = 2.0f)
                    dealS28Dmg(slot, tSlot, fighters, 150f * skillMult, texts, particles, nextId, "TSUKUYOMI -150", Color(0xFFFF2E63), isRanged = true)
                    applyStunOrBossSlow(tSlot, fighters, 2.0f, 2.0f, texts, particles, nextId, isGenjutsu = true)
                }
                3 -> {
                    fighters[slot] = (fighters[slot] ?: f).copy(s28SusanooRedTimer = 5.0f, s28DmgReducePct = 0.50f, s28DmgReduceTimer = 5.0f)
                    texts.add(FloatingText(nextId(), "SUSANOO MERAH!", f.x, f.y + 148f, Color(0xFFEF4444), 1.15f))
                }
            }
            // 14. PAIN
            CharacterId.PAIN -> when (skillSlot) {
                1 -> {
                    dealS28Dmg(slot, tSlot, fighters, 180f * skillMult, texts, particles, nextId, "SHINRA TENSEI -180", Color(0xFFC084FC), knockVx = dir * 420f)
                }
                2 -> {
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(x = (f.x + dir * 68f).coerceIn(WORLD_MIN_X, WORLD_MAX_X)) }
                    dealS28Dmg(slot, tSlot, fighters, 100f * skillMult, texts, particles, nextId, "BANSHO TENIN -100", Color(0xFFEA580C))
                    applyStunOrBossSlow(tSlot, fighters, 1.0f, 1.5f, texts, particles, nextId)
                }
                3 -> {
                    spawnSummonNoStack(clones, f, "RINNEGAN_DOG", "Anjing Rinnegan", 300f, 8.0f, 90f, Color(0xFF7E22CE), nextId)
                    texts.add(FloatingText(nextId(), "ANJING RINNEGAN!", f.x, f.y + 140f, Color(0xFFC084FC), 1.0f))
                }
            }
            // 15. KONAN
            CharacterId.KONAN -> when (skillSlot) {
                1 -> {
                    projectiles.add(ArenaProjectile(nextId(), ProjectileKind.PAPER_SHURIKEN, slot, f.team, f.x + dir * 32f, f.y + 52f, dir * 700f, 0f, 170f * skillMult, Color(0xFF93C5FD), 18f, 2.0f))
                    dealS28Dmg(slot, tSlot, fighters, 170f * skillMult, texts, particles, nextId, "ORIGAMI -170", Color(0xFF93C5FD), isRanged = true)
                }
                2 -> {
                    fighters[tSlot]?.let {
                        fighters[tSlot] = it.copy(s28KibakuTimer = 2.0f, s28KibakuBySlot = slot, s28KibakuDmg = 230f * skillMult, s28KibakuSplash = 110f * skillMult)
                    }
                    texts.add(FloatingText(nextId(), "KERTAS BOM!", t.x, t.y + 138f, Color(0xFFFB923C), 1.0f))
                }
                3 -> {
                    fighters[slot] = (fighters[slot] ?: f).copy(s28FlyTimer = 4.0f)
                    texts.add(FloatingText(nextId(), "SAYAP KERTAS!", f.x, f.y + 144f, Color(0xFFE0F2FE), 1.1f))
                }
            }
            // 16. KISAME
            CharacterId.KISAME -> when (skillSlot) {
                1 -> {
                    dealS28Dmg(slot, tSlot, fighters, 200f * skillMult, texts, particles, nextId, "SAMEHADA -200", Color(0xFF38BDF8))
                    drainEnergy(tSlot, slot, fighters, 20f, true)
                }
                2 -> {
                    repeat(3) { i ->
                        projectiles.add(ArenaProjectile(nextId(), ProjectileKind.WATER_SHARK, slot, f.team, f.x + dir * (28f + i * 22f), f.y + 44f, dir * 620f, 0f, 60f * skillMult, Color(0xFF0284C7), 16f, 2.2f))
                    }
                    dealS28Dmg(slot, tSlot, fighters, 180f * skillMult, texts, particles, nextId, "HIU AIR -180", Color(0xFF38BDF8), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(slowTimer = max(it.slowTimer, 2.0f)) }
                }
                3 -> {
                    fighters[slot] = (fighters[slot] ?: f).copy(s28DomeTimer = 6.0f, s28DomeTickAcc = 0f)
                    texts.add(FloatingText(nextId(), "KUBAH AIR!", f.x, f.y + 144f, Color(0xFF0EA5E9), 1.1f))
                }
            }
            // 17. DEIDARA
            CharacterId.DEIDARA -> when (skillSlot) {
                1 -> {
                    projectiles.add(ArenaProjectile(nextId(), ProjectileKind.CLAY_BIRD, slot, f.team, f.x + dir * 28f, f.y + 62f, dir * 640f, 0f, 170f * skillMult, Color(0xFFFDE047), 16f, 2.2f))
                    dealS28Dmg(slot, tSlot, fighters, 170f * skillMult, texts, particles, nextId, "KATSU! -170", Color(0xFFFDE047), isRanged = true, isExplosion = true)
                }
                2 -> {
                    dealS28Dmg(slot, tSlot, fighters, 200f * skillMult, texts, particles, nextId, "LABA-LABA -200", Color(0xFFFB923C), isRanged = true, isExplosion = true)
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(slowTimer = max(it.slowTimer, 2.0f)) }
                }
                3 -> {
                    spawnSummonNoStack(clones, f, "CLAY_DRAGON", "Naga C2", 280f, 8.0f, 80f, Color(0xFFFDE047), nextId)
                    texts.add(FloatingText(nextId(), "NAGA TANAH LIAT!", f.x, f.y + 140f, Color(0xFFFDE047), 1.0f))
                }
            }
            // 18. HIDAN
            CharacterId.HIDAN -> when (skillSlot) {
                1 -> {
                    dealS28Dmg(slot, tSlot, fighters, 170f * skillMult, texts, particles, nextId, "SABIT -170", Color(0xFFFCA5A5))
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(x = (f.x + dir * 72f).coerceIn(WORLD_MIN_X, WORLD_MAX_X)) }
                }
                2 -> {
                    dealS28Dmg(slot, tSlot, fighters, 120f * skillMult, texts, particles, nextId, "TANDA RITUAL!", Color(0xFFEF4444))
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(s28RitualMarkTimer = 8.0f, s28RitualBySlot = slot) }
                }
                3 -> {
                    val markedSlot = fighters.indices.firstOrNull { es ->
                        val e = fighters[es]; e != null && !e.isDead && e.team != f.team && e.s28RitualMarkTimer > 0f && e.s28RitualBySlot == slot
                    }
                    if (markedSlot == null) {
                        fighters[slot] = (fighters[slot] ?: f).copy(skill3Cooldown = 0.5f)
                        texts.add(FloatingText(nextId(), "BUTUH TANDA DARAH!", f.x, f.y + 132f, Color(0xFFFCA5A5), 0.9f))
                    } else {
                        fighters[slot] = applySafeSelfDmg(fighters[slot] ?: f, 150f, minHp = 1f)
                        dealS28Dmg(slot, markedSlot, fighters, 300f * skillMult, texts, particles, nextId, "KUTUKAN -300!", Color(0xFFDC2626), isRanged = true)
                    }
                }
            }
            // 19. KAKUZU
            CharacterId.KAKUZU -> when (skillSlot) {
                1 -> {
                    dealS28Dmg(slot, tSlot, fighters, 180f * skillMult, texts, particles, nextId, "BENANG -180", Color(0xFFBEF264), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(rootTimer = max(it.rootTimer, 1.5f)) }
                }
                2 -> {
                    dealS28Dmg(slot, tSlot, fighters, 220f * skillMult, texts, particles, nextId, "API ANGIN -220", Color(0xFFFB923C), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = applyDotSafe(it, burnDur = 3.0f) }
                }
                3 -> {
                    dealS28Dmg(slot, tSlot, fighters, 200f * skillMult, texts, particles, nextId, "PETIR AIR -200", Color(0xFF38BDF8), isRanged = true)
                    applyStunOrBossSlow(tSlot, fighters, 1.0f, 1.5f, texts, particles, nextId)
                }
            }
            // 20. SASORI
            CharacterId.SASORI -> when (skillSlot) {
                1 -> {
                    dealS28Dmg(slot, tSlot, fighters, 180f * skillMult, texts, particles, nextId, "PASIR BESI -180", Color(0xFFFB7185), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = applyDotSafe(it, poisonDur = 4.0f) }
                }
                2 -> {
                    spawnSummonNoStack(clones, f, "SASORI_PUPPET", "Boneka Sasori", 150f, 8.0f, 50f, Color(0xFF7F1D1D), nextId, maxCount = 3)
                    texts.add(FloatingText(nextId(), "100 BONEKA!", f.x, f.y + 140f, Color(0xFFFB7185), 1.0f))
                }
                3 -> {
                    dealS28Dmg(slot, tSlot, fighters, 190f * skillMult, texts, particles, nextId, "EKOR RACUN -190", Color(0xFF4ADE80))
                    fighters[tSlot]?.let { fighters[tSlot] = applyDotSafe(it, poisonDur = 3.0f) }
                }
            }
            // 21. GAARA
            CharacterId.GAARA -> when (skillSlot) {
                1 -> {
                    dealS28Dmg(slot, tSlot, fighters, 150f * skillMult, texts, particles, nextId, "PASIR IKAT -150", Color(0xFFFCD34D), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(rootTimer = max(it.rootTimer, 2.0f)) }
                }
                2 -> {
                    dealS28Dmg(slot, tSlot, fighters, 180f * skillMult, texts, particles, nextId, "HUJAN PASIR -180", Color(0xFFD97706), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(slowTimer = max(it.slowTimer, 3.0f)) }
                }
                3 -> {
                    if (f.s28ModeKind == "GAARA_BALL" && f.s28ModeTimer > 0f) {
                        fighters[slot] = (fighters[slot] ?: f).copy(s28ModeTimer = 0f, s28ModeKind = "")
                    } else {
                        fighters[slot] = (fighters[slot] ?: f).copy(s28ModeKind = "GAARA_BALL", s28ModeTimer = 4.0f, rootTimer = 4.0f, skill3Cooldown = 0.5f)
                        texts.add(FloatingText(nextId(), "BOLA PASIR!", f.x, f.y + 142f, Color(0xFFFCD34D), 1.05f))
                    }
                }
            }
            // 22. ROCK LEE
            CharacterId.ROCK_LEE -> when (skillSlot) {
                1 -> dealS28Dmg(slot, tSlot, fighters, 180f * skillMult, texts, particles, nextId, "SENPUU -180", Color(0xFF4ADE80), knockVx = dir * 320f)
                2 -> {
                    dealS28Dmg(slot, tSlot, fighters, 230f * skillMult, texts, particles, nextId, "TERATAI DEPAN -230", Color(0xFF22C55E))
                    applyStunOrBossSlow(tSlot, fighters, 1.0f, 1.5f, texts, particles, nextId)
                }
                3 -> {
                    fighters[slot] = (fighters[slot] ?: f).copy(s28ModeKind = "LEE_WEIGHTS", s28ModeTimer = 6.0f, speedBoostTimer = 6.0f)
                    texts.add(FloatingText(nextId(), "LEPAS PEMBERAT!", f.x, f.y + 146f, Color(0xFF4ADE80), 1.15f))
                }
            }
            // 23. NEJI
            CharacterId.NEJI -> when (skillSlot) {
                1 -> {
                    dealS28Dmg(slot, tSlot, fighters, 170f * skillMult, texts, particles, nextId, "JUKEN -170", Color(0xFFE2E8F0), piercesShield = true)
                    drainEnergy(tSlot, slot, fighters, 15f, false)
                }
                2 -> {
                    fighters[slot] = (fighters[slot] ?: f).copy(s28ModeKind = "NEJI_KAITEN", s28ModeTimer = 3.0f, s28DmgReducePct = 0.70f, s28DmgReduceTimer = 3.0f)
                    if (abs(t.x - f.x) < 160f) dealS28Dmg(slot, tSlot, fighters, 100f * skillMult, texts, particles, nextId, "KAITEN -100", Color(0xFF38BDF8), knockVx = dir * 340f)
                }
                3 -> {
                    dealS28Dmg(slot, tSlot, fighters, 240f * skillMult, texts, particles, nextId, "64 TELAPAK -240", Color(0xFFE2E8F0), piercesShield = true)
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(s28NoSkillTimer = max(it.s28NoSkillTimer, 3.0f)) }
                }
            }
            // 24. HINATA
            CharacterId.HINATA -> when (skillSlot) {
                1 -> {
                    dealS28Dmg(slot, tSlot, fighters, 160f * skillMult, texts, particles, nextId, "JUKEN -160", Color(0xFFC7D2FE))
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(slowTimer = max(it.slowTimer, 2.0f)) }
                }
                2 -> {
                    dealS28Dmg(slot, tSlot, fighters, 220f * skillMult, texts, particles, nextId, "SINGA KEMBAR -220", Color(0xFF818CF8))
                    drainEnergy(tSlot, slot, fighters, 20f, true)
                }
                3 -> {
                    fighters[slot] = (fighters[slot] ?: f).copy(s28ModeKind = "HINATA_KAITEN", s28ModeTimer = 3.0f, s28DmgReducePct = 0.50f, s28DmgReduceTimer = 3.0f)
                    fighters.getOrNull(allySlot)?.let {
                        if (!it.isDead && it.team == f.team) fighters[allySlot] = it.copy(s28DmgReducePct = 0.50f, s28DmgReduceTimer = 3.0f)
                    }
                    texts.add(FloatingText(nextId(), "KAITEN TIM -50%!", f.x, f.y + 140f, Color(0xFFC7D2FE), 1.0f))
                }
            }
            // 25. SHIKAMARU
            CharacterId.SHIKAMARU -> when (skillSlot) {
                1 -> {
                    dealS28Dmg(slot, tSlot, fighters, 100f * skillMult, texts, particles, nextId, "BAYANGAN IKAT!", Color(0xFF94A3B8), isRanged = true)
                    if (isBoss(t)) fighters[tSlot]?.let { fighters[tSlot] = it.copy(slowTimer = max(it.slowTimer, 2.0f)) }
                    else fighters[tSlot]?.let { fighters[tSlot] = it.copy(s28ShadowBindTimer = 2.0f, stunTimer = max(it.stunTimer, 2.0f)) }
                }
                2 -> {
                    val isBound = t.s28ShadowBindTimer > 0f || t.rootTimer > 0f
                    val dmg = (if (isBound) 260f else 190f) * skillMult
                    dealS28Dmg(slot, tSlot, fighters, dmg, texts, particles, nextId, "BAYANGAN TUSUK -${dmg.toInt()}", Color(0xFF64748B), isRanged = true)
                }
                3 -> {
                    dealS28Dmg(slot, tSlot, fighters, 140f * skillMult, texts, particles, nextId, "PISAU BAYANGAN -140", Color(0xFF94A3B8))
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(rootTimer = max(it.rootTimer, 3.0f), s28ShadowBindTimer = max(it.s28ShadowBindTimer, 3.0f)) }
                }
            }
            // 26. MIGHT GUY
            CharacterId.MIGHT_GUY -> when (skillSlot) {
                1 -> dealS28Dmg(slot, tSlot, fighters, 190f * skillMult, texts, particles, nextId, "SENPUU -190", Color(0xFF4ADE80), knockVx = dir * 360f)
                2 -> {
                    dealS28Dmg(slot, tSlot, fighters, 240f * skillMult, texts, particles, nextId, "ASAKUJAKU -240", Color(0xFFFB923C))
                    fighters[tSlot]?.let { fighters[tSlot] = applyDotSafe(it, burnDur = 3.0f) }
                }
                3 -> {
                    fighters[slot] = applySafeSelfDmg(fighters[slot] ?: f, 80f, minHp = 1f)
                    dealS28Dmg(slot, tSlot, fighters, 280f * skillMult, texts, particles, nextId, "HIRUDORA -280!", Color(0xFF38BDF8), knockVx = dir * 400f)
                }
            }
            // 27. KAGUYA
            CharacterId.KAGUYA -> when (skillSlot) {
                1 -> {
                    projectiles.add(ArenaProjectile(nextId(), ProjectileKind.ASH_BONE, slot, f.team, f.x + dir * 28f, f.y + 52f, dir * 680f, 0f, 200f * skillMult, Color(0xFFE2E8F0), 14f, 2.2f))
                    dealS28Dmg(slot, tSlot, fighters, 200f * skillMult, texts, particles, nextId, "TULANG ABU -200", Color(0xFFE2E8F0), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = applyDotSafe(it, poisonDur = 3.0f) }
                }
                2 -> {
                    val isLava = Random.nextBoolean()
                    val kind = if (isLava) "KAGUYA_LAVA" else "KAGUYA_ICE"
                    fighters[slot] = (fighters[slot] ?: f).copy(s28ModeKind = kind, s28ModeTimer = 6.0f, s28ModeTickAcc = 0f)
                    texts.add(FloatingText(nextId(), if (isLava) "DIMENSI LAVA!" else "DIMENSI ES!", f.x, f.y + 148f, if (isLava) Color(0xFFEA580C) else Color(0xFF38BDF8), 1.15f))
                }
                3 -> {
                    dealS28Dmg(slot, tSlot, fighters, 180f * skillMult, texts, particles, nextId, "RAMBUT JARUM -180", Color(0xFFF1F5F9), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(rootTimer = max(it.rootTimer, 1.5f)) }
                }
            }
            // 28. BORUTO TWO BLUE VORTEX
            CharacterId.BORUTO -> when (skillSlot) {
                1 -> {
                    val isKarma = f.s28ModeKind == "BORUTO_KARMA" && f.s28ModeTimer > 0f
                    val dmg = (if (isKarma) 320f else 220f) * skillMult
                    projectiles.add(ArenaProjectile(nextId(), ProjectileKind.UZUHIKO_ORB, slot, f.team, f.x + dir * 28f, f.y + 52f, dir * 600f, 0f, dmg, Color(0xFF38BDF8), 20f, 2.0f))
                    dealS28Dmg(slot, tSlot, fighters, dmg, texts, particles, nextId, "UZUHIKO -${dmg.toInt()}", Color(0xFF38BDF8))
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(slowTimer = max(it.slowTimer, 3.0f)) }
                }
                2 -> {
                    val dest = (t.x - dir * 48f).coerceIn(WORLD_MIN_X, WORLD_MAX_X)
                    fighters[slot] = (fighters[slot] ?: f).copy(x = dest)
                    dealS28Dmg(slot, tSlot, fighters, 190f * skillMult, texts, particles, nextId, "HIRAISHIN KATANA -190", Color(0xFFF472B6))
                }
                3 -> {
                    projectiles.add(ArenaProjectile(nextId(), ProjectileKind.VANISHING_RASENGAN, slot, f.team, f.x + dir * 28f, f.y + 52f, dir * 760f, 0f, 180f * skillMult, Color(0xFF60A5FA), 14f, 2.0f))
                    dealS28Dmg(slot, tSlot, fighters, 180f * skillMult, texts, particles, nextId, "RASENGAN HILANG -180", Color(0xFF93C5FD), isRanged = true, cannotDodge = true)
                }
            }
            // 29. SARADA
            CharacterId.SARADA -> when (skillSlot) {
                1 -> {
                    dealS28Dmg(slot, tSlot, fighters, 210f * skillMult, texts, particles, nextId, "CHIDORI -210", Color(0xFF38BDF8))
                    applyStunOrBossSlow(tSlot, fighters, 1.0f, 1.5f, texts, particles, nextId)
                }
                2 -> {
                    dealS28Dmg(slot, tSlot, fighters, 230f * skillMult, texts, particles, nextId, "SHANNARO -230", Color(0xFFFF6B6B), knockVx = dir * 320f)
                    for (es in fighters.indices) {
                        if (es == tSlot) continue
                        val o = fighters[es] ?: continue
                        if (!o.isDead && o.team != f.team && abs(o.x - t.x) < 150f) dealS28Dmg(slot, es, fighters, 120f * skillMult, texts, particles, nextId, "GEMA -120", Color(0xFFFF6B6B))
                    }
                }
                3 -> {
                    projectiles.add(ArenaProjectile(nextId(), ProjectileKind.FIRE_SHURIKEN, slot, f.team, f.x + dir * 28f, f.y + 52f, dir * 700f, 0f, 180f * skillMult, Color(0xFFFB923C), 16f, 2.0f))
                    dealS28Dmg(slot, tSlot, fighters, 180f * skillMult, texts, particles, nextId, "SHURIKEN API -180", Color(0xFFFB923C), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = applyDotSafe(it, burnDur = 3.0f) }
                }
            }
            // 30. MITSUKI
            CharacterId.MITSUKI -> when (skillSlot) {
                1 -> {
                    val isSage = f.s28ModeKind == "MITSUKI_SAGE" && f.s28ModeTimer > 0f
                    val dmg = (if (isSage) 280f else 180f) * skillMult
                    dealS28Dmg(slot, tSlot, fighters, dmg, texts, particles, nextId, if (isSage) "NAGA ULAR -${dmg.toInt()}" else "TANGAN ULAR -${dmg.toInt()}", Color(0xFF99F6E4))
                    fighters[tSlot]?.let { fighters[tSlot] = applyDotSafe(it, poisonDur = 3.0f) }
                }
                2 -> {
                    dealS28Dmg(slot, tSlot, fighters, 200f * skillMult, texts, particles, nextId, "PETIR UNGU -200", Color(0xFFC084FC), isRanged = true)
                    applyStunOrBossSlow(tSlot, fighters, 1.0f, 1.5f, texts, particles, nextId)
                }
                3 -> {
                    spawnSummonNoStack(clones, f, "MITSUKI_SNAKE", "Kloning Ular", 200f, 6.0f, 60f, Color(0xFF14B8A6), nextId)
                    texts.add(FloatingText(nextId(), "KLONING ULAR!", f.x, f.y + 138f, Color(0xFF99F6E4), 1.0f))
                }
            }
            // 31. KAWAKI
            CharacterId.KAWAKI -> when (skillSlot) {
                1 -> dealS28Dmg(slot, tSlot, fighters, 200f * skillMult, texts, particles, nextId, "TANGAN SENJATA -200", Color(0xFFEF4444))
                2 -> {
                    projectiles.add(ArenaProjectile(nextId(), ProjectileKind.DAIKOKUTEN_CUBE, slot, f.team, t.x, 260f, 0f, -640f, 240f * skillMult, Color(0xFF111827), 28f, 1.2f))
                    dealS28Dmg(slot, tSlot, fighters, 240f * skillMult, texts, particles, nextId, "DAIKOKUTEN -240", Color(0xFFEF4444), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(slowTimer = max(it.slowTimer, 3.0f)) }
                }
                3 -> {
                    projectiles.add(ArenaProjectile(nextId(), ProjectileKind.BLACK_ROD, slot, f.team, f.x + dir * 28f, f.y + 52f, dir * 740f, 0f, 190f * skillMult, Color(0xFF09090B), 12f, 2.0f))
                    dealS28Dmg(slot, tSlot, fighters, 190f * skillMult, texts, particles, nextId, "TONGKAT HITAM -190", Color(0xFFEF4444), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(s28NoSkillTimer = max(it.s28NoSkillTimer, 3.0f)) }
                }
            }
            // 32. HIMAWARI
            CharacterId.HIMAWARI -> when (skillSlot) {
                1 -> {
                    dealS28Dmg(slot, tSlot, fighters, 170f * skillMult, texts, particles, nextId, "JUKEN -170", Color(0xFFFDE047))
                    drainEnergy(tSlot, slot, fighters, 20f, false)
                }
                2 -> {
                    val isKurama = f.s28ModeKind == "HIMAWARI_KURAMA" && f.s28ModeTimer > 0f
                    val dmg = (if (isKurama) 330f else 230f) * skillMult
                    dealS28Dmg(slot, tSlot, fighters, dmg, texts, particles, nextId, "BOLA BIJUU -${dmg.toInt()}", Color(0xFFFB923C), isRanged = true, knockVx = dir * 320f)
                }
                3 -> {
                    fighters[slot] = NewEightHeroesKit.addGenericShield(fighters[slot] ?: f, 250f, 5.0f)
                    fighters.getOrNull(allySlot)?.let {
                        if (!it.isDead && it.team == f.team) fighters[allySlot] = NewEightHeroesKit.addGenericShield(it, 250f, 5.0f)
                    }
                    texts.add(FloatingText(nextId(), "PERISAI KURAMA 250!", f.x, f.y + 142f, Color(0xFFFDE047), 1.0f))
                }
            }
            // 33. SHISUI
            CharacterId.SHISUI -> when (skillSlot) {
                1 -> {
                    repeat(3) { dealS28Dmg(slot, tSlot, fighters, 70f * skillMult, texts, particles, nextId, "SHUNSHIN -70", Color(0xFF34D399)) }
                }
                2 -> {
                    dealS28Dmg(slot, tSlot, fighters, 190f * skillMult, texts, particles, nextId, "API UCHIHA -190", Color(0xFFFB923C), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = applyDotSafe(it, burnDur = 3.0f) }
                }
                3 -> {
                    if (isGenjutsuImmune(t)) {
                        texts.add(FloatingText(nextId(), "KEBAL GENJUTSU!", t.x, t.y + 135f, GoldCoin, 0.9f))
                    } else if (isBoss(t)) {
                        applyStunOrBossSlow(tSlot, fighters, 1.5f, 1.5f, texts, particles, nextId, isGenjutsu = true)
                    } else {
                        val hasEnemyAlly = fighters.any { it != null && !it.isDead && it.team == t.team && it.slot != tSlot }
                        if (hasEnemyAlly) {
                            fighters[tSlot] = t.copy(mindControlledTimer = 3.0f, mindControlledBySlot = slot)
                            texts.add(FloatingText(nextId(), "KOTOAMATSUKAMI!", t.x, t.y + 142f, Color(0xFF34D399), 1.1f))
                        } else {
                            dealS28Dmg(slot, tSlot, fighters, 120f * skillMult, texts, particles, nextId, "KOTO -120", Color(0xFF34D399))
                            fighters[tSlot]?.let { fighters[tSlot] = it.copy(stunTimer = max(it.stunTimer, 3.0f)) }
                        }
                    }
                }
            }
            // 34. KILLER BEE
            CharacterId.KILLER_BEE -> when (skillSlot) {
                1 -> dealS28Dmg(slot, tSlot, fighters, 230f * skillMult, texts, particles, nextId, "7 PEDANG -230", Color(0xFFFACC15))
                2 -> {
                    val isHachibi = f.s28ModeKind == "BEE_HACHIBI" && f.s28ModeTimer > 0f
                    val dmg = (if (isHachibi) 320f else 220f) * skillMult
                    dealS28Dmg(slot, tSlot, fighters, dmg, texts, particles, nextId, if (isHachibi) "BOLA BIJUU -${dmg.toInt()}" else "LARIAT -${dmg.toInt()}", Color(0xFF38BDF8), knockVx = dir * 380f)
                }
                3 -> {
                    projectiles.add(ArenaProjectile(nextId(), ProjectileKind.INK_BLAST, slot, f.team, f.x + dir * 28f, f.y + 52f, dir * 650f, 0f, 150f * skillMult, Color(0xFF0F172A), 20f, 2.0f))
                    dealS28Dmg(slot, tSlot, fighters, 150f * skillMult, texts, particles, nextId, "TINTA GURITA -150", Color(0xFF94A3B8), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(blindTimer = max(it.blindTimer, 3.0f)) }
                }
            }
            // 35. TEMARI
            CharacterId.TEMARI -> when (skillSlot) {
                1 -> {
                    projectiles.add(ArenaProjectile(nextId(), ProjectileKind.WIND_FAN_WAVE, slot, f.team, f.x + dir * 32f, f.y + 52f, dir * 680f, 0f, 180f * skillMult, Color(0xFF4ADE80), 22f, 2.0f))
                    dealS28Dmg(slot, tSlot, fighters, 180f * skillMult, texts, particles, nextId, "KIPAS ANGIN -180", Color(0xFF4ADE80), isRanged = true, knockVx = dir * 340f)
                }
                2 -> {
                    dealS28Dmg(slot, tSlot, fighters, 220f * skillMult, texts, particles, nextId, "TORNADO -220", Color(0xFF86EFAC), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(slowTimer = max(it.slowTimer, 3.0f)) }
                    for (es in fighters.indices) {
                        if (es == tSlot) continue
                        val o = fighters[es] ?: continue
                        if (!o.isDead && o.team != f.team && abs(o.x - t.x) < 160f) {
                            dealS28Dmg(slot, es, fighters, 220f * skillMult, texts, particles, nextId, "TORNADO -220", Color(0xFF86EFAC), isRanged = true)
                            fighters[es]?.let { fighters[es] = it.copy(slowTimer = max(it.slowTimer, 3.0f)) }
                        }
                    }
                }
                3 -> {
                    dealS28Dmg(slot, tSlot, fighters, 200f * skillMult, texts, particles, nextId, "JARING ANGIN -200", Color(0xFF4ADE80), isRanged = true)
                    fighters[tSlot]?.let { fighters[tSlot] = applyDotSafe(it, bleedDur = 3.0f, bleedDps = 20f) }
                }
            }
            CharacterId.EZA -> when (skillSlot) {
                1 -> if (abs(t.x - f.x) < 190f) {
                    dealS28Dmg(slot, tSlot, fighters, 150f * skillMult, texts, particles, nextId, "CAKAR -150", Color(0xFFB388FF))
                }
                2 -> {
                    fighters[slot] = f.copy(x = t.x - dir * 60f)
                    dealS28Dmg(slot, tSlot, fighters, 90f * skillMult, texts, particles, nextId, "LANGKAH -90", Color(0xFFB388FF))
                    fighters[tSlot]?.let { fighters[tSlot] = it.copy(slowTimer = max(it.slowTimer, 2.0f)) }
                }
                else -> dealS28Dmg(slot, tSlot, fighters, 165f * skillMult, texts, particles, nextId, "BOLA ROH -165", Color(0xFFB388FF), isRanged = true)
            }
            else -> return false
        }
        return true
    }

    /**
     * Handles Ultimates for all 28 Shippuden/Boruto heroes!
     */
    fun handleUltimate(
        slot: Int,
        fighters: Array<FighterState?>,
        clones: MutableList<CloneEntity>,
        projectiles: MutableList<ArenaProjectile>,
        beams: MutableList<BeamEffect>,
        particles: MutableList<Particle>,
        texts: MutableList<FloatingText>,
        nextId: () -> Int
    ): Boolean {
        val f = fighters.getOrNull(slot) ?: return false
        if (f.characterId !in HERO_SET) return false
        val tSlot = nearestEnemySlot(slot, fighters) ?: return true
        val t = fighters[tSlot] ?: return true
        val dir = if (t.x >= f.x) 1 else -1
        val allySlot = allySlotOf(slot)

        when (f.characterId) {
            CharacterId.EZA -> {
                dealS28Dmg(slot, tSlot, fighters, 300f, texts, particles, nextId, "BERLUTUT! -300", Color(0xFFB388FF), isUltimate = true)
                applyStunOrBossSlow(tSlot, fighters, 1.5f, 1.0f, texts, particles, nextId)
            }
            CharacterId.TOBIRAMA -> {
                dealS28Dmg(slot, tSlot, fighters, 380f, texts, particles, nextId, "GOJO KIBAKU -380!", Color(0xFF60A5FA), isUltimate = true, isExplosion = true)
                applyStunOrBossSlow(tSlot, fighters, 1.5f, 1.0f, texts, particles, nextId)
            }
            CharacterId.MINATO -> {
                dealS28Dmg(slot, tSlot, fighters, 400f, texts, particles, nextId, "SHIKI FUJIN -400!", Color(0xFFFACC15), isUltimate = true)
                drainEnergy(tSlot, slot, fighters, 50f, false)
                for (es in fighters.indices) {
                    if (es == tSlot) continue
                    val o = fighters[es] ?: continue
                    if (!o.isDead && o.team != f.team && abs(o.x - t.x) < 160f) dealS28Dmg(slot, es, fighters, 150f, texts, particles, nextId, "RASENGAN -150", Color(0xFFFACC15), isUltimate = true)
                }
            }
            CharacterId.JIRAIYA -> {
                dealS28Dmg(slot, tSlot, fighters, 250f, texts, particles, nextId, "GAMABUNTA -250!", Color(0xFFFB923C), isUltimate = true)
                fighters[slot] = (fighters[slot] ?: f).copy(s28ModeKind = "JIRAIYA_SAGE", s28ModeTimer = 10.0f, s28BuffDmgPct = 0.40f, s28ModeHealPerSec = 25f, s28ModeTickAcc = 0f)
            }
            CharacterId.TSUNADE -> {
                fighters[slot] = (fighters[slot] ?: f).copy(
                    s28ModeKind = "TSUNADE_BYAKUGOU", s28ModeTimer = 10.0f,
                    s28ModeHealPerSec = 60f, s28ModeTickAcc = 0f,
                    s28ImmortalOneHpTimer = 10.0f, s28StoredChakra = 0f
                )
                texts.add(FloatingText(nextId(), "BYAKUGOU PENUH!", f.x, f.y + 150f, Color(0xFF4ADE80), 1.3f))
            }
            CharacterId.OROCHIMARU -> {
                dealS28Dmg(slot, tSlot, fighters, 380f, texts, particles, nextId, "EDO HOKAGE -380!", Color(0xFFD8B4FE), isUltimate = true)
                if (isBoss(t)) fighters[tSlot]?.let { fighters[tSlot] = it.copy(slowTimer = max(it.slowTimer, 2.0f)) }
                else fighters[tSlot]?.let { fighters[tSlot] = it.copy(rootTimer = max(it.rootTimer, 2.0f)) }
            }
            CharacterId.ITACHI -> {
                fighters[slot] = (fighters[slot] ?: f).copy(s28SusanooRedTimer = max(f.s28SusanooRedTimer, 3.0f), s28YasakaVfxTimer = 1.6f)
                repeat(3) { i ->
                    projectiles.add(ArenaProjectile(nextId(), ProjectileKind.YASAKA_MAGATAMA, slot, f.team, f.x + dir * (36f + i * 24f), f.y + 82f, dir * 700f, 0f, 130f, Color(0xFFFF2E63), 18f, 1.8f))
                }
                dealS28Dmg(slot, tSlot, fighters, 390f, texts, particles, nextId, "YASAKA MAGATAMA -390!", Color(0xFFFF2E63), isUltimate = true, isRanged = true)
                fighters[tSlot]?.let { fighters[tSlot] = applyDotSafe(it, burnDur = 3.0f, amaterasu = true) }
                for (es in fighters.indices) {
                    if (es == tSlot) continue
                    val o = fighters[es] ?: continue
                    if (!o.isDead && o.team != f.team && abs(o.x - t.x) < 170f) dealS28Dmg(slot, es, fighters, 180f, texts, particles, nextId, "YASAKA -180", Color(0xFFFF2E63), isUltimate = true, isRanged = true)
                }
            }
            CharacterId.PAIN -> {
                fighters[slot] = (fighters[slot] ?: f).copy(s28ChibakuVfxTimer = 2.2f)
                dealS28Dmg(slot, tSlot, fighters, 400f, texts, particles, nextId, "CHIBAKU TENSEI -400!", Color(0xFFC084FC), isUltimate = true)
                applyStunOrBossSlow(tSlot, fighters, 2.0f, 3.0f, texts, particles, nextId)
            }
            CharacterId.KONAN -> {
                dealS28Dmg(slot, tSlot, fighters, 390f, texts, particles, nextId, "LAUTAN BOM -390!", Color(0xFF93C5FD), isUltimate = true, isExplosion = true)
                for (es in fighters.indices) {
                    if (es == tSlot) continue
                    val o = fighters[es] ?: continue
                    if (!o.isDead && o.team != f.team) dealS28Dmg(slot, es, fighters, 320f, texts, particles, nextId, "LAUTAN BOM -320!", Color(0xFF93C5FD), isUltimate = true, isExplosion = true)
                }
            }
            CharacterId.KISAME -> {
                val bonus = t.energy.coerceAtMost(120f)
                val total = 380f + bonus
                dealS28Dmg(slot, tSlot, fighters, total, texts, particles, nextId, "DAIKODAN -${total.toInt()}!", Color(0xFF38BDF8), isUltimate = true, isRanged = true)
                fighters[tSlot]?.let { fighters[tSlot] = it.copy(energy = 0f) }
            }
            CharacterId.DEIDARA -> {
                for (es in fighters.indices) {
                    val o = fighters[es] ?: continue
                    if (o.isDead || o.team == f.team || o.s28FlyTimer > 0f || o.banishTimer > 0f || o.kamuiHideTimer > 0f) continue
                    dealS28Dmg(slot, es, fighters, 400f, texts, particles, nextId, "C4 KARURA -400!", Color(0xFFFDE047), isUltimate = true, isExplosion = true)
                    fighters[es]?.let { fighters[es] = applyDotSafe(it, poisonDur = 4.0f) }
                }
            }
            CharacterId.HIDAN -> {
                val marked = t.s28RitualMarkTimer > 0f && t.s28RitualBySlot == slot
                val dmg = if (marked) 500f else 420f
                fighters[slot] = applySafeSelfDmg(fighters[slot] ?: f, 200f, minHp = 1f)
                dealS28Dmg(slot, tSlot, fighters, dmg, texts, particles, nextId, "JASHIN -${dmg.toInt()}!", Color(0xFFDC2626), isUltimate = true)
            }
            CharacterId.KAKUZU -> {
                val lostHearts = (5 - f.s28HeartsLeft).coerceIn(0, 4)
                val dmg = (420f - lostHearts * 40f).coerceAtLeast(220f)
                dealS28Dmg(slot, tSlot, fighters, dmg, texts, particles, nextId, "5 TOPENG -${dmg.toInt()}!", Color(0xFFBEF264), isUltimate = true, isRanged = true)
            }
            CharacterId.SASORI -> {
                val enemyCount = fighters.count { it != null && !it.isDead && it.team != f.team }
                val dmg = if (enemyCount >= 2) 300f else 390f
                for (es in fighters.indices) {
                    val o = fighters[es] ?: continue
                    if (o.isDead || o.team == f.team) continue
                    dealS28Dmg(slot, es, fighters, dmg, texts, particles, nextId, "PASIR BESI -${dmg.toInt()}!", Color(0xFFFB7185), isUltimate = true)
                    fighters[es]?.let { fighters[es] = it.copy(rootTimer = max(it.rootTimer, 2.0f)) }
                }
            }
            CharacterId.GAARA -> {
                dealS28Dmg(slot, tSlot, fighters, 410f, texts, particles, nextId, "PEMAKAMAN PASIR -410!", Color(0xFFFCD34D), isUltimate = true)
                applyStunOrBossSlow(tSlot, fighters, 2.0f, 3.0f, texts, particles, nextId)
            }
            CharacterId.ROCK_LEE -> {
                dealS28Dmg(slot, tSlot, fighters, 400f, texts, particles, nextId, "ASAKUJAKU -400!", Color(0xFFFB923C), isUltimate = true)
                fighters[slot] = applySafeSelfDmg(fighters[slot] ?: f, 100f, minHp = 1f)
            }
            CharacterId.NEJI -> {
                dealS28Dmg(slot, tSlot, fighters, 400f, texts, particles, nextId, "128 TELAPAK -400!", Color(0xFFE2E8F0), isUltimate = true, piercesShield = true)
                fighters[tSlot]?.let {
                    fighters[tSlot] = it.copy(
                        s28NoSkillTimer = if (isBoss(it)) it.s28NoSkillTimer else 4.0f,
                        s28NoUltTimer = if (isBoss(it)) 3.0f else 4.0f
                    )
                }
            }
            CharacterId.HINATA -> {
                dealS28Dmg(slot, tSlot, fighters, 390f, texts, particles, nextId, "SINGA RAKSASA -390!", Color(0xFF818CF8), isUltimate = true)
                fighters[tSlot]?.let { fighters[tSlot] = it.copy(energy = 0f) }
                fighters.getOrNull(allySlot)?.let {
                    if (!it.isDead && it.team == f.team) fighters[allySlot] = NewEightHeroesKit.healSafe(it, 200f)
                }
            }
            CharacterId.SHIKAMARU -> {
                for (es in fighters.indices) {
                    val o = fighters[es] ?: continue
                    if (o.isDead || o.team == f.team) continue
                    if (es == tSlot || abs(o.x - t.x) < 170f) {
                        dealS28Dmg(slot, es, fighters, 380f, texts, particles, nextId, "JEBAKAN BAYANGAN -380!", Color(0xFF94A3B8), isUltimate = true)
                        if (isBoss(o)) fighters[es]?.let { fighters[es] = it.copy(slowTimer = max(it.slowTimer, 3.0f)) }
                        else fighters[es]?.let { fighters[es] = it.copy(s28ShadowBindTimer = 3.0f, rootTimer = max(it.rootTimer, 3.0f)) }
                    }
                }
            }
            CharacterId.MIGHT_GUY -> {
                fighters[slot] = (fighters[slot] ?: f).copy(s28GuyDragonVfxTimer = 2.0f)
                dealS28Dmg(slot, tSlot, fighters, 500f, texts, particles, nextId, "YAGAI -500!", Color(0xFFEF4444), isUltimate = true, knockVx = dir * 480f)
                fighters[slot] = (fighters[slot] ?: f).copy(hp = 50f.coerceAtMost(f.hp), stunTimer = 3.0f, s28ModeKind = "GUY_EXHAUST", s28ModeTimer = 3.0f)
            }
            CharacterId.KAGUYA -> {
                val enemyCount = fighters.count { it != null && !it.isDead && it.team != f.team }
                val dmg = if (enemyCount >= 2) 350f else 450f
                for (es in fighters.indices) {
                    val o = fighters[es] ?: continue
                    if (o.isDead || o.team == f.team) continue
                    dealS28Dmg(slot, es, fighters, dmg, texts, particles, nextId, "BOLA HITAM -${dmg.toInt()}!", Color(0xFFC084FC), isUltimate = true, isRanged = true)
                    fighters[es]?.let { fighters[es] = it.copy(energy = 0f) }
                }
            }
            CharacterId.BORUTO -> {
                dealS28Dmg(slot, tSlot, fighters, 200f, texts, particles, nextId, "KARMA PENUH -200!", Color(0xFFF472B6), isUltimate = true)
                fighters[slot] = (fighters[slot] ?: f).copy(s28ModeKind = "BORUTO_KARMA", s28ModeTimer = 8.0f, s28BuffDmgPct = 0.40f, s28ModeHealPerSec = 25f, s28ModeTickAcc = 0f)
            }
            CharacterId.SARADA -> {
                fighters[slot] = (fighters[slot] ?: f).copy(s28OhirumeVfxTimer = 2.2f)
                dealS28Dmg(slot, tSlot, fighters, 400f, texts, particles, nextId, "OHIRUME -400!", Color(0xFFFF2E63), isUltimate = true, isRanged = true)
                applyStunOrBossSlow(tSlot, fighters, 2.5f, 3.0f, texts, particles, nextId)
            }
            CharacterId.MITSUKI -> {
                dealS28Dmg(slot, tSlot, fighters, 180f, texts, particles, nextId, "SAGE ULAR -180!", Color(0xFF99F6E4), isUltimate = true)
                fighters[slot] = (fighters[slot] ?: f).copy(s28ModeKind = "MITSUKI_SAGE", s28ModeTimer = 10.0f, s28BuffDmgPct = 0.40f, s28ModeTickAcc = 0f)
            }
            CharacterId.KAWAKI -> {
                dealS28Dmg(slot, tSlot, fighters, 220f, texts, particles, nextId, "KARMA PENUH -220!", Color(0xFFEF4444), isUltimate = true)
                fighters[slot] = (fighters[slot] ?: f).copy(s28ModeKind = "KAWAKI_KARMA", s28ModeTimer = 10.0f, s28BuffDmgPct = 0.45f, s28DmgReducePct = 0.30f, s28DmgReduceTimer = 10.0f)
            }
            CharacterId.HIMAWARI -> {
                dealS28Dmg(slot, tSlot, fighters, 190f, texts, particles, nextId, "MODE KURAMA -190!", Color(0xFFFDE047), isUltimate = true)
                fighters[slot] = (fighters[slot] ?: f).copy(s28ModeKind = "HIMAWARI_KURAMA", s28ModeTimer = 10.0f, s28BuffDmgPct = 0.40f, s28ModeHealPerSec = 40f, s28ModeTickAcc = 0f)
            }
            CharacterId.SHISUI -> {
                fighters[slot] = (fighters[slot] ?: f).copy(s28SusanooGreenTimer = 3.2f)
                dealS28Dmg(slot, tSlot, fighters, 390f, texts, particles, nextId, "SUSANOO HIJAU -390!", Color(0xFF34D399), isUltimate = true)
                applyStunOrBossSlow(tSlot, fighters, 2.5f, 2.5f, texts, particles, nextId, isGenjutsu = true)
            }
            CharacterId.KILLER_BEE -> {
                dealS28Dmg(slot, tSlot, fighters, 180f, texts, particles, nextId, "MODE HACHIBI -180!", Color(0xFF38BDF8), isUltimate = true, knockVx = dir * 320f)
                val boosted = (fighters[slot] ?: f).copy(s28ModeKind = "BEE_HACHIBI", s28ModeTimer = 8.0f, s28BuffDmgPct = 0.40f)
                fighters[slot] = NewEightHeroesKit.addGenericShield(boosted, 300f, 8.0f)
            }
            CharacterId.TEMARI -> {
                val enemyCount = fighters.count { it != null && !it.isDead && it.team != f.team }
                val dmg = if (enemyCount >= 2) 330f else 400f
                for (es in fighters.indices) {
                    val o = fighters[es] ?: continue
                    if (o.isDead || o.team == f.team) continue
                    dealS28Dmg(slot, es, fighters, dmg, texts, particles, nextId, "KIRIKIRI MAI -${dmg.toInt()}!", Color(0xFF4ADE80), isUltimate = true, isRanged = true)
                }
            }
            else -> return false
        }
        return true
    }

    /**
     * AI helper so bots properly trigger follow-up teleports, Tsunade heal, Hidan ritual, and avoid stuck Gaara ball.
     */
    fun pickSmartAiSkill(bot: FighterState, target: FighterState, dist: Float): BattleInput? {
        if (bot.characterId !in HERO_SET || bot.s28NoSkillTimer > 0f) return null
        if (bot.s28ModeKind == "GAARA_BALL" && bot.s28ModeTimer > 0f && bot.hp > bot.maxHp * 0.65f) {
            return BattleInput(skill3Pressed = true)
        }
        if ((bot.characterId == CharacterId.TOBIRAMA || bot.characterId == CharacterId.MINATO) && bot.s28HiraishinPendingTimer > 0f && bot.skill2Cooldown <= 0f) {
            return BattleInput(skill2Pressed = true)
        }
        if (bot.characterId == CharacterId.TSUNADE && bot.hp < bot.maxHp * 0.65f && bot.s28StoredChakra >= 120f && bot.skill3Cooldown <= 0f) {
            return BattleInput(skill3Pressed = true)
        }
        if (bot.characterId == CharacterId.HIDAN && target.s28RitualMarkTimer > 0f && bot.skill3Cooldown <= 0f) {
            return BattleInput(skill3Pressed = true)
        }
        return null
    }
}
