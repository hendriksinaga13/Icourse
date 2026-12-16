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
import { ClipboardCheck, Plus, Trash2 } from 'lucide-react';
import type { TryoutExamDoc, TryoutQuestionDoc } from '../types';

interface TryoutBankPanelProps {
  db: Firestore;
  onNotify: (type: 'success' | 'error' | 'info', text: string) => void;
}

export const TryoutBankPanel: React.FC<TryoutBankPanelProps> = ({ db, onNotify }) => {
  const [exams, setExams] = useState<TryoutExamDoc[]>([]);
  const [questions, setQuestions] = useState<TryoutQuestionDoc[]>([]);
  const [busy, setBusy] = useState(false);

  // Exam Form
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [gradeId, setGradeId] = useState('SD_4');
  const [subjectId, setSubjectId] = useState('SD_MTK');
  const [durationMinutes, setDurationMinutes] = useState(20);
  const [passingScore, setPassingScore] = useState(75);

  // Question Form
  const [selectedExamId, setSelectedExamId] = useState('');
  const [qText, setQText] = useState('');
  const [opt0, setOpt0] = useState('');
  const [opt1, setOpt1] = useState('');
  const [opt2, setOpt2] = useState('');
  const [opt3, setOpt3] = useState('');
  const [correctIdx, setCorrectIdx] = useState(0);
  const [explanation, setExplanation] = useState('');

  useEffect(() => {
    const u1 = onSnapshot(collection(db, 'tryoutExams'), (snap) => {
      const list = snap.docs
        .map((d) => ({ id: d.id, ...(d.data() as Omit<TryoutExamDoc, 'id'>) }))
        .sort((a, b) => a.title.localeCompare(b.title));
      setExams(list);
    });
    const u2 = onSnapshot(collection(db, 'tryoutQuestions'), (snap) => {
      const list = snap.docs
        .map((d) => ({ id: d.id, ...(d.data() as Omit<TryoutQuestionDoc, 'id'>) }))
        .sort((a, b) => a.orderIndex - b.orderIndex);
      setQuestions(list);
    });
    return () => {
      u1();
      u2();
    };
  }, [db]);

  const handleCreateExam = async (e: React.FormEvent) => {
    e.preventDefault();
    setBusy(true);
    try {
      const id = `try_${Date.now().toString(36)}`;
      await setDoc(doc(db, 'tryoutExams', id), {
        title: title.trim(),
        description: description.trim(),
        gradeId,
        subjectId,
        durationMinutes: Number(durationMinutes),
        passingScore: Number(passingScore),
        published: true,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
      setSelectedExamId(id);
      setTitle('');
      setDescription('');
      onNotify('success', 'Paket Tryout Ujian Sekolah berhasil diterbitkan ke Android!');
    } catch (err) {
      onNotify('error', `Gagal membuat paket tryout: ${(err as Error).message}`);
    } finally {
      setBusy(false);
    }
  };

  const handleAddQuestion = async (e: React.FormEvent) => {
    e.preventDefault();
    const targetExam = selectedExamId || exams[0]?.id;
    if (!targetExam) {
      onNotify('error', 'Buat atau pilih paket Tryout terlebih dahulu.');
      return;
    }
    setBusy(true);
    try {
      const id = `tq_${Date.now().toString(36)}`;
      const nextOrder = questions.filter((q) => q.examId === targetExam).length + 1;
      await setDoc(doc(db, 'tryoutQuestions', id), {
        examId: targetExam,
        orderIndex: nextOrder,
        questionText: qText.trim(),
        options: [opt0.trim(), opt1.trim(), opt2.trim(), opt3.trim()],
        correctIndex: Number(correctIdx),
        explanationText: explanation.trim(),
        published: true
      });
      setQText('');
      setOpt0('');
      setOpt1('');
      setOpt2('');
      setOpt3('');
      setExplanation('');
      onNotify('success', 'Soal tryout berhasil ditambahkan ke Bank Soal!');
    } catch (err) {
      onNotify('error', `Gagal menambah soal tryout: ${(err as Error).message}`);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div>
      <div className="grid-2">
        <form className="card" onSubmit={handleCreateExam}>
          <h3><ClipboardCheck size={16} /> Buat Paket Tryout Ujian Sekolah</h3>
          <div className="field">
            <label>Judul Paket Tryout</label>
            <input
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="Contoh: Tryout UTS Matematika SD 5"
              minLength={3}
              required
            />
          </div>
          <div className="field">
            <label>Deskripsi Singkat</label>
            <input
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Materi yang diujikan beserta target latihan"
              minLength={5}
              required
            />
          </div>
          <div className="grid-2">
            <div className="field">
              <label>Kelas</label>
              <select value={gradeId} onChange={(e) => setGradeId(e.target.value)}>
                <option value="SD_4">SD Kelas 4</option>
                <option value="SD_5">SD Kelas 5</option>
                <option value="SD_6">SD Kelas 6</option>
              </select>
            </div>
            <div className="field">
              <label>Mata Pelajaran</label>
              <select value={subjectId} onChange={(e) => setSubjectId(e.target.value)}>
                <option value="SD_MTK">Matematika</option>
                <option value="SD_IPA">IPA</option>
                <option value="SD_BIND">Bahasa Indonesia</option>
              </select>
            </div>
          </div>
          <div className="grid-2">
            <div className="field">
              <label>Durasi (menit)</label>
              <input type="number" min={5} max={180} value={durationMinutes} onChange={(e) => setDurationMinutes(Number(e.target.value))} required />
            </div>
            <div className="field">
              <label>KKM Lulus (%)</label>
              <input type="number" min={0} max={100} value={passingScore} onChange={(e) => setPassingScore(Number(e.target.value))} required />
            </div>
          </div>
          <button className="btn btn-primary" type="submit" disabled={busy}>
            <Plus size={16} /> Terbitkan Paket Tryout
          </button>
        </form>

        <form className="card" onSubmit={handleAddQuestion}>
          <h3>Tambah Soal ke Bank Tryout</h3>
          <div className="field">
            <label>Pilih Paket Tryout</label>
            <select value={selectedExamId || exams[0]?.id || ''} onChange={(e) => setSelectedExamId(e.target.value)}>
              {exams.map((ex) => (
                <option key={ex.id} value={ex.id}>[{ex.gradeId}] {ex.title}</option>
              ))}
            </select>
          </div>
          <div className="field">
            <label>Pertanyaan</label>
            <textarea rows={2} value={qText} onChange={(e) => setQText(e.target.value)} minLength={5} required />
          </div>
          <div className="grid-2">
            <div className="field"><label>Opsi A</label><input value={opt0} onChange={(e) => setOpt0(e.target.value)} required /></div>
            <div className="field"><label>Opsi B</label><input value={opt1} onChange={(e) => setOpt1(e.target.value)} required /></div>
            <div className="field"><label>Opsi C</label><input value={opt2} onChange={(e) => setOpt2(e.target.value)} required /></div>
            <div className="field"><label>Opsi D</label><input value={opt3} onChange={(e) => setOpt3(e.target.value)} required /></div>
          </div>
          <div className="field">
            <label>Jawaban Benar</label>
            <select value={correctIdx} onChange={(e) => setCorrectIdx(Number(e.target.value))}>
              <option value={0}>Opsi A</option>
              <option value={1}>Opsi B</option>
              <option value={2}>Opsi C</option>
              <option value={3}>Opsi D</option>
            </select>
          </div>
          <div className="field">
            <label>Pembahasan</label>
            <textarea rows={2} value={explanation} onChange={(e) => setExplanation(e.target.value)} minLength={5} required />
          </div>
          <button className="btn btn-primary" type="submit" disabled={busy || exams.length === 0}>
            Simpan Soal Tryout
          </button>
        </form>
      </div>

      <div className="card">
        <h3>Daftar Paket Tryout ({exams.length})</h3>
        {exams.map((ex) => {
          const examQuestions = questions.filter((q) => q.examId === ex.id);
          return (
            <div key={ex.id} style={{ padding: '12px 0', borderBottom: '1px solid var(--border)' }}>
              <div className="row-between">
                <div>
                  <span className="pill pill-blue">{ex.gradeId}</span>{' '}
                  <span className="pill pill-coral">{ex.durationMinutes} mnt</span>{' '}
                  <span className="pill pill-green">KKM {ex.passingScore}%</span>
                  <div style={{ fontWeight: 700, marginTop: 4 }}>{ex.title}</div>
                  <div className="muted">{examQuestions.length} soal • {ex.description}</div>
                </div>
                <div className="row-gap">
                  <button
                    className="btn btn-outline"
                    onClick={() => updateDoc(doc(db, 'tryoutExams', ex.id), { published: !ex.published, updatedAt: serverTimestamp() })}
                  >
                    {ex.published ? 'Terbit' : 'Draft'}
                  </button>
                  <button className="btn btn-danger" onClick={() => deleteDoc(doc(db, 'tryoutExams', ex.id))}>
                    <Trash2 size={14} />
                  </button>
                </div>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
};
