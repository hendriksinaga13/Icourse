package com.example.data.local

import java.util.concurrent.TimeUnit

object SampleDataSeeder {
    const val DEMO_PARENT_ID = "user_parent_nadia"
    const val DEMO_ADMIN_ID = "user_admin_rina"
    const val DEMO_TEACHER_DIMAS_ID = "teacher_dimas"

    suspend fun seedIfEmpty(db: IcourseDatabase) {
        if (db.userAndConsentDao().countUsers() > 0) return

        val now = System.currentTimeMillis()
        val oneDayMs = TimeUnit.DAYS.toMillis(1)
        val oneHourMs = TimeUnit.HOURS.toMillis(1)

        // 1. Users (Orang Tua, Guru, Admin)
        db.userAndConsentDao().insertUsers(
            listOf(
                UserEntity(
                    id = DEMO_PARENT_ID,
                    role = UserRole.PARENT.name,
                    fullName = "Ibu Nadia Pratama",
                    email = "nadia.pratama@contoh.id",
                    phone = "0812-8890-4411",
                    parentPin = "1234",
                    timezone = TimezoneId.WIB.name,
                    createdAt = now - 15 * oneDayMs
                ),
                UserEntity(
                    id = "user_teacher_dimas",
                    role = UserRole.TEACHER.name,
                    fullName = "Kak Dimas Saputra, S.Pd.",
                    email = "dimas.guru@icourse.id",
                    phone = "0813-7701-1001",
                    timezone = TimezoneId.WIB.name,
                    createdAt = now - 60 * oneDayMs
                ),
                UserEntity(
                    id = "user_teacher_sari",
                    role = UserRole.TEACHER.name,
                    fullName = "Kak Sari Wulandari, S.Si.",
                    email = "sari.guru@icourse.id",
                    phone = "0813-7701-1002",
                    timezone = TimezoneId.WITA.name,
                    createdAt = now - 55 * oneDayMs
                ),
                UserEntity(
                    id = "user_teacher_budi",
                    role = UserRole.TEACHER.name,
                    fullName = "Kak Budi Hartono, M.Pd.",
                    email = "budi.guru@icourse.id",
                    phone = "0813-7701-1003",
                    timezone = TimezoneId.WIB.name,
                    createdAt = now - 40 * oneDayMs
                ),
                UserEntity(
                    id = "user_teacher_farhan",
                    role = UserRole.TEACHER.name,
                    fullName = "Kak Farhan Malik, S.Pd.",
                    email = "farhan.guru@icourse.id",
                    phone = "0813-7701-1004",
                    timezone = TimezoneId.WIT.name,
                    createdAt = now - 3 * oneDayMs
                ),
                UserEntity(
                    id = DEMO_ADMIN_ID,
                    role = UserRole.ADMIN.name,
                    fullName = "Rina Kusuma (Admin)",
                    email = "admin@icourse.id",
                    phone = "0811-2200-9900",
                    timezone = TimezoneId.WIB.name,
                    createdAt = now - 90 * oneDayMs
                )
            )
        )

        // 2. Parent Consent (awal: belum disetujui agar alur onboarding UU PDP dapat diuji langsung)
        db.userAndConsentDao().upsertParentConsent(
            ParentConsentEntity(
                parentId = DEMO_PARENT_ID,
                pdpAccepted = false,
                pdpAcceptedAt = null,
                termsVersion = "v1.0-2026",
                privacyVersion = "UU-PDP-v1.0",
                defaultPrivateRecordingConsent = true
            )
        )

        // 3. Education Levels (TK - SMA siap di DB, Tahap 1 hanya SD aktif)
        db.curriculumDao().insertEducationLevels(
            listOf(
                EducationLevelEntity("TK", "TK / PAUD", 1, isActive = false),
                EducationLevelEntity("SD", "Sekolah Dasar (SD)", 2, isActive = true),
                EducationLevelEntity("SMP", "Sekolah Menengah Pertama (SMP)", 3, isActive = false),
                EducationLevelEntity("SMA", "Sekolah Menengah Atas (SMA)", 4, isActive = false)
            )
        )

        // 4. Grades (TK A sampai SMA Kelas 12, Tahap 1 aktif SD Kelas 4-6)
        db.curriculumDao().insertGrades(
            listOf(
                GradeEntity("TK_A", "TK", "TK A", -1, isActive = false),
                GradeEntity("TK_B", "TK", "TK B", 0, isActive = false),
                GradeEntity("SD_1", "SD", "SD Kelas 1", 1, isActive = false),
                GradeEntity("SD_2", "SD", "SD Kelas 2", 2, isActive = false),
                GradeEntity("SD_3", "SD", "SD Kelas 3", 3, isActive = false),
                GradeEntity("SD_4", "SD", "SD Kelas 4", 4, isActive = true),
                GradeEntity("SD_5", "SD", "SD Kelas 5", 5, isActive = true),
                GradeEntity("SD_6", "SD", "SD Kelas 6", 6, isActive = true),
                GradeEntity("SMP_7", "SMP", "SMP Kelas 7", 7, isActive = false),
                GradeEntity("SMP_8", "SMP", "SMP Kelas 8", 8, isActive = false),
                GradeEntity("SMP_9", "SMP", "SMP Kelas 9", 9, isActive = false),
                GradeEntity("SMA_10", "SMA", "SMA Kelas 10", 10, isActive = false),
                GradeEntity("SMA_11", "SMA", "SMA Kelas 11", 11, isActive = false),
                GradeEntity("SMA_12", "SMA", "SMA Kelas 12", 12, isActive = false)
            )
        )

        // 5. Subjects (SD 4-6 aktif: Matematika, IPA, Bahasa Indonesia)
        db.curriculumDao().insertSubjects(
            listOf(
                SubjectEntity("SUBJ_SD_MTK", "SD", "Matematika", "math", "#1E78FF", isActive = true),
                SubjectEntity("SUBJ_SD_IPA", "SD", "IPA", "science", "#16A34A", isActive = true),
                SubjectEntity("SUBJ_SD_BIN", "SD", "Bahasa Indonesia", "language", "#FF6B35", isActive = true)
            )
        )

        // 6. Child Profiles (Minim Data sesuai UU PDP: hanya nama panggilan, kelas, avatar, batas waktu)
        db.childProfileDao().insertChildren(
            listOf(
                ChildProfileEntity(
                    id = "child_raka",
                    parentId = DEMO_PARENT_ID,
                    nickname = "Raka",
                    gradeId = "SD_5",
                    avatarKey = "roket",
                    dailyLimitMinutes = 60,
                    dailyUsedMinutes = 25,
                    lastStudyDateIso = "2026-12-15",
                    allowPrivateRecording = true,
                    totalStars = 145,
                    badgesCount = 3
                ),
                ChildProfileEntity(
                    id = "child_alya",
                    parentId = DEMO_PARENT_ID,
                    nickname = "Alya",
                    gradeId = "SD_4",
                    avatarKey = "bintang",
                    dailyLimitMinutes = 45,
                    dailyUsedMinutes = 45, // Untuk uji langsung status batas waktu harian tercapai
                    lastStudyDateIso = "2026-12-15",
                    allowPrivateRecording = true,
                    totalStars = 90,
                    badgesCount = 2
                )
            )
        )

        // 7. Chapters & 8. Quiz Questions (Tahap 2: 18 bab SD 4-6 & 54 soal berpembahasan)
        seedStage2CurriculumAndBadges(db, now, oneDayMs)
        seedTeachersScheduleBillingAndSupport(db, now, oneDayMs, oneHourMs)
    }

    suspend fun seedStage2IfNeeded(db: IcourseDatabase) {
        val now = System.currentTimeMillis()
        val oneDayMs = TimeUnit.DAYS.toMillis(1)
        if (db.learningProgressDao().countBadgeDefinitions() == 0 ||
            db.curriculumDao().countChapters() < 18 ||
            db.curriculumDao().countQuizQuestions() < 54
        ) {
            seedStage2CurriculumAndBadges(db, now, oneDayMs)
        }
    }

