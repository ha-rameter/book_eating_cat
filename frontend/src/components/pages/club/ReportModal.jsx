import { useEffect, useRef, useState } from 'react';

const REASONS = [
  { value: 'SPAM', label: '스팸, 홍보' },
  { value: 'ABUSE', label: '욕설, 비하' },
  { value: 'OBSCENE', label: '음란하거나 불쾌한 내용' },
  { value: 'PRIVACY', label: '개인정보 노출' },
  { value: 'ETC', label: '기타' },
];

function ReportModal({ open, onSubmit, onCancel }) {
  const [reason, setReason] = useState('');
  const [detail, setDetail] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const dialogRef = useRef(null);

  useEffect(() => {
    if (!open) return undefined;
    setReason('');
    setDetail('');
    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    dialogRef.current?.querySelector('input')?.focus();
    function handleKeyDown(event) {
      if (event.key === 'Escape') onCancel();
    }
    document.addEventListener('keydown', handleKeyDown);
    return () => {
      document.removeEventListener('keydown', handleKeyDown);
      document.body.style.overflow = previousOverflow;
    };
  }, [open, onCancel]);

  if (!open) return null;

  async function handleSubmit(event) {
    event.preventDefault();
    if (!reason || submitting) return;
    setSubmitting(true);
    try {
      await onSubmit(reason, reason === 'ETC' ? detail.trim() : '');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="confirm-modal-root">
      <button className="confirm-modal-backdrop" type="button" aria-label="닫기" onClick={onCancel} tabIndex={-1} />
      <form className="confirm-modal report-modal" ref={dialogRef} role="dialog" aria-modal="true"
        aria-labelledby="report-modal-title" onSubmit={handleSubmit}>
        <h2 id="report-modal-title">이 이야기를 신고할까요?</h2>
        <p>신고는 관리자에게만 전달되고, 신고한 사람은 공개되지 않아요.</p>
        <fieldset className="report-reasons">
          <legend>신고 사유</legend>
          {REASONS.map((item) => (
            <label key={item.value} className="report-reason">
              <input type="radio" name="reason" value={item.value} checked={reason === item.value}
                onChange={() => setReason(item.value)} />
              {item.label}
            </label>
          ))}
        </fieldset>
        {reason === 'ETC' && (
          <textarea className="input report-detail" rows={3} maxLength={300} value={detail}
            onChange={(event) => setDetail(event.target.value)} placeholder="기타 사유 (300자 이내)" />
        )}
        <div className="confirm-modal-actions">
          <button type="button" className="btn" onClick={onCancel}>취소</button>
          <button type="submit" className="btn btn-danger-fill" disabled={!reason || submitting}>
            {submitting ? '보내는 중...' : '신고하기'}
          </button>
        </div>
      </form>
    </div>
  );
}

export default ReportModal;
