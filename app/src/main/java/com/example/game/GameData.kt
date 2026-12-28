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
        // === 28 SHINOBI SLOTS (8..35) — NO RANDOM SKILLS ===
        slotHero(CharacterId.TOBIRAMA, "Tobirama", "Hokage Kedua", "Suiton & Kunai", Color(0xFF1D4ED8), Color(0xFF60A5FA), "WATER", maxHp = 1100),
        slotHero(CharacterId.MINATO, "Minato", "Hokage Keempat", "Kunai Hiraishin", Color(0xFFFACC15), Color(0xFFFEF08A), "LIGHTNING", maxHp = 1050, spdMult = 1.15f),
        slotHero(CharacterId.JIRAIYA, "Jiraiya", "Sannin Kodok", "Gulungan Myoboku", Color(0xFFDC2626), Color(0xFFFB923C), "FIRE", maxHp = 1150),
        slotHero(CharacterId.TSUNADE, "Tsunade", "Hokage Kelima", "Tinju Byakugou", Color(0xFF16A34A), Color(0xFF86EFAC), "NATURE", maxHp = 1200),
        slotHero(CharacterId.OROCHIMARU, "Orochimaru", "Sannin Ular", "Pedang Kusanagi", Color(0xFF6B21A8), Color(0xFFD8B4FE), "SHADOW", maxHp = 1100),
        slotHero(CharacterId.ITACHI, "Itachi", "Shinobi Uchiha", "Mangekyou Sharingan", Color(0xFFB91C1C), Color(0xFFFF2E63), "FIRE", maxHp = 1050, spdMult = 1.12f),
        slotHero(CharacterId.PAIN, "Pain", "Enam Jalan Akatsuki", "Rinnegan", Color(0xFFEA580C), Color(0xFFC084FC), "SHADOW", maxHp = 1150),
        slotHero(CharacterId.KONAN, "Konan", "Malaikat Kertas", "Origami Chakra", Color(0xFF2563EB), Color(0xFF93C5FD), "WIND", maxHp = 1050),
        slotHero(CharacterId.KISAME, "Kisame", "Pendekar Kabut", "Samehada", Color(0xFF0369A1), Color(0xFF38BDF8), "WATER", maxHp = 1200),
        slotHero(CharacterId.DEIDARA, "Deidara", "Seniman Ledakan", "Tanah Liat Chakra", Color(0xFFD97706), Color(0xFFFDE047), "EARTH", maxHp = 1050),
        slotHero(CharacterId.HIDAN, "Hidan", "Pengikut Jashin", "Sabit Tiga Bilah", Color(0xFF991B1B), Color(0xFFFCA5A5), "SHADOW", maxHp = 1150),
        slotHero(CharacterId.KAKUZU, "Kakuzu", "Pemburu Hadiah", "Benang Hitam", Color(0xFF3F6212), Color(0xFFBEF264), "EARTH", maxHp = 1200),
        slotHero(CharacterId.SASORI, "Sasori", "Ahli Boneka", "Boneka Hiruko", Color(0xFF7F1D1D), Color(0xFFFB7185), "POISON", maxHp = 1050),
        slotHero(CharacterId.GAARA, "Gaara", "Kazekage Kelima", "Labu Pasir", Color(0xFFB45309), Color(0xFFFCD34D), "EARTH", maxHp = 1150),
        slotHero(CharacterId.ROCK_LEE, "Rock Lee", "Ahli Taijutsu", "Tinju Konoha", Color(0xFF15803D), Color(0xFF4ADE80), "WIND", maxHp = 1100, spdMult = 1.14f),
        slotHero(CharacterId.NEJI, "Neji", "Klan Hyuga", "Byakugan", Color(0xFF475569), Color(0xFFE2E8F0), "WIND", maxHp = 1080),
        slotHero(CharacterId.HINATA, "Hinata", "Klan Hyuga", "Tinju Singa Kembar", Color(0xFF4338CA), Color(0xFFC7D2FE), "LIGHT", maxHp = 1080),
        slotHero(CharacterId.SHIKAMARU, "Shikamaru", "Klan Nara", "Jutsu Bayangan", Color(0xFF1E293B), Color(0xFF94A3B8), "SHADOW", maxHp = 1050),
        slotHero(CharacterId.MIGHT_GUY, "Might Guy", "Binatang Buas Konoha", "Delapan Gerbang", Color(0xFF166534), Color(0xFFFB7185), "FIRE", maxHp = 1150, spdMult = 1.12f),
        slotHero(CharacterId.KAGUYA, "Kaguya", "Leluhur Chakra", "Byakugan & Rinne Sharingan", Color(0xFF6D28D9), Color(0xFFF1F5F9), "SHADOW", maxHp = 1200),
        slotHero(CharacterId.BORUTO, "Boruto", "Shinobi Konoha", "Kunai & Karma", Color(0xFF0284C7), Color(0xFFFACC15), "LIGHTNING", maxHp = 1080, spdMult = 1.10f),
        slotHero(CharacterId.SARADA, "Sarada", "Klan Uchiha", "Sharingan & Tinju", Color(0xFFDC2626), Color(0xFFFF6B6B), "FIRE", maxHp = 1080),
        slotHero(CharacterId.MITSUKI, "Mitsuki", "Shinobi Bulan", "Jutsu Ular Petir", Color(0xFF0D9488), Color(0xFF99F6E4), "LIGHTNING", maxHp = 1060),
        slotHero(CharacterId.KAWAKI, "Kawaki", "Pengguna Karma", "Karma Hitam", Color(0xFF1F2937), Color(0xFFEF4444), "SHADOW", maxHp = 1120),
        slotHero(CharacterId.HIMAWARI, "Himawari", "Klan Uzumaki", "Byakugan", Color(0xFFEC4899), Color(0xFFFDE047), "LIGHT", maxHp = 1000),
        slotHero(CharacterId.SHISUI, "Shisui", "Uchiha Tercepat", "Kotoamatsukami", Color(0xFF059669), Color(0xFFFF2E63), "FIRE", maxHp = 1080, spdMult = 1.16f),
        slotHero(CharacterId.KILLER_BEE, "Killer Bee", "Jinchuriki Ekor 8", "Tujuh Pedang", Color(0xFFCA8A04), Color(0xFF38BDF8), "LIGHTNING", maxHp = 1180),
        slotHero(CharacterId.TEMARI, "Temari", "Kunoichi Pasir", "Kipas Raksasa", Color(0xFF7C3AED), Color(0xFF4ADE80), "WIND", maxHp = 1080)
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