    private suspend fun seedStage2CurriculumAndBadges(
        db: IcourseDatabase,
        now: Long,
        oneDayMs: Long
    ) {
        // 18 Bab (SD Kelas 4, 5, 6 × Matematika, IPA, Bahasa Indonesia × 2 Bab)
        // Bab 1 = Gratis (Coba Gratis), Bab 2 = Langganan Belajar Mandiri
        db.curriculumDao().insertChapters(
            listOf(
                // === SD KELAS 4 ===
                ChapterEntity(
                    id = "ch_sd4_mtk_1",
                    gradeId = "SD_4",
                    subjectId = "SUBJ_SD_MTK",
                    orderIndex = 1,
                    title = "Pecahan Senilai & Perbandingan",
                    description = "Mengenal pecahan senilai menggunakan visual kue dan garis bilangan.",
                    videoStreamId = "bunny_sd4_mtk_01",
                    videoDurationSec = 420,
                    summaryContent = "• Pecahan senilai memiliki nilai yang sama walaupun pembilang dan penyebutnya berbeda.\n• Cara mencari: kalikan atau bagi pembilang dan penyebut dengan bilangan yang sama (bukan nol).\n• Contoh: 1/2 = 2/4 = 4/8 dan 2/3 = 4/6.\n• Tips cepat: gunakan perkalian silang untuk membandingkan dua pecahan berbeda penyebut.",
                    isPublished = true,
                    isFreePreview = true
                ),
                ChapterEntity(
                    id = "ch_sd4_mtk_2",
                    gradeId = "SD_4",
                    subjectId = "SUBJ_SD_MTK",
                    orderIndex = 2,
                    title = "Faktor, Kelipatan, KPK & FPB",
                    description = "Menentukan KPK dan FPB untuk menyelesaikan soal cerita sehari-hari.",
                    videoStreamId = "bunny_sd4_mtk_02",
                    videoDurationSec = 480,
                    summaryContent = "• Kelipatan Persekutuan Terkecil (KPK) berguna untuk soal jadwal bersama (misalnya lampu menyala bersamaan).\n• Faktor Persekutuan Terbesar (FPB) berguna untuk membagi benda sama banyak ke beberapa wadah.\n• Gunakan pohon faktor agar mudah melihat faktor prima setiap bilangan.",
                    isPublished = true,
                    isFreePreview = false
                ),
                ChapterEntity(
                    id = "ch_sd4_ipa_1",
                    gradeId = "SD_4",
                    subjectId = "SUBJ_SD_IPA",
                    orderIndex = 1,
                    title = "Bagian Tubuh Tumbuhan & Fotosintesis",
                    description = "Memahami peran akar, batang, daun, dan proses membuat makanan pada tumbuhan.",
                    videoStreamId = "bunny_sd4_ipa_01",
                    videoDurationSec = 480,
                    summaryContent = "• Akar menyerap air dan mineral serta menopang tumbuhan.\n• Batang mengalirkan air dari akar ke daun dan mengedarkan hasil fotosintesis.\n• Daun berklorofil melakukan fotosintesis dengan bantuan cahaya matahari, air, dan karbon dioksida untuk menghasilkan karbohidrat serta oksigen.",
                    isPublished = true,
                    isFreePreview = true
                ),
                ChapterEntity(
                    id = "ch_sd4_ipa_2",
                    gradeId = "SD_4",
                    subjectId = "SUBJ_SD_IPA",
                    orderIndex = 2,
                    title = "Wujud Zat & Perubahannya",
                    description = "Mengenal sifat benda padat, cair, gas, serta perubahan mencair, menguap, dan membeku.",
                    videoStreamId = "bunny_sd4_ipa_02",
                    videoDurationSec = 440,
                    summaryContent = "• Benda padat memiliki bentuk dan volume tetap.\n• Benda cair mengikuti bentuk wadahnya, sedangkan gas mengisi seluruh ruang.\n• Perubahan wujud: mencair (padat→cair), membeku (cair→padat), menguap (cair→gas), mengembun (gas→cair), dan menyublim (padat→gas).",
                    isPublished = true,
                    isFreePreview = false
                ),
                ChapterEntity(
                    id = "ch_sd4_bin_1",
                    gradeId = "SD_4",
                    subjectId = "SUBJ_SD_BIN",
                    orderIndex = 1,
                    title = "Kalimat Transitif & Intransitif",
                    description = "Membedakan kalimat yang memerlukan objek dan yang tidak memerlukan objek.",
                    videoStreamId = "bunny_sd4_bin_01",
                    videoDurationSec = 360,
                    summaryContent = "• Kalimat transitif memiliki objek (O) setelah predikat. Contoh: Alya membaca buku cerita.\n• Kalimat intransitif tidak memerlukan objek. Contoh: Raka tersenyum ceria di halaman.\n• Tips: tanyakan 'apa?' atau 'siapa?' setelah kata kerja untuk mengecek keberadaan objek.",
                    isPublished = true,
                    isFreePreview = true
                ),
                ChapterEntity(
                    id = "ch_sd4_bin_2",
                    gradeId = "SD_4",
                    subjectId = "SUBJ_SD_BIN",
                    orderIndex = 2,
                    title = "Memahami Unsur Cerita & Tokoh",
                    description = "Mengenali tokoh, watak, latar tempat, serta amanat dalam cerita anak.",
                    videoStreamId = "bunny_sd4_bin_02",
                    videoDurationSec = 390,
                    summaryContent = "• Tokoh adalah pelaku dalam cerita; watak adalah sifat tokoh (sabar, jujur, pemberani).\n• Latar mencakup tempat, waktu, dan suasana terjadinya cerita.\n• Amanat adalah pesan baik yang ingin disampaikan penulis kepada pembaca.",
                    isPublished = true,
                    isFreePreview = false
                ),

                // === SD KELAS 5 ===
                ChapterEntity(
                    id = "ch_sd5_mtk_1",
                    gradeId = "SD_5",
                    subjectId = "SUBJ_SD_MTK",
                    orderIndex = 1,
                    title = "Operasi Hitung Pecahan & Desimal",
                    description = "Penjumlahan, pengurangan, dan perkalian pecahan dengan cara mudah.",
                    videoStreamId = "bunny_sd5_mtk_01",
                    videoDurationSec = 510,
                    summaryContent = "• Untuk menjumlahkan atau mengurangkan pecahan berbeda penyebut, samakan penyebutnya terlebih dahulu menggunakan KPK.\n• Setelah penyebut sama, jumlahkan atau kurangkan pembilangnya.\n• Pada perkalian pecahan, kalikan langsung pembilang × pembilang dan penyebut × penyebut, lalu sederhanakan.",
                    isPublished = true,
                    isFreePreview = true
                ),
                ChapterEntity(
                    id = "ch_sd5_mtk_2",
                    gradeId = "SD_5",
                    subjectId = "SUBJ_SD_MTK",
                    orderIndex = 2,
                    title = "Volume Kubus & Balok",
                    description = "Menghitung volume bangun ruang kubus dan balok beserta satuan kubik.",
                    videoStreamId = "bunny_sd5_mtk_02",
                    videoDurationSec = 470,
                    summaryContent = "• Volume kubus = sisi × sisi × sisi (s³).\n• Volume balok = panjang × lebar × tinggi (p × l × t).\n• Pastikan seluruh satuan panjang (cm, m, dm) sudah sama sebelum mengalikan. Ingat: 1 dm³ = 1 liter.",
                    isPublished = true,
                    isFreePreview = false
                ),
                ChapterEntity(
                    id = "ch_sd5_ipa_1",
                    gradeId = "SD_5",
                    subjectId = "SUBJ_SD_IPA",
                    orderIndex = 1,
                    title = "Rantai Makanan & Ekosistem",
                    description = "Mengenal produsen, konsumen, dan pengurai dalam keseimbangan alam.",
                    videoStreamId = "bunny_sd5_ipa_01",
                    videoDurationSec = 450,
                    summaryContent = "• Produsen (tumbuhan hijau) membuat makanan sendiri melalui fotosintesis.\n• Konsumen tingkat I adalah herbivora, konsumen II & III adalah karnivora/omnivora.\n• Pengurai (jamur dan bakteri) menguraikan sisa makhluk hidup menjadi zat hara bagi tanah.",
                    isPublished = true,
                    isFreePreview = true
                ),
                ChapterEntity(
                    id = "ch_sd5_ipa_2",
                    gradeId = "SD_5",
                    subjectId = "SUBJ_SD_IPA",
                    orderIndex = 2,
                    title = "Cahaya, Bunyi & Sifat-Sifatnya",
                    description = "Mempelajari pemantulan cahaya, pembiasan, dan perambatan bunyi di sekitar kita.",
                    videoStreamId = "bunny_sd5_ipa_02",
                    videoDurationSec = 460,
                    summaryContent = "• Cahaya merambat lurus, dapat dipantulkan, menembus benda bening, dan dapat dibiaskan.\n• Bunyi dihasilkan oleh benda yang bergetar dan memerlukan medium (padat, cair, atau gas) untuk merambat.\n• Bunyi tidak dapat merambat di ruang hampa udara.",
                    isPublished = true,
                    isFreePreview = false
                ),
                ChapterEntity(
                    id = "ch_sd5_bin_1",
                    gradeId = "SD_5",
                    subjectId = "SUBJ_SD_BIN",
                    orderIndex = 1,
                    title = "Menemukan Ide Pokok Paragraf",
                    description = "Cara cepat mengenali kalimat utama dan kalimat penjelas dalam teks bacaan.",
                    videoStreamId = "bunny_sd5_bin_01",
                    videoDurationSec = 390,
                    summaryContent = "• Ide pokok adalah gagasan inti yang menjadi dasar pengembangan paragraf.\n• Paragraf deduktif memiliki kalimat utama di awal paragraf, sedangkan induktif di akhir paragraf.\n• Kalimat penjelas berfungsi merinci atau memberi contoh dari ide pokok.",
                    isPublished = true,
                    isFreePreview = true
                ),
                ChapterEntity(
                    id = "ch_sd5_bin_2",
                    gradeId = "SD_5",
                    subjectId = "SUBJ_SD_BIN",
                    orderIndex = 2,
                    title = "Majas & Bahasa Kiasan",
                    description = "Mengenal majas metafora, personifikasi, dan hiperbola dalam bacaan kreatif.",
                    videoStreamId = "bunny_sd5_bin_02",
                    videoDurationSec = 400,
                    summaryContent = "• Metafora membandingkan dua hal secara langsung (contoh: buah hati, bintang kelas).\n• Personifikasi memberi sifat manusia pada benda mati (contoh: angin berbisik lembut).\n• Hiperbola melebih-lebihkan pernyataan untuk memberi kesan kuat (contoh: suaranya menggelegar membelah langit).",
                    isPublished = true,
                    isFreePreview = false
                ),

                // === SD KELAS 6 ===
                ChapterEntity(
                    id = "ch_sd6_mtk_1",
                    gradeId = "SD_6",
                    subjectId = "SUBJ_SD_MTK",
                    orderIndex = 1,
                    title = "Luas & Keliling Lingkaran",
                    description = "Menggunakan konstanta pi (22/7 atau 3,14) untuk menghitung bangun datar lingkaran.",
                    videoStreamId = "bunny_sd6_mtk_01",
                    videoDurationSec = 540,
                    summaryContent = "• Diameter (d) = 2 × jari-jari (r).\n• Keliling lingkaran = 2 × π × r atau π × d.\n• Luas lingkaran = π × r × r.\n• Gunakan π = 22/7 jika jari-jari atau diameter kelipatan 7, dan π = 3,14 untuk bilangan lainnya.",
                    isPublished = true,
                    isFreePreview = true
                ),
                ChapterEntity(
                    id = "ch_sd6_mtk_2",
                    gradeId = "SD_6",
                    subjectId = "SUBJ_SD_MTK",
                    orderIndex = 2,
                    title = "Statistika: Mean, Median & Modus",
                    description = "Mengolah data nilai ulangan dengan rata-rata, nilai tengah, dan data terbanyak.",
                    videoStreamId = "bunny_sd6_mtk_02",
                    videoDurationSec = 490,
                    summaryContent = "• Mean (rata-rata) = jumlah seluruh data dibagi banyaknya data.\n• Median adalah nilai tengah setelah data diurutkan dari terkecil ke terbesar.\n• Modus adalah nilai atau data yang paling sering muncul.",
                    isPublished = true,
                    isFreePreview = false
                ),
                ChapterEntity(
                    id = "ch_sd6_ipa_1",
                    gradeId = "SD_6",
                    subjectId = "SUBJ_SD_IPA",
                    orderIndex = 1,
                    title = "Rangkaian Listrik Seri & Paralel",
                    description = "Membandingkan nyala lampu dan kelebihan rangkaian listrik di rumah.",
                    videoStreamId = "bunny_sd6_ipa_01",
                    videoDurationSec = 460,
                    summaryContent = "• Rangkaian seri disusun berurutan dalam satu jalur; jika satu lampu padam, semua ikut padam.\n• Rangkaian paralel memiliki cabang aliran listrik sendiri sehingga jika satu lampu padam, lampu lain tetap menyala.\n• Instalasi listrik di rumah umumnya menggunakan rangkaian paralel.",
                    isPublished = true,
                    isFreePreview = true
                ),
                ChapterEntity(
                    id = "ch_sd6_ipa_2",
                    gradeId = "SD_6",
                    subjectId = "SUBJ_SD_IPA",
                    orderIndex = 2,
                    title = "Tata Surya & Gerak Bumi",
                    description = "Mengenal planet-planet tata surya, rotasi bumi, dan revolusi bumi.",
                    videoStreamId = "bunny_sd6_ipa_02",
                    videoDurationSec = 500,
                    summaryContent = "• Matahari adalah pusat tata surya yang dikelilingi 8 planet (Merkurius hingga Neptunus).\n• Rotasi bumi (berputar pada porosnya selama ~24 jam) menyebabkan terjadinya siang dan malam.\n• Revolusi bumi (mengelilingi matahari selama 365¼ hari) menyebabkan pergantian musim.",
                    isPublished = true,
                    isFreePreview = false
                ),
                ChapterEntity(
                    id = "ch_sd6_bin_1",
                    gradeId = "SD_6",
                    subjectId = "SUBJ_SD_BIN",
                    orderIndex = 1,
                    title = "Teks Eksplanasi Ilmiah",
                    description = "Struktur pernyataan umum, deretan penjelas, dan interpretasi fenomena alam.",
                    videoStreamId = "bunny_sd6_bin_01",
                    videoDurationSec = 410,
                    summaryContent = "• Teks eksplanasi menjelaskan proses terjadinya fenomena alam atau sosial secara runtut.\n• Struktur: (1) Pernyataan Umum, (2) Deretan Penjelas (sebab-akibat), dan (3) Interpretasi/Kesimpulan.\n• Ditulis berdasarkan fakta ilmiah dan menggunakan kata hubung sebab-akibat seperti 'karena' dan 'sehingga'.",
                    isPublished = true,
                    isFreePreview = true
                ),
                ChapterEntity(
                    id = "ch_sd6_bin_2",
                    gradeId = "SD_6",
                    subjectId = "SUBJ_SD_BIN",
                    orderIndex = 2,
                    title = "Menulis Pidato Persuasif",
                    description = "Menyusun salam pembuka, isi ajakan positif, dan penutup pidato yang santun.",
                    videoStreamId = "bunny_sd6_bin_02",
                    videoDurationSec = 420,
                    summaryContent = "• Pidato persuasif bertujuan mengajak pendengar melakukan hal baik secara santun.\n• Struktur pidato: Salam pembuka, Pendahuluan, Isi pidato (fakta & ajakan), Penutup, dan Salam penutup.\n• Gunakan kalimat ajakan seperti 'Mari kita...' atau 'Ayo bersama-sama...'.",
                    isPublished = true,
                    isFreePreview = false
                )
            )
        )

        // 54 Soal Kuis Berpembahasan (3 soal per bab × 18 bab)
        db.curriculumDao().insertQuizQuestions(buildStage2QuizQuestions())

        // 6 Definisi Lencana (Gamifikasi)
        db.learningProgressDao().insertBadgeDefinitions(
            listOf(
                BadgeDefinitionEntity(
                    id = "badge_first_video",
                    title = "Penonton Hebat",
                    description = "Menyelesaikan 1 video pembelajaran sampai tuntas.",
                    iconKey = "video",
                    colorHex = "#1E78FF",
                    orderIndex = 1
                ),
                BadgeDefinitionEntity(
                    id = "badge_first_summary",
                    title = "Pembaca Rajin",
                    description = "Membaca dan menandai selesai 1 rangkuman bab.",
                    iconKey = "summary",
                    colorHex = "#16A34A",
                    orderIndex = 2
                ),
                BadgeDefinitionEntity(
                    id = "badge_first_quiz",
                    title = "Bintang Kuis",
                    description = "Menyelesaikan 1 kuis berpembahasan.",
                    iconKey = "quiz",
                    colorHex = "#FF6B35",
                    orderIndex = 3
                ),
                BadgeDefinitionEntity(
                    id = "badge_perfect_score",
                    title = "Skor Sempurna 100",
                    description = "Meraih nilai 100% pada salah satu kuis bab.",
                    iconKey = "trophy",
                    colorHex = "#FFB800",
                    orderIndex = 4
                ),
                BadgeDefinitionEntity(
                    id = "badge_star_150",
                    title = "Kolektor 150 Bintang",
                    description = "Mengumpulkan total minimal 150 bintang belajar.",
                    iconKey = "star",
                    colorHex = "#7C3AED",
                    orderIndex = 5
                ),
                BadgeDefinitionEntity(
                    id = "badge_all_subjects",
                    title = "Penjelajah 3 Mapel",
                    description = "Belajar di Matematika, IPA, dan Bahasa Indonesia.",
                    iconKey = "explore",
                    colorHex = "#0EA5E9",
                    orderIndex = 6
                )
            )
        )

        // Progres awal demo untuk Raka & Alya (hanya jika belum ada)
        if (db.learningProgressDao().getChapterProgressForChild("child_raka").isEmpty() &&
            db.childProfileDao().getChildById("child_raka") != null
        ) {
            db.learningProgressDao().insertChapterProgressList(
                listOf(
                    ChapterProgressEntity(
                        id = "child_raka_ch_sd5_mtk_1",
                        childId = "child_raka",
                        chapterId = "ch_sd5_mtk_1",
                        videoWatchedSec = 510,
                        videoCompleted = true,
                        summaryRead = true,
                        quizCompleted = true,
                        bestQuizScore = 100,
                        quizAttemptsCount = 1,
                        starsEarnedFromChapter = 50,
                        updatedAtMs = now - oneDayMs
                    ),
                    ChapterProgressEntity(
                        id = "child_raka_ch_sd5_ipa_1",
                        childId = "child_raka",
                        chapterId = "ch_sd5_ipa_1",
                        videoWatchedSec = 450,
                        videoCompleted = true,
                        summaryRead = true,
                        quizCompleted = false,
                        bestQuizScore = 0,
                        quizAttemptsCount = 0,
                        starsEarnedFromChapter = 25,
                        updatedAtMs = now - 6 * TimeUnit.HOURS.toMillis(1)
                    )
                )
            )
            db.learningProgressDao().insertQuizAttempts(
                listOf(
                    QuizAttemptEntity(
                        id = "qa_demo_raka_1",
                        childId = "child_raka",
                        chapterId = "ch_sd5_mtk_1",
                        scorePercent = 100,
                        correctCount = 3,
                        totalQuestions = 3,
                        starsEarned = 25,
                        completedAtMs = now - oneDayMs
                    )
                )
            )
            db.learningProgressDao().insertChildBadges(
                listOf(
                    ChildBadgeEntity("child_raka_badge_first_video", "child_raka", "badge_first_video", now - 2 * oneDayMs),
                    ChildBadgeEntity("child_raka_badge_first_summary", "child_raka", "badge_first_summary", now - 2 * oneDayMs),
                    ChildBadgeEntity("child_raka_badge_first_quiz", "child_raka", "badge_first_quiz", now - oneDayMs)
                )
            )
        }

        if (db.learningProgressDao().getChapterProgressForChild("child_alya").isEmpty() &&
            db.childProfileDao().getChildById("child_alya") != null
        ) {
            db.learningProgressDao().insertChapterProgressList(
                listOf(
                    ChapterProgressEntity(
                        id = "child_alya_ch_sd4_mtk_1",
                        childId = "child_alya",
                        chapterId = "ch_sd4_mtk_1",
                        videoWatchedSec = 420,
                        videoCompleted = true,
                        summaryRead = true,
                        quizCompleted = false,
                        bestQuizScore = 0,
                        quizAttemptsCount = 0,
                        starsEarnedFromChapter = 25,
                        updatedAtMs = now - oneDayMs
                    )
                )
            )
            db.learningProgressDao().insertChildBadges(
                listOf(
                    ChildBadgeEntity("child_alya_badge_first_video", "child_alya", "badge_first_video", now - oneDayMs),
                    ChildBadgeEntity("child_alya_badge_first_summary", "child_alya", "badge_first_summary", now - oneDayMs)
                )
            )
        }
    }

