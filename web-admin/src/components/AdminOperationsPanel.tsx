import React, { useEffect, useState } from 'react';
import { doc, serverTimestamp, setDoc, updateDoc, type Firestore } from 'firebase/firestore';
import { PhoneCall, Tag } from 'lucide-react';
import {
  formatIdr,
  type RefundRequestDoc,
  type SafetyReportDoc,
  type SupportContactsDoc,
  type VoucherDoc
} from '../types';

interface AdminOperationsPanelProps {
  db: Firestore;
  supportContacts: SupportContactsDoc | null;
  vouchers: VoucherDoc[];
  refunds: RefundRequestDoc[];
  reports: SafetyReportDoc[];
  busy: boolean;
  setBusy: (val: boolean) => void;
  onNotify: (type: 'success' | 'error' | 'info', text: string) => void;
}

export const AdminOperationsPanel: React.FC<AdminOperationsPanelProps> = ({
  db,
  supportContacts,
  vouchers,
  refunds,
  reports,
  busy,
  setBusy,
  onNotify
}) => {
  // Support Contacts Form
  const [waNumber, setWaNumber] = useState('6281122009900');
  const [waDisplay, setWaDisplay] = useState('+62 811-2200-9900');
  const [csEmail, setCsEmail] = useState('bantuan@ikacourse.id');
  const [opHours, setOpHours] = useState('Senin–Minggu, 07.00–21.00 WIB');

  // Voucher Form
  const [vCode, setVCode] = useState('');
  const [vType, setVType] = useState<'PERCENT' | 'FIXED'>('PERCENT');
  const [vVal, setVVal] = useState(20);
  const [vMin, setVMin] = useState(50000);
  const [vQuota, setVQuota] = useState(100);

  useEffect(() => {
    if (supportContacts) {
      setWaNumber(supportContacts.complaintWhatsappNumber || '6281122009900');
      setWaDisplay(supportContacts.complaintWhatsappDisplay || '+62 811-2200-9900');
      setCsEmail(supportContacts.complaintEmail || 'bantuan@ikacourse.id');
      setOpHours(supportContacts.operatingHours || 'Senin–Minggu, 07.00–21.00 WIB');
    }
  }, [supportContacts]);

  const handleSaveSupportContacts = async (e: React.FormEvent) => {
    e.preventDefault();
    const cleanedDigits = waNumber.replace(/\D/g, '');
    const normalizedWa = cleanedDigits.startsWith('0')
      ? `62${cleanedDigits.slice(1)}`
      : cleanedDigits;

    if (normalizedWa.length < 8) {
      onNotify('error', 'Nomor WhatsApp Pengaduan minimal 8 digit angka (contoh: 6281122009900 atau 081122009900).');
      return;
    }

    setBusy(true);
    try {
      await setDoc(doc(db, 'appSettings', 'supportContacts'), {
        complaintWhatsappNumber: normalizedWa,
        complaintWhatsappDisplay: waDisplay.trim() || normalizedWa,
        complaintEmail: csEmail.trim(),
        operatingHours: opHours.trim(),
        updatedAt: serverTimestamp()
      });
      onNotify('success', 'Nomor Pengaduan & Kontak CS Resmi diperbarui dan langsung tampil di aplikasi Android!');
    } catch (err) {
      onNotify('error', `Gagal menyimpan kontak pengaduan: ${(err as Error).message}`);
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
      onNotify('success', `Voucher promo ${code} aktif di aplikasi Android!`);
    } catch (err) {
      onNotify('error', `Gagal membuat voucher: ${(err as Error).message}`);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="grid-2">
      <div>
        <form className="card" onSubmit={handleSaveSupportContacts}>
          <h3>
            <PhoneCall size={16} /> Nomor Pengaduan &amp; Layanan Orang Tua (Sync Android)
          </h3>
          <p className="muted">
            Nomor WhatsApp dan Email pengaduan resmi yang diisi di sini langsung muncul pada tab{' '}
            <strong>Keamanan &amp; Bantuan</strong> di aplikasi Android.
          </p>
          <div className="field">
            <label>Nomor WhatsApp Pengaduan (Angka, awali 62 atau 08)</label>
            <input
              value={waNumber}
              onChange={(e) => setWaNumber(e.target.value)}
              placeholder="6281122009900"
              minLength={8}
              maxLength={25}
              required
            />
          </div>
          <div className="field">
            <label>Tampilan Nomor di Android</label>
            <input
              value={waDisplay}
              onChange={(e) => setWaDisplay(e.target.value)}
              placeholder="+62 811-2200-9900"
              minLength={8}
              maxLength={40}
              required
            />
          </div>
          <div className="field">
            <label>Email Pengaduan Resmi</label>
            <input
              type="email"
              value={csEmail}
              onChange={(e) => setCsEmail(e.target.value)}
              placeholder="bantuan@ikacourse.id"
              required
            />
          </div>
          <div className="field">
            <label>Jam Operasional CS</label>
            <input
              value={opHours}
              onChange={(e) => setOpHours(e.target.value)}
              placeholder="Senin–Minggu, 07.00–21.00 WIB"
              minLength={3}
              required
            />
          </div>
          <button className="btn btn-primary" type="submit" disabled={busy}>
            Simpan &amp; Terapkan ke Android
          </button>
        </form>

        <div className="card">
          <h3>
            <Tag size={16} /> Voucher Promo
          </h3>
          <form onSubmit={handleCreateVoucher} style={{ marginBottom: 16 }}>
            <div className="grid-2">
              <div className="field">
                <label>Kode Voucher</label>
                <input
                  value={vCode}
                  onChange={(e) => setVCode(e.target.value.toUpperCase())}
                  placeholder="ICOURSE25"
                  required
                />
              </div>
              <div className="field">
                <label>Tipe</label>
                <select value={vType} onChange={(e) => setVType(e.target.value as 'PERCENT' | 'FIXED')}>
                  <option value="PERCENT">Persen (%)</option>
                  <option value="FIXED">Nominal (Rp)</option>
                </select>
              </div>
              <div className="field">
                <label>Nilai Diskon</label>
                <input type="number" min={1} value={vVal} onChange={(e) => setVVal(Number(e.target.value))} required />
              </div>
              <div className="field">
                <label>Kuota</label>
                <input type="number" min={1} value={vQuota} onChange={(e) => setVQuota(Number(e.target.value))} required />
              </div>
            </div>
            <div className="field">
              <label>Minimal Transaksi (IDR)</label>
              <input type="number" min={0} value={vMin} onChange={(e) => setVMin(Number(e.target.value))} />
            </div>
            <button className="btn btn-primary" type="submit" disabled={busy}>
              Buat Voucher
            </button>
          </form>

          {vouchers.map((v) => (
            <div key={v.id} className="row-between" style={{ padding: '8px 0', borderBottom: '1px solid var(--border)' }}>
              <div>
                <strong>{v.code}</strong> ({v.discountType === 'PERCENT' ? `${v.discountValue}%` : formatIdr(v.discountValue)})
                <div className="muted">
                  Terpakai: {v.usedCount}/{v.quota}
                </div>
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
      </div>

      <div>
        <div className="card">
          <h3>Permohonan Refund Orang Tua ({refunds.length})</h3>
          {refunds.length === 0 && <p className="muted">Belum ada permohonan refund.</p>}
          {refunds.map((r) => (
            <div key={r.id} style={{ padding: '10px 0', borderBottom: '1px solid var(--border)' }}>
              <div className="row-between">
                <strong>
                  {r.reasonType} • {formatIdr(r.refundAmountIdr)}
                </strong>
                <span className="pill pill-gold">{r.status}</span>
              </div>
              <p className="muted" style={{ margin: '4px 0 8px' }}>
                {r.reasonDetail}
              </p>
              <div className="row-gap">
                <button
                  className="btn btn-success"
                  onClick={() => updateDoc(doc(db, 'refundRequests', r.id), { status: 'DISETUJUI', updatedAt: serverTimestamp() })}
                >
                  Setujui
                </button>
                <button
                  className="btn btn-danger"
                  onClick={() => updateDoc(doc(db, 'refundRequests', r.id), { status: 'DITOLAK', updatedAt: serverTimestamp() })}
                >
                  Tolak
                </button>
              </div>
            </div>
          ))}
        </div>

        <div className="card">
          <h3>Laporan Keamanan &amp; Pengaduan ({reports.length})</h3>
          {reports.length === 0 && <p className="muted">Belum ada laporan masuk.</p>}
          {reports.map((rep) => (
            <div key={rep.id} style={{ padding: '10px 0', borderBottom: '1px solid var(--border)' }}>
              <div className="row-between">
                <span className={`pill ${rep.category === 'KEAMANAN_ANAK' ? 'pill-red' : 'pill-coral'}`}>
                  {rep.category}
                </span>
                <span className="pill pill-blue">{rep.status}</span>
              </div>
              <p style={{ margin: '6px 0' }}>{rep.description}</p>
              <div className="muted" style={{ marginBottom: 8 }}>
                Pelapor: {rep.reporterEmail}
              </div>
              <div className="row-gap">
                <button
                  className="btn btn-outline"
                  onClick={() => updateDoc(doc(db, 'safetyReports', rep.id), { status: 'DITINJAU', updatedAt: serverTimestamp() })}
                >
                  Tandai Ditinjau
                </button>
                <button
                  className="btn btn-success"
                  onClick={() => updateDoc(doc(db, 'safetyReports', rep.id), { status: 'SELESAI', updatedAt: serverTimestamp() })}
                >
                  Selesaikan
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
