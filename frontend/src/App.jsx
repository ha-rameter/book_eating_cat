import { useState, useEffect } from "react";
import "./App.css";
import Header from "./components/layout/Header";
import HamburgerMenu from "./components/layout/HamburgerMenu";
import Footer from "./components/layout/Footer";
import HomePage from "./components/pages/main/HomePage";
import HomeHero from "./components/pages/main/HomeHero";
import BookDetail from "./components/pages/detail/BookDetail";
import BookForm from "./components/pages/form/BookForm";
import ClubPage from "./components/pages/club/ClubPage";
import PostDetail from "./components/pages/club/PostDetail";
import PostForm from "./components/pages/club/PostForm";
import { createBook, deleteBook, likeBook, rateBook, removeBookRating, updateBook } from "./api.js";
import LoginPage from "./components/pages/auth/LoginPage";
import { getMe, logout } from "./authApi";
import SignupPage from "./components/pages/auth/SignupPage";
import ConfirmModal from "./components/common/ConfirmModal";
import MyPage from "./components/pages/mypage/MyPage";
import NotFound from "./components/pages/NotFound";
import WriterPage from "./components/pages/writer/WriterPage";


// 화면 주소: /, /book/3, /club, /club/free, /club/story/3, /club/write
function readClubPath() {
  const parts = window.location.pathname
    .split("/")
    .filter((part) => part !== "");
  if (parts.length === 0) {
    return { page: "home", board: "POPULAR", postId: null, bookId: null };
  }
  if (parts[0] === "writer" && /^\d+$/.test(parts[1] ?? "") && parts.length === 2) {
    return { page: "writer", board: "POPULAR", postId: null, bookId: null, writerId: Number(parts[1]) };
  }
  if (parts[0] === "mypage" && parts.length === 1) {
    return { page: "mypage", board: "POPULAR", postId: null, bookId: null };
  }
  if (parts[0] === "book" && /^\d+$/.test(parts[1] ?? "") && parts.length === 2) {
    return { page: "detail", board: "POPULAR", postId: null, bookId: Number(parts[1]) };
  }
  if (parts[0] !== "club") {
    return { page: "notFound", board: "POPULAR", postId: null, bookId: null };
  }
  if (parts[1] === "story") {
    const validStory = /^\d+$/.test(parts[2] ?? "") && (parts.length === 3 || (parts.length === 4 && parts[3] === "edit"));
    return validStory
      ? { page: "post", board: "POPULAR", postId: Number(parts[2]), bookId: null }
      : { page: "notFound", board: "POPULAR", postId: null, bookId: null };
  }
  if (parts[1] === "write" && parts.length === 2) {
    return { page: "postWrite", board: "POPULAR", postId: null, bookId: null };
  }
  if (parts.length > 2 || (parts[1] && !/^[a-z_]+$/i.test(parts[1]))) {
    return { page: "notFound", board: "POPULAR", postId: null, bookId: null };
  }
  return {
    page: "club",
    board: parts[1] ? parts[1].toUpperCase() : "POPULAR",
    postId: null,
    bookId: null,
  };
}

function makeClubPath(page, board, postId, bookId, writerId) {
  if (page === "notFound") return window.location.pathname;
  if (page === "writer" && writerId) return `/writer/${writerId}`;
  if (page === "mypage") return "/mypage";
  if (page === "detail" && bookId) return `/book/${bookId}`;
  if (page === "club")
    return board === "POPULAR" ? "/club" : `/club/${board.toLowerCase()}`;
  if (page === "post") return `/club/story/${postId}`;
  if (page === "postWrite") return "/club/write";
  if (page === "postEdit") return `/club/story/${postId}/edit`;
  return "/";
}

const PAGE_TITLES = {
  home: "부글",
  register: "새 도서 등록 | 부글",
  edit: "도서 수정 | 부글",
  club: "북적북적 | 부글",
  postWrite: "이야기 남기기 | 부글",
  postEdit: "이야기 고치기 | 부글",
  login: "로그인 | 부글",
  signup: "회원가입 | 부글",
  mypage: "내 서재 | 부글",
  notFound: "페이지를 찾을 수 없어요 | 부글",
};