    private fun buildStage2QuizQuestions(): List<QuizQuestionEntity> = listOf(
        // SD 4 MTK 1
        QuizQuestionEntity("q_sd4_mtk_1_1", "ch_sd4_mtk_1", 1, "Pecahan yang senilai dengan 2/3 adalah ...", "4/5", "3/6", "4/6", "2/6", 2, "Kalikan pembilang dan penyebut dengan 2: (2×2)/(3×2) = 4/6."),
        QuizQuestionEntity("q_sd4_mtk_1_2", "ch_sd4_mtk_1", 2, "Bentuk paling sederhana dari pecahan 6/12 adalah ...", "1/2", "2/3", "3/4", "1/3", 0, "Bagi pembilang dan penyebut dengan 6: (6÷6)/(12÷6) = 1/2."),
        QuizQuestionEntity("q_sd4_mtk_1_3", "ch_sd4_mtk_1", 3, "Manakah tanda perbandingan yang tepat untuk 3/4 ... 2/4?", "<", ">", "=", "≤", 1, "Karena penyebut sudah sama (4), bandingkan pembilangnya: 3 lebih besar dari 2, jadi 3/4 > 2/4."),
        // SD 4 MTK 2
        QuizQuestionEntity("q_sd4_mtk_2_1", "ch_sd4_mtk_2", 1, "KPK dari 4 dan 6 adalah ...", "8", "10", "12", "24", 2, "Kelipatan 4: 4, 8, 12... Kelipatan 6: 6, 12... Kelipatan persekutuan terkecilnya adalah 12."),
        QuizQuestionEntity("q_sd4_mtk_2_2", "ch_sd4_mtk_2", 2, "FPB dari 12 dan 18 adalah ...", "3", "6", "9", "12", 1, "Faktor 12: 1,2,3,4,6,12. Faktor 18: 1,2,3,6,9,18. Faktor persekutuan terbesarnya adalah 6."),
        QuizQuestionEntity("q_sd4_mtk_2_3", "ch_sd4_mtk_2", 3, "Bilangan prima yang terletak antara 10 dan 15 adalah ...", "11 dan 13", "11 dan 12", "12 dan 14", "13 dan 15", 0, "Bilangan prima hanya habis dibagi 1 dan dirinya sendiri. Antara 10 dan 15 adalah 11 dan 13."),
        // SD 4 IPA 1
        QuizQuestionEntity("q_sd4_ipa_1_1", "ch_sd4_ipa_1", 1, "Bagian tumbuhan yang berfungsi menyerap air dan mineral dari tanah adalah ...", "Daun", "Bunga", "Akar", "Buah", 2, "Akar berada di dalam tanah untuk menyerap air serta zat hara dan menopang tumbuhan."),
        QuizQuestionEntity("q_sd4_ipa_1_2", "ch_sd4_ipa_1", 2, "Gas yang dilepaskan tumbuhan ke udara sebagai hasil fotosintesis adalah ...", "Karbon dioksida", "Oksigen", "Nitrogen", "Uap besi", 1, "Fotosintesis mengubah air dan karbon dioksida dengan cahaya matahari menjadi glukosa dan oksigen."),
        QuizQuestionEntity("q_sd4_ipa_1_3", "ch_sd4_ipa_1", 3, "Zat hijau daun yang membantu menangkap cahaya matahari disebut ...", "Klorofil", "Stomata", "Xilem", "Serbuk sari", 0, "Klorofil adalah pigmen hijau pada daun yang menyerap energi cahaya matahari untuk fotosintesis."),
        // SD 4 IPA 2
        QuizQuestionEntity("q_sd4_ipa_2_1", "ch_sd4_ipa_2", 1, "Es batu yang dibiarkan di ruang terbuka berubah menjadi air. Proses ini disebut ...", "Membeku", "Mencair", "Mengembun", "Menyublim", 1, "Perubahan wujud dari benda padat (es) menjadi cair (air) karena menyerap panas disebut mencair."),
        QuizQuestionEntity("q_sd4_ipa_2_2", "ch_sd4_ipa_2", 2, "Kapur barus di dalam lemari lama-lama mengecil dan menghilang. Perubahan wujud ini disebut ...", "Menguap", "Membeku", "Menyublim", "Mengembun", 2, "Menyublim adalah perubahan wujud langsung dari padat menjadi gas tanpa mencair dulu."),
        QuizQuestionEntity("q_sd4_ipa_2_3", "ch_sd4_ipa_2", 3, "Sifat utama benda cair adalah ...", "Bentuknya selalu tetap", "Mengikuti bentuk wadahnya", "Tidak memiliki volume", "Selalu keras", 1, "Benda cair memiliki volume tetap tetapi bentuknya berubah mengikuti wadah tempatnya berada."),
        // SD 4 BIN 1
        QuizQuestionEntity("q_sd4_bin_1_1", "ch_sd4_bin_1", 1, "Manakah yang termasuk kalimat transitif?", "Alya tertawa riang.", "Raka membaca komik sains.", "Adik tidur nyenyak.", "Burung terbang tinggi.", 1, "Kalimat 'Raka membaca komik sains' memiliki objek ('komik sains') setelah predikat 'membaca'."),
        QuizQuestionEntity("q_sd4_bin_1_2", "ch_sd4_bin_1", 2, "Pada kalimat 'Ibu memasak sayur bayam', kata yang menjadi objek adalah ...", "Ibu", "memasak", "sayur bayam", "Ibu memasak", 2, "Objek adalah sasaran dari kata kerja 'memasak', yaitu 'sayur bayam'."),
        QuizQuestionEntity("q_sd4_bin_1_3", "ch_sd4_bin_1", 3, "Kalimat 'Bima berlari di lapangan' termasuk kalimat intransitif karena ...", "Memiliki dua objek", "Tidak memiliki objek", "Tidak memiliki subjek", "Menggunakan tanda tanya", 1, "'di lapangan' adalah keterangan tempat, bukan objek, sehingga kalimat ini intransitif."),
        // SD 4 BIN 2
        QuizQuestionEntity("q_sd4_bin_2_1", "ch_sd4_bin_2", 1, "Pesan moral atau nasihat baik yang ingin disampaikan penulis cerita disebut ...", "Alur", "Latar", "Amanat", "Judul", 2, "Amanat adalah pesan positif atau pelajaran hidup yang dapat dipetik pembaca dari cerita."),
        QuizQuestionEntity("q_sd4_bin_2_2", "ch_sd4_bin_2", 2, "Kalimat 'Di pagi yang cerah, Dika berangkat ke sekolah' menunjukkan unsur ...", "Latar waktu dan tempat", "Amanat cerita", "Watak antagonis", "Daftar isi", 0, "'Di pagi yang cerah' adalah latar waktu/suasana, dan 'ke sekolah' menunjukkan latar tempat."),
        QuizQuestionEntity("q_sd4_bin_2_3", "ch_sd4_bin_2", 3, "Tokoh yang selalu membantu temannya saat kesulitan memiliki watak ...", "Pemarah", "Penolong", "Pemalas", "Sombong", 1, "Perilaku suka membantu orang lain menggambarkan watak atau sifat penolong."),

        // SD 5 MTK 1
        QuizQuestionEntity("q_sd5_mtk_1_1", "ch_sd5_mtk_1", 1, "Hasil dari 1/2 + 1/4 adalah ...", "2/6", "3/4", "2/4", "1/6", 1, "Samakan penyebut menjadi 4: 1/2 = 2/4. Maka 2/4 + 1/4 = 3/4."),
        QuizQuestionEntity("q_sd5_mtk_1_2", "ch_sd5_mtk_1", 2, "Hasil dari 5/6 - 1/3 adalah ...", "4/3", "1/2", "2/6", "1/6", 1, "Samakan penyebut menjadi 6: 1/3 = 2/6. Jadi 5/6 - 2/6 = 3/6 = 1/2."),
        QuizQuestionEntity("q_sd5_mtk_1_3", "ch_sd5_mtk_1", 3, "Hasil dari 2/3 × 3/4 adalah ...", "1/2", "5/7", "6/7", "2/4", 0, "Kalikan pembilang dan penyebut: (2×3)/(3×4) = 6/12, disederhanakan menjadi 1/2."),
        // SD 5 MTK 2
        QuizQuestionEntity("q_sd5_mtk_2_1", "ch_sd5_mtk_2", 1, "Volume kubus dengan panjang sisi 5 cm adalah ...", "25 cm³", "75 cm³", "125 cm³", "150 cm³", 2, "Volume kubus = s × s × s = 5 × 5 × 5 = 125 cm³."),
        QuizQuestionEntity("q_sd5_mtk_2_2", "ch_sd5_mtk_2", 2, "Sebuah balok berukuran panjang 8 cm, lebar 4 cm, dan tinggi 3 cm. Volumenya adalah ...", "15 cm³", "48 cm³", "96 cm³", "100 cm³", 2, "Volume balok = p × l × t = 8 × 4 × 3 = 96 cm³."),
        QuizQuestionEntity("q_sd5_mtk_2_3", "ch_sd5_mtk_2", 3, "Satuan 1 dm³ sama nilainya dengan ...", "1 mililiter", "1 liter", "10 liter", "100 liter", 1, "Dalam satuan volume, 1 desimeter kubik (dm³) tepat sama dengan 1 liter."),
        // SD 5 IPA 1
        QuizQuestionEntity("q_sd5_ipa_1_1", "ch_sd5_ipa_1", 1, "Pada ekosistem sawah, padi berperan sebagai ...", "Produsen", "Konsumen tingkat I", "Konsumen tingkat II", "Pengurai", 0, "Padi adalah tumbuhan hijau yang mampu membuat makanan sendiri melalui fotosintesis sehingga disebut produsen."),
        QuizQuestionEntity("q_sd5_ipa_1_2", "ch_sd5_ipa_1", 2, "Pada rantai makanan Padi → Tikus → Ular → Elang, ular berperan sebagai ...", "Produsen", "Konsumen tingkat I", "Konsumen tingkat II", "Pengurai", 2, "Tikus adalah konsumen I (pemakan tumbuhan), maka ular yang memakan tikus adalah konsumen tingkat II."),
        QuizQuestionEntity("q_sd5_ipa_1_3", "ch_sd5_ipa_1", 3, "Makhluk hidup yang bertugas menguraikan sisa tumbuhan dan hewan mati adalah ...", "Elang dan ular", "Jamur dan bakteri", "Rumput dan padi", "Kelinci dan rusa", 1, "Jamur dan bakteri adalah dekomposer (pengurai) yang mengembalikan unsur hara ke tanah."),
        // SD 5 IPA 2
        QuizQuestionEntity("q_sd5_ipa_2_1", "ch_sd5_ipa_2", 1, "Pensil di dalam gelas berisi air terlihat seperti patah. Hal ini membuktikan cahaya dapat ...", "Dipantulkan", "Dibiaskan", "Diserap", "Dihilangkan", 1, "Pembiasan terjadi ketika cahaya berpindah melewati dua medium berbeda kerapatan (udara dan air)."),
        QuizQuestionEntity("q_sd5_ipa_2_2", "ch_sd5_ipa_2", 2, "Bunyi tidak dapat merambat di ...", "Air laut", "Udara", "Batang besi", "Ruang hampa udara", 3, "Bunyi memerlukan zat perantara (padat, cair, atau gas) sehingga tidak bisa merambat di ruang hampa."),
        QuizQuestionEntity("q_sd5_ipa_2_3", "ch_sd5_ipa_2", 3, "Cermin datar yang kita pakai bercermin memanfaatkan sifat cahaya yaitu ...", "Cahaya dapat dipantulkan", "Cahaya dibiaskan", "Cahaya diuraikan", "Cahaya diserap habis", 0, "Cermin datar memantulkan cahaya secara teratur sehingga terbentuk bayangan yang jelas."),
        // SD 5 BIN 1
        QuizQuestionEntity("q_sd5_bin_1_1", "ch_sd5_bin_1", 1, "Paragraf yang kalimat utamanya terletak di awal paragraf disebut paragraf ...", "Induktif", "Deduktif", "Campuran", "Naratif", 1, "Paragraf deduktif diawali kalimat utama (umum) lalu diikuti kalimat penjelas (khusus)."),
        QuizQuestionEntity("q_sd5_bin_1_2", "ch_sd5_bin_1", 2, "Fungsi utama kalimat penjelas dalam sebuah paragraf adalah ...", "Mengganti judul bacaan", "Merinci dan mendukung ide pokok", "Menutup seluruh buku", "Menghapus kalimat utama", 1, "Kalimat penjelas memberikan contoh, alasan, atau rincian untuk mendukung kalimat utama."),
        QuizQuestionEntity("q_sd5_bin_1_3", "ch_sd5_bin_1", 3, "Langkah pertama yang paling tepat untuk menemukan ide pokok paragraf adalah ...", "Menghitung jumlah huruf", "Membaca paragraf dengan cermat dan mencari kalimat utamanya", "Membaca kata terakhir saja", "Menebak dari gambar", 1, "Dengan membaca cermat dan menemukan kalimat utama, kita dapat menyimpulkan ide pokok paragraf."),
        // SD 5 BIN 2
        QuizQuestionEntity("q_sd5_bin_2_1", "ch_sd5_bin_2", 1, "Kalimat 'Pohon kelapa melambai-lambai ditiup angin' menggunakan majas ...", "Hiperbola", "Personifikasi", "Metafora", "Ironi", 1, "Personifikasi mengumpamakan benda mati/tumbuhan seolah-olah bisa melakukan aktivitas manusia (melambai)."),
        QuizQuestionEntity("q_sd5_bin_2_2", "ch_sd5_bin_2", 2, "Ungkapan 'Raka menjadi bintang kelas semester ini' mengandung majas ...", "Metafora", "Personifikasi", "Hiperbola", "Asosiasi", 0, "Metafora membandingkan langsung seseorang yang berprestasi dengan 'bintang' tanpa kata pembanding."),
        QuizQuestionEntity("q_sd5_bin_2_3", "ch_sd5_bin_2", 3, "Manakah contoh kalimat bermajas hiperbola?", "Air mata kebahagiaannya membanjiri ruangan.", "Ibu membeli buah mangga.", "Adik bermain bola di taman.", "Langit berwarna biru cerah.", 0, "Hiperbola menggunakan pernyataan yang dilebih-lebihkan ('membanjiri ruangan') untuk penekanan."),

        // SD 6 MTK 1
        QuizQuestionEntity("q_sd6_mtk_1_1", "ch_sd6_mtk_1", 1, "Keliling lingkaran dengan jari-jari 7 cm (π = 22/7) adalah ...", "22 cm", "44 cm", "154 cm", "88 cm", 1, "Keliling = 2 × π × r = 2 × (22/7) × 7 = 44 cm."),
        QuizQuestionEntity("q_sd6_mtk_1_2", "ch_sd6_mtk_1", 2, "Luas lingkaran dengan jari-jari 7 cm (π = 22/7) adalah ...", "44 cm²", "88 cm²", "154 cm²", "308 cm²", 2, "Luas = π × r × r = (22/7) × 7 × 7 = 154 cm²."),
        QuizQuestionEntity("q_sd6_mtk_1_3", "ch_sd6_mtk_1", 3, "Jika diameter lingkaran 20 cm, maka panjang jari-jarinya adalah ...", "5 cm", "10 cm", "20 cm", "40 cm", 1, "Jari-jari adalah setengah dari diameter: r = 20 ÷ 2 = 10 cm."),
        // SD 6 MTK 2
        QuizQuestionEntity("q_sd6_mtk_2_1", "ch_sd6_mtk_2", 1, "Nilai ulangan Matematika: 70, 80, 90, 80. Rata-rata (mean) nilai tersebut adalah ...", "75", "80", "85", "90", 1, "Mean = (70 + 80 + 90 + 80) ÷ 4 = 320 ÷ 4 = 80."),
        QuizQuestionEntity("q_sd6_mtk_2_2", "ch_sd6_mtk_2", 2, "Modus dari data: 6, 7, 8, 7, 9, 7, 8 adalah ...", "6", "7", "8", "9", 1, "Modus adalah data yang paling sering muncul. Angka 7 muncul 3 kali (terbanyak)."),
        QuizQuestionEntity("q_sd6_mtk_2_3", "ch_sd6_mtk_2", 3, "Median dari data terurut: 60, 70, 75, 85, 90 adalah ...", "70", "75", "80", "85", 1, "Median adalah nilai tengah dari data yang sudah diurutkan. Nilai tepat di tengah adalah 75."),
        // SD 6 IPA 1
        QuizQuestionEntity("q_sd6_ipa_1_1", "ch_sd6_ipa_1", 1, "Kelebihan rangkaian listrik paralel di rumah adalah ...", "Kabelnya paling sedikit", "Jika satu lampu padam, lampu lain tetap menyala", "Semua lampu harus selalu menyala bersamaan", "Tidak membutuhkan sakelar", 1, "Karena setiap lampu berada pada cabang tersendiri, padamnya satu lampu tidak memutus arus lampu lainnya."),
        QuizQuestionEntity("q_sd6_ipa_1_2", "ch_sd6_ipa_1", 2, "Pada rangkaian listrik seri, jika salah satu lampu dilepas maka lampu lainnya akan ...", "Menyala lebih terang", "Ikut padam", "Berkedip-kedip", "Tetap menyala normal", 1, "Rangkaian seri hanya memiliki satu jalur arus listrik, sehingga bila terputus semua lampu ikut padam."),
        QuizQuestionEntity("q_sd6_ipa_1_3", "ch_sd6_ipa_1", 3, "Komponen listrik yang berfungsi menyambung dan memutus arus listrik adalah ...", "Baterai", "Sakelar", "Kabel", "Fitting lampu", 1, "Sakelar digunakan untuk menyambung (ON) atau memutus (OFF) aliran listrik pada rangkaian."),
        // SD 6 IPA 2
        QuizQuestionEntity("q_sd6_ipa_2_1", "ch_sd6_ipa_2", 1, "Terjadinya siang dan malam di Bumi disebabkan oleh ...", "Revolusi Bumi", "Rotasi Bumi pada porosnya", "Gerhana Bulan", "Pasang surut air laut", 1, "Bumi berputar pada porosnya (rotasi) selama 24 jam sehingga bagian yang menghadap Matahari mengalami siang."),
        QuizQuestionEntity("q_sd6_ipa_2_2", "ch_sd6_ipa_2", 2, "Planet terbesar dalam sistem Tata Surya kita adalah ...", "Mars", "Bumi", "Jupiter", "Saturnus", 2, "Jupiter adalah planet terbesar di Tata Surya dengan diameter lebih dari 11 kali diameter Bumi."),
        QuizQuestionEntity("q_sd6_ipa_2_3", "ch_sd6_ipa_2", 3, "Waktu yang dibutuhkan Bumi untuk satu kali revolusi mengelilingi Matahari adalah ...", "24 jam", "30 hari", "365¼ hari", "100 hari", 2, "Satu kali revolusi Bumi mengelilingi Matahari memakan waktu 365¼ hari atau 1 tahun."),
        // SD 6 BIN 1
        QuizQuestionEntity("q_sd6_bin_1_1", "ch_sd6_bin_1", 1, "Bagian awal teks eksplanasi yang memperkenalkan fenomena secara umum disebut ...", "Interpretasi", "Pernyataan umum", "Daftar pustaka", "Dialog", 1, "Struktur teks eksplanasi dimulai dari pernyataan umum, lalu deretan penjelas, dan diakhiri interpretasi."),
        QuizQuestionEntity("q_sd6_bin_1_2", "ch_sd6_bin_1", 2, "Informasi yang dimuat dalam teks eksplanasi ilmiah harus bersifat ...", "Khayalan semata", "Fakta ilmiah dan sebab-akibat", "Gosip harian", "Puisi bebas", 1, "Teks eksplanasi ilmiah disusun berdasarkan fakta dan menjelaskan hubungan sebab-akibat secara runtut."),
        QuizQuestionEntity("q_sd6_bin_1_3", "ch_sd6_bin_1", 3, "Kata hubung yang sering digunakan untuk menyatakan sebab-akibat dalam teks eksplanasi adalah ...", "karena dan sehingga", "atau dan maupun", "melainkan dan tetapi", "halo dan hai", 0, "Konjungsi kausalitas seperti 'karena', 'sebab', dan 'sehingga' menjelaskan hubungan sebab-akibat."),
        // SD 6 BIN 2
        QuizQuestionEntity("q_sd6_bin_2_1", "ch_sd6_bin_2", 1, "Tujuan utama dari pidato persuasif adalah ...", "Membuat pendengar bingung", "Mengajak pendengar melakukan hal positif", "Menceritakan dongeng tidur", "Menulis daftar belanja", 1, "Pidato persuasif bertujuan meyakinkan dan mengajak pendengar melakukan tindakan baik secara santun."),
        QuizQuestionEntity("q_sd6_bin_2_2", "ch_sd6_bin_2", 2, "Kalimat 'Mari kita jaga kebersihan kelas bersama-sama!' biasanya terdapat pada bagian ...", "Salam pembuka", "Isi ajakan pidato", "Judul buku", "Alamat surat", 1, "Kalimat ajakan ('Mari kita...') merupakan inti dari bagian isi pidato persuasif."),
        QuizQuestionEntity("q_sd6_bin_2_3", "ch_sd6_bin_2", 3, "Bagian penutup pidato yang santun sebaiknya berisi ...", "Ucapan terima kasih dan permohonan maaf", "Pertanyaan ulangan", "Daftar harga barang", "Perkenalan ulang dari awal", 0, "Pidato ditutup dengan kesimpulan singkat, ucapan terima kasih, permohonan maaf, dan salam penutup.")
    )

