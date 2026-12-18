import { useEffect, useState } from 'react';
import { deletePost, dismissReports, getReports, setPostHidden } from '../../../api.js';
import ConfirmModal from '../../common/ConfirmModal';
import { PostListSkeleton } from '../../common/Skeleton';

function ReportList({ onOpenPost, onNotice }) {
  const [reports, setReports] = useState(null);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);

  async function load() {
    try {
      setReports(await getReports());
      setError('');
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function run(postId, action, text) {
    setBusyId(postId);
    try {
      await action();
      onNotice({ type: 'success', text });
      await load();
    } catch (err) {
      onNotice({ type: 'error', text: err.message });
    } finally {
      setBusyId(null);
    }
  }

  function confirmDelete() {
    const target = deleteTarget;
    setDeleteTarget(null);
    run(target.postId, () => deletePost(target.postId), '신고된 이야기를 삭제했어요.');
  }

  if (error) return <p className="mypage-empty">{error}</p>;
  if (reports === null) return <PostListSkeleton count={3} label="신고 목록을 불러오는 중이에요" />;
  if (reports.length === 0) return <p className="mypage-empty">처리할 신고가 없어요.</p>;

  return (
    <>
    <ul className="mypage-list report-list">
      {reports.map((report) => (
        <li key={report.postId} className="report-card">
          <div className="report-card-head">
            <button type="button" className="report-card-title" onClick={() => onOpenPost(report.postId)}>
              {report.title}
            </button>
            {report.hidden && <span className="report-badge">가려짐</span>}
          </div>
          <p className="report-card-meta">
            <span>{report.boardName}</span>
            <span>{report.authorName}</span>
            <span>신고 {report.reportCount}건</span>
            <span>{new Date(report.lastReportedAt).toLocaleString('ko-KR')}</span>
          </p>
          <p className="report-card-reasons">
            {Object.entries(report.reasons).map(([label, count]) => `${label} ${count}`).join(', ')}
          </p>
          {report.details.length > 0 && (
            <ul className="report-card-details">
              {report.details.map((text, index) => <li key={index}>{text}</li>)}
            </ul>
          )}
          <div className="report-card-actions">
            {report.hidden ? (
              <button type="button" className="btn" disabled={busyId === report.postId}
                onClick={() => run(report.postId, () => setPostHidden(report.postId, false), '이야기를 다시 보이게 했어요.')}>
                다시 보이기
              </button>
            ) : (
              <button type="button" className="btn btn-danger-fill" disabled={busyId === report.postId}
                onClick={() => run(report.postId, () => setPostHidden(report.postId, true), '이야기를 가렸어요.')}>
                가리기
              </button>
            )}
            <button type="button" className="btn" disabled={busyId === report.postId}
              onClick={() => run(report.postId, () => dismissReports(report.postId), '문제없음으로 정리했어요.')}>
              문제없음
            </button>
            <button type="button" className="btn btn-danger" disabled={busyId === report.postId}
              onClick={() => setDeleteTarget(report)}>
              삭제
            </button>
          </div>
        </li>
      ))}
    </ul>
      <ConfirmModal
        open={deleteTarget !== null}
        title="신고된 이야기를 삭제할까요?"
        message={deleteTarget ? `'${deleteTarget.title}' 이야기와 신고 기록이 모두 지워지고 되돌릴 수 없어요.` : ''}
        confirmText="삭제"
        danger
        onConfirm={confirmDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </>
  );
}

export default ReportList;
