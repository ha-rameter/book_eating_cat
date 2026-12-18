import { useEffect, useState } from 'react';
import { createBoard, getBoards, updateBoard } from '../../../api.js';
import ConfirmModal from '../../common/ConfirmModal';

const EMPTY_FORM = { code: '', name: '', description: '', bookRequired: false };

function BoardManager({ onNotice }) {
  const [boards, setBoards] = useState(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);
  const [editForm, setEditForm] = useState(EMPTY_FORM);
  const [hideTarget, setHideTarget] = useState(null);

  async function load() {
    try {
      setBoards(await getBoards());
      setError('');
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function run(action, text) {
    setBusy(true);
    try {
      await action();
      onNotice({ type: 'success', text });
      await load();
      return true;
    } catch (err) {
      onNotice({ type: 'error', text: err.message });
      return false;
    } finally {
      setBusy(false);
    }
  }

  async function handleCreate(event) {
    event.preventDefault();
    const lastOrder = boards.reduce((max, board) => Math.max(max, board.sortOrder), 0);
    const done = await run(() => createBoard({
      code: form.code.trim(),
      name: form.name.trim(),
      description: form.description.trim(),
      bookRequired: form.bookRequired,
      sortOrder: lastOrder + 1,
    }), `'${form.name.trim()}' 게시판을 만들었어요.`);
    if (done) setForm(EMPTY_FORM);
  }

  function startEdit(board) {
    setEditingId(board.id);
    setEditForm({ code: board.code, name: board.name, description: board.description ?? '', bookRequired: board.bookRequired });
  }

  async function handleUpdate(event) {
    event.preventDefault();
    const done = await run(() => updateBoard(editingId, {
      name: editForm.name.trim(),
      description: editForm.description.trim(),
      bookRequired: editForm.bookRequired,
    }), '게시판 정보를 바꿨어요.');
    if (done) setEditingId(null);
  }

  function confirmHide() {
    const target = hideTarget;
    setHideTarget(null);
    run(() => updateBoard(target.id, { active: false }), `'${target.name}' 게시판을 숨겼어요.`);
  }

  function move(index, step) {
    const ordered = [...boards];
    const [board] = ordered.splice(index, 1);
    ordered.splice(index + step, 0, board);
    const changed = ordered
      .map((item, i) => ({ item, order: i + 1 }))
      .filter(({ item, order }) => item.sortOrder !== order);
    run(() => Promise.all(changed.map(({ item, order }) => updateBoard(item.id, { sortOrder: order }))),
      '게시판 순서를 바꿨어요.');
  }

  if (error) return <p className="mypage-empty">{error}</p>;
  if (boards === null) return <p className="mypage-empty">게시판 목록을 불러오는 중이에요...</p>;

  const canCreate = /^[A-Z_]{2,50}$/.test(form.code.trim()) && form.name.trim() !== '' && !busy;

  return (
    <>
      <form className="report-card board-admin-form" onSubmit={handleCreate}>
        <p className="board-admin-heading">새 게시판</p>
        <input className="auth-input" placeholder="코드 (영문 대문자, 예: QNA)" maxLength={50} value={form.code}
          onChange={(e) => setForm({ ...form, code: e.target.value.toUpperCase().replace(/[^A-Z_]/g, '') })} />
        <input className="auth-input" placeholder="이름" maxLength={50} value={form.name}
          onChange={(e) => setForm({ ...form, name: e.target.value })} />
        <input className="auth-input" placeholder="소개 (200자 이내)" maxLength={200} value={form.description}
          onChange={(e) => setForm({ ...form, description: e.target.value })} />
        <label className="board-admin-check">
          <input type="checkbox" checked={form.bookRequired}
            onChange={(e) => setForm({ ...form, bookRequired: e.target.checked })} />
          글을 쓸 때 도서 선택 필수
        </label>
        <div className="report-card-actions">
          <button type="submit" className="btn btn-primary" disabled={!canCreate}>만들기</button>
        </div>
      </form>

      <ul className="mypage-list report-list">
        {boards.map((board, index) => (
          <li key={board.id} className="report-card">
            {editingId === board.id ? (
              <form className="board-admin-form" onSubmit={handleUpdate}>
                <input className="auth-input" placeholder="이름" maxLength={50} value={editForm.name}
                  onChange={(e) => setEditForm({ ...editForm, name: e.target.value })} />
                <input className="auth-input" placeholder="소개 (200자 이내)" maxLength={200} value={editForm.description}
                  onChange={(e) => setEditForm({ ...editForm, description: e.target.value })} />
                <label className="board-admin-check">
                  <input type="checkbox" checked={editForm.bookRequired}
                    onChange={(e) => setEditForm({ ...editForm, bookRequired: e.target.checked })} />
                  글을 쓸 때 도서 선택 필수
                </label>
                <div className="report-card-actions">
                  <button type="submit" className="btn btn-primary" disabled={busy || editForm.name.trim() === ''}>저장</button>
                  <button type="button" className="btn" onClick={() => setEditingId(null)}>취소</button>
                </div>
              </form>
            ) : (
              <>
                <div className="report-card-head">
                  <span className="report-card-title board-admin-name">{board.name}</span>
                  {!board.active && <span className="report-badge">숨김</span>}
                </div>
                <p className="report-card-meta">
                  <span>{board.code}</span>
                  <span>{board.bookRequired ? '도서 선택 필수' : '도서 선택 없음'}</span>
                </p>
                {board.description && <p className="report-card-reasons">{board.description}</p>}
                <div className="report-card-actions">
                  <button type="button" className="btn" disabled={busy || index === 0}
                    aria-label="위로" onClick={() => move(index, -1)}>위로</button>
                  <button type="button" className="btn" disabled={busy || index === boards.length - 1}
                    aria-label="아래로" onClick={() => move(index, 1)}>아래로</button>
                  <button type="button" className="btn" disabled={busy} onClick={() => startEdit(board)}>수정</button>
                  {board.active ? (
                    <button type="button" className="btn btn-danger" disabled={busy}
                      onClick={() => setHideTarget(board)}>숨기기</button>
                  ) : (
                    <button type="button" className="btn" disabled={busy}
                      onClick={() => run(() => updateBoard(board.id, { active: true }), `'${board.name}' 게시판을 다시 열었어요.`)}>
                      다시 열기
                    </button>
                  )}
                </div>
              </>
            )}
          </li>
        ))}
      </ul>

      <ConfirmModal
        open={hideTarget !== null}
        title="게시판을 숨길까요?"
        message={hideTarget ? `'${hideTarget.name}' 게시판과 그 안의 이야기가 회원들에게 보이지 않아요.` : ''}
        confirmText="숨기기"
        danger
        onConfirm={confirmHide}
        onCancel={() => setHideTarget(null)}
      />
    </>
  );
}

export default BoardManager;
