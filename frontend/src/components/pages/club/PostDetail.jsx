import { useEffect, useState } from 'react';
import { createPostComment, deletePost, deletePostComment, getPost, getPostComments, likePost, reportPost, updatePostComment } from '../../../api.js';
import StateBox from '../main/StateBox';
import { CommentsSkeleton, PostDetailSkeleton } from '../../common/Skeleton';
import ConfirmModal from '../../common/ConfirmModal';
import LikeButton from '../detail/LikeButton.jsx';
import ReportModal from './ReportModal';
import PostImages from './PostImages';
import './Club.css';

function wrapCommentContent(content) {
  return content.replace(/\r\n?/g, '\n').split('\n').map((line) => {
    const characters = Array.from(line);
    const parts = [];
    for (let index = 0; index < characters.length; index += 120) {
      parts.push(characters.slice(index, index + 120).join(''));
    }
    return parts.join('\n');
  }).join('\n');
}

// 이야기 상세 (POST-03, POST-06)
function PostDetail({ postId, user, onBack, onEdit, onDeleted, onError, onNotice, onNeedLogin, onOpenWriter, onOpenBook }) {
  const [post, setPost] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [deleteOpen, setDeleteOpen] = useState(false);
  const [commentsOpen, setCommentsOpen] = useState(false);
  const [reportOpen, setReportOpen] = useState(false);
  const [comments, setComments] = useState(null);
  const [commentsLoading, setCommentsLoading] = useState(false);
  const [commentsError, setCommentsError] = useState('');
  const [commentsRetry, setCommentsRetry] = useState(0);
  const [commentDraft, setCommentDraft] = useState('');
  const [commentSaving, setCommentSaving] = useState(false);
  const [commentSubmitError, setCommentSubmitError] = useState('');
  const [editingCommentId, setEditingCommentId] = useState(null);
  const [editDraft, setEditDraft] = useState('');
  const [commentBusyId, setCommentBusyId] = useState(null);
  const [commentActionError, setCommentActionError] = useState('');
  const [deletingCommentId, setDeletingCommentId] = useState(null);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setCommentsOpen(false);
    setComments(null);
    setCommentDraft('');
    setEditingCommentId(null);
    setDeletingCommentId(null);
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
    if (!commentsOpen) return;
    let active = true;
    setCommentsLoading(true);
    setCommentsError('');
    getPostComments(postId)
      .then((list) => active && setComments(list))
      .catch((err) => active && setCommentsError(err.message))
      .finally(() => active && setCommentsLoading(false));
    return () => { active = false; };
  }, [postId, commentsOpen, commentsRetry]);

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

  function openReport() {
    if (!user) {
      onNeedLogin('로그인이 필요해요. 로그인한 뒤 신고할 수 있어요.');
      return;
    }
    setReportOpen(true);
  }

  async function submitReport(reason, detail) {
    try {
      await reportPost(post.id, reason, detail);
      setReportOpen(false);
      onNotice({ type: 'success', text: '신고를 접수했어요. 관리자가 확인할게요.' });
    } catch (err) {
      setReportOpen(false);
      onError(err.message);
    }
  }

  async function handleCommentSubmit(event) {
    event.preventDefault();
    const content = commentDraft.trim();
    if (!user || commentSaving || !content) return;
    setCommentSaving(true);
    setCommentSubmitError('');
    try {
      const created = await createPostComment(post.id, content);
      setComments((current) => [...(current ?? []), created]);
      setPost((current) => current?.id === created.postId
        ? { ...current, commentCount: (current.commentCount ?? 0) + 1 }
        : current);
      setCommentDraft('');
    } catch (err) {
      setCommentSubmitError(err.message);
    } finally {
      setCommentSaving(false);
    }
  }

  async function handleCommentUpdate(event) {
    event.preventDefault();
    const content = editDraft.trim();
    if (!content || commentBusyId !== null) return;
    const id = editingCommentId;
    setCommentBusyId(id);
    setCommentActionError('');
    try {
      const updated = await updatePostComment(id, content);
      setComments((current) => current.map((comment) => comment.id === id ? updated : comment));
      setEditingCommentId(null);
    } catch (err) {
      setCommentActionError(err.message);
    } finally {
      setCommentBusyId(null);
    }
  }

  async function handleCommentDelete() {
    const id = deletingCommentId;
    if (id === null || commentBusyId !== null) return;
    setCommentBusyId(id);
    setCommentActionError('');
    try {
      await deletePostComment(id);
      setComments((current) => current.filter((comment) => comment.id !== id));
      setPost((current) => ({ ...current, commentCount: Math.max(0, (current.commentCount ?? 0) - 1) }));
      if (editingCommentId === id) setEditingCommentId(null);
      setDeletingCommentId(null);
    } catch (err) {
      setCommentActionError(err.message);
      setDeletingCommentId(null);
    } finally {
      setCommentBusyId(null);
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

  if (loading) return <PostDetailSkeleton />;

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
        {post.hidden && <p className="post-hidden-banner">신고가 접수되어 가려진 이야기예요. 관리자에게만 보여요.</p>}
        <div className="post-row-meta">
          <span>
            {post.memberId
              ? <button type="button" className="writer-link" onClick={() => onOpenWriter(post.memberId)}>{post.memberName}</button>
              : post.memberName}
          </span>
          <span>{new Date(post.createdAt).toLocaleString('ko-KR')}</span>
        </div>
      </header>

      {post.bookTitle && (
        <button type="button" className="post-book-link" onClick={() => onOpenBook(post.bookId)}>
          이 이야기의 도서 <strong>{post.bookTitle}</strong>
        </button>
      )}

      <PostImages images={post.images} />

      <div className="post-detail-content">{post.content}</div>

      <div className="post-detail-actions">
        {!(user && user.id === post.memberId) && (
          <button type="button" className="btn post-report-button" onClick={openReport}>신고</button>
        )}
        {canManage && (
          <>
            <button type="button" className="btn" onClick={() => onEdit(post)}>수정</button>
            <button type="button" className="btn btn-danger" onClick={handleDelete}>삭제</button>
          </>
        )}
      </div>

      <ReportModal open={reportOpen} onSubmit={submitReport} onCancel={() => setReportOpen(false)} />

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
          {commentsLoading && <CommentsSkeleton />}
          {!commentsLoading && commentsError && (
            <div className="post-comments-empty" role="alert">
              <p>{commentsError}</p>
              <button type="button" className="btn" onClick={() => setCommentsRetry((count) => count + 1)}>다시 불러오기</button>
            </div>
          )}
          {!commentsLoading && !commentsError && comments?.length === 0 && (
            <p className="post-comments-empty">아직 덧글이 달리지 않았어요.</p>
          )}
          {!commentsLoading && !commentsError && comments?.length > 0 && (
            <ul className="post-comments-list">
              {comments.map((comment) => (
                <li key={comment.id} className="post-comment">
                  <div className="post-comment-meta">
                    <strong>{comment.memberName}</strong>
                    {comment.createdAt && <time>{new Date(comment.createdAt).toLocaleString('ko-KR')}</time>}
                    {comment.updatedAt && <span>수정됨</span>}
                    {user && (user.role === 'ADMIN' || user.id === comment.memberId) && (
                      <span className="post-comment-actions">
                        <button type="button" className="btn" disabled={commentBusyId !== null} onClick={() => { setEditingCommentId(comment.id); setEditDraft(comment.content); setCommentActionError(''); }}>수정</button>
                        <button type="button" className="btn btn-danger" disabled={commentBusyId !== null} onClick={() => { setDeletingCommentId(comment.id); setCommentActionError(''); }}>삭제</button>
                      </span>
                    )}
                  </div>
                  {editingCommentId === comment.id ? (
                    <form className="post-comment-form" onSubmit={handleCommentUpdate}>
                      <textarea className="input" aria-label="댓글 수정" value={editDraft} onChange={(event) => setEditDraft(event.target.value)} maxLength={500} rows={3} disabled={commentBusyId !== null} />
                      {commentActionError && <p className="post-comment-error" role="alert">{commentActionError}</p>}
                      <div className="post-comment-form-actions">
                        <small>{editDraft.length} / 500자</small>
                        <span><button type="button" className="btn" onClick={() => setEditingCommentId(null)} disabled={commentBusyId !== null}>취소</button>{' '}<button type="submit" className="btn btn-primary" disabled={!editDraft.trim() || commentBusyId !== null}>저장</button></span>
                      </div>
                    </form>
                  ) : <p>{wrapCommentContent(comment.content)}</p>}
                </li>
              ))}
            </ul>
          )}
          {commentActionError && editingCommentId === null && <p className="post-comment-error" role="alert">{commentActionError}</p>}
          {user ? (
            <form className="post-comment-form" onSubmit={handleCommentSubmit}>
              <label htmlFor="post-comment-content">덧글 남기기</label>
              <textarea
                id="post-comment-content"
                className="input"
                value={commentDraft}
                onChange={(event) => setCommentDraft(event.target.value)}
                placeholder="이야기에 대한 생각을 남겨 주세요."
                maxLength={500}
                rows={3}
                disabled={commentSaving}
              />
              {commentSubmitError && <p className="post-comment-error" role="alert">{commentSubmitError}</p>}
              <div className="post-comment-form-actions">
                <small>{commentDraft.length} / 500자</small>
                <button type="submit" className="btn btn-primary" disabled={commentSaving || !commentDraft.trim()}>
                  {commentSaving ? '등록 중...' : '덧글 등록'}
                </button>
              </div>
            </form>
          ) : (
            <p className="post-comment-login-hint">로그인하면 덧글을 남길 수 있어요.</p>
          )}
        </section>
      )}
      <ConfirmModal open={deletingCommentId !== null} title="댓글을 삭제할까요?" message="삭제한 댓글은 되돌릴 수 없어요." confirmText="삭제" danger onConfirm={handleCommentDelete} onCancel={() => setDeletingCommentId(null)} />
    </article>
  );
}

export default PostDetail;
