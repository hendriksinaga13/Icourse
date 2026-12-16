const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_hendrik";
const ADMIN_EMAIL = "hendriksinaga537@gmail.com";
const PARENT_A_UID = "parent_a_123";
const PARENT_B_UID = "parent_b_456";
const TEACHER_UID = "teacher_dimas";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("chapters").where("published", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(PARENT_A_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(PARENT_A_UID).set({
      userId: PARENT_A_UID,
      role: "PARENT",
      fullName: "Anon",
      email: "anon@gmail.com",
      phone: "08123456789",
      timezone: "WIB",
      parentPin: "1234",
      pdpAccepted: true,
      termsVersion: "v1.0",
      privacyVersion: "UU-PDP-v1.0",
      defaultPrivateRecordingConsent: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Parent onboarding profile creation, update, and anti-role-escalation", async () => {
  const parentDb = testEnv.authenticatedContext(PARENT_A_UID, {
    email: "ibu.ika@gmail.com",
    email_verified: true,
  }).firestore();

  const created = pastDate(10000);

  // Valid parent registration payload (mirrors Kotlin repository)
  await assertSucceeds(
    parentDb.collection("users").doc(PARENT_A_UID).set({
      userId: PARENT_A_UID,
      role: "PARENT",
      fullName: "Ibu Rina Sari",
      email: "ibu.ika@gmail.com",
      phone: "081288904411",
      timezone: "WIB",
      parentPin: "4321",
      pdpAccepted: true,
      pdpAcceptedAt: created,
      termsVersion: "v1.0-2026",
      privacyVersion: "UU-PDP-v1.0",
      defaultPrivateRecordingConsent: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject self-escalation to ADMIN on update
  await assertFails(
    parentDb.collection("users").doc(PARENT_A_UID).update({
      role: "ADMIN",
      updatedAt: pastDate(1000),
    })
  );

  // Reject invalid future timestamp
  await assertFails(
    parentDb.collection("users").doc(PARENT_A_UID).update({
      fullName: "Ibu Rina",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Valid partial update of profile & PIN
  await assertSucceeds(
    parentDb.collection("users").doc(PARENT_A_UID).update({
      fullName: "Ibu Rina Wijaya",
      timezone: "WITA",
      parentPin: "5678",
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user PII read must fail
  const parentBDb = testEnv.authenticatedContext(PARENT_B_UID, {
    email: "other@gmail.com",
    email_verified: true,
  }).firestore();
  await assertFails(parentBDb.collection("users").doc(PARENT_A_UID).get());
  await assertFails(parentBDb.collection("users").get());
});

test("Child profiles under /users/{uid}/children enforce owner isolation", async () => {
  const parentADb = testEnv.authenticatedContext(PARENT_A_UID).firestore();
  const parentBDb = testEnv.authenticatedContext(PARENT_B_UID).firestore();
  const now = pastDate(8000);

  await assertSucceeds(
    parentADb.collection("users").doc(PARENT_A_UID).collection("children").doc("child_1").set({
      parentId: PARENT_A_UID,
      nickname: "Raka",
      gradeId: "SD_5",
      avatarKey: "roket",
      dailyLimitMinutes: 60,
      dailyUsedMinutes: 0,
      lastStudyDateIso: "2026-12-16",
      allowPrivateRecording: true,
      totalStars: 0,
      badgesCount: 0,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Owner can list own children subcollection
  await assertSucceeds(
    parentADb.collection("users").doc(PARENT_A_UID).collection("children").get()
  );

  // Another parent cannot read or write Parent A's children
  await assertFails(
    parentBDb.collection("users").doc(PARENT_A_UID).collection("children").get()
  );
  await assertFails(
    parentBDb.collection("users").doc(PARENT_A_UID).collection("children").doc("child_1").update({
      nickname: "Hijacked",
      updatedAt: pastDate(1000),
    })
  );
});

test("Bootstrap Admin (verified email) can publish chapters with Bunny Stream URL; unverified spoof fails", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  const parentDb = testEnv.authenticatedContext(PARENT_A_UID, {
    email: "parent@gmail.com",
    email_verified: true,
  }).firestore();

  const now = pastDate(5000);
  const chapterPayload = {
    gradeId: "SD_5",
    subjectId: "SUBJ_SD_MTK",
    orderIndex: 1,
    title: "Operasi Pecahan & Desimal",
    description: "Belajar penjumlahan pecahan dengan video interaktif.",
    videoUrl: "https://vz-demo.b-cdn.net/sample/playlist.m3u8",
    videoDurationSec: 420,
    summaryContent: "Samakan penyebut pecahan dengan KPK terlebih dahulu sebelum menjumlahkan pembilang.",
    freePreview: true,
    published: true,
    createdAt: now,
    updatedAt: now,
  };

  // Unverified email spoof rejected
  await assertFails(spoofAdminDb.collection("chapters").doc("ch_1").set(chapterPayload));

  // Regular parent cannot write chapters
  await assertFails(parentDb.collection("chapters").doc("ch_1").set(chapterPayload));

  // Verified bootstrap admin succeeds
  await assertSucceeds(adminDb.collection("chapters").doc("ch_1").set(chapterPayload));

  // Non-HTTPS videoUrl rejected even for Admin
  await assertFails(
    adminDb.collection("chapters").doc("ch_2").set({
      ...chapterPayload,
      videoUrl: "http://insecure.example.com/video.mp4",
    })
  );

  // Parent filtered query for published chapters succeeds; unfiltered fails
  await assertSucceeds(parentDb.collection("chapters").where("published", "==", true).get());
  await assertFails(parentDb.collection("chapters").get());
});

test("Live class bookings enforce parent/teacher scoping and prevent cross-parent access", async () => {
  const now = pastDate(5000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("teachers").doc(TEACHER_UID).set({
      userId: TEACHER_UID,
      email: "dimas@gmail.com",
      displayName: "Kak Dimas Saputra",
      verificationStatus: "VERIFIED",
      idCardVerified: true,
      backgroundCheckVerified: true,
      educationSummary: "S1 Pendidikan Matematika",
      bio: "Pengajar berpengalaman SD 4-6.",
      specialtySubjects: "Matematika",
      hourlyRateIdr: 95000,
      ratingAvg: 4.9,
      ratingCount: 12,
      updatedAt: now,
    });
    await db.collection("classSessions").doc("sess_1").set({
      classTypeId: "PRIVAT",
      gradeId: "SD_5",
      subjectId: "SUBJ_SD_MTK",
      teacherId: TEACHER_UID,
      teacherName: "Kak Dimas Saputra",
      title: "Privat Matematika Kelas 5",
      startEpochMs: Date.now() + 172800000,
      endEpochMs: Date.now() + 176400000,
      maxQuota: 1,
      bookedCount: 0,
      priceIdr: 120000,
      meetingProvider: "ZOOM",
      meetingUrl: "https://zoom.us/j/123456789",
      status: "OPEN",
      createdAt: now,
    });
  });

  const parentADb = testEnv.authenticatedContext(PARENT_A_UID).firestore();
  const parentBDb = testEnv.authenticatedContext(PARENT_B_UID).firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();

  await assertSucceeds(
    parentADb.collection("bookings").doc("book_1").set({
      sessionId: "sess_1",
      sessionTitle: "Privat Matematika Kelas 5",
      parentId: PARENT_A_UID,
      childId: "child_1",
      childNickname: "Raka",
      teacherId: TEACHER_UID,
      teacherName: "Kak Dimas Saputra",
      startEpochMs: Date.now() + 172800000,
      priceIdr: 120000,
      meetingProvider: "ZOOM",
      meetingUrl: "https://zoom.us/j/123456789",
      status: "CONFIRMED",
      recordingConsent: true,
      reminderH1Scheduled: true,
      reminder1hScheduled: true,
      attendanceStatus: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Assigned teacher can record attendance and parent note
  await assertSucceeds(
    teacherDb.collection("bookings").doc("book_1").update({
      attendanceStatus: "HADIR",
      teacherNoteForParent: "Raka sangat antusias dan sudah menguasai pecahan.",
      status: "COMPLETED",
      updatedAt: pastDate(1000),
    })
  );

  // Scoped queries succeed for Parent A and Teacher; cross-parent read fails
  await assertSucceeds(parentADb.collection("bookings").where("parentId", "==", PARENT_A_UID).get());
  await assertSucceeds(teacherDb.collection("bookings").where("teacherId", "==", TEACHER_UID).get());
  await assertFails(parentBDb.collection("bookings").doc("book_1").get());
  await assertFails(parentBDb.collection("bookings").get());
});

test("Offline sessions, support contacts, community posts, assignments, tryouts & Admin analytics enforce rules", async () => {
  const now = pastDate(4000);
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const parentADb = testEnv.authenticatedContext(PARENT_A_UID, {
    email: "ibu.ika@gmail.com",
    email_verified: true,
  }).firestore();

  // Admin writes dynamic support/complaint contacts; parent can read, cannot write
  const contactsPayload = {
    complaintWhatsappNumber: "6281234567890",
    complaintWhatsappDisplay: "+62 812-3456-7890",
    complaintEmail: "pengaduan@ikacourse.id",
    operatingHours: "Senin–Sabtu, 08.00–20.00 WIB",
    updatedAt: now,
  };
  await assertSucceeds(adminDb.collection("appSettings").doc("supportContacts").set(contactsPayload));
  await assertSucceeds(parentADb.collection("appSettings").doc("supportContacts").get());
  await assertFails(parentADb.collection("appSettings").doc("supportContacts").set(contactsPayload));

  // Admin creates OFFLINE session without Zoom URL
  await assertSucceeds(
    adminDb.collection("classSessions").doc("sess_offline_1").set({
      classTypeId: "KELOMPOK_KECIL",
      gradeId: "SD_4",
      subjectId: "SD_MTK",
      teacherId: TEACHER_UID,
      teacherName: "Kak Dimas Saputra",
      title: "Bimbel Tatap Muka Pecahan",
      startEpochMs: Date.now() + 86400000,
      endEpochMs: Date.now() + 90000000,
      maxQuota: 5,
      bookedCount: 0,
      priceIdr: 85000,
      deliveryMode: "OFFLINE",
      locationName: "Cabang iCourse Kemang",
      locationAddress: "Jl. Kemang Raya No. 12, Jakarta Selatan",
      mapUrl: "https://maps.google.com/?q=-6.2607,106.8131",
      meetingProvider: "TATAP_MUKA",
      meetingUrl: "",
      status: "OPEN",
      createdAt: now,
    })
  );

  // Community post rules: Admin can pin PENGUMUMAN; Parent can only post unpinned DISKUSI
  await assertSucceeds(
    adminDb.collection("communityPosts").doc("post_admin_1").set({
      authorId: ADMIN_UID,
      authorName: "Admin iCourse",
      authorRole: "ADMIN",
      category: "PENGUMUMAN",
      title: "Jadwal Tryout Nasional SD",
      content: "Tryout Matematika & IPA sudah dibuka minggu ini.",
      pinned: true,
      likesCount: 0,
      commentsCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    parentADb.collection("communityPosts").doc("post_parent_bad").set({
      authorId: PARENT_A_UID,
      authorName: "Ibu Rina",
      authorRole: "PARENT",
      category: "PENGUMUMAN",
      title: "Spoof Pengumuman",
      content: "Tidak boleh membuat pengumuman resmi.",
      pinned: true,
      likesCount: 0,
      commentsCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    parentADb.collection("communityPosts").doc("post_parent_ok").set({
      authorId: PARENT_A_UID,
      authorName: "Ibu Rina",
      authorRole: "PARENT",
      category: "DISKUSI",
      title: "Tips mendampingi anak kelas 4",
      content: "Bagaimana cara membagi waktu belajar Matematika di rumah?",
      pinned: false,
      likesCount: 0,
      commentsCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    parentADb.collection("communityPosts").doc("post_admin_1").collection("comments").doc("c_1").set({
      postId: "post_admin_1",
      authorId: PARENT_A_UID,
      authorName: "Ibu Rina",
      authorRole: "PARENT",
      body: "Terima kasih infonya, sangat membantu!",
      createdAt: now,
    })
  );

  // Tryout Exam & Attempt
  await assertSucceeds(
    adminDb.collection("tryoutExams").doc("try_sd4_1").set({
      title: "Tryout UTS Matematika SD 4",
      description: "Simulasi soal ujian tengah semester Matematika kelas 4.",
      gradeId: "SD_4",
      subjectId: "SD_MTK",
      durationMinutes: 20,
      passingScore: 75,
      published: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    parentADb.collection("users").doc(PARENT_A_UID).collection("tryoutAttempts").doc("att_1").set({
      childId: "child_1",
      examId: "try_sd4_1",
      examTitle: "Tryout UTS Matematika SD 4",
      scorePercent: 85,
      correctCount: 17,
      totalQuestions: 20,
      passed: true,
      starsEarned: 25,
      completedAt: now,
    })
  );

  // CollectionGroup analytics: allowed for Admin, denied for regular Parent
  await assertSucceeds(adminDb.collectionGroup("tryoutAttempts").get());
  await assertFails(parentADb.collectionGroup("tryoutAttempts").get());
});

