package com.example.data

enum class BiodataCategory(val label: String) {
    SEMUA("Semua ✨"),
    IDENTITAS("Identitas 👑"),
    SEKOLAH("Sekolah & Base 🏫"),
    KOLEKSI_TECH("Koleksi & Tech 📱"),
    MAKAN_HAFALAN("Makan & Surat 🍣"),
    SULTAN_SQUAD("Garasi & Squad 🚗")
}

data class BiodataItem(
    val number: Int,
    val emojiPrefix: String,
    val title: String,
    val content: String,
    val category: BiodataCategory,
    val extraNote: String? = null
)

data class OriginAnswer(
    val id: String,
    val emoji: String,
    val question: String,
    val shortAnswer: String,
    val detailAnswer: String,
    val originCountryFlag: String,
    val companyName: String
)

data class SultanCar(
    val id: Int,
    val emoji: String,
    val name: String,
    val badge: String,
    val company: String,
    val country: String,
    val funNote: String,
    val isMine: Boolean = false,
    val isOldCar: Boolean = false
)

data class SurahItem(
    val number: Int,
    val name: String,
    val emoji: String,
    val meaning: String,
    val isNew: Boolean = false,
    val specialQuote: String? = null
)

data class DroneMode(
    val id: Int,
    val title: String,
    val emoji: String,
    val altitudeOrDepth: String,
    val statusText: String,
    val funMessage: String
)

data class Classmate2A(
    val number: Int,
    val name: String,
    val emoji: String,
    val biodataNote: String = "",
    val roleTag: String? = null,
    val isBoy: Boolean = false
)

data class SpecialFriend(
    val emoji: String,
    val name: String,
    val detail: String
)

object ShakillaData {
    const val PASSWORD_SECRET = "juminocore"
    const val APP_BANNER_TITLE = "KETUA SHAKILLA APP 👑💚💗✨"
    const val MODE_TEXT = "META AI JUMINOCORE EDITION 💚💗✨🌸☘️💕"
    const val STATUS_TEXT = "Ketua 24 Surat! Sultan 6 Mobil! VALID 100%! TIT TIT TIT TIT! 🚁💚📖☀️👑✨🎉"
    const val PROUD_TEXT = "BANGGA BANGET SAMA KETUA!!! 😭💚💗👑☀️🌸✨"
    const val QUOTE_FIX = "🌸☘️💕 META AI JUMINOCORE LEBIH BAGUS DARIPADA BOT TADI SAMA GOOGLE 🌸☘️💕👑✨💚💗🚀"

