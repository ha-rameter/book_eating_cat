import { useEffect, useState } from 'react';
import { deletePost, getPost, likePost } from '../../../api.js';
import StateBox from '../main/StateBox';
import ConfirmModal from '../../common/ConfirmModal';
import LikeButton from '../detail/LikeButton.jsx';
import ShareButton from '../../common/ShareButton';
import './Club.css';

// 이야기 상세 (POST-03, POST-06)
function PostDetail({ postId, user, onBack, onEdit, onDeleted, onError }) {
  const [post, setPost] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [deleteOpen, setDeleteOpen] = useState(false);
  const [commentsOpen, setCommentsOpen] = useState(false);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setCommentsOpen(false);
    getPost(postId)
      .then((data) => {
        if (!active) return;
        setPost(data);
        setError('');
      })
      .catch(() => active && setError('이야기를 불러오지 못했어요. 다시 골라 주세요.'))
      .finally(() => active && setLoading(false));
    return () => {
      active = false;
    };
  }, [postId]);

  useEffect(() => {
    if (post?.title) document.title = `${post.title} | 부글`;
  }, [post?.title]);

  const canManage = Boolean(user) && post && (user.role === 'ADMIN' || user.id === post.memberId);

  async function handleLike(nextLiked) {
    if (!user) {
      onError('로그인이 필요해요. 로그인한 뒤 좋아요를 누를 수 있어요.');
      return false;
    }
    try {
      const result = await likePost(post.id, nextLiked);
      setPost((current) => current?.id === result.postId
        ? { ...current, liked: result.liked, likeCount: result.likeCount }
        : current);
      return true;
    } catch (err) {
      onError(err.message);
      return false;
    }
  }

  function handleDelete() {
    setDeleteOpen(true);
  }

  async function confirmDelete() {
    setDeleteOpen(false);
    try {
      await deletePost(post.id);
      onDeleted();
    } catch (err) {
      onError(err.message);
    }
  }

  if (loading) return <StateBox type="loading" message="이야기를 불러오는 중이에요..." />;

  if (error || !post) {
    return (
      <StateBox type="error" message={error || '이야기를 찾을 수 없어요.'}>
        <button type="button" className="btn" onClick={onBack}>돌아가기</button>
      </StateBox>
    );
  }

  return (
    <article className="post-detail">
      <div className="detail-navigation">
        <span>북적북적 &gt; {post.boardName}</span>
        <button type="button" className="btn" onClick={onBack}>돌아가기</button>
      </div>

      <header className="post-detail-head">
        {post.notice && <span className="post-row-badge">알림말</span>}
        {post.category && <span className="post-row-category">{post.category}</span>}
        <h1>{post.title}</h1>
        <div className="post-row-meta">
          <span>{post.memberName}</span>
          <span>{new Date(post.createdAt).toLocaleString('ko-KR')}</span>
        </div>
      </header>

      {post.bookTitle && (
        <p className="post-book-link">
          이 이야기의 도서 <strong>{post.bookTitle}</strong>
        </p>
      )}

      <div className="post-detail-content">{post.content}</div>

      <div className="post-detail-actions">
        {canManage && (
          <>
            <button type="button" className="btn" onClick={() => onEdit(post)}>수정</button>
            <button type="button" className="btn btn-danger" onClick={handleDelete}>삭제</button>
          </>
        )}
      </div>

      <ConfirmModal
        open={deleteOpen}
        title="이 이야기를 지울까요?"
        message={`'${post.title}' 이야기를 지우면 다시 되돌릴 수 없어요.`}
        confirmText="삭제"
        danger
        onConfirm={confirmDelete}
        onCancel={() => setDeleteOpen(false)}
      />
      <div className="post-detail-engagement">
        <LikeButton key={post.id} liked={post.liked} likeCount={post.likeCount} onLike={handleLike} />
        <ShareButton />
        <div className="like-btn">
          <button
            type="button"
            className="btn detail-like-button post-comment-toggle"
            aria-expanded={commentsOpen}
            aria-controls="post-comments"
            onClick={() => setCommentsOpen((open) => !open)}
          >
            덧글 {post.commentCount ?? 0}
          </button>
        </div>
      </div>

      {commentsOpen && (
        <section id="post-comments" className="post-comments" aria-label="덧글 목록">
          {(post.comments?.length ?? 0) === 0 ? (
            <p className="post-comments-empty">아직 덧글이 달리지 않았어요.</p>
          ) : (
            <ul className="post-comments-list">
              {post.comments.map((comment) => (
                <li key={comment.id} className="post-comment">
                  <div className="post-comment-meta">
                    <strong>{comment.memberName}</strong>
                    {comment.createdAt && <time>{new Date(comment.createdAt).toLocaleString('ko-KR')}</time>}
                  </div>
                  <p>{comment.content}</p>
                </li>
              ))}
            </ul>
          )}
        </section>
      )}
    </article>
  );
}

export default PostDetail;
