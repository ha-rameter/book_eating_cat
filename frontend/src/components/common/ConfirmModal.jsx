import { useEffect, useRef } from "react";

function ConfirmModal({ open, title, message, confirmText, danger, onConfirm, onCancel }) {
  const dialogRef = useRef(null);
  const cancelRef = useRef(null);

  useEffect(() => {
    if (!open) return;
    const previousFocus = document.activeElement;
    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    cancelRef.current?.focus();

    function handleKeyDown(event) {
      if (event.key === "Escape") {
        onCancel();
        return;
      }
      if (event.key !== "Tab") return;
      const items = [...dialogRef.current.querySelectorAll("button:not(:disabled)")];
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
      previousFocus?.focus?.();
    };
  }, [open, onCancel]);

  if (!open) return null;

  return (
    <div className="confirm-modal-root">
      <button
        className="confirm-modal-backdrop"
        type="button"
        aria-label="닫기"
        onClick={onCancel}
        tabIndex={-1}
      />
      <section
        className="confirm-modal"
        ref={dialogRef}
        role="alertdialog"
        aria-modal="true"
        aria-labelledby="confirm-modal-title"
        aria-describedby={message ? "confirm-modal-message" : undefined}
      >
        <h2 id="confirm-modal-title">{title}</h2>
        {message && <p id="confirm-modal-message">{message}</p>}
        <div className="confirm-modal-actions">
          <button className="btn" ref={cancelRef} type="button" onClick={onCancel}>
            취소
          </button>
          <button
            className={danger ? "btn btn-danger-fill" : "btn btn-primary"}
            type="button"
            onClick={onConfirm}
          >
            {confirmText || "확인"}
          </button>
        </div>
      </section>
    </div>
  );
}

export default ConfirmModal;
