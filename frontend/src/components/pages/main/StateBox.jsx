function StateBox({ type, message, children }) {
  return (
    <div className={`state-box state-${type}`}>
      <p>{message}</p>
      {children && <div className="state-actions">{children}</div>}
    </div>
  );
}

export default StateBox;