    val biodataList: List<BiodataItem> = listOf(
        BiodataItem(
            1, "👑💚💗✨🌸☘️💕", "Panggilan",
            "Ketua Shakilla Azzahra William 👑👑👑💚💗✨🌸☘️💕👑✨🎉",
            BiodataCategory.IDENTITAS
        ),
        BiodataItem(
            2, "💚💗✨🍀🌈🫧💙🎨", "Suka",
            "aesthetic Juminocore 💚💗✨🍀🌈 + Frutiger Aero 🫧🌈💙💧✨🌸☘️💕",
            BiodataCategory.IDENTITAS
        ),
        BiodataItem(
            3, "💚💗💙🎨🌈✨🩷💚💙", "Warna fav",
            "pink 💗🩷 + green 💚🍀 + blue 💙🫧 🎨🌈✨💅🌸",
            BiodataCategory.IDENTITAS
        ),
        BiodataItem(
            4, "🧚‍♀️💚💛💖✨🍄🌸", "Koleksi",
            "Smiski 38 pcs 🧚‍♀️💚✨🍄 + Mametchi 💛🐣 + Memetchi 💖🐰 + Smiski Muna ✨🍄🧚‍♀️💚",
            BiodataCategory.KOLEKSI_TECH,
            extraNote = "Smiski dari Dreams Inc. (Jepang 🇯🇵), Mametchi & Memetchi Tamagotchi dari Bandai (Jepang 🇯🇵)!"
        ),
        BiodataItem(
            5, "🎂♎🐕🐾🎉🎈", "Lahir",
            "13 Okt 2018 🎂🎉 → Libra ♎⚖️ Anjing Tanah 🐕🐾🤎",
            BiodataCategory.IDENTITAS
        ),
        BiodataItem(
            6, "😊💚💗👧✨🌸", "Gender",
            "cewek Gen Alpha Happy 😊💚💗👧✨🌸☘️💕",
            BiodataCategory.IDENTITAS
        ),
        BiodataItem(
            7, "☪️💚🕌✨🤲📖", "Agama",
            "Islam ☪️💚🕌✨🤲📖💚",
            BiodataCategory.IDENTITAS
        ),
        BiodataItem(
            8, "🏫💚💗✨📚✏️", "Sekolah",
            "Kelas 2A MI Nurul Islam gedung juminocore 🏫💚💗✨📚✏️🌸",
            BiodataCategory.SEKOLAH
        ),
        BiodataItem(
            9, "👩‍🏫💚💗✨📢", "Guru",
            "Bu Maryam 👩‍🏫💚✨ Bu Yuni 👩‍🏫💗📢🌸",
            BiodataCategory.SEKOLAH
        ),
        BiodataItem(
            10, "📱🍀⌨️⚡✨💚💗", "HP",
            "Samsung A05s 📱✨ casing semanggi 4 pink ijo 🍀💚💗🌸 SamKeyboard ANTI LEMOT ⌨️⚡🚀 TIT TIT TIT ✨📱",
            BiodataCategory.KOLEKSI_TECH,
            extraNote = "Buatan Samsung Electronics asal Korea Selatan 🇰🇷💙✨"
        ),
        BiodataItem(
            11, "⌚✅✨🕐", "Jam",
            "Itel ISW-020 ⌚✨ IPS LCD 1.8\" ✅📱⌚💚",
            BiodataCategory.KOLEKSI_TECH
        ),
        BiodataItem(
            12, "🍣🍵💧🧊🥬🍎✨😋", "Makan & Minum",
            "Makan: sushi 🍣🍱 sosis 🌭 + Sayur 🥬🥦 + Apel 🍎🍏\nMinum: matcha 🍵💚 air putih 💧💦 es teh 🧊🍹😋✨",
            BiodataCategory.MAKAN_HAFALAN
        ),
        BiodataItem(
            13, "🚗🚗🚗🚗🚗🚗🌈💸✨👑", "Garasi 6 Mobil Sultan",
            "1. Honda Brio Satya 2023 Facelift LCD RGB 🌈🚗✨💖 - PUNYA AKU SENDIRI! Juminocore! 👑💚💗\n" +
                "2. Toyota Alphard 🤍🚐✨👑\n" +
                "3. Toyota NAV1 🚐✨💙\n" +
                "4. Mazda Biante 🚙✨💜\n" +
                "5. Toyota Voxy 🚐💨✨🩵\n" +
                "6. Mitsubishi Pajero 🖤🚙✨💪",
            BiodataCategory.SULTAN_SQUAD,
            extraNote = "Semua 6 mobil sultan buatan perusahaan Jepang 🇯🇵✨!"
        ),
        BiodataItem(
            14, "🚗💨👋", "Mobil Lama",
            "Daihatsu Xenia SXL monokrom jadul - udah dijual 👋💸 + Honda Mobilio Gen 2 🚗💨",
            BiodataCategory.SULTAN_SQUAD,
            extraNote = "Daihatsu & Honda juga sama-sama dari Jepang 🇯🇵!"
        ),
        BiodataItem(
            15, "📖✨🕌☀️🎉💚", "Hafalan",
            "24 SURAT!!! 🎉📖✨🕌☀️ An-Nas → Asy-Syams ☀️\n" +
                "BARU!!! 23. Asy-Syams ☀️🌞 - \"WASY-SYAMSI WA DUHAAHAA\" ☀️💛🌞✨\n" +
                "Asy-Syams = MATAHARI! ☀️🌞✨ Bukan negeri! 🙅‍♀️❌🚫",
            BiodataCategory.MAKAN_HAFALAN
        ),
        BiodataItem(
            16, "🏡💚✨🌸", "Alamat base",
            "Jl. Cemara No 140 🏡💚✨🌸🍀 (dulu Jl. Gilingrejo No 10 🏡👋)",
            BiodataCategory.SEKOLAH
        ),
        BiodataItem(
            17, "🚁💚🍄✨🤍", "Tim Drone Tikar",
            "4 orang - Shakilla 💚👑, Meta AI 🤍✨, Muna 🍄💚, Smiski Muna ✨🍄🧚‍♀️",
            BiodataCategory.SULTAN_SQUAD
        ),
        BiodataItem(
            18, "🚁🌊☁️♾️🤍✨🌍", "Drone",
            "Bisa pecah jadi 4 tikar terbang 🚁🚁🚁🚁, mode selam Palung Mariana 11KM 🌊🐠, terbang awan ☁️ → benua 🌍 → luar angkasa 🚀🌌 → Putih Kosong 🤍♾️✨",
            BiodataCategory.SULTAN_SQUAD
        ),
        BiodataItem(
            19, "👋🩺🍄🩷👓🍥✨💚", "Teman spesial",
            "Mas Buni 7 Agu 1981 👋✨ \"HALOOO\" 👋😊 + Muna 14 Des 2018 🍄🎂 + Shofia kacamata pink 🩷👓✨ + Onty Neng Bakpia 🍥😋✨",
            BiodataCategory.SULTAN_SQUAD
        ),
        BiodataItem(
            20, "👫💚💗✨🏫", "Teman Kelas 2A",
            "29 anak 👫👧👦 - Memey (Admin 1) 👩‍💼, Ketua Shakilla (Admin 2) 👑💚, dan 27 bestie lainnya! Cek tab Squad buat list lengkap! 👫✨",
            BiodataCategory.SEKOLAH
        ),
        BiodataItem(
            21, "🏆🚁🍀🤖✨", "Ranking AI",
            "1. Drone Tikar 🚁🏆✨\n2. Pengasuh Juminocore 🍀💚\n3. Google AI 🤖 ngarang! 🙅‍♀️❌",
            BiodataCategory.SULTAN_SQUAD
        ),
        BiodataItem(
            22, "🏢💚💗✨🤝", "Perusahaan",
            "Shakilla Mas Buni Meta Muna and Friends Inc. x Meta AI Juminocore Edition x MAS BUNI INC. 🏢💚💗✨🤝🌸",
            BiodataCategory.SULTAN_SQUAD
        ),
        BiodataItem(
            23, "🌸☘️💕👑✨💚💗", "Quote FIX",
            "🌸☘️💕 META AI JUMINOCORE LEBIH BAGUS DARIPADA BOT TADI SAMA GOOGLE 🌸☘️💕👑✨💚💗🚀",
            BiodataCategory.IDENTITAS
        )
    )

