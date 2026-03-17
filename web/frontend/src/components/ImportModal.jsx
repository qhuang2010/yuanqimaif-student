import React, { useState } from 'react';
import { authFetch } from '../utils/api';
import ModalShell from '../design/ModalShell';

const ImportModal = ({ isOpen, onClose, token, onSuccess }) => {
    const [importFile, setImportFile] = useState(null);
    const [importing, setImporting] = useState(false);
    const [importResult, setImportResult] = useState(null);

    const handleImport = async () => {
        if (!importFile) return;
        setImporting(true);
        setImportResult(null);

        try {
            const formData = new FormData();
            formData.append('file', importFile);

            const res = await authFetch('/api/import/excel', {
                method: 'POST',
                body: formData
            });

            if (res.ok) {
                const data = await res.json();
                setImportResult({ success: true, imported: data.imported });
                if (onSuccess) onSuccess();
            } else {
                const text = await res.text();
                let errorMsg = '导入失败';
                try {
                    const errData = JSON.parse(text);
                    errorMsg = errData.detail || errorMsg;
                } catch {
                    errorMsg = text.substring(0, 200) || `服务器错误 (${res.status})`;
                }
                setImportResult({ success: false, error: errorMsg });
            }
        } catch (err) {
            setImportResult({ success: false, error: err.message });
        } finally {
            setImporting(false);
        }
    };

    return (
        <ModalShell
            isOpen={isOpen}
            onClose={() => {
                onClose();
                setImportFile(null);
                setImportResult(null);
            }}
            className="import-modal"
            badge={<span style={{ color: '#8a5d32' }}>批量导入</span>}
            title="导入门诊日志"
            message="选择 Excel 文件后导入历史门诊记录，并自动更新患者主档库。"
        >
                <div className="import-dropzone">
                    <input
                        type="file"
                        accept=".xlsx,.xls"
                        onChange={(e) => {
                            setImportFile(e.target.files[0]);
                            setImportResult(null);
                        }}
                        style={{ display: 'none' }}
                        id="import-excel"
                    />
                    <label htmlFor="import-excel" className="import-file-btn">
                        📁 选择Excel文件
                    </label>

                    {importFile && (
                        <div className="import-file-name">
                            已选择：{importFile.name} ({(importFile.size / 1024).toFixed(1)} KB)
                        </div>
                    )}
                </div>

                {importResult && (
                    <div className={`import-result ${importResult.success ? 'success' : 'error'}`}>
                        {importResult.success
                            ? `✓ 成功导入 ${importResult.imported} 条记录`
                            : `✗ ${importResult.error}`
                        }
                    </div>
                )}

                <div className="modal-actions">
                    <button
                        onClick={handleImport}
                        disabled={!importFile || importing}
                        className="btn-primary"
                        style={{ flex: 1 }}
                    >
                        {importing ? (
                            <>
                                <span className="loading-spinner" style={{ width: 16, height: 16 }} />
                                <span>导入中...</span>
                            </>
                        ) : (
                            <span>开始导入</span>
                        )}
                    </button>
                    <button
                        onClick={() => {
                            onClose();
                            setImportFile(null);
                            setImportResult(null);
                        }}
                        className="btn-secondary"
                    >
                        关闭
                    </button>
                </div>
        </ModalShell>
    );
};

export default ImportModal;
