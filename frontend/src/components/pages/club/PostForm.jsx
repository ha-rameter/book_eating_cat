import { useEffect, useState } from 'react';
import { createPost, getBoards, searchBooks, updatePost } from '../../../api.js';
import { POST_CATEGORIES } from '../../../constants';
import { coverImageSrc } from '../../../coverImage.js';
import './Club.css';

const TITLE_MAX = 200;
const CONTENT_MAX = 5000;
const BOOK_SUGGEST_MAX = 8;

// 찾는 말과 같은 부분을 굵게 보여 주기
function highlight(text, keyword) {
  const index = text.toLowerCase().indexOf(keyword.toLowerCase());
  if (!keyword || index < 0) return text;
  return (
    <>
      {text.slice(0, index)}
      <mark>{text.slice(index, index + keyword.length)}</mark>
      {text.slice(index + keyword.length)}
    </>
  );
}

// 게시글 작성, 수정 (POST-04, 05). 도서 추천, 독후감처럼 도서가 필요한 게시판은 도서 선택 필수
function PostForm({ mode, user, defaultBoard, initialPost, onSaved, onCancel, onGoRegister }) {
  const editing = mode === 'edit';
  const [boards, setBoards] = useState([]);
  const [boardId, setBoardId] = useState(initialPost?.boardId ?? null);
  const [title, setTitle] = useState(initialPost?.title ?? '');
  const [content, setContent] = useState(initialPost?.content ?? '');
  const [notice, setNotice] = useState(initialPost?.notice ?? false);
  const [category, setCategory] = useState(initialPost?.category ?? '');
  const [book, setBook] = useState(initialPost?.bookId ? { id: initialPost.bookId, title: initialPost.bookTitle } : null);
  const [bookKeyword, setBookKeyword] = useState('');
  const [bookResults, setBookResults] = useState(null);
  const [bookSearching, setBookSearching] = useState(false);
  const [activeIndex, setActiveIndex] = useState(-1);
  const [showErrors, setShowErrors] = useState(false);
  const [serverError, setServerError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    getBoards()
      .then((data) => {
        const usable = data.filter((item) => item.active || item.id === initialPost?.boardId);
        setBoards(usable);
        if (!editing) {
          const preferred = usable.find((item) => item.code === defaultBoard) ?? usable[0];
          setBoardId(preferred?.id ?? null);
        }
      })
      .catch(() => setServerError('게시판 목록을 불러오지 못했어요.'));
  }, []);

  const board = boards.find((item) => item.id === boardId);
  const isAdmin = user?.role === 'ADMIN';

  const errors = {};
  if (!title.trim()) errors.title = '제목을 입력해 주세요.';
  if (!content.trim()) errors.content = '본문을 입력해 주세요.';
  if (board?.bookRequired && !book) errors.book = '어떤 도서에 대한 이야기인지 골라 주세요.';

  // 도서 제목을 입력하면 잠깐 기다렸다가 자동으로 찾기
  useEffect(() => {
    const keyword = bookKeyword.trim();
    setActiveIndex(-1);
    if (!keyword) {
      setBookResults(null);
      setBookSearching(false);
      return undefined;
    }
    let active = true;
    setBookSearching(true);
    const timer = setTimeout(() => {
      searchBooks('title', keyword, BOOK_SUGGEST_MAX)
        .then((data) => active && setBookResults(data))
        .catch((err) => active && setServerError(err.message))
        .finally(() => active && setBookSearching(false));
    }, 250);
    return () => {
      active = false;
      clearTimeout(timer);
    };
  }, [bookKeyword]);

  function chooseBook(item) {
    setBook({ id: item.id, title: item.title, author: item.author, coverImageUrl: item.coverImageUrl });
    setBookKeyword('');
    setBookResults(null);
  }

  // 방향키로 고르고 엔터로 선택, Esc로 목록 닫기
  function handleBookKeyDown(event) {
    if (event.nativeEvent.isComposing) return;
    const list = bookResults ?? [];
    if (event.key === 'ArrowDown' && list.length > 0) {
      event.preventDefault();
      setActiveIndex((activeIndex + 1) % list.length);
    } else if (event.key === 'ArrowUp' && list.length > 0) {
      event.preventDefault();
      setActiveIndex(activeIndex <= 0 ? list.length - 1 : activeIndex - 1);
    } else if (event.key === 'Enter') {
      event.preventDefault();
      if (activeIndex >= 0 && list[activeIndex]) chooseBook(list[activeIndex]);
    } else if (event.key === 'Escape') {
      setBookResults(null);
    }
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setShowErrors(true);
    if (Object.keys(errors).length > 0 || submitting) return;

    setSubmitting(true);
    setServerError('');
    try {
      let saved;
      if (editing) {
        const changes = { title: title.trim(), content: content.trim(), category };
        if (book && book.id !== initialPost.bookId) changes.bookId = book.id;
        if (isAdmin && notice !== initialPost.notice) changes.notice = notice;
        saved = await updatePost(initialPost.id, changes);
      } else {
        saved = await createPost({
          boardId,
          bookId: book?.id ?? null,
          category,
          title: title.trim(),
          content: content.trim(),
          notice: isAdmin ? notice : false,
        });
      }
      onSaved(saved);
    } catch (err) {
      setServerError(err.message);
      setSubmitting(false);
    }
  }

  return (
    <form className="post-form" onSubmit={handleSubmit} noValidate>
      <h1>{editing ? '이야기 고치기' : '이야기 남기기'}</h1>

      <div className="post-form-field">
        <label htmlFor="post-board">게시판</label>
        <select
          id="post-board"
          className="input"
          value={boardId ?? ''}
          onChange={(event) => setBoardId(Number(event.target.value))}
          disabled={editing}
        >
          {boards.map((item) => (
            <option key={item.id} value={item.id}>{item.name}</option>
          ))}
        </select>
      </div>

      {board?.bookRequired && (
        <div className="post-form-field">
          <label htmlFor="post-book">
            도서 <span className="book-form-required">(필수)</span>
          </label>
          {book && (
            <p className="post-form-book">
              {book.coverImageUrl && <img src={coverImageSrc(book.coverImageUrl)} alt="" className="post-form-book-cover" />}
              <span>선택한 도서 <strong>{book.title}</strong>{book.author && <small> {book.author}</small>}</span>
              <button type="button" className="post-form-relink" onClick={() => setBook(null)}>다시 고르기</button>
            </p>
          )}
          {!book && (
            <>
              <input
                id="post-book"
                className={showErrors && errors.book ? 'input input-error' : 'input'}
                value={bookKeyword}
                onChange={(event) => setBookKeyword(event.target.value)}
                onKeyDown={handleBookKeyDown}
                placeholder="도서 제목 일부만 입력해도 찾아 드려요"
                autoComplete="off"
                role="combobox"
                aria-expanded={Boolean(bookResults && bookResults.length > 0)}
                aria-controls="post-book-list"
              />
              {bookSearching && !bookResults && <small className="post-form-hint">찾는 중이에요...</small>}
              {bookResults && bookResults.length === 0 && (
                <p className="post-form-book-empty">
                  아직 등록되지 않은 책이에요.
                  {onGoRegister && (
                    <button type="button" className="post-form-relink" onClick={onGoRegister}>새 도서 등록하기</button>
                  )}
                </p>
              )}
              {bookResults && bookResults.length > 0 && (
                <ul className="post-form-book-results" id="post-book-list" role="listbox">
                  {bookResults.map((item, index) => (
                    <li key={item.id} role="option" aria-selected={index === activeIndex}>
                      <button
                        type="button"
                        className={index === activeIndex ? 'is-active' : ''}
                        onMouseEnter={() => setActiveIndex(index)}
                        onClick={() => chooseBook(item)}
                      >
                        {item.coverImageUrl
                          ? <img src={coverImageSrc(item.coverImageUrl)} alt="" className="post-form-book-cover" />
                          : <span className="post-form-book-cover is-empty" />}
                        <span className="post-form-book-text">
                          <strong>{highlight(item.title, bookKeyword.trim())}</strong>
                          <small>{item.author}{item.genre ? ` / ${item.genre}` : ''}</small>
                        </span>
                      </button>
                    </li>
                  ))}
                </ul>
              )}
              {showErrors && errors.book && <small className="auth-error">{errors.book}</small>}
            </>
          )}
        </div>
      )}

      <div className="post-form-field">
        <label htmlFor="post-category">말머리 <span className="post-form-hint">(선택)</span></label>
        <select id="post-category" className="input" value={category} onChange={(event) => setCategory(event.target.value)}>
          <option value="">없음</option>
          {POST_CATEGORIES.map((item) => (
            <option key={item} value={item}>{item}</option>
          ))}
        </select>
      </div>

      <div className="post-form-field">
        <label htmlFor="post-title">제목</label>
        <input
          id="post-title"
          className={showErrors && errors.title ? 'input input-error' : 'input'}
          value={title}
          maxLength={TITLE_MAX}
          onChange={(event) => setTitle(event.target.value)}
        />
        {showErrors && errors.title && <small className="auth-error">{errors.title}</small>}
      </div>

      <div className="post-form-field">
        <label htmlFor="post-content">본문</label>
        <textarea
          id="post-content"
          className={showErrors && errors.content ? 'input input-error' : 'input'}
          rows={10}
          value={content}
          maxLength={CONTENT_MAX}
          onChange={(event) => setContent(event.target.value)}
        />
        <div className="post-form-footer">
          {showErrors && errors.content ? <small className="auth-error">{errors.content}</small> : <span />}
          <small>{content.length} / {CONTENT_MAX}자</small>
        </div>
      </div>

      {isAdmin && (
        <label className="post-form-notice">
          <input type="checkbox" checked={notice} onChange={(event) => setNotice(event.target.checked)} />
          알림말로 올리기 (게시판 맨 위에 고정)
        </label>
      )}

      {serverError && <p className="auth-server-error" role="alert">{serverError}</p>}

      <div className="post-form-actions">
        <button type="button" className="btn" onClick={onCancel}>취소</button>
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? '저장 중...' : editing ? '고친 내용 저장' : '남기기'}
        </button>
      </div>
    </form>
  );
}

export default PostForm;
