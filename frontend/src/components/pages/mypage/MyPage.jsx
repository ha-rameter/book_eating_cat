import { useEffect, useState } from "react";
import { changeNickname, changePassword, getMyBooks, withdraw } from "../../../authApi";
import WithdrawModal from "./WithdrawModal";
import "./MyPage.css";

const TABS = [
  { key: "books", label: "등록한 책" },
  { key: "likes", label: "좋아요한 책" },
  { key: "ratings", label: "내 별점" },
  { key: "reviews", label: "내 리뷰" },
  { key: "posts", label: "내 글" },
  { key: "comments", label: "내 댓글" },
];

function formatDate(value) {
  if (!value) return "";
  return new Date(value).toLocaleDateString("ko-KR");
}

function MyPage({ user, onUserChange, onGoDetail, onWithdrawn, onNotice }) {
  const isGoogle = user.provider === "GOOGLE";

  // 활동 탭
  const [tab, setTab] = useState("books");
  const [myBooks, setMyBooks] = useState([]);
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
    if (tab !== "books") return;
    getMyBooks()
      .then((books) => { setMyBooks(books); setListError(""); })
      .catch((err) => setListError(err.message));
  }, [tab]);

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

  return (
    <div className="mypage">
      {/* ② 프로필 카드 */}
      <section className="mypage-profile">
        <div className="mypage-avatar" aria-hidden="true">{user.username.charAt(0)}</div>
        <div>
          <h2 className="mypage-name">{user.username}</h2>
          <p className="mypage-sub">{isGoogle ? user.email : `아이디 ${user.loginId}`}</p>
          <p className="mypage-sub mypage-date">{formatDate(user.createdAt)} 가입</p>
        </div>
      </section>

      {/* ③ 활동 탭 */}
      <div className="mypage-tabs" role="tablist">
        {TABS.map((t) => (
          <button key={t.key} type="button" role="tab" aria-selected={tab === t.key}
            className={`mypage-tab${tab === t.key ? " is-active" : ""}`}
            onClick={() => setTab(t.key)}>
            {t.label}
          </button>
        ))}
      </div>

      {/* ④ 활동 목록 */}
      <ul className="mypage-list">
        {tab !== "books" && <li className="mypage-empty">준비 중이에요.</li>}
        {tab === "books" && listError && <li className="mypage-empty">{listError}</li>}
        {tab === "books" && !listError && myBooks.length === 0 && (
          <li className="mypage-empty">아직 등록한 책이 없어요.</li>
        )}
        {tab === "books" && myBooks.map((book) => (
          <li key={book.id}>
            <button type="button" className="mypage-item" onClick={() => onGoDetail(book.id)}>
              <span className="mypage-item-title">{book.title}</span>
              <span className="mypage-item-sub">{book.author}</span>
            </button>
          </li>
        ))}
      </ul>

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