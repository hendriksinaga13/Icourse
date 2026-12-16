import React, { useEffect, useState } from 'react';
import {
  collection,
  doc,
  onSnapshot,
  query,
  serverTimestamp,
  setDoc,
  updateDoc,
  where,
  type Firestore
} from 'firebase/firestore';
import { CalendarPlus, CheckSquare, Wallet } from 'lucide-react';
import {
  formatIdr,
  type AttendanceStatus,
  type BookingDoc,
  type ClassSessionDoc,
  type ClassTypeId,
  type MeetingProvider,
  type TeacherProfileDoc
} from '../types';

interface TeacherDashboardProps {
  db: Firestore;
  teacherUid: string;
  teacherProfile: TeacherProfileDoc | null;
  fallbackName: string;
}

export const TeacherDashboard: React.FC<TeacherDashboardProps> = ({
  db,
  teacherUid,
  teacherProfile,
  fallbackName
}) => {
  const [sessions, setSessions] = useState<ClassSessionDoc[]>([]);
  const [bookings, setBookings] = useState<BookingDoc[]>([]);
  const [banner, setBanner] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  // Create Session Form
  const [title, setTitle] = useState('');
  const [classTypeId, setClassTypeId] = useState<ClassTypeId>('PRIVAT');
  const [gradeId, setGradeId] = useState('SD_4');
  const [subjectId, setSubjectId] = useState('SD_MTK');
  const [dateTimeLocal, setDateTimeLocal] = useState('');
  const [maxQuota, setMaxQuota] = useState(1);
  const [priceIdr, setPriceIdr] = useState(125000);
  const [meetingProvider, setMeetingProvider] = useState<MeetingProvider>('GOOGLE_MEET');
  const [meetingUrl, setMeetingUrl] = useState('https://meet.google.com/icourse-kelas-live');

  // Booking Notes Draft Map
  const [notesDraft, setNotesDraft] = useState<Record<string, string>>({});

  useEffect(() => {
    const qSessions = query(collection(db, 'classSessions'), where('teacherId', '==', teacherUid));
    const qBookings = query(collection(db, 'bookings'), where('teacherId', '==', teacherUid));

    const u1 = onSnapshot(qSessions, (s) =>
      setSessions(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<ClassSessionDoc, 'id'>) })).sort((a, b) => a.startEpochMs - b.startEpochMs))
    );
    const u2 = onSnapshot(qBookings, (s) =>
      setBookings(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<BookingDoc, 'id'>) })).sort((a, b) => b.startEpochMs - a.startEpochMs))
    );
    return () => {
      u1();
      u2();
    };
  }, [db, teacherUid]);

  const handleCreateSession = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!meetingUrl.startsWith('https://')) {
      setBanner('Tautan Zoom/Google Meet wajib diawali https://');
      return;
    }
    const startMs = dateTimeLocal ? new Date(dateTimeLocal).getTime() : Date.now() + 48 * 3600 * 1000;
    const endMs = startMs + 60 * 60 * 1000;
    setBusy(true);
    try {
      const id = `ses_${Date.now().toString(36)}`;
      await setDoc(doc(db, 'classSessions', id), {
        classTypeId,
        gradeId,
        subjectId,
        teacherId: teacherUid,
        teacherName: teacherProfile?.displayName || fallbackName || 'Guru iCourse',
        title: title.trim(),
        startEpochMs: startMs,
        endEpochMs: endMs,
        maxQuota: Number(maxQuota),
        bookedCount: 0,
        priceIdr: Number(priceIdr),
        meetingProvider,
        meetingUrl: meetingUrl.trim(),
        status: 'OPEN',
        createdAt: serverTimestamp()
      });
      setTitle('');
      setBanner('Jadwal kelas live baru berhasil dibuka dan langsung terlihat di aplikasi Orang Tua!');
    } catch (err) {
      setBanner(`Gagal membuka jadwal: ${(err as Error).message}`);
    } finally {
      setBusy(false);
    }
  };

  const handleSaveAttendance = async (bk: BookingDoc, attendance: AttendanceStatus) => {
    setBusy(true);
    try {
      const note = notesDraft[bk.id] ?? bk.teacherNoteForParent ?? '';
      await updateDoc(doc(db, 'bookings', bk.id), {
        status: attendance === 'HADIR' ? 'COMPLETED' : bk.status,
        attendanceStatus: attendance,
        teacherNoteForParent: note.trim() || null,
        updatedAt: serverTimestamp()
      });
      setBanner(`Absensi & catatan untuk orang tua ${bk.childNickname} berhasil disimpan.`);
    } catch (err) {
      setBanner(`Gagal menyimpan absensi: ${(err as Error).message}`);
    } finally {
      setBusy(false);
    }
  };

  const completedCount = bookings.filter((b) => b.attendanceStatus === 'HADIR' || b.status === 'COMPLETED').length;
  const hourlyRate = teacherProfile?.hourlyRateIdr ?? 100000;
  const estimatedHonor = completedCount * hourlyRate;

  return (
    <div>
      {/* Honor & Stats */}
      <div className="grid-3" style={{ marginBottom: 20 }}>
        <div className="stat-card">
          <span className="muted">Jadwal Kelas Dibuka</span>
          <strong>{sessions.length}</strong>
        </div>
        <div className="stat-card">
          <span className="muted">Sesi Hadir / Selesai</span>
          <strong>{completedCount}</strong>
        </div>
        <div className="stat-card">
          <span className="muted"><Wallet size={14} /> Estimasi Rekap Honor</span>
          <strong>{formatIdr(estimatedHonor)}</strong>
        </div>
      </div>

      {banner && <div className="alert alert-info">{banner}</div>}

      <div className="grid-2">
        {/* Create Class Session */}
        <form className="card" onSubmit={handleCreateSession}>
          <h3><CalendarPlus size={18} /> Buka Jadwal Kelas Live</h3>
          <div className="field">
            <label>Judul Kelas</label>
            <input value={title} onChange={(e) => setTitle(e.target.value)} placeholder="Contoh: Bedah Soal Pecahan SD 4" minLength={3} required />
          </div>
          <div className="grid-2">
            <div className="field">
              <label>Jenis Kelas</label>
              <select
                value={classTypeId}
                onChange={(e) => {
                  const next = e.target.value as ClassTypeId;
                  setClassTypeId(next);
                  setMaxQuota(next === 'PRIVAT' ? 1 : next === 'KELOMPOK_KECIL' ? 5 : 15);
                }}
              >
                <option value="PRIVAT">Privat (1 siswa)</option>
                <option value="KELOMPOK_KECIL">Kelompok Kecil (maks 5)</option>
                <option value="REGULER">Reguler (maks 15)</option>
              </select>
            </div>
            <div className="field">
              <label>Kelas</label>
              <select value={gradeId} onChange={(e) => setGradeId(e.target.value)}>
                <option value="SD_4">SD Kelas 4</option>
                <option value="SD_5">SD Kelas 5</option>
                <option value="SD_6">SD Kelas 6</option>
              </select>
            </div>
          </div>
          <div className="grid-2">
            <div className="field">
              <label>Mata Pelajaran</label>
              <select value={subjectId} onChange={(e) => setSubjectId(e.target.value)}>
                <option value="SD_MTK">Matematika</option>
                <option value="SD_IPA">IPA</option>
                <option value="SD_BIND">Bahasa Indonesia</option>
              </select>
            </div>
            <div className="field">
              <label>Tanggal & Jam Mulai</label>
              <input type="datetime-local" value={dateTimeLocal} onChange={(e) => setDateTimeLocal(e.target.value)} required />
            </div>
          </div>
          <div className="grid-2">
            <div className="field">
              <label>Kuota Siswa</label>
              <input type="number" min={1} max={50} value={maxQuota} onChange={(e) => setMaxQuota(Number(e.target.value))} required />
            </div>
            <div className="field">
              <label>Tarif per Siswa (IDR)</label>
              <input type="number" min={0} value={priceIdr} onChange={(e) => setPriceIdr(Number(e.target.value))} required />
            </div>
          </div>
          <div className="grid-2">
            <div className="field">
              <label>Platform Meeting</label>
              <select value={meetingProvider} onChange={(e) => setMeetingProvider(e.target.value as MeetingProvider)}>
                <option value="GOOGLE_MEET">Google Meet</option>
                <option value="ZOOM">Zoom</option>
              </select>
            </div>
            <div className="field">
              <label>Tautan Meeting (HTTPS)</label>
              <input type="url" value={meetingUrl} onChange={(e) => setMeetingUrl(e.target.value)} required />
            </div>
          </div>
          <button className="btn btn-primary" type="submit" disabled={busy}>Terbitkan Jadwal Kelas</button>
        </form>

        {/* Attendance & Parent Notes */}
        <div className="card">
          <h3><CheckSquare size={18} /> Daftar Hadir & Catatan Orang Tua ({bookings.length})</h3>
          <p className="muted">
            Catatan dikirim satu arah ke Dasbor Orang Tua (tanpa pesan pribadi ke anak sesuai kebijakan keamanan iCourse).
          </p>
          {bookings.length === 0 && <p className="muted">Belum ada siswa yang memesan jadwal Anda.</p>}
          {bookings.map((bk) => (
            <div key={bk.id} style={{ padding: '12px 0', borderBottom: '1px solid var(--border)' }}>
              <div className="row-between">
                <strong>{bk.sessionTitle} — {bk.childNickname}</strong>
                <span className="pill pill-blue">{bk.attendanceStatus}</span>
              </div>
              <div className="muted" style={{ marginBottom: 8 }}>
                Status pesanan: {bk.status} • Izin rekaman privat: {bk.recordingConsent ? 'Diizinkan' : 'Tidak'}
              </div>
              <div className="field">
                <label>Catatan Perkembangan untuk Orang Tua</label>
                <textarea
                  rows={2}
                  value={notesDraft[bk.id] ?? bk.teacherNoteForParent ?? ''}
                  onChange={(e) => setNotesDraft((prev) => ({ ...prev, [bk.id]: e.target.value }))}
                  placeholder="Contoh: Ananda sangat aktif menjawab soal pecahan hari ini..."
                />
              </div>
              <div className="row-gap">
                <button className="btn btn-success" disabled={busy} onClick={() => handleSaveAttendance(bk, 'HADIR')}>Hadir & Selesai</button>
                <button className="btn btn-outline" disabled={busy} onClick={() => handleSaveAttendance(bk, 'IZIN_SAKIT')}>Izin Sakit</button>
                <button className="btn btn-danger" disabled={busy} onClick={() => handleSaveAttendance(bk, 'GURU_BERHALANGAN')}>Guru Berhalangan</button>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
