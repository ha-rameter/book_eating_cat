function NotFound({ onGoHome }) {
  return (
    <section className="not-found">
      <p className="not-found-code">404</p>
      <h1>길을 잃은 것 같아요</h1>
      <p>찾으시는 페이지가 없거나 주소가 바뀌었어요.</p>
      <button type="button" className="btn btn-primary" onClick={onGoHome}>
        처음 화면으로
      </button>
    </section>
  );
}

export default NotFound;