    private suspend fun seedTeachersScheduleBillingAndSupport(
        db: IcourseDatabase,
        now: Long,
        oneDayMs: Long,
        oneHourMs: Long
    ) {
        // 9. Teachers (3 VERIFIED, 1 PENDING untuk uji verifikasi Admin)
        db.userAndConsentDao().insertTeachers(
            listOf(
                TeacherProfileEntity(
                    id = DEMO_TEACHER_DIMAS_ID,
                    userId = "user_teacher_dimas",
                    displayName = "Kak Dimas Saputra, S.Pd.",
                    verificationStatus = "VERIFIED",
                    idCardVerified = true,
                    backgroundCheckVerified = true,
                    educationSummary = "S1 Pendidikan Matematika — UPI Bandung",
                    bio = "6 tahun mengajar SD Kelas 4–6 dengan metode visual menyenangkan dan sabar.",
                    specialtySubjects = "Matematika",
                    hourlyRateIdr = 95000,
                    ratingAvg = 4.9,
                    ratingCount = 128
                ),
                TeacherProfileEntity(
                    id = "teacher_sari",
                    userId = "user_teacher_sari",
                    displayName = "Kak Sari Wulandari, S.Si.",
                    verificationStatus = "VERIFIED",
                    idCardVerified = true,
                    backgroundCheckVerified = true,
                    educationSummary = "S1 Biologi — Universitas Udayana",
                    bio = "Suka mengajak siswa bereksperimen sains sederhana dari benda di sekitar rumah.",
                    specialtySubjects = "IPA",
                    hourlyRateIdr = 90000,
                    ratingAvg = 4.8,
                    ratingCount = 94
                ),
                TeacherProfileEntity(
                    id = "teacher_budi",
                    userId = "user_teacher_budi",
                    displayName = "Kak Budi Hartono, M.Pd.",
                    verificationStatus = "VERIFIED",
                    idCardVerified = true,
                    backgroundCheckVerified = true,
                    educationSummary = "S2 Pendidikan Bahasa — UNJ",
                    bio = "Membantu anak lancar memahami bacaan cerita dan percaya diri menulis paragraf.",
                    specialtySubjects = "Bahasa Indonesia",
                    hourlyRateIdr = 85000,
                    ratingAvg = 4.9,
                    ratingCount = 76
                ),
                TeacherProfileEntity(
                    id = "teacher_farhan",
                    userId = "user_teacher_farhan",
                    displayName = "Kak Farhan Malik, S.Pd.",
                    verificationStatus = "PENDING",
                    idCardVerified = true,
                    backgroundCheckVerified = false,
                    educationSummary = "S1 Pendidikan Matematika — UNM",
                    bio = "Calon pengajar baru bidang Matematika & IPA SD, sedang menunggu verifikasi latar belakang.",
                    specialtySubjects = "Matematika, IPA",
                    hourlyRateIdr = 85000,
                    ratingAvg = 0.0,
                    ratingCount = 0
                )
            )
        )

        // 10. Class Types, Sessions, Bookings
        db.scheduleAndBillingDao().insertClassTypes(
            listOf(
                ClassTypeEntity("PRIVAT", "Kelas Privat (1-on-1)", maxStudents = 1, durationMinutes = 60, basePriceIdr = 120000),
                ClassTypeEntity("KELOMPOK_KECIL", "Kelompok Kecil (Maks 5)", maxStudents = 5, durationMinutes = 60, basePriceIdr = 65000),
                ClassTypeEntity("REGULER", "Kelas Reguler (Maks 15)", maxStudents = 15, durationMinutes = 60, basePriceIdr = 35000)
            )
        )

        db.scheduleAndBillingDao().insertSessions(
            listOf(
                ClassSessionEntity(
                    id = "sess_1",
                    classTypeId = "PRIVAT",
                    gradeId = "SD_5",
                    subjectId = "SUBJ_SD_MTK",
                    teacherId = DEMO_TEACHER_DIMAS_ID,
                    title = "Privat Matematika Kelas 5 — Pecahan & Desimal",
                    startEpochMs = now + 2 * oneDayMs,
                    endEpochMs = now + 2 * oneDayMs + oneHourMs,
                    maxQuota = 1,
                    bookedCount = 1,
                    priceIdr = 120000,
                    meetingProvider = "ZOOM",
                    meetingUrl = "https://zoom.us/j/icourse-demo-01",
                    status = "FULL"
                ),
                ClassSessionEntity(
                    id = "sess_2",
                    classTypeId = "KELOMPOK_KECIL",
                    gradeId = "SD_5",
                    subjectId = "SUBJ_SD_IPA",
                    teacherId = "teacher_sari",
                    title = "Kelompok Kecil IPA Kelas 5 — Ekosistem",
                    startEpochMs = now + 3 * oneDayMs,
                    endEpochMs = now + 3 * oneDayMs + oneHourMs,
                    maxQuota = 5,
                    bookedCount = 2,
                    priceIdr = 65000,
                    meetingProvider = "GOOGLE_MEET",
                    meetingUrl = "https://meet.google.com/ico-urse-demo",
                    status = "OPEN"
                ),
                ClassSessionEntity(
                    id = "sess_3",
                    classTypeId = "REGULER",
                    gradeId = "SD_4",
                    subjectId = "SUBJ_SD_BIN",
                    teacherId = "teacher_budi",
                    title = "Kelas Reguler B. Indonesia Kelas 4 — Kalimat Aktif",
                    startEpochMs = now + 4 * oneDayMs,
                    endEpochMs = now + 4 * oneDayMs + oneHourMs,
                    maxQuota = 15,
                    bookedCount = 6,
                    priceIdr = 35000,
                    meetingProvider = "ZOOM",
                    meetingUrl = "https://zoom.us/j/icourse-demo-03",
                    status = "OPEN"
                )
            )
        )

        db.scheduleAndBillingDao().insertBookings(
            listOf(
                BookingEntity(
                    id = "book_demo_1",
                    sessionId = "sess_1",
                    childId = "child_raka",
                    parentId = DEMO_PARENT_ID,
                    status = "CONFIRMED",
                    holdExpiresAtMs = null,
                    recordingConsent = true,
                    reminderH1Scheduled = true,
                    reminder1hScheduled = true,
                    createdAt = now - oneDayMs
                )
            )
        )

        // 11. Subscription Plans, Subscriptions & Vouchers
        db.scheduleAndBillingDao().insertSubscriptionPlans(
            listOf(
                SubscriptionPlanEntity("BULANAN", "Belajar Mandiri Bulanan", 30, 79000, "icourse_sub_monthly"),
                SubscriptionPlanEntity("SEMESTER", "Belajar Mandiri Semester (6 Bulan)", 180, 399000, "icourse_sub_semester")
            )
        )

        db.scheduleAndBillingDao().insertSubscriptions(
            listOf(
                SubscriptionEntity(
                    id = "sub_raka_active",
                    parentId = DEMO_PARENT_ID,
                    childId = "child_raka",
                    planId = "SEMESTER",
                    status = "ACTIVE",
                    startEpochMs = now - 10 * oneDayMs,
                    endEpochMs = now + 170 * oneDayMs,
                    paymentChannel = "PLAY_BILLING"
                )
            )
        )

        db.scheduleAndBillingDao().insertVouchers(
            listOf(
                VoucherEntity("BELAJAR20", "PERCENT", 20, 50000, 100, 14, now + 60 * oneDayMs, isActive = true),
                VoucherEntity("HEMAT25K", "FIXED", 25000, 100000, 50, 8, now + 60 * oneDayMs, isActive = true)
            )
        )

        // 12. FAQ & Initial Safety Report
        db.supportDao().insertFaqItems(
            listOf(
                FaqItemEntity(
                    id = "faq_1",
                    category = "Privasi & UU PDP",
                    question = "Data anak apa saja yang disimpan oleh icourse?",
                    answer = "Sesuai UU Pelindungan Data Pribadi (UU PDP), icourse menerapkan minimasi data: hanya nama panggilan, jenjang/kelas, avatar ilustrasi, dan progres belajar. Kami tidak meminta NIK, alamat rumah, ataupun menampilkan iklan.",
                    orderIndex = 1
                ),
                FaqItemEntity(
                    id = "faq_2",
                    category = "Keamanan Anak",
                    question = "Apakah guru bisa mengirim pesan pribadi ke anak?",
                    answer = "Tidak. Tidak ada fitur pesan pribadi (DM) dengan anak di icourse. Catatan perkembangan dari guru hanya dikirim ke dasbor Orang Tua, dan kelas privat dapat dipantau atau direkam dengan persetujuan orang tua.",
                    orderIndex = 2
                ),
                FaqItemEntity(
                    id = "faq_3",
                    category = "Batas Waktu Belajar",
                    question = "Bagaimana cara kerja batas waktu belajar harian?",
                    answer = "Orang tua dapat mengatur durasi belajar harian per anak (15–120 menit). Saat kuota harian tercapai, Mode Siswa akan menampilkan pengingat istirahat dan hanya dapat dibuka/direset menggunakan PIN Orang Tua.",
                    orderIndex = 3
                ),
                FaqItemEntity(
                    id = "faq_4",
                    category = "Jadwal & Refund",
                    question = "Kapan batas maksimal mengubah atau membatalkan kelas online?",
                    answer = "Perubahan jadwal atau pembatalan kelas online dapat dilakukan maksimal 24 jam sebelum kelas dimulai. Jika guru berhalangan, orang tua berhak atas penggantian jadwal gratis atau refund penuh.",
                    orderIndex = 4
                ),
                FaqItemEntity(
                    id = "faq_5",
                    category = "Pembayaran",
                    question = "Bagaimana metode pembayaran sesuai aturan Google Play?",
                    answer = "Langganan Belajar Mandiri (bulanan & semester) menggunakan Google Play Billing / App Store IAP, sedangkan pemesanan kelas live tatap muka daring mendukung Midtrans/Xendit (QRIS, VA, E-Wallet).",
                    orderIndex = 5
                )
            )
        )

        db.supportDao().insertSafetyReports(
            listOf(
                SafetyReportEntity(
                    id = "rep_demo_1",
                    reporterUserId = DEMO_PARENT_ID,
                    reporterRole = UserRole.PARENT.name,
                    category = "MATERI",
                    description = "Saran penambahan latihan soal cerita pecahan untuk SD Kelas 5.",
                    status = "DITINJAU",
                    createdAt = now - 2 * oneDayMs,
                    ticketCode = "ICR-2026-0001",
                    priority = "NORMAL",
                    targetReference = "Kurikulum SD Kelas 5 • Matematika",
                    adminResponseNote = "Terima kasih atas masukannya. Tim kurikulum sedang menyiapkan tambahan paket soal cerita pecahan SD 5.",
                    updatedAtMs = now - oneDayMs
                )
            )
        )
    }

