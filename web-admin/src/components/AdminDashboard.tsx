import React, { useEffect, useState } from 'react';
import {
  collection,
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
  CheckCircle2,
  Database,
  Film,
  GraduationCap,
  Plus,
  ShieldAlert,
  Tag,
  Trash2,
  Users
} from 'lucide-react';
import { seedInitialIcourseCatalog } from '../seedCurriculum';
import { detectVideoSourceLabel, extractYouTubeVideoId } from '../videoUrl';
import {
  formatIdr,
  type ChapterDoc,
  type EducationLevelDoc,
  type GradeDoc,
  type QuizQuestionDoc,
  type RefundRequestDoc,
  type SafetyReportDoc,
  type SubjectDoc,
  type TeacherProfileDoc,
  type VerificationStatus,
  type VoucherDoc
} from '../types';

type AdminTab = 'curriculum' | 'levels' | 'teachers' | 'operations';

interface AdminDashboardProps {
  db: Firestore;
}

export const AdminDashboard: React.FC<AdminDashboardProps> = ({ db }) => {
  const [activeTab, setActiveTab] = useState<AdminTab>('curriculum');
  const [statusBanner, setStatusBanner] = useState<{ type: 'success' | 'error' | 'info'; text: string } | null>(null);
  const [busy, setBusy] = useState(false);

  // Live Firestore data
  const [levels, setLevels] = useState<EducationLevelDoc[]>([]);
  const [grades, setGrades] = useState<GradeDoc[]>([]);
  const [subjects, setSubjects] = useState<SubjectDoc[]>([]);
  const [chapters, setChapters] = useState<ChapterDoc[]>([]);
  const [questions, setQuestions] = useState<QuizQuestionDoc[]>([]);
  const [teachers, setTeachers] = useState<TeacherProfileDoc[]>([]);
  const [vouchers, setVouchers] = useState<VoucherDoc[]>([]);
  const [refunds, setRefunds] = useState<RefundRequestDoc[]>([]);
  const [reports, setReports] = useState<SafetyReportDoc[]>([]);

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
  const [tEdu, setTEdu] = useState('S1 Pendidikan');
  const [tBio, setTBio] = useState('Pengajar ramah anak berpengalaman di iCourse.');
  const [tSubjects, setTSubjects] = useState('Matematika, IPA');
  const [tRate, setTRate] = useState(100000);
  const [tKtp, setTKtp] = useState(true);
  const [tBgCheck, setTBgCheck] = useState(true);
  const [tStatus, setTStatus] = useState<VerificationStatus>('VERIFIED');

  // Voucher Form
  const [vCode, setVCode] = useState('');
  const [vType, setVType] = useState<'PERCENT' | 'FIXED'>('PERCENT');
  const [vVal, setVVal] = useState(20);
  const [vMin, setVMin] = useState(50000);
  const [vQuota, setVQuota] = useState(100);

  useEffect(() => {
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
      onSnapshot(collection(db, 'teachers'), (s) =>
        setTeachers(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<TeacherProfileDoc, 'id'>) })))
      ),
      onSnapshot(collection(db, 'vouchers'), (s) =>
        setVouchers(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<VoucherDoc, 'id'>) })))
      ),
      onSnapshot(collection(db, 'refundRequests'), (s) =>
        setRefunds(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<RefundRequestDoc, 'id'>) })))
      ),
      onSnapshot(collection(db, 'safetyReports'), (s) =>
        setReports(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<SafetyReportDoc, 'id'>) })))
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
      await seedInitialIcourseCatalog(db);
      notify('success', 'Kurikulum awal TK–SMA (aktif SD Kelas 4–6), video tutorial contoh, kuis, voucher ICOURSE20, dan FAQ berhasil diisi ke Firestore!');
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
      notify('success', `Data guru "${tName}" disimpan dengan status ${tStatus}.`);
    } catch (err) {
      notify('error', `Gagal menyimpan guru: ${(err as Error).message}`);
    } finally {
      setBusy(false);
    }
  };

  const handleCreateVoucher = async (e: React.FormEvent) => {
    e.preventDefault();
    const code = vCode.trim().toUpperCase();
    if (code.length < 3) return;
    setBusy(true);
    try {
      await setDoc(doc(db, 'vouchers', `voucher_${code.toLowerCase()}`), {
        code,
        discountType: vType,
        discountValue: Number(vVal),
        minTransactionIdr: Number(vMin),
        quota: Number(vQuota),
        usedCount: 0,
        active: true
      });
      setVCode('');
      notify('success', `Voucher promo ${code} aktif di aplikasi Android!`);
    } catch (err) {
      notify('error', `Gagal membuat voucher: ${(err as Error).message}`);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div>
      {/* KPI Summary */}
      <div className="grid-3" style={{ marginBottom: 20 }}>
        <div className="stat-card">
          <span className="muted">Total Bab & Video Tutorial</span>
          <strong>{chapters.length}</strong>
        </div>
        <div className="stat-card">
          <span className="muted">Guru Terverifikasi</span>
          <strong>{teachers.filter((t) => t.verificationStatus === 'VERIFIED').length}</strong>
        </div>
        <div className="stat-card">
          <span className="muted">Tiket Keamanan / Refund Aktif</span>
          <strong>
            {reports.filter((r) => r.status !== 'SELESAI').length +
              refunds.filter((r) => r.status === 'MENUNGGU').length}
          </strong>
        </div>
      </div>

      {statusBanner && (
        <div className={`alert alert-${statusBanner.type}`}>{statusBanner.text}</div>
      )}

      {/* Navigation Tabs */}
      <div className="tabs">
        <button
          className={`tab-btn ${activeTab === 'curriculum' ? 'active' : ''}`}
          onClick={() => setActiveTab('curriculum')}
        >
          <Film size={16} /> Kurikulum & Video Tutorial
        </button>
        <button
          className={`tab-btn ${activeTab === 'levels' ? 'active' : ''}`}
          onClick={() => setActiveTab('levels')}
        >
          <GraduationCap size={16} /> Jenjang TK–SMA
        </button>
        <button
          className={`tab-btn ${activeTab === 'teachers' ? 'active' : ''}`}
          onClick={() => setActiveTab('teachers')}
        >
          <Users size={16} /> Verifikasi Guru
        </button>
        <button
          className={`tab-btn ${activeTab === 'operations' ? 'active' : ''}`}
          onClick={() => setActiveTab('operations')}
        >
          <ShieldAlert size={16} /> Voucher, Refund & Keamanan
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
                    Klik tombol di samping untuk mengisi otomatis struktur TK–SMA (aktif SD Kelas 4–6), 3 mapel, 5 bab video contoh, kuis, voucher ICOURSE20, dan FAQ.
                  </p>
                </div>
                <button className="btn btn-primary" disabled={busy} onClick={handleSeedCatalog}>
                  <Database size={16} /> Isi Kurikulum Awal SD 4–6
                </button>
              </div>
            </div>
          )}

          <div className="grid-2">
            {/* Chapter + Bunny Stream Video Form */}
            <form className="card" onSubmit={handleSaveChapter}>
              <h3>{editingChapterId ? 'Edit Bab & Video Tutorial' : 'Tambah Bab & Video Tutorial'}</h3>
              <p className="muted">
                Tempel link video <strong>YouTube</strong> (<code>youtube.com/watch?v=...</code>, <code>youtu.be/...</code>, atau Shorts), <strong>Bunny Stream HLS (.m3u8)</strong>, atau <strong>MP4 HTTPS</strong>. Video langsung diputar siswa di Android.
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

            {/* Quiz Question Builder */}
            <form className="card" onSubmit={handleAddQuizQuestion}>
              <h3>Tambah Soal Kuis & Pembahasan</h3>
              <div className="field">
                <label>Pilih Bab</label>
                <select
                  value={quizChapterId || chapters[0]?.id || ''}
                  onChange={(e) => setQuizChapterId(e.target.value)}
                >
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

          {/* Chapters List */}
          <div className="card">
            <h3>Daftar Bab & Video Tutorial ({chapters.length})</h3>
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
                  <button
                    className="btn btn-danger"
                    onClick={() => deleteDoc(doc(db, 'chapters', ch.id))}
                  >
                    <Trash2 size={15} />
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* TAB 2: TK-SMA LEVELS & GRADES */}
      {activeTab === 'levels' && (
        <div className="grid-2">
          <div className="card">
            <h3>Jenjang Pendidikan (TK–SMA)</h3>
            {levels.map((lv) => (
              <div key={lv.id} className="row-between" style={{ padding: '10px 0', borderBottom: '1px solid var(--border)' }}>
                <div>
                  <strong>{lv.name}</strong> ({lv.code})
                </div>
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
                <div>
                  <strong>{g.name}</strong> <span className="muted">({g.levelId})</span>
                </div>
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

      {/* TAB 3: TEACHER VERIFICATION */}
      {activeTab === 'teachers' && (
        <div className="grid-2">
          <form className="card" onSubmit={handleSaveTeacher}>
            <h3>Daftarkan / Verifikasi Guru</h3>
            <p className="muted">
              Hanya guru berstatus <strong>VERIFIED</strong> (KTP & latar belakang terverifikasi) yang dapat masuk Portal Guru dan membuka kelas live.
            </p>
            <div className="field"><label>Firebase UID Guru</label><input value={tUid} onChange={(e) => setTUid(e.target.value)} required /></div>
            <div className="field"><label>Email Gmail Guru</label><input type="email" value={tEmail} onChange={(e) => setTEmail(e.target.value)} required /></div>
            <div className="field"><label>Nama Tampilan Guru</label><input value={tName} onChange={(e) => setTName(e.target.value)} required /></div>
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
                <div className="muted">{t.email} • {t.specialtySubjects} • {formatIdr(t.hourlyRateIdr)}/sesi</div>
                <div className="row-gap" style={{ marginTop: 8 }}>
                  <button
                    className="btn btn-outline"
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

      {/* TAB 4: VOUCHERS, REFUNDS & SAFETY REPORTS */}
      {activeTab === 'operations' && (
        <div className="grid-2">
          <div className="card">
            <h3><Tag size={16} /> Voucher Promo</h3>
            <form onSubmit={handleCreateVoucher} style={{ marginBottom: 16 }}>
              <div className="grid-2">
                <div className="field"><label>Kode Voucher</label><input value={vCode} onChange={(e) => setVCode(e.target.value.toUpperCase())} placeholder="ICOURSE25" required /></div>
                <div className="field">
                  <label>Tipe</label>
                  <select value={vType} onChange={(e) => setVType(e.target.value as 'PERCENT' | 'FIXED')}>
                    <option value="PERCENT">Persen (%)</option>
                    <option value="FIXED">Nominal (Rp)</option>
                  </select>
                </div>
                <div className="field"><label>Nilai Diskon</label><input type="number" min={1} value={vVal} onChange={(e) => setVVal(Number(e.target.value))} required /></div>
                <div className="field"><label>Kuota</label><input type="number" min={1} value={vQuota} onChange={(e) => setVQuota(Number(e.target.value))} required /></div>
              </div>
              <div className="field"><label>Minimal Transaksi (IDR)</label><input type="number" min={0} value={vMin} onChange={(e) => setVMin(Number(e.target.value))} /></div>
              <button className="btn btn-primary" type="submit" disabled={busy}>Buat Voucher</button>
            </form>

            {vouchers.map((v) => (
              <div key={v.id} className="row-between" style={{ padding: '8px 0', borderBottom: '1px solid var(--border)' }}>
                <div>
                  <strong>{v.code}</strong> ({v.discountType === 'PERCENT' ? `${v.discountValue}%` : formatIdr(v.discountValue)})
                  <div className="muted">Terpakai: {v.usedCount}/{v.quota}</div>
                </div>
                <button
                  className="btn btn-outline"
                  onClick={() => updateDoc(doc(db, 'vouchers', v.id), { active: !v.active })}
                >
                  {v.active ? 'Aktif' : 'Nonaktif'}
                </button>
              </div>
            ))}
          </div>

          <div>
            <div className="card">
              <h3>Permohonan Refund Orang Tua ({refunds.length})</h3>
              {refunds.length === 0 && <p className="muted">Belum ada permohonan refund.</p>}
              {refunds.map((r) => (
                <div key={r.id} style={{ padding: '10px 0', borderBottom: '1px solid var(--border)' }}>
                  <div className="row-between">
                    <strong>{r.reasonType} • {formatIdr(r.refundAmountIdr)}</strong>
                    <span className="pill pill-gold">{r.status}</span>
                  </div>
                  <p className="muted" style={{ margin: '4px 0 8px' }}>{r.reasonDetail}</p>
                  <div className="row-gap">
                    <button className="btn btn-success" onClick={() => updateDoc(doc(db, 'refundRequests', r.id), { status: 'DISETUJUI', updatedAt: serverTimestamp() })}>Setujui</button>
                    <button className="btn btn-danger" onClick={() => updateDoc(doc(db, 'refundRequests', r.id), { status: 'DITOLAK', updatedAt: serverTimestamp() })}>Tolak</button>
                  </div>
                </div>
              ))}
            </div>

            <div className="card">
              <h3>Laporan Keamanan & Bantuan ({reports.length})</h3>
              {reports.length === 0 && <p className="muted">Belum ada laporan masuk.</p>}
              {reports.map((rep) => (
                <div key={rep.id} style={{ padding: '10px 0', borderBottom: '1px solid var(--border)' }}>
                  <div className="row-between">
                    <span className={`pill ${rep.category === 'KEAMANAN_ANAK' ? 'pill-red' : 'pill-coral'}`}>{rep.category}</span>
                    <span className="pill pill-blue">{rep.status}</span>
                  </div>
                  <p style={{ margin: '6px 0' }}>{rep.description}</p>
                  <div className="muted" style={{ marginBottom: 8 }}>Pelapor: {rep.reporterEmail}</div>
                  <div className="row-gap">
                    <button className="btn btn-outline" onClick={() => updateDoc(doc(db, 'safetyReports', rep.id), { status: 'DITINJAU', updatedAt: serverTimestamp() })}>Tandai Ditinjau</button>
                    <button className="btn btn-success" onClick={() => updateDoc(doc(db, 'safetyReports', rep.id), { status: 'SELESAI', updatedAt: serverTimestamp() })}>Selesaikan</button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
