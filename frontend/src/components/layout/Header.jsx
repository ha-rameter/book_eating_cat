import { SERVICE_NAME } from '../../constants';
import NotificationBell from './NotificationBell';

function Header({ onMenuOpen, onGoHome, onGoRegister, user, onGoLogin, onLogout, onGoMyPage, onOpenLink }) {
  return (
    <header className="site-header">
      <div className="site-header-inner">
        <button className="site-header-menu" type="button" onClick={onMenuOpen} aria-label="전체 메뉴 열기">
          <span aria-hidden="true">☰</span>
        </button>
        <button className="site-brand" type="button" onClick={onGoHome} aria-label={`${SERVICE_NAME} 홈으로 이동`}>
          <span className="site-brand-name" aria-hidden="true">
            <span className="site-brand-light">부</span><span className="site-brand-strong">글</span>
          </span>
        </button>
        <div className="site-header-actions">
          {user ? (
            <>
              <NotificationBell key={user.id} onOpenLink={onOpenLink} />
              <button className="site-header-user" type="button" onClick={onGoMyPage}>{user.username}님</button>
              <button className="btn" type="button" onClick={onLogout}>로그아웃</button>
            </>
          ) : (
            <button className="btn" type="button" onClick={onGoLogin}>로그인</button>
          )}
          <button className="btn btn-primary site-header-create" type="button" onClick={onGoRegister} aria-label="새 도서 등록">
            <span aria-hidden="true">+</span> 새 도서 등록
          </button>
        </div>
      </div>
    </header>
  );
}

export default Header;
