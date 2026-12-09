import React from 'react';

export default function EmptyState({ title = 'Nothing here yet', subtitle, action }) {
  return (
    <div className="bn-empty">
      <h3>{title}</h3>
      {subtitle && <p>{subtitle}</p>}
      {action}
    </div>
  );
}
