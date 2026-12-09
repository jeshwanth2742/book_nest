import React from 'react';
import BookCard from './BookCard';
import LoadingState from './LoadingState';
import EmptyState from './EmptyState';
import './BookGrid.css';

export default function BookGrid({ books, loading, wishlistedIds = new Set(), onToggleWishlist, scores = {} }) {
  if (loading) {
    return <LoadingState label="Fetching books…" />;
  }
  if (!books || books.length === 0) {
    return <EmptyState title="No books found" subtitle="Try adjusting your search or filters." />;
  }
  return (
    <div className="bn-book-grid">
      {books.map((book) => (
        <BookCard
          key={book.id}
          book={book}
          isWishlisted={wishlistedIds.has(book.id)}
          onToggleWishlist={onToggleWishlist}
          matchScore={scores[book.id]}
        />
      ))}
    </div>
  );
}
