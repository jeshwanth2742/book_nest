import React, { useState } from 'react';

export default function SearchBar({ initialValue = '', onSearch, placeholder = 'Search books, authors, tags…' }) {
  const [value, setValue] = useState(initialValue);

  const submit = (e) => {
    e.preventDefault();
    onSearch(value.trim());
  };

  return (
    <form className="bn-searchbar" onSubmit={submit} role="search">
      <input
        type="search"
        value={value}
        onChange={(e) => setValue(e.target.value)}
        placeholder={placeholder}
        aria-label="Search books"
      />
      <button type="submit" className="bn-btn bn-btn-primary">Search</button>
    </form>
  );
}
