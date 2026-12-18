import { useEffect, useState } from 'react';
import { createBookReview, deleteBookReview, getBookReviews, updateBookReview } from '../../../api.js';
import ConfirmModal from '../../common/ConfirmModal';
import { CommentsSkeleton } from '../../common/Skeleton';
import './BookReviews.css';

const MAX_LENGTH = 500;

function reviewErrorMessage(error) {
  if (error instanceof TypeError) return '서버에 연결할 수 없습니다. 잠시 후 다시 시도해 주세요.';
  return error.message;
}

// 작성과 수정에 같은 입력란을 사용한다. 저장에 실패하면 입력한 내용을 유지한다.
function ReviewForm({ initialContent = '', onSave, onCancel, onLogin, busy }) {
  const [content, setContent] = useState(initialContent);

  async function handleSubmit(event) {
    event.preventDefault();
    if (onLogin) {
      onLogin();
      return;
    }
    if (busy || !content.trim()) return;
    if (await onSave(content.trim())) setContent('');
  }

  return (
    <form onSubmit={handleSubmit}>
      <textarea
        aria-label={onCancel ? '리뷰 수정 내용' : '새 리뷰 내용'}
        placeholder={onLogin ? '로그인하면 리뷰를 남길 수 있어요.' : '이 책을 읽고 느낀 점을 남겨 주세요.'}
        value={content}
        onChange={event => setContent(event.target.value)}
        maxLength={MAX_LENGTH}
        rows={3}
        disabled={busy || Boolean(onLogin)}
      />
      <div className="book-review-actions">
        <small>{content.length} / {MAX_LENGTH}자</small>
        {onCancel && <button type="button" className="btn" onClick={onCancel} disabled={busy}>취소</button>}
        <button type="submit" className="btn btn-primary" disabled={busy || (!onLogin && !content.trim())}>
          {onLogin ? '로그인하고 리뷰 남기기' : onCancel ? '수정 저장' : '리뷰 남기기'}
        </button>
      </div>
    </form>
  );
}

export default function BookReviews({ bookId, user, onLogin }) {
  const [reviews, setReviews] = useState(null);
  const [editingId, setEditingId] = useState(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [retry, setRetry] = useState(0);
  const [deleteId, setDeleteId] = useState(null);

  useEffect(() => {
    let active = true;
    setError('');
    getBookReviews(bookId)
      .then(list => { if (active) setReviews(list); })
      .catch(err => { if (active) setError(reviewErrorMessage(err)); });
    return () => { active = false; };
  }, [bookId, retry]);

  async function saveReview(content, reviewId) {
    setError('');
    setBusy(true);
    try {
      if (reviewId == null) {
        const created = await createBookReview(bookId, content);
        setReviews(list => [created, ...list]);
      } else {
        const updated = await updateBookReview(reviewId, content);
        setReviews(list => list.map(review => review.id === reviewId ? updated : review));
        setEditingId(null);
      }
      return true;
    } catch (err) {
      setError(reviewErrorMessage(err));
      return false;
    } finally {
      setBusy(false);
    }
  }

  async function removeReview(reviewId) {
    setDeleteId(null);
    setError('');
    setBusy(true);
    try {
      await deleteBookReview(reviewId);
      setReviews(list => list.filter(review => review.id !== reviewId));
    } catch (err) {
      setError(reviewErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="book-reviews" aria-labelledby="book-reviews-title">
      <h2 id="book-reviews-title" aria-live="polite">리뷰 {reviews && <small>{reviews.length}</small>}</h2>
      {error && <p role="alert">{error}</p>}
      {reviews === null ? (
        error
          ? <button type="button" className="btn" onClick={() => setRetry(retry + 1)}>다시 불러오기</button>
          : <CommentsSkeleton />
      ) : (
        <>
          <ReviewForm busy={busy} onSave={saveReview} onLogin={user ? undefined : onLogin} />
          {reviews.length === 0 && <p>아직 등록된 리뷰가 없습니다.</p>}
          <ul>
            {reviews.map(review => (
              <li key={review.id}>
                <header>
                  <strong>{review.memberName}</strong>
                  <time dateTime={review.createdAt}>{new Date(review.createdAt).toLocaleString('ko-KR')}</time>
                </header>
                {editingId === review.id ? (
                  <ReviewForm
                    initialContent={review.content}
                    busy={busy}
                    onSave={content => saveReview(content, review.id)}
                    onCancel={() => setEditingId(null)}
                  />
                ) : (
                  <>
                    <p className="book-review-content">{review.content}</p>
                    {user && user.id === review.memberId && (
                      <div className="book-review-actions">
                        <button type="button" className="btn" onClick={() => setEditingId(review.id)} disabled={busy}>수정</button>
                        <button type="button" className="btn btn-danger" onClick={() => setDeleteId(review.id)} disabled={busy}>삭제</button>
                      </div>
                    )}
                  </>
                )}
              </li>
            ))}
          </ul>
        </>
      )}
      <ConfirmModal
        open={deleteId !== null}
        title="이 리뷰를 삭제할까요?"
        message="삭제하면 되돌릴 수 없어요."
        confirmText="삭제"
        danger
        onConfirm={() => removeReview(deleteId)}
        onCancel={() => setDeleteId(null)}
      />
    </section>
  );
}
