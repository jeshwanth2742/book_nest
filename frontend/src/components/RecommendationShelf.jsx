import React from 'react';
import { Link } from 'react-router-dom';
import BookCover from './BookCover';
import LoadingState from './LoadingState';
import EmptyState from './EmptyState';
import './RecommendationShelf.css';

export default function RecommendationShelf({ title, recommendations, loading }) {
  return (
    <section className="bn-shelf">
      <h3>{title}</h3>
      {loading ? (
        <LoadingState label="Curating picks for you…" />
      ) : !recommendations || recommendations.length === 0 ? (
        <EmptyState title="No recommendations yet" subtitle="Browse a few books and we'll learn your taste." />
      ) : (
        <div className="bn-shelf__row">
          {recommendations.map(({ book, reason, score }) => (
            <Link to={`/books/${book.id}`} className="bn-shelf__item" key={book.id}>
              <div className="bn-shelf__cover">
                <BookCover title={book.title} category={book.category} author={book.author} />
              </div>
              <div className="bn-shelf__title">{book.title}</div>
              <div className="bn-shelf__reason">{reason}</div>
            </Link>
          ))}
        </div>
      )}
    </section>
  );
}