    suspend fun seedStage3IfNeeded(db: IcourseDatabase) {
        val now = System.currentTimeMillis()
        val oneDayMs = TimeUnit.DAYS.toMillis(1)
        val oneHourMs = TimeUnit.HOURS.toMillis(1)

        if (db.scheduleAndBillingDao().countSessions() < 10) {
            db.scheduleAndBillingDao().insertSessions(
                listOf(
                    ClassSessionEntity(
                        id = "sess_4",
                        classTypeId = "PRIVAT",
                        gradeId = "SD_5",
                        subjectId = "SUBJ_SD_MTK",
                        teacherId = DEMO_TEACHER_DIMAS_ID,
                        title = "Privat Matematika Kelas 5 — Volume Kubus & Balok",
                        startEpochMs = now + 3 * oneDayMs + 2 * oneHourMs,
                        endEpochMs = now + 3 * oneDayMs + 3 * oneHourMs,
                        maxQuota = 1,
                        bookedCount = 0,
                        priceIdr = 120000,
                        meetingProvider = "ZOOM",
                        meetingUrl = "https://zoom.us/j/icourse-demo-04",
                        status = "OPEN"
                    ),
                    ClassSessionEntity(
                        id = "sess_5",
                        classTypeId = "KELOMPOK_KECIL",
                        gradeId = "SD_4",
                        subjectId = "SUBJ_SD_MTK",
                        teacherId = DEMO_TEACHER_DIMAS_ID,
                        title = "Kelompok Kecil Matematika Kelas 4 — Pecahan Senilai",
                        startEpochMs = now + 2 * oneDayMs + 3 * oneHourMs,
                        endEpochMs = now + 2 * oneDayMs + 4 * oneHourMs,
                        maxQuota = 5,
                        bookedCount = 1,
                        priceIdr = 65000,
                        meetingProvider = "GOOGLE_MEET",
                        meetingUrl = "https://meet.google.com/ico-sd4-mtk",
                        status = "OPEN"
                    ),
                    ClassSessionEntity(
                        id = "sess_6",
                        classTypeId = "KELOMPOK_KECIL",
                        gradeId = "SD_4",
                        subjectId = "SUBJ_SD_IPA",
                        teacherId = "teacher_sari",
                        title = "Kelompok Kecil IPA Kelas 4 — Fotosintesis & Tumbuhan",
                        startEpochMs = now + 4 * oneDayMs + oneHourMs,
                        endEpochMs = now + 4 * oneDayMs + 2 * oneHourMs,
                        maxQuota = 5,
                        bookedCount = 2,
                        priceIdr = 65000,
                        meetingProvider = "ZOOM",
                        meetingUrl = "https://zoom.us/j/icourse-demo-06",
                        status = "OPEN"
                    ),
                    ClassSessionEntity(
                        id = "sess_7",
                        classTypeId = "REGULER",
                        gradeId = "SD_6",
                        subjectId = "SUBJ_SD_MTK",
                        teacherId = DEMO_TEACHER_DIMAS_ID,
                        title = "Kelas Reguler Matematika Kelas 6 — Lingkaran & Statistika",
                        startEpochMs = now + 5 * oneDayMs,
                        endEpochMs = now + 5 * oneDayMs + oneHourMs,
                        maxQuota = 15,
                        bookedCount = 7,
                        priceIdr = 35000,
                        meetingProvider = "ZOOM",
                        meetingUrl = "https://zoom.us/j/icourse-demo-07",
                        status = "OPEN"
                    ),
                    ClassSessionEntity(
                        id = "sess_8_soon",
                        classTypeId = "REGULER",
                        gradeId = "SD_5",
                        subjectId = "SUBJ_SD_BIN",
                        teacherId = "teacher_budi",
                        title = "Kelas Reguler B. Indonesia Kelas 5 — Ide Pokok (<24 Jam)",
                        startEpochMs = now + 6 * oneHourMs,
                        endEpochMs = now + 7 * oneHourMs,
                        maxQuota = 15,
                        bookedCount = 4,
                        priceIdr = 35000,
                        meetingProvider = "GOOGLE_MEET",
                        meetingUrl = "https://meet.google.com/ico-sd5-bin",
                        status = "OPEN"
                    ),
                    ClassSessionEntity(
                        id = "sess_9_pending_teacher",
                        classTypeId = "PRIVAT",
                        gradeId = "SD_6",
                        subjectId = "SUBJ_SD_IPA",
                        teacherId = "teacher_farhan",
                        title = "Privat IPA Kelas 6 — Tata Surya (Menunggu Verifikasi Guru)",
                        startEpochMs = now + 4 * oneDayMs,
                        endEpochMs = now + 4 * oneDayMs + oneHourMs,
                        maxQuota = 1,
                        bookedCount = 0,
                        priceIdr = 120000,
                        meetingProvider = "ZOOM",
                        meetingUrl = "https://zoom.us/j/icourse-demo-09",
                        status = "OPEN"
                    ),
                    ClassSessionEntity(
                        id = "sess_10_completed",
                        classTypeId = "KELOMPOK_KECIL",
                        gradeId = "SD_5",
                        subjectId = "SUBJ_SD_IPA",
                        teacherId = "teacher_sari",
                        title = "Kelompok Kecil IPA Kelas 5 — Rantai Makanan (Selesai)",
                        startEpochMs = now - 2 * oneDayMs,
                        endEpochMs = now - 2 * oneDayMs + oneHourMs,
                        maxQuota = 5,
                        bookedCount = 3,
                        priceIdr = 65000,
                        meetingProvider = "GOOGLE_MEET",
                        meetingUrl = "https://meet.google.com/ico-sd5-done",
                        status = "COMPLETED"
                    )
                )
            )
        }

        if (db.scheduleAndBillingDao().getBookingById("book_demo_completed_1") == null &&
            db.childProfileDao().getChildById("child_raka") != null
        ) {
            db.scheduleAndBillingDao().upsertBooking(
                BookingEntity(
                    id = "book_demo_completed_1",
                    sessionId = "sess_10_completed",
                    childId = "child_raka",
                    parentId = DEMO_PARENT_ID,
                    status = "COMPLETED",
                    holdExpiresAtMs = null,
                    recordingConsent = false,
                    reminderH1Scheduled = true,
                    reminder1hScheduled = true,
                    createdAt = now - 4 * oneDayMs
                )
            )
        }

        if (db.scheduleAndBillingDao().getPaymentByBookingId("book_demo_1") == null &&
            db.scheduleAndBillingDao().getBookingById("book_demo_1") != null
        ) {
            db.scheduleAndBillingDao().insertPaymentTransactions(
                listOf(
                    PaymentTransactionEntity(
                        id = "tx_demo_1",
                        bookingId = "book_demo_1",
                        parentId = DEMO_PARENT_ID,
                        gateway = "MIDTRANS",
                        paymentMethod = "QRIS",
                        originalAmountIdr = 120000,
                        discountAmountIdr = 0,
                        finalAmountIdr = 120000,
                        voucherCode = null,
                        status = "PAID",
                        createdAtMs = now - oneDayMs,
                        paidAtMs = now - oneDayMs
                    ),
                    PaymentTransactionEntity(
                        id = "tx_demo_completed_1",
                        bookingId = "book_demo_completed_1",
                        parentId = DEMO_PARENT_ID,
                        gateway = "XENDIT",
                        paymentMethod = "VA_BCA",
                        originalAmountIdr = 65000,
                        discountAmountIdr = 13000,
                        finalAmountIdr = 52000,
                        voucherCode = "BELAJAR20",
                        status = "PAID",
                        createdAtMs = now - 4 * oneDayMs,
                        paidAtMs = now - 4 * oneDayMs
                    )
                )
            )
        }

        if (db.scheduleAndBillingDao().countTeacherReviews() == 0 &&
            db.scheduleAndBillingDao().getBookingById("book_demo_1") != null
        ) {
            db.scheduleAndBillingDao().insertTeacherReviews(
                listOf(
                    TeacherReviewEntity(
                        id = "rev_demo_1",
                        bookingId = "book_demo_1",
                        teacherId = DEMO_TEACHER_DIMAS_ID,
                        parentId = DEMO_PARENT_ID,
                        rating = 5,
                        comment = "Kak Dimas menjelaskan pecahan dengan sabar dan mudah dipahami Raka. Sangat direkomendasikan!",
                        createdAtMs = now - oneDayMs
                    )
                )
            )
        }
    }

