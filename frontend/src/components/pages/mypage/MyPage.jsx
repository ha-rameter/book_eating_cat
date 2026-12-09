import { useEffect, useState } from "react";
import { changeNickname, changePassword, getMyList, withdraw } from "../../../authApi";
import WithdrawModal from "./WithdrawModal";
import ReportList from "./ReportList";
import BoardManager from "./BoardManager";
import "./MyPage.css";

const bookItem = (b) => ({ targetType: "book", targetId: b.id, title: b.title, sub: b.author });
const postItem = (p) => ({ targetType: "post", targetId: p.id, title: p.title, sub: p.boardName });

const TABS = [
  { key: "books", label: "등록한 책", url: "/books/mine?size=10", toItem: bookItem },
  { key: "likes", label: "좋아요한 책", url: "/members/me/liked-books", toItem: bookItem },
  { key: "likedPosts", label: "좋아요한 글", url: "/members/me/liked-posts", toItem: postItem },
  { key: "ratings", label: "내 별점", url: "/members/me/ratings",
    toItem: (b) => ({ ...bookItem(b), rating: b.myRating }) },
  { key: "reviews", label: "내 리뷰", url: "/members/me/reviews",
    toItem: (r) => ({ targetType: "book", targetId: r.bookId, title: r.bookTitle, sub: r.content }) },
  { key: "posts", label: "내 글", url: "/members/me/posts", toItem: postItem },
    { key: "comments", label: "내 덧글", url: "/members/me/comments",
    toItem: (c) => ({ targetType: "post", targetId: c.postId, title: c.postTitle, sub: c.content }) },
];

function formatDate(value) {
  if (!value) return "";
  return new Date(value).toLocaleDateString("ko-KR");
}

