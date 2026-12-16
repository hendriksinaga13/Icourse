import { doc, serverTimestamp, writeBatch, type Firestore } from 'firebase/firestore';

/**
 * Populates the initial TK-SMA structure (with SD Kelas 4-6 active) plus
 * Matematika, IPA, Bahasa Indonesia chapters, sample playable HTTPS MP4 video URLs
 * (replaceable with Bunny Stream HLS .m3u8), quizzes, promo voucher, and FAQs.
 */
export async function seedInitialIcourseCatalog(
  db: Firestore,
  adminUid?: string,
  adminName?: string
): Promise<void> {
  const batch = writeBatch(db);

  // 1. Education Levels (TK-SMA ready, SD active first)
  const levels = [
    { id: 'TK', code: 'TK', name: 'Taman Kanak-Kanak (TK)', orderIndex: 1, active: false },
    { id: 'SD', code: 'SD', name: 'Sekolah Dasar (SD)', orderIndex: 2, active: true },
    { id: 'SMP', code: 'SMP', name: 'Sekolah Menengah Pertama (SMP)', orderIndex: 3, active: false },
    { id: 'SMA', code: 'SMA', name: 'Sekolah Menengah Atas (SMA)', orderIndex: 4, active: false }
  ];
  levels.forEach((lv) => {
    const { id, ...data } = lv;
    batch.set(doc(db, 'educationLevels', id), data);
  });

  // 2. Grades (SD 4-6 active; TK/SMP/SMA scaffolded)
  const grades = [
    { id: 'TK_A', levelId: 'TK', name: 'TK A', gradeNumber: -1, active: false },
    { id: 'TK_B', levelId: 'TK', name: 'TK B', gradeNumber: 0, active: false },
    { id: 'SD_4', levelId: 'SD', name: 'SD Kelas 4', gradeNumber: 4, active: true },
    { id: 'SD_5', levelId: 'SD', name: 'SD Kelas 5', gradeNumber: 5, active: true },
    { id: 'SD_6', levelId: 'SD', name: 'SD Kelas 6', gradeNumber: 6, active: true },
    { id: 'SMP_7', levelId: 'SMP', name: 'SMP Kelas 7', gradeNumber: 7, active: false },
    { id: 'SMA_10', levelId: 'SMA', name: 'SMA Kelas 10', gradeNumber: 10, active: false }
  ];
  grades.forEach((g) => {
    const { id, ...data } = g;
    batch.set(doc(db, 'grades', id), data);
  });

  // 3. Subjects for SD
  const subjects = [
    { id: 'SD_MTK', levelId: 'SD', name: 'Matematika', iconKey: 'math', colorHex: '#1E78FF', active: true },
    { id: 'SD_IPA', levelId: 'SD', name: 'IPA', iconKey: 'science', colorHex: '#16A34A', active: true },
    { id: 'SD_BIND', levelId: 'SD', name: 'Bahasa Indonesia', iconKey: 'language', colorHex: '#FF6B35', active: true }
  ];
  subjects.forEach((s) => {
    const { id, ...data } = s;
    batch.set(doc(db, 'subjects', id), data);
  });

  // 4. Starter Chapters (HTTPS MP4 ready to swap with Bunny Stream HLS .m3u8 or YouTube URLs)
  const sampleVideoUrl = 'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4';
  const chapters = [
    {
      id: 'ch_sd4_mtk_1',
      gradeId: 'SD_4',
      subjectId: 'SD_MTK',
      orderIndex: 1,
      title: 'Pecahan Senilai dan Perbandingan',
      description: 'Memahami konsep pecahan senilai, menyederhanakan pecahan, dan membandingkan dua pecahan dengan visual menarik.',
      videoUrl: sampleVideoUrl,
      videoDurationSec: 360,
      summaryContent:
        '1. Pecahan terdiri atas pembilang (atas) dan penyebut (bawah).\n2. Pecahan senilai diperoleh dengan mengalikan atau membagi pembilang dan penyebut dengan bilangan yang sama (bukan nol).\n3. Contoh: 1/2 = 2/4 = 3/6.\n4. Untuk membandingkan dua pecahan berbeda penyebut, samakan penyebutnya terlebih dahulu.',
      freePreview: true,
      published: true
    },
    {
      id: 'ch_sd4_ipa_1',
      gradeId: 'SD_4',
      subjectId: 'SD_IPA',
      orderIndex: 1,
      title: 'Bagian Tubuh Tumbuhan dan Fotosintesis',
      description: 'Mengenal fungsi akar, batang, daun, bunga, serta proses tumbuhan membuat makanan sendiri dengan bantuan cahaya matahari.',
      videoUrl: sampleVideoUrl,
      videoDurationSec: 320,
      summaryContent:
        '1. Akar menyerap air dan mineral dari tanah serta menopang tumbuhan.\n2. Batang menyalurkan air dan hasil fotosintesis ke seluruh tubuh tumbuhan.\n3. Daun memiliki klorofil (zat hijau daun) sebagai tempat utama fotosintesis.\n4. Fotosintesis membutuhkan air, karbon dioksida, dan cahaya matahari menghasilkan karbohidrat dan oksigen.',
      freePreview: true,
      published: true
    },
    {
      id: 'ch_sd4_bind_1',
      gradeId: 'SD_4',
      subjectId: 'SD_BIND',
      orderIndex: 1,
      title: 'Menemukan Ide Pokok Paragraf',
      description: 'Cara cepat membedakan kalimat utama dan kalimat penjelas untuk menemukan gagasan pokok bacaan.',
      videoUrl: sampleVideoUrl,
      videoDurationSec: 300,
      summaryContent:
        '1. Ide pokok adalah gagasan utama yang menjadi dasar pengembangan sebuah paragraf.\n2. Paragraf deduktif memiliki kalimat utama di awal paragraf.\n3. Paragraf induktif memiliki kalimat utama di akhir paragraf.\n4. Kalimat lainnya berfungsi sebagai kalimat penjelas yang memberikan contoh atau rincian.',
      freePreview: true,
      published: true
    },
    {
      id: 'ch_sd5_mtk_1',
      gradeId: 'SD_5',
      subjectId: 'SD_MTK',
      orderIndex: 1,
      title: 'Operasi Hitung Pecahan & Desimal',
      description: 'Penjumlahan, pengurangan, dan perkalian pecahan biasa, campuran, serta bilangan desimal.',
      videoUrl: sampleVideoUrl,
      videoDurationSec: 420,
      summaryContent:
        '1. Untuk menjumlahkan pecahan berbeda penyebut, cari KPK penyebutnya terlebih dahulu.\n2. Pada perkalian pecahan, kalikan pembilang dengan pembilang dan penyebut dengan penyebut.\n3. Pecahan dapat diubah ke desimal dengan menjadikan penyebut 10, 100, atau 1000.',
      freePreview: true,
      published: true
    },
    {
      id: 'ch_sd6_mtk_1',
      gradeId: 'SD_6',
      subjectId: 'SD_MTK',
      orderIndex: 1,
      title: 'Bilangan Bulat Negatif & Operasi Campuran',
      description: 'Mengenal garis bilangan bulat positif dan negatif beserta urutan operasi hitung campuran.',
      videoUrl: sampleVideoUrl,
      videoDurationSec: 450,
      summaryContent:
        '1. Bilangan di sebelah kiri angka 0 pada garis bilangan adalah bilangan bulat negatif.\n2. Semakin ke kanan letak suatu bilangan, nilainya semakin besar.\n3. Urutan operasi hitung: tanda kurung -> perkalian/pembagian -> penjumlahan/pengurangan.',
      freePreview: true,
      published: true
    }
  ];

  chapters.forEach((ch) => {
    const { id, ...data } = ch;
    batch.set(doc(db, 'chapters', id), {
      ...data,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
  });

  // 5. Starter Quiz Questions
  const questions = [
    {
      id: 'q_sd4_mtk_1_1',
      chapterId: 'ch_sd4_mtk_1',
      orderIndex: 1,
      questionText: 'Pecahan manakah yang senilai dengan 1/2?',
      options: ['2/3', '3/6', '2/5', '4/6'],
      correctIndex: 1,
      explanationText: 'Pembilang dan penyebut 1/2 dikali 3 menghasilkan 3/6.',
      published: true
    },
    {
      id: 'q_sd4_mtk_1_2',
      chapterId: 'ch_sd4_mtk_1',
      orderIndex: 2,
      questionText: 'Bentuk paling sederhana dari pecahan 6/12 adalah...',
      options: ['1/2', '2/3', '3/4', '1/3'],
      correctIndex: 0,
      explanationText: 'Bagi pembilang dan penyebut dengan FPB(6, 12) = 6 sehingga 6/12 = 1/2.',
      published: true
    },
    {
      id: 'q_sd4_ipa_1_1',
      chapterId: 'ch_sd4_ipa_1',
      orderIndex: 1,
      questionText: 'Gas yang dilepaskan tumbuhan saat proses fotosintesis adalah...',
      options: ['Nitrogen', 'Oksigen', 'Karbon monoksida', 'Metana'],
      correctIndex: 1,
      explanationText: 'Tumbuhan menyerap karbon dioksida dan melepaskan oksigen yang dibutuhkan makhluk hidup untuk bernapas.',
      published: true
    }
  ];

  questions.forEach((q) => {
    const { id, ...data } = q;
    batch.set(doc(db, 'quizQuestions', id), data);
  });

  // 6. Starter Voucher & FAQs
  batch.set(doc(db, 'vouchers', 'voucher_icourse20'), {
    code: 'ICOURSE20',
    discountType: 'PERCENT',
    discountValue: 20,
    minTransactionIdr: 50000,
    quota: 200,
    usedCount: 0,
    active: true
  });

  const faqs = [
    {
      id: 'faq_1',
      category: 'Keamanan',
      question: 'Apakah iCourse (Ika Course) bebas iklan dan aman untuk anak?',
      answer: 'Ya, Mode Siswa 100% bebas iklan pihak ketiga, tanpa pesan pribadi ke anak, dan keluar Mode Siswa selalu dilindungi PIN Orang Tua.',
      orderIndex: 1,
      active: true
    },
    {
      id: 'faq_2',
      category: 'Kelas Live',
      question: 'Apakah iCourse menyediakan kelas Online dan Tatap Muka (Offline)?',
      answer: 'Ya! Orang Tua dapat memilih sesi Online (Zoom/Google Meet) atau Kelas Tatap Muka (Offline) di lokasi resmi iCourse.',
      orderIndex: 2,
      active: true
    }
  ];
  faqs.forEach((f) => {
    const { id, ...data } = f;
    batch.set(doc(db, 'faqs', id), data);
  });

  // 7. Support Contacts (synced live to Android)
  batch.set(doc(db, 'appSettings', 'supportContacts'), {
    complaintWhatsappNumber: '6281122009900',
    complaintWhatsappDisplay: '+62 811-2200-9900',
    complaintEmail: 'bantuan@ikacourse.id',
    operatingHours: 'Senin–Minggu, 07.00–21.00 WIB',
    updatedAt: serverTimestamp()
  });

  // 8. Starter School Exam Tryout & Questions
  batch.set(doc(db, 'tryoutExams', 'tryout_sd4_mtk_1'), {
    title: 'Tryout Ujian Sekolah Matematika SD 4',
    description: 'Latihan persiapan UTS/UAS Matematika dengan pembahasan lengkap.',
    gradeId: 'SD_4',
    subjectId: 'SD_MTK',
    durationMinutes: 20,
    passingScore: 75,
    published: true,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  });

  const tryoutQuestions = [
    {
      id: 'tq_sd4_mtk_1',
      examId: 'tryout_sd4_mtk_1',
      orderIndex: 1,
      questionText: 'Hasil dari 2/5 + 1/5 adalah...',
      options: ['3/10', '3/5', '2/5', '4/5'],
      correctIndex: 1,
      explanationText: 'Penyebut sudah sama (5), sehingga cukup menjumlahkan pembilang: 2 + 1 = 3 -> 3/5.',
      published: true
    },
    {
      id: 'tq_sd4_mtk_2',
      examId: 'tryout_sd4_mtk_1',
      orderIndex: 2,
      questionText: 'Jika panjang sisi persegi adalah 9 cm, maka kelilingnya adalah...',
      options: ['18 cm', '27 cm', '36 cm', '81 cm'],
      correctIndex: 2,
      explanationText: 'Keliling persegi = 4 x sisi = 4 x 9 cm = 36 cm.',
      published: true
    }
  ];
  tryoutQuestions.forEach((tq) => {
    const { id, ...data } = tq;
    batch.set(doc(db, 'tryoutQuestions', id), data);
  });

  // 9. Optional Admin-authored starter announcement, assignment & offline demo class
  if (adminUid) {
    batch.set(doc(db, 'communityPosts', 'post_welcome_icourse'), {
      authorId: adminUid,
      authorName: adminName || 'Admin iCourse',
      authorRole: 'ADMIN',
      category: 'PENGUMUMAN',
      title: 'Selamat Datang di Komunitas iCourse (Online & Tatap Muka)',
      content: 'Gunakan forum ini untuk berbagi tips belajar bersama Orang Tua lain serta memantau jadwal kelas tatap muka dan tugas mingguan.',
      pinned: true,
      likesCount: 1,
      commentsCount: 0,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });

    batch.set(doc(db, 'assignments', 'task_sd4_mtk_1'), {
      title: 'Latihan Pecahan & Tryout Pekan Ini',
      description: 'Tonton Bab 1 Pecahan Senilai dan selesaikan Tryout Matematika SD 4 sebelum akhir pekan.',
      gradeId: 'SD_4',
      subjectId: 'SD_MTK',
      teacherId: adminUid,
      teacherName: adminName || 'Tim Pengajar iCourse',
      dueEpochMs: Date.now() + 7 * 24 * 3600 * 1000,
      active: true,
      createdAt: serverTimestamp()
    });

    const nextStart = Date.now() + 48 * 3600 * 1000;
    batch.set(doc(db, 'classSessions', 'ses_offline_demo'), {
      classTypeId: 'KELOMPOK_KECIL',
      gradeId: 'SD_4',
      subjectId: 'SD_MTK',
      teacherId: adminUid,
      teacherName: adminName || 'Tim Pengajar iCourse',
      title: 'Klinik Pecahan Tatap Muka (Offline)',
      startEpochMs: nextStart,
      endEpochMs: nextStart + 60 * 60 * 1000,
      maxQuota: 5,
      bookedCount: 0,
      priceIdr: 95000,
      deliveryMode: 'OFFLINE',
      locationName: 'Ruang Belajar iCourse Pusat',
      locationAddress: 'Jl. Pendidikan Ceria No. 12, Jakarta Selatan',
      mapUrl: 'https://maps.google.com/?q=Jakarta+Selatan',
      meetingProvider: 'TATAP_MUKA',
      meetingUrl: '',
      status: 'OPEN',
      createdAt: serverTimestamp()
    });
  }

  await batch.commit();
}
