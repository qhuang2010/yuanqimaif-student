import React from 'react';

const StatusBanner = ({ tone = 'success', title = null, children, className = '' }) => {
  return (
    <div className={`status-banner ${tone} ${className}`.trim()}>
      {title ? <strong className="status-banner-title">{title}</strong> : null}
      <div className="status-banner-body">{children}</div>
    </div>
  );
};

export default StatusBanner;
