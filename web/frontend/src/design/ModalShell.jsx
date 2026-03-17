import React from 'react';

const ModalShell = ({ isOpen, onClose, badge = null, title, message = null, children, className = '' }) => {
  if (!isOpen) return null;

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className={`modal-content ${className}`.trim()} onClick={(e) => e.stopPropagation()}>
        {badge ? <div className="modal-badge">{badge}</div> : null}
        {title ? <h3 className="modal-title">{title}</h3> : null}
        {message ? <p className="modal-message">{message}</p> : null}
        {children}
      </div>
    </div>
  );
};

export default ModalShell;