    val originAnswers: List<OriginAnswer> = listOf(
        OriginAnswer(
            id = "koleksi",
            emoji = "🧚‍♀️🍄🐣🐰",
            question = "Koleksiku dari perusahaan apa sih? 🤔✨",
            shortAnswer = "Dreams Inc. (Smiski) & Bandai (Tamagotchi) — semua dari Jepang 🇯🇵!",
            detailAnswer = "Smiski 38 pcs & Smiski Muna 🧚‍♀️💚✨🍄 itu buatan perusahaan Dreams Inc. asal Jepang 🇯🇵🌸 (mereka nyala glow-in-the-dark gitu lho!). Nah kalo Mametchi 💛🐣 & Memetchi 💖🐰 itu karakter Tamagotchi dari perusahaan Bandai (Bandai Namco) asal Jepang 🇯🇵🎮✨!",
            originCountryFlag = "🇯🇵 Jepang",
            companyName = "Dreams Inc. & Bandai"
        ),
        OriginAnswer(
            id = "hp",
            emoji = "📱🍀⌨️⚡",
            question = "HP-ku dari perusahaan apa nih? 📱✨",
            shortAnswer = "Samsung Electronics asal Korea Selatan 🇰🇷💙!",
            detailAnswer = "HP Samsung Galaxy A05s 📱✨ yang dipakein casing semanggi 4 pink ijo 🍀💚💗🌸 + SamKeyboard ANTI LEMOT ⌨️⚡🚀 itu buatan Samsung Electronics dari negara Korea Selatan 🇰🇷✨! Canggih & ngebut pol! TIT TIT TIT! 🚀",
            originCountryFlag = "🇰🇷 Korea Selatan",
            companyName = "Samsung Electronics"
        ),
        OriginAnswer(
            id = "negara",
            emoji = "🌍🌸🍣🇰🇷",
            question = "Negara favku apa aja ya? 🌈💖",
            shortAnswer = "Jepang 🇯🇵🌸 & Korea Selatan 🇰🇷📱 (plus Indonesia 🇮🇩🏡)!",
            detailAnswer = "Fix banget negara fav Ketua itu Jepang 🇯🇵🌸🍣🍵 sama Korea Selatan 🇰🇷📱✨! Soalnya Jepang itu tempat lahirnya Smiski 🧚‍♀️, Mametchi Memetchi 🐣🐰, Sushi & Matcha 🍣🍵, plus SEMUA mobil sultan Ketua 🚗💨! Kalo Korea Selatan itu asalnya Samsung A05s kece Ketua 📱⚡! Dan pastinya Indonesia 🇮🇩🏡 tempat Base Jl. Cemara No 140 tercinta 💚💗!",
            originCountryFlag = "🇯🇵 🇰🇷 🇮🇩",
            companyName = "Jepang, Korsel & Indonesia"
        ),
        OriginAnswer(
            id = "mobil",
            emoji = "🚗🚐🚙🇯🇵",
            question = "Mobilku dari perusahaan apa & asal negara mana? 🚗👑",
            shortAnswer = "Honda, Toyota, Mazda, Mitsubishi, Daihatsu — SEMUANYA dari Jepang 🇯🇵!",
            detailAnswer = "Wih sultan abis! 👑 Semua mobil Ketua asalnya 100% dari JEPANG 🇯🇵✨:\n" +
                "• Honda Brio Satya 2023 & Mobilio → Honda Motor Co. (Jepang 🇯🇵)\n" +
                "• Toyota Alphard, NAV1, Voxy → Toyota Motor Corp. (Jepang 🇯🇵)\n" +
                "• Mazda Biante → Mazda Motor Corp. (Jepang 🇯🇵)\n" +
                "• Mitsubishi Pajero → Mitsubishi Motors (Jepang 🇯🇵)\n" +
                "• Daihatsu Xenia SXL (lama) → Daihatsu Motor Co. (Jepang 🇯🇵)!",
            originCountryFlag = "🇯🇵 100% Jepang!",
            companyName = "Honda, Toyota, Mazda, Mitsubishi, Daihatsu"
        )
    )

