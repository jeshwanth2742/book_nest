import React from 'react';

export default function LoadingState({ label = 'Loading your books…' }) {
  return (
    <div className="bn-loading">
      <div className="bn-spinner" />
      <span>{label}</span>
    </div>
  );
}