function MyPage({ user, onUserChange, onGoDetail, onWithdrawn, onNotice, onGoPost }) {
  const isGoogle = user.provider === "GOOGLE";

  // 활동 탭
  const isAdmin = user.role === "ADMIN";
  const tabs = isAdmin
    ? [...TABS, { key: "reports", label: "신고 항목" }, { key: "boards", label: "게시판 관리" }]
    : TABS;
  const isAdminTab = (key) => key === "reports" || key === "boards";
  const [tab, setTab] = useState(() => {
    const requested = new URLSearchParams(window.location.search).get("tab");
    return isAdminTab(requested) && isAdmin ? requested : "books";
  });
  const [items, setItems] = useState([]);
  const [page, setPage] = useState(1);
  const [total, setTotal] = useState(0);
  const [listError, setListError] = useState("");

  // 닉네임
  const [nickname, setNickname] = useState(user.username);
  const [nicknameError, setNicknameError] = useState("");

  // 비밀번호
  const [currentPassword, setCurrentPassword] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [newPasswordConfirm, setNewPasswordConfirm] = useState("");
  const [passwordError, setPasswordError] = useState("");
  const canChangePassword =
    currentPassword !== "" &&
    newPassword.length >= 8 && newPassword.length <= 20 &&
    newPassword === newPasswordConfirm;

  // 탈퇴 모달
  const [withdrawOpen, setWithdrawOpen] = useState(false);

    useEffect(() => {
    if (isAdminTab(tab)) return undefined;
    let ignore = false;
    setItems([]);
    setPage(1);
    setTotal(0);
    setListError("");
    fetchTab(tab, 1)
      .then((r) => { if (!ignore) { setItems(r.items); setTotal(r.total); } })
      .catch((err) => { if (!ignore) setListError(err.message); });
    return () => { ignore = true; };
  }, [tab]);

  async function handleMore() {
    const next = page + 1;
    try {
      const r = await fetchTab(tab, next);
      setItems((prev) => [...prev, ...r.items]);
      setPage(next);
      setTotal(r.total);
    } catch (err) {
      setListError(err.message);
    }
  }

  async function handleNickname() {
    setNicknameError("");
    const name = nickname.trim();
    if (name.length < 2 || name.length > 20) {
      setNicknameError("닉네임은 2~20자예요.");
      return;
    }
    try {
      const updated = await changeNickname(name);
      onUserChange(updated);
      onNotice({ type: "success", text: "닉네임을 바꿨어요." });
    } catch (err) {
      setNicknameError(err.message);
    }
  }

  async function handlePassword() {
    setPasswordError("");
    try {
      await changePassword(currentPassword, newPassword);
      setCurrentPassword("");
      setNewPassword("");
      setNewPasswordConfirm("");
      onNotice({ type: "success", text: "비밀번호를 바꿨어요." });
    } catch (err) {
      setPasswordError(err.message);
    }
  }

  async function handleWithdraw(confirm) {
    await withdraw(confirm);
    setWithdrawOpen(false);
    onWithdrawn();
  }

  async function fetchTab(key, page) {
    const t = TABS.find((x) => x.key === key);
    if (!t.url) return { items: [], total: 0 };
    const { items, total } = await getMyList(t.url, page);
    return { items: items.map(t.toItem), total };
  }

  return (
    <div className="mypage">
      {/* 프로필 카드 */}
      <section className="mypage-profile">
        <div className="mypage-avatar" aria-hidden="true">{user.username.charAt(0)}</div>
        <div>
          <h2 className="mypage-name">{user.username}</h2>
          <p className="mypage-sub">{isGoogle ? user.email : `아이디 ${user.loginId}`}</p>
          <p className="mypage-sub mypage-date">{formatDate(user.createdAt)} 가입</p>
        </div>
      </section>

      {/* 활동 탭 */}
      <div className="mypage-tabs" role="tablist">
        {tabs.map((t) => (
          <button key={t.key} type="button" role="tab" aria-selected={tab === t.key}
            className={`mypage-tab${tab === t.key ? " is-active" : ""}`}
            onClick={() => setTab(t.key)}>
            {t.label}
          </button>
        ))}
      </div>
    
      {/* 마이 페이지 리스트 */}
      {tab === "reports" && <ReportList onOpenPost={onGoPost} onNotice={onNotice} />}
      {tab === "boards" && <BoardManager onNotice={onNotice} />}
      {!isAdminTab(tab) && (
      <ul className="mypage-list">
        {listError && <li className="mypage-empty">{listError}</li>}
        {!listError && items.length === 0 && (
          <li className="mypage-empty">아직 없어요.</li>
        )}

        {items.map((item, i) => (
          <li key={`${item.targetType}-${item.targetId}-${i}`}>
            <button type="button" className="mypage-item"
              onClick={() => item.targetType === "post" ? onGoPost(item.targetId) : onGoDetail(item.targetId)}>
              <span className="mypage-item-head">
                <span className="mypage-item-title">{item.title}</span>
                {item.rating != null && (
                  <span className="mypage-stars" aria-label={`별점 ${item.rating}점`}>
                    {"★".repeat(item.rating)}{"☆".repeat(5 - item.rating)}
                  </span>
                )}
              </span>
              <span className="mypage-item-sub">{item.sub}</span>
            </button>
          </li>
        ))}
      </ul>
      )}

      {!isAdminTab(tab) && items.length < total && (
        <button type="button" className="btn mypage-more" onClick={handleMore}>
          더 보기 ({items.length}/{total})
        </button>
      )}

      {/* UI-17 회원 정보 */}
      <h3 className="mypage-section-title">회원 정보</h3>

      <section className="mypage-box">
        <label className="mypage-label" htmlFor="mypageNickname">닉네임</label>
        <div className="mypage-row">
          <input id="mypageNickname" className="auth-input" value={nickname}
            onChange={(e) => setNickname(e.target.value)} />
          <button type="button" className="btn" onClick={handleNickname}
            disabled={nickname.trim() === user.username}>바꾸기</button>
        </div>
        {nicknameError && <p className="auth-error">{nicknameError}</p>}
      </section>

      {!isGoogle && (
        <section className="mypage-box">
          <p className="mypage-label">비밀번호 변경</p>
          <input type="password" className="auth-input" placeholder="현재 비밀번호"
            value={currentPassword} onChange={(e) => setCurrentPassword(e.target.value)}
            autoComplete="current-password" />
          <input type="password" className="auth-input" placeholder="새 비밀번호 (8자 이상 20자 이하)"
            value={newPassword} onChange={(e) => setNewPassword(e.target.value)}
            autoComplete="new-password" />
          <input type="password" className="auth-input" placeholder="새 비밀번호 확인"
            value={newPasswordConfirm} onChange={(e) => setNewPasswordConfirm(e.target.value)}
            autoComplete="new-password" />
          {newPasswordConfirm && newPassword !== newPasswordConfirm && (
            <p className="auth-error">새 비밀번호가 서로 달라요.</p>
          )}
          {passwordError && <p className="auth-error">{passwordError}</p>}
          <div className="mypage-actions">
            <button type="button" className="btn btn-primary" onClick={handlePassword}
              disabled={!canChangePassword}>비밀번호 바꾸기</button>
          </div>
        </section>
      )}

      <section className="mypage-box mypage-withdraw">
        <div>
          <p className="mypage-label">회원 탈퇴</p>
          <p className="mypage-sub">
            탈퇴하면 다시 로그인할 수 없어요. 등록한 책과 글은 남고 작성자는 '떠난 글벗'으로 보여요.
          </p>
        </div>
        <button type="button" className="btn mypage-withdraw-btn" onClick={() => setWithdrawOpen(true)}>
          탈퇴하기
        </button>
      </section>

      <WithdrawModal
        open={withdrawOpen}
        isGoogle={isGoogle}
        onConfirm={handleWithdraw}
        onCancel={() => setWithdrawOpen(false)}
      />
    </div>
  );
}

export default MyPage;