    suspend fun seedStage4IfNeeded(db: IcourseDatabase) {
        val now = System.currentTimeMillis()
        val oneDayMs = TimeUnit.DAYS.toMillis(1)
        val oneHourMs = TimeUnit.HOURS.toMillis(1)

        if (db.teacherOperationsDao().countAvailabilitySlots() == 0) {
            db.teacherOperationsDao().insertAvailabilitySlots(
                listOf(
                    TeacherAvailabilitySlotEntity("slot_dimas_1", DEMO_TEACHER_DIMAS_ID, 2, "16:00", "18:00", true),
                    TeacherAvailabilitySlotEntity("slot_dimas_2", DEMO_TEACHER_DIMAS_ID, 4, "16:00", "18:00", true),
                    TeacherAvailabilitySlotEntity("slot_dimas_3", DEMO_TEACHER_DIMAS_ID, 6, "09:00", "11:00", true),
                    TeacherAvailabilitySlotEntity("slot_sari_1", "teacher_sari", 3, "15:30", "17:30", true),
                    TeacherAvailabilitySlotEntity("slot_sari_2", "teacher_sari", 6, "10:00", "12:00", true),
                    TeacherAvailabilitySlotEntity("slot_budi_1", "teacher_budi", 5, "15:00", "17:00", true)
                )
            )
        }

        if (db.scheduleAndBillingDao().getSessionById("sess_11_dimas_completed") == null) {
            db.scheduleAndBillingDao().insertSessions(
                listOf(
                    ClassSessionEntity(
                        id = "sess_11_dimas_completed",
                        classTypeId = "PRIVAT",
                        gradeId = "SD_5",
                        subjectId = "SUBJ_SD_MTK",
                        teacherId = DEMO_TEACHER_DIMAS_ID,
                        title = "Privat Matematika Kelas 5 — Bilangan Bulat (Selesai)",
                        startEpochMs = now - 3 * oneDayMs,
                        endEpochMs = now - 3 * oneDayMs + oneHourMs,
                        maxQuota = 1,
                        bookedCount = 1,
                        priceIdr = 120000,
                        meetingProvider = "ZOOM",
                        meetingUrl = "https://zoom.us/j/icourse-demo-11",
                        status = "COMPLETED"
                    )
                )
            )
        }

        if (db.scheduleAndBillingDao().getBookingById("book_demo_completed_2") == null &&
            db.childProfileDao().getChildById("child_raka") != null
        ) {
            db.scheduleAndBillingDao().upsertBooking(
                BookingEntity(
                    id = "book_demo_completed_2",
                    sessionId = "sess_11_dimas_completed",
                    childId = "child_raka",
                    parentId = DEMO_PARENT_ID,
                    status = "COMPLETED",
                    holdExpiresAtMs = null,
                    recordingConsent = true,
                    reminderH1Scheduled = true,
                    reminder1hScheduled = true,
                    createdAt = now - 5 * oneDayMs
                )
            )
            db.scheduleAndBillingDao().insertPaymentTransactions(
                listOf(
                    PaymentTransactionEntity(
                        id = "tx_demo_completed_2",
                        bookingId = "book_demo_completed_2",
                        parentId = DEMO_PARENT_ID,
                        gateway = "MIDTRANS",
                        paymentMethod = "QRIS",
                        originalAmountIdr = 120000,
                        discountAmountIdr = 0,
                        finalAmountIdr = 120000,
                        voucherCode = null,
                        status = "PAID",
                        createdAtMs = now - 5 * oneDayMs,
                        paidAtMs = now - 5 * oneDayMs
                    )
                )
            )
        }

        if (db.childProfileDao().getChildById("child_raka") != null) {
            db.teacherOperationsDao().insertAttendances(
                listOf(
                    SessionAttendanceEntity(
                        id = "sess_10_completed_child_raka",
                        sessionId = "sess_10_completed",
                        bookingId = "book_demo_completed_1",
                        childId = "child_raka",
                        status = "HADIR",
                        recordedAtMs = now - 2 * oneDayMs
                    ),
                    SessionAttendanceEntity(
                        id = "sess_11_dimas_completed_child_raka",
                        sessionId = "sess_11_dimas_completed",
                        bookingId = "book_demo_completed_2",
                        childId = "child_raka",
                        status = "HADIR",
                        recordedAtMs = now - 3 * oneDayMs
                    )
                )
            )

            db.teacherOperationsDao().insertTeacherStudentNotes(
                listOf(
                    TeacherStudentNoteEntity(
                        id = "note_sess_11_dimas_completed_child_raka",
                        sessionId = "sess_11_dimas_completed",
                        teacherId = DEMO_TEACHER_DIMAS_ID,
                        childId = "child_raka",
                        parentId = DEMO_PARENT_ID,
                        summaryNote = "Raka sudah lancar memahami konsep garis bilangan bulat negatif dan positif dengan percaya diri.",
                        nextStepNote = "Latihan 5 soal cerita penjumlahan pecahan di modul Belajar Mandiri Bab 1.",
                        createdAtMs = now - 3 * oneDayMs
                    ),
                    TeacherStudentNoteEntity(
                        id = "note_sess_10_completed_child_raka",
                        sessionId = "sess_10_completed",
                        teacherId = "teacher_sari",
                        childId = "child_raka",
                        parentId = DEMO_PARENT_ID,
                        summaryNote = "Raka aktif menjawab pertanyaan tentang peran produsen dan pengurai di ekosistem sawah.",
                        nextStepNote = "Lanjutkan mengerjakan Kuis Berpembahasan IPA Bab 1.",
                        createdAtMs = now - 2 * oneDayMs
                    )
                )
            )
        }
    }

