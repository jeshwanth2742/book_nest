import React from 'react';

const CATEGORIES = [
  'Programming', 'Java', 'Python', 'Web Development', 'Database', 'AI',
  'Machine Learning', 'Data Science', 'Cloud', 'Cybersecurity', 'DevOps',
  'Software Engineering', 'Fiction', 'Mystery', 'Fantasy', 'Self Development', 'Business',
];

const DIFFICULTIES = ['Beginner', 'Intermediate', 'Advanced'];

export default function FilterPanel({ filters, onChange }) {
  const update = (patch) => onChange({ ...filters, ...patch });

  return (
    <div className="bn-panel bn-filter-panel">
      <h4>Filters</h4>

      <div className="bn-field">
        <label htmlFor="filter-category">Category</label>
        <select
          id="filter-category"
          value={filters.category || ''}
          onChange={(e) => update({ category: e.target.value })}
        >
          <option value="">All categories</option>
          {CATEGORIES.map((c) => (
            <option key={c} value={c}>{c}</option>
          ))}
        </select>
      </div>

      <div className="bn-field">
        <label htmlFor="filter-difficulty">Difficulty</label>
        <select
          id="filter-difficulty"
          value={filters.difficulty || ''}
          onChange={(e) => update({ difficulty: e.target.value })}
        >
          <option value="">Any level</option>
          {DIFFICULTIES.map((d) => (
            <option key={d} value={d}>{d}</option>
          ))}
        </select>
      </div>

      <div className="bn-field">
        <label htmlFor="filter-max-price">Max price: ₹{filters.maxPrice || 999}</label>
        <input
          id="filter-max-price"
          type="range"
          min="249"
          max="999"
          step="10"
          value={filters.maxPrice || 999}
          onChange={(e) => update({ maxPrice: e.target.value })}
        />
      </div>

      <div className="bn-field">
        <label htmlFor="filter-sort">Sort by</label>
        <select
          id="filter-sort"
          value={filters.sort || ''}
          onChange={(e) => update({ sort: e.target.value })}
        >
          <option value="">Relevance</option>
          <option value="rating,desc">Highest rated</option>
          <option value="price,asc">Price: low to high</option>
          <option value="price,desc">Price: high to low</option>
        </select>
      </div>

      <button
        type="button"
        className="bn-btn bn-btn-ghost bn-btn-full"
        onClick={() => onChange({ query: filters.query })}
      >
        Clear filters
      </button>
    </div>
  );
}
