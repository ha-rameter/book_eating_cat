export const BACKEND_URL = "http://localhost:8080";
export const GOOGLE_LOGIN_URL = `${BACKEND_URL}/oauth2/authorization/google`;

// 내 정보
export async function getMe() {
    const res = await fetch("/auth/me");
    if (res.status === 401) return null;
    if (!res.ok) throw new Error("로그인 정보를 불러오지 못했습니다.");
    return res.json();
}

// 로그아웃
export async function logout() {
    const res = await fetch("/auth/logout", { method: "POST" });
    if (!res.ok) throw new Error("로그아웃에 실패했습니다.");
}

// 임시(로그인 id, pw)
export async function login(loginId, password) {
    const res = await fetch("/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        credentials: "include",
        body: JSON.stringify({ loginId, password }),
    });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
        if (res.status === 401) throw new Error("아이디 또는 비밀번호가 맞지 않아요.");
        if (res.status === 400) throw new Error(data.message || "입력값을 다시 확인해 주세요.");
        throw new Error("로그인 중 문제가 생겼어요. 잠시 후 다시 시도해 주세요.");
    }
    return data;
}

// 아이디 중복 확인
export async function checkLoginId(loginId) {
  const res = await fetch(`/auth/check-login-id?loginId=${encodeURIComponent(loginId)}`);
  if (!res.ok) throw new Error("아이디를 확인하지 못했어요. 잠시 후 다시 시도해 주세요.");
  const data = await res.json();
  return data.available;
}

// 회원가입
export async function signup(loginId, password, username) {
  const res = await fetch("/auth/signup", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ loginId, password, username }),
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    if (res.status === 400 || res.status === 409) {
      throw new Error(data.message || "입력값을 다시 확인해 주세요.");
    }
    throw new Error("가입 중 문제가 생겼어요. 잠시 후 다시 시도해 주세요.");
  }
  return data;
}