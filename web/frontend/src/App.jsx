
import React, { useState, useEffect, useRef } from 'react';
import './App.css';
import { authFetch } from './utils/api';
import { medicinesToText, textToMedicines } from './components/MedicineInput';
import PageHero from './design/PageHero';
import StatusBanner from './design/StatusBanner';
import Sidebar from './components/Sidebar';
import PatientInfo from './components/PatientInfo';
import MedicalRecord from './components/MedicalRecord';
import PulseGrid from './components/PulseGrid';
import AIAnalysis from './components/AIAnalysis';
import ConfirmModal from './components/ConfirmModal';
import Login from './components/Login';
import Register from './components/Register';
import LandingPage from './components/LandingPage';
import PersonalDashboard from './components/PersonalDashboard';
import ImportModal from './components/ImportModal';
import DatabaseStatus from './components/DatabaseStatus';
import Admin from './components/Admin';
import PrescriptionRecognition from './components/PrescriptionRecognition';

function App() {
  // --- Auth State ---
  const [token, setToken] = useState(() => localStorage.getItem('token'));
  const [user, setUser] = useState(() => {
    try {
      const u = localStorage.getItem('user');
      return u && u !== "undefined" ? JSON.parse(u) : null;
    } catch (e) {
      console.warn("User parse error", e);
      return null;
    }
  });
  const [authScreen, setAuthScreen] = useState('landing');

  // --- UI State ---
  const [view, setView] = useState('workbench');
  const [lastUpdateTime, setLastUpdateTime] = useState(Date.now());
  const [showImportModal, setShowImportModal] = useState(false);
  const [showDeleteModal, setShowDeleteModal] = useState(false);
  const [recordToDelete, setRecordToDelete] = useState(null);
  const prescriptionRef = useRef(null);

  // --- Data State ---
  const [patientInfo, setPatientInfo] = useState({ name: '', gender: '男', age: '', phone: '' });
  const [medicalRecord, setMedicalRecord] = useState({ complaint: '', medicines: [], note: '' });
  const [pulseGrid, setPulseGrid] = useState({});
  const [analysisResult, setAnalysisResult] = useState(null);
  const [currentRecordId, setCurrentRecordId] = useState(null);
  const [recordPermission, setRecordPermission] = useState({ can_edit: true, can_delete: true, is_owner: true });

  // --- Mode State (persisted) ---
  const [practiceMode, setPracticeMode] = useState(() => localStorage.getItem('practiceMode') || 'personal');
  const [shadowingTab, setShadowingTab] = useState(() => localStorage.getItem('shadowingTab') || 'record');
  const [teacher, setTeacher] = useState(() => localStorage.getItem('teacher') || '');
  const [teachers, setTeachers] = useState([]);
  const [patientSuggestions, setPatientSuggestions] = useState([]);
  const [searchingPatients, setSearchingPatients] = useState(false);
  const [showPatientSuggestions, setShowPatientSuggestions] = useState(false);
  const isShadowingMode = practiceMode === 'shadowing';
  const hasSelectedPatient = Boolean(patientInfo?.id);

  // --- Effects ---
  useEffect(() => {
    if (token) {
      fetchPractitioners();
    }
  }, [token]);

  useEffect(() => { localStorage.setItem('practiceMode', practiceMode); }, [practiceMode]);
  useEffect(() => { localStorage.setItem('shadowingTab', shadowingTab); }, [shadowingTab]);
  useEffect(() => { localStorage.setItem('teacher', teacher); }, [teacher]);

  useEffect(() => {
    if (!token) return;
    const query = patientInfo?.name?.trim() || '';
    if (query.length < 2) {
      setPatientSuggestions([]);
      setSearchingPatients(false);
      return;
    }

    const timer = setTimeout(async () => {
      setSearchingPatients(true);
      try {
        const res = await authFetch(`/api/patients/search?query=${encodeURIComponent(query)}`);
        if (res.ok) {
          const data = await res.json();
          setPatientSuggestions(data || []);
        } else {
          setPatientSuggestions([]);
        }
      } catch (e) {
        console.error('Patient autocomplete failed', e);
        setPatientSuggestions([]);
      } finally {
        setSearchingPatients(false);
      }
    }, 350);

    return () => clearTimeout(timer);
  }, [token, patientInfo?.name]);

  const fetchPractitioners = async () => {
    try {
      const res = await authFetch('/api/practitioners');
      if (res.ok) {
        const data = await res.json();
        const teacherList = data.filter(p => p.role === 'teacher').map(p => p.name);
        setTeachers(teacherList);
      }
    } catch (e) {
      console.error(e);
    }
  };

  // --- Handlers ---
  const handleLogin = (data) => {
    const { access_token, role, username, real_name, account_type } = data;
    localStorage.setItem('token', access_token);
    localStorage.setItem('user', JSON.stringify({ role, username, real_name, account_type }));
    setToken(access_token);
    setUser({ role, username, real_name, account_type });
    setAuthScreen('landing');
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setToken(null);
    setUser(null);
    setView('workbench');
    setAuthScreen('landing');
  };

  const handleNewPatient = () => {
    if (isShadowingMode) {
      alert('跟诊模式下请先从左侧检索并选择已有患者主档');
      return;
    }
    setPatientInfo({ name: '', gender: '男', age: '', phone: '' });
    setMedicalRecord({ complaint: '', medicines: [], note: '' });
    setPulseGrid({});
    setAnalysisResult(null);
    setCurrentRecordId(null);
    setRecordPermission({ can_edit: true, can_delete: true, is_owner: true });
    setPatientSuggestions([]);
    setShowPatientSuggestions(false);
  };

  const handlePatientInfoChange = (nextPatientInfo) => {
    const currentId = patientInfo?.id;
    const nextName = nextPatientInfo?.name ?? '';
    const nameChanged = nextName !== (patientInfo?.name ?? '');

    setPatientInfo({
      ...nextPatientInfo,
      ...(nameChanged ? { id: undefined } : {}),
    });

    if (nameChanged) {
      setCurrentRecordId(null);
      setRecordPermission({ can_edit: true, can_delete: true, is_owner: true });
      setShowPatientSuggestions(true);
    }
  };

  const handleSelectPatientSuggestion = (patient) => {
    setPatientInfo({
      id: patient.id,
      name: patient.name || '',
      gender: patient.gender || '男',
      age: patient.age || '',
      phone: patient.phone || '',
    });
    setPatientSuggestions([]);
    setShowPatientSuggestions(false);
    setCurrentRecordId(null);
    setRecordPermission({ can_edit: true, can_delete: true, is_owner: true });
  };

  const handleLoadPatient = async (patientId) => {
    try {
      const res = await authFetch(`/api/patients/${patientId}`);
      if (res.ok) {
        const data = await res.json();
        setPatientInfo({
          id: data.id,
          name: data.name,
          gender: data.gender || '男',
          age: data.age || '',
          phone: data.phone || ''
        });
        setMedicalRecord({ complaint: '', medicines: [], note: '' });
        setPulseGrid({});
        setAnalysisResult(null);
      }
    } catch (e) {
      console.error("Load patient failed", e);
    }
  };

  const handleLoadRecord = async (recordId) => {
    try {
      const res = await authFetch(`/api/records/${recordId}`);
      if (res.ok) {
        const data = await res.json();
        // Set patient info from record response
        if (data.patient_info) {
          setPatientInfo({
            id: data.patient_info.id,
            name: data.patient_info.name || '',
            gender: data.patient_info.gender || '男',
            age: data.patient_info.age || '',
            phone: data.patient_info.phone || ''
          });
        }
        if (data.medical_record) {
          const mr = { ...data.medical_record };
          // Backward compat: convert old string prescription to medicines array
          if ((!mr.medicines || mr.medicines.length === 0) && mr.prescription && typeof mr.prescription === 'string') {
            mr.medicines = textToMedicines(mr.prescription);
          }
          if (!mr.medicines) mr.medicines = [];
          // Preserve record id for delete operations
          mr.id = recordId;
          setMedicalRecord(mr);
        }
        if (data.pulse_grid) setPulseGrid(data.pulse_grid);
        // Load saved AI analysis
        if (data.ai_analysis) {
          setAnalysisResult(data.ai_analysis);
        } else {
          setAnalysisResult(null);
        }
        setCurrentRecordId(recordId);
        setShowPatientSuggestions(false);
        // Set permission state
        if (data.permissions) {
          setRecordPermission(data.permissions);
        } else {
          setRecordPermission({ can_edit: true, can_delete: true, is_owner: true });
        }
      }
    } catch (e) {
      console.error("Load record failed", e);
    }
  };

  const handleSave = async () => {
    // Merge prescription recognition data — prescription component is source of truth
    let mergedPatientInfo = { ...patientInfo };
    let mergedMedicalRecord = { ...medicalRecord };

    if (prescriptionRef.current?.hasData?.()) {
      const info = prescriptionRef.current.getPatientInfo();
      if (info) {
        // Prescription component's corrected data overrides main form
        if (info.name) mergedPatientInfo.name = info.name;
        if (info.gender) mergedPatientInfo.gender = info.gender;
        if (info.age) mergedPatientInfo.age = info.age;
        if (info.diagnosis) mergedMedicalRecord.complaint = info.diagnosis;
        if (info.experience) mergedMedicalRecord.note = info.experience;
      }
      const medicines = prescriptionRef.current.getMedicines();
      if (medicines && medicines.length > 0) {
        // Merge: keep existing medicines, append new ones from prescription
        const existing = mergedMedicalRecord.medicines || [];
        const existingNames = new Set(existing.map(m => m.name));
        const newMeds = medicines.filter(m => !existingNames.has(m.name));
        mergedMedicalRecord.medicines = [...existing, ...newMeds];
      }
    }

    if (!mergedPatientInfo.name) {
      alert("请输入患者姓名");
      return;
    }

    if (isShadowingMode && !mergedPatientInfo.id) {
      alert("跟诊模式下必须先检索并选择已有患者主档");
      return;
    }

    if (isShadowingMode && !teacher) {
      alert("跟诊模式下请选择跟诊老师");
      return;
    }

    // Convert medicines array to text for backward compatibility
    mergedMedicalRecord.prescription = medicinesToText(mergedMedicalRecord.medicines || []);

    // Update state so UI reflects merged data
    setPatientInfo(mergedPatientInfo);
    setMedicalRecord(mergedMedicalRecord);

    try {
      const payload = {
        patient_info: mergedPatientInfo,
        ...(mergedPatientInfo.id ? { patient_id: mergedPatientInfo.id } : {}),
        ...(currentRecordId ? { record_id: currentRecordId } : {}),
        medical_record: mergedMedicalRecord,
        pulse_grid: pulseGrid,
        ai_analysis: analysisResult,
        mode: practiceMode,
        teacher: teacher
      };

      const res = await authFetch('/api/records/save', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(payload)
      });

      if (res.ok) {
        alert("保存成功");
        // Auto-save annotation data if on prescription tab
        if (prescriptionRef.current) {
          prescriptionRef.current.saveAnnotation();
        }
        setLastUpdateTime(Date.now());
        // Clear form for next entry
        setPatientInfo({ name: '', gender: '男', age: '', phone: '' });
        setMedicalRecord({ complaint: '', medicines: [], note: '' });
        setPulseGrid({});
        setAnalysisResult(null);
        setCurrentRecordId(null);
        setRecordPermission({ can_edit: true, can_delete: true, is_owner: true });
        if (practiceMode === 'shadowing') {
          setMedicalRecord({ complaint: '', medicines: [], note: '' });
          setPulseGrid({});
          setAnalysisResult(null);
          setShadowingTab('prescription');
        }
      } else {
        const err = await res.json().catch(() => null);
        alert(err?.detail || "保存失败");
      }
    } catch (e) {
      alert("错误: " + e.message);
    }
  };

  const handleDelete = (recordId) => {
    setRecordToDelete(recordId);
    setShowDeleteModal(true);
  };

  const confirmDelete = async () => {
    if (!recordToDelete) return;
    try {
      const res = await authFetch(`/api/records/${recordToDelete}`, {
        method: 'DELETE',
      });
      if (res.ok) {
        setLastUpdateTime(Date.now());
        handleNewPatient();
      }
    } catch {
      alert("删除失败");
    } finally {
      setShowDeleteModal(false);
      setRecordToDelete(null);
    }
  };

  const handleAnalyze = async () => {
    try {
      // Include prescription text for AI analysis
      const mrForAnalysis = {
        ...medicalRecord,
        prescription: medicinesToText(medicalRecord.medicines || []),
      };
      const payload = {
        pulse_grid: pulseGrid,
        medical_record: mrForAnalysis,
        patient_info: patientInfo
      };
      const res = await authFetch('/api/analyze/llm/report', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(payload)
      });
      if (res.ok) {
        const result = await res.json();
        setAnalysisResult(result);
        // Auto-save analysis to record if record exists
        if (currentRecordId) {
          authFetch(`/api/records/${currentRecordId}/analysis`, {
            method: 'PATCH',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ ai_analysis: result })
          }).catch(e => console.error("Save analysis failed", e));
        }
      }
    } catch (e) {
      console.error("Analysis failed", e);
    }
  };

  // --- Render ---

  const handleFillPrescription = (medicines) => {
    setMedicalRecord(prev => ({ ...prev, medicines }));
    setShadowingTab('record');
  };

  const handleFillInfo = (infoMap, { switchTab = true } = {}) => {
    if (infoMap.name || infoMap.gender || infoMap.age) {
      setPatientInfo(prev => ({
        ...prev,
        ...(infoMap.name && { name: infoMap.name }),
        ...(infoMap.gender && { gender: infoMap.gender }),
        ...(infoMap.age && { age: infoMap.age }),
      }));
    }
    if (infoMap.diagnosis || infoMap.experience) {
      setMedicalRecord(prev => ({
        ...prev,
        ...(infoMap.diagnosis && { complaint: infoMap.diagnosis }),
        ...(infoMap.experience && { note: infoMap.experience }),
      }));
    }
    if (switchTab) setShadowingTab('record');
  };

  if (!token) {
    if (authScreen === 'register') {
      return (
        <Register
          onRegisterSuccess={() => setAuthScreen('login')}
          onBack={() => setAuthScreen('login')}
        />
      );
    }

    if (authScreen === 'login') {
      return (
        <Login
          onLogin={handleLogin}
          onRegister={() => setAuthScreen('register')}
          onBackHome={() => setAuthScreen('landing')}
        />
      );
    }

    return (
      <LandingPage
        onLogin={() => setAuthScreen('login')}
        onRegister={() => setAuthScreen('register')}
      />
    );
  }

  // Render Admin View
  if (view === 'admin' && user?.role === 'admin') {
    return <Admin
      token={token}
      onBack={() => {
        setView('workbench');
        fetchPractitioners();
      }}
    />;
  }

  // Render Personal Dashboard
  if (user?.account_type === 'personal') {
    return <PersonalDashboard token={token} user={user} onLogout={handleLogout} />;
  }

  // Render Workbench (Doctor/Practitioner)
  return (
    <div className="app-container">
      <div className="header">
        <div className="header-topbar">
          <div className="header-kicker-row">
            <button type="button" className="header-kicker">临床工作台</button>
            <button type="button" className="header-kicker accent">
              {isShadowingMode ? '教学记录' : '正式病案'}
            </button>
          </div>

          <div className="header-controls">
            <div className="operator-badge">
              <span className="operator-label">当前操作员</span>
              <span className="operator-name">{user?.real_name || user?.username}</span>
              <span className={`operator-role ${user?.role === 'admin' ? 'admin' : 'doctor'}`}>
                {user?.role === 'admin' ? '管理员' : '医生'}
              </span>
            </div>

            <select
              value={practiceMode}
              onChange={(e) => {
                setPracticeMode(e.target.value);
                setShadowingTab('record');
                if (e.target.value === 'shadowing') {
                  setCurrentRecordId(null);
                  setRecordPermission({ can_edit: true, can_delete: true, is_owner: true });
                }
              }}
              className="header-select"
            >
              <option value="personal">个人病历记录</option>
              <option value="shadowing">跟诊模式</option>
            </select>

            {practiceMode === 'shadowing' && (
              <select
                value={teacher}
                onChange={(e) => setTeacher(e.target.value)}
                className="header-select"
              >
                <option value="">请选择老师...</option>
                {teachers.map(t => (
                  <option key={t} value={t}>{t}老师</option>
                ))}
              </select>
            )}

            {practiceMode === 'shadowing' && (
              <div className="shadowing-tabs">
                <button
                  className={`shadowing-tab ${shadowingTab === 'record' ? 'active' : ''}`}
                  onClick={() => setShadowingTab('record')}
                >
                  病历录入
                </button>
                <button
                  className={`shadowing-tab ${shadowingTab === 'prescription' ? 'active' : ''}`}
                  onClick={() => setShadowingTab('prescription')}
                >
                  处方识别
                </button>
              </div>
            )}

            <div className="header-divider"></div>

            <button onClick={() => setShowImportModal(true)} className="header-btn">
              📁 数据导入
            </button>

            {user?.role === 'admin' && (
              <button onClick={() => setView('admin')} className="header-btn">
                ⚙️ 系统管理
              </button>
            )}
            <button onClick={handleLogout} className="header-btn danger">
              🚪 退出
            </button>
          </div>
        </div>

        <div className="header-brand">
          <div className="header-title-group">
            <h1>中医临床助手</h1>
            <p>个人建档、跟诊录入、处方识别和脉象分析保持一套视觉与流程语言。</p>
          </div>
        </div>
      </div>

      <div className="main-layout">
        <Sidebar
          token={token}
          onPatientSelect={handleLoadPatient}
          onRecordSelect={handleLoadRecord}
          lastUpdateTime={lastUpdateTime}
        />

        <div className="content-area">
          <div className="left-panel">
            <PageHero
              className="workspace-hero"
              badge="录入面板"
              title={isShadowingMode ? '跟诊记录流程' : '个人病案流程'}
              description={
                isShadowingMode
                  ? '选择已有患者主档后完成教学跟诊记录，避免重复建档。'
                  : '建立患者主档、完善正式病历，并把拍照识别结果回填到病案中。'
              }
              side={
                <>
                  <div className="workspace-pill">{isShadowingMode ? '跟诊模式' : '个人病案记录模式'}</div>
                  {teacher && <div className="workspace-meta">跟诊老师：{teacher}</div>}
                </>
              }
            />

            {isShadowingMode && (
              <StatusBanner
                className="mode-banner"
                tone={hasSelectedPatient ? 'success' : 'warning'}
              >
                {hasSelectedPatient
                  ? `当前跟诊患者主档：${patientInfo.name} ${patientInfo.gender || ''} ${patientInfo.age ? `${patientInfo.age}岁` : ''}`.trim()
                  : '跟诊模式下请先从左侧历史患者列表中检索并选择已有患者主档。'}
              </StatusBanner>
            )}

            {practiceMode === 'shadowing' && shadowingTab === 'prescription' ? (
              <>
                <PrescriptionRecognition
                  key={lastUpdateTime}
                  ref={prescriptionRef}
                  onFillPrescription={handleFillPrescription}
                  onFillInfo={handleFillInfo}
                />
                <div className="action-buttons">
                  <button className="btn-primary" onClick={handleSave}>
                    <span>💾</span>
                    <span>保存病历</span>
                  </button>
                </div>
              </>
            ) : (
              <>
                <PatientInfo
                  data={patientInfo}
                  onChange={handlePatientInfoChange}
                  onNewPatient={handleNewPatient}
                  onDelete={() => medicalRecord.id && handleDelete(medicalRecord.id)}
                  canEdit={isShadowingMode ? false : recordPermission.can_edit}
                  allowCreate={!isShadowingMode}
                  title={isShadowingMode ? '患者主档信息' : '患者基本信息'}
                  nameEditable
                  suggestions={showPatientSuggestions ? patientSuggestions : []}
                  searchingSuggestions={searchingPatients}
                  onSelectSuggestion={handleSelectPatientSuggestion}
                  onNameFocus={() => setShowPatientSuggestions(true)}
                  onNameBlur={() => {
                    window.setTimeout(() => setShowPatientSuggestions(false), 150);
                  }}
                  requireExistingSelection={isShadowingMode}
                />

                <MedicalRecord
                  data={medicalRecord}
                  onChange={setMedicalRecord}
                  canEdit={recordPermission.can_edit}
                />

                <div className="action-buttons">
                  {recordPermission.can_edit && (
                    <button className="btn-primary" onClick={handleSave}>
                      <span>💾</span>
                      <span>保存病历</span>
                    </button>
                  )}
                  {!recordPermission.can_edit && recordPermission.owner_name && (
                    <span style={{ color: '#999', fontSize: '14px' }}>
                      只读模式（创建者：{recordPermission.owner_name}）
                    </span>
                  )}
                </div>

                <AIAnalysis data={analysisResult} onAnalyze={handleAnalyze} />
              </>
            )}
          </div>

          <div className="right-panel">
            <div className="right-panel-shell">
            <PulseGrid
              data={pulseGrid}
              token={token}
              onChange={setPulseGrid}
              onSave={handleSave}
              onLoadRecord={handleLoadRecord}
            />
            </div>
          </div>
        </div>
      </div>

      <div className="footer">
        <p>© 黄谦所有，联系方式：qhuang2010@gmail.com</p>
        <DatabaseStatus />
      </div>

      <ConfirmModal
        isOpen={showDeleteModal}
        title="确认删除"
        message="确定要删除这条病历记录吗？此操作无法撤销。"
        onConfirm={confirmDelete}
        onCancel={() => {
          setShowDeleteModal(false);
          setRecordToDelete(null);
        }}
      />

      <ImportModal
        isOpen={showImportModal}
        onClose={() => setShowImportModal(false)}
        token={token}
        onSuccess={() => setLastUpdateTime(Date.now())}
      />
    </div>
  );
}

export default App;
