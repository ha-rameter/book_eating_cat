import './Skeleton.css';

function LoadingRegion({ label, className = '', children }) {
  return <div className={className} role="status" aria-label={label} aria-busy="true">{children}</div>;
}

function Line({ width = '100%', className = '' }) {
  return <span className={`skeleton-line ${className}`} style={{ width }} aria-hidden="true" />;
}

export function BookGridSkeleton({ count = 5, label = '도서를 불러오는 중이에요' }) {
  return (
    <LoadingRegion label={label} className="grid skeleton-book-grid">
      {Array.from({ length: count }, (_, index) => (
        <div className="skeleton-book" key={index} aria-hidden="true">
          <div className="skeleton-cover skeleton-shimmer" />
          <div className="skeleton-book-copy">
            <Line width="78%" />
            <Line width="52%" />
            <Line width="64%" />
            <Line width="38%" />
          </div>
        </div>
      ))}
    </LoadingRegion>
  );
}

export function BookCarouselSkeleton() {
  return (
    <LoadingRegion label="인기 도서를 불러오는 중이에요" className="carousel skeleton-carousel">
      <div className="carousel-view">
        <div className="carousel-track">
          {Array.from({ length: 5 }, (_, index) => (
            <div className="carousel-item skeleton-book" key={index} aria-hidden="true">
              <div className="skeleton-cover skeleton-shimmer" />
              <div className="skeleton-book-copy"><Line width="80%" /><Line width="55%" /><Line width="65%" /></div>
            </div>
          ))}
        </div>
      </div>
    </LoadingRegion>
  );
}

export function GallerySkeleton() {
  return (
    <LoadingRegion label="이야기를 불러오는 중이에요" className="gallery skeleton-gallery">
      {Array.from({ length: 6 }, (_, index) => (
        <div key={index} aria-hidden="true">
          <div className="gallery-visual skeleton-shimmer" />
          <div className="gallery-body"><Line width="35%" /><Line width="75%" /><Line width="90%" /><Line width="58%" /></div>
        </div>
      ))}
    </LoadingRegion>
  );
}

export function PostListSkeleton({ count = 4, label = '이야기를 불러오는 중이에요' }) {
  return (
    <LoadingRegion label={label} className="post-list skeleton-post-list">
      {Array.from({ length: count }, (_, index) => (
        <div className="skeleton-post-row" key={index} aria-hidden="true">
          <div className="skeleton-post-main"><Line width="70%" /><Line width="45%" /></div>
          <Line width="90px" />
        </div>
      ))}
    </LoadingRegion>
  );
}

export function BookDetailSkeleton() {
  return (
    <LoadingRegion label="도서 정보를 불러오는 중이에요" className="detail skeleton-detail">
      <div className="skeleton-detail-nav"><Line width="36%" /><Line width="120px" /></div>
      <div className="detail-layout">
        <div className="skeleton-detail-cover skeleton-shimmer" aria-hidden="true" />
        <div className="skeleton-detail-copy" aria-hidden="true">
          <Line width="75%" /><Line width="48%" /><Line width="40%" />
          <div className="skeleton-detail-space" />
          <Line width="65%" /><Line /><Line width="92%" /><Line width="82%" />
          <div className="skeleton-detail-space" />
          <Line width="100%" className="skeleton-block" />
        </div>
      </div>
    </LoadingRegion>
  );
}

export function PostDetailSkeleton() {
  return (
    <LoadingRegion label="이야기를 불러오는 중이에요" className="post-detail skeleton-post-detail">
      <div className="post-detail-head"><Line width="28%" /><Line width="72%" /><Line width="40%" /></div>
      <div className="skeleton-post-body"><Line /><Line width="94%" /><Line width="85%" /><Line width="66%" /></div>
      <Line width="30%" />
    </LoadingRegion>
  );
}

export function WriterSkeleton() {
  return (
    <LoadingRegion label="서재를 불러오는 중이에요" className="writer-page skeleton-writer">
      <div className="writer-head"><div><Line width="90px" /><Line width="220px" /><Line width="160px" /><Line width="280px" /></div></div>
      <div className="writer-tabs"><Line width="70px" /><Line width="70px" /></div>
      <BookGridSkeleton count={5} />
    </LoadingRegion>
  );
}

export function CommentsSkeleton() {
  return (
    <LoadingRegion label="덧글을 불러오는 중이에요" className="skeleton-comments">
      {Array.from({ length: 2 }, (_, index) => (
        <div className="skeleton-comment-row" key={index} aria-hidden="true"><Line width="35%" /><Line width="88%" /><Line width="60%" /></div>
      ))}
    </LoadingRegion>
  );
}
