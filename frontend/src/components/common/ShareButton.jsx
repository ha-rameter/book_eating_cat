import { useEffect, useState } from 'react';

function copyWithSelection(text) {
  const area = document.createElement('textarea');
  area.value = text;
  area.setAttribute('readonly', '');
  area.style.position = 'fixed';
  area.style.opacity = '0';
  document.body.appendChild(area);
  area.select();
  const copied = document.execCommand('copy');
  document.body.removeChild(area);
  if (!copied) throw new Error('copy failed');
}

async function copyText(text) {
  if (navigator.clipboard && window.isSecureContext) {
    try {
      await navigator.clipboard.writeText(text);
      return;
    } catch {
      copyWithSelection(text);
      return;
    }
  }
  copyWithSelection(text);
}

function ShareButton() {
  const [status, setStatus] = useState('idle');

  useEffect(() => {
    if (status === 'idle') return undefined;
    const timer = setTimeout(() => setStatus('idle'), 2000);
    return () => clearTimeout(timer);
  }, [status]);

  async function handleClick() {
    try {
      await copyText(window.location.href);
      setStatus('copied');
    } catch {
      setStatus('failed');
    }
  }

  const label = status === 'copied' ? '링크를 복사했어요' : status === 'failed' ? '복사하지 못했어요' : '링크 복사';

  return (
    <button type="button" className="btn share-button" onClick={handleClick} aria-live="polite">
      {label}
    </button>
  );
}

export default ShareButton;
