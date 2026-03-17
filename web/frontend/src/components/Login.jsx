import React, { useState } from 'react';

const quickPoints = [
  '患者主档与正式病案沉淀',
  '跟诊教学记录与老师协同',
  '处方拍照识别与手工校订',
  '脉象九宫格与 AI 辅助整理',
];

const Login = ({ onLogin, onRegister, onBackHome, message }) => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const formData = new FormData();
      formData.append('username', username);
      formData.append('password', password);

      const response = await fetch('/api/auth/login', {
        method: 'POST',
        body: formData,
      });

      if (response.ok) {
        const data = await response.json();
        onLogin(data);
      } else {
        const contentType = response.headers.get('content-type') || '';
        let errorMessage = '登录失败，请检查用户名和密码';

        if (contentType.includes('application/json')) {
          const errData = await response.json();
          errorMessage = errData.detail || errorMessage;
        } else {
          const errText = (await response.text()).trim();
          if (errText) {
            errorMessage = errText;
          }
        }

        setError(errorMessage);
      }
    } catch (err) {
      setError('网络错误，请稍后再试');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-shell">
      <div className="auth-backdrop"></div>
      <div className="auth-layout">
        <section className="auth-showcase">
          <div className="auth-showcase-inner">
            <button className="auth-back-link" type="button" onClick={onBackHome}>
              返回首页
            </button>
            <div className="auth-brand-block">
              <img src="/logo.png" alt="元气脉法" className="auth-brand-logo" />
              <div>
                <span className="auth-brand-kicker">元气脉法传承系统</span>
                <h1>中医诊所个人病案系统</h1>
                <p>
                  适合桌面端长期使用的病案工作台。围绕患者主档，连接个人病案、跟诊教学、处方整理与临床分析。
                </p>
              </div>
            </div>

            <div className="auth-highlight-panel">
              {quickPoints.map((item) => (
                <div className="auth-highlight-item" key={item}>
                  <span></span>
                  <p>{item}</p>
                </div>
              ))}
            </div>
          </div>
        </section>

        <section className="auth-form-panel">
          <div className="auth-form-card">
            <div className="auth-form-header">
              <span className="auth-form-kicker">系统登录</span>
              <h2>进入临床工作台</h2>
              <p>登录后可继续进行病案建档、跟诊记录、处方识别与脉象整理。</p>
            </div>

            <form onSubmit={handleSubmit} className="auth-form">
              <label className="auth-field">
                <span>用户名</span>
                <input
                  type="text"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  placeholder="请输入用户名"
                  required
                />
              </label>

              <label className="auth-field">
                <span>密码</span>
                <input
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="请输入密码"
                  required
                />
              </label>

              {message ? <div className="auth-feedback success">{message}</div> : null}
              {error ? <div className="auth-feedback error">{error}</div> : null}

              <button type="submit" className="auth-submit-btn" disabled={loading}>
                {loading ? '登录中...' : '登录系统'}
              </button>
            </form>

            <div className="auth-divider">
              <span></span>
              <em>或</em>
              <span></span>
            </div>

            <div className="auth-form-footer">
              <button type="button" className="auth-outline-btn" onClick={onRegister}>
                新用户注册
              </button>
              <p>© 2026 元气脉法传承系统 · 门诊病案与传承记录平台</p>
            </div>
          </div>
        </section>
      </div>
    </div>
  );
};

export default Login;
