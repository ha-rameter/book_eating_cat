import { useEffect, useRef } from "react";

function ServiceGuideModal({ onClose }) {
  const dialogRef = useRef(null);
  const closeRef = useRef(null);

  useEffect(() => {
    const previousOverflow = document.body.style.overflow;
    const previousPaddingRight = document.body.style.paddingRight;
    const scrollbarWidth =
      window.innerWidth - document.documentElement.clientWidth;
    if (scrollbarWidth > 0) {
      const currentPadding =
        parseFloat(getComputedStyle(document.body).paddingRight) || 0;
      document.body.style.paddingRight = `${currentPadding + scrollbarWidth}px`;
    }
    document.body.style.overflow = "hidden";
    closeRef.current?.focus();

    function handleKeyDown(event) {
      if (event.key === "Escape") {
        onClose();
        return;
      }
      if (event.key !== "Tab") return;
      const items = [
        ...dialogRef.current.querySelectorAll("button:not(:disabled), a[href]"),
      ];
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
      document.body.style.paddingRight = previousPaddingRight;
      document.querySelector(".site-header-menu")?.focus();
    };
  }, [onClose]);

  return (
    <div className="guide-modal-root">
      <button
        className="guide-modal-backdrop"
        type="button"
        aria-label="이용 안내 닫기"
        onClick={onClose}
        tabIndex={-1}
      />
      <section
        className="guide-modal"
        ref={dialogRef}
        role="dialog"
        aria-modal="true"
        aria-labelledby="guide-modal-title"
      >
        <div className="guide-modal-heading">
          <div>
            <p className="guide-modal-kicker">부글</p>
            <h2 id="guide-modal-title">이용 안내</h2>
          </div>
          <button
            className="guide-modal-close"
            ref={closeRef}
            type="button"
            aria-label="이용 안내 닫기"
            onClick={onClose}
          >
            ×
          </button>
        </div>
        <div className="guide-modal-content">
          <section>
            <h3>책 둘러보기</h3>
            <p>
              인기 있는 책과 새로 등록된 책을 살펴보세요. 제목이나 저자 이름으로
              찾거나, 관심 있는 구분과 장르를 골라 볼 수 있어요. 로그인하면
              취향에 맞춘 책과 구독한 독자의 새 책도 홈에서 보여 드려요.
            </p>
          </section>
          <section>
            <h3>책 등록하고 표지 만들기</h3>
            <p>
              ‘새 도서 등록’을 눌러 제목, 저자, 책 내용을 적어 주세요. ‘AI 표지
              2개 만들기’를 누르면 내용을 바탕으로 표지 두 장을 그려 드려요.
              마음에 드는 표지를 고르거나 표지 없이 등록해도 되고, 나중에
              ‘수정’에서 표지를 바꿀 수 있어요.
            </p>
          </section>
          <section>
            <h3>책에 마음 남기기</h3>
            <p>
              책을 열어 좋아요를 누르고 별점과 리뷰를 남겨 보세요. ‘링크 복사’로
              책을 친구에게 보내거나 ‘표지 다운로드’로 표지를 저장할 수 있어요.
              내가 등록한 책은 ‘수정’과 ‘삭제’로 관리해요.
            </p>
          </section>
          <section>
            <h3>북적북적에서 이야기 나누기</h3>
            <p>
              교감, 도서 추천, 독후감 게시판에 이야기를 남겨 보세요. 도서 추천과
              독후감은 이야기할 책을 골라야 하고, 사진은 다섯 장까지 올릴 수
              있어요. 쓰던 글은 자동으로 저장돼서 다시 들어오면 ‘이어 쓰기’로
              이어서 쓸 수 있어요. 마음에 드는 이야기에는 좋아요와 덧글을,
              불편한 이야기는 ‘신고’로 알려 주세요.
            </p>
          </section>
          <section>
            <h3>독자 서재와 구독</h3>
            <p>
              글쓴이 이름을 누르면 그 독자의 서재로 가요. 등록한 책과 남긴
              이야기를 모아 볼 수 있고, ‘구독하기’를 누르면 새 책과 이야기가
              올라올 때 알려 드려요.
            </p>
          </section>
          <section>
            <h3>알림과 마이페이지</h3>
            <p>
              좋아요, 리뷰, 덧글, 구독 소식은 위쪽 종 아이콘에서 확인해요.
              마이페이지에서는 내가 등록한 책, 좋아요, 별점, 리뷰, 글, 덧글을 한
              곳에서 보고 닉네임과 비밀번호를 바꿀 수 있어요.
            </p>
          </section>
          <section>
            <h3>앱처럼 쓰기</h3>
            <p>
              크롬 주소창의 설치 버튼이나 휴대폰 브라우저의 ‘홈 화면에 추가’를
              누르면 부글을 앱처럼 바로 열 수 있어요.
            </p>
          </section>
        </div>
        <div className="guide-modal-footer">
          <button className="btn btn-primary" type="button" onClick={onClose}>
            확인
          </button>
        </div>
      </section>
    </div>
  );
}

export default ServiceGuideModal;
