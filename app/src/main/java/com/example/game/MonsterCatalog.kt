package com.example.game

import androidx.compose.ui.graphics.Color

/**
 * 50 Enemy Shinobi (replacing all 50 old monsters with EXACT same HP, damage, speed, Ryo & XP rewards!).
 * Categories:
 * - 1..15  Lemah  (Zetsu Putih, Genin/Chunin Desa Lain, Ninja Pelarian)
 * - 16..30 Sedang (Jonin Desa Lain, ANBU Hitam, Prajurit Edo Tensei)
 * - 31..42 Kuat   (Edo Tensei Elite, Pendekar Kabut, Nukenin Kelas S)
 * - 43..49 Elite  (Akatsuki & Edo Kage)
 * - 50     Bos    (Pain Tendo / Pemimpin Akatsuki — 3000 HP, Fase 1-3)
 */
object MonsterCatalog {

    val allMonsters: List<MonsterDef> = listOf(
        // === LEMAH (1..15): HP 400-600, DMG 20-35 (EXACT STATS PRESERVED) ===
        MonsterDef(1, "zetsu_putih_kecil", "Zetsu Putih Klon", MonsterTier.LEMAH, 400, 20, 0.85f, Color(0xFFE2E8F0), Color(0xFF86EFAC), "WHITE_ZETSU", listOf("Serangan Spora", "Muncul Dari Tanah"), coinReward = 120, xpReward = 30, mappedCharacterId = CharacterId.OBITO),
        MonsterDef(2, "ninja_suara_genin", "Genin Desa Suara", MonsterTier.LEMAH, 420, 22, 1.25f, Color(0xFF4C1D95), Color(0xFFA78BFA), "ROGUE_NINJA", listOf("Gelombang Suara", "Lempar Kunai"), coinReward = 125, xpReward = 32, mappedCharacterId = CharacterId.OROCHIMARU),
        MonsterDef(3, "ninja_pelarian_kiri", "Ninja Pelarian Kiri", MonsterTier.LEMAH, 440, 23, 1.22f, Color(0xFF334155), Color(0xFF38BDF8), "ROGUE_NINJA", listOf("Kabut Tipis", "Tebas Kunai"), coinReward = 130, xpReward = 34, mappedCharacterId = CharacterId.KISAME),
        MonsterDef(4, "ninja_akar_muda", "Pengintai Akar", MonsterTier.LEMAH, 450, 25, 1.05f, Color(0xFF27272A), Color(0xFFEF4444), "ANBU_DARK", listOf("Segel Diam", "Lempar Shuriken"), coinReward = 135, xpReward = 35, mappedCharacterId = CharacterId.SHIKAMARU),
        MonsterDef(5, "ninja_boneka_suna", "Boneka Shinobi Suna", MonsterTier.LEMAH, 480, 24, 0.90f, Color(0xFF92400E), Color(0xFFF59E0B), "EDO_TENSEI", listOf("Jarum Senbon", "Tebas Kayu"), coinReward = 140, xpReward = 36, mappedCharacterId = CharacterId.SASORI),
        MonsterDef(6, "ninja_kabut_bayangan", "Pengintai Desa Kabut", MonsterTier.LEMAH, 460, 26, 1.08f, Color(0xFF064E3B), Color(0xFF6EE7B7), "ROGUE_NINJA", listOf("Trik Kabut", "Kunai Cepat"), coinReward = 145, xpReward = 38, mappedCharacterId = CharacterId.KISAME),
        MonsterDef(7, "ninja_pelarian_iwa", "Ninja Pelarian Iwa", MonsterTier.LEMAH, 470, 27, 1.32f, Color(0xFF18181B), Color(0xFFFACC15), "ROGUE_NINJA", listOf("Tinju Batu", "Terjang Cepat"), coinReward = 150, xpReward = 38, mappedCharacterId = CharacterId.DEIDARA),
        MonsterDef(8, "ninja_air_terjun", "Genin Desa Takigakure", MonsterTier.LEMAH, 490, 28, 1.12f, Color(0xFF15803D), Color(0xFF86EFAC), "ROGUE_NINJA", listOf("Cambuk Air", "Semprot Chakra"), coinReward = 155, xpReward = 40, mappedCharacterId = CharacterId.KAKUZU),
        MonsterDef(9, "ninja_pengintai_ame", "Genin Desa Hujan", MonsterTier.LEMAH, 460, 28, 1.30f, Color(0xFF0F172A), Color(0xFF94A3B8), "ROGUE_NINJA", listOf("Hujan Jarum", "Bulu Kertas"), coinReward = 155, xpReward = 40, mappedCharacterId = CharacterId.KONAN),
        MonsterDef(10, "zetsu_spora_racun", "Zetsu Spora Beracun", MonsterTier.LEMAH, 520, 29, 0.80f, Color(0xFF7E22CE), Color(0xFF4ADE80), "WHITE_ZETSU", listOf("Spora Racun", "Tumbuk Chakra"), coinReward = 160, xpReward = 42, mappedCharacterId = CharacterId.OBITO),
        MonsterDef(11, "ninja_perisai_iwa", "Chunin Perisai Iwa", MonsterTier.LEMAH, 580, 26, 0.65f, Color(0xFF64748B), Color(0xFFCBD5E1), "ROGUE_NINJA", listOf("Tabrak Batu", "Kulit Keras"), coinReward = 165, xpReward = 42, mappedCharacterId = CharacterId.DEIDARA),
        MonsterDef(12, "ninja_pelarian_kumo", "Genin Desa Awan", MonsterTier.LEMAH, 510, 30, 1.15f, Color(0xFF16A34A), Color(0xFFBEF264), "ROGUE_NINJA", listOf("Tendang Awan", "Kunai Petir"), coinReward = 170, xpReward = 44, mappedCharacterId = CharacterId.KILLER_BEE),
        MonsterDef(13, "ninja_kertas_ame", "Shinobi Kertas Ame", MonsterTier.LEMAH, 480, 31, 1.28f, Color(0xFFCA8A04), Color(0xFFFEF08A), "ROGUE_NINJA", listOf("Kertas Peledak", "Kunai Kilat"), coinReward = 175, xpReward = 44, mappedCharacterId = CharacterId.KONAN),
        MonsterDef(14, "ninja_batu_penjaga", "Penjaga Gerbang Iwa", MonsterTier.LEMAH, 600, 33, 0.72f, Color(0xFF78716C), Color(0xFFD6D3D1), "ROGUE_NINJA", listOf("Pukulan Tanah", "Retak Lantai"), coinReward = 180, xpReward = 46, mappedCharacterId = CharacterId.DEIDARA),
        MonsterDef(15, "ninja_bayangan_anbu", "ANBU Bayangan", MonsterTier.LEMAH, 550, 35, 1.18f, Color(0xFF1E1B4B), Color(0xFFA855F7), "ANBU_DARK", listOf("Tebas Gelap", "Langkah Sunyi"), coinReward = 190, xpReward = 48, mappedCharacterId = CharacterId.ITACHI),

        // === SEDANG (16..30): HP 700-1000, DMG 40-60 (EXACT STATS PRESERVED) ===
        MonsterDef(16, "zetsu_putih_tempur", "Zetsu Putih Tempur", MonsterTier.SEDANG, 700, 40, 1.24f, Color(0xFFCBD5E1), Color(0xFF93C5FD), "WHITE_ZETSU", listOf("Salin Chakra", "Serbuan Klon"), coinReward = 220, xpReward = 60, mappedCharacterId = CharacterId.OBITO),
        MonsterDef(17, "chunin_suna_elite", "Chunin Desa Pasir", MonsterTier.SEDANG, 820, 42, 0.76f, Color(0xFF92400E), Color(0xFFFBBF24), "ROGUE_NINJA", listOf("Hembus Pasir", "Tombak Angin"), coinReward = 230, xpReward = 62, mappedCharacterId = CharacterId.GAARA),
        MonsterDef(18, "kunoichi_pelarian", "Kunoichi Pelarian", MonsterTier.SEDANG, 740, 44, 1.16f, Color(0xFF581C87), Color(0xFFE879F9), "ROGUE_NINJA", listOf("Kertas Mantra", "Bola Chakra"), coinReward = 240, xpReward = 64, mappedCharacterId = CharacterId.KONAN),
        MonsterDef(19, "samurai_besi_rusak", "Samurai Negeri Besi", MonsterTier.SEDANG, 860, 46, 0.88f, Color(0xFF7C2D12), Color(0xFFFB923C), "EDO_TENSEI", listOf("Tebas Pedang", "Tangkis Baja"), coinReward = 250, xpReward = 65, mappedCharacterId = CharacterId.MIGHT_GUY),
        MonsterDef(20, "ninja_suara_kembar", "Shinobi Desa Suara", MonsterTier.SEDANG, 780, 48, 1.10f, Color(0xFF14532D), Color(0xFF4ADE80), "ROGUE_NINJA", listOf("Segel Kutukan", "Sembur Racun"), coinReward = 255, xpReward = 68, mappedCharacterId = CharacterId.OROCHIMARU),
        MonsterDef(21, "ninja_pasir_beracun", "Assasin Desa Pasir", MonsterTier.SEDANG, 830, 50, 1.05f, Color(0xFFB45309), Color(0xFFFDE047), "ROGUE_NINJA", listOf("Kait Senbon", "Jarum Racun"), coinReward = 265, xpReward = 70, mappedCharacterId = CharacterId.SASORI),
        MonsterDef(22, "ninja_kiri_kabut", "Jonin Desa Kabut", MonsterTier.SEDANG, 760, 48, 1.14f, Color(0xFF0E7490), Color(0xFF67E8F9), "ROGUE_NINJA", listOf("Penjara Air", "Serang Senyap"), coinReward = 270, xpReward = 72, mappedCharacterId = CharacterId.KISAME),
        MonsterDef(23, "ninja_pengawal_ame", "Pengawal Desa Hujan", MonsterTier.SEDANG, 720, 52, 1.26f, Color(0xFFE2E8F0), Color(0xFF38BDF8), "ANBU_DARK", listOf("Shuriken Tajam", "Langkah Hujan"), coinReward = 275, xpReward = 72, mappedCharacterId = CharacterId.PAIN),
        MonsterDef(24, "zetsu_lapisan_hitam", "Zetsu Lapisan Keras", MonsterTier.SEDANG, 950, 54, 0.82f, Color(0xFF44403C), Color(0xFFA3E635), "WHITE_ZETSU", listOf("Tumbuk Chakra", "Peluk Spora"), coinReward = 285, xpReward = 75, mappedCharacterId = CharacterId.OBITO),
        MonsterDef(25, "ninja_kumo_pedang", "Jonin Desa Awan", MonsterTier.SEDANG, 880, 52, 0.96f, Color(0xFF0369A1), Color(0xFF7DD3FC), "ROGUE_NINJA", listOf("Pedang Petir", "Dorong Arus"), coinReward = 290, xpReward = 76, mappedCharacterId = CharacterId.KILLER_BEE),
        MonsterDef(26, "ninja_anbu_pemburu", "ANBU Pemburu Pelarian", MonsterTier.SEDANG, 850, 55, 1.22f, Color(0xFF3B0764), Color(0xFFC084FC), "ANBU_DARK", listOf("Kilat Kunai", "Tukik Gelap"), coinReward = 300, xpReward = 78, mappedCharacterId = CharacterId.KAKASHI),
        MonsterDef(27, "edo_prajurit_lama", "Edo Tensei Prajurit", MonsterTier.SEDANG, 840, 56, 1.02f, Color(0xFF64748B), Color(0xFFFCA5A5), "EDO_TENSEI", listOf("Pedang Arwah", "Bangkit Abu"), coinReward = 310, xpReward = 80, mappedCharacterId = CharacterId.TOBIRAMA),
        MonsterDef(28, "ninja_pelarian_malam", "Nukenin Bayangan", MonsterTier.SEDANG, 900, 58, 1.28f, Color(0xFF2E1065), Color(0xFFC77DFF), "ANBU_DARK", listOf("Tebas Bayang", "Langkah Malam"), coinReward = 320, xpReward = 82, mappedCharacterId = CharacterId.SHISUI),
        MonsterDef(29, "kunoichi_benang_suna", "Kunoichi Benang Chakra", MonsterTier.SEDANG, 920, 58, 1.08f, Color(0xFF4A044E), Color(0xFFF472B6), "ROGUE_NINJA", listOf("Benang Ikat", "Jarum Ungu"), coinReward = 330, xpReward = 84, mappedCharacterId = CharacterId.SASORI),
        MonsterDef(30, "ninja_rahang_kiri", "Pembantai Desa Kabut", MonsterTier.SEDANG, 1000, 60, 0.94f, Color(0xFF166534), Color(0xFF84CC16), "ROGUE_NINJA", listOf("Hiu Chakra", "Putar Pedang"), coinReward = 350, xpReward = 88, mappedCharacterId = CharacterId.KISAME),

        // === KUAT (31..42): HP 1100-1600, DMG 65-90 (EXACT STATS PRESERVED) ===
        MonsterDef(31, "edo_pendekar_kabut", "Edo Pendekar Kabut", MonsterTier.KUAT, 1250, 66, 0.80f, Color(0xFF3F6212), Color(0xFFBEF264), "EDO_TENSEI", listOf("Ayunan Pedang Berat", "Injak Lantai"), coinReward = 400, xpReward = 100, mappedCharacterId = CharacterId.KISAME),
        MonsterDef(32, "anbu_hitam_kapten", "Kapten ANBU Hitam", MonsterTier.KUAT, 1300, 72, 1.02f, Color(0xFF09090B), Color(0xFFEF4444), "ANBU_DARK", listOf("Tebas Kegelapan", "Segel Baja"), coinReward = 420, xpReward = 105, mappedCharacterId = CharacterId.ITACHI),
        MonsterDef(33, "nukenin_api_konoha", "Nukenin Api Konoha", MonsterTier.KUAT, 1180, 75, 1.18f, Color(0xFF991B1B), Color(0xFFFB923C), "AKATSUKI", listOf("Katon Goukakyuu", "Terjang Bara"), coinReward = 440, xpReward = 110, mappedCharacterId = CharacterId.SASUKE),
        MonsterDef(34, "edo_batu_raksasa", "Edo Tensei Jonin Iwa", MonsterTier.KUAT, 1550, 78, 0.70f, Color(0xFF57534E), Color(0xFFD6D3D1), "EDO_TENSEI", listOf("Tinju Gempa", "Hantaman Batu"), coinReward = 460, xpReward = 115, mappedCharacterId = CharacterId.DEIDARA),
        MonsterDef(35, "ninja_segel_terlarang", "Nukenin Segel Terlarang", MonsterTier.KUAT, 1220, 80, 1.06f, Color(0xFF312E81), Color(0xFFA855F7), "AKATSUKI", listOf("Rune Ledak", "Mantra Abu"), coinReward = 480, xpReward = 120, mappedCharacterId = CharacterId.OROCHIMARU),
        MonsterDef(36, "ninja_kumo_kilat", "Kapten Petir Kumo", MonsterTier.KUAT, 1280, 82, 1.24f, Color(0xFFC2410C), Color(0xFFFDE047), "ROGUE_NINJA", listOf("Cakar Petir", "Terjang Kilat"), coinReward = 500, xpReward = 125, mappedCharacterId = CharacterId.KILLER_BEE),
        MonsterDef(37, "akatsuki_hidan_klon", "Hidan (Pengikut Jashin)", MonsterTier.KUAT, 1580, 84, 0.78f, Color(0xFF701A75), Color(0xFFFB7185), "AKATSUKI", listOf("Sabit Tiga Bilah", "Kutukan Darah"), coinReward = 520, xpReward = 130, mappedCharacterId = CharacterId.HIDAN),
        MonsterDef(38, "akatsuki_sasori_klon", "Sasori (Boneka Akatsuki)", MonsterTier.KUAT, 1420, 85, 1.06f, Color(0xFF581C87), Color(0xFF4ADE80), "AKATSUKI", listOf("Hujan Jarum", "Serangan Boneka"), coinReward = 540, xpReward = 135, mappedCharacterId = CharacterId.SASORI),
        MonsterDef(39, "edo_zabuza_kabut", "Edo Tensei Pembunuh Kabut", MonsterTier.KUAT, 1460, 86, 0.98f, Color(0xFF0C4A6E), Color(0xFF7DD3FC), "EDO_TENSEI", listOf("Pedang Kubikiribocho", "Kabut Beku"), coinReward = 560, xpReward = 140, mappedCharacterId = CharacterId.KISAME),
        MonsterDef(40, "akatsuki_deidara_klon", "Deidara (Bom Tanah Liat)", MonsterTier.KUAT, 1240, 88, 1.30f, Color(0xFF854D0E), Color(0xFFFFEA00), "AKATSUKI", listOf("Bom C2", "Ledakan Seni"), coinReward = 580, xpReward = 145, mappedCharacterId = CharacterId.DEIDARA),
        MonsterDef(41, "zetsu_hitam_putih", "Zetsu Hitam & Putih", MonsterTier.KUAT, 1600, 82, 0.74f, Color(0xFF14532D), Color(0xFF86EFAC), "WHITE_ZETSU", listOf("Akar Parasit", "Jerat Chakra"), coinReward = 600, xpReward = 148, mappedCharacterId = CharacterId.OBITO),
        MonsterDef(42, "akatsuki_kakuzu_klon", "Kakuzu (Lima Jantung)", MonsterTier.KUAT, 1380, 90, 1.08f, Color(0xFF7F1D1D), Color(0xFFE0FBFC), "AKATSUKI", listOf("Benang Hitam", "Topeng Elemen"), coinReward = 650, xpReward = 155, mappedCharacterId = CharacterId.KAKUZU),

        // === ELITE (43..49): HP 1800-2500, DMG 95-130 + Big Move <30% HP (EXACT STATS PRESERVED) ===
        MonsterDef(43, "akatsuki_konan", "Konan (Malaikat Kertas)", MonsterTier.ELITE, 1850, 98, 1.00f, Color(0xFF1E3A8A), Color(0xFF93C5FD), "AKATSUKI", listOf("Shuriken Kertas", "Sayap Kertas", "Kertas Peledak"), bigMove = "LAUTAN KERTAS BOM!", coinReward = 850, xpReward = 200, mappedCharacterId = CharacterId.KONAN),
        MonsterDef(44, "akatsuki_kisame", "Kisame Hoshigaki", MonsterTier.ELITE, 2000, 105, 1.05f, Color(0xFF1D4ED8), Color(0xFF93C5FD), "AKATSUKI", listOf("Tebas Samehada", "Gelombang Hiu", "Sedot Chakra"), bigMove = "PENJARA HIU RAKSASA!", coinReward = 950, xpReward = 220, mappedCharacterId = CharacterId.KISAME),
        MonsterDef(45, "edo_orochimaru", "Orochimaru (Shinobi Legenda)", MonsterTier.ELITE, 2150, 110, 0.96f, Color(0xFF44403C), Color(0xFFFDE047), "EDO_TENSEI", listOf("Pedang Kusanagi", "Ular Bayangan", "Segel Kutukan"), bigMove = "EDO TENSEI BANGKIT!", coinReward = 1050, xpReward = 240, mappedCharacterId = CharacterId.OROCHIMARU),
        MonsterDef(46, "akatsuki_itachi", "Itachi Uchiha (Akatsuki)", MonsterTier.ELITE, 2250, 118, 1.15f, Color(0xFF991B1B), Color(0xFFFF2E63), "AKATSUKI", listOf("Api Amaterasu", "Gagak Genjutsu", "Tebas Susanoo"), bigMove = "TSUKUYOMI ABADI!", coinReward = 1150, xpReward = 260, mappedCharacterId = CharacterId.ITACHI),
        MonsterDef(47, "kaguya_otsutsuki", "Kaguya Otsutsuki", MonsterTier.ELITE, 2300, 116, 1.08f, Color(0xFF4C1D95), Color(0xFFE0F7FF), "OTSU", listOf("Tulang Abu", "Pindah Dimensi", "Bola Chakra"), bigMove = "GUDODAMA RAKSASA!", coinReward = 1250, xpReward = 280, mappedCharacterId = CharacterId.KAGUYA),
        MonsterDef(48, "obito_topeng_putih", "Obito Uchiha (Topeng Putih)", MonsterTier.ELITE, 2500, 122, 0.80f, Color(0xFF334155), Color(0xFFF59E0B), "AKATSUKI", listOf("Kamui Sedot", "Bakufu Ranbu", "Zetsu Putih"), bigMove = "POHON SHINJU!", coinReward = 1350, xpReward = 300, mappedCharacterId = CharacterId.OBITO),
        MonsterDef(49, "madara_edo_tensei", "Madara Uchiha (Edo Tensei)", MonsterTier.ELITE, 2400, 130, 1.18f, Color(0xFF09090B), Color(0xFF3B82F6), "EDO_TENSEI", listOf("Akar Kayu", "Kloning Kayu", "Susanoo Biru"), bigMove = "JINCHURIKI JUUBI!", coinReward = 1500, xpReward = 350, mappedCharacterId = CharacterId.MADARA),

        // === BOS (50): Pain Tendo (Pemimpin Akatsuki) — 3000 HP (EXACT STATS PRESERVED) ===
        MonsterDef(50, "pain_tendo_boss", "Pain Tendo (Akatsuki)", MonsterTier.BOS, 3000, 135, 0.96f, Color(0xFFB5173E), Color(0xFFFF4D6D), "BOSS_AKATSUKI", listOf("Shinra Tensei", "Bansho Tenin", "Panggil Zetsu"), bigMove = "CHIBAKU TENSEI!", coinReward = 2500, xpReward = 500, mappedCharacterId = CharacterId.PAIN)
    )

    val bossRushIds: List<String> = listOf(
        "akatsuki_konan",
        "akatsuki_kisame",
        "edo_orochimaru",
        "akatsuki_itachi",
        "kaguya_otsutsuki",
        "obito_topeng_putih",
        "madara_edo_tensei",
        "pain_tendo_boss"
    )

    fun getById(id: String?): MonsterDef? = if (id == null) null else allMonsters.firstOrNull { it.id == id }

    fun getBossRushLineup(): List<MonsterDef> = bossRushIds.mapNotNull { getById(it) }

    fun pickForSurvivalWave(wave: Int): MonsterDef {
        return when {
            wave % 10 == 0 -> allMonsters.filter { it.tier == MonsterTier.ELITE }.random()
            wave <= 4 -> allMonsters.filter { it.tier == MonsterTier.LEMAH }.random()
            wave <= 9 -> allMonsters.filter { it.tier == MonsterTier.SEDANG }.random()
            wave <= 16 -> allMonsters.filter { it.tier == MonsterTier.KUAT }.random()
            else -> allMonsters.filter { it.tier == MonsterTier.KUAT || it.tier == MonsterTier.ELITE }.random()
        }
    }
}
