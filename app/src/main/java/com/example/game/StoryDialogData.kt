package com.example.game

/**
 * 10-Chapter Konoha Shinobi Story Mode (using only the 35 Naruto/Boruto shinobi & enemy ninjas).
 * Exact Ryo & replay rewards preserved.
 */
object StoryDialogData {

    val chapters: List<StoryStageDef> = listOf(
        StoryStageDef(
            stageNumber = 1, title = "Bab 1", subtitle = "Zetsu di Gerbang Konoha",
            assignedHero = CharacterId.NARUTO, enemyId = CharacterId.OBITO, monsterId = "zetsu_putih_kecil",
            arenaId = ArenaId.DESA_KONOHA, coinReward = 350, replayReward = 90,
            preDialog = listOf(
                StoryDialogLine("Naruto", CharacterId.NARUTO, "Tumben pagi-pagi gerbang Konoha sepi banget, dattebayo!"),
                StoryDialogLine("Sakura", CharacterId.SAKURA, "Hati-hati Naruto, sensor chakra mendeteksi musuh di hutan."),
                StoryDialogLine("Zetsu Putih Klon", CharacterId.OBITO, "Kalian tidak bisa menghentikan rencana Akatsuki!", isEnemy = true),
                StoryDialogLine("Naruto", CharacterId.NARUTO, "Ayo sini! Akan kujaga Desa Konoha!")
            ),
            postDialog = listOf(
                StoryDialogLine("Naruto", CharacterId.NARUTO, "Beres! Cuma klon Zetsu Putih ternyata."),
                StoryDialogLine("Kakashi", CharacterId.KAKASHI, "Bagus, tapi ini baru awal. Ada pergerakan ninja pelarian lagi."),
                StoryDialogLine("Sakura", CharacterId.SAKURA, "Kalau ada yang terluka, bilang saja padaku.")
            )
        ),
        StoryStageDef(
            stageNumber = 2, title = "Bab 2", subtitle = "Penyusup di Lapangan 7",
            assignedHero = CharacterId.SAKURA, enemyId = CharacterId.KISAME, monsterId = "ninja_pelarian_kiri",
            arenaId = ArenaId.LAPANGAN_LATIHAN, coinReward = 450, replayReward = 110,
            preDialog = listOf(
                StoryDialogLine("Sakura", CharacterId.SAKURA, "Lapangan Latihan 7 penuh kabut tebal..."),
                StoryDialogLine("Sasuke", CharacterId.SASUKE, "Itu ninja pelarian dari Desa Kabut."),
                StoryDialogLine("Ninja Pelarian Kiri", CharacterId.KISAME, "Serahkan gulungan rahasia Konoha!", isEnemy = true),
                StoryDialogLine("Sakura", CharacterId.SAKURA, "Tidak akan kubiarkan! Shannaro!")
            ),
            postDialog = listOf(
                StoryDialogLine("Sakura", CharacterId.SAKURA, "Untung gulungannya aman!"),
                StoryDialogLine("Naruto", CharacterId.NARUTO, "Hebat Sakura! Tinjumu makin mantap saja!")
            )
        ),
        StoryStageDef(
            stageNumber = 3, title = "Bab 3", subtitle = "Gelombang Pasukan Zetsu",
            assignedHero = CharacterId.SASUKE, enemyId = CharacterId.OBITO, monsterId = "zetsu_putih_tempur",
            arenaId = ArenaId.DESA_KONOHA, coinReward = 550, replayReward = 130,
            preDialog = listOf(
                StoryDialogLine("Sasuke", CharacterId.SASUKE, "Chakra musuh bertambah banyak di dekat Hokage Rock."),
                StoryDialogLine("Zetsu Putih Tempur", CharacterId.OBITO, "Sharingan tidak akan menyelamatkanmu!", isEnemy = true),
                StoryDialogLine("Sasuke", CharacterId.SASUKE, "Biar kubuktikan dengan Amaterasu.")
            ),
            postDialog = listOf(
                StoryDialogLine("Sasuke", CharacterId.SASUKE, "Terlalu lemah."),
                StoryDialogLine("Kakashi", CharacterId.KAKASHI, "Ada chakra Akatsuki di arena ujian Chunin.")
            )
        ),
        StoryStageDef(
            stageNumber = 4, title = "Bab 4", subtitle = "Duel di Arena Chunin",
            assignedHero = CharacterId.KAKASHI, enemyId = CharacterId.GAARA, monsterId = "chunin_suna_elite",
            arenaId = ArenaId.ARENA_CHUNIN, coinReward = 650, replayReward = 150,
            preDialog = listOf(
                StoryDialogLine("Kakashi", CharacterId.KAKASHI, "Penjaga arena sudah dikepung oleh ninja pasir bayangan."),
                StoryDialogLine("Chunin Desa Pasir", CharacterId.GAARA, "Tidak ada yang bisa menembus badai pasir ini!", isEnemy = true),
                StoryDialogLine("Kakashi", CharacterId.KAKASHI, "Baiklah, mari kita selesaikan dengan cepat.")
            ),
            postDialog = listOf(
                StoryDialogLine("Kakashi", CharacterId.KAKASHI, "Bagus, jalannya terbuka."),
                StoryDialogLine("Naruto", CharacterId.NARUTO, "Sensei memang keren!")
            )
        ),
        StoryStageDef(
            stageNumber = 5, title = "Bab 5", subtitle = "Kapten Petir dari Awan",
            assignedHero = CharacterId.NARUTO, enemyId = CharacterId.KILLER_BEE, monsterId = "ninja_kumo_kilat",
            arenaId = ArenaId.LAPANGAN_LATIHAN, coinReward = 750, replayReward = 170,
            preDialog = listOf(
                StoryDialogLine("Naruto", CharacterId.NARUTO, "Wah, jurus petirnya cepat sekali!"),
                StoryDialogLine("Kapten Petir Kumo", CharacterId.KILLER_BEE, "Buktikan kau pantas melindungi desa ini!", isEnemy = true),
                StoryDialogLine("Naruto", CharacterId.NARUTO, "Mode Kurama... ayo maju!")
            ),
            postDialog = listOf(
                StoryDialogLine("Naruto", CharacterId.NARUTO, "Pertarungan yang seru!"),
                StoryDialogLine("Hashirama", CharacterId.HASHIRAMA, "Tekad Api masih menyala terang di generasi kalian.")
            )
        ),
        StoryStageDef(
            stageNumber = 6, title = "Bab 6", subtitle = "Segel Hutan Hashirama",
            assignedHero = CharacterId.HASHIRAMA, enemyId = CharacterId.OBITO, monsterId = "zetsu_hitam_putih",
            arenaId = ArenaId.DESA_KONOHA, coinReward = 900, replayReward = 200,
            preDialog = listOf(
                StoryDialogLine("Hashirama", CharacterId.HASHIRAMA, "Akar Zetsu ini mulai menggerogoti hutan Konoha."),
                StoryDialogLine("Zetsu Hitam & Putih", CharacterId.OBITO, "Sel Hashirama ini akan menjadi milik kami!", isEnemy = true),
                StoryDialogLine("Hashirama", CharacterId.HASHIRAMA, "Tidak akan kubiarkan desa yang kubangun hancur!")
            ),
            postDialog = listOf(
                StoryDialogLine("Hashirama", CharacterId.HASHIRAMA, "Hutan sudah kembali tenang."),
                StoryDialogLine("Kakashi", CharacterId.KAKASHI, "Waspada, anggota inti Akatsuki sudah mendekat.")
            )
        ),
        StoryStageDef(
            stageNumber = 7, title = "Bab 7", subtitle = "Bayangan Akatsuki",
            assignedHero = CharacterId.KAKASHI, enemyId = CharacterId.KAKUZU, monsterId = "akatsuki_kakuzu_klon",
            arenaId = ArenaId.ARENA_CHUNIN, coinReward = 1100, replayReward = 230,
            preDialog = listOf(
                StoryDialogLine("Kakashi", CharacterId.KAKASHI, "Kakuzu... anggota Akatsuki dengan lima jantung!"),
                StoryDialogLine("Kakuzu", CharacterId.KAKUZU, "Buronan Konoha bernilai banyak Ryo!", isEnemy = true),
                StoryDialogLine("Kakashi", CharacterId.KAKASHI, "Raikiri siap!")
            ),
            postDialog = listOf(
                StoryDialogLine("Kakashi", CharacterId.KAKASHI, "Hampir saja... kita harus naik ke menara Hokage.")
            )
        ),
        StoryStageDef(
            stageNumber = 8, title = "Bab 8", subtitle = "Malaikat Kertas Konan",
            assignedHero = CharacterId.NARUTO, enemyId = CharacterId.KONAN, monsterId = "akatsuki_konan",
            arenaId = ArenaId.ATAP_HOKAGE, coinReward = 1400, replayReward = 280,
            preDialog = listOf(
                StoryDialogLine("Konan", CharacterId.KONAN, "Aku tidak akan membiarkan siapa pun menemui Pain.", isEnemy = true),
                StoryDialogLine("Naruto", CharacterId.NARUTO, "Aku akan membawa kedamaian ke dunia shinobi!")
            ),
            postDialog = listOf(
                StoryDialogLine("Naruto", CharacterId.NARUTO, "Langit mulai gelap... Madara muncul di balik kabut!")
            )
        ),
        StoryStageDef(
            stageNumber = 9, title = "Bab 9", subtitle = "Edo Tensei: Madara Uchiha",
            assignedHero = CharacterId.HASHIRAMA, enemyId = CharacterId.MADARA, monsterId = "madara_edo_tensei",
            arenaId = ArenaId.KONOHA_MALAM, coinReward = 1800, replayReward = 350, isShadowEza = true,
            preDialog = listOf(
                StoryDialogLine("Madara", CharacterId.MADARA, "Aku telah menunggumu, Hashirama!", isEnemy = true),
                StoryDialogLine("Hashirama", CharacterId.HASHIRAMA, "Hentikan kegilaanmu, Madara!"),
                StoryDialogLine("Madara", CharacterId.MADARA, "Saksikan kekuatan Susanoo Biru!", isEnemy = true)
            ),
            postDialog = listOf(
                StoryDialogLine("Hashirama", CharacterId.HASHIRAMA, "Dia mundur... sekarang giliran Naruto menghadapi Pain!")
            )
        ),
        StoryStageDef(
            stageNumber = 10, title = "Bab 10", subtitle = "Puncak Konoha: Pain Tendo",
            assignedHero = CharacterId.NARUTO, enemyId = CharacterId.PAIN, monsterId = "pain_tendo_boss",
            arenaId = ArenaId.ATAP_HOKAGE, coinReward = 3000, replayReward = 500, isBoss = true,
            preDialog = listOf(
                StoryDialogLine("Pain Tendo", CharacterId.PAIN, "Dunia akan mengenal rasa sakit sejati!", isEnemy = true),
                StoryDialogLine("Naruto", CharacterId.NARUTO, "Selama aku masih berdiri, Konoha takkan hancur!"),
                StoryDialogLine("Sasuke", CharacterId.SASUKE, "Jangan kalah, Naruto."),
                StoryDialogLine("Sakura", CharacterId.SAKURA, "Kami semua mendukungmu!"),
                StoryDialogLine("Pain Tendo", CharacterId.PAIN, "Rasakan Shinra Tensei!", isEnemy = true)
            ),
            postDialog = listOf(
                StoryDialogLine("Naruto", CharacterId.NARUTO, "Desa Konoha selamat, dattebayo!"),
                StoryDialogLine("Sakura", CharacterId.SAKURA, "Terima kasih, Naruto!"),
                StoryDialogLine("Kakashi", CharacterId.KAKASHI, "Kalian bertiga memang Tim 7 terbaik."),
                StoryDialogLine("Naruto", CharacterId.NARUTO, "Ayo makan ramen Ichiraku pakai Ryo hadiah kita!")
            )
        )
    )
}
