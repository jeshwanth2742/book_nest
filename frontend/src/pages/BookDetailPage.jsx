import React, { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { getBook } from '../services/bookService';
import { addToWishlist, removeFromWishlist, getWishlist } from '../services/wishlistService';
import { useCart } from '../hooks/useCart';
import { useAuth } from '../hooks/useAuth';
import BookCover from '../components/BookCover';
import LoadingState from '../components/LoadingState';
import { extractErrorMessage } from '../services/api';
import './BookDetailPage.css';

export default function BookDetailPage() {
  const { id } = useParams();
  const { isAuthenticated } = useAuth();
  const { add } = useCart();
  const [book, setBook] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [isWishlisted, setIsWishlisted] = useState(false);
  const [message, setMessage] = useState('');

  useEffect(() => {
    let mounted = true;
    setLoading(true);
    setError('');
    getBook(id)
      .then((data) => mounted && setBook(data))
      .catch((err) => mounted && setError(extractErrorMessage(err)))
      .finally(() => mounted && setLoading(false));
    return () => { mounted = false; };
  }, [id]);

  useEffect(() => {
    if (!isAuthenticated) return;
    getWishlist().then((items) => setIsWishlisted(items.some((i) => String(i.book.id) === String(id)))).catch(() => {});
  }, [id, isAuthenticated]);

  const handleAddToCart = async () => {
    await add(book.id, 1);
    setMessage('Added to your cart.');
    setTimeout(() => setMessage(''), 2500);
  };

  const handleToggleWishlist = async () => {
    if (isWishlisted) {
      await removeFromWishlist(book.id);
      setIsWishlisted(false);
    } else {
      await addToWishlist(book.id);
      setIsWishlisted(true);
    }
  };

  if (loading) return <LoadingState label="Opening this book…" />;
  if (error) return <div className="bn-alert bn-alert-error">{error}</div>;
  if (!book) return null;

  return (
    <div className="bn-book-detail">
      <Link to="/books" className="bn-book-detail__back">← Back to catalogue</Link>
      <div className="bn-book-detail__layout">
        <div className="bn-book-detail__cover">
          <BookCover title={book.title} category={book.category} author={book.author} />
        </div>
        <div className="bn-book-detail__info">
          <span className="bn-pill">{book.category}</span>
          <h1>{book.title}</h1>
          <p className="bn-book-detail__author">by {book.author}</p>

          <div className="bn-book-detail__meta">
            <span>★ {book.rating?.toFixed(1)} rating</span>
            <span>{book.difficultyLevel}</span>
            <span className="bn-book-detail__price">₹{book.price}</span>
          </div>

          <p className="bn-book-detail__description">{book.description}</p>

          <div className="bn-book-detail__tags">
            {book.tags?.map((tag) => <span key={tag} className="bn-pill">{tag}</span>)}
          </div>

          {message && <div className="bn-alert bn-alert-success">{message}</div>}

          {isAuthenticated ? (
            <div className="bn-book-detail__actions">
              <button className="bn-btn bn-btn-primary" onClick={handleAddToCart}>Add to Cart</button>
              <button className="bn-btn bn-btn-secondary" onClick={handleToggleWishlist}>
                {isWishlisted ? '♥ Wishlisted' : '♡ Add to Wishlist'}
              </button>
            </div>
          ) : (
            <Link to="/login" className="bn-btn bn-btn-primary">Sign in to purchase</Link>
          )}
        </div>
      </div>
    </div>
  );
}
