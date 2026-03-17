import React from 'react';

const SectionHeader = ({ title, description, actions = null, className = '' }) => {
  return (
    <div className={`section-title ${className}`.trim()}>
      <div className="section-title-copy">
        <span>{title}</span>
        {description ? <small>{description}</small> : null}
      </div>
      {actions ? <div className="section-actions">{actions}</div> : null}
    </div>
  );
};

export default SectionHeader;
