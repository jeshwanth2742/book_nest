import React, { useCallback, useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { listBooks } from '../services/bookService';
import { getWishlist, addToWishlist, removeFromWishlist } from '../services/wishlistService';
import { useAuth } from '../hooks/useAuth';
import BookGrid from '../components/BookGrid';
import FilterPanel from '../components/FilterPanel';
import SearchBar from '../components/SearchBar';
import Pagination from '../components/Pagination';
import { extractErrorMessage } from '../services/api';
import './Books.css';

export default function Books() {
  const { isAuthenticated } = useAuth();
  const [searchParams, setSearchParams] = useSearchParams();
  const [page, setPage] = useState(0);
  const [pageData, setPageData] = useState({ content: [], totalPages: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [wishlistedIds, setWishlistedIds] = useState(new Set());

  const filters = {
    query: searchParams.get('query') || '',
    category: searchParams.get('category') || '',
    difficulty: searchParams.get('difficulty') || '',
    maxPrice: searchParams.get('maxPrice') || '',
    sort: searchParams.get('sort') || '',
  };

  const fetchBooks = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [sortField, sortDir] = filters.sort ? filters.sort.split(',') : [];
      const data = await listBooks({
        query: filters.query,
        category: filters.category,
        difficulty: filters.difficulty,
        maxPrice: filters.maxPrice,
        page,
        size: 12,
        sort: sortField ? `${sortField},${sortDir}` : undefined,
      });
      setPageData(data);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [searchParams, page]);

  useEffect(() => { fetchBooks(); }, [fetchBooks]);

  useEffect(() => {
    if (!isAuthenticated) { setWishlistedIds(new Set()); return; }
    getWishlist().then((items) => setWishlistedIds(new Set(items.map((i) => i.book.id)))).catch(() => {});
  }, [isAuthenticated]);

  const updateFilters = (nextFilters) => {
    const params = {};
    Object.entries(nextFilters).forEach(([key, val]) => { if (val) params[key] = val; });
    setSearchParams(params);
    setPage(0);
  };

  const handleSearch = (query) => updateFilters({ ...filters, query });

  const handleToggleWishlist = async (book) => {
    if (!isAuthenticated) return;
    const isWishlisted = wishlistedIds.has(book.id);
    const next = new Set(wishlistedIds);
    try {
      if (isWishlisted) {
        next.delete(book.id);
        setWishlistedIds(next);
        await removeFromWishlist(book.id);
      } else {
        next.add(book.id);
        setWishlistedIds(next);
        await addToWishlist(book.id);
      }
    } catch (err) {
      // Revert optimistic update on failure
      setWishlistedIds(wishlistedIds);
    }
  };

  return (
    <div className="bn-books-page">
      <div className="bn-books-page__header">
        <h1>Discover Books</h1>
        <SearchBar initialValue={filters.query} onSearch={handleSearch} />
      </div>

      {error && <div className="bn-alert bn-alert-error">{error}</div>}

      <div className="bn-books-page__layout">
        <FilterPanel filters={filters} onChange={updateFilters} />
        <div className="bn-books-page__results">
          <BookGrid
            books={pageData.content}
            loading={loading}
            wishlistedIds={wishlistedIds}
            onToggleWishlist={handleToggleWishlist}
          />
          <Pagination page={page} totalPages={pageData.totalPages} onPageChange={setPage} />
        </div>
      </div>
    </div>
  );
}
