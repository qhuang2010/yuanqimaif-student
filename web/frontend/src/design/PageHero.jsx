import React from 'react';

const PageHero = ({
  badge,
  accentBadge,
  title,
  description,
  side = null,
  className = '',
}) => {
  return (
    <div className={`page-hero ${className}`.trim()}>
      <div className="page-hero-main">
        {(badge || accentBadge) && (
          <div className="page-hero-kickers">
            {badge ? <span className="page-hero-kicker">{badge}</span> : null}
            {accentBadge ? <span className="page-hero-kicker accent">{accentBadge}</span> : null}
          </div>
        )}
        <h2>{title}</h2>
        {description ? <p>{description}</p> : null}
      </div>
      {side ? <div className="page-hero-side">{side}</div> : null}
    </div>
  );
};

export default PageHero;