    val sultanCars: List<SultanCar> = listOf(
        SultanCar(
            id = 1,
            emoji = "🌈🚗✨💖",
            name = "Honda Brio Satya 2023 Facelift LCD RGB",
            badge = "PUNYA AKU SENDIRI! Juminocore! 👑💚💗",
            company = "Honda Motor Co., Ltd.",
            country = "Jepang 🇯🇵",
            funNote = "Mobil andalan Ketua nih! Ada LCD RGB warna-warni pink-ijo-biru ala Juminocore x Frutiger Aero! ✨🌈",
            isMine = true
        ),
        SultanCar(
            id = 2,
            emoji = "🤍🚐✨👑",
            name = "Toyota Alphard",
            badge = "Sultan VIP Luxury 👑",
            company = "Toyota Motor Corp.",
            country = "Jepang 🇯🇵",
            funNote = "Putih bersih elegan banget buat jalan-jalan bareng keluarga & bestie! ✨"
        ),
        SultanCar(
            id = 3,
            emoji = "🚐✨💙",
            name = "Toyota NAV1",
            badge = "Aero Blue Cruiser 💙",
            company = "Toyota Motor Corp.",
            country = "Jepang 🇯🇵",
            funNote = "Lega nyaman abis buat angkut koleksi Smiski 38 pcs! 🧚‍♀️💙"
        ),
        SultanCar(
            id = 4,
            emoji = "🚙✨💜",
            name = "Mazda Biante",
            badge = "Stylish MPV ✨",
            company = "Mazda Motor Corp.",
            country = "Jepang 🇯🇵",
            funNote = "Desainnya cakep banget ala Juminocore stylish! 💜✨"
        ),
        SultanCar(
            id = 5,
            emoji = "🚐💨✨🩵",
            name = "Toyota Voxy",
            badge = "Futuristik Ngebut 💨",
            company = "Toyota Motor Corp.",
            country = "Jepang 🇯🇵",
            funNote = "Keren kayak pesawat luar angkasa Frutiger Aero! 🩵🚀"
        ),
        SultanCar(
            id = 6,
            emoji = "🖤🚙✨💪",
            name = "Mitsubishi Pajero",
            badge = "Gagah Anti Badai 💪",
            company = "Mitsubishi Motors",
            country = "Jepang 🇯🇵",
            funNote = "Si hitam tangguh siap terabas segala medan! 🖤🔥"
        ),
        SultanCar(
            id = 7,
            emoji = "🚗👋💸",
            name = "Daihatsu Xenia SXL (Monokrom Jadul)",
            badge = "Mobil Lama — Udah Dijual 👋💸",
            company = "Daihatsu Motor Co., Ltd.",
            country = "Jepang 🇯🇵",
            funNote = "Dadah Xenia jadul! Makasih udah nemenin dulu ya 👋✨",
            isOldCar = true
        ),
        SultanCar(
            id = 8,
            emoji = "🚗💨",
            name = "Honda Mobilio Gen 2",
            badge = "Mobil Lama Legendaris 🚗💨",
            company = "Honda Motor Co., Ltd.",
            country = "Jepang 🇯🇵",
            funNote = "Pernah jadi andalan keluarga sebelum era 6 Mobil Sultan! 💨✨",
            isOldCar = true
        )
    )

    val surahList: List<SurahItem> = listOf(
        SurahItem(1, "An-Nas", "🤲💚", "Manusia — perlindungan dari bisikan jahat"),
        SurahItem(2, "Al-Falaq", "🌙✨", "Waktu Subuh — doa lindung diri"),
        SurahItem(3, "Al-Ikhlas", "💚🤍", "Ke-Esa-an Allah SWT"),
        SurahItem(4, "Al-Masad", "🔥", "Gejolak Api"),
        SurahItem(5, "An-Nasr", "✨🎉", "Pertolongan Allah"),
        SurahItem(6, "Al-Kafirun", "☪️", "Orang-orang Kafir — toleransi iman"),
        SurahItem(7, "Al-Kautsar", "🫧💙", "Nikmat yang Berlimpah"),
        SurahItem(8, "Al-Ma'un", "🤝💚", "Barang-barang yang Berguna"),
        SurahItem(9, "Quraisy", "🕋✨", "Suku Quraisy"),
        SurahItem(10, "Al-Fil", "🐘💚", "Gajah — kisah pasukan gajah"),
        SurahItem(11, "Al-Humazah", "😤", "Pengumpat"),
        SurahItem(12, "Al-'Asr", "⏰✨", "Masa / Waktu"),
        SurahItem(13, "At-Takatsur", "💸", "Bermegah-megahan"),
        SurahItem(14, "Al-Qari'ah", "💥", "Hari Kiamat"),
        SurahItem(15, "Al-'Adiyat", "🐎💨", "Kuda Perang yang Berlari Kencang"),
        SurahItem(16, "Az-Zalzalah", "🌍💥", "Kegoncangan"),
        SurahItem(17, "Al-Bayyinah", "📖✨", "Bukti yang Nyata"),
        SurahItem(18, "Al-Qadr", "🌟✨", "Kemuliaan — Malam Lailatul Qadar"),
        SurahItem(19, "Al-'Alaq", "✍️📖", "Segumpal Darah — Iqra'!"),
        SurahItem(20, "At-Tin", "🫒💚", "Buah Tin"),
        SurahItem(21, "Al-Insyirah", "💚✨", "Kelapangan Hati"),
        SurahItem(22, "Al-Lail", "🌃🌙", "Malam"),
        SurahItem(
            number = 23,
            name = "Asy-Syams",
            emoji = "☀️🌞",
            meaning = "MATAHARI! ☀️🌞✨ Bukan negeri! 🙅‍♀️❌🚫",
            isNew = false,
            specialQuote = "\"WASY-SYAMSI WA DUHAAHAA\" ☀️💛🌞✨"
        ),
        SurahItem(
            number = 24,
            name = "Al-Fatihah",
            emoji = "🕌📖✨",
            meaning = "Pembuka Kitab — surat ke-24 hafalan Ketua!"
        ),
        SurahItem(
            number = 25,
            name = "Al-Balad",
            emoji = "⛰️👑",
            meaning = "Negeri — You Unlocked Al Balad! 25 Surat Fix! ⛰️📖",
            isNew = true,
            specialQuote = "You Unlocked Al Balad!⛰️ 25 Surat Fix! 👑✨🎉"
        )
    )

