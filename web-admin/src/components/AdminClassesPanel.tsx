import React, { useState } from 'react';
import { deleteDoc, doc, serverTimestamp, setDoc, type Firestore } from 'firebase/firestore';
import { CalendarPlus, MapPin, Trash2, Video } from 'lucide-react';
import {
  formatIdr,
  type ClassSessionDoc,
  type ClassTypeId,
  type DeliveryMode,
  type MeetingProvider,
  type TeacherProfileDoc
} from '../types';

interface AdminClassesPanelProps {
  db: Firestore;
  sessions: ClassSessionDoc[];
  teachers: TeacherProfileDoc[];
  adminUid: string;
  adminName: string;
  busy: boolean;
  setBusy: (val: boolean) => void;
  onNotify: (type: 'success' | 'error' | 'info', text: string) => void;
}

export const AdminClassesPanel: React.FC<AdminClassesPanelProps> = ({
  db,
  sessions,
  teachers,
  adminUid,
  adminName,
  busy,
  setBusy,
  onNotify
}) => {
  const verifiedTeachers = teachers.filter((t) => t.verificationStatus === 'VERIFIED');

  const [title, setTitle] = useState('');
  const [selectedTeacherUid, setSelectedTeacherUid] = useState('');
  const [classTypeId, setClassTypeId] = useState<ClassTypeId>('KELOMPOK_KECIL');
  const [gradeId, setGradeId] = useState('SD_4');
  const [subjectId, setSubjectId] = useState('SD_MTK');
  const [deliveryMode, setDeliveryMode] = useState<DeliveryMode>('OFFLINE');
  const [dateTimeLocal, setDateTimeLocal] = useState('');
  const [maxQuota, setMaxQuota] = useState(5);
  const [priceIdr, setPriceIdr] = useState(95000);
  const [meetingProvider, setMeetingProvider] = useState<MeetingProvider>('GOOGLE_MEET');
  const [meetingUrl, setMeetingUrl] = useState('https://meet.google.com/icourse-kelas-live');
  const [locationName, setLocationName] = useState('Ruang Belajar iCourse Pusat');
  const [locationAddress, setLocationAddress] = useState('Jl. Pendidikan Ceria No. 12, Jakarta Selatan');
  const [mapUrl, setMapUrl] = useState('https://maps.google.com/?q=Jakarta+Selatan');

  const handleCreateSession = async (e: React.FormEvent) => {
    e.preventDefault();
    if (deliveryMode === 'ONLINE' && !meetingUrl.trim().startsWith('https://')) {
      onNotify('error', 'Untuk kelas Online, tautan Zoom/Google Meet wajib diawali https://');
      return;
    }
    if (deliveryMode === 'OFFLINE') {
      if (locationName.trim().length < 3 || locationAddress.trim().length < 5) {
        onNotify('error', 'Isi nama lokasi dan alamat lengkap kelas Tatap Muka (Offline).');
        return;
      }
      if (mapUrl.trim() && !mapUrl.trim().startsWith('https://')) {
        onNotify('error', 'Tautan Google Maps harus diawali https:// (atau kosongkan).');
        return;
      }
    }

    const chosenTeacher = verifiedTeachers.find((t) => t.userId === selectedTeacherUid) || verifiedTeachers[0];
    const teacherId = chosenTeacher?.userId || adminUid;
    const teacherName = chosenTeacher?.displayName || adminName || 'Tim Pengajar iCourse';
    const startMs = dateTimeLocal ? new Date(dateTimeLocal).getTime() : Date.now() + 48 * 3600 * 1000;

    setBusy(true);
    try {
      const id = `ses_${Date.now().toString(36)}`;
      await setDoc(doc(db, 'classSessions', id), {
        classTypeId,
        gradeId,
        subjectId,
        teacherId,
        teacherName,
        title: title.trim(),
        startEpochMs: startMs,
        endEpochMs: startMs + 60 * 60 * 1000,
        maxQuota: Number(maxQuota),
        bookedCount: 0,
        priceIdr: Number(priceIdr),
        deliveryMode,
        locationName: deliveryMode === 'OFFLINE' ? locationName.trim() : '',
        locationAddress: deliveryMode === 'OFFLINE' ? locationAddress.trim() : '',
        mapUrl: deliveryMode === 'OFFLINE' ? mapUrl.trim() : '',
        meetingProvider: deliveryMode === 'OFFLINE' ? 'TATAP_MUKA' : meetingProvider,
        meetingUrl: deliveryMode === 'ONLINE' ? meetingUrl.trim() : '',
        status: 'OPEN',
        createdAt: serverTimestamp()
      });
      setTitle('');
      onNotify(
        'success',
        `Jadwal kelas ${deliveryMode === 'OFFLINE' ? 'Tatap Muka (Offline)' : 'Online'} berhasil diterbitkan ke aplikasi Android!`
      );
    } catch (err) {
      onNotify('error', `Gagal membuat jadwal kelas: ${(err as Error).message}`);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="grid-2">
      <form className="card" onSubmit={handleCreateSession}>
        <h3>
          <CalendarPlus size={18} /> Buka Jadwal Kelas Online &amp; Tatap Muka (Offline)
        </h3>
        <div className="field">
          <label>Mode Pelaksanaan</label>
          <select value={deliveryMode} onChange={(e) => setDeliveryMode(e.target.value as DeliveryMode)}>
            <option value="OFFLINE">Tatap Muka (Offline + Lokasi)</option>
            <option value="ONLINE">Online (Zoom / Google Meet)</option>
          </select>
        </div>

        <div className="field">
          <label>Judul Kelas</label>
          <input
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="Contoh: Klinik Pecahan Tatap Muka SD 4"
            minLength={3}
            required
          />
        </div>

        <div className="field">
          <label>Guru Pengampu</label>
          <select
            value={selectedTeacherUid || verifiedTeachers[0]?.userId || ''}
            onChange={(e) => setSelectedTeacherUid(e.target.value)}
          >
            {verifiedTeachers.length === 0 ? (
              <option value="">{adminName} (Tim iCourse)</option>
            ) : (
              verifiedTeachers.map((t) => (
                <option key={t.id} value={t.userId}>
                  {t.displayName} ({t.specialtySubjects})
                </option>
              ))
            )}
          </select>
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
            <label>Kelas &amp; Mapel</label>
            <div className="row-gap">
              <select value={gradeId} onChange={(e) => setGradeId(e.target.value)} style={{ flex: 1 }}>
                <option value="SD_4">SD 4</option>
                <option value="SD_5">SD 5</option>
                <option value="SD_6">SD 6</option>
              </select>
              <select value={subjectId} onChange={(e) => setSubjectId(e.target.value)} style={{ flex: 1 }}>
                <option value="SD_MTK">MTK</option>
                <option value="SD_IPA">IPA</option>
                <option value="SD_BIND">B. Indo</option>
              </select>
            </div>
          </div>
        </div>

        <div className="grid-2">
          <div className="field">
            <label>Tanggal &amp; Jam Mulai</label>
            <input type="datetime-local" value={dateTimeLocal} onChange={(e) => setDateTimeLocal(e.target.value)} required />
          </div>
          <div className="field">
            <label>Kuota / Tarif (IDR)</label>
            <div className="row-gap">
              <input type="number" min={1} max={50} value={maxQuota} onChange={(e) => setMaxQuota(Number(e.target.value))} style={{ width: 80 }} required />
              <input type="number" min={0} value={priceIdr} onChange={(e) => setPriceIdr(Number(e.target.value))} style={{ flex: 1 }} required />
            </div>
          </div>
        </div>

        {deliveryMode === 'ONLINE' ? (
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
        ) : (
          <div>
            <div className="field">
              <label>Nama Lokasi / Cabang Tatap Muka</label>
              <input
                value={locationName}
                onChange={(e) => setLocationName(e.target.value)}
                placeholder="Ruang Belajar iCourse Pusat"
                required
              />
            </div>
            <div className="field">
              <label>Alamat Lengkap Tatap Muka</label>
              <textarea
                rows={2}
                value={locationAddress}
                onChange={(e) => setLocationAddress(e.target.value)}
                placeholder="Jl. Pendidikan Ceria No. 12, Jakarta Selatan"
                required
              />
            </div>
            <div className="field">
              <label>Tautan Google Maps (HTTPS, opsional)</label>
              <input
                type="url"
                value={mapUrl}
                onChange={(e) => setMapUrl(e.target.value)}
                placeholder="https://maps.google.com/?q=..."
              />
            </div>
          </div>
        )}

        <button className="btn btn-primary" type="submit" disabled={busy}>
          Terbitkan Jadwal Kelas
        </button>
      </form>

      <div className="card">
        <h3>Daftar Jadwal Kelas ({sessions.length})</h3>
        {sessions.length === 0 && <p className="muted">Belum ada jadwal kelas.</p>}
        {sessions.map((ses) => {
          const isOffline = ses.deliveryMode === 'OFFLINE' || ses.meetingProvider === 'TATAP_MUKA';
          return (
            <div key={ses.id} style={{ padding: '12px 0', borderBottom: '1px solid var(--border)' }}>
              <div className="row-between">
                <div className="row-gap">
                  <span className={`pill ${isOffline ? 'pill-green' : 'pill-blue'}`}>
                    {isOffline ? <><MapPin size={12} /> TATAP MUKA (OFFLINE)</> : <><Video size={12} /> ONLINE ({ses.meetingProvider})</>}
                  </span>
                  <span className="pill pill-gold">{ses.gradeId}</span>
                  <span className="pill pill-coral">{ses.bookedCount}/{ses.maxQuota} terisi</span>
                </div>
                <button className="btn btn-danger" onClick={() => deleteDoc(doc(db, 'classSessions', ses.id))}>
                  <Trash2 size={14} />
                </button>
              </div>
              <div style={{ fontWeight: 700, marginTop: 6 }}>{ses.title}</div>
              <div className="muted">
                Guru: {ses.teacherName} • {new Date(ses.startEpochMs).toLocaleString('id-ID')} • {formatIdr(ses.priceIdr)}
              </div>
              {isOffline ? (
                <div className="muted" style={{ marginTop: 4 }}>
                  Lokasi: <strong>{ses.locationName || 'Cabang iCourse'}</strong> — {ses.locationAddress}
                </div>
              ) : (
                <div className="muted" style={{ marginTop: 4, wordBreak: 'break-all' }}>
                  Link: {ses.meetingUrl}
                </div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
};
