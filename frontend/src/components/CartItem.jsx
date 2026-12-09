import React from 'react';
import { Link } from 'react-router-dom';
import BookCover from './BookCover';
import './CartItem.css';

export default function CartItem({ item, onUpdateQuantity, onRemove }) {
  const { book, quantity, subtotal } = item;

  return (
    <div className="bn-cart-item">
      <Link to={`/books/${book.id}`} className="bn-cart-item__cover">
        <BookCover title={book.title} category={book.category} author={book.author} />
      </Link>
      <div className="bn-cart-item__info">
        <Link to={`/books/${book.id}`}><strong>{book.title}</strong></Link>
        <span className="bn-cart-item__author">{book.author}</span>
        <span className="bn-cart-item__price">₹{book.price}</span>
      </div>
      <div className="bn-cart-item__qty">
        <button className="bn-btn bn-btn-ghost" onClick={() => onUpdateQuantity(book.id, Math.max(1, quantity - 1))}>-</button>
        <span>{quantity}</span>
        <button className="bn-btn bn-btn-ghost" onClick={() => onUpdateQuantity(book.id, quantity + 1)}>+</button>
      </div>
      <div className="bn-cart-item__subtotal">₹{subtotal}</div>
      <button className="bn-btn bn-btn-ghost" onClick={() => onRemove(book.id)} aria-label="Remove">✕</button>
    </div>
  );
}
