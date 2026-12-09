import React, { useEffect, useState } from 'react';
import { getDashboardSummary } from '../services/dashboardService';
import { useAuth } from '../hooks/useAuth';
import RecommendationShelf from '../components/RecommendationShelf';
import BookCover from '../components/BookCover';
import LoadingState from '../components/LoadingState';
import EmptyState from '../components/EmptyState';
import { Link } from 'react-router-dom';
import { extractErrorMessage } from '../services/api';
import './Dashboard.css';

export default function Dashboard() {
  const { user } = useAuth();
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let mounted = true;
    setLoading(true);
    getDashboardSummary()
      .then((data) => mounted && setSummary(data))
      .catch((err) => mounted && setError(extractErrorMessage(err)))
      .finally(() => mounted && setLoading(false));
    return () => { mounted = false; };
  }, []);

  const hour = new Date().getHours();
  const greeting = hour < 12 ? 'Good morning' : hour < 18 ? 'Good afternoon' : 'Good evening';

  if (loading) return <LoadingState label="Preparing your reading space…" />;
  if (error) return <div className="bn-alert bn-alert-error">{error}</div>;

  return (
    <div className="bn-dashboard">
      <div className="bn-dashboard__hero">
        <h1>{greeting}, {summary?.userName || user?.name}</h1>
        <p>Your personalized reading space</p>
      </div>

      <div className="bn-dashboard__stats">
        <StatTile label="Books Viewed" value={summary?.booksViewed ?? 0} icon="👁️" />
        <StatTile label="Saved" value={summary?.booksSaved ?? 0} icon="♡" />
        <StatTile label="Orders" value={summary?.totalOrders ?? 0} icon="🧾" />
        <StatTile label="Top Interest" value={summary?.topCategory ?? '—'} icon="✨" isText />
      </div>

      <section className="bn-dashboard__section">
        <h3>Continue Exploring</h3>
        {summary?.continueExploring?.length ? (
          <div className="bn-shelf__row">
            {summary.continueExploring.map((book) => (
              <Link to={`/books/${book.id}`} key={book.id} className="bn-shelf__item">
                <div className="bn-shelf__cover">
                  <BookCover title={book.title} category={book.category} author={book.author} />
                </div>
                <div className="bn-shelf__title">{book.title}</div>
              </Link>
            ))}
          </div>
        ) : (
          <EmptyState
            title="You haven't explored any books yet"
            subtitle="Open a few books in the catalogue to see them here."
            action={<Link to="/books" className="bn-btn bn-btn-primary">Browse the catalogue</Link>}
          />
        )}
      </section>

      <RecommendationShelf
        title="Personalized For You"
        recommendations={summary?.personalizedForYou}
        loading={false}
      />

      <section id="for-you" className="bn-dashboard__ai-teaser bn-panel">
        <div>
          <h3>BookNest AI</h3>
          <p>Ask for a book recommendation, a genre, or a price range — BookNest AI searches the real catalogue for you.</p>
        </div>
        <Link to="/chat" className="bn-btn bn-btn-primary">Ask BookNest AI</Link>
      </section>
    </div>
  );
}

function StatTile({ label, value, icon, isText }) {
  return (
    <div className="bn-stat-tile">
      <span className="bn-stat-tile__icon">{icon}</span>
      <div>
        <div className={`bn-stat-tile__value ${isText ? 'is-text' : ''}`}>{value}</div>
        <div className="bn-stat-tile__label">{label}</div>
      </div>
    </div>
  );
}
