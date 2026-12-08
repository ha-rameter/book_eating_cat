
import { useEffect, useState } from 'react';

// 좋아요 버튼 (API-10)
function LikeButton({ likeCount, liked: initialLiked, onLike }) {
  const [liked, setLiked] = useState(Boolean(initialLiked));
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    setLiked(Boolean(initialLiked));
  }, [initialLiked]);

  const handleClick = async (event) => {
    event.stopPropagation();

    if (saving || !onLike) return;

    const nextLiked = !liked;
    setSaving(true);

    try {
      const saved = await onLike(nextLiked);
      if (saved !== false) {
        setLiked(nextLiked);
      }
    } catch (err) {
      console.error('좋아요 저장 오류:', err);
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
        disabled={saving || !onLike}
        aria-pressed={liked}
      >
        ♥ 좋아요 {likeCount ?? 0}
      </button>
    </div>
  );
}

export default LikeButton;
