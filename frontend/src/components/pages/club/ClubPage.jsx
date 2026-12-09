import { useEffect, useRef, useState } from 'react';
import { getBoards, getPopularPosts, getPosts } from '../../../api.js';
import StateBox from '../main/StateBox';
import { GallerySkeleton } from '../../common/Skeleton';
import './Club.css';

const PAGE_SIZE = 10;
const TINTS = ['#f4f2ee', '#f1f1f1', '#f3f1ef', '#efefed', '#f5f3f0'];

function readListQuery() {
  const params = new URLSearchParams(window.location.search);
  const page = Number(params.get('page'));
  const type = params.get('type');
  return {
    page: Number.isInteger(page) && page > 0 ? page : 1,
    keyword: params.get('q') ?? '',
    type: ['title', 'content', 'author', 'book'].includes(type) ? type : 'title',
  };
}

export function formatPostDate(value) {
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return '';
  const today = new Date();
  if (date.toDateString() === today.toDateString()) {
    return date.toLocaleTimeString('ko-KR', { hour: '2-digit', minute: '2-digit' });
  }
  return date.toLocaleDateString('ko-KR');
}

// 북적북적 게시판 (BOARD-01, POST-01, POST-02)
function ClubPage({ board, user, onChangeBoard, onOpenPost, onWrite }) {
  const [boards, setBoards] = useState([]);
  const [posts, setPosts] = useState([]);
  const [total, setTotal] = useState(0);
  const [initialQuery] = useState(readListQuery);
  const [page, setPage] = useState(initialQuery.page);
  const [searchType, setSearchType] = useState(initialQuery.type);
  const [input, setInput] = useState(initialQuery.keyword);
  const [keyword, setKeyword] = useState(initialQuery.keyword);
  const [searchedType, setSearchedType] = useState(initialQuery.type);
  const shownBoard = useRef(board);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const popular = board === 'POPULAR';
  const currentBoard = boards.find((item) => item.code === board);

  useEffect(() => {
    getBoards().then(setBoards).catch(() => setError('게시판 목록을 불러오지 못했어요.'));
  }, []);

  useEffect(() => {
    if (shownBoard.current === board) return;
    shownBoard.current = board;
    setPage(1);
    setInput('');
    setKeyword('');
    setSearchType('title');
    setSearchedType('title');
  }, [board]);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError('');

    const load = popular
      ? getPopularPosts().then((data) => ({ posts: data, total: data.length }))
      : getPosts(board, page, searchedType, keyword);

    load
      .then((data) => {
        if (!active) return;
        setPosts(data.posts);
        setTotal(data.total);
      })
      .catch(() => active && setError('이야기를 불러오지 못했어요. 잠시 후 다시 시도해 주세요.'))
      .finally(() => active && setLoading(false));

    return () => {
      active = false;
    };
  }, [board, page, keyword, searchedType, popular]);

  useEffect(() => {
    if (shownBoard.current !== board) return;
    const params = new URLSearchParams();
    if (!popular && page > 1) params.set('page', String(page));
    if (!popular && keyword) {
      params.set('q', keyword);
      params.set('type', searchedType);
    }
    const query = params.toString();
    const next = window.location.pathname + (query ? `?${query}` : '');
    if (next !== window.location.pathname + window.location.search) {
      window.history.replaceState(null, '', next);
    }
  }, [board, page, keyword, searchedType, popular]);

  function handleSearch(event) {
    event.preventDefault();
    setPage(1);
    setSearchedType(searchType);
    setKeyword(input.trim());
  }

  const lastPage = Math.max(1, Math.ceil(total / PAGE_SIZE));
  const notices = posts.filter((post) => post.notice);
  const cards = posts.filter((post) => !post.notice);

  return (
    <div className="club">
      <div className="club-heading">
        <div>
          <h1>북적북적</h1>
          <p>{popular ? '많은 이들이 오가다 발길을 멈춘 이야기들이에요.' : currentBoard?.description}</p>
        </div>
        {!popular && currentBoard?.active !== false && (
          <div className="club-write">
            <button
              type="button"
              className={`btn btn-primary${user ? '' : ' is-locked'}`}
              onClick={onWrite}
              aria-disabled={!user}
              title={user ? undefined : '로그인이 필요해요'}
            >
              이야기 남기기
            </button>
            {!user && <small>로그인하면 이야기를 남길 수 있어요</small>}
          </div>
        )}
      </div>

      <nav className="club-tabs" aria-label="게시판">
        <button type="button" className={`club-tab${popular ? ' is-current' : ''}`} onClick={() => onChangeBoard('POPULAR')}>
          북적이는 이야기
        </button>
        {boards.map((item) => (
          <button
            key={item.id}
            type="button"
            className={`club-tab${board === item.code ? ' is-current' : ''}`}
            onClick={() => onChangeBoard(item.code)}
          >
            {item.name}
            {!item.active && <small> (숨김)</small>}
          </button>
        ))}
      </nav>

      {!popular && (
        <form className="search club-search" onSubmit={handleSearch}>
          <div className="search-row">
            <select className="input search-type" value={searchType} onChange={(event) => setSearchType(event.target.value)}>
              <option value="title">제목</option>
              <option value="content">내용</option>
              <option value="author">지은이</option>
              {currentBoard?.bookRequired && <option value="book">도서 제목</option>}
            </select>
            <input
              className="input search-input"
              value={input}
              onChange={(event) => setInput(event.target.value)}
              placeholder="찾고 싶은 이야기를 적어 주세요"
            />
            <button className="btn btn-primary" type="submit">찾아보기</button>
            {keyword && (
              <button
                className="btn"
                type="button"
                onClick={() => {
                  setInput('');
                  setKeyword('');
                }}
              >
                초기화
              </button>
            )}
          </div>
        </form>
      )}

      {loading && <GallerySkeleton />}
      {!loading && error && <StateBox type="error" message={error} />}
      {!loading && !error && cards.length === 0 && notices.length === 0 && (
        <StateBox type="empty" message={popular ? '아직 북적이는 이야기가 없어요. 마음이 가는 이야기에 마음을 남겨 주세요.' : keyword ? `'${keyword}'에 맞는 이야기가 없어요.` : '아직 이곳엔 이야기가 머물지 않았어요.'} />
      )}

      {!loading && !error && notices.length > 0 && (
        <ul className="post-list club-notices">
          {notices.map((post) => (
            <li key={post.id}>
              <button type="button" className="post-row is-notice" onClick={() => onOpenPost(post.id)}>
                <span className="post-row-badge">알림말</span>
                <span className="post-row-main">
                  <span className="post-row-title">{post.title}</span>
                </span>
                <span className="post-row-meta">
                  <span>{post.memberName}</span>
                  <span>{formatPostDate(post.createdAt)}</span>
                </span>
              </button>
            </li>
          ))}
        </ul>
      )}

      {!loading && !error && cards.length > 0 && (
        <div className="gallery">
          {cards.map((post, index) => {
            const image = post.imageUrl || post.bookCoverUrl;
            return (
              <button key={post.id} type="button" className="gallery-card" onClick={() => onOpenPost(post.id)}>
                <div className={`gallery-visual${image ? '' : ' gallery-visual-text'}`} style={{ background: TINTS[post.id % TINTS.length] }}>
                  {image ? (
                    <img src={image} alt="" className={post.imageUrl ? 'gallery-photo' : 'gallery-cover'} />
                  ) : (
                    <p>{post.excerpt}</p>
                  )}
                  {image && post.excerpt && (
                    <span className="gallery-overlay" aria-hidden="true">
                      <span className="gallery-overlay-meta">
                        <span>{post.boardName}{post.category ? ` > ${post.category}` : ''}</span>
                        <span>♥ {post.likeCount}  덧글 {post.commentCount}</span>
                      </span>
                      <span className="gallery-overlay-text">{post.excerpt}</span>
                    </span>
                  )}
                  {popular && <span className="gallery-rank">{index + 1}</span>}
                </div>
                <div className="gallery-body">
                  <p className="gallery-kicker">
                    {popular && <span>{post.boardName}</span>}
                    {post.category && <span className="post-row-category">{post.category}</span>}
                  </p>
                  <h3 className="gallery-title">{post.title}</h3>
                  {image && <p className="gallery-excerpt">{post.excerpt}</p>}
                  {post.bookTitle && <p className="gallery-book">도서 {post.bookTitle}</p>}
                  <p className="gallery-meta">
                    <span>{post.memberName}</span>
                    <span>{formatPostDate(post.createdAt)}</span>
                    <span>♥ 마음 {post.likeCount}</span>
                    <span>덧글 {post.commentCount}</span>
                  </p>
                </div>
              </button>
            );
          })}
        </div>
      )}

      {!popular && !loading && total > PAGE_SIZE && (
        <div className="club-pager">
          <button type="button" className="btn" onClick={() => setPage(page - 1)} disabled={page <= 1}>이전</button>
          <span>{page} / {lastPage}</span>
          <button type="button" className="btn" onClick={() => setPage(page + 1)} disabled={page >= lastPage}>다음</button>
        </div>
      )}
    </div>
  );
}

export default ClubPage;
