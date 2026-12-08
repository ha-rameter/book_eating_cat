import { useEffect, useState } from 'react';
import { deletePost, getPost } from '../../../api.js';
import StateBox from '../main/StateBox';
import ConfirmModal from '../../common/ConfirmModal';
import './Club.css';

// 이야기 상세 (POST-03, POST-06)
function PostDetail({ postId, user, onBack, onEdit, onDeleted, onError }) {
  const [post, setPost] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [deleteOpen, setDeleteOpen] = useState(false);

  useEffect(() => {
    let active = true;
    setLoading(true);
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

  const canManage = Boolean(user) && post && (user.role === 'ADMIN' || user.id === post.memberId);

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
        <span className="post-row-meta">
          <span>♥ 마음 {post.likeCount}</span>
          <span>덧글 {post.commentCount}</span>
        </span>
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
    </article>
  );
}

export default PostDetail;
