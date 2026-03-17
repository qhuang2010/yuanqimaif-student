import React from 'react';
import ModalShell from '../design/ModalShell';

const ConfirmModal = ({ isOpen, title, message, onConfirm, onCancel }) => {
    return (
        <ModalShell
            isOpen={isOpen}
            onClose={onCancel}
            badge="危险操作"
            title={title || '确认操作'}
            message={message}
        >
                <div className="modal-actions">
                    <button type="button" onClick={onCancel} className="modal-btn secondary">
                        取消
                    </button>
                    <button type="button" onClick={onConfirm} className="modal-btn danger">
                        确定删除
                    </button>
                </div>
        </ModalShell>
    );
};

export default ConfirmModal;
