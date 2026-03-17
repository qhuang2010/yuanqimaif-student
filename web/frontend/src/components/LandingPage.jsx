import React from 'react';

const capabilityItems = [
  '个人病案主档建立',
  '跟诊教学记录协同',
  '处方拍照识别与校订',
  '脉象九宫格结构化录入',
];

const scenarioItems = [
  '中医诊所个人病案管理',
  '名老中医传承跟诊场景',
  '门诊处方与病案沉淀',
  '教学、诊疗、整理三位一体',
];

const featureCards = [
  {
    title: '病案沉淀',
    text: '围绕患者主档持续积累门诊资料，形成长期可追溯的中医病案库。',
  },
  {
    title: '传承协同',
    text: '支持老师与学员共同参与同一患者就诊过程，兼顾教学与临床。',
  },
  {
    title: '智能辅助',
    text: '整合处方识别、脉象记录与 AI 分析，减少重复录入与整理成本。',
  },
];

function LandingPage({ onLogin, onRegister }) {
  return (
    <div className="landing-shell">
      <header className="landing-header">
        <div className="landing-brand">
          <img src="/logo.png" alt="元气脉法" className="landing-brand-logo" />
          <div>
            <strong>元气脉法传承系统</strong>
            <span>元气脉法中医诊所个人病案系统</span>
          </div>
        </div>

        <nav className="landing-nav">
          <a href="#capabilities">系统能力</a>
          <a href="#scenarios">适用场景</a>
          <a href="#workflow">诊疗流程</a>
        </nav>

        <div className="landing-actions">
          <button className="landing-btn secondary" onClick={onLogin}>
            登录系统
          </button>
          <button className="landing-btn primary" onClick={onRegister}>
            新用户注册
          </button>
        </div>
      </header>

      <main className="landing-main">
        <section className="landing-hero">
          <div className="landing-hero-copy">
            <div className="landing-pill-row">
              <span className="landing-pill">中医诊所</span>
              <span className="landing-pill accent">病案传承</span>
            </div>
            <h1>元气脉法传承系统</h1>
            <p className="landing-subtitle">
              面向元气脉法中医诊所的个人病案系统，兼顾正式建档、跟诊教学、处方识别与临床整理，
              让每一次门诊记录都能成为可持续传承的病案资产。
            </p>

            <div className="landing-cta-row">
              <button className="landing-btn primary large" onClick={onLogin}>
                登录系统
              </button>
              <button className="landing-btn ghost large" onClick={onRegister}>
                申请使用
              </button>
            </div>

            <div className="landing-meta-row">
              <span>个人病案主档</span>
              <span>跟诊协同记录</span>
              <span>处方拍照识别</span>
              <span>脉象九宫格录入</span>
            </div>
          </div>

          <div className="landing-hero-visual">
            <div className="landing-visual-panel">
              <div className="landing-visual-window">
                <div className="landing-visual-topbar">
                  <span></span>
                  <span></span>
                  <span></span>
                </div>
                <div className="landing-visual-body">
                  <div className="landing-visual-script">
                    <span>元气脉法</span>
                    <strong>个人病案工作台</strong>
                    <p>以患者主档为核心，串联病历、处方、脉象与跟诊记录。</p>
                  </div>
                  <div className="landing-visual-dashboard">
                    <article>
                      <em>患者主档</em>
                      <strong>持续沉淀</strong>
                    </article>
                    <article>
                      <em>处方识别</em>
                      <strong>拍照回填</strong>
                    </article>
                    <article>
                      <em>脉象记录</em>
                      <strong>结构化整理</strong>
                    </article>
                  </div>
                </div>
              </div>

              <div className="landing-visual-badge">
                <img src="/logo.png" alt="元气脉法图标" />
                <div>
                  <strong>传承与诊疗并重</strong>
                  <span>围绕老师、学员、患者建立同一套临床记录语言</span>
                </div>
              </div>
            </div>
          </div>
        </section>

        <section className="landing-section" id="capabilities">
          <div className="landing-section-heading">
            <span>系统能力</span>
            <h2>一套适合中医诊所长期使用的病案基础设施</h2>
          </div>
          <div className="landing-grid two">
            <div className="landing-list-card">
              <h3>核心能力</h3>
              <ul>
                {capabilityItems.map((item) => (
                  <li key={item}>{item}</li>
                ))}
              </ul>
            </div>
            <div className="landing-list-card accent">
              <h3>适合的工作方式</h3>
              <ul>
                {scenarioItems.map((item) => (
                  <li key={item}>{item}</li>
                ))}
              </ul>
            </div>
          </div>
        </section>

        <section className="landing-section" id="scenarios">
          <div className="landing-section-heading">
            <span>场景设计</span>
            <h2>从接诊到传承记录，围绕真实门诊流程展开</h2>
          </div>
          <div className="landing-grid three">
            {featureCards.map((card) => (
              <article className="landing-feature-card" key={card.title}>
                <h3>{card.title}</h3>
                <p>{card.text}</p>
              </article>
            ))}
          </div>
        </section>

        <section className="landing-section" id="workflow">
          <div className="landing-workflow">
            <div className="landing-section-heading compact">
              <span>诊疗流程</span>
              <h2>官网入口与系统登录分离，更适合桌面端使用</h2>
            </div>
            <div className="landing-workflow-steps">
              <div>
                <strong>01</strong>
                <p>进入官网主页，了解系统定位与适用场景。</p>
              </div>
              <div>
                <strong>02</strong>
                <p>点击“登录系统”进入桌面化登录页，不再使用 App 式全屏卡片。</p>
              </div>
              <div>
                <strong>03</strong>
                <p>登录后进入临床工作台，开展个人病案录入、跟诊整理与 AI 辅助分析。</p>
              </div>
            </div>
          </div>
        </section>
      </main>
    </div>
  );
}

export default LandingPage;
