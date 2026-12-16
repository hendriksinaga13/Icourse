import React, { useEffect, useState } from 'react';
import {
  collection,
  deleteDoc,
  doc,
  increment,
  onSnapshot,
  serverTimestamp,
  setDoc,
  updateDoc,
  type Firestore
} from 'firebase/firestore';
import { CalendarClock, MessageSquare, Pin, Send, Trash2 } from 'lucide-react';
import type {
  AssignmentDoc,
  CommunityAuthorRole,
  CommunityCategory,
  CommunityCommentDoc,
  CommunityPostDoc
} from '../types';

interface CommunityAndTasksPanelProps {
  db: Firestore;
  currentUid: string;
  currentName: string;
  currentRole: CommunityAuthorRole;
  onNotify: (type: 'success' | 'error' | 'info', text: string) => void;
}

export const CommunityAndTasksPanel: React.FC<CommunityAndTasksPanelProps> = ({
  db,
  currentUid,
  currentName,
  currentRole,
  onNotify
}) => {
  const [posts, setPosts] = useState<CommunityPostDoc[]>([]);
  const [assignments, setAssignments] = useState<AssignmentDoc[]>([]);
  const [expandedPostId, setExpandedPostId] = useState<string | null>(null);
  const [comments, setComments] = useState<CommunityCommentDoc[]>([]);
  const [commentDraft, setCommentDraft] = useState('');
  const [busy, setBusy] = useState(false);

  // Community Post Form
  const [category, setCategory] = useState<CommunityCategory>('PENGUMUMAN');
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [pinned, setPinned] = useState(false);

  // Assignment Form
  const [taskTitle, setTaskTitle] = useState('');
  const [taskDesc, setTaskDesc] = useState('');
  const [taskGradeId, setTaskGradeId] = useState('SD_4');
  const [taskSubjectId, setTaskSubjectId] = useState('SD_MTK');
  const [taskDueDate, setTaskDueDate] = useState('');

  useEffect(() => {
    const u1 = onSnapshot(collection(db, 'communityPosts'), (snap) => {
      const list = snap.docs
        .map((d) => ({ id: d.id, ...(d.data() as Omit<CommunityPostDoc, 'id'>) }))
        .sort((a, b) => {
          if (a.pinned !== b.pinned) return a.pinned ? -1 : 1;
          return (b.createdAt?.seconds ?? 0) - (a.createdAt?.seconds ?? 0);
        });
      setPosts(list);
    });
    const u2 = onSnapshot(collection(db, 'assignments'), (snap) => {
      const list = snap.docs
        .map((d) => ({ id: d.id, ...(d.data() as Omit<AssignmentDoc, 'id'>) }))
        .sort((a, b) => a.dueEpochMs - b.dueEpochMs);
      setAssignments(list);
    });
    return () => {
      u1();
      u2();
    };
  }, [db]);

  useEffect(() => {
    if (!expandedPostId) {
      setComments([]);
      return;
    }
    const unsub = onSnapshot(
      collection(db, 'communityPosts', expandedPostId, 'comments'),
      (snap) => {
        const list = snap.docs
          .map((d) => ({ id: d.id, ...(d.data() as Omit<CommunityCommentDoc, 'id'>) }))
          .sort((a, b) => (a.createdAt?.seconds ?? 0) - (b.createdAt?.seconds ?? 0));
        setComments(list);
      }
    );
    return () => unsub();
  }, [db, expandedPostId]);

  const handlePublishPost = async (e: React.FormEvent) => {
    e.preventDefault();
    setBusy(true);
    try {
      const id = `post_${Date.now().toString(36)}`;
      await setDoc(doc(db, 'communityPosts', id), {
        authorId: currentUid,
        authorName: currentName.trim() || (currentRole === 'ADMIN' ? 'Admin iCourse' : 'Guru iCourse'),
        authorRole: currentRole,
        category,
        title: title.trim(),
        content: content.trim(),
        pinned: currentRole === 'ADMIN' ? pinned : false,
        likesCount: 0,
        commentsCount: 0,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
      setTitle('');
      setContent('');
      setPinned(false);
      onNotify('success', 'Postingan komunitas berhasil diterbitkan ke aplikasi Android!');
    } catch (err) {
      onNotify('error', `Gagal menerbitkan postingan: ${(err as Error).message}`);
    } finally {
      setBusy(false);
    }
  };

  const handleSendComment = async (postId: string) => {
    if (commentDraft.trim().length < 2) return;
    setBusy(true);
    try {
      const cmtId = `cmt_${Date.now().toString(36)}`;
      await setDoc(doc(db, 'communityPosts', postId, 'comments', cmtId), {
        postId,
        authorId: currentUid,
        authorName: currentName.trim() || (currentRole === 'ADMIN' ? 'Admin iCourse' : 'Guru iCourse'),
        authorRole: currentRole,
        body: commentDraft.trim(),
        createdAt: serverTimestamp()
      });
      await updateDoc(doc(db, 'communityPosts', postId), {
        commentsCount: increment(1),
        updatedAt: serverTimestamp()
      });
      setCommentDraft('');
    } catch (err) {
      onNotify('error', `Gagal mengirim komentar: ${(err as Error).message}`);
    } finally {
      setBusy(false);
    }
  };

  const handleCreateAssignment = async (e: React.FormEvent) => {
    e.preventDefault();
    const dueMs = taskDueDate ? new Date(taskDueDate).getTime() : Date.now() + 5 * 24 * 3600 * 1000;
    setBusy(true);
    try {
      const id = `task_${Date.now().toString(36)}`;
      await setDoc(doc(db, 'assignments', id), {
        title: taskTitle.trim(),
        description: taskDesc.trim(),
        gradeId: taskGradeId,
        subjectId: taskSubjectId,
        teacherId: currentUid,
        teacherName: currentName.trim() || 'Guru iCourse',
        dueEpochMs: dueMs,
        active: true,
        createdAt: serverTimestamp()
      });
      setTaskTitle('');
      setTaskDesc('');
      onNotify('success', 'Tugas baru diterbitkan dan pengingat otomatis dikirim ke Android!');
    } catch (err) {
      onNotify('error', `Gagal membuat tugas: ${(err as Error).message}`);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="grid-2">
      {/* Community Column */}
      <div>
        <form className="card" onSubmit={handlePublishPost}>
          <h3>
            <MessageSquare size={16} /> Terbitkan Pengumuman / Forum Komunitas
          </h3>
          <div className="field">
            <label>Kategori</label>
            <select value={category} onChange={(e) => setCategory(e.target.value as CommunityCategory)}>
              <option value="PENGUMUMAN">Pengumuman Resmi iCourse</option>
              <option value="INFO_OFFLINE">Info Kelas Tatap Muka (Offline)</option>
              <option value="DISKUSI">Forum Diskusi Orang Tua</option>
            </select>
          </div>
          <div className="field">
            <label>Judul</label>
            <input
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="Contoh: Jadwal Tryout & Kelas Tatap Muka Pekan Ini"
              minLength={3}
              required
            />
          </div>
          <div className="field">
            <label>Isi Pengumuman / Diskusi</label>
            <textarea
              rows={3}
              value={content}
              onChange={(e) => setContent(e.target.value)}
              placeholder="Tulis informasi jelas untuk Orang Tua..."
              minLength={5}
              required
            />
          </div>
          {currentRole === 'ADMIN' && (
            <label className="row-gap" style={{ marginBottom: 12 }}>
              <input type="checkbox" checked={pinned} onChange={(e) => setPinned(e.target.checked)} />
              Sematkan di paling atas (Pin)
            </label>
          )}
          <button className="btn btn-primary" type="submit" disabled={busy}>
            Terbitkan ke Komunitas
          </button>
        </form>

        <div className="card">
          <h3>Feed Komunitas & Moderasi ({posts.length})</h3>
          {posts.length === 0 && <p className="muted">Belum ada postingan di Komunitas iCourse.</p>}
          {posts.map((post) => {
            const canDelete = currentRole === 'ADMIN' || post.authorId === currentUid;
            return (
              <div key={post.id} style={{ padding: '12px 0', borderBottom: '1px solid var(--border)' }}>
                <div className="row-between">
                  <div className="row-gap">
                    <span className={`pill ${post.category === 'PENGUMUMAN' ? 'pill-gold' : post.category === 'INFO_OFFLINE' ? 'pill-green' : 'pill-blue'}`}>
                      {post.category}
                    </span>
                    <span className="pill pill-blue">{post.authorRole}</span>
                    {post.pinned && <span className="pill pill-coral"><Pin size={12} /> Pin</span>}
                  </div>
                  <div className="row-gap">
                    {currentRole === 'ADMIN' && (
                      <button
                        className="btn btn-outline"
                        onClick={() => updateDoc(doc(db, 'communityPosts', post.id), { pinned: !post.pinned, updatedAt: serverTimestamp() })}
                      >
                        {post.pinned ? 'Lepas Pin' : 'Pin'}
                      </button>
                    )}
                    {canDelete && (
                      <button className="btn btn-danger" onClick={() => deleteDoc(doc(db, 'communityPosts', post.id))}>
                        <Trash2 size={14} />
                      </button>
                    )}
                  </div>
                </div>
                <div style={{ fontWeight: 700, marginTop: 6 }}>{post.title}</div>
                <div className="muted">Oleh: {post.authorName} • Apresiasi {post.likesCount} • Komentar {post.commentsCount}</div>
                <p style={{ margin: '6px 0' }}>{post.content}</p>
                <button
                  className="btn btn-outline"
                  onClick={() => setExpandedPostId(expandedPostId === post.id ? null : post.id)}
                >
                  {expandedPostId === post.id ? 'Tutup Komentar' : `Lihat / Balas Komentar (${post.commentsCount})`}
                </button>

                {expandedPostId === post.id && (
                  <div style={{ marginTop: 10, paddingLeft: 12, borderLeft: '3px solid var(--primary-soft)' }}>
                    {comments.map((c) => (
                      <div key={c.id} className="row-between" style={{ padding: '6px 0' }}>
                        <div>
                          <strong>{c.authorName}</strong> <span className="muted">({c.authorRole})</span>: {c.body}
                        </div>
                        {(currentRole === 'ADMIN' || c.authorId === currentUid) && (
                          <button
                            className="btn btn-danger"
                            onClick={() => deleteDoc(doc(db, 'communityPosts', post.id, 'comments', c.id))}
                          >
                            <Trash2 size={12} />
                          </button>
                        )}
                      </div>
                    ))}
                    <div className="row-gap" style={{ marginTop: 8 }}>
                      <input
                        style={{ flex: 1, padding: '8px 10px', borderRadius: 8, border: '1px solid var(--border)' }}
                        value={commentDraft}
                        onChange={(e) => setCommentDraft(e.target.value)}
                        placeholder="Tulis balasan resmi..."
                      />
                      <button className="btn btn-primary" disabled={busy} onClick={() => handleSendComment(post.id)}>
                        <Send size={14} /> Balas
                      </button>
                    </div>
                  </div>
                )}
              </div>
            );
          })}
        </div>
      </div>

      {/* Assignments & Reminders Column */}
      <div>
        <form className="card" onSubmit={handleCreateAssignment}>
          <h3>
            <CalendarClock size={16} /> Buat Tugas & Pengingat Notifikasi
          </h3>
          <p className="muted">
            Tugas yang dibuat akan muncul di Mode Siswa & Komunitas Android beserta pengingat lokal otomatis.
          </p>
          <div className="grid-2">
            <div className="field">
              <label>Kelas</label>
              <select value={taskGradeId} onChange={(e) => setTaskGradeId(e.target.value)}>
                <option value="SD_4">SD Kelas 4</option>
                <option value="SD_5">SD Kelas 5</option>
                <option value="SD_6">SD Kelas 6</option>
              </select>
            </div>
            <div className="field">
              <label>Mata Pelajaran</label>
              <select value={taskSubjectId} onChange={(e) => setTaskSubjectId(e.target.value)}>
                <option value="SD_MTK">Matematika</option>
                <option value="SD_IPA">IPA</option>
                <option value="SD_BIND">Bahasa Indonesia</option>
              </select>
            </div>
          </div>
          <div className="field">
            <label>Judul Tugas</label>
            <input
              value={taskTitle}
              onChange={(e) => setTaskTitle(e.target.value)}
              placeholder="Contoh: Kerjakan Tryout Matematika Pecahan"
              minLength={3}
              required
            />
          </div>
          <div className="field">
            <label>Tenggat Waktu (Deadline)</label>
            <input type="datetime-local" value={taskDueDate} onChange={(e) => setTaskDueDate(e.target.value)} required />
          </div>
          <div className="field">
            <label>Instruksi Singkat</label>
            <textarea
              rows={3}
              value={taskDesc}
              onChange={(e) => setTaskDesc(e.target.value)}
              placeholder="Jelaskan materi atau bab yang perlu dikerjakan..."
              minLength={5}
              required
            />
          </div>
          <button className="btn btn-primary" type="submit" disabled={busy}>
            Terbitkan Tugas & Pengingat
          </button>
        </form>

        <div className="card">
          <h3>Daftar Tugas Aktif ({assignments.length})</h3>
          {assignments.map((task) => {
            const canDelete = currentRole === 'ADMIN' || task.teacherId === currentUid;
            return (
              <div key={task.id} style={{ padding: '10px 0', borderBottom: '1px solid var(--border)' }}>
                <div className="row-between">
                  <div>
                    <span className="pill pill-blue">{task.gradeId}</span>{' '}
                    <strong>{task.title}</strong>
                  </div>
                  {canDelete && (
                    <button className="btn btn-danger" onClick={() => deleteDoc(doc(db, 'assignments', task.id))}>
                      <Trash2 size={14} />
                    </button>
                  )}
                </div>
                <div className="muted">
                  Guru: {task.teacherName} • Tenggat: {new Date(task.dueEpochMs).toLocaleString('id-ID')}
                </div>
                <p style={{ margin: '4px 0 0' }}>{task.description}</p>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
};
