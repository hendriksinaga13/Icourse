import React, { useEffect, useState } from 'react';
import { onAuthStateChanged, type User } from 'firebase/auth';
import { doc, getDoc } from 'firebase/firestore';
import { LogOut, ShieldCheck, UserCheck } from 'lucide-react';
import {
  auth,
  BOOTSTRAP_ADMIN_EMAIL,
  db,
  isFirebaseConfigured,
  logoutGoogle,
  signInWithGoogle
} from './firebase';
import { AdminDashboard } from './components/AdminDashboard';
import { TeacherDashboard } from './components/TeacherDashboard';
import type { TeacherProfileDoc } from './types';

type ResolvedRole = 'loading' | 'admin' | 'teacher' | 'unauthorized';

export default function App() {
  const [user, setUser] = useState<User | null>(null);
  const [authReady, setAuthReady] = useState(false);
  const [role, setRole] = useState<ResolvedRole>('loading');
  const [teacherProfile, setTeacherProfile] = useState<TeacherProfileDoc | null>(null);
  const [adminViewMode, setAdminViewMode] = useState<'admin' | 'teacher'>('admin');
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  useEffect(() => {
    if (!auth) {
      setAuthReady(true);
      return;
    }
    return onAuthStateChanged(auth, (nextUser) => {
      setUser(nextUser);
      setAuthReady(true);
    });
  }, []);

  useEffect(() => {
    if (!user || !db) {
      setRole('unauthorized');
      return;
    }

    let cancelled = false;
    async function resolveRole() {
      setRole('loading');
      try {
        const isBootstrap =
          user?.email?.toLowerCase() === BOOTSTRAP_ADMIN_EMAIL.toLowerCase() &&
          user.emailVerified;

        const adminSnap = await getDoc(doc(db!, 'admins', user!.uid)).catch(() => null);
        const teacherSnap = await getDoc(doc(db!, 'teachers', user!.uid)).catch(() => null);

        if (cancelled) return;

        if (teacherSnap && teacherSnap.exists()) {
          setTeacherProfile({
            id: teacherSnap.id,
            ...(teacherSnap.data() as Omit<TeacherProfileDoc, 'id'>)
          });
        } else {
          setTeacherProfile(null);
        }

        if (isBootstrap || (adminSnap && adminSnap.exists())) {
          setRole('admin');
        } else if (
          teacherSnap &&
          teacherSnap.exists() &&
          teacherSnap.data()?.verificationStatus === 'VERIFIED'
        ) {
          setRole('teacher');
        } else {
          setRole('unauthorized');
        }
      } catch (err) {
        if (!cancelled) {
          setErrorMsg((err as Error).message);
          setRole('unauthorized');
        }
      }
    }

    resolveRole();
    return () => {
      cancelled = true;
    };
  }, [user]);

  const handleLogin = async () => {
    setErrorMsg(null);
    try {
      await signInWithGoogle();
    } catch (err) {
      const code = (err as { code?: string })?.code || '';
      if (code === 'auth/unauthorized-domain') {
        const host = typeof window !== 'undefined' ? window.location.hostname : 'domain-anda';
        setErrorMsg(
          `Domain "${host}" belum diizinkan di Firebase Auth. Tambahkan "${host}" pada Firebase Console -> Authentication -> Settings -> Authorized domains.`
        );
      } else {
        setErrorMsg((err as Error).message);
      }
    }
  };

  const handleLogout = async () => {
    await logoutGoogle();
    setUser(null);
    setRole('unauthorized');
  };

  if (!isFirebaseConfigured) {
    return (
      <div className="auth-center">
        <div className="auth-card">
          <img
            src="./logo-horizontal.png"
            alt="iCourse Ika Course"
            style={{ height: 48, width: 'auto', margin: '0 auto 14px', display: 'block' }}
          />
          <h2>Konfigurasi Firebase Web Diperlukan</h2>
          <p className="muted">
            Salin <code>web-admin/.env.example</code> menjadi <code>web-admin/.env</code> lalu isi{' '}
            <code>VITE_FIREBASE_API_KEY</code> dan <code>VITE_FIREBASE_APP_ID</code> dari Firebase Console proyek{' '}
            <strong>gen-lang-client-0926446594</strong>.
          </p>
        </div>
      </div>
    );
  }

  if (!authReady) {
    return (
      <div className="auth-center">
        <div className="auth-card">
          <img
            src="./loading.gif"
            alt="Memuat iCourse"
            style={{ width: 64, height: 64, margin: '0 auto 12px', display: 'block' }}
          />
          <div style={{ fontWeight: 600 }}>Memuat sesi Portal iCourse...</div>
        </div>
      </div>
    );
  }

  if (!user) {
    return (
      <div className="auth-center">
        <div className="auth-card">
          <img
            src="./logo-horizontal.png"
            alt="iCourse Ika Course"
            style={{ height: 54, width: 'auto', margin: '0 auto 16px', display: 'block' }}
          />
          <p className="muted" style={{ marginBottom: 22 }}>
            Portal Web Resmi untuk <strong>Admin</strong> &amp; <strong>Guru Terverifikasi</strong>.
            <br />
            Orang Tua dan Siswa menggunakan aplikasi Android iCourse.
          </p>

          {errorMsg && <div className="alert alert-error">{errorMsg}</div>}

          <button className="btn btn-primary" style={{ width: '100%', padding: '14px 16px' }} onClick={handleLogin}>
            Masuk dengan Google (Gmail)
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="portal-shell">
      <header className="topbar">
        <div className="brand">
          <img
            src="./logo-horizontal.png"
            alt="iCourse Ika Course"
            style={{ height: 38, width: 'auto', display: 'block' }}
          />
          <div style={{ borderLeft: '1px solid var(--border)', paddingLeft: 12 }}>
            <p style={{ margin: 0, fontWeight: 600, color: 'var(--ink)' }}>Portal Web Admin &amp; Guru</p>
            <p style={{ margin: 0 }}>Terhubung ke Cloud Firestore • v1.3.0</p>
          </div>
        </div>

        <div className="topbar-actions">
          {role === 'admin' && (
            <div className="row-gap">
              <button
                className={`btn ${adminViewMode === 'admin' ? 'btn-primary' : 'btn-outline'}`}
                onClick={() => setAdminViewMode('admin')}
              >
                <ShieldCheck size={16} /> Panel Admin
              </button>
              <button
                className={`btn ${adminViewMode === 'teacher' ? 'btn-primary' : 'btn-outline'}`}
                onClick={() => setAdminViewMode('teacher')}
              >
                <UserCheck size={16} /> Panel Guru
              </button>
            </div>
          )}

          <span className="pill pill-blue">{user.email}</span>
          <button className="btn btn-danger" onClick={handleLogout}>
            <LogOut size={16} /> Keluar
          </button>
        </div>
      </header>

      <main className="container">
        {role === 'loading' && (
          <div className="card" style={{ display: 'flex', alignItems: 'center', gap: 14 }}>
            <img src="./loading.gif" alt="Memuat" style={{ width: 42, height: 42 }} />
            <span>Memeriksa hak akses Admin / Guru...</span>
          </div>
        )}

        {role === 'unauthorized' && (
          <div className="card" style={{ maxWidth: 620, margin: '40px auto', textAlign: 'center' }}>
            <h2>Akses Terbatas untuk Admin &amp; Guru Terverifikasi</h2>
            <p className="muted">
              Akun Google <strong>{user.email}</strong> belum terdaftar sebagai Admin atau Guru terverifikasi.
            </p>
            <div className="alert alert-info" style={{ textAlign: 'left' }}>
              <strong>Untuk Calon Guru:</strong> Berikan Firebase UID berikut kepada Admin iCourse agar akun Anda diverifikasi:<br />
              <code>{user.uid}</code>
            </div>
            <button className="btn btn-danger" onClick={handleLogout}>
              <LogOut size={16} /> Keluar &amp; Ganti Akun Gmail
            </button>
          </div>
        )}

        {role === 'admin' && db && adminViewMode === 'admin' && (
          <AdminDashboard
            db={db}
            adminUid={user.uid}
            adminName={user.displayName || 'Admin iCourse'}
          />
        )}

        {((role === 'teacher' && db) || (role === 'admin' && db && adminViewMode === 'teacher')) && (
          <TeacherDashboard
            db={db}
            teacherUid={user.uid}
            teacherProfile={teacherProfile}
            fallbackName={user.displayName || 'Pengajar iCourse'}
          />
        )}
      </main>
    </div>
  );
}
