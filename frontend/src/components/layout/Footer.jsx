const PRIVACY_URL = 'https://aivle.edu.kt.co.kr/home/main/privateMain';
const TERMS_URL = 'https://aivle.edu.kt.co.kr/home/main/policySvcMain';

function openPolicy(event, url, name) {
  event.preventDefault();
  const width = 760;
  const height = 820;
  const left = window.screenX + (window.outerWidth - width) / 2;
  const top = window.screenY + (window.outerHeight - height) / 2;
  const popup = window.open(
    url,
    name,
    `width=${width},height=${height},left=${left},top=${top},scrollbars=yes,resizable=yes`
  );
  if (popup) {
    popup.focus();
  } else {
    window.open(url, '_blank', 'noopener');
  }
}

function Footer() {
  return (
    <footer className="site-footer">
      <div className="site-footer-inner">
        <nav className="site-footer-links" aria-label="약관">
          <a href={PRIVACY_URL} onClick={(event) => openPolicy(event, PRIVACY_URL, 'privacy')}>
            <strong>개인정보 처리방침</strong>
          </a>
          <a href={TERMS_URL} onClick={(event) => openPolicy(event, TERMS_URL, 'terms')}>
            이용약관
          </a>
        </nav>
        <p className="site-footer-company">KT 에이블스쿨 AI 트랙 미니프로젝트 3반 9조</p>
        <p className="site-footer-company">교육용 비상업 프로젝트입니다.</p>
        <p className="site-footer-copy">© 2026 Boogle 팀</p>
      </div>
    </footer>
  );
}

export default Footer;