function App() {
  const [start] = useState(readClubPath);
  // 화면 전환: home, detail, register, edit, club, post, postWrite, postEdit
  const [page, setPage] = useState(start.page);
  const [selectedId, setSelectedId] = useState(start.bookId);
  const [writerId, setWriterId] = useState(start.writerId ?? null);
  const [editingBook, setEditingBook] = useState(null);
  const [menuOpen, setMenuOpen] = useState(false);
  const [homeScrolled, setHomeScrolled] = useState(false);
  const [showBackToTop, setShowBackToTop] = useState(false);
  const [clubBoard, setClubBoard] = useState(start.board);
  const [selectedPostId, setSelectedPostId] = useState(start.postId);
  const [editingPost, setEditingPost] = useState(null);
  // 성공, 실패 알림 { type: 'success' 또는 'error', text }
  const [notice, setNotice] = useState(null);
  // 로그인한 사용자 정보 게스트는 null
  const [user, setUser] = useState(null);
  const [logoutOpen, setLogoutOpen] = useState(false);
  const [myPageKey, setMyPageKey] = useState(0);
  const [userChecked, setUserChecked] = useState(false);

  useEffect(() => {
    const path = makeClubPath(page, clubBoard, selectedPostId, selectedId, writerId);
    if (window.location.pathname !== path) {
      window.history.pushState(null, "", path);
    }
  }, [page, clubBoard, selectedPostId, selectedId, writerId]);

  useEffect(() => {
    if (PAGE_TITLES[page]) document.title = PAGE_TITLES[page];
  }, [page]);

  // 브라우저 뒤로 가기, 앞으로 가기
  useEffect(() => {
    function handlePopState() {
      const next = readClubPath();
      setPage(next.page);
      setClubBoard(next.board);
      setSelectedPostId(next.postId);
      setSelectedId(next.bookId);
      setWriterId(next.writerId ?? null);
    }
    window.addEventListener("popstate", handlePopState);
    return () => window.removeEventListener("popstate", handlePopState);
  }, []);

  useEffect(() => {
    if (!notice) return;
    const timer = setTimeout(() => setNotice(null), 3000);
    return () => clearTimeout(timer);
  }, [notice]);

  useEffect(() => {
    if (page !== "home") return;
    function updateHeader() {
      const content = document.getElementById("main-content");
      const header = document.querySelector(".site-header");
      if (content && header) {
        setHomeScrolled(
          window.scrollY >= content.offsetTop - header.offsetHeight,
        );
      }
    }
    updateHeader();
    window.addEventListener("scroll", updateHeader, { passive: true });
    window.addEventListener("resize", updateHeader);
    return () => {
      window.removeEventListener("scroll", updateHeader);
      window.removeEventListener("resize", updateHeader);
    };
  }, [page]);

  useEffect(() => {
    function updateBackToTop() {
      setShowBackToTop(window.scrollY > 200);
    }
    updateBackToTop();
    window.addEventListener("scroll", updateBackToTop, { passive: true });
    return () => window.removeEventListener("scroll", updateBackToTop);
  }, []);

  useEffect(() => {
    getMe().then(setUser).catch(() => setUser(null)).finally(() => setUserChecked(true));
    const params = new URLSearchParams(window.location.search);
    if (params.get("login") === "fail") {
      setNotice({ type: "error", text: "구글 로그인에 실패했어요. 다시 시도해 주세요." });
      window.history.replaceState(null, "", window.location.pathname);
    }
  }, []);

  // 로그인 없이 글쓰기 주소로 들어오면 로그인 화면으로 보낸다
  useEffect(() => {
    if (userChecked && !user && (page === "postWrite" || page === "postEdit" || page === "mypage")) {
      setPage("login");
      setNotice({ type: "error", text: "로그인이 필요해요." });
    }
  }, [userChecked, user, page]);

  function goHome() {
    setPage("home");
    setSelectedId(null);
    setNotice(null);
  }

  function goWriter(id) {
    setWriterId(id);
    setPage("writer");
    window.scrollTo(0, 0);
  }

  function openLink(link) {
    window.history.pushState(null, "", link);
    const next = readClubPath();
    setPage(next.page);
    setClubBoard(next.board);
    setSelectedPostId(next.postId);
    setSelectedId(next.bookId);
    setWriterId(next.writerId ?? null);
    if (next.page === "mypage") setMyPageKey((key) => key + 1);
    window.scrollTo(0, 0);
  }

  function goDetail(id) {
    window.scrollTo(0, 0);
    setSelectedId(id);
    setEditingBook(null);
    setNotice(null);
    setPage("detail");
  }

  function needLogin(text) {
    setPage("login");
    setNotice({ type: "error", text });
  }

  function goRegister() {
    if (!user) {
      needLogin("로그인이 필요해요. 로그인한 뒤 도서를 등록할 수 있어요.");
      return;
    }
    setPage("register");
  }

  // 상세 화면에서 읽어 온 책을 수정 폼의 초기값으로 사용한다.
  function goEdit(id, book) {
    setSelectedId(id);
    setEditingBook(book);
    setPage("edit");
  }

  function goClub(board) {
    if (board) setClubBoard(board);
    setSelectedPostId(null);
    setPage("club");
  }

  function goPost(id) {
    setSelectedPostId(id);
    setPage("post");
  }

  function goPostWrite() {
    if (!user) {
      setPage("login");
      setNotice({ type: "error", text: "로그인이 필요해요. 로그인한 뒤 이야기를 남길 수 있어요." });
      return;
    }
    setEditingPost(null);
    setPage("postWrite");
  }

  function goPostEdit(post) {
    setEditingPost(post);
    setPage("postEdit");
  }

  function goLogin() {
    setPage("login");
  }

  function goMyPage() {
  setPage("mypage");
  setNotice(null);
}

  // 처리 함수 자리 (API 설계서 번호)
  async function handleCreate(form) {
    try {
      const book = await createBook(form);
      goDetail(book.id);
      setNotice({ type: "success", text: "도서를 등록했어요." });
    } catch (err) {
      setNotice({ type: "error", text: err.message || "도서를 등록하지 못했어요. 다시 시도해 주세요." });
    }
  }
  async function handleUpdate(id, changes) {
    try {
      if (Object.keys(changes).length > 0) {
        await updateBook(id, changes);
      }
      goDetail(id);
      setNotice({ type: "success", text: "도서 정보를 수정했어요." });
    } catch (err) {
      setNotice({ type: "error", text: err.message || "도서 정보를 저장하지 못했어요. 다시 시도해 주세요." });
    }
  }
  async function handleDelete(id) {
    try {
      await deleteBook(id);
      goHome();
      setNotice({ type: "success", text: "도서를 삭제했어요." });
    } catch (err) {
      setNotice({ type: "error", text: err.message || "도서를 삭제하지 못했어요. 다시 시도해 주세요." });
    }
  }

  async function handleLike(book, liked) {
    // API-10
    if (!user) {
      setNotice({ type: "error", text: "로그인이 필요해요." });
      return null;
    }
    try {
      const result = await likeBook(book.id, liked);
      return { ...book, liked: result.liked, likeCount: result.likeCount };
    } catch (err) {
      setNotice({ type: "error", text: err.message });
      return null;
    }
  }

  async function handleRate(bookId, score) {
    if (!user) {
      needLogin("로그인이 필요해요. 로그인한 뒤 별점을 남길 수 있어요.");
      return null;
    }
    try {
      const result = score === null ? await removeBookRating(bookId) : await rateBook(bookId, score);
      setNotice({ type: "success", text: score === null ? "별점을 취소했어요." : "별점을 저장했어요." });
      return result;
    } catch (err) {
      setNotice({ type: "error", text: err.message });
      return null;
    }
  }

  function handleLogout() {
    setLogoutOpen(true);
  }

  async function confirmLogout() {
    setLogoutOpen(false);
    try {
      await logout();
      setUser(null);
      goHome();
      setNotice({ type: "success", text: "로그아웃했어요." });
    } catch {
      setNotice({ type: "error", text: "로그아웃하지 못했어요. 다시 시도해 주세요." });
    }
  }

  return (
    <div
      className={`app${page === "home" && userChecked && !user ? " app-home" : ""}${homeScrolled && page === "home" && userChecked && !user ? " app-home-scrolled" : ""}`}
    >
      {(page !== "home" || userChecked) && <Header
        user={user}
        onMenuOpen={() => setMenuOpen(true)}
        onGoHome={() => window.location.assign("/")}
        onGoRegister={goRegister}
        onGoLogin={goLogin}
        onLogout={handleLogout}
        onGoMyPage={goMyPage}
        onOpenLink={openLink}
      />}
      <HamburgerMenu
        open={menuOpen}
        current={page}
        onClose={() => setMenuOpen(false)}
        onNavigate={(target) => (target === "register" ? goRegister() : setPage(target))}
      />
      {notice && (
        <div className={`notice notice-${notice.type}`}>{notice.text}</div>
      )}

      {page === "home" && userChecked && !user && <HomeHero disabled={menuOpen} />}
      <main className="main" id="main-content" tabIndex={-1}>
        {page === "home" && (
          <HomePage
            user={user}
            onSelect={goDetail}
            onRegister={goRegister}
            onLike={handleLike}
          />
        )}

        {page === "detail" && (
          <BookDetail
            bookId={selectedId}
            user={user}
            onLogin={goLogin}
            onBack={goHome}
            onEdit={goEdit}
            onDelete={handleDelete}
            onLike={handleLike}
            onRate={handleRate}
            onOpenWriter={goWriter}
            onOpenBook={goDetail}
          />
        )}

        {page === "register" && (
          <BookForm mode="register" onSubmit={handleCreate} onCancel={goHome} />
        )}

        {page === "club" && (
          <ClubPage
            board={clubBoard}
            user={user}
            onChangeBoard={goClub}
            onOpenPost={goPost}
            onWrite={goPostWrite}
          />
        )}

        {page === "post" && (
          <PostDetail
            postId={selectedPostId}
            user={user}
            onBack={() => goClub()}
            onEdit={goPostEdit}
            onDeleted={() => {
              goClub();
              setNotice({ type: "success", text: "이야기를 지웠어요." });
            }}
            onError={(text) => setNotice({ type: "error", text })}
            onNotice={setNotice}
            onNeedLogin={needLogin}
            onOpenWriter={goWriter}
            onOpenBook={goDetail}
          />
        )}

        {(page === "postWrite" || page === "postEdit") && (
          <PostForm
            mode={page === "postWrite" ? "create" : "edit"}
            user={user}
            onGoRegister={goRegister}
            defaultBoard={clubBoard}
            initialPost={editingPost}
            onSaved={(post) => {
              goPost(post.id);
              setNotice({
                type: "success",
                text:
                  page === "postWrite"
                    ? "이야기를 남겼어요."
                    : "이야기를 고쳤어요.",
              });
            }}
            onCancel={() =>
              page === "postEdit" ? goPost(editingPost.id) : goClub()
            }
          />
        )}

        {page === "edit" && (
          <BookForm
            mode="edit"
            initialBook={editingBook}
            onSubmit={(changes) => handleUpdate(selectedId, changes)}
            onCancel={() => goDetail(selectedId)}
          />
        )}

        {page === "login" && (
          <LoginPage
            onLoginSuccess={(member) => { setUser(member); goHome(); }}
            onGoSignup={() => setPage("signup")}
            onGoHome={goHome}
          />
        )}

        {page === "signup" && (
          <SignupPage
            onSignupSuccess={() => {
              setPage("login");
              setNotice({ type: "success", text: "글벗이 되었어요. 로그인해 주세요." });
            }}
            onGoLogin={goLogin}
            onGoHome={goHome}
          />
        )}

        {page === "notFound" && <NotFound onGoHome={goHome} />}

        {page === "writer" && writerId && (
          <WriterPage
            writerId={writerId}
            user={user}
            onSelectBook={goDetail}
            onOpenPost={goPost}
            onNeedLogin={needLogin}
            onError={(text) => setNotice({ type: "error", text })}
          />
        )}

        {page === "mypage" && user && (
          <MyPage
            key={myPageKey}
            user={user}
            onUserChange={setUser}
            onGoDetail={goDetail}
            onNotice={setNotice}
            onGoPost={goPost}
            onWithdrawn={() => {
              setUser(null);
              goHome();
              setNotice({ type: "success", text: "책장은 그대로 둘게요. 언제든 다시 찾아와주세요." });
            }}
          />
        )}
        
      </main>

      <ConfirmModal
        open={logoutOpen}
        title="로그아웃할까요?"
        message="다시 로그인하면 이어서 산책할 수 있어요."
        confirmText="로그아웃"
        onConfirm={confirmLogout}
        onCancel={() => setLogoutOpen(false)}
      />

      {showBackToTop && !menuOpen && (
        <button
          className="back-to-top"
          type="button"
          aria-label="맨 위로 가기"
          onClick={() =>
            window.scrollTo({
              top: 0,
              behavior: window.matchMedia("(prefers-reduced-motion: reduce)")
                .matches
                ? "instant"
                : "smooth",
            })
          }
        >
          <span aria-hidden="true">↥</span>
        </button>
      )}

      <Footer />
    </div>
  );
}

export default App;
