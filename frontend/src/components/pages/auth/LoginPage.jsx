import { useState } from "react";
import { GOOGLE_LOGIN_URL, login } from "../../../authApi";
import "./Auth.css";

function LoginPage({ onLoginSuccess, onGoSignup, onGoHome }) {
  const [loginId, setLoginId] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    if (!/^[a-z0-9]{4,20}$/.test(loginId)) {
      setError("아이디는 영문 소문자와 숫자 4~20자예요.");
      return;
    }
    if (!password) {
      setError("비밀번호를 입력해 주세요.");
      return;
    }
    try {
      const member = await login(loginId, password);
      onLoginSuccess(member);
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <h2 className="auth-title">로그인</h2>
        <p className="auth-subtitle">다시 만나서 반가워요.</p>

        <form className="auth-form" onSubmit={handleSubmit}>
          <label className="auth-label" htmlFor="loginId">아이디</label>
          <input id="loginId" className="auth-input" value={loginId}
            onChange={(e) => setLoginId(e.target.value)}
            placeholder="영문 소문자, 숫자 4~20자" autoComplete="username" />

          <label className="auth-label" htmlFor="password">비밀번호</label>
          <input id="password" type="password" className="auth-input" value={password}
            onChange={(e) => setPassword(e.target.value)} autoComplete="current-password" />

          {error && <p className="auth-error">{error}</p>}
          <button type="submit" className="btn btn-primary auth-submit">로그인</button>
        </form>

        <div className="auth-divider"><span>또는</span></div>

        <a className="btn-google" href={GOOGLE_LOGIN_URL}>
          <span className="btn-google-logo" aria-hidden="true" />
          Google 계정으로 로그인
        </a>

        <div className="auth-links">
          <button type="button" className="auth-link" onClick={onGoSignup}>아직 계정이 없어요</button>
          <button type="button" className="auth-link" onClick={onGoHome}>홈으로</button>
        </div>
      </div>
    </div>
  );
}

export default LoginPage;