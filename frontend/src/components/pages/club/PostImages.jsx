import { useEffect, useState } from 'react';

function Chevron({ direction }) {
  return (
    <svg viewBox="0 0 24 24" width="20" height="20" aria-hidden="true">
      <path
        d={direction === 'prev' ? 'M15 5l-7 7 7 7' : 'M9 5l7 7-7 7'}
        fill="none"
        stroke="currentColor"
        strokeWidth="2"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
    </svg>
  );
}

function PostImages({ images }) {
  const [index, setIndex] = useState(0);

  useEffect(() => {
    setIndex(0);
  }, [images]);

  if (!images || images.length === 0) return null;
  const last = images.length - 1;

  return (
    <figure className="post-images" aria-label="첨부 사진">
      <div className="post-images-frame">
        <img src={images[index]} alt={`첨부 사진 ${index + 1} / ${images.length}`} />
        {images.length > 1 && (
          <>
            <span className="post-images-count">{index + 1} / {images.length}</span>
            <button type="button" className="post-images-arrow is-prev" aria-label="이전 사진"
              onClick={() => setIndex(index === 0 ? last : index - 1)}>
              <Chevron direction="prev" />
            </button>
            <button type="button" className="post-images-arrow is-next" aria-label="다음 사진"
              onClick={() => setIndex(index === last ? 0 : index + 1)}>
              <Chevron direction="next" />
            </button>
          </>
        )}
      </div>
      {images.length > 1 && (
        <figcaption className="post-images-dots">
          {images.map((src, i) => (
            <button key={src} type="button" className={`post-images-dot${i === index ? ' is-current' : ''}`}
              aria-label={`${i + 1}번째 사진 보기`} aria-current={i === index} onClick={() => setIndex(i)} />
          ))}
        </figcaption>
      )}
    </figure>
  );
}

export default PostImages;
