import { useEffect, useRef, useState } from 'react';
import { getNotifications, getUnreadCount, readAllNotifications, readNotification } from '../../api.js';

const POLL_MS = 30000;
const MAX_POLL_MS = 300000;

function timeAgo(value) {
  const diff = (Date.now() - new Date(value).getTime()) / 1000;
  if (diff < 60) return '방금';
  if (diff < 3600) return `${Math.floor(diff / 60)}분 전`;
  if (diff < 86400) return `${Math.floor(diff / 3600)}시간 전`;
  return new Date(value).toLocaleDateString('ko-KR');
}

function NotificationBell({ onOpenLink }) {
  const [count, setCount] = useState(0);
  const [open, setOpen] = useState(false);
  const [items, setItems] = useState([]);
  const [error, setError] = useState('');
  const rootRef = useRef(null);

  useEffect(() => {
    let active = true;
    let timer = null;
    let delay = POLL_MS;

    function schedule() {
      clearTimeout(timer);
      timer = setTimeout(refresh, delay);
    }

    function refresh() {
      if (!active) return;
      if (document.hidden) {
        schedule();
        return;
      }
      getUnreadCount()
        .then((value) => {
          if (!active) return;
          setCount(value);
          delay = POLL_MS;
        })
        .catch(() => {
          delay = Math.min(delay * 2, MAX_POLL_MS);
        })
        .finally(schedule);
    }

    function handleVisible() {
      if (!document.hidden) {
        delay = POLL_MS;
        refresh();
      }
    }

    refresh();
    document.addEventListener('visibilitychange', handleVisible);
    return () => {
      active = false;
      clearTimeout(timer);
      document.removeEventListener('visibilitychange', handleVisible);
    };
  }, []);

  useEffect(() => {
    if (!open) return undefined;
    function handleOutside(event) {
      if (rootRef.current && !rootRef.current.contains(event.target)) setOpen(false);
    }
    function handleKey(event) {
      if (event.key === 'Escape') setOpen(false);
    }
    document.addEventListener('mousedown', handleOutside);
    document.addEventListener('keydown', handleKey);
    return () => {
      document.removeEventListener('mousedown', handleOutside);
      document.removeEventListener('keydown', handleKey);
    };
  }, [open]);

  async function toggle() {
    if (open) {
      setOpen(false);
      return;
    }
    setOpen(true);
    setError('');
    try {
      setItems(await getNotifications());
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleItem(item) {
    setOpen(false);
    if (!item.read) {
      setItems((list) => list.map((one) => (one.id === item.id ? { ...one, read: true } : one)));
      setCount((value) => Math.max(0, value - 1));
      readNotification(item.id).catch(() => {});
    }
    if (item.link) onOpenLink(item.link);
  }

  async function handleReadAll() {
    setItems((list) => list.map((one) => ({ ...one, read: true })));
    setCount(0);
    readAllNotifications().catch(() => {});
  }

  return (
    <div className="notice-bell" ref={rootRef}>
      <button type="button" className="notice-bell-button" onClick={toggle}
        aria-label={count > 0 ? `알림 ${count}개 안 읽음` : '알림'} aria-expanded={open}>
        <svg viewBox="0 0 24 24" width="20" height="20" aria-hidden="true">
          <path fill="currentColor" d="M12 22a2.5 2.5 0 0 0 2.45-2h-4.9A2.5 2.5 0 0 0 12 22Zm7-6V11a7 7 0 0 0-5.5-6.84V3.5a1.5 1.5 0 0 0-3 0v.66A7 7 0 0 0 5 11v5l-2 2v1h18v-1l-2-2Z" />
        </svg>
        {count > 0 && <span className="notice-bell-count">{count > 99 ? '99+' : count}</span>}
      </button>
      {open && (
        <div className="notice-panel" role="dialog" aria-label="알림">
          <div className="notice-panel-head">
            <strong>알림</strong>
            {items.some((item) => !item.read) && (
              <button type="button" className="notice-panel-readall" onClick={handleReadAll}>모두 읽음</button>
            )}
          </div>
          {error && <p className="notice-panel-empty">{error}</p>}
          {!error && items.length === 0 && <p className="notice-panel-empty">아직 도착한 소식이 없어요.</p>}
          {!error && items.length > 0 && (
            <ul className="notice-panel-list">
              {items.map((item) => (
                <li key={item.id}>
                  <button type="button" className={`notice-panel-item${item.read ? '' : ' is-unread'}`}
                    onClick={() => handleItem(item)}>
                    <span>{item.message}</span>
                    <small>{timeAgo(item.createdAt)}</small>
                  </button>
                </li>
              ))}
            </ul>
          )}
        </div>
      )}
    </div>
  );
}

export default NotificationBell;
