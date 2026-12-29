package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object GameData {

    const val GACHA_COST = 300
    const val DUPLICATE_REFUND = 150
    const val MAX_STAT_LEVEL = 20
    const val XP_PER_LEVEL = 100

    fun upgradeCost(currentLevel: Int): Int = currentLevel * 200

    val redeemCodes: Map<String, Int> = mapOf(
        "KONOHA" to 5000,
        "SHINOBI777" to 10000,
        "HOKAGEOP" to 25000
    )

    // Cheat codes BUKASEMUA & EZAGAS strictly preserved!
    val cheatCodes: Set<String> = setOf(
        "BUKASEMUA",
        "LEVELMAX",
        "EZAGAS",
        "SKINSEMUA",
        "RAHASIA"
    )

    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun weekKey(): String {
        val cal = Calendar.getInstance()
        return "${cal.get(Calendar.YEAR)}-W${cal.get(Calendar.WEEK_OF_YEAR)}"
    }

    fun pickDailyMissions(dateKey: String): List<MissionType> {
        val pool = MissionType.entries.filter { !it.isWeekly }
        val rng = Random(dateKey.hashCode())
        return pool.shuffled(rng).take(3)
    }

    private fun slotHero(
        id: CharacterId,
        name: String,
        title: String,
        weapon: String,
        primary: Color,
        glow: Color,
        element: String,
        maxHp: Int = 1100,
        dmgMult: Float = 1.0f,
        spdMult: Float = 1.05f,
        jmpMult: Float = 1.05f
    ): CharacterDef = CharacterDef(
        id = id,
        name = name,
        spiritName = title,
        weaponName = weapon,
        roleSummary = "HP $maxHp • Slot Ninja — Skill lengkap menyusul",
        ultimateName = "SEGERA HADIR",
        ultimateDesc = "Skill lengkap akan segera ditambahkan.",
        skills = listOf(
            SkillDef(1, "Segera Hadir", 0f, "Menunggu detail skill resmi"),
            SkillDef(2, "Segera Hadir", 0f, "Menunggu detail skill resmi"),
            SkillDef(3, "Segera Hadir", 0f, "Menunggu detail skill resmi")
        ),
        maxHp = maxHp,
        damageMultiplier = dmgMult,
        speedMultiplier = spdMult,
        jumpMultiplier = jmpMult,
        blockDamageFactor = 0.45f,
        healPerSec = 0f,
        isPlayable = true,
        primaryColor = primary,
        glowColor = glow,
        portraitRes = R.drawable.img_konoha_icon_1798463467024,
        isCollab = true,
        element = element,
        passiveName = "Segera Hadir",
        passiveDesc = "Pasif akan diisi sesuai daftar skill resmi."
    )

    // === EXACT 35 FINAL NINJA HEROES (7 preserved complete + 28 ready slots) ===
    val characters: List<CharacterDef> = listOf(
        // 1. NARUTO (PRESERVED 100%)
        CharacterDef(
            id = CharacterId.NARUTO,
            name = "Naruto",
            spiritName = "Mode Kurama Perang Shinobi",
            weaponName = "Bijuu Rasengan",
            roleSummary = "COLLAB • HP 1100 • Bunshin & Kurama Kuning",
            ultimateName = "KURAMA CENGKERAM",
            ultimateDesc = "Tangan Kurama mencengkeram musuh 2.5 dtk + bunshin memukuli total 340!",
            skills = listOf(
                SkillDef(1, "Rasengan", 4.0f, "90 dmg (+30/bunshin, maks 150) • Bijuu 130-190"),
                SkillDef(2, "Kage Bunshin", 7.0f, "Panggil 2 bunshin 250 HP (isi yg mati saja)"),
                SkillDef(3, "Mode Bijuu", 7.0f, "Chakra kuning 5 dtk: spd/dmg +20%, def +15%")
            ),
            maxHp = 1100, damageMultiplier = 1.0f, speedMultiplier = 1.18f, jumpMultiplier = 1.18f,
            blockDamageFactor = 0.45f, healPerSec = 0f, isPlayable = true,
            primaryColor = Color(0xFFFFB703), glowColor = Color(0xFFFFEA00), portraitRes = R.drawable.img_konoha_icon_1798463467024, isCollab = true,
            element = "WIND",
            passiveName = "Kage Otomatis",
            passiveDesc = "Tiap 12 dtk membuat 1 bunshin darah 100 (maks 1 dari pasif)."
        ),
        // 2. SASUKE (PRESERVED 100%)
        CharacterDef(
            id = CharacterId.SASUKE,
            name = "Sasuke",
            spiritName = "Rinnegan Perang Shinobi",
            weaponName = "Jubah Susanoo & Kusanagi",
            roleSummary = "COLLAB • HP 1100 • Susanoo & Amaterasu",
            ultimateName = "SUSANOO SEMPURNA",
            ultimateDesc = "Susanoo raksasa menebas pedang lurus jauh total 340 (bisa dilompati)!",
            skills = listOf(
                SkillDef(1, "Jubah Susanoo", 6.0f, "Tulang ungu 3 hit/6 dtk: def +25%, atk +20%"),
                SkillDef(2, "Amaterasu", 6.0f, "Api hitam 20 dmg/dtk 4 dtk (total 80)"),
                SkillDef(3, "Tukar Amaterasu", 7.0f, "Tukar tempat + 70 dmg & bakar 10/dtk 3 dtk")
            ),
            maxHp = 1100, damageMultiplier = 1.02f, speedMultiplier = 1.22f, jumpMultiplier = 1.16f,
            blockDamageFactor = 0.45f, healPerSec = 0f, isPlayable = true,
            primaryColor = Color(0xFF4F46E5), glowColor = Color(0xFFC084FC), portraitRes = R.drawable.img_konoha_icon_1798463467024, isCollab = true,
            element = "LIGHTNING",
            passiveName = "Tanda Sharingan",
            passiveDesc = "Musuh kena skill ditandai; pukulan berikutnya +20 dmg (CD 6 dtk)."
        ),
        // 3. SAKURA (PRESERVED 100%)
        CharacterDef(
            id = CharacterId.SAKURA,
            name = "Sakura",
            spiritName = "Byakugou Perang Shinobi",
            weaponName = "Tinju Byakugou",
            roleSummary = "COLLAB • HP 1100 • Penyembuh & Dorong Jauh",
            ultimateName = "KATSUYU",
            ultimateDesc = "Siput raksasa sembur asam total 300 + sembuh Sakura & rekan 100!",
            skills = listOf(
                SkillDef(1, "Tanah Retak", 5.0f, "110 dmg terpental + lambat 30% 2 dtk"),
                SkillDef(2, "Sembuhin", 7.0f, "Pulih diri 100 + rekan 70 (sendiri 120)"),
                SkillDef(3, "Pukulan Sakura", 6.0f, "Maju pukul 160 terpental (+30 nabrak tembok)")
            ),
            maxHp = 1100, damageMultiplier = 1.0f, speedMultiplier = 1.08f, jumpMultiplier = 1.10f,
            blockDamageFactor = 0.4f, healPerSec = 0f, isPlayable = true,
            primaryColor = Color(0xFFEC4899), glowColor = Color(0xFFFF9BD2), portraitRes = R.drawable.img_konoha_icon_1798463467024, isCollab = true,
            element = "SAKURA",
            passiveName = "Tanda Byakugou",
            passiveDesc = "Mukul kena 4x pulih 30 darah; pukulan jarak dekat mendorong lebih jauh."
        ),
        // 4. KAKASHI (PRESERVED 100%)
        CharacterDef(
            id = CharacterId.KAKASHI,
            name = "Kakashi",
            spiritName = "Susanoo Kamui",
            weaponName = "Raikiri & Sharingan",
            roleSummary = "HP 1150 • Copy Ninja, Kamui & Upgrade 12 dtk",
            ultimateName = "SUSANOO KAKASHI",
            ultimateDesc = "Kamui Shuriken 380 dmg + slow 70%, upgrade Skill 1-3 selama 12 dtk!",
            skills = listOf(
                SkillDef(1, "Raikiri", 4.0f, "200 dmg+stun 1 dtk (Upg: 260 tembus perisai)"),
                SkillDef(2, "Anjing Ninja", 7.0f, "120 dmg+ikat 2 dtk (Upg: 180 stun keras 3 dtk)"),
                SkillDef(3, "Kamui", 7.0f, "Sedot 2.5 dtk, 180 dmg (Upg: 3.5 dtk, 250 AoE)")
            ),
            maxHp = 1150, damageMultiplier = 1.02f, speedMultiplier = 1.12f, jumpMultiplier = 1.10f,
            blockDamageFactor = 0.44f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF15803D), glowColor = Color(0xFF38BDF8), portraitRes = R.drawable.img_konoha_icon_1798463467024,
            element = "LIGHTNING",
            passiveName = "Copy Ninja",
            passiveDesc = "Salin skill S1-S3 musuh yang dipakai ke arah Kakashi (+20% dmg)!"
        ),
        // 5. OBITO (PRESERVED 100%)
        CharacterDef(
            id = CharacterId.OBITO,
            name = "Obito",
            spiritName = "Pohon Shinju",
            weaponName = "Kamui & Zetsu",
            roleSummary = "HP 1150 • Kabur Kamui 3x, Sedot Chakra & Zetsu",
            ultimateName = "POHON SHINJU",
            ultimateDesc = "7 dtk akar 50 dmg/dtk + slow 40%, sedot habis chakra jadi sembuh (maks 400 HP)!",
            skills = listOf(
                SkillDef(1, "Kamui Sedot", 5.0f, "150 dmg + sedot 40% chakra (atau 150 HP)"),
                SkillDef(2, "Zetsu Putih", 6.0f, "80 self-dmg, panggil Zetsu 150 HP (tap lagi: serap)"),
                SkillDef(3, "Bakufu Ranbu", 5.0f, "Api pusaran 180 dmg + bakar 30/dtk (3 dtk)")
            ),
            maxHp = 1150, damageMultiplier = 1.02f, speedMultiplier = 1.08f, jumpMultiplier = 1.08f,
            blockDamageFactor = 0.44f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFFEA580C), glowColor = Color(0xFFFF2E63), portraitRes = R.drawable.img_konoha_icon_1798463467024,
            element = "FIRE",
            passiveName = "Kamui Kabur",
            passiveDesc = "3x/match: stun/mati/HP<50 kabur 1.5 dtk, bersih efek, perisai 100 & +30% dmg."
        ),
        // 6. MADARA (PRESERVED 100%)
        CharacterDef(
            id = CharacterId.MADARA,
            name = "Madara",
            spiritName = "Susanoo Biru",
            weaponName = "Kipas Gunbai",
            roleSummary = "HP 1250 • Sel Hashirama, Susanoo & Juubi",
            ultimateName = "JINCHURIKI JUUBI",
            ultimateDesc = "Mugen Tsukuyomi tidur 3.5 dtk + kosong chakra! Mode Juubi 12 dtk (+40% dmg, 35 HP/dtk).",
            skills = listOf(
                SkillDef(1, "Akar / Gudodama", 5.0f, "180 dmg+ikat 1.5 dtk (Juubi: 220 tembus perisai)"),
                SkillDef(2, "Kloning Kayu", 6.0f, "Kloning 250 HP, 70/hit + Susanoo kecil -40% dmg"),
                SkillDef(3, "Susanoo Biru", 6.0f, "6 dtk: dmg masuk -40%, pukulan biasa +40%")
            ),
            maxHp = 1250, damageMultiplier = 1.04f, speedMultiplier = 1.0f, jumpMultiplier = 1.04f,
            blockDamageFactor = 0.38f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFFB91C1C), glowColor = Color(0xFF3B82F6), portraitRes = R.drawable.img_konoha_icon_1798463467024,
            element = "SHADOW",
            passiveName = "Sel Hashirama",
            passiveDesc = "Chakra +2%/dtk & sembuh 12 HP/dtk terus-menerus."
        ),
        // 7. HASHIRAMA (PRESERVED 100%)
        CharacterDef(
            id = CharacterId.HASHIRAMA,
            name = "Hashirama",
            spiritName = "Seribu Tangan Buddha",
            weaponName = "Mokuton Sage",
            roleSummary = "HP 1200 • Kebal Genjutsu, Penekan Juubi & Buddha",
            ultimateName = "SERIBU TANGAN BUDDHA",
            ultimateDesc = "350 dmg bertubi-tubi tembus Susanoo/perisai + Sage Mode 10 dtk!",
            skills = listOf(
                SkillDef(1, "Hutan Kayu", 6.0f, "140 dmg+ikat 1.5 dtk (Sage: 180 dmg, 2 dtk)"),
                SkillDef(2, "Naga Kayu", 7.0f, "130 dmg+sedot 20% chakra+potong mode 3 dtk!"),
                SkillDef(3, "Golem Kayu", 9.0f, "Tameng 250 HP, 60/hit (Sage: 350 HP, 80/hit)")
            ),
            maxHp = 1200, damageMultiplier = 1.03f, speedMultiplier = 1.02f, jumpMultiplier = 1.05f,
            blockDamageFactor = 0.40f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF991B1B), glowColor = Color(0xFFD97706), portraitRes = R.drawable.img_konoha_icon_1798463467024,
            element = "NATURE",
            passiveName = "Sel Asli & Kebal Genjutsu",
            passiveDesc = "Sembuh 20 HP/dtk, chakra +1.5%/dtk, kebal Mugen Tsukuyomi & tidur."
        ),
        // === 28 SHINOBI LENGKAP (8..35) — 7 CORE HEROES UNTOUCHED ===
        CharacterDef(
            id = CharacterId.TOBIRAMA, name = "Tobirama", spiritName = "Hokage Kedua • Senju",
            weaponName = "Suidanha & Hiraishin", roleSummary = "HP 1100 • Sensor, Air, Teleport & Kibaku",
            ultimateName = "EDO GOJO KIBAKU", ultimateDesc = "Edo meledak di samping musuh 380 dmg + stun 1.5 dtk (bos 1 dtk).",
            skills = listOf(
                SkillDef(1, "Suidanha", 4.0f, "Semburan air 170, dorong & lambat 30% 2 dtk"),
                SkillDef(2, "Hiraishin", 7.0f, "Kunai tanda 80 (6 dtk); tap lagi teleport 180"),
                SkillDef(3, "Kibaku Fuda", 8.0f, "Meledak stlh 2 dtk 240 dmg (2v2 dekat 120)")
            ),
            maxHp = 1100, damageMultiplier = 1.0f, speedMultiplier = 1.12f, jumpMultiplier = 1.08f,
            blockDamageFactor = 0.44f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF1D4ED8), glowColor = Color(0xFF60A5FA),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "WATER",
            passiveName = "Sensor", passiveDesc = "Lihat musuh sembunyi; habis musuh teleport pukul +30% (CD 5 dtk)."
        ),
        CharacterDef(
            id = CharacterId.MINATO, name = "Minato", spiritName = "Kilat Kuning Konoha",
            weaponName = "Kunai Hiraishin", roleSummary = "HP 1100 • Teleport Kilat & Rasengan",
            ultimateName = "SHIKI FUJIN RASENGAN", ultimateDesc = "400 dmg, kurangi Chakra musuh 50% (2v2 dekat 150).",
            skills = listOf(
                SkillDef(1, "Rasengan", 4.0f, "190 pental (bertanda Hiraishin jadi 240)"),
                SkillDef(2, "Kunai Hiraishin", 5.0f, "3 kunai x60 + tanda 6 dtk; tap lagi teleport"),
                SkillDef(3, "Hiraishin Lv.2", 7.0f, "Teleport atas 220, stun 1 dtk, tembus perisai")
            ),
            maxHp = 1100, damageMultiplier = 1.0f, speedMultiplier = 1.22f, jumpMultiplier = 1.14f,
            blockDamageFactor = 0.45f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFFFACC15), glowColor = Color(0xFFFEF08A),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "LIGHTNING",
            passiveName = "Kilat Kuning", passiveDesc = "Habis teleport pukul +40% & kebal lambat 3 dtk; kabur stun (CD 10 dtk)."
        ),
        CharacterDef(
            id = CharacterId.JIRAIYA, name = "Jiraiya", spiritName = "Sannin Kodok Myoboku",
            weaponName = "Gulungan & Hari Jizo", roleSummary = "HP 1200 • Energi Alam, Katak & Sage Mode",
            ultimateName = "SAGE GAMABUNTA", ultimateDesc = "Timpa 250 + Sage 10 dtk (+40% dmg, +25 HP/dtk, S1 300).",
            skills = listOf(
                SkillDef(1, "Rasengan", 5.0f, "200 dmg pental jauh (Sage: 300)"),
                SkillDef(2, "Katak Myoboku", 8.0f, "Summon 8 dtk 300 HP: timpa 90/3 dtk + lambat 40%"),
                SkillDef(3, "Rambut Jarum", 7.0f, "4 dtk dmg -40% & pantul 40 saat dipukul dekat")
            ),
            maxHp = 1200, damageMultiplier = 1.0f, speedMultiplier = 1.04f, jumpMultiplier = 1.08f,
            blockDamageFactor = 0.42f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFFDC2626), glowColor = Color(0xFFFB923C),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "FIRE",
            passiveName = "Energi Alam", passiveDesc = "Tiap skill +1 tumpuk (maks 3); di 3 tumpuk skill berikutnya +50%."
        ),
        CharacterDef(
            id = CharacterId.TSUNADE, name = "Tsunade", spiritName = "Hokage Kelima • Byakugou",
            weaponName = "Tinju Chakra Byakugou", roleSummary = "HP 1200 • Simpan Chakra, Katsuyu & Kebal",
            ultimateName = "BYAKUGOU PENUH", ultimateDesc = "10 dtk: +60 HP/dtk, pukul +50%, kebal stun, tahan 1 HP.",
            skills = listOf(
                SkillDef(1, "Pukulan Chakra", 4.0f, "210 dmg, stun 1 dtk (2v2 dekat 120)"),
                SkillDef(2, "Katsuyu", 9.0f, "Summon 350 HP: asam 80/3 dtk + sembuh 40/dtk"),
                SkillDef(3, "Sembuh Byakugou", 8.0f, "Sembuh sebesar simpanan chakra (0-400)")
            ),
            maxHp = 1200, damageMultiplier = 1.0f, speedMultiplier = 1.04f, jumpMultiplier = 1.06f,
            blockDamageFactor = 0.42f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF16A34A), glowColor = Color(0xFF86EFAC),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "NATURE",
            passiveName = "Byakugou", passiveDesc = "Simpan 20% damage masuk jadi chakra sembuh (maks 400)."
        ),
        CharacterDef(
            id = CharacterId.OROCHIMARU, name = "Orochimaru", spiritName = "Sannin Ular Legenda",
            weaponName = "Pedang Kusanagi", roleSummary = "HP 1150 • Ganti Kulit, Manda & Edo Tensei",
            ultimateName = "EDO TENSEI HOKAGE", ultimateDesc = "Edo Hashirama & Tobirama 380 dmg, ikat akar 2 dtk (bos lambat 50%).",
            skills = listOf(
                SkillDef(1, "Ular Mulut", 5.0f, "160 dmg + racun 25/dtk selama 4 dtk"),
                SkillDef(2, "Manda", 9.0f, "Summon 350 HP: gigit 100/3 dtk + lambat 30%"),
                SkillDef(3, "Kusanagi", 6.0f, "200 dmg tembus perisai + berdarah 20/dtk 3 dtk")
            ),
            maxHp = 1150, damageMultiplier = 1.0f, speedMultiplier = 1.08f, jumpMultiplier = 1.08f,
            blockDamageFactor = 0.44f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF6B21A8), glowColor = Color(0xFFD8B4FE),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "SHADOW",
            passiveName = "Ganti Kulit", passiveDesc = "1x saat HP <300: bersih efek negatif & sembuh 250 HP."
        ),
        CharacterDef(
            id = CharacterId.ITACHI, name = "Itachi", spiritName = "Mangekyou Uchiha • Akatsuki",
            weaponName = "Amaterasu & Susanoo Merah", roleSummary = "HP 1100 • Genjutsu, Api Hitam & Totsuka",
            ultimateName = "YASAKA MAGATAMA", ultimateDesc = "Susanoo lempar 3 bola merah 390 + bakar 30/dtk 3 dtk (2v2 180).",
            skills = listOf(
                SkillDef(1, "Amaterasu", 7.0f, "Mata berdarah: 120 + api hitam 35/dtk 4 dtk"),
                SkillDef(2, "Tsukuyomi", 8.0f, "Layar bulan merah: 150, ikat 2 dtk (bos lambat 50%)"),
                SkillDef(3, "Susanoo Merah", 8.0f, "5 dtk: dmg masuk -50%, pukulan +50 dmg")
            ),
            maxHp = 1100, damageMultiplier = 1.0f, speedMultiplier = 1.14f, jumpMultiplier = 1.10f,
            blockDamageFactor = 0.43f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFFB91C1C), glowColor = Color(0xFFFF2E63),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "FIRE",
            passiveName = "Genjutsu Mata", passiveDesc = "Dipukul dari depan: serangan musuh meleset 30% selama 3 dtk (CD 6)."
        ),
        CharacterDef(
            id = CharacterId.PAIN, name = "Pain", spiritName = "Enam Jalan Rinnegan",
            weaponName = "Shinra Tensei & Tongkat", roleSummary = "HP 1200 • Tolak/Tarik & Chibaku Tensei",
            ultimateName = "CHIBAKU TENSEI", ultimateDesc = "Bola gravitasi raksasa 400 dmg, stun 2 dtk (bos lambat 50% 3 dtk).",
            skills = listOf(
                SkillDef(1, "Shinra Tensei", 6.0f, "Dorong terpental musuh dekat 180 dmg"),
                SkillDef(2, "Bansho Tenin", 7.0f, "Tarik musuh mendekat 100 dmg + stun 1 dtk"),
                SkillDef(3, "Hewan Rinnegan", 9.0f, "Summon anjing 8 dtk 300 HP: gigit 90/3 dtk")
            ),
            maxHp = 1200, damageMultiplier = 1.0f, speedMultiplier = 1.04f, jumpMultiplier = 1.08f,
            blockDamageFactor = 0.42f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFFEA580C), glowColor = Color(0xFFC084FC),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "SHADOW",
            passiveName = "Enam Jalan", passiveDesc = "Tiap skill memanggil 1 Pain lain memukul 50 dmg."
        ),
        CharacterDef(
            id = CharacterId.KONAN, name = "Konan", spiritName = "Malaikat Kertas Ame",
            weaponName = "Origami Peledak", roleSummary = "HP 1050 • Terbang & Lautan Kertas Bom",
            ultimateName = "LAUTAN KERTAS BOM", ultimateDesc = "390 dmg (2v2 dua musuh 320 masing-masing).",
            skills = listOf(
                SkillDef(1, "Shuriken Kertas", 4.0f, "Lempar shuriken origami total 170 dmg"),
                SkillDef(2, "Kertas Peledak", 7.0f, "Meledak 2 dtk: 230 dmg (dekat 110)"),
                SkillDef(3, "Sayap Kertas", 8.0f, "Terbang 4 dtk: kebal pukul dekat, skill +30%")
            ),
            maxHp = 1050, damageMultiplier = 1.0f, speedMultiplier = 1.12f, jumpMultiplier = 1.15f,
            blockDamageFactor = 0.46f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF2563EB), glowColor = Color(0xFF93C5FD),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "WIND",
            passiveName = "Badan Kertas", passiveDesc = "20% serangan non-ulti musuh meleset."
        ),
        CharacterDef(
            id = CharacterId.KISAME, name = "Kisame", spiritName = "Monster Kabut • Samehada",
            weaponName = "Pedang Samehada", roleSummary = "HP 1250 • Sedot Chakra & Hiu Raksasa",
            ultimateName = "DAIKODAN", ultimateDesc = "380 dmg + bonus Chakra musuh (maks +120), kosongkan Chakra musuh.",
            skills = listOf(
                SkillDef(1, "Tebas Samehada", 5.0f, "200 dmg, sedot 20% Chakra musuh"),
                SkillDef(2, "Hiu Air", 6.0f, "3 hiu total 180 dmg + lambat 30% 2 dtk"),
                SkillDef(3, "Kubah Air", 9.0f, "6 dtk: lambat 50%, sedot 5% Chakra & +30 HP/dtk")
            ),
            maxHp = 1250, damageMultiplier = 1.0f, speedMultiplier = 1.04f, jumpMultiplier = 1.04f,
            blockDamageFactor = 0.40f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF0369A1), glowColor = Color(0xFF38BDF8),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "WATER",
            passiveName = "Samehada", passiveDesc = "Pukulan sedot 5% Chakra musuh & sembuh 20 HP."
        ),
        CharacterDef(
            id = CharacterId.DEIDARA, name = "Deidara", spiritName = "Seniman Ledakan Iwa",
            weaponName = "Tanah Liat C1-C4", roleSummary = "HP 1050 • Bom, Naga Tanah Liat & C4",
            ultimateName = "C4 KARURA", ultimateDesc = "400 dmg + racun bom 25/dtk 4 dtk (tak kena yg terbang).",
            skills = listOf(
                SkillDef(1, "Burung Peledak", 4.0f, "Ledakan tanah liat 170 dmg"),
                SkillDef(2, "Laba-laba Peledak", 7.0f, "Jebakan 6 dtk: 200 dmg + lambat 40% 2 dtk"),
                SkillDef(3, "Naga Tanah Liat", 9.0f, "Summon 8 dtk 280 HP: bom 80/3 dtk")
            ),
            maxHp = 1050, damageMultiplier = 1.0f, speedMultiplier = 1.12f, jumpMultiplier = 1.12f,
            blockDamageFactor = 0.46f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFFD97706), glowColor = Color(0xFFFDE047),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "EARTH",
            passiveName = "Seni Ledakan", passiveDesc = "Tiap ledakan kena: +10% dmg ledakan (maks +30%, reset stun)."
        ),
        CharacterDef(
            id = CharacterId.HIDAN, name = "Hidan", spiritName = "Pengikut Abadi Jashin",
            weaponName = "Sabit Tiga Bilah", roleSummary = "HP 1200 • Abadi 1 HP & Ritual Kutukan",
            ultimateName = "PERSEMBAHAN JASHIN", ultimateDesc = "Self 200 dmg; musuh 420 (bertanda 500). Tak mati kena ulti sendiri.",
            skills = listOf(
                SkillDef(1, "Sabit Jashin", 5.0f, "170 dmg, tarik musuh mendekat"),
                SkillDef(2, "Ambil Darah", 8.0f, "120 dmg + tanda ritual 8 dtk"),
                SkillDef(3, "Ritual Kutukan", 8.0f, "Butuh tanda: self 150, musuh bertanda 300")
            ),
            maxHp = 1200, damageMultiplier = 1.0f, speedMultiplier = 1.08f, jumpMultiplier = 1.06f,
            blockDamageFactor = 0.44f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF991B1B), glowColor = Color(0xFFFCA5A5),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "SHADOW",
            passiveName = "Abadi", passiveDesc = "Tahan di 1 HP dari damage biasa; mati hanya kena ulti saat <100 HP."
        ),
        CharacterDef(
            id = CharacterId.KAKUZU, name = "Kakuzu", spiritName = "Lima Jantung Abadi",
            weaponName = "Jiongu & Topeng Elemen", roleSummary = "HP 1250 • 5 Jantung (Bangkit 4x)",
            ultimateName = "LIMA TOPENG", ultimateDesc = "420 dmg (-40 untuk tiap jantung yang hancur).",
            skills = listOf(
                SkillDef(1, "Benang Hitam", 5.0f, "180 dmg + ikat gerak 1.5 dtk"),
                SkillDef(2, "Topeng Api Angin", 7.0f, "220 dmg + bakar 25/dtk 3 dtk"),
                SkillDef(3, "Topeng Petir Air", 7.0f, "200 dmg + stun petir 1 dtk")
            ),
            maxHp = 1250, damageMultiplier = 1.0f, speedMultiplier = 1.04f, jumpMultiplier = 1.04f,
            blockDamageFactor = 0.40f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF3F6212), glowColor = Color(0xFFBEF264),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "EARTH",
            passiveName = "5 Jantung", passiveDesc = "HP habis: 1 jantung pecah bangkit 400 HP (maks 4x)."
        ),
        CharacterDef(
            id = CharacterId.SASORI, name = "Sasori", spiritName = "Pasir Merah • Boneka",
            weaponName = "Pasir Besi & Hiruko", roleSummary = "HP 1100 • Kebal Racun/Bakar & Boneka",
            ultimateName = "PASIR BESI DUNIA", ultimateDesc = "390 dmg, ikat 2 dtk (2v2 dua musuh 300 masing-masing).",
            skills = listOf(
                SkillDef(1, "Pasir Besi", 5.0f, "180 dmg + racun 20/dtk 4 dtk"),
                SkillDef(2, "100 Boneka", 9.0f, "Summon 3 boneka (150 HP): pukul 50/3 dtk"),
                SkillDef(3, "Ekor Kalajengking", 6.0f, "190 dmg + racun 30/dtk 3 dtk")
            ),
            maxHp = 1100, damageMultiplier = 1.0f, speedMultiplier = 1.08f, jumpMultiplier = 1.06f,
            blockDamageFactor = 0.43f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF7F1D1D), glowColor = Color(0xFFFB7185),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "POISON",
            passiveName = "Badan Boneka", passiveDesc = "Kebal racun & bakar; 1x HP <200 sembuh 200 HP."
        ),
        CharacterDef(
            id = CharacterId.GAARA, name = "Gaara", spiritName = "Kazekage Kelima • Suna",
            weaponName = "Labu Pasir Chakra", roleSummary = "HP 1150 • Perisai Pasir & Pemakaman",
            ultimateName = "PEMAKAMAN PASIR", ultimateDesc = "410 dmg, stun 2 dtk (bos lambat 60% 3 dtk).",
            skills = listOf(
                SkillDef(1, "Pasir Menangkap", 6.0f, "150 dmg, ikat gerak 2 dtk"),
                SkillDef(2, "Hujan Pasir", 5.0f, "180 dmg + lambat 40% 3 dtk"),
                SkillDef(3, "Bola Pasir", 9.0f, "4 dtk kebal dmg (tak gerak; tap lagi keluar)")
            ),
            maxHp = 1150, damageMultiplier = 1.0f, speedMultiplier = 1.04f, jumpMultiplier = 1.06f,
            blockDamageFactor = 0.38f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFFB45309), glowColor = Color(0xFFFCD34D),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "EARTH",
            passiveName = "Pasir Melindungi", passiveDesc = "Damage masuk -25%; tiap 8 dtk 1 serangan jadi 0."
        ),
        CharacterDef(
            id = CharacterId.ROCK_LEE, name = "Rock Lee", spiritName = "Ahli Taijutsu Konoha",
            weaponName = "Tinju & Delapan Gerbang", roleSummary = "HP 1150 • Cepat, Lepas Pemberat & Asakujaku",
            ultimateName = "GERBANG 6 ASAKUJAKU", ultimateDesc = "400 dmg api tinju; Lee kena 100 dmg diri sendiri.",
            skills = listOf(
                SkillDef(1, "Senpuu", 4.0f, "Tendangan putar 180 dmg pental"),
                SkillDef(2, "Teratai Depan", 7.0f, "230 dmg + stun 1 dtk"),
                SkillDef(3, "Lepas Pemberat", 10.0f, "6 dtk: spd/pukul +50%, hindar 20%")
            ),
            maxHp = 1150, damageMultiplier = 1.0f, speedMultiplier = 1.20f, jumpMultiplier = 1.15f,
            blockDamageFactor = 0.44f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF15803D), glowColor = Color(0xFF4ADE80),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "WIND",
            passiveName = "Taijutsu", passiveDesc = "Chakra dari pukulan 2x lebih cepat, pukulan biasa +30%."
        ),
        CharacterDef(
            id = CharacterId.NEJI, name = "Neji", spiritName = "Jenius Klan Hyuga",
            weaponName = "Byakugan & Juken", roleSummary = "HP 1100 • Tembus Perisai & Kunci Skill",
            ultimateName = "128 TELAPAK KAITEN", ultimateDesc = "400 dmg; kunci skill & ulti 4 dtk (bos no-ulti 3 dtk).",
            skills = listOf(
                SkillDef(1, "Juken", 4.0f, "170 dmg, kurangi Chakra musuh 15%"),
                SkillDef(2, "Kaiten", 7.0f, "3 dtk dmg -70%, pental dekat 100 dmg"),
                SkillDef(3, "64 Telapak", 8.0f, "240 dmg, kunci skill musuh 3 dtk")
            ),
            maxHp = 1100, damageMultiplier = 1.0f, speedMultiplier = 1.14f, jumpMultiplier = 1.10f,
            blockDamageFactor = 0.42f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF475569), glowColor = Color(0xFFE2E8F0),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "WIND",
            passiveName = "Byakugan", passiveDesc = "Pukulan tembus perisai & lihat musuh yang sembunyi."
        ),
        CharacterDef(
            id = CharacterId.HINATA, name = "Hinata", spiritName = "Putri Byakugan Hyuga",
            weaponName = "Tinju Singa Kembar", roleSummary = "HP 1100 • Sedot Chakra & Pelindung Tim",
            ultimateName = "SINGA KEMBAR RAKSASA", ultimateDesc = "390 dmg, kosongkan Chakra musuh, teman sembuh 200 HP.",
            skills = listOf(
                SkillDef(1, "Juken", 4.0f, "160 dmg + lambat 30% 2 dtk"),
                SkillDef(2, "Singa Kembar", 7.0f, "220 dmg + sedot 20% Chakra musuh"),
                SkillDef(3, "Kaiten Pelindung", 8.0f, "3 dtk dmg Hinata & teman -50%")
            ),
            maxHp = 1100, damageMultiplier = 1.0f, speedMultiplier = 1.10f, jumpMultiplier = 1.10f,
            blockDamageFactor = 0.42f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF4338CA), glowColor = Color(0xFFC7D2FE),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "LIGHT",
            passiveName = "Tekad", passiveDesc = "HP <40%: damage +40% & sembuh 15 HP/dtk."
        ),
        CharacterDef(
            id = CharacterId.SHIKAMARU, name = "Shikamaru", spiritName = "Ahli Strategi Nara",
            weaponName = "Jutsu Bayangan", roleSummary = "HP 1050 • 200 IQ & Ikat Bayangan",
            ultimateName = "JEBAKAN BAYANGAN", ultimateDesc = "380 dmg, ikat 3 dtk (2v2 kena dua musuh berdekatan).",
            skills = listOf(
                SkillDef(1, "Bayangan Menangkap", 6.0f, "100 dmg, ikat total 2 dtk (bos lambat 60%)"),
                SkillDef(2, "Bayangan Menusuk", 5.0f, "190 dmg (terikat bayangan jadi 260)"),
                SkillDef(3, "Pisau Bayangan", 8.0f, "140 dmg, ikat gerak 3 dtk")
            ),
            maxHp = 1050, damageMultiplier = 1.0f, speedMultiplier = 1.06f, jumpMultiplier = 1.06f,
            blockDamageFactor = 0.44f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF1E293B), glowColor = Color(0xFF94A3B8),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "SHADOW",
            passiveName = "200 IQ", passiveDesc = "Habis musuh skill: skill musuh berikutnya -30% dmg (CD 6)."
        ),
        CharacterDef(
            id = CharacterId.MIGHT_GUY, name = "Might Guy", spiritName = "Binatang Buas Konoha",
            weaponName = "Delapan Gerbang", roleSummary = "HP 1200 • Hirudora & Yagai 500 Dmg",
            ultimateName = "GERBANG 8 YAGAI", ultimateDesc = "500 dmg naga merah! Stlh itu HP sisa 50 & kaku 3 dtk.",
            skills = listOf(
                SkillDef(1, "Senpuu", 4.0f, "190 dmg pental jauh"),
                SkillDef(2, "Asakujaku", 7.0f, "240 dmg + bakar 20/dtk 3 dtk"),
                SkillDef(3, "Gerbang 7 Hirudora", 10.0f, "280 dmg pental (self 80 dmg)")
            ),
            maxHp = 1200, damageMultiplier = 1.02f, speedMultiplier = 1.18f, jumpMultiplier = 1.14f,
            blockDamageFactor = 0.42f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF166534), glowColor = Color(0xFFFB7185),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "FIRE",
            passiveName = "Semangat", passiveDesc = "Tiap kena pukul: dmg pukulan +5% (maks +40%, reset 5 dtk)."
        ),
        CharacterDef(
            id = CharacterId.KAGUYA, name = "Kaguya", spiritName = "Leluhur Chakra Otsutsuki",
            weaponName = "Tulang Abu & Dimensi", roleSummary = "HP 1300 • Dimensi Lava/Es & Bola Hitam",
            ultimateName = "BOLA HITAM RAKSASA", ultimateDesc = "450 dmg, kosong Chakra musuh (2v2 dua musuh 350).",
            skills = listOf(
                SkillDef(1, "Tulang Abu", 6.0f, "200 dmg + racun abu 30/dtk 3 dtk"),
                SkillDef(2, "Ganti Dimensi", 9.0f, "6 dtk: Lava 30/dtk atau Es lambat 50%"),
                SkillDef(3, "Rambut Jarum", 5.0f, "180 dmg + ikat 1.5 dtk")
            ),
            maxHp = 1300, damageMultiplier = 1.02f, speedMultiplier = 1.08f, jumpMultiplier = 1.14f,
            blockDamageFactor = 0.40f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF6D28D9), glowColor = Color(0xFFF1F5F9),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "SHADOW",
            passiveName = "Ibu Chakra", passiveDesc = "Chakra +2%/dtk & sembuh 15 HP/dtk terus-menerus."
        ),
        CharacterDef(
            id = CharacterId.BORUTO, name = "Boruto", spiritName = "Two Blue Vortex • Karma",
            weaponName = "Katana & Uzuhiko", roleSummary = "HP 1150 • Serap Karma, Uzuhiko & Hiraishin",
            ultimateName = "KARMA PENUH", ultimateDesc = "Pusaran 200 + 8 dtk (+40% dmg, +25 HP/dtk, S1 Uzuhiko 320).",
            skills = listOf(
                SkillDef(1, "Rasengan Uzuhiko", 6.0f, "220 dmg + lambat 60% 3 dtk (Ulti: 320)"),
                SkillDef(2, "Hiraishin", 6.0f, "Teleport tebas katana 190 dmg"),
                SkillDef(3, "Rasengan Hilang", 5.0f, "180 dmg, tak bisa dihindari")
            ),
            maxHp = 1150, damageMultiplier = 1.0f, speedMultiplier = 1.16f, jumpMultiplier = 1.12f,
            blockDamageFactor = 0.44f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF0284C7), glowColor = Color(0xFFF472B6),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "LIGHTNING",
            passiveName = "Karma", passiveDesc = "Serap skill musuh: dmg -50% & Chakra +20% (CD 6)."
        ),
        CharacterDef(
            id = CharacterId.SARADA, name = "Sarada", spiritName = "Uchiha • Mangekyou Ohirume",
            weaponName = "Chidori & Shuriken Api", roleSummary = "HP 1100 • Sharingan, Chidori & Ohirume",
            ultimateName = "MANGEKYO OHIRUME", ultimateDesc = "Lubang hitam 400 dmg, ikat 2.5 dtk (bos lambat 60% 3 dtk).",
            skills = listOf(
                SkillDef(1, "Chidori", 5.0f, "210 dmg + stun petir 1 dtk"),
                SkillDef(2, "Pukulan Sakura", 6.0f, "230 dmg pental (2v2 dekat 120)"),
                SkillDef(3, "Shuriken Api", 5.0f, "180 dmg + bakar 20/dtk 3 dtk")
            ),
            maxHp = 1100, damageMultiplier = 1.0f, speedMultiplier = 1.12f, jumpMultiplier = 1.10f,
            blockDamageFactor = 0.44f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFFDC2626), glowColor = Color(0xFFFF6B6B),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "FIRE",
            passiveName = "Sharingan", passiveDesc = "Hindar 20%; pukulan setelah menghindar +40% dmg."
        ),
        CharacterDef(
            id = CharacterId.MITSUKI, name = "Mitsuki", spiritName = "Sage Mode Ular Bulan",
            weaponName = "Petir Ungu & Ular", roleSummary = "HP 1100 • Kebal Racun, Sembuh & Sage Ular",
            ultimateName = "SAGE MODE ULAR", ultimateDesc = "Gelombang 180 + 10 dtk (+40% dmg, S1 Naga Ular 280).",
            skills = listOf(
                SkillDef(1, "Tangan Ular", 5.0f, "180 dmg + racun 25/dtk 3 dtk (Sage: 280)"),
                SkillDef(2, "Petir Ungu", 6.0f, "200 dmg + stun 1 dtk"),
                SkillDef(3, "Kloning Ular", 8.0f, "Summon 6 dtk 200 HP: pukul 60/3 dtk + racun")
            ),
            maxHp = 1100, damageMultiplier = 1.0f, speedMultiplier = 1.12f, jumpMultiplier = 1.12f,
            blockDamageFactor = 0.44f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF0D9488), glowColor = Color(0xFF99F6E4),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "LIGHTNING",
            passiveName = "Badan Buatan", passiveDesc = "Kebal racun & tiap pakai skill sembuh 30 HP."
        ),
        CharacterDef(
            id = CharacterId.KAWAKI, name = "Kawaki", spiritName = "Karma Isshiki • Daikokuten",
            weaponName = "Tongkat Hitam & Kubus", roleSummary = "HP 1200 • Serap Karma & Kunci Skill",
            ultimateName = "KARMA PENUH", ultimateDesc = "Ledakan 220 + 10 dtk bertanduk (+45% dmg, -30% dmg, sedot 10%).",
            skills = listOf(
                SkillDef(1, "Tangan Senjata", 5.0f, "Tebasan ilmiah 200 dmg"),
                SkillDef(2, "Kubus Daikokuten", 8.0f, "240 dmg + lambat 50% 3 dtk"),
                SkillDef(3, "Tongkat Hitam", 6.0f, "190 dmg, kunci skill musuh 3 dtk")
            ),
            maxHp = 1200, damageMultiplier = 1.0f, speedMultiplier = 1.10f, jumpMultiplier = 1.08f,
            blockDamageFactor = 0.42f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF1F2937), glowColor = Color(0xFFEF4444),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "SHADOW",
            passiveName = "Karma", passiveDesc = "Serap skill musuh: sembuh 80 HP & Chakra +15% (CD 6)."
        ),
        CharacterDef(
            id = CharacterId.HIMAWARI, name = "Himawari", spiritName = "Byakugan & Kurama Kecil",
            weaponName = "Juken & Bola Bijuu", roleSummary = "HP 1050 • Perisai Tim & Mode Kurama",
            ultimateName = "MODE KURAMA", ultimateDesc = "Gelombang 190 + 10 dtk (+40% dmg, +40 HP/dtk, S2 330).",
            skills = listOf(
                SkillDef(1, "Juken", 4.0f, "170 dmg, kurangi Chakra musuh 20%"),
                SkillDef(2, "Bola Bijuu Kecil", 7.0f, "230 dmg pental (Ulti: 330)"),
                SkillDef(3, "Perisai Kurama", 8.0f, "Perisai 250 HP selama 5 dtk (diri & teman)")
            ),
            maxHp = 1050, damageMultiplier = 1.0f, speedMultiplier = 1.12f, jumpMultiplier = 1.12f,
            blockDamageFactor = 0.45f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFFEC4899), glowColor = Color(0xFFFDE047),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "LIGHT",
            passiveName = "Kurama Kecil", passiveDesc = "HP <50%: sembuh 20 HP/dtk."
        ),
        CharacterDef(
            id = CharacterId.SHISUI, name = "Shisui", spiritName = "Uchiha Shunshin • Hijau",
            weaponName = "Tanto & Kotoamatsukami", roleSummary = "HP 1100 • Hindar 25% & Susanoo Hijau",
            ultimateName = "SUSANOO HIJAU", ultimateDesc = "Kotoamatsukami 390 dmg + genjutsu total 2.5 dtk.",
            skills = listOf(
                SkillDef(1, "Body Flicker", 4.0f, "Tebas kilat 3x total 210 dmg"),
                SkillDef(2, "Api Uchiha", 5.0f, "190 dmg + bakar 25/dtk 3 dtk"),
                SkillDef(3, "Kotoamatsukami Kecil", 10.0f, "Bingung 3 dtk (1v1: diam 3 dtk + 120; bos 1.5)")
            ),
            maxHp = 1100, damageMultiplier = 1.0f, speedMultiplier = 1.22f, jumpMultiplier = 1.14f,
            blockDamageFactor = 0.45f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF059669), glowColor = Color(0xFF34D399),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "FIRE",
            passiveName = "Shunshin", passiveDesc = "25% peluang menghindari serangan."
        ),
        CharacterDef(
            id = CharacterId.KILLER_BEE, name = "Killer Bee", spiritName = "Jinchuriki Ekor Delapan",
            weaponName = "Tujuh Pedang & Tinta", roleSummary = "HP 1200 • Kebal Genjutsu & Mode Hachibi",
            ultimateName = "MODE HACHIBI", ultimateDesc = "Pental 180 + 8 dtk (+40% dmg, perisai 300, S2 Bijuu 320).",
            skills = listOf(
                SkillDef(1, "7 Pedang", 5.0f, "Tebasan akrobatik total 230 dmg"),
                SkillDef(2, "Lariat", 6.0f, "220 dmg pental jauh (Hachibi: Bijuu 320)"),
                SkillDef(3, "Tinta Gurita", 7.0f, "150 dmg + buta 50% meleset 3 dtk")
            ),
            maxHp = 1200, damageMultiplier = 1.0f, speedMultiplier = 1.10f, jumpMultiplier = 1.08f,
            blockDamageFactor = 0.42f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFFCA8A04), glowColor = Color(0xFF38BDF8),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "LIGHTNING",
            passiveName = "Hachibi", passiveDesc = "Sembuh 18 HP/dtk & kebal semua genjutsu."
        ),
        CharacterDef(
            id = CharacterId.EZA, name = "Eza", spiritName = "Roh Serigala Bayangan",
            weaponName = "Cakar Bayangan", roleSummary = "HP 1000 • Cakar, Teleport & Rantai",
            ultimateName = "BERLUTUT!", ultimateDesc = "Rantai bayangan menghantam 300 dan membuat musuh stun 1.5 dtk.",
            skills = listOf(
                SkillDef(1, "Cakar Bayangan", 3.5f, "3 cakaran jarak dekat, total 150"),
                SkillDef(2, "Langkah Bayangan", 5.5f, "Teleport ke musuh, 90 dmg & slow"),
                SkillDef(3, "Bola Roh", 7.0f, "3 bola roh, total 165")
            ),
            maxHp = 1000, damageMultiplier = 1.0f, speedMultiplier = 1.05f, jumpMultiplier = 1.02f,
            blockDamageFactor = 0.5f, healPerSec = 0f, isPlayable = true,
            primaryColor = Color(0xFF7C3AED), glowColor = Color(0xFFB388FF),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "SHADOW",
            passiveName = "Tanpa Pasif", passiveDesc = "Mengandalkan kecepatan dan skill."
        ),
        CharacterDef(
            id = CharacterId.TEMARI, name = "Temari", spiritName = "Kunoichi Kipas Raksasa",
            weaponName = "Kipas Tiga Bulan", roleSummary = "HP 1100 • Kebal Jarak Jauh & Kirikiri Mai",
            ultimateName = "KIRIKIRI MAI", ultimateDesc = "Kamatari 400 dmg (2v2 dua musuh 330 masing-masing).",
            skills = listOf(
                SkillDef(1, "Kipas Angin", 4.0f, "180 dmg dorong mundur"),
                SkillDef(2, "Tornado", 7.0f, "220 dmg, lambat 40% 3 dtk (2v2 dua musuh)"),
                SkillDef(3, "Jaring Angin", 6.0f, "200 dmg + berdarah 20/dtk 3 dtk")
            ),
            maxHp = 1100, damageMultiplier = 1.0f, speedMultiplier = 1.08f, jumpMultiplier = 1.08f,
            blockDamageFactor = 0.44f, healPerSec = 0f, isPlayable = true, isCollab = true,
            primaryColor = Color(0xFF7C3AED), glowColor = Color(0xFF4ADE80),
            portraitRes = R.drawable.img_konoha_icon_1798463467024, element = "WIND",
            passiveName = "Angin", passiveDesc = "Damage serangan jarak jauh musuh ke Temari -30%."
        )
    )

    val storyStages: List<StoryStageDef> get() = StoryDialogData.chapters

    val playableCharacters: List<CharacterDef> get() = characters.filter { it.isPlayable }

    val selectableRegularCharacters: List<CharacterDef> get() = characters.filter { it.isPlayable && !it.isSecret }

    fun getCharacter(id: CharacterId): CharacterDef = characters.first { it.id == id }

    // Konoha-themed arenas backed by newly generated Hokage Rock artwork
    val arenas: List<ArenaDef> = listOf(
        ArenaDef(ArenaId.DESA_KONOHA, "Desa Konoha", "Pemandangan Hokage Rock di bawah langit cerah", 1, false, R.drawable.img_arena_konoha_1798463466682),
        ArenaDef(ArenaId.LAPANGAN_LATIHAN, "Lapangan Latihan 7", "Tiang latihan bisa hancur saat tarung!", 1, true, R.drawable.img_arena_konoha_1798463466682),
        ArenaDef(ArenaId.ATAP_HOKAGE, "Atap Menara Hokage", "Langit senja awan merah, arena bos final", 2, false, R.drawable.img_arena_konoha_sunset_1798463463799),
        ArenaDef(ArenaId.ARENA_CHUNIN, "Arena Ujian Chunin", "Panggung duel shinobi senja Konoha", 3, false, R.drawable.img_arena_konoha_sunset_1798463463799),
        ArenaDef(ArenaId.KONOHA_MALAM, "Konoha Malam", "Hokage Rock diterangi bulan purnama", 4, false, R.drawable.img_arena_konoha_night_1798463465957)
    )

    fun getArena(id: ArenaId): ArenaDef = arenas.first { it.id == id }

    val skins: List<SkinDef> = listOf(
        // === 7 Core Shinobi (Defaults + Ryo/Gacha Skins) ===
        SkinDef("naruto_default", CharacterId.NARUTO, "Naruto Asli", SkinRarity.COMMON, Color(0xFFFF7A00), Color(0xFF38BDF8), Color(0xFF60A5FA), isDefault = true),
        SkinDef("naruto_langka", CharacterId.NARUTO, "Naruto Sage Mode", SkinRarity.RARE, Color(0xFFFF5500), Color(0xFFB91C1C), Color(0xFFFACC15), Color(0xFFFDE047), unlockPriceCoins = 800),
        SkinDef("naruto_epik", CharacterId.NARUTO, "Naruto Mode Kurama", SkinRarity.EPIC, Color(0xFFFFB703), Color(0xFFFF6D00), Color(0xFFFFFFFF), Color(0xFFFEF08A), unlockPriceCoins = 1200),
        SkinDef("naruto_elite", CharacterId.NARUTO, "Naruto Rikudou", SkinRarity.ELITE, Color(0xFFFFE600), Color(0xFF38BDF8), Color(0xFFFFFFFF), Color(0xFFFFC93C)),

        SkinDef("sasuke_default", CharacterId.SASUKE, "Sasuke Asli", SkinRarity.COMMON, Color(0xFF9C42FF), Color(0xFF38BDF8), Color(0xFFFF2E63), isDefault = true),
        SkinDef("sasuke_langka", CharacterId.SASUKE, "Sasuke Akatsuki", SkinRarity.RARE, Color(0xFFEF4444), Color(0xFF111827), Color(0xFFFF2E63), Color(0xFFFCA5A5), unlockPriceCoins = 800),
        SkinDef("sasuke_epik", CharacterId.SASUKE, "Sasuke Rinnegan", SkinRarity.EPIC, Color(0xFFC084FC), Color(0xFF3B82F6), Color(0xFFE9D5FF), Color(0xFF93C5FD), unlockPriceCoins = 1200),
        SkinDef("sasuke_elite", CharacterId.SASUKE, "Sasuke Dewa Susanoo", SkinRarity.ELITE, Color(0xFF7C3AED), Color(0xFF00F5D4), Color(0xFFFF2E63), Color(0xFFFFC93C)),

        SkinDef("sakura_default", CharacterId.SAKURA, "Sakura Asli", SkinRarity.COMMON, Color(0xFFFF6BB5), Color(0xFFE11D48), Color(0xFF86EFAC), isDefault = true),
        SkinDef("sakura_musim_dingin", CharacterId.SAKURA, "Sakura Musim Dingin", SkinRarity.EPIC, Color(0xFF7DD3FC), Color(0xFFF472B6), Color(0xFFFFFFFF), Color(0xFFBAE6FD), unlockPriceCoins = 1200),
        SkinDef("sakura_langka", CharacterId.SAKURA, "Sakura Kelopak Merah", SkinRarity.RARE, Color(0xFFF43F5E), Color(0xFFFFCBD6), Color(0xFF86EFAC), Color(0xFFFDA4AF), unlockPriceCoins = 800),
        SkinDef("sakura_elite", CharacterId.SAKURA, "Sakura Dewi Byakugo", SkinRarity.ELITE, Color(0xFFFF2E93), Color(0xFF00F5D4), Color(0xFFFFFFFF), Color(0xFFFFC93C)),

        SkinDef("kakashi_default", CharacterId.KAKASHI, "Kakashi Asli", SkinRarity.COMMON, Color(0xFF15803D), Color(0xFF38BDF8), Color(0xFFFF2E63), isDefault = true),
        SkinDef("kakashi_anbu", CharacterId.KAKASHI, "Kakashi ANBU", SkinRarity.RARE, Color(0xFFE2E8F0), Color(0xFFEF4444), Color(0xFFFF2E63), Color(0xFF94A3B8), unlockPriceCoins = 1200),
        SkinDef("kakashi_hokage", CharacterId.KAKASHI, "Kakashi Hokage VI", SkinRarity.ELITE, Color(0xFF00F5D4), Color(0xFFFFFFFF), Color(0xFFFF2E63), Color(0xFFFACC15), achievementLabel = "Menang 25x / Gacha"),

        SkinDef("obito_default", CharacterId.OBITO, "Obito Asli", SkinRarity.COMMON, Color(0xFFEA580C), Color(0xFF111827), Color(0xFFFF2E63), isDefault = true),
        SkinDef("obito_putih", CharacterId.OBITO, "Obito Topeng Putih", SkinRarity.RARE, Color(0xFFE2E8F0), Color(0xFF7C3AED), Color(0xFFFF2E63), Color(0xFFC084FC), unlockPriceCoins = 1200),
        SkinDef("obito_juubi", CharacterId.OBITO, "Obito Rikudo", SkinRarity.ELITE, Color(0xFFF8FAFC), Color(0xFF09090B), Color(0xFFFACC15), Color(0xFF38BDF8), achievementLabel = "Tamat Cerita Bab 10 / Gacha"),

        SkinDef("madara_default", CharacterId.MADARA, "Madara Asli", SkinRarity.COMMON, Color(0xFFB91C1C), Color(0xFF3B82F6), Color(0xFFC084FC), isDefault = true),
        SkinDef("madara_edo", CharacterId.MADARA, "Madara Edo Tensei", SkinRarity.RARE, Color(0xFF475569), Color(0xFF9333EA), Color(0xFFC084FC), Color(0xFF60A5FA), unlockPriceCoins = 1200),
        SkinDef("madara_rikudo", CharacterId.MADARA, "Madara Dewa Bulan", SkinRarity.ELITE, Color(0xFFFFFFFF), Color(0xFFFF2E63), Color(0xFFFACC15), Color(0xFF38BDF8), achievementLabel = "Menang Boss Rush / Gacha"),

        SkinDef("hashirama_default", CharacterId.HASHIRAMA, "Hashirama Asli", SkinRarity.COMMON, Color(0xFF991B1B), Color(0xFF16A34A), Color(0xFFFACC15), isDefault = true),
        SkinDef("hashirama_emas", CharacterId.HASHIRAMA, "Hashirama Sage Emas", SkinRarity.RARE, Color(0xFFD97706), Color(0xFF15803D), Color(0xFFFDE047), Color(0xFF4ADE80), unlockPriceCoins = 1200),
        SkinDef("hashirama_dewa", CharacterId.HASHIRAMA, "Hashirama Dewa Shinobi", SkinRarity.ELITE, Color(0xFF10B981), Color(0xFFFFC93C), Color(0xFFFFFFFF), Color(0xFF86EFAC), achievementLabel = "Juara Turnamen 3x / Gacha"),

        // === 28 Shinobi Slot Defaults ===
        SkinDef("tobirama_default", CharacterId.TOBIRAMA, "Tobirama Asli", SkinRarity.COMMON, Color(0xFF1D4ED8), Color(0xFF60A5FA), Color(0xFFE0F2FE), isDefault = true),
        SkinDef("minato_default", CharacterId.MINATO, "Minato Asli", SkinRarity.COMMON, Color(0xFFFACC15), Color(0xFFFFFFFF), Color(0xFF38BDF8), isDefault = true),
        SkinDef("jiraiya_default", CharacterId.JIRAIYA, "Jiraiya Asli", SkinRarity.COMMON, Color(0xFFDC2626), Color(0xFFFB923C), Color(0xFFFFFFFF), isDefault = true),
        SkinDef("tsunade_default", CharacterId.TSUNADE, "Tsunade Asli", SkinRarity.COMMON, Color(0xFF16A34A), Color(0xFFFACC15), Color(0xFF86EFAC), isDefault = true),
        SkinDef("orochimaru_default", CharacterId.OROCHIMARU, "Orochimaru Asli", SkinRarity.COMMON, Color(0xFF6B21A8), Color(0xFFD8B4FE), Color(0xFFFDE047), isDefault = true),
        SkinDef("itachi_default", CharacterId.ITACHI, "Itachi Asli", SkinRarity.COMMON, Color(0xFFB91C1C), Color(0xFF111827), Color(0xFFFF2E63), isDefault = true),
        SkinDef("pain_default", CharacterId.PAIN, "Pain Asli", SkinRarity.COMMON, Color(0xFFEA580C), Color(0xFF111827), Color(0xFFC084FC), isDefault = true),
        SkinDef("konan_default", CharacterId.KONAN, "Konan Asli", SkinRarity.COMMON, Color(0xFF2563EB), Color(0xFFE2E8F0), Color(0xFF93C5FD), isDefault = true),
        SkinDef("kisame_default", CharacterId.KISAME, "Kisame Asli", SkinRarity.COMMON, Color(0xFF0369A1), Color(0xFF111827), Color(0xFF38BDF8), isDefault = true),
        SkinDef("deidara_default", CharacterId.DEIDARA, "Deidara Asli", SkinRarity.COMMON, Color(0xFFD97706), Color(0xFF111827), Color(0xFFFDE047), isDefault = true),
        SkinDef("hidan_default", CharacterId.HIDAN, "Hidan Asli", SkinRarity.COMMON, Color(0xFF991B1B), Color(0xFF111827), Color(0xFFFCA5A5), isDefault = true),
        SkinDef("kakuzu_default", CharacterId.KAKUZU, "Kakuzu Asli", SkinRarity.COMMON, Color(0xFF3F6212), Color(0xFF111827), Color(0xFFBEF264), isDefault = true),
        SkinDef("sasori_default", CharacterId.SASORI, "Sasori Asli", SkinRarity.COMMON, Color(0xFF7F1D1D), Color(0xFF111827), Color(0xFFFB7185), isDefault = true),
        SkinDef("gaara_default", CharacterId.GAARA, "Gaara Asli", SkinRarity.COMMON, Color(0xFFB45309), Color(0xFF7F1D1D), Color(0xFFFCD34D), isDefault = true),
        SkinDef("rock_lee_default", CharacterId.ROCK_LEE, "Rock Lee Asli", SkinRarity.COMMON, Color(0xFF15803D), Color(0xFFEF4444), Color(0xFF4ADE80), isDefault = true),
        SkinDef("neji_default", CharacterId.NEJI, "Neji Asli", SkinRarity.COMMON, Color(0xFF475569), Color(0xFFFFFFFF), Color(0xFFE2E8F0), isDefault = true),
        SkinDef("hinata_default", CharacterId.HINATA, "Hinata Asli", SkinRarity.COMMON, Color(0xFF4338CA), Color(0xFFDDD6FE), Color(0xFFFFFFFF), isDefault = true),
        SkinDef("shikamaru_default", CharacterId.SHIKAMARU, "Shikamaru Asli", SkinRarity.COMMON, Color(0xFF1E293B), Color(0xFF16A34A), Color(0xFF94A3B8), isDefault = true),
        SkinDef("might_guy_default", CharacterId.MIGHT_GUY, "Might Guy Asli", SkinRarity.COMMON, Color(0xFF166534), Color(0xFFEA580C), Color(0xFFFB7185), isDefault = true),
        SkinDef("kaguya_default", CharacterId.KAGUYA, "Kaguya Asli", SkinRarity.COMMON, Color(0xFF6D28D9), Color(0xFFF8FAFC), Color(0xFFFF2E63), isDefault = true),
        SkinDef("boruto_default", CharacterId.BORUTO, "Boruto Asli", SkinRarity.COMMON, Color(0xFF0284C7), Color(0xFF111827), Color(0xFFFACC15), isDefault = true),
        SkinDef("sarada_default", CharacterId.SARADA, "Sarada Asli", SkinRarity.COMMON, Color(0xFFDC2626), Color(0xFF111827), Color(0xFFFF2E63), isDefault = true),
        SkinDef("mitsuki_default", CharacterId.MITSUKI, "Mitsuki Asli", SkinRarity.COMMON, Color(0xFF0D9488), Color(0xFFE0F2FE), Color(0xFFFACC15), isDefault = true),
        SkinDef("kawaki_default", CharacterId.KAWAKI, "Kawaki Asli", SkinRarity.COMMON, Color(0xFF1F2937), Color(0xFFEF4444), Color(0xFF94A3B8), isDefault = true),
        SkinDef("himawari_default", CharacterId.HIMAWARI, "Himawari Asli", SkinRarity.COMMON, Color(0xFFEC4899), Color(0xFFFDE047), Color(0xFF38BDF8), isDefault = true),
        SkinDef("shisui_default", CharacterId.SHISUI, "Shisui Asli", SkinRarity.COMMON, Color(0xFF059669), Color(0xFF111827), Color(0xFFFF2E63), isDefault = true),
        SkinDef("killer_bee_default", CharacterId.KILLER_BEE, "Killer Bee Asli", SkinRarity.COMMON, Color(0xFFCA8A04), Color(0xFF1E293B), Color(0xFF38BDF8), isDefault = true),
        SkinDef("eza_default", CharacterId.EZA, "Eza Asli", SkinRarity.COMMON, Color(0xFF7C3AED), Color(0xFF0F172A), Color(0xFFB388FF), isDefault = true),
        SkinDef("temari_default", CharacterId.TEMARI, "Temari Asli", SkinRarity.COMMON, Color(0xFF7C3AED), Color(0xFF0F172A), Color(0xFF4ADE80), isDefault = true)
    )

    data class FusionInfo(
        val name: String,
        val tag: String,
        val skill3Name: String,
        val color1: Color,
        val color2: Color
    )

    fun buildFusionInfo(c1: CharacterId, c2: CharacterId): FusionInfo {
        val pair = setOf(c1, c2)
        val def1 = getCharacter(c1)
        val def2 = getCharacter(c2)
        return when {
            pair == setOf(CharacterId.NARUTO, CharacterId.SASUKE) ->
                FusionInfo("NARUKE (KURAMA SUSANOO)", "NARUTO_SASUKE", "Rasengan Amaterasu", Color(0xFFFFB703), Color(0xFF9333EA))
            pair == setOf(CharacterId.MADARA, CharacterId.HASHIRAMA) ->
                FusionInfo("MADARAMA (BUDDHA JUUBI)", "MADARA_HASHIRAMA", "Susanoo Buddha", Color(0xFF3B82F6), Color(0xFF16A34A))
            pair == setOf(CharacterId.OBITO, CharacterId.KAKASHI) ->
                FusionInfo("OBIKASHI (DUAL KAMUI)", "OBITO_KAKASHI", "Raikiri Kamui Ganda", Color(0xFFEA580C), Color(0xFF38BDF8))
            else -> {
                val n1 = def1.name.take(3).uppercase()
                val n2 = def2.name.takeLast(3).uppercase()
                FusionInfo("$n1$n2 FUSION", "AUTO", "Gabungan ${def1.element}", def1.primaryColor, def2.primaryColor)
            }
        }
    }

    val gachaPool: List<SkinDef>
        get() = skins.filter { !it.isDefault }

    fun getDefaultSkin(characterId: CharacterId): SkinDef =
        skins.first { it.characterId == characterId && it.isDefault }

    fun getSkin(skinId: String?, characterId: CharacterId): SkinDef =
        skins.firstOrNull { it.id == skinId && it.characterId == characterId } ?: getDefaultSkin(characterId)

    fun getSkinsForCharacter(characterId: CharacterId): List<SkinDef> =
        skins.filter { it.characterId == characterId }

    fun randomSkinFor(characterId: CharacterId, random: Random = Random.Default): SkinDef =
        getSkinsForCharacter(characterId).random(random)

    fun rollGacha(unlockedIds: Set<String>, random: Random = Random.Default): GachaResult {
        val roll = random.nextDouble(0.0, 100.0)
        val pickedRarity = when {
            roll < 10.0 -> SkinRarity.ELITE
            roll < 40.0 -> SkinRarity.EPIC
            else -> SkinRarity.RARE
        }
        val candidates = gachaPool.filter { it.rarity == pickedRarity }.ifEmpty { gachaPool }
        val skin = candidates.random(random)
        val isDuplicate = unlockedIds.contains(skin.id)
        val refund = if (isDuplicate) DUPLICATE_REFUND else 0
        return GachaResult(skin = skin, isDuplicate = isDuplicate, refundCoins = refund)
    }

    fun pickBossBonusSkin(unlockedIds: Set<String>, random: Random = Random.Default): SkinDef {
        val locked = gachaPool.filter { !unlockedIds.contains(it.id) }
        return if (locked.isNotEmpty()) locked.random(random) else gachaPool.random(random)
    }

    fun buildNewTournament(playerChar: CharacterId): TournamentState {
        val others = selectableRegularCharacters.map { it.id }.filter { it != playerChar }.shuffled()
        val enemies = listOf(
            CharacterId.ITACHI,
            CharacterId.KISAME,
            CharacterId.DEIDARA,
            CharacterId.KONAN,
            CharacterId.SASORI,
            CharacterId.KAKUZU,
            CharacterId.HIDAN
        ).filter { it != playerChar }.shuffled()

        val qf = listOf(
            TournamentSlot("${playerChar.displayName} (Kamu)", playerChar, isPlayer = true),
            TournamentSlot(enemies[0].displayName, enemies[0]),
            TournamentSlot(others[0].displayName, others[0]),
            TournamentSlot(enemies[1].displayName, enemies[1]),
            TournamentSlot(others[1].displayName, others[1]),
            TournamentSlot(others[2].displayName, others[2]),
            TournamentSlot(enemies[2].displayName, enemies[2]),
            TournamentSlot("Pain", CharacterId.PAIN)
        )
        return TournamentState(round = 0, qfParticipants = qf)
    }
}
