import React, { useEffect, useState } from 'react';
import { listBooks, createBook, updateBook, deleteBook } from '../services/bookService';
import LoadingState from '../components/LoadingState';
import { extractErrorMessage } from '../services/api';
import './AdminBooks.css';

const EMPTY_FORM = {
  title: '', author: '', category: '', tags: '', description: '',
  price: '', rating: '', difficultyLevel: 'Beginner', coverImage: '',
};

export default function AdminBooks() {
  const [books, setBooks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);
  const [saving, setSaving] = useState(false);

  const load = () => {
    setLoading(true);
    listBooks({ page: 0, size: 50 })
      .then((data) => setBooks(data.content))
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const resetForm = () => {
    setForm(EMPTY_FORM);
    setEditingId(null);
  };

  const handleEdit = (book) => {
    setForm({
      title: book.title,
      author: book.author,
      category: book.category,
      tags: (book.tags || []).join(', '),
      description: book.description || '',
      price: book.price,
      rating: book.rating,
      difficultyLevel: book.difficultyLevel || 'Beginner',
      coverImage: book.coverImage || '',
    });
    setEditingId(book.id);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this book? This cannot be undone.')) return;
    try {
      await deleteBook(id);
      setBooks((prev) => prev.filter((b) => b.id !== id));
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setSaving(true);
    try {
      const payload = {
        ...form,
        price: parseFloat(form.price),
        rating: form.rating ? parseFloat(form.rating) : undefined,
        tags: form.tags.split(',').map((t) => t.trim()).filter(Boolean),
      };
      if (editingId) {
        await updateBook(editingId, payload);
        setSuccess('Book updated.');
      } else {
        await createBook(payload);
        setSuccess('Book created.');
      }
      resetForm();
      load();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="bn-admin-page">
      <h1>Manage Books</h1>

      <form className="bn-panel bn-admin-form" onSubmit={handleSubmit}>
        <h3>{editingId ? `Editing #${editingId}` : 'Add a new book'}</h3>
        {error && <div className="bn-alert bn-alert-error">{error}</div>}
        {success && <div className="bn-alert bn-alert-success">{success}</div>}

        <div className="bn-admin-form__grid">
          <div className="bn-field">
            <label>Title</label>
            <input required value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} />
          </div>
          <div className="bn-field">
            <label>Author</label>
            <input required value={form.author} onChange={(e) => setForm({ ...form, author: e.target.value })} />
          </div>
          <div className="bn-field">
            <label>Category</label>
            <input required value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })} />
          </div>
          <div className="bn-field">
            <label>Difficulty</label>
            <select value={form.difficultyLevel} onChange={(e) => setForm({ ...form, difficultyLevel: e.target.value })}>
              <option>Beginner</option>
              <option>Intermediate</option>
              <option>Advanced</option>
            </select>
          </div>
          <div className="bn-field">
            <label>Price (₹)</label>
            <input required type="number" min="1" value={form.price} onChange={(e) => setForm({ ...form, price: e.target.value })} />
          </div>
          <div className="bn-field">
            <label>Rating (0-5)</label>
            <input type="number" step="0.1" min="0" max="5" value={form.rating} onChange={(e) => setForm({ ...form, rating: e.target.value })} />
          </div>
          <div className="bn-field bn-admin-form__span2">
            <label>Tags (comma separated)</label>
            <input value={form.tags} onChange={(e) => setForm({ ...form, tags: e.target.value })} />
          </div>
          <div className="bn-field bn-admin-form__span2">
            <label>Description</label>
            <textarea rows={3} value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
          </div>
        </div>

        <div className="bn-admin-form__actions">
          <button className="bn-btn bn-btn-primary" disabled={saving} type="submit">
            {saving ? 'Saving…' : editingId ? 'Update Book' : 'Create Book'}
          </button>
          {editingId && (
            <button type="button" className="bn-btn bn-btn-ghost" onClick={resetForm}>Cancel edit</button>
          )}
        </div>
      </form>

      <h3 className="bn-admin-list-title">Catalogue ({books.length} shown)</h3>
      {loading ? (
        <LoadingState label="Loading books…" />
      ) : (
        <div className="bn-admin-table-wrap bn-panel">
          <table className="bn-admin-table">
            <thead>
              <tr>
                <th>Title</th><th>Category</th><th>Price</th><th>Rating</th><th></th>
              </tr>
            </thead>
            <tbody>
              {books.map((book) => (
                <tr key={book.id}>
                  <td>{book.title}</td>
                  <td>{book.category}</td>
                  <td>₹{book.price}</td>
                  <td>★ {book.rating?.toFixed(1)}</td>
                  <td className="bn-admin-table__actions">
                    <button className="bn-btn bn-btn-ghost" onClick={() => handleEdit(book)}>Edit</button>
                    <button className="bn-btn bn-btn-ghost" onClick={() => handleDelete(book.id)}>Delete</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
