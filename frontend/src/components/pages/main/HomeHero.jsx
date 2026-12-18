import { useEffect, useRef, useState } from "react";
import "./HomeHero.css";

export default function HomeHero({ disabled }) {
  const heroRef = useRef(null);
  const videoRef = useRef(null);
  const movingRef = useRef(false);
  const timerRef = useRef(null);
  const [paused, setPaused] = useState(false);

  function explore(focus = false) {
    const content = document.getElementById("main-content");
    if (!content || movingRef.current) return;
    movingRef.current = true;
    const reduced = window.matchMedia(
      "(prefers-reduced-motion: reduce)",
    ).matches;
    content.scrollIntoView({
      behavior: reduced ? "instant" : "smooth",
      block: "start",
    });
    if (focus) content.focus({ preventScroll: true });
    timerRef.current = window.setTimeout(() => {
      movingRef.current = false;
    }, 1100);
  }

  useEffect(() => {
    const hero = heroRef.current;
    let touchY = null;
    function onWheel(event) {
      if (disabled || event.ctrlKey) return;
      if (movingRef.current) {
        event.preventDefault();
        return;
      }
      if (
        hero.getBoundingClientRect().bottom > 1 &&
        event.deltaY > 0 &&
        Math.abs(event.deltaY) > Math.abs(event.deltaX)
      ) {
        event.preventDefault();
        explore();
      }
    }
    function onTouchStart(event) {
      touchY = event.touches[0]?.clientY ?? null;
    }
    function onTouchMove(event) {
      if (disabled) return;
      if (movingRef.current) {
        event.preventDefault();
        return;
      }
      if (
        touchY !== null &&
        touchY - event.touches[0].clientY > 18 &&
        hero.contains(event.target)
      ) {
        event.preventDefault();
        explore();
        touchY = null;
      }
    }
    window.addEventListener("wheel", onWheel, { passive: false });
    window.addEventListener("touchstart", onTouchStart, { passive: true });
    window.addEventListener("touchmove", onTouchMove, { passive: false });
    return () => {
      window.removeEventListener("wheel", onWheel);
      window.removeEventListener("touchstart", onTouchStart);
      window.removeEventListener("touchmove", onTouchMove);
      window.clearTimeout(timerRef.current);
      movingRef.current = false;
    };
  }, [disabled]);

  useEffect(() => {
    const video = videoRef.current;
    const preference = window.matchMedia("(prefers-reduced-motion: reduce)");
    let visible = true;
    function syncPlayback() {
      if (paused || preference.matches || !visible || document.hidden)
        video.pause();
      else video.play().catch(() => {});
    }
    const observer = new IntersectionObserver(([entry]) => {
      visible = entry.isIntersecting;
      syncPlayback();
    });
    observer.observe(heroRef.current);
    preference.addEventListener("change", syncPlayback);
    document.addEventListener("visibilitychange", syncPlayback);
    syncPlayback();
    return () => {
      observer.disconnect();
      preference.removeEventListener("change", syncPlayback);
      document.removeEventListener("visibilitychange", syncPlayback);
    };
  }, [paused]);

  return (
    <section className="home-hero" ref={heroRef} aria-labelledby="hero-title">
      <video
        className="home-hero-video"
        ref={videoRef}
        muted
        loop
        playsInline
        preload="auto"
        aria-hidden="true"
      >
        <source src="/wallpaper.m4v" type="video/mp4" />
      </video>
      <div className="home-hero-shade" />
      <div className="home-hero-copy">
        <p className="home-hero-eyebrow">당신의 이야기가 머무는 곳, 부글</p>
        <h1 id="hero-title">
          나의 이야기를,
          <br />
          다른 이들과 함께.
        </h1>
        <p className="home-hero-description">
          홀로 간직하고 있던 당신의 이야기, 이제 시작합니다.
        </p>
      </div>
      <button
        className="home-hero-explore"
        type="button"
        onClick={() => explore(true)}
      >
        <span>글 둘러보기</span>
        <span className="home-hero-arrow" aria-hidden="true">
          ↓
        </span>
      </button>
      <button
        className="home-hero-playback"
        type="button"
        aria-pressed={paused}
        onClick={() => setPaused(!paused)}
      >
        {paused ? "영상 재생" : "영상 일시정지"}
      </button>
    </section>
  );
}