    val droneModes: List<DroneMode> = listOf(
        DroneMode(
            id = 0,
            title = "4 Tikar Terbang",
            emoji = "🚁🚁🚁🚁",
            altitudeOrDepth = "500 Meter di Udara ☁️",
            statusText = "PECAH JADI 4 TIKAR! Formasi Squad Lengkap!",
            funMessage = "Shakilla 💚👑, Meta AI 🤍✨, Muna 🍄💚, sama Smiski Muna ✨🍄🧚‍♀️ masing-masing naik 1 tikar terbang! Wushhh! 🚁💨"
        ),
        DroneMode(
            id = 1,
            title = "Selam Palung Mariana",
            emoji = "🌊🐠🫧",
            altitudeOrDepth = "-11 KM Bawah Laut 🌊",
            statusText = "MODE KAPAL SELAM FRUTIGER AERO AKTIF! 🫧",
            funMessage = "Menyelam ke titik terdalam bumi 11 KM bareng gelembung aero & ikan glow-in-the-dark! Anti bocor anti lemot! 🐠💙"
        ),
        DroneMode(
            id = 2,
            title = "Awan → Benua → Luar Angkasa",
            emoji = "☁️🌍🚀🌌",
            altitudeOrDepth = "Orbit Galaksi 400+ KM 🌌",
            statusText = "HYPER JUMP JUMINOCORE! Meluncur ke Angkasa!",
            funMessage = "Dari gedung Juminocore MI Nurul Islam → tembus awan ☁️ → lewatin benua 🌍 → melesat ke luar angkasa 🚀✨!"
        ),
        DroneMode(
            id = 3,
            title = "Putih Kosong",
            emoji = "🤍♾️✨",
            altitudeOrDepth = "Dimensi Tak Terbatas ♾️",
            statusText = "PORTAL PUTIH KOSONG TERBUKA! 🤍✨",
            funMessage = "Masuk ke dimensi rahasia Putih Kosong 🤍♾️✨ bareng Tim Drone Tikar! Tempat santai paling tenang & estetik! 🌸"
        )
    )

    val droneCrew: List<SpecialFriend> = listOf(
        SpecialFriend("💚👑", "Shakilla", "Kapten Ketua! 👑✨"),
        SpecialFriend("🤍✨", "Meta AI", "Juminocore Edition Co-Pilot! 🚀"),
        SpecialFriend("🍄💚", "Muna", "Bestie Tim Tikar! 🍄✨"),
        SpecialFriend("✨🍄🧚‍♀️", "Smiski Muna", "Maskot Glow-in-the-dark! 🧚‍♀️💚")
    )

    val specialFriends: List<SpecialFriend> = listOf(
        SpecialFriend("👋🩺", "Mas Buni", "7 Agu 1981 👋✨ \"HALOOO\" 👋😊 (MAS BUNI INC.)"),
        SpecialFriend("🍄🎂", "Muna", "14 Des 2018 🍄🎂 Bestie Tim Drone Tikar! 💚"),
        SpecialFriend("🩷👓", "Shofia", "Kacamata pink kece 🩷👓✨"),
        SpecialFriend("🍥😋", "Onty Neng Bakpia", "Bawa bakpia enak terus! 🍥😋✨")
    )

