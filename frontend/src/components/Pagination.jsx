import React from 'react';

export default function Pagination({ page, totalPages, onPageChange }) {
  if (totalPages <= 1) return null;

  return (
    <div className="bn-pagination">
      <button className="bn-btn bn-btn-secondary" disabled={page <= 0} onClick={() => onPageChange(page - 1)}>
        ← Prev
      </button>
      <span>Page {page + 1} of {totalPages}</span>
      <button className="bn-btn bn-btn-secondary" disabled={page >= totalPages - 1} onClick={() => onPageChange(page + 1)}>
        Next →
      </button>
    </div>
  );
}
