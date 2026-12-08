import { useEffect, useState } from 'react';

// 좋아요 버튼 (API-10)
function LikeButton({ likeCount, liked: initialLiked, onLike }) {
  const [liked, setLiked] = useState(Boolean(initialLiked));
  const [count, setCount] = useState(likeCount ?? 0);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    setLiked(Boolean(initialLiked));
  }, [initialLiked]);

  useEffect(() => {
    setCount(likeCount ?? 0);
  }, [likeCount]);

  const handleClick = async (event) => {
    event.stopPropagation();

    if (saving || !onLike) return;

    const previousLiked = liked;
    const previousCount = count;
    const nextLiked = !liked;
    setLiked(nextLiked);
    setCount(Math.max(0, previousCount + (nextLiked ? 1 : -1)));
    setSaving(true);

    try {
      const saved = await onLike(nextLiked);
      if (!saved) {
        setLiked(previousLiked);
        setCount(previousCount);
      }
    } catch (err) {
      console.error('좋아요 저장 오류:', err);
      setLiked(previousLiked);
      setCount(previousCount);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="like-btn">
      <button
        type="button"
        className={`btn detail-like-button ${liked ? 'liked' : ''}`}
        onClick={handleClick}
        disabled={!onLike}
        aria-pressed={liked}
        aria-busy={saving}
      >
        ♥ 좋아요 {count}
      </button>
    </div>
  );
}

export default LikeButton;
