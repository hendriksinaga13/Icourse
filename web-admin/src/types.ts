import type { Timestamp } from 'firebase/firestore';

export type LevelCode = 'TK' | 'SD' | 'SMP' | 'SMA';
export type VerificationStatus = 'PENDING' | 'VERIFIED' | 'REJECTED';
export type ClassTypeId = 'PRIVAT' | 'KELOMPOK_KECIL' | 'REGULER';
export type MeetingProvider = 'ZOOM' | 'GOOGLE_MEET';
export type SessionStatus = 'OPEN' | 'FULL' | 'COMPLETED' | 'CANCELLED';
export type BookingStatus = 'HELD' | 'CONFIRMED' | 'RESCHEDULED' | 'CANCELLED' | 'COMPLETED';
export type AttendanceStatus =
  | 'PENDING'
  | 'HADIR'
  | 'IZIN_SAKIT'
  | 'TIDAK_HADIR_SISWA'
  | 'GURU_BERHALANGAN';

export interface EducationLevelDoc {
  id: string;
  code: LevelCode;
  name: string;
  orderIndex: number;
  active: boolean;
}

export interface GradeDoc {
  id: string;
  levelId: LevelCode;
  name: string;
  gradeNumber: number;
  active: boolean;
}

export interface SubjectDoc {
  id: string;
  levelId: LevelCode;
  name: string;
  iconKey: string;
  colorHex: string;
  active: boolean;
}

export interface ChapterDoc {
  id: string;
  gradeId: string;
  subjectId: string;
  orderIndex: number;
  title: string;
  description: string;
  videoUrl: string;
  videoDurationSec: number;
  summaryContent: string;
  freePreview: boolean;
  published: boolean;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface QuizQuestionDoc {
  id: string;
  chapterId: string;
  orderIndex: number;
  questionText: string;
  options: [string, string, string, string];
  correctIndex: number;
  explanationText: string;
  published: boolean;
}

export interface TeacherProfileDoc {
  id: string;
  userId: string;
  email: string;
  displayName: string;
  verificationStatus: VerificationStatus;
  idCardVerified: boolean;
  backgroundCheckVerified: boolean;
  educationSummary: string;
  bio: string;
  specialtySubjects: string;
  hourlyRateIdr: number;
  ratingAvg: number;
  ratingCount: number;
  updatedAt?: Timestamp | null;
}

export interface ClassSessionDoc {
  id: string;
  classTypeId: ClassTypeId;
  gradeId: string;
  subjectId: string;
  teacherId: string;
  teacherName: string;
  title: string;
  startEpochMs: number;
  endEpochMs: number;
  maxQuota: number;
  bookedCount: number;
  priceIdr: number;
  meetingProvider: MeetingProvider;
  meetingUrl: string;
  status: SessionStatus;
  createdAt?: Timestamp | null;
}

export interface BookingDoc {
  id: string;
  sessionId: string;
  sessionTitle: string;
  parentId: string;
  childId: string;
  childNickname: string;
  teacherId: string;
  teacherName: string;
  startEpochMs: number;
  priceIdr: number;
  meetingProvider: MeetingProvider;
  meetingUrl: string;
  status: BookingStatus;
  holdExpiresAtMs?: number | null;
  recordingConsent: boolean;
  reminderH1Scheduled: boolean;
  reminder1hScheduled: boolean;
  attendanceStatus: AttendanceStatus;
  teacherNoteForParent?: string | null;
  parentRating?: number | null;
  parentReview?: string | null;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface VoucherDoc {
  id: string;
  code: string;
  discountType: 'PERCENT' | 'FIXED';
  discountValue: number;
  minTransactionIdr: number;
  quota: number;
  usedCount: number;
  active: boolean;
}

export interface RefundRequestDoc {
  id: string;
  invoiceId: string;
  parentId: string;
  reasonType: 'BATAL_H24' | 'GURU_TIDAK_HADIR' | 'SISWA_SAKIT' | 'LAINNYA';
  reasonDetail: string;
  refundAmountIdr: number;
  status: 'MENUNGGU' | 'DISETUJUI' | 'DITOLAK' | 'SELESAI';
  adminNote?: string | null;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface SafetyReportDoc {
  id: string;
  reporterUserId: string;
  reporterEmail: string;
  category: 'KEAMANAN_ANAK' | 'GURU' | 'MATERI' | 'PEMBAYARAN' | 'TEKNIS';
  description: string;
  status: 'BARU' | 'DITINJAU' | 'SELESAI';
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export function formatIdr(amount: number): string {
  return new Intl.NumberFormat('id-ID', {
    style: 'currency',
    currency: 'IDR',
    maximumFractionDigits: 0
  }).format(amount);
}
