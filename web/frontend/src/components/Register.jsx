import React, { useState } from 'react';

const registerNotes = [
  '支持医师与个人/家庭用户两类账号申请',
  '注册信息会保留机构、联系方式与真实姓名',
  '审核通过后即可进入临床工作台使用',
];

const Register = ({ onBack, onRegisterSuccess }) => {
  const [formData, setFormData] = useState({
    username: '',
    password: '',
    confirmPassword: '',
    real_name: '',
    email: '',
    phone: '',
    organization: '',
    account_type: 'practitioner',
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    if (formData.password !== formData.confirmPassword) {
      setError('两次输入的密码不一致');
      return;
    }

    if (formData.password.length < 6) {
      setError('密码长度至少6位');
      return;
    }

    setLoading(true);

    try {
      const response = await fetch('/api/auth/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          username: formData.username,
          password: formData.password,
          real_name: formData.real_name,
          email: formData.email,
          phone: formData.phone,
          organization: formData.organization,
          account_type: formData.account_type,
        }),
      });

      const data = await response.json();

      if (response.ok) {
        onRegisterSuccess(data.message);
      } else {
        setError(data.detail || '注册失败，请稍后再试');
      }
    } catch (err) {
      setError('网络错误，请稍后再试');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-shell register-auth">
      <div className="auth-backdrop"></div>
      <div className="auth-layout register-layout">
        <section className="auth-showcase register-showcase">
          <div className="auth-showcase-inner">
            <button className="auth-back-link" type="button" onClick={onBack}>
              返回登录
            </button>

            <div className="auth-brand-block">
              <img src="/logo.png" alt="元气脉法" className="auth-brand-logo" />
              <div>
                <span className="auth-brand-kicker">用户注册</span>
                <h1>申请接入元气脉法传承系统</h1>
                <p>
                  为诊所医师、跟诊学员与个人用户建立统一账号入口。完成注册后，可进入病案建档、
                  跟诊记录、处方识别和临床整理流程。
                </p>
              </div>
            </div>

            <div className="auth-highlight-panel">
              {registerNotes.map((item) => (
                <div className="auth-highlight-item" key={item}>
                  <span></span>
                  <p>{item}</p>
                </div>
              ))}
            </div>
          </div>
        </section>

        <section className="auth-form-panel">
          <div className="auth-form-card register-form-card">
            <div className="auth-form-header">
              <span className="auth-form-kicker">新用户注册</span>
              <h2>提交账号申请</h2>
              <p>填写账号信息与联系方式，提交后等待管理员审核激活。</p>
            </div>

            <form onSubmit={handleSubmit} className="auth-form">
              <div className="auth-field-grid">
                <label className="auth-field">
                  <span>用户名</span>
                  <input
                    type="text"
                    name="username"
                    value={formData.username}
                    onChange={handleChange}
                    placeholder="用于登录的账号"
                    required
                  />
                </label>

                <label className="auth-field">
                  <span>真实姓名</span>
                  <input
                    type="text"
                    name="real_name"
                    value={formData.real_name}
                    onChange={handleChange}
                    placeholder="请输入姓名"
                  />
                </label>
              </div>

              <div className="auth-field-grid">
                <label className="auth-field">
                  <span>密码</span>
                  <input
                    type="password"
                    name="password"
                    value={formData.password}
                    onChange={handleChange}
                    placeholder="至少6位"
                    required
                  />
                </label>

                <label className="auth-field">
                  <span>确认密码</span>
                  <input
                    type="password"
                    name="confirmPassword"
                    value={formData.confirmPassword}
                    onChange={handleChange}
                    placeholder="再次输入密码"
                    required
                  />
                </label>
              </div>

              <div className="auth-field-grid">
                <label className="auth-field">
                  <span>邮箱</span>
                  <input
                    type="email"
                    name="email"
                    value={formData.email}
                    onChange={handleChange}
                    placeholder="example@email.com"
                  />
                </label>

                <label className="auth-field">
                  <span>手机号码</span>
                  <input
                    type="tel"
                    name="phone"
                    value={formData.phone}
                    onChange={handleChange}
                    placeholder="请输入联系电话"
                  />
                </label>
              </div>

              <label className="auth-field">
                <span>账号类型</span>
                <div className="auth-radio-row">
                  <label className="auth-radio-card">
                    <input
                      type="radio"
                      name="account_type"
                      value="practitioner"
                      checked={formData.account_type === 'practitioner'}
                      onChange={handleChange}
                    />
                    <div>
                      <strong>医师用户</strong>
                      <p>适合诊所医生、门诊记录者与跟诊老师</p>
                    </div>
                  </label>

                  <label className="auth-radio-card">
                    <input
                      type="radio"
                      name="account_type"
                      value="personal"
                      checked={formData.account_type === 'personal'}
                      onChange={handleChange}
                    />
                    <div>
                      <strong>个人/家庭用户</strong>
                      <p>适合患者个人病案查看与家庭健康资料整理</p>
                    </div>
                  </label>
                </div>
              </label>

              <label className="auth-field">
                <span>所属机构 / 医院</span>
                <input
                  type="text"
                  name="organization"
                  value={formData.organization}
                  onChange={handleChange}
                  placeholder="请输入所在机构，可选填"
                />
              </label>

              {error ? <div className="auth-feedback error">{error}</div> : null}

              <div className="auth-feedback success register-notice">
                注册提交后将进入审核流程，审核通过后即可登录系统使用。
              </div>

              <button type="submit" className="auth-submit-btn" disabled={loading}>
                {loading ? '提交中...' : '提交注册'}
              </button>
            </form>

            <div className="auth-divider">
              <span></span>
              <em>或</em>
              <span></span>
            </div>

            <div className="auth-form-footer">
              <button type="button" className="auth-outline-btn" onClick={onBack}>
                返回登录
              </button>
              <p>© 2026 元气脉法传承系统 · 诊所病案、跟诊教学与处方整理平台</p>
            </div>
          </div>
        </section>
      </div>
    </div>
  );
};

export default Register;