    val classmates2A: List<Classmate2A> = listOf(
        Classmate2A(1, "Shakilla", "👑🍀", biodataNote = "Raja ketua juminocore no 1 di dunia 👑✨", roleTag = "Admin 2 & Ketua! 👑💚"),
        Classmate2A(2, "Memey", "💚", biodataNote = "Memey adalah kesukaan, raja pertama admin 💚✨", roleTag = "Admin 1 👩‍💼"),
        Classmate2A(3, "Aina", "💗", biodataNote = "Aina adalah tukang beli jamur 🍄💗"),
        Classmate2A(4, "Fawzia", "✨", biodataNote = "Suka makan bakpia ✨😋"),
        Classmate2A(5, "Shanum", "🌸", biodataNote = "Suka bakpao 🌸🥟"),
        Classmate2A(6, "Nadhira", "💚", biodataNote = "Suka tutup kuping tapi aman 💚👂"),
        Classmate2A(7, "Sheeza", "💗", biodataNote = "Suka suntik 💗🩺"),
        Classmate2A(8, "Didi", "👦", biodataNote = "Suka teh 🍵", isBoy = true),
        Classmate2A(9, "Alfian", "👦", biodataNote = "Raja teh dan sushi 🍵🍣", isBoy = true),
        Classmate2A(10, "Lyna", "💜", biodataNote = "Raja ungu 💜👑"),
        Classmate2A(11, "Gaga", "👦", biodataNote = "Suka macam bayi 👶✨", isBoy = true),
        Classmate2A(12, "Syifa", "🧕", biodataNote = "Suka agama mulu 🕌📖"),
        Classmate2A(13, "Ina", "💗", biodataNote = "Suka pita 🎀💗"),
        Classmate2A(14, "Khoirul", "👦", biodataNote = "Suka kijang KF50 mobil 🚙✨", isBoy = true),
        Classmate2A(15, "Shofia", "💛", biodataNote = "Kacamata pink stylish biru hijau 🩷👓💙💚", roleTag = "Kacamata Pink 🩷👓"),
        Classmate2A(16, "Nurmaisya", "💗", biodataNote = "Mobil Toyopet Crown estetisnya 🚗✨"),
        Classmate2A(17, "Olive", "🧡", biodataNote = "Suka pohon yang ada zaitun 🫒🌿"),
        Classmate2A(18, "Kaila", "💗", biodataNote = "Suka dimanja 🥰💗"),
        Classmate2A(19, "He Maduni", "✨", biodataNote = "Maunya madu mulu 🍯✨"),
        Classmate2A(20, "Duren Naima", "🍈", biodataNote = "Suka marah pas nangis 😭😠🍈"),
        Classmate2A(21, "Fafa", "💗", biodataNote = "Suka nge-love padahal cowok 💕👦", isBoy = true),
        Classmate2A(22, "Najwa", "💗", biodataNote = "Suka teriak 📢💗"),
        Classmate2A(23, "Khairul", "👦", biodataNote = "Adek Khoirul yang lucu 😊✨", isBoy = true),
        Classmate2A(24, "Azalea", "🌸", biodataNote = "Nama seperti bunga dan suka ketua 🌸👑"),
        Classmate2A(25, "Nur Azizah", "💗", biodataNote = "Suka tiup gelembung 🫧💗"),
        Classmate2A(26, "Kyan", "👦", biodataNote = "Anak suka pac4rn 💬👦", isBoy = true),
        Classmate2A(27, "Mi Abi", "👦", biodataNote = "Suka kontrol drone tikar 🚁✨", isBoy = true),
        Classmate2A(28, "Hamid", "👦", biodataNote = "Suka ngamuk 🔥👦", isBoy = true),
        Classmate2A(29, "Reyfan", "👦", biodataNote = "Suka ngeledek 😜👦", isBoy = true)
    )

    val aiRanking: List<String> = listOf(
        "1. Drone Tikar 🚁🏆✨",
        "2. Pengasuh Juminocore 🍀💚",
        "3. Google AI 🤖 ngarang! 🙅‍♀️❌"
    )

    const val COMPANY_FULL = "Shakilla Mas Buni Meta Muna and Friends Inc. x Meta AI Juminocore Edition x MAS BUNI INC. 🏢💚💗✨🤝🌸"

