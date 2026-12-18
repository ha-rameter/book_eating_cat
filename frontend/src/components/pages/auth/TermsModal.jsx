import { useEffect, useRef, useState } from "react";

const ITEMS = [
  { key: "agreeTerms", label: "이용약관 동의", detail: "terms" },
  { key: "agreePrivacy", label: "개인정보 수집·이용 동의", detail: "privacy" },
  { key: "agreeAge", label: "만 14세 이상입니다" },
];

const EMPTY = { agreeTerms: false, agreePrivacy: false, agreeAge: false };

function TermsModal({ open, isGoogle, onAgree, onCancel }) {
  const [checked, setChecked] = useState(EMPTY);
  const [openDetail, setOpenDetail] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const dialogRef = useRef(null);

  const allChecked = ITEMS.every((item) => checked[item.key]);

  useEffect(() => {
    if (!open) return;
    setChecked(EMPTY);
    setOpenDetail("");
    setSubmitting(false);
    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    dialogRef.current?.querySelector("input")?.focus();

    function handleKeyDown(event) {
      if (event.key === "Escape") {
        onCancel();
        return;
      }
      if (event.key !== "Tab") return;
      const items = [...dialogRef.current.querySelectorAll("button:not(:disabled), input")];
      const first = items[0];
      const last = items[items.length - 1];
      if (event.shiftKey && document.activeElement === first) {
        event.preventDefault();
        last.focus();
      } else if (!event.shiftKey && document.activeElement === last) {
        event.preventDefault();
        first.focus();
      }
    }

    document.addEventListener("keydown", handleKeyDown);
    return () => {
      document.removeEventListener("keydown", handleKeyDown);
      document.body.style.overflow = previousOverflow;
    };
  }, [open, onCancel]);

  if (!open) return null;

  const toggleAll = () => {
    const next = !allChecked;
    setChecked({ agreeTerms: next, agreePrivacy: next, agreeAge: next });
  };

  const toggle = (key) => setChecked((prev) => ({ ...prev, [key]: !prev[key] }));

  const handleAgree = async () => {
    setSubmitting(true);
    try {
      await onAgree(checked);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="terms-modal-root">
      <button className="terms-modal-backdrop" type="button" aria-label="닫기" onClick={onCancel} tabIndex={-1} />
      <section className="terms-modal" ref={dialogRef} role="dialog" aria-modal="true" aria-labelledby="terms-modal-title">
        <h2 id="terms-modal-title">약관 동의</h2>
        <p className="terms-modal-sub">부글의 글벗이 되려면 아래 내용에 동의해 주세요.</p>

        <label className="terms-all">
          <input type="checkbox" checked={allChecked} onChange={toggleAll} />
          <span>전체 동의</span>
        </label>

        <ul className="terms-list">
          {ITEMS.map((item) => (
            <li key={item.key}>
              <div className="terms-row">
                <label className="terms-check">
                  <input type="checkbox" checked={checked[item.key]} onChange={() => toggle(item.key)} />
                  <span><strong className="terms-required">[필수]</strong> {item.label}</span>
                </label>
                {item.detail && (
                  <button type="button" className="terms-more" aria-expanded={openDetail === item.detail}
                    onClick={() => setOpenDetail(openDetail === item.detail ? "" : item.detail)}>
                    {openDetail === item.detail ? "접기" : "보기"}
                  </button>
                )}
              </div>
              {openDetail === "terms" && item.detail === "terms" && <TermsText />}
              {openDetail === "privacy" && item.detail === "privacy" && <PrivacyText isGoogle={isGoogle} />}
            </li>
          ))}
        </ul>

        <div className="terms-actions">
          <button type="button" className="btn" onClick={onCancel}>취소</button>
          <button type="button" className="btn btn-primary" disabled={!allChecked || submitting} onClick={handleAgree}>
            {isGoogle ? "동의하고 구글로 계속하기" : "동의하고 가입하기"}
          </button>
        </div>
      </section>
    </div>
  );
}

// 이용약관
function TermsText() {
  return (
    <div className="terms-detail">
      <p><strong>제1조 (목적)</strong> 이 약관은 부글(이하 "서비스")의 이용 조건과 절차, 이용자와 운영자의 권리·의무를 정합니다.</p>
      <p><strong>제2조 (서비스 내용)</strong> 서비스는 도서 등록·조회, AI 표지 생성, 좋아요·별점·리뷰, 게시판 기능을 제공합니다.</p>
      <p><strong>제3조 (이용자의 의무)</strong> 이용자는 타인의 정보를 도용하거나, 저작권 등 타인의 권리를 침해하거나, 법령에 어긋나는 글을 올려서는 안 됩니다.</p>
      <p><strong>제4조 (게시물)</strong> 이용자가 올린 글과 표지의 책임은 작성자에게 있으며, 운영자는 약관에 어긋나는 게시물을 삭제할 수 있습니다.</p>
      <p><strong>제5조 (탈퇴)</strong> 이용자는 언제든 마이페이지에서 탈퇴할 수 있습니다. 탈퇴 후 작성한 글은 남고 작성자는 '떠난 글벗'으로 표시됩니다.</p>
      <p><strong>제6조 (서비스의 성격)</strong> 이 서비스는 교육 과정에서 만든 비상업 프로젝트로, 예고 없이 중단되거나 데이터가 초기화될 수 있습니다.</p>
    </div>
  );
}

// 개인정보 수집·이용 동의 (개인정보 보호법 제15조 제2항의 4가지 고지 사항)
function PrivacyText({ isGoogle }) {
  return (
    <div className="terms-detail">
      <table className="terms-table">
        <tbody>
          <tr><th>수집 목적</th><td>회원 식별, 로그인 유지, 글·리뷰 작성자 표시</td></tr>
          <tr>
            <th>수집 항목</th>
            <td>{isGoogle ? "구글 계정 이메일, 이름, 구글 고유 식별값" : "아이디, 비밀번호(암호화 저장), 닉네임"}</td>
          </tr>
          <tr><th>보유 기간</th><td>회원 탈퇴 시까지. 탈퇴하면 아이디·이메일·비밀번호를 지체 없이 파기합니다.</td></tr>
          <tr><th>거부 권리</th><td>동의를 거부할 수 있습니다. 다만 거부하면 회원가입을 할 수 없고, 로그인 없이 둘러보기만 가능합니다.</td></tr>
        </tbody>
      </table>
    </div>
  );
}

export default TermsModal;