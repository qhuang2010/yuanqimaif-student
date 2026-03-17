import React, { useState, useEffect } from 'react';
import MedicalRecord from './MedicalRecord';
import { medicinesToText } from './MedicineInput';
import PulseGrid from './PulseGrid';
import AIAnalysis from './AIAnalysis';
import HealthChat from './HealthChat';
import { authFetch } from '../utils/api';
import PageHero from '../design/PageHero';

const PersonalDashboard = ({ token, user, onLogout }) => {
    const [records, setRecords] = useState([]);
    const [view, setView] = useState('list');

    const [myPatientId, setMyPatientId] = useState(null);
    const [trendReport, setTrendReport] = useState(null);

    const [medicalRecord, setMedicalRecord] = useState({
        complaint: '',
        medicines: [],
        totalDosage: '6付',
        note: ''
    });
    const [pulseGrid, setPulseGrid] = useState({});
    const [analysisResult, setAnalysisResult] = useState(null);

    useEffect(() => {
        fetchMyRecords();
    }, [token]);

    const fetchMyRecords = async () => {
        try {
            const res = await authFetch(`/api/patients/search?query=${user.real_name || user.username}`);
            if (res.ok) {
                const patients = await res.json();
                if (patients.length > 0) {
                    const pid = patients[0].id;
                    setMyPatientId(pid);
                    fetchPatientRecords(pid);
                }
            }
        } catch (e) {
            console.error("Failed to fetch records", e);
        }
    };

    const fetchPatientRecords = async (patientId) => {
        const res = await authFetch(`/api/patients/${patientId}/history`);
        if (res.ok) {
            const data = await res.json();
            setRecords(data);
        }
    };

    const handleSave = async () => {
        const mrForSave = {
            ...medicalRecord,
            prescription: medicinesToText(medicalRecord.medicines || []),
        };
        const payload = {
            patient_info: {
                name: user.real_name || user.username,
                gender: '未知',
                age: 0,
                phone: user.username
            },
            medical_record: mrForSave,
            pulse_grid: pulseGrid,
            mode: 'personal'
        };

        try {
            const response = await authFetch('/api/records/save', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(payload)
            });

            if (response.ok) {
                alert('记录保存成功！');
                setView('list');
                fetchMyRecords();
            } else {
                alert('保存失败');
            }
        } catch (e) {
            alert('Error: ' + e.message);
        }
    };

    const handleAnalyze = async () => {
        const mrForAnalysis = {
            ...medicalRecord,
            prescription: medicinesToText(medicalRecord.medicines || []),
        };
        const payload = {
            medical_record: mrForAnalysis,
            pulse_grid: pulseGrid,
            patient_info: {
                name: user.real_name || user.username,
                gender: '未知',
                age: 0,
            }
        };
        const response = await authFetch('/api/analyze/llm/report', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(payload)
        });

        if (response.ok) {
            const result = await response.json();
            setAnalysisResult({ analysis: result.report });
        }
    };

    const handleTrendAnalysis = async () => {
        if (!myPatientId) return;

        try {
            const response = await authFetch(`/api/analyze/llm/trend?patient_id=${myPatientId}`, {
                method: 'POST',
            });

            if (response.ok) {
                const result = await response.json();
                setTrendReport(result.report);
                alert("趋势分析完成！请在列表上方查看报告。");
            } else {
                alert("分析失败");
            }
        } catch (e) {
            alert("Analysis Error: " + e.message);
        }
    };

    return (
        <div className="personal-page">
            <header className="personal-header">
                <PageHero
                    className="personal-page-hero"
                    badge="个人面板"
                    title="我的健康档案"
                    description={`欢迎回来，${user.real_name || user.username}。在这里持续记录和回看自己的健康变化。`}
                />
                <div className="personal-header-actions">
                    <button onClick={() => setView('new')} className="btn-primary">
                        + 新增记录
                    </button>
                    <button onClick={onLogout} className="btn-secondary">
                        退出
                    </button>
                </div>
            </header>

            {view === 'list' && (
                <div>
                    <div className="personal-list-header">
                        <h3>历史记录</h3>
                        {records.length > 1 && (
                            <button onClick={handleTrendAnalysis} className="btn-secondary">
                                🤖 生成健康趋势报告
                            </button>
                        )}
                    </div>

                    {trendReport && (
                        <div className="trend-card">
                            <h4>AI 健康趋势分析</h4>
                            <div className="trend-body">
                                {trendReport}
                            </div>
                            <button 
                                onClick={() => setTrendReport(null)} 
                                className="btn-small"
                                style={{ position: 'absolute', top: '16px', right: '16px', background: '#f2f2f7', color: '#666' }}
                            >
                                关闭
                            </button>
                        </div>
                    )}

                    {records.length === 0 ? (
                        <div className="personal-empty">
                            <div className="personal-empty-icon">档</div>
                            <p>暂无记录，点击右上角“新增记录”开始跟踪您的健康。</p>
                        </div>
                    ) : (
                        <div className="personal-record-list">
                            {records.map(r => (
                                <div key={r.id} className="record-card personal-record-card">
                                    <div>
                                        <div className="personal-record-date">{r.visit_date}</div>
                                        <div className="personal-record-complaint">{r.complaint || '无'}</div>
                                    </div>
                                    <button className="btn-small primary">查看详情</button>
                                </div>
                            ))}
                        </div>
                    )}
                </div>
            )}

            {view === 'new' && (
                <div>
                    <button onClick={() => setView('list')} className="btn-secondary" style={{ marginBottom: '24px' }}>
                        ← 返回列表
                    </button>

                    <div className="personal-editor-grid">
                        <div className="personal-editor-column">
                            <MedicalRecord data={medicalRecord} onChange={setMedicalRecord} />
                            <button onClick={handleSave} className="btn-primary">保存记录</button>
                            <AIAnalysis data={analysisResult} onAnalyze={handleAnalyze} />
                        </div>
                        <div className="personal-editor-column">
                            <PulseGrid data={pulseGrid} onChange={setPulseGrid} token={token} />
                        </div>
                    </div>
                </div>
            )}

            <HealthChat patientId={myPatientId} token={token} />
        </div>
    );
};

export default PersonalDashboard;
