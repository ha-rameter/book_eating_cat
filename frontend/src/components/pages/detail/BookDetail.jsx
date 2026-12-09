import { useEffect, useState } from 'react';
import { getBook, getSimilarBooks } from '../../../api.js';
import LikeButton from './LikeButton.jsx';
import StarRating from './StarRating.jsx';
import BookReviews from './BookReviews.jsx';
import ConfirmModal from '../../common/ConfirmModal';
import ShareButton from '../../common/ShareButton';
import BookShelf from '../main/BookShelf';
import { BookDetailSkeleton } from '../../common/Skeleton';
import './BookDetail.css';

const RATING_LABELS = ['', '아쉬웠어요', '그저 그랬어요', '괜찮았어요', '좋았어요', '인생 책이에요'];

// 도서 상세 화면 (API-07)
function BookDetail({ bookId, user, onLogin, onBack, onEdit, onDelete, onLike, onRate, onOpenWriter, onOpenBook }) {
  const [book, setBook] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedRating, setSelectedRating] = useState(null);
  const [rateSaving, setRateSaving] = useState(false); // KJG - 별점 저장 중
  const [showDeleteModal, setShowDeleteModal] = useState(false);
  const [similar, setSimilar] = useState([]);

  useEffect(() => {
    let active = true;

    async function loadBook() {
      setLoading(true);
      setError('');
      setBook(null);
      setSelectedRating(null);
      setShowDeleteModal(false);

      try {
        const data = await getBook(bookId);

        if (active) {
          setBook(data);
        }
      } catch (err) {
        console.error('도서 상세 불러오기 실패', err); // KJG - 개발자용은 콘솔로
        
        if (active) {
          setError('도서 정보를 불러오지 못했어요. 목록에서 다시 선택해 주세요.'); // 사용자에게 보여지는 에러
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    }

    if (bookId === null || bookId === undefined) {
      setBook(null);
      setError('도서 정보를 찾을 수 없어요. 목록에서 다시 선택해 주세요.'); // 수정
      setLoading(false);
    } else {
      loadBook();
    }

    return () => {
      active = false;
    };
  }, [bookId]);

  // 등록한 본인과 관리자만 수정, 삭제 가능
  const canManage = Boolean(user) && Boolean(book) && (user.role === 'ADMIN' || user.id === book.memberId);

  const formatDate = (value) => {
    if (!value) return '-';

    const date = new Date(value);
    return Number.isNaN(date.getTime())
      ? value
      : date.toLocaleString('ko-KR');
  };

  useEffect(() => {
    if (book?.title) document.title = `${book.title} | 부글`;
  }, [book?.title]);

  useEffect(() => {
    let active = true;
    setSimilar([]);
    getSimilarBooks(bookId, 4)
      .then((list) => active && setSimilar(list))
      .catch(() => active && setSimilar([]));
    return () => {
      active = false;
    };
  }, [bookId]);

  // LikeButton에서 전달한 좋아요 상태를 상위 App에 전달
  const handleLike = async (nextLiked) => {
    if (!book || !onLike) return;

    const updatedBook = await onLike(book, nextLiked);

    if (!updatedBook) {
      return false;
    }

    setBook(current => ({ ...current, liked: updatedBook.liked, likeCount: updatedBook.likeCount }));
    return true;
  };

  // 취소는 null을 보내고, 성공하면 서버가 돌려준 내 점수와 집계를 함께 반영한다.
  const handleRateSubmit = async (score) => {
    setRateSaving(true);
    try {
      const result = await onRate(book.id, score);
      if (result) {
        setBook(current => ({ ...current, ...result }));
        setSelectedRating(null);
      }
    } finally {
      setRateSaving(false);
    }
  };

  const handleDeleteConfirm = () => {
    setShowDeleteModal(false);
    onDelete?.(book.id);
  };

  if (loading) {
    return <BookDetailSkeleton />;
  }

  // KJG - 돌아가기버튼 추가
  if (error) {
  return (
    <div className="detail">
      <p>{error}</p>
      <button type="button" className="btn detail-outline" onClick={onBack}>
        목록으로 돌아가기
      </button>
    </div>
  );
}

  if (!book) {
    return <div className="detail">도서 정보가 없습니다.</div>;
  }

  const hasRating = book.myRating != null;
  const rating = selectedRating ?? book.myRating ?? 0;

  return (
    <div className="detail">
      <div className="detail-navigation">
        <span>
          도서 목록 &gt; <strong>{book.title}</strong>
        </span>

        <button
          type="button"
          className="btn detail-outline"
          onClick={onBack}
        >
          목록으로 돌아가기
        </button>
      </div>

      <div className="detail-layout">
        <div className="cover-column">
          <div className="detail-cover">
            {book.coverImageUrl ? (
              <img
                src={book.coverImageUrl}
                alt={`${book.title} 표지`}
              />
            ) : (
              <span>표지 없음</span>
            )}
          </div>

          {book.coverImageUrl && (
            <a
              className="btn detail-outline cover-download"
              href={book.coverImageUrl}
              download={`${book.title.replace(/[\\/:*?"<>|]/g, '_')} 표지.png`}
            >
              표지 다운로드
            </a>
          )}

          <p className="cover-description">
            표지는 등록이나 수정 화면에서 만들어요.
          </p>
        </div>

        <div className="detail-information">
          <h1>{book.title}</h1>
          <p className="book-author"><em>by</em> {book.author}</p>
          {book.memberId && (
            <p className="book-owner">
              꽂은 독자{' '}
              <button type="button" className="writer-link" onClick={() => onOpenWriter?.(book.memberId)}>
                {book.memberName}
              </button>
            </p>
          )}

          <div className="detail-meta">
            {book.category && <span className="detail-tag">{book.category}</span>}
            {book.genre && <span className="detail-tag">{book.genre}</span>}

            <StarRating
              value={book.review ?? 0}
              count={book.reviewCount ?? 0}
            />
          </div>

          <div className="date-row">
            <div>
              <span className="date-label">작성일</span>
              <strong>{formatDate(book.createdAt)}</strong>
            </div>

            <div>
              <span className="date-label">수정일</span>
              <strong>{formatDate(book.updatedAt)}</strong>
            </div>
          </div>

          <div className="detail-content">
            {book.contents || '등록된 내용이 없습니다.'}
          </div>

          <div className="rating-panel">
            <strong>이 책과의 산책은 어땠나요?</strong>

            <StarRating
              value={rating}
              onChange={setSelectedRating}
              disabled={rateSaving}
            />
            <div className="rating-row">
              <span className="rating-message">
                {rating === 0
                  ? '별을 눌러 마음을 남겨 주세요'
                  : `${rating === book.myRating ? '내 별점' : '선택한 별점'} ${rating}점, ${RATING_LABELS[rating]}`}
              </span>

              <div className="detail-actions">
                {hasRating && (
                  <button
                    type="button"
                    className="btn detail-outline"
                    onClick={() => handleRateSubmit(null)}
                    disabled={rateSaving}
                  >
                    별점 취소
                  </button>
                )}
                <button
                  type="button"
                  className="btn btn-primary"
                  onClick={() => handleRateSubmit(rating)}
                  disabled={rateSaving || rating === 0 || rating === book.myRating}
                >
                  {rateSaving ? '처리 중...' : hasRating ? '별점 바꾸기' : '별점 주기'}
                </button>
              </div>
            </div>
          </div>

          <div className="detail-actions">
            <LikeButton
              key={book.id}
              liked={book.liked}
              likeCount={book.likeCount ?? 0}
              onLike={handleLike}
            />

            <ShareButton />

            {canManage && (
              <>
                <button
                  type="button"
                  className="btn detail-outline"
                  onClick={() => onEdit?.(book.id, book)}
                >
                  수정
                </button>

                <button
                  type="button"
                  className="btn btn-danger"
                  onClick={() => setShowDeleteModal(true)}
                >
                  삭제
                </button>
              </>
            )}
          </div>
        </div>
      </div>

      <BookReviews key={book.id} bookId={book.id} user={user} onLogin={onLogin} />

      <BookShelf title="함께 좋아한 책" sub="이 책을 아낀 독자들이 함께 아낀 책이에요" books={similar} onSelect={onOpenBook} />

      <ConfirmModal
        open={showDeleteModal}
        title={`'${book.title}' 도서를 삭제할까요?`}
        message="삭제하면 되돌릴 수 없어요."
        confirmText="삭제"
        danger
        onConfirm={handleDeleteConfirm}
        onCancel={() => setShowDeleteModal(false)}
      />
    </div>
  );
}

export default BookDetail;