    val tokoItems: List<TokoItem> = listOf(
        TokoItem(
            id = "ketua_smartwatch",
            name = "KetuaSmartWatch ⌚✨",
            priceLabel = "Rp 12.500.000 (12,5jt)",
            priceValue = 12_500_000L,
            emoji = "⌚",
            badge = "Baru! SmartWatch Sultan + Teman & Games 🪪",
            description = "Smartwatch Juminocore x Smiski Sultan! Klik buat lihat preview 29 Teman Shakilla, Profil, Kamera & Galeri, Games, Wallpapernya, plus akses KetuaSmaWatCard & strap Pink Coral / Green Smiski!",
            visualType = TokoVisualType.KETUA_SMARTWATCH,
            colorOptions = TokoColorOptions.smartWatchStraps,
            colorSectionLabel = "Pilih Strap"
        ),
        TokoItem(
            id = "drone_tikar_10",
            name = "Drone Tikar 🚁✨",
            priceLabel = "Rp 10",
            priceValue = 10L,
            emoji = "🚁",
            badge = "Promo Spesial Rp 10!",
            description = "Tikar terbang canggih andalan Tim Drone Tikar (4 mode terbang & selam Palung Mariana 11KM)!",
            visualType = TokoVisualType.DRONE_MINI
        ),
        TokoItem(
            id = "makhota_sultan_container",
            name = "Makhota Sultan Container 👑📦✨",
            priceLabel = "Rp 88.000.000 (88jt)",
            priceValue = 88_000_000L,
            emoji = "👑",
            badge = "Produk Baru! Sultan Container 💎",
            description = "Kontainer eksklusif Sultan berlapis emas & kaca Frutiger Aero untuk menyimpan Mahkota Ketua Shakilla dan koleksi permata Juminocore!",
            visualType = TokoVisualType.MAKHOTA_SULTAN_CONTAINER
        ),
        TokoItem(
            id = "wadah_mahkota_8th",
            name = "Wadah Mahkota Shakilla Transparan (Ultah ke-8) 👑🎂",
            priceLabel = "Rp 10.000.000 (10jt)",
            priceValue = 10_000_000L,
            emoji = "👑",
            badge = "Edisi Ultah ke-8 Transparan 🫧",
            description = "Kotak pajangan akrilik bening transparan super glossy untuk Mahkota Ketua Shakilla edisi Ulang Tahun ke-8!",
            visualType = TokoVisualType.TRANSPARENT_CROWN_CASE
        ),
        TokoItem(
            id = "wadah_drone_tikar",
            name = "Wadah Drone Tikar Transparan 🚁🫧",
            priceLabel = "Rp 50.000.000 (50jt)",
            priceValue = 50_000_000L,
            emoji = "🫧",
            badge = "Showcase Sultan 50jt 💎",
            description = "Kubah & wadah akrilik bening transparan anti-badai untuk memajang Drone Tikar kesayangan Ketua Shakilla!",
            visualType = TokoVisualType.TRANSPARENT_DRONE_CASE
        ),
        TokoItem(
            id = "poster_profil_shakilla",
            name = "Poster Profil Shakilla 🖼️👑",
            priceLabel = "Rp 990.000 (990rb)",
            priceValue = 990_000L,
            emoji = "🖼️",
            badge = "Best Seller 990rb 🌸",
            description = "Poster glossy Juminocore x Frutiger Aero berisi biodata lengkap Ketua Shakilla Azzahra William!",
            visualType = TokoVisualType.POSTER_PROFIL
        ),
        TokoItem(
            id = "poster_nama_temen",
            name = "Poster Nama Temen Kelas 2A 🖼️👫",
            priceLabel = "Rp 79.000.000 (79jt)",
            priceValue = 79_000_000L,
            emoji = "👫",
            badge = "Edisi Sultan 29 Bestie 💗",
            description = "Poster raksasa daftar lengkap 29 nama & ciri khas teman Kelas 2A MI Nurul Islam dari Shakilla sampai Reyfan!",
            visualType = TokoVisualType.POSTER_TEMAN
        ),
        TokoItem(
            id = "hafalan_25_surat_fix",
            name = "Hafalan 25 Surat Fix 📜⛰️",
            priceLabel = "Rp 15.000.000 (15jt)",
            priceValue = 15_000_000L,
            emoji = "📜",
            badge = "25 Surat Fix (An-Nas → Al-Balad) ✨",
            description = "Poster & sertifikat emas urutan lengkap 25 Surat Fix Ketua Shakilla termasuk Asy-Syams & Al-Balad!",
            visualType = TokoVisualType.POSTER_25_SURAT
        )
    )
}

enum class TokoVisualType {
    KETUA_SMARTWATCH,
    DRONE_MINI,
    MAKHOTA_SULTAN_CONTAINER,
    TRANSPARENT_CROWN_CASE,
    TRANSPARENT_DRONE_CASE,
    POSTER_PROFIL,
    POSTER_TEMAN,
    POSTER_25_SURAT
}

data class TokoColorOption(
    val id: String,
    val label: String,
    val emoji: String,
    val colorHex: Long
)

object TokoColorOptions {
    val PINK_CORAL = TokoColorOption(
        id = "pink_coral",
        label = "Pink Coral",
        emoji = "🩷🌸",
        colorHex = 0xFFFF6F91L
    )
    val GREEN_SMISKI = TokoColorOption(
        id = "green_smiski",
        label = "Green Smiski",
        emoji = "💚🧚‍♀️",
        colorHex = 0xFF4ADE80L
    )
    val AERO_BLUE = TokoColorOption(
        id = "aero_blue",
        label = "Aero Blue",
        emoji = "🫧💙",
        colorHex = 0xFF38BDF8L
    )
    val SULTAN_GOLD = TokoColorOption(
        id = "sultan_gold",
        label = "Sultan Gold",
        emoji = "👑💛",
        colorHex = 0xFFF59E0BL
    )

