import { useEffect, useState } from "react";

function WithdrawModal({ open, isGoogle, onConfirm, onCancel }) {
  const [value, setValue] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    if (open) { setValue(""); setError(""); }
  }, [open]);

  if (!open) return null;

  async function handleConfirm() {
    setError("");
    if (!value.trim()) {
      setError(isGoogle ? "닉네임을 입력해 주세요." : "비밀번호를 입력해 주세요.");
      return;
    }
    try {
      await onConfirm(value);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="confirm-modal-root">
      <button className="confirm-modal-backdrop" type="button" aria-label="닫기"
        onClick={onCancel} tabIndex={-1} />
      <section className="confirm-modal" role="alertdialog" aria-modal="true"
        aria-labelledby="withdraw-modal-title">
        <h2 id="withdraw-modal-title">정말 떠나시나요?</h2>
        <p>{isGoogle ? "확인을 위해 닉네임을 입력해 주세요." : "확인을 위해 비밀번호를 입력해 주세요."}</p>
        <input
          className="auth-input withdraw-input"
          type={isGoogle ? "text" : "password"}
          placeholder={isGoogle ? "닉네임" : "비밀번호"}
          value={value}
          onChange={(e) => setValue(e.target.value)}
          autoFocus
        />
        {error && <p className="auth-error">{error}</p>}
        <div className="confirm-modal-actions">
          <button className="btn" type="button" onClick={onCancel}>취소</button>
          <button className="btn btn-danger-fill" type="button" onClick={handleConfirm}>탈퇴하기</button>
        </div>
      </section>
    </div>
  );
}

export default WithdrawModal;