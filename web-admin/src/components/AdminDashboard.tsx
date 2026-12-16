import React, { useEffect, useState } from 'react';
import {
  collection,
  collectionGroup,
  deleteDoc,
  doc,
  onSnapshot,
  serverTimestamp,
  setDoc,
  updateDoc,
  type Firestore
} from 'firebase/firestore';
import {
  BookOpen,
  CalendarDays,
  CheckCircle2,
  ClipboardCheck,
  Database,
  Film,
  GraduationCap,
  MessageSquare,
  Phone,
  Plus,
  ShieldAlert,
  Trash2,
  Users
} from 'lucide-react';
import { seedInitialIcourseCatalog } from '../seedCurriculum';
import { detectVideoSourceLabel, extractYouTubeVideoId } from '../videoUrl';
import { AdminClassesPanel } from './AdminClassesPanel';
import { AdminOperationsPanel } from './AdminOperationsPanel';
import { CommunityAndTasksPanel } from './CommunityAndTasksPanel';
import { StudentAnalyticsSection } from './StudentAnalyticsSection';
import { TryoutBankPanel } from './TryoutBankPanel';
import {
  formatIdr,
  type ChapterDoc,
  type ChapterProgressAnalyticsDoc,
  type ChildAnalyticsDoc,
  type ClassSessionDoc,
  type EducationLevelDoc,
  type GradeDoc,
  type QuizAttemptAnalyticsDoc,
  type QuizQuestionDoc,
  type RefundRequestDoc,
  type SafetyReportDoc,
  type SubjectDoc,
  type SupportContactsDoc,
  type TeacherProfileDoc,
  type TryoutAttemptAnalyticsDoc,
  type TryoutExamDoc,
  type VerificationStatus,
  type VoucherDoc
} from '../types';

type AdminTab =
  | 'curriculum'
  | 'tryouts'
  | 'classes'
  | 'community'
  | 'teachers'
  | 'levels'
  | 'operations';

interface AdminDashboardProps {
  db: Firestore;
  adminUid: string;
  adminName: string;
}

export const AdminDashboard: React.FC<AdminDashboardProps> = ({ db, adminUid, adminName }) => {
  const [activeTab, setActiveTab] = useState<AdminTab>('curriculum');
  const [statusBanner, setStatusBanner] = useState<{ type: 'success' | 'error' | 'info'; text: string } | null>(null);
  const [busy, setBusy] = useState(false);
  const [showStudentTable, setShowStudentTable] = useState(true);

  // Live Firestore data
  const [levels, setLevels] = useState<EducationLevelDoc[]>([]);
  const [grades, setGrades] = useState<GradeDoc[]>([]);
  const [subjects, setSubjects] = useState<SubjectDoc[]>([]);
  const [chapters, setChapters] = useState<ChapterDoc[]>([]);
  const [questions, setQuestions] = useState<QuizQuestionDoc[]>([]);
  const [tryoutExams, setTryoutExams] = useState<TryoutExamDoc[]>([]);
  const [teachers, setTeachers] = useState<TeacherProfileDoc[]>([]);
  const [sessions, setSessions] = useState<ClassSessionDoc[]>([]);
  const [vouchers, setVouchers] = useState<VoucherDoc[]>([]);
  const [refunds, setRefunds] = useState<RefundRequestDoc[]>([]);
  const [reports, setReports] = useState<SafetyReportDoc[]>([]);
  const [supportContacts, setSupportContacts] = useState<SupportContactsDoc | null>(null);

  // Student analytics (collectionGroup)
  const [childrenList, setChildrenList] = useState<ChildAnalyticsDoc[]>([]);
  const [progressList, setProgressList] = useState<ChapterProgressAnalyticsDoc[]>([]);
  const [quizAttempts, setQuizAttempts] = useState<QuizAttemptAnalyticsDoc[]>([]);
  const [tryoutAttempts, setTryoutAttempts] = useState<TryoutAttemptAnalyticsDoc[]>([]);
  const [analyticsError, setAnalyticsError] = useState<string | null>(null);

  // Chapter & Video Tutorial Form
  const [editingChapterId, setEditingChapterId] = useState<string | null>(null);
  const [chGradeId, setChGradeId] = useState('SD_4');
  const [chSubjectId, setChSubjectId] = useState('SD_MTK');
  const [chOrder, setChOrder] = useState(1);
  const [chTitle, setChTitle] = useState('');
  const [chDesc, setChDesc] = useState('');
  const [chVideoUrl, setChVideoUrl] = useState('');
  const [chDurationSec, setChDurationSec] = useState(360);
  const [chSummary, setChSummary] = useState('');
  const [chFreePreview, setChFreePreview] = useState(true);
  const [chPublished, setChPublished] = useState(true);

  // Quiz Question Form
  const [quizChapterId, setQuizChapterId] = useState('');
  const [qText, setQText] = useState('');
  const [qOpt0, setQOpt0] = useState('');
  const [qOpt1, setQOpt1] = useState('');
  const [qOpt2, setQOpt2] = useState('');
  const [qOpt3, setQOpt3] = useState('');
  const [qCorrectIdx, setQCorrectIdx] = useState(0);
  const [qExplanation, setQExplanation] = useState('');

  // Teacher Form
  const [tUid, setTUid] = useState('');
  const [tEmail, setTEmail] = useState('');
  const [tName, setTName] = useState('');
  const [tPhone, setTPhone] = useState('');
  const [tEdu, setTEdu] = useState('S1 Pendidikan');
  const [tBio, setTBio] = useState('Pengajar ramah anak berpengalaman di iCourse.');
  const [tSubjects, setTSubjects] = useState('Matematika, IPA');
  const [tRate, setTRate] = useState(100000);
  const [tKtp, setTKtp] = useState(true);
  const [tBgCheck, setTBgCheck] = useState(true);
  const [tStatus, setTStatus] = useState<VerificationStatus>('VERIFIED');

  useEffect(() => {
    const onAnalyticsErr = (err: Error) => {
      setAnalyticsError(err.message);
    };

    const unsubs = [
      onSnapshot(collection(db, 'educationLevels'), (s) =>
        setLevels(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<EducationLevelDoc, 'id'>) })).sort((a, b) => a.orderIndex - b.orderIndex))
      ),
      onSnapshot(collection(db, 'grades'), (s) =>
        setGrades(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<GradeDoc, 'id'>) })).sort((a, b) => a.gradeNumber - b.gradeNumber))
      ),
      onSnapshot(collection(db, 'subjects'), (s) =>
        setSubjects(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<SubjectDoc, 'id'>) })))
      ),
      onSnapshot(collection(db, 'chapters'), (s) =>
        setChapters(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<ChapterDoc, 'id'>) })).sort((a, b) => a.orderIndex - b.orderIndex))
      ),
      onSnapshot(collection(db, 'quizQuestions'), (s) =>
        setQuestions(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<QuizQuestionDoc, 'id'>) })).sort((a, b) => a.orderIndex - b.orderIndex))
      ),
      onSnapshot(collection(db, 'tryoutExams'), (s) =>
        setTryoutExams(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<TryoutExamDoc, 'id'>) })))
      ),
      onSnapshot(collection(db, 'teachers'), (s) =>
        setTeachers(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<TeacherProfileDoc, 'id'>) })))
      ),
      onSnapshot(collection(db, 'classSessions'), (s) =>
        setSessions(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<ClassSessionDoc, 'id'>) })).sort((a, b) => a.startEpochMs - b.startEpochMs))
      ),
      onSnapshot(collection(db, 'vouchers'), (s) =>
        setVouchers(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<VoucherDoc, 'id'>) })))
      ),
      onSnapshot(collection(db, 'refundRequests'), (s) =>
        setRefunds(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<RefundRequestDoc, 'id'>) })))
      ),
      onSnapshot(collection(db, 'safetyReports'), (s) =>
        setReports(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<SafetyReportDoc, 'id'>) })))
      ),
      onSnapshot(doc(db, 'appSettings', 'supportContacts'), (snap) => {
        if (snap.exists()) {
          setSupportContacts({ id: snap.id, ...(snap.data() as Omit<SupportContactsDoc, 'id'>) });
        }
      }),
      onSnapshot(
        collectionGroup(db, 'children'),
        (s) => setChildrenList(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<ChildAnalyticsDoc, 'id'>) }))),
        onAnalyticsErr
      ),
      onSnapshot(
        collectionGroup(db, 'progress'),
        (s) => setProgressList(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<ChapterProgressAnalyticsDoc, 'id'>) }))),
        onAnalyticsErr
      ),
      onSnapshot(
        collectionGroup(db, 'quizAttempts'),
        (s) => setQuizAttempts(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<QuizAttemptAnalyticsDoc, 'id'>) }))),
        onAnalyticsErr
      ),
      onSnapshot(
        collectionGroup(db, 'tryoutAttempts'),
        (s) => setTryoutAttempts(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<TryoutAttemptAnalyticsDoc, 'id'>) }))),
        onAnalyticsErr
      )
    ];
    return () => unsubs.forEach((u) => u());
  }, [db]);

  const notify = (type: 'success' | 'error' | 'info', text: string) => {
    setStatusBanner({ type, text });
  };

  const handleSeedCatalog = async () => {
    setBusy(true);
    try {
      await seedInitialIcourseCatalog(db, adminUid, adminName);
      notify(
        'success',
        'Kurikulum awal SD 4–6, video tutorial, kuis, Bank Soal Tryout, kontak CS, kelas Offline contoh, dan pengumuman Komunitas berhasil diisi ke Firestore!'
      );
    } catch (err) {
      notify('error', `Gagal mengisi katalog awal: ${(err as Error).message}`);
    } finally {
      setBusy(false);
    }
  };

  const handleSaveChapter = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!chVideoUrl.trim().startsWith('https://')) {
      notify('error', 'URL video wajib diawali https:// (mendukung YouTube, Bunny Stream HLS .m3u8, atau MP4).');
      return;
    }
    setBusy(true);
    try {
      const id = editingChapterId || `ch_${chGradeId.toLowerCase()}_${Date.now().toString(36)}`;
      if (editingChapterId) {
        await updateDoc(doc(db, 'chapters', id), {
          gradeId: chGradeId,
          subjectId: chSubjectId,
          orderIndex: Number(chOrder),
          title: chTitle.trim(),
          description: chDesc.trim(),
          videoUrl: chVideoUrl.trim(),
          videoDurationSec: Number(chDurationSec),
          summaryContent: chSummary.trim(),
          freePreview: chFreePreview,
          published: chPublished,
          updatedAt: serverTimestamp()
        });
        notify('success', `Bab "${chTitle}" berhasil diperbarui!`);
      } else {
        await setDoc(doc(db, 'chapters', id), {
          gradeId: chGradeId,
          subjectId: chSubjectId,
          orderIndex: Number(chOrder),
          title: chTitle.trim(),
          description: chDesc.trim(),
          videoUrl: chVideoUrl.trim(),
          videoDurationSec: Number(chDurationSec),
          summaryContent: chSummary.trim(),
          freePreview: chFreePreview,
          published: chPublished,
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp()
        });
        notify('success', `Bab & Video Tutorial "${chTitle}" berhasil diterbitkan ke aplikasi Android!`);
      }
      setEditingChapterId(null);
      setChTitle('');
      setChDesc('');
      setChVideoUrl('');
      setChSummary('');
    } catch (err) {
      notify('error', `Gagal menyimpan bab: ${(err as Error).message}`);
    } finally {
      setBusy(false);
    }
  };

  const handleAddQuizQuestion = async (e: React.FormEvent) => {
    e.preventDefault();
    const targetChapter = quizChapterId || chapters[0]?.id;
    if (!targetChapter) {
      notify('error', 'Pilih bab terlebih dahulu sebelum menambahkan soal kuis.');
      return;
    }
    setBusy(true);
    try {
      const id = `q_${Date.now().toString(36)}`;
      const countForChapter = questions.filter((q) => q.chapterId === targetChapter).length;
      await setDoc(doc(db, 'quizQuestions', id), {
        chapterId: targetChapter,
        orderIndex: countForChapter + 1,
        questionText: qText.trim(),
        options: [qOpt0.trim(), qOpt1.trim(), qOpt2.trim(), qOpt3.trim()],
        correctIndex: Number(qCorrectIdx),
        explanationText: qExplanation.trim(),
        published: true
      });
      setQText('');
      setQOpt0('');
      setQOpt1('');
      setQOpt2('');
      setQOpt3('');
      setQExplanation('');
      notify('success', 'Soal kuis berpembahasan berhasil ditambahkan.');
    } catch (err) {
      notify('error', `Gagal menambah soal kuis: ${(err as Error).message}`);
    } finally {
      setBusy(false);
    }
  };

  const handleSaveTeacher = async (e: React.FormEvent) => {
    e.preventDefault();
    const cleanUid = tUid.trim();
    if (!cleanUid) {
      notify('error', 'Masukkan Firebase Auth UID Guru (terlihat saat guru login Google di portal web).');
      return;
    }
    setBusy(true);
    try {
      await setDoc(doc(db, 'teachers', cleanUid), {
        userId: cleanUid,
        email: tEmail.trim(),
        displayName: tName.trim(),
        phoneNumber: tPhone.trim(),
        verificationStatus: tStatus,
        idCardVerified: tKtp,
        backgroundCheckVerified: tBgCheck,
        educationSummary: tEdu.trim(),
        bio: tBio.trim(),
        specialtySubjects: tSubjects.trim(),
        hourlyRateIdr: Number(tRate),
        ratingAvg: 5,
        ratingCount: 0,
        updatedAt: serverTimestamp()
      });
      setTUid('');
      setTEmail('');
      setTName('');
      setTPhone('');
      notify('success', `Data & nomor HP guru "${tName}" disimpan (status ${tStatus}) dan tampil di Android.`);
    } catch (err) {
      notify('error', `Gagal menyimpan guru: ${(err as Error).message}`);
    } finally {
      setBusy(false);
    }
  };

  // Real-time KPI calculations
  const verifiedTeachersCount = teachers.filter((t) => t.verificationStatus === 'VERIFIED').length;
  const activeQuizChapterCount = new Set(questions.filter((q) => q.published).map((q) => q.chapterId)).size;
  const activeTryoutsCount = tryoutExams.filter((t) => t.published).length;
  const activeTicketsCount =
    reports.filter((r) => r.status !== 'SELESAI').length +
    refunds.filter((r) => r.status === 'MENUNGGU').length;

  const completedChaptersCount = progressList.filter((p) => p.videoCompleted && p.quizCompleted).length;
  const allScores = [
    ...quizAttempts.map((q) => q.scorePercent),
    ...tryoutAttempts.map((t) => t.scorePercent)
  ];
  const avgStudentScore =
    allScores.length > 0 ? Math.round(allScores.reduce((acc, s) => acc + s, 0) / allScores.length) : 0;

  return (
    <div>
      {/* Real-Time KPI Summary Widgets */}
      <div className="grid-3" style={{ marginBottom: 14 }}>
        <div className="stat-card">
          <span className="muted">Guru Terverifikasi (Online &amp; Offline)</span>
          <strong>{verifiedTeachersCount}</strong>
          <span className="muted">Total terdaftar: {teachers.length} pengajar</span>
        </div>
        <div className="stat-card">
          <span className="muted">Jumlah Video &amp; Bab Materi</span>
          <strong>{chapters.filter((c) => c.published).length}</strong>
          <span className="muted">Total draft + terbit: {chapters.length} bab</span>
        </div>
        <div className="stat-card">
          <span className="muted">Kuis &amp; Tryout Aktif</span>
          <strong>{activeQuizChapterCount + activeTryoutsCount}</strong>
          <span className="muted">
            {questions.length} soal kuis • {activeTryoutsCount} paket tryout
          </span>
        </div>
      </div>

      <div className="grid-3" style={{ marginBottom: 18 }}>
        <div className="stat-card">
          <span className="muted">Rata-Rata Skor Siswa (Kuis &amp; Tryout)</span>
          <strong>{allScores.length > 0 ? `${avgStudentScore}/100` : '—'}</strong>
          <span className="muted">{allScores.length} kali pengerjaan tercatat</span>
        </div>
        <div className="stat-card">
          <span className="muted">Progres Belajar Siswa</span>
          <strong>{completedChaptersCount} Bab Tuntas</strong>
          <span className="muted">{childrenList.length} profil siswa terpantau</span>
        </div>
        <div className="stat-card">
          <div className="row-between">
            <div>
              <span className="muted">Tiket Keamanan / Refund</span>
              <strong>{activeTicketsCount}</strong>
            </div>
            <button
              type="button"
              className="btn btn-outline"
              onClick={() => setShowStudentTable((prev) => !prev)}
            >
              {showStudentTable ? 'Tutup Rapor Siswa' : 'Lihat Rapor Siswa'}
            </button>
          </div>
        </div>
      </div>

      {showStudentTable && (
        <StudentAnalyticsSection
          childrenList={childrenList}
          progressList={progressList}
          quizAttempts={quizAttempts}
          tryoutAttempts={tryoutAttempts}
          analyticsError={analyticsError}
        />
      )}

      {statusBanner && <div className={`alert alert-${statusBanner.type}`}>{statusBanner.text}</div>}

      {/* Navigation Tabs */}
      <div className="tabs">
        <button className={`tab-btn ${activeTab === 'curriculum' ? 'active' : ''}`} onClick={() => setActiveTab('curriculum')}>
          <Film size={16} /> Kurikulum &amp; Video
        </button>
        <button className={`tab-btn ${activeTab === 'tryouts' ? 'active' : ''}`} onClick={() => setActiveTab('tryouts')}>
          <ClipboardCheck size={16} /> Bank Soal Tryout
        </button>
        <button className={`tab-btn ${activeTab === 'classes' ? 'active' : ''}`} onClick={() => setActiveTab('classes')}>
          <CalendarDays size={16} /> Kelas Online &amp; Offline
        </button>
        <button className={`tab-btn ${activeTab === 'community' ? 'active' : ''}`} onClick={() => setActiveTab('community')}>
          <MessageSquare size={16} /> Komunitas &amp; Tugas
        </button>
        <button className={`tab-btn ${activeTab === 'teachers' ? 'active' : ''}`} onClick={() => setActiveTab('teachers')}>
          <Users size={16} /> Guru &amp; No. HP
        </button>
        <button className={`tab-btn ${activeTab === 'levels' ? 'active' : ''}`} onClick={() => setActiveTab('levels')}>
          <GraduationCap size={16} /> Jenjang TK–SMA
        </button>
        <button className={`tab-btn ${activeTab === 'operations' ? 'active' : ''}`} onClick={() => setActiveTab('operations')}>
          <ShieldAlert size={16} /> Pengaduan, Voucher &amp; Refund
        </button>
      </div>

      {/* TAB 1: CURRICULUM & VIDEO TUTORIAL */}
      {activeTab === 'curriculum' && (
        <div>
          {chapters.length === 0 && (
            <div className="card" style={{ borderColor: '#1e78ff', background: '#f0f6ff' }}>
              <div className="row-between">
                <div>
                  <h3 style={{ marginBottom: 4 }}>Katalog Firestore Masih Kosong</h3>
                  <p className="muted" style={{ margin: 0 }}>
                    Klik tombol di samping untuk mengisi otomatis struktur TK–SMA (aktif SD 4–6), video contoh, kuis, Tryout, kontak CS, kelas Offline, dan pengumuman.
                  </p>
                </div>
                <button className="btn btn-primary" disabled={busy} onClick={handleSeedCatalog}>
                  <Database size={16} /> Isi Kurikulum Awal SD 4–6
                </button>
              </div>
            </div>
          )}

          <div className="grid-2">
            <form className="card" onSubmit={handleSaveChapter}>
              <h3>{editingChapterId ? 'Edit Bab & Video Tutorial' : 'Tambah Bab & Video Tutorial'}</h3>
              <p className="muted">
                Tempel link video <strong>YouTube</strong>, <strong>Bunny Stream HLS (.m3u8)</strong>, atau <strong>MP4 HTTPS</strong>. Kecepatan 0.5x–2x dan lompat ±10 detik otomatis aktif di Android.
              </p>

              <div className="grid-2">
                <div className="field">
                  <label>Kelas</label>
                  <select value={chGradeId} onChange={(e) => setChGradeId(e.target.value)}>
                    {(grades.length > 0 ? grades : [{ id: 'SD_4', name: 'SD Kelas 4' }, { id: 'SD_5', name: 'SD Kelas 5' }, { id: 'SD_6', name: 'SD Kelas 6' }]).map((g) => (
                      <option key={g.id} value={g.id}>{g.name}</option>
                    ))}
                  </select>
                </div>
                <div className="field">
                  <label>Mata Pelajaran</label>
                  <select value={chSubjectId} onChange={(e) => setChSubjectId(e.target.value)}>
                    {(subjects.length > 0 ? subjects : [{ id: 'SD_MTK', name: 'Matematika' }, { id: 'SD_IPA', name: 'IPA' }, { id: 'SD_BIND', name: 'Bahasa Indonesia' }]).map((s) => (
                      <option key={s.id} value={s.id}>{s.name}</option>
                    ))}
                  </select>
                </div>
              </div>

              <div className="grid-2">
                <div className="field">
                  <label>Urutan Bab</label>
                  <input type="number" min={1} max={100} value={chOrder} onChange={(e) => setChOrder(Number(e.target.value))} required />
                </div>
                <div className="field">
                  <label>Durasi Video (detik)</label>
                  <input type="number" min={10} max={14400} value={chDurationSec} onChange={(e) => setChDurationSec(Number(e.target.value))} required />
                </div>
              </div>

              <div className="field">
                <label>Judul Bab</label>
                <input
                  value={chTitle}
                  onChange={(e) => setChTitle(e.target.value)}
                  placeholder="Contoh: Pecahan Senilai & Operasi Campuran"
                  minLength={3}
                  required
                />
              </div>

              <div className="field">
                <label>Deskripsi Singkat</label>
                <input
                  value={chDesc}
                  onChange={(e) => setChDesc(e.target.value)}
                  placeholder="Apa yang akan dipelajari anak pada bab ini?"
                  minLength={3}
                  required
                />
              </div>

              <div className="field">
                <label>URL Video Tutorial (YouTube, Bunny Stream HLS .m3u8, atau MP4 HTTPS)</label>
                <input
                  type="url"
                  value={chVideoUrl}
                  onChange={(e) => setChVideoUrl(e.target.value)}
                  placeholder="https://www.youtube.com/watch?v=... atau https://vz-xxxx.b-cdn.net/.../playlist.m3u8"
                  required
                />
                {(() => {
                  const ytId = extractYouTubeVideoId(chVideoUrl);
                  if (ytId) {
                    return (
                      <iframe
                        className="video-preview-frame"
                        src={`https://www.youtube.com/embed/${ytId}?rel=0`}
                        title="Pratinjau Video YouTube"
                        allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                        allowFullScreen
                      />
                    );
                  }
                  if (chVideoUrl.startsWith('https://') && chVideoUrl.toLowerCase().includes('.mp4')) {
                    return <video className="video-preview" src={chVideoUrl} controls />;
                  }
                  return null;
                })()}
              </div>

              <div className="field">
                <label>Rangkuman Materi (min. 10 karakter)</label>
                <textarea
                  rows={4}
                  value={chSummary}
                  onChange={(e) => setChSummary(e.target.value)}
                  placeholder="Tulis poin-poin penting rangkuman bab untuk siswa..."
                  minLength={10}
                  required
                />
              </div>

              <div className="row-gap" style={{ marginBottom: 14 }}>
                <label className="row-gap">
                  <input type="checkbox" checked={chFreePreview} onChange={(e) => setChFreePreview(e.target.checked)} />
                  Coba Gratis (Bab 1)
                </label>
                <label className="row-gap">
                  <input type="checkbox" checked={chPublished} onChange={(e) => setChPublished(e.target.checked)} />
                  Terbitkan ke Android
                </label>
              </div>

              <div className="row-gap">
                <button className="btn btn-primary" type="submit" disabled={busy}>
                  <Plus size={16} /> {editingChapterId ? 'Simpan Perubahan' : 'Terbitkan Bab & Video'}
                </button>
                {editingChapterId && (
                  <button
                    type="button"
                    className="btn btn-outline"
                    onClick={() => {
                      setEditingChapterId(null);
                      setChTitle('');
                      setChDesc('');
                      setChVideoUrl('');
                      setChSummary('');
                    }}
                  >
                    Batal Edit
                  </button>
                )}
              </div>
            </form>

            <form className="card" onSubmit={handleAddQuizQuestion}>
              <h3>Tambah Soal Kuis &amp; Pembahasan</h3>
              <div className="field">
                <label>Pilih Bab</label>
                <select value={quizChapterId || chapters[0]?.id || ''} onChange={(e) => setQuizChapterId(e.target.value)}>
                  {chapters.map((c) => (
                    <option key={c.id} value={c.id}>
                      [{c.gradeId}] Bab {c.orderIndex}: {c.title}
                    </option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label>Pertanyaan</label>
                <textarea rows={2} value={qText} onChange={(e) => setQText(e.target.value)} minLength={5} required />
              </div>
              <div className="grid-2">
                <div className="field"><label>Opsi A</label><input value={qOpt0} onChange={(e) => setQOpt0(e.target.value)} required /></div>
                <div className="field"><label>Opsi B</label><input value={qOpt1} onChange={(e) => setQOpt1(e.target.value)} required /></div>
                <div className="field"><label>Opsi C</label><input value={qOpt2} onChange={(e) => setQOpt2(e.target.value)} required /></div>
                <div className="field"><label>Opsi D</label><input value={qOpt3} onChange={(e) => setQOpt3(e.target.value)} required /></div>
              </div>
              <div className="field">
                <label>Jawaban Benar</label>
                <select value={qCorrectIdx} onChange={(e) => setQCorrectIdx(Number(e.target.value))}>
                  <option value={0}>Opsi A</option>
                  <option value={1}>Opsi B</option>
                  <option value={2}>Opsi C</option>
                  <option value={3}>Opsi D</option>
                </select>
              </div>
              <div className="field">
                <label>Pembahasan Jawaban</label>
                <textarea rows={2} value={qExplanation} onChange={(e) => setQExplanation(e.target.value)} minLength={5} required />
              </div>
              <button className="btn btn-primary" type="submit" disabled={busy || chapters.length === 0}>
                <BookOpen size={16} /> Simpan Soal Kuis
              </button>
            </form>
          </div>

          <div className="card">
            <h3>Daftar Bab &amp; Video Tutorial ({chapters.length})</h3>
            {chapters.map((ch) => (
              <div key={ch.id} className="row-between" style={{ padding: '12px 0', borderBottom: '1px solid var(--border)' }}>
                <div>
                  <div className="row-gap">
                    <span className="pill pill-blue">{ch.gradeId}</span>
                    <span className="pill pill-coral">{ch.subjectId}</span>
                    <span className="pill pill-blue">{detectVideoSourceLabel(ch.videoUrl)}</span>
                    <span className={`pill ${ch.published ? 'pill-green' : 'pill-gold'}`}>
                      {ch.published ? 'Terbit' : 'Draft'}
                    </span>
                    {ch.freePreview && <span className="pill pill-green">Coba Gratis</span>}
                  </div>
                  <div style={{ fontWeight: 700, marginTop: 6 }}>Bab {ch.orderIndex}: {ch.title}</div>
                  <div className="muted" style={{ wordBreak: 'break-all' }}>Video: {ch.videoUrl}</div>
                  <div className="muted">Jumlah soal kuis: {questions.filter((q) => q.chapterId === ch.id).length}</div>
                </div>
                <div className="row-gap">
                  <button
                    className="btn btn-outline"
                    onClick={() => {
                      setEditingChapterId(ch.id);
                      setChGradeId(ch.gradeId);
                      setChSubjectId(ch.subjectId);
                      setChOrder(ch.orderIndex);
                      setChTitle(ch.title);
                      setChDesc(ch.description);
                      setChVideoUrl(ch.videoUrl);
                      setChDurationSec(ch.videoDurationSec);
                      setChSummary(ch.summaryContent);
                      setChFreePreview(ch.freePreview);
                      setChPublished(ch.published);
                      window.scrollTo({ top: 0, behavior: 'smooth' });
                    }}
                  >
                    Edit
                  </button>
                  <button className="btn btn-danger" onClick={() => deleteDoc(doc(db, 'chapters', ch.id))}>
                    <Trash2 size={15} />
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* TAB 2: SCHOOL EXAM TRYOUT BANK */}
      {activeTab === 'tryouts' && <TryoutBankPanel db={db} onNotify={notify} />}

      {/* TAB 3: ONLINE & OFFLINE CLASSES */}
      {activeTab === 'classes' && (
        <AdminClassesPanel
          db={db}
          sessions={sessions}
          teachers={teachers}
          adminUid={adminUid}
          adminName={adminName}
          busy={busy}
          setBusy={setBusy}
          onNotify={notify}
        />
      )}

      {/* TAB 4: COMMUNITY & ASSIGNMENTS */}
      {activeTab === 'community' && (
        <CommunityAndTasksPanel
          db={db}
          currentUid={adminUid}
          currentName={adminName}
          currentRole="ADMIN"
          onNotify={notify}
        />
      )}

      {/* TAB 5: TEACHER VERIFICATION & PHONE NUMBER */}
      {activeTab === 'teachers' && (
        <div className="grid-2">
          <form className="card" onSubmit={handleSaveTeacher}>
            <h3>Daftarkan / Edit Guru &amp; No. WhatsApp</h3>
            <p className="muted">
              Nomor WhatsApp/HP Guru yang diisi di sini akan otomatis tampil di aplikasi Android Orang Tua pada jadwal kelas &amp; halaman Kontak Layanan.
            </p>
            <div className="field"><label>Firebase UID Guru</label><input value={tUid} onChange={(e) => setTUid(e.target.value)} required /></div>
            <div className="field"><label>Email Gmail Guru</label><input type="email" value={tEmail} onChange={(e) => setTEmail(e.target.value)} required /></div>
            <div className="field"><label>Nama Tampilan Guru</label><input value={tName} onChange={(e) => setTName(e.target.value)} required /></div>
            <div className="field">
              <label><Phone size={13} /> Nomor WhatsApp / HP Guru (tampil di Android)</label>
              <input
                value={tPhone}
                onChange={(e) => setTPhone(e.target.value)}
                placeholder="6281234567890 atau 081234567890"
                maxLength={30}
              />
            </div>
            <div className="field"><label>Pendidikan</label><input value={tEdu} onChange={(e) => setTEdu(e.target.value)} required /></div>
            <div className="field"><label>Mapel Keahlian</label><input value={tSubjects} onChange={(e) => setTSubjects(e.target.value)} required /></div>
            <div className="field"><label>Honor per Sesi (IDR)</label><input type="number" value={tRate} onChange={(e) => setTRate(Number(e.target.value))} required /></div>
            <div className="field"><label>Bio Singkat</label><textarea rows={2} value={tBio} onChange={(e) => setTBio(e.target.value)} required /></div>
            <div className="row-gap" style={{ marginBottom: 12 }}>
              <label className="row-gap"><input type="checkbox" checked={tKtp} onChange={(e) => setTKtp(e.target.checked)} /> KTP Terverifikasi</label>
              <label className="row-gap"><input type="checkbox" checked={tBgCheck} onChange={(e) => setTBgCheck(e.target.checked)} /> Cek Latar Belakang Lolos</label>
            </div>
            <div className="field">
              <label>Status Verifikasi</label>
              <select value={tStatus} onChange={(e) => setTStatus(e.target.value as VerificationStatus)}>
                <option value="VERIFIED">VERIFIED (Aktif Mengajar)</option>
                <option value="PENDING">PENDING</option>
                <option value="REJECTED">REJECTED</option>
              </select>
            </div>
            <button className="btn btn-primary" type="submit" disabled={busy}>
              <CheckCircle2 size={16} /> Simpan Verifikasi Guru
            </button>
          </form>

          <div className="card">
            <h3>Daftar Guru ({teachers.length})</h3>
            {teachers.map((t) => (
              <div key={t.id} style={{ padding: '12px 0', borderBottom: '1px solid var(--border)' }}>
                <div className="row-between">
                  <strong>{t.displayName}</strong>
                  <span className={`pill ${t.verificationStatus === 'VERIFIED' ? 'pill-green' : t.verificationStatus === 'REJECTED' ? 'pill-red' : 'pill-gold'}`}>
                    {t.verificationStatus}
                  </span>
                </div>
                <div className="muted">
                  {t.email} • {t.specialtySubjects} • {formatIdr(t.hourlyRateIdr)}/sesi
                </div>
                <div className="muted">
                  No. WhatsApp: <strong>{t.phoneNumber ? t.phoneNumber : 'Belum diisi'}</strong>
                </div>
                <div className="row-gap" style={{ marginTop: 8 }}>
                  <button
                    className="btn btn-outline"
                    onClick={() => {
                      setTUid(t.userId || t.id);
                      setTEmail(t.email);
                      setTName(t.displayName);
                      setTPhone(t.phoneNumber || '');
                      setTEdu(t.educationSummary);
                      setTBio(t.bio);
                      setTSubjects(t.specialtySubjects);
                      setTRate(t.hourlyRateIdr);
                      setTKtp(t.idCardVerified);
                      setTBgCheck(t.backgroundCheckVerified);
                      setTStatus(t.verificationStatus);
                    }}
                  >
                    Edit / Isi No. HP
                  </button>
                  <button
                    className="btn btn-success"
                    onClick={() => updateDoc(doc(db, 'teachers', t.id), { verificationStatus: 'VERIFIED', idCardVerified: true, backgroundCheckVerified: true, updatedAt: serverTimestamp() })}
                  >
                    Setujui VERIFIED
                  </button>
                  <button
                    className="btn btn-danger"
                    onClick={() => updateDoc(doc(db, 'teachers', t.id), { verificationStatus: 'REJECTED', updatedAt: serverTimestamp() })}
                  >
                    Tolak
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* TAB 6: TK-SMA LEVELS & GRADES */}
      {activeTab === 'levels' && (
        <div className="grid-2">
          <div className="card">
            <h3>Jenjang Pendidikan (TK–SMA)</h3>
            {levels.map((lv) => (
              <div key={lv.id} className="row-between" style={{ padding: '10px 0', borderBottom: '1px solid var(--border)' }}>
                <div><strong>{lv.name}</strong> ({lv.code})</div>
                <button
                  className={`btn ${lv.active ? 'btn-success' : 'btn-outline'}`}
                  onClick={() => updateDoc(doc(db, 'educationLevels', lv.id), { active: !lv.active })}
                >
                  {lv.active ? 'Aktif' : 'Nonaktif'}
                </button>
              </div>
            ))}
          </div>
          <div className="card">
            <h3>Daftar Kelas</h3>
            {grades.map((g) => (
              <div key={g.id} className="row-between" style={{ padding: '10px 0', borderBottom: '1px solid var(--border)' }}>
                <div><strong>{g.name}</strong> <span className="muted">({g.levelId})</span></div>
                <button
                  className={`btn ${g.active ? 'btn-success' : 'btn-outline'}`}
                  onClick={() => updateDoc(doc(db, 'grades', g.id), { active: !g.active })}
                >
                  {g.active ? 'Aktif di Android' : 'Belum Aktif'}
                </button>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* TAB 7: SUPPORT CONTACTS, VOUCHERS, REFUNDS & SAFETY REPORTS */}
      {activeTab === 'operations' && (
        <AdminOperationsPanel
          db={db}
          supportContacts={supportContacts}
          vouchers={vouchers}
          refunds={refunds}
          reports={reports}
          busy={busy}
          setBusy={setBusy}
          onNotify={notify}
        />
      )}
    </div>
  );
};
