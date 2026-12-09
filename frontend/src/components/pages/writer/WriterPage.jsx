import { useEffect, useState } from 'react';
import { followWriter, getWriter, getWriterBooks, getWriterPosts } from '../../../api.js';
import BookCard from '../main/BookCard';
import StateBox from '../main/StateBox';
import { BookGridSkeleton, PostListSkeleton, WriterSkeleton } from '../../common/Skeleton';
import { formatPostDate } from '../club/ClubPage';
import './WriterPage.css';

function WriterPage({ writerId, user, onSelectBook, onOpenPost, onNeedLogin, onError }) {
  const [writer, setWriter] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [tab, setTab] = useState('books');
  const [books, setBooks] = useState([]);
  const [posts, setPosts] = useState([]);
  const [listLoading, setListLoading] = useState(false);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setTab('books');
    getWriter(writerId)
      .then((data) => {
        if (!active) return;
        setWriter(data);
        setError('');
        document.title = `${data.username}의 서재 | 부글`;
      })
      .catch((err) => active && setError(err.message))
      .finally(() => active && setLoading(false));
    return () => {
      active = false;
    };
  }, [writerId, user?.id]);

  useEffect(() => {
    let active = true;
    setListLoading(true);
    const load = tab === 'books'
      ? getWriterBooks(writerId).then((data) => active && setBooks(data.books))
      : getWriterPosts(writerId).then((data) => active && setPosts(data.posts));
    load
      .catch((err) => active && onError(err.message))
      .finally(() => active && setListLoading(false));
    return () => {
      active = false;
    };
  }, [writerId, tab]);

  async function handleFollow() {
    if (!user) {
      onNeedLogin('로그인이 필요해요. 로그인한 뒤 구독할 수 있어요.');
      return;
    }
    if (saving) return;
    const next = !writer.following;
    const previous = writer;
    setWriter({ ...writer, following: next, followerCount: writer.followerCount + (next ? 1 : -1) });
    setSaving(true);
    try {
      const result = await followWriter(writer.id, next);
      setWriter((current) => ({ ...current, following: result.following, followerCount: result.followerCount }));
    } catch (err) {
      setWriter(previous);
      onError(err.message);
    } finally {
      setSaving(false);
    }
  }

  if (loading) return <WriterSkeleton />;
  if (error || !writer) return <StateBox type="error" message={error || '독자를 찾을 수 없어요.'} />;

  return (
    <section className="writer-page">
      <header className="writer-head">
        <div>
          <p className="writer-kicker">{writer.admin ? '부글 운영' : '부글 독자'}</p>
          <h1>{writer.username}의 서재</h1>
          <p className="writer-joined">
            {writer.joinedAt ? `${new Date(writer.joinedAt).toLocaleDateString('ko-KR')}부터 함께 걷는 중` : ''}
          </p>
          <dl className="writer-stats">
            <div><dt>꽂은 책</dt><dd>{writer.bookCount}</dd></div>
            <div><dt>남긴 이야기</dt><dd>{writer.postCount}</dd></div>
            <div><dt>구독자</dt><dd>{writer.followerCount}</dd></div>
            <div><dt>구독 중</dt><dd>{writer.followingCount}</dd></div>
          </dl>
        </div>
        {!writer.me && !writer.deleted && (
          <button
            type="button"
            className={`btn ${writer.following ? 'writer-following' : 'btn-primary'}`}
            onClick={handleFollow}
            aria-pressed={writer.following}
          >
            {writer.following ? '구독 중' : '구독하기'}
          </button>
        )}
      </header>

      <div className="writer-tabs" role="tablist">
        <button type="button" role="tab" aria-selected={tab === 'books'}
          className={`writer-tab${tab === 'books' ? ' is-current' : ''}`} onClick={() => setTab('books')}>
          꽂은 책
        </button>
        <button type="button" role="tab" aria-selected={tab === 'posts'}
          className={`writer-tab${tab === 'posts' ? ' is-current' : ''}`} onClick={() => setTab('posts')}>
          남긴 이야기
        </button>
      </div>

      {listLoading && (tab === 'books' ? <BookGridSkeleton /> : <PostListSkeleton />)}

      {!listLoading && tab === 'books' && (
        books.length === 0
          ? <StateBox type="empty" message="아직 꽂은 책이 없어요." />
          : (
            <div className="grid">
              {books.map((book) => (
                <BookCard key={book.id} book={book} onSelect={onSelectBook} />
              ))}
            </div>
          )
      )}

      {!listLoading && tab === 'posts' && (
        posts.length === 0
          ? <StateBox type="empty" message="아직 남긴 이야기가 없어요." />
          : (
            <ul className="post-list">
              {posts.map((post) => (
                <li key={post.id}>
                  <button type="button" className="post-row" onClick={() => onOpenPost(post.id)}>
                    <span className="post-row-main">
                      <span className="post-row-title">{post.title}</span>
                      {post.excerpt && <span className="post-row-excerpt">{post.excerpt}</span>}
                    </span>
                    <span className="post-row-meta">
                      <span>{post.boardName}</span>
                      <span>{formatPostDate(post.createdAt)}</span>
                      <span>♥ {post.likeCount}</span>
                    </span>
                  </button>
                </li>
              ))}
            </ul>
          )
      )}
    </section>
  );
}

export default WriterPage;