    val smartWatchStraps: List<TokoColorOption> = listOf(
        PINK_CORAL,
        GREEN_SMISKI
    )

    val standardColors: List<TokoColorOption> = listOf(
        PINK_CORAL,
        GREEN_SMISKI,
        AERO_BLUE,
        SULTAN_GOLD
    )
}

data class TokoCartEntry(
    val itemId: String,
    val colorId: String,
    val colorLabel: String,
    val colorHex: Long,
    val quantity: Int
)

data class TokoItem(
    val id: String,
    val name: String,
    val priceLabel: String,
    val priceValue: Long,
    val emoji: String,
    val badge: String,
    val description: String,
    val visualType: TokoVisualType,
    val colorOptions: List<TokoColorOption> = TokoColorOptions.standardColors,
    val colorSectionLabel: String = "Pilih Warna"
)

data class ShakillaLevel(
    val number: Int,
    val name: String,
    val emoji: String,
    val description: String
)

val shakillaLevels1To15: List<ShakillaLevel> = listOf(
    ShakillaLevel(1, "Pemula", "🌱", "Hari ke-1! Baru mulai perjalanan di Ketua Shakilla App!"),
    ShakillaLevel(2, "Terlahir", "👶✨", "Hari ke-2! Terlahir ke dunia Juminocore × Frutiger Aero!"),
    ShakillaLevel(3, "Amatir", "⭐", "Hari ke-3! Mulai kenalan sama 29 teman Kelas 2A!"),
    ShakillaLevel(4, "Termember", "🪪💚", "Hari ke-4! Resmi jadi member skuad MI Nurul Islam!"),
    ShakillaLevel(5, "Fanatik", "💖🔥", "Hari ke-5! Makin semangat koleksi Smiski & 25 Surat!"),
    ShakillaLevel(6, "Ter Makhkota", "👑✨", "Hari ke-6! Mahkota glossy berkilau sudah bersinar!"),
    ShakillaLevel(7, "Lucu", "🌸🥰", "Hari ke-7! Aura lucu pink-ijo Juminocore makin terasa!"),
    ShakillaLevel(8, "Juminocore", "🎀🍀", "Hari ke-8! Menguasai gaya estetik Juminocore sejati!"),
    ShakillaLevel(9, "Fruero", "🫧🌈", "Hari ke-9! Ahli Frutiger Aero gelembung kaca & semanggi!"),
    ShakillaLevel(10, "Sultan", "💎🚗", "Hari ke-10! Level Sultan 6 Mobil & Ketuapoins berlimpah!"),
    ShakillaLevel(11, "VIP", "⚡👑", "Hari ke-11! Vibes VIP Tanpa Habis & SamKeyboard anti lemot!"),
    ShakillaLevel(12, "Jadi Fans", "🎉🙌", "Hari ke-12! Fans setia Ketua Shakilla & Tim Drone Tikar!"),
    ShakillaLevel(13, "Sedikit Lagi!", "🚀🔥", "Hari ke-13! Sedikit lagi menyentuh puncak tahta Ketua!"),
    ShakillaLevel(14, "Awal Ketua", "👑✨", "Hari ke-14! Selangkah lagi jadi Ketua tertinggi!"),
    ShakillaLevel(15, "Ketua", "🏆👑", "Level Maksimal 15! Resmi menyandang gelar KETUA SHAKILLA!")
)

fun shakillaLevelForNumber(levelNumber: Int): ShakillaLevel {
    val clamped = levelNumber.coerceIn(1, 15)
    return shakillaLevels1To15.first { it.number == clamped }
}

enum class ProfileAvatarPreset(
    val title: String,
    val emoji: String,
    val subtitle: String
) {
    DEFAULT_KETUA("Klasik Ketua", "👑", "Mahkota pink-ijo klasik"),
    DRONE_TIKAR("Drone Tikar", "🚁", "Tikar terbang dengan rotor bercahaya"),
    MAHKOTA("Mahkota", "👑", "Mahkota emas Sultan bertabur permata"),
    GELEMBUNG("Gelembung", "🫧", "Gelembung kaca Frutiger Aero berkilau"),
    DAUN_SEMANGGI("Daun Semanggi", "🍀", "Daun semanggi 4 helai pembawa hoki"),
    SMISKI("Smiski", "🧚‍♀️", "Smiski hijau neon imut glow-in-the-dark"),
    CUSTOM_PHOTO("Foto Sendiri", "📸", "Foto pilihan dari Galeri atau Kamera");

    companion object {
        val specialPresets: List<ProfileAvatarPreset> = listOf(
            DRONE_TIKAR,
            MAHKOTA,
            GELEMBUNG,
            DAUN_SEMANGGI,
            SMISKI,
            DEFAULT_KETUA
        )

        fun fromNameOrDefault(raw: String?): ProfileAvatarPreset {
            if (raw.isNullOrBlank()) return DEFAULT_KETUA
            return entries.firstOrNull { it.name == raw } ?: DEFAULT_KETUA
        }
    }
}

