import React from 'react';
import { Award, BarChart3 } from 'lucide-react';
import type {
  ChapterProgressAnalyticsDoc,
  ChildAnalyticsDoc,
  QuizAttemptAnalyticsDoc,
  TryoutAttemptAnalyticsDoc
} from '../types';

interface StudentAnalyticsSectionProps {
  childrenList: ChildAnalyticsDoc[];
  progressList: ChapterProgressAnalyticsDoc[];
  quizAttempts: QuizAttemptAnalyticsDoc[];
  tryoutAttempts: TryoutAttemptAnalyticsDoc[];
  analyticsError: string | null;
}

export const StudentAnalyticsSection: React.FC<StudentAnalyticsSectionProps> = ({
  childrenList,
  progressList,
  quizAttempts,
  tryoutAttempts,
  analyticsError
}) => {
  const rows = childrenList.map((child) => {
    const childProg = progressList.filter((p) => p.childId === child.id);
    const childQuizzes = quizAttempts.filter((q) => q.childId === child.id);
    const childTryouts = tryoutAttempts.filter((t) => t.childId === child.id);

    const completedChapters = childProg.filter((p) => p.videoCompleted && p.quizCompleted).length;
    const quizAvg =
      childQuizzes.length > 0
        ? Math.round(childQuizzes.reduce((acc, q) => acc + q.scorePercent, 0) / childQuizzes.length)
        : childProg.some((p) => p.quizCompleted)
          ? Math.round(
              childProg.filter((p) => p.quizCompleted).reduce((acc, p) => acc + p.bestQuizScore, 0) /
                Math.max(1, childProg.filter((p) => p.quizCompleted).length)
            )
          : 0;
    const tryoutAvg =
      childTryouts.length > 0
        ? Math.round(childTryouts.reduce((acc, t) => acc + t.scorePercent, 0) / childTryouts.length)
        : 0;
    const tryoutsPassed = childTryouts.filter((t) => t.passed).length;

    return {
      child,
      completedChapters,
      videosWatched: childProg.filter((p) => p.videoCompleted).length,
      quizAvg,
      tryoutAvg,
      tryoutsPassed,
      tryoutTotal: childTryouts.length
    };
  });

  return (
    <div className="card">
      <div className="row-between" style={{ marginBottom: 12 }}>
        <div>
          <h3 style={{ marginBottom: 4 }}>
            <BarChart3 size={18} /> Statistik Skor &amp; Progres Siswa Real-Time
          </h3>
          <p className="muted" style={{ margin: 0 }}>
            Memantau capaian belajar mandiri, skor rata-rata kuis, dan kelulusan tryout seluruh siswa aktif.
          </p>
        </div>
        <span className="pill pill-blue">
          <Award size={14} /> {childrenList.length} Profil Siswa
        </span>
      </div>

      {analyticsError && (
        <div className="alert alert-info" style={{ marginBottom: 12 }}>
          Catatan analitik: {analyticsError}
        </div>
      )}

      {rows.length === 0 ? (
        <p className="muted">Belum ada data profil siswa atau progres belajar yang masuk.</p>
      ) : (
        <div style={{ overflowX: 'auto' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 14 }}>
            <thead>
              <tr style={{ textAlign: 'left', borderBottom: '2px solid var(--border)', color: 'var(--muted)' }}>
                <th style={{ padding: '10px 8px' }}>Nama Siswa</th>
                <th style={{ padding: '10px 8px' }}>Kelas</th>
                <th style={{ padding: '10px 8px' }}>Bab Tuntas</th>
                <th style={{ padding: '10px 8px' }}>Skor Kuis</th>
                <th style={{ padding: '10px 8px' }}>Skor Tryout</th>
                <th style={{ padding: '10px 8px' }}>Bintang</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((r) => (
                <tr key={`${r.child.parentId}_${r.child.id}`} style={{ borderBottom: '1px solid var(--border)' }}>
                  <td style={{ padding: '10px 8px', fontWeight: 700 }}>{r.child.nickname}</td>
                  <td style={{ padding: '10px 8px' }}>
                    <span className="pill pill-blue">{r.child.gradeId}</span>
                  </td>
                  <td style={{ padding: '10px 8px' }}>
                    {r.completedChapters} bab ({r.videosWatched} video)
                  </td>
                  <td style={{ padding: '10px 8px' }}>
                    <span className={`pill ${r.quizAvg >= 75 ? 'pill-green' : 'pill-gold'}`}>
                      {r.quizAvg > 0 ? `${r.quizAvg}/100` : 'Belum ada'}
                    </span>
                  </td>
                  <td style={{ padding: '10px 8px' }}>
                    {r.tryoutTotal > 0 ? (
                      <span className={`pill ${r.tryoutAvg >= 75 ? 'pill-green' : 'pill-coral'}`}>
                        {r.tryoutAvg}/100 ({r.tryoutsPassed}/{r.tryoutTotal} lulus)
                      </span>
                    ) : (
                      <span className="muted">Belum ikut</span>
                    )}
                  </td>
                  <td style={{ padding: '10px 8px', fontWeight: 700 }}>⭐ {r.child.totalStars}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};