    suspend fun seedStage5IfNeeded(db: IcourseDatabase) {
        if (db.supportDao().countFaqItems() < 12) {
            db.supportDao().insertFaqItems(
                listOf(
                    FaqItemEntity(
                        id = "faq_6",
                        category = "Privasi & UU PDP",
                        question = "Bagaimana cara mengajukan hak ekspor, perbaikan, atau penghapusan data anak?",
                        answer = "Orang Tua dapat membuka tab Keamanan & Bantuan → Portal Hak Subjek Data UU PDP untuk melihat/menyalin ekspor data keluarga atau mengajukan perbaikan data, pencabutan izin rekaman privat, maupun penghapusan profil anak. Kontak DPO resmi tersedia di privasi@icourse.id.",
                        orderIndex = 6
                    ),
                    FaqItemEntity(
                        id = "faq_7",
                        category = "Keamanan Anak",
                        question = "Bagaimana icourse memverifikasi guru sebelum dapat mengajar anak?",
                        answer = "Seluruh guru wajib lolos verifikasi KTP resmi dan pemeriksaan latar belakang oleh tim Admin. Guru yang masih berstatus PENDING atau REJECTED diblokir secara sistem untuk membuka sesi kelas live maupun tampil di pencarian Orang Tua.",
                        orderIndex = 7
                    ),
                    FaqItemEntity(
                        id = "faq_8",
                        category = "Belajar Mandiri",
                        question = "Apa perbedaan materi Coba Gratis dan Langganan Belajar Mandiri?",
                        answer = "Bab 1 di setiap mata pelajaran (Video, Rangkuman, Kuis Berpembahasan) terbuka gratis sebagai pratinjau. Langganan Bulanan atau Semester membuka seluruh bab di jenjang kelas anak serta memberi bintang & lencana pencapaian tanpa batas waktu kuota materi.",
                        orderIndex = 8
                    ),
                    FaqItemEntity(
                        id = "faq_9",
                        category = "Kelas Live & Jadwal",
                        question = "Apa fungsi Tahan Slot 15 Menit dan apakah jadwal otomatis menyesuaikan zona waktu?",
                        answer = "Saat Anda memilih jadwal kelas live, kursi langsung diamankan (HELD) selama 15 menit agar tidak diambil pengguna lain saat pembayaran Midtrans/Xendit berlangsung. Semua jam kelas otomatis dikonversi ke WIB, WITA, atau WIT sesuai pengaturan Akun Orang Tua.",
                        orderIndex = 9
                    ),
                    FaqItemEntity(
                        id = "faq_10",
                        category = "Kelas Live & Jadwal",
                        question = "Bagaimana jika guru berhalangan mendadak sebelum kelas live dimulai?",
                        answer = "Apabila guru menandai sesi berstatus Berhalangan (TEACHER_UNAVAILABLE), batasan 24 jam otomatis dilewati. Orang Tua dapat langsung memilih Reschedule Gratis ke jadwal pengganti atau mengajukan Pembatalan dengan Refund Penuh 100%.",
                        orderIndex = 10
                    ),
                    FaqItemEntity(
                        id = "faq_11",
                        category = "Pembayaran & Langganan",
                        question = "Bagaimana cara memakai kode voucher promo untuk langganan maupun kelas live?",
                        answer = "Masukkan kode voucher aktif seperti BELAJAR20 atau HEMAT25K di kolom Kode Voucher pada layar Langganan atau Checkout Kelas Live, lalu tekan Terapkan untuk melihat potongan harga otomatis sebelum konfirmasi bayar.",
                        orderIndex = 11
                    ),
                    FaqItemEntity(
                        id = "faq_12",
                        category = "Keamanan Anak",
                        question = "Bagaimana cara melapor kendala mendadak atau perilaku tidak aman?",
                        answer = "Ketuk Tombol Lapor di tab Keamanan & Bantuan, profil Pengajar, atau Panel Guru. Laporan kategori Keamanan Anak otomatis memperoleh prioritas DARURAT (< 15 menit) dengan nomor tiket resmi yang juga dapat diteruskan ke CS WhatsApp.",
                        orderIndex = 12
                    )
                )
            )
        }

        val existingDemoReport = db.supportDao().getSafetyReportById("rep_demo_1")
        if (existingDemoReport != null && existingDemoReport.ticketCode.isBlank()) {
            db.supportDao().updateSafetyReport(
                existingDemoReport.copy(
                    ticketCode = "ICR-2026-0001",
                    priority = "NORMAL",
                    targetReference = existingDemoReport.targetReference ?: "Kurikulum SD Kelas 5 • Matematika",
                    adminResponseNote = existingDemoReport.adminResponseNote
                        ?: "Terima kasih atas masukannya. Tim kurikulum sedang menyiapkan tambahan paket soal cerita pecahan SD 5.",
                    updatedAtMs = if (existingDemoReport.updatedAtMs == 0L) existingDemoReport.createdAt else existingDemoReport.updatedAtMs
                )
            )
        }
    }
}
