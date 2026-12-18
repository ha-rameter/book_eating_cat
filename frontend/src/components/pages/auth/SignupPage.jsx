import { useState, useCallback } from "react";
import "./Auth.css";
import { GOOGLE_LOGIN_URL, checkLoginId, signup } from "../../../authApi";
import TermsModal from "./TermsModal";

const LOGIN_ID_RULE = /^[a-zA-Z0-9]{4,20}$/;

function SignupPage({ onSignupSuccess, onGoLogin, onGoHome }) {
  const [loginId, setLoginId] = useState("");
  const [password, setPassword] = useState("");
  const [passwordConfirm, setPasswordConfirm] = useState("");
  const [username, setUsername] = useState("");

  // 중복 확인을 통과한 아이디 (아이디를 바꾸면 다시 확인해야 함)
  const [checkedId, setCheckedId] = useState("");
  const [idMessage, setIdMessage] = useState({ type: "", text: "" });
  const [error, setError] = useState("");
  const [termsFor, setTermsFor] = useState("");
  const closeTerms = useCallback(() => setTermsFor(""), []);

  const handleLoginIdChange = (e) => {
    setLoginId(e.target.value);
    setCheckedId("");
    setIdMessage({ type: "", text: "" });
  };

  const handleCheckId = async () => {
    if (!LOGIN_ID_RULE.test(loginId)) {
      setIdMessage({ type: "error", text: "아이디는 영문 소문자와 숫자 4~20자예요." });
      return;
    }
    try {
      const available = await checkLoginId(loginId);
      if (available) {
        setCheckedId(loginId);
        setIdMessage({ type: "success", text: "사용할 수 있는 아이디예요." });
      } else {
        setIdMessage({ type: "error", text: "이미 사용 중인 아이디예요." });
      }
    } catch (err) {
      setIdMessage({ type: "error", text: err.message });
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");

    if (checkedId !== loginId) {
      setError("아이디 중복 확인을 해 주세요.");
      return;
    }
    if (password.length < 8 || password.length > 20) {
      setError("비밀번호는 8~20자예요.");
      return;
    }
    if (password !== passwordConfirm) {
      setError("비밀번호가 서로 달라요.");
      return;
    }
    const name = username.trim();
    if (name.length < 2 || name.length > 20) {
      setError("닉네임은 2~20자예요.");
      return;
    }

    setTermsFor("local");

  };

    // 약관 동의
  const handleAgree = async (agreements) => {
    if (termsFor === "google") {
      window.location.href = GOOGLE_LOGIN_URL;
      return;
    }
    try {
      await signup(loginId, password, username.trim(), agreements);
      setTermsFor("");
      onSignupSuccess();
    } catch (err) {
      setTermsFor("");
      setError(err.message);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <h2 className="auth-title">글벗 되기</h2>
        <p className="auth-subtitle">부글의 글벗이 되어 이야기를 나눠 보세요.</p>

        <form className="auth-form" onSubmit={handleSubmit}>
          <label className="auth-label" htmlFor="signupLoginId">아이디</label>
          <div className="auth-row">
            <input id="signupLoginId" className="auth-input" value={loginId}
              onChange={handleLoginIdChange}
              placeholder="영문 소문자, 숫자 4~20자" autoComplete="username" />
            <button type="button" className="btn auth-check" onClick={handleCheckId}>중복 확인</button>
          </div>
          {idMessage.text && (
            <p className={idMessage.type === "success" ? "auth-ok" : "auth-error"}>{idMessage.text}</p>
          )}

          <label className="auth-label" htmlFor="signupPassword">비밀번호</label>
          <input id="signupPassword" type="password" className="auth-input" value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder="8~20자" autoComplete="new-password" />

          <label className="auth-label" htmlFor="signupPasswordConfirm">비밀번호 확인</label>
          <input id="signupPasswordConfirm" type="password" className="auth-input" value={passwordConfirm}
            onChange={(e) => setPasswordConfirm(e.target.value)} autoComplete="new-password" />

          <label className="auth-label" htmlFor="signupUsername">닉네임</label>
          <input id="signupUsername" className="auth-input" value={username}
            onChange={(e) => setUsername(e.target.value)}
            placeholder="2~20자" autoComplete="nickname" />

          {error && <p className="auth-error">{error}</p>}
          <button type="submit" className="btn btn-primary auth-submit">가입하기</button>
        </form>

        <div className="auth-divider"><span>또는</span></div>

        <button type="button" className="btn-google" onClick={() => setTermsFor("google")}>
          <span className="btn-google-logo" aria-hidden="true" />
          Google 계정으로 가입하기
        </button>

        <div className="auth-links">
          <button type="button" className="auth-link" onClick={onGoLogin}>이미 계정이 있어요</button>
          <button type="button" className="auth-link" onClick={onGoHome}>홈으로</button>
        </div>
      </div>

      <TermsModal
        open={termsFor !== ""}
        isGoogle={termsFor === "google"}
        onAgree={handleAgree}
        onCancel={closeTerms}
      />

    </div>
  );
}

export default SignupPage;