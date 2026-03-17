import React from 'react';
import SectionHeader from '../design/SectionHeader';

const PatientInfo = ({
  data,
  onChange,
  onNewPatient,
  onDelete,
  canEdit = true,
  allowCreate = true,
  title = '患者基本信息',
  nameEditable = false,
  suggestions = [],
  searchingSuggestions = false,
  onSelectSuggestion,
  onNameFocus,
  onNameBlur,
  requireExistingSelection = false,
}) => {
  const handleChange = (e) => {
    if (!canEdit && !(nameEditable && e.target.name === 'name')) return;
    const { name, value } = e.target;
    onChange({ ...data, [name]: value });
  };

  return (
    <div className="patient-info-section">
      <SectionHeader
        title={title}
        description="患者主档与动态匹配在这里处理"
        actions={
          <>
          {allowCreate && (
            <button
              type="button"
              onClick={(e) => {
                e.preventDefault();
                e.stopPropagation();
                onNewPatient();
              }}
              className="btn-small success"
            >
              + 新增患者
            </button>
          )}
          {canEdit && (
            <button
              type="button"
              onClick={(e) => {
                e.preventDefault();
                e.stopPropagation();
                onDelete();
              }}
              className="btn-small danger"
            >
              删除
            </button>
          )}
          </>
        }
      />
      <div className="form-row patient-info-grid">
        <div className="form-group patient-name-group">
          <label>姓名</label>
          <input
            type="text"
            name="name"
            className="form-control"
            placeholder="请输入姓名"
            value={data.name}
            onChange={handleChange}
            onFocus={onNameFocus}
            onBlur={onNameBlur}
            readOnly={!(canEdit || nameEditable)}
          />
          {searchingSuggestions && (
            <div className="field-help">正在匹配患者主档...</div>
          )}
          {suggestions.length > 0 && (
            <div className="suggestion-panel">
              {suggestions.map((patient) => (
                <button
                  key={patient.id}
                  type="button"
                  onMouseDown={(e) => {
                    e.preventDefault();
                    onSelectSuggestion?.(patient);
                  }}
                  className="suggestion-item"
                >
                  <div className="suggestion-name">{patient.name}</div>
                  <div className="suggestion-meta">
                    {[patient.gender, patient.age ? `${patient.age}岁` : null, patient.phone || null, patient.last_visit || null]
                      .filter(Boolean)
                      .join(' · ')}
                  </div>
                </button>
              ))}
            </div>
          )}
          {requireExistingSelection && !data.id && data.name?.trim() && !searchingSuggestions && suggestions.length === 0 && (
            <div className="field-help warning">
              跟诊模式下需要从匹配结果中选择已有患者主档
            </div>
          )}
        </div>
        <div className="form-group patient-age-group">
          <label>年龄</label>
          <input
            type="number"
            name="age"
            className="form-control"
            placeholder="岁"
            value={data.age}
            onChange={handleChange}
            readOnly={!canEdit}
          />
        </div>
        <div className="form-group patient-gender-group">
          <label>性别</label>
          <select
            name="gender"
            className="form-control"
            value={data.gender || '男'}
            onChange={handleChange}
            disabled={!canEdit}
          >
            <option value="男">男</option>
            <option value="女">女</option>
          </select>
        </div>
        <div className="form-group patient-phone-group">
          <label>电话号码</label>
          <input
            type="tel"
            name="phone"
            className="form-control"
            placeholder="请输入电话号码"
            value={data.phone || ''}
            onChange={handleChange}
            readOnly={!canEdit}
          />
        </div>
      </div>
    </div>
  );
};

export default PatientInfo;
