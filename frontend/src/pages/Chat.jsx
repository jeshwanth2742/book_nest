import React, { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { sendChatMessage } from '../services/chatService';
import BookCover from '../components/BookCover';
import { extractErrorMessage } from '../services/api';
import './Chat.css';

const SUGGESTIONS = [
  'Find beginner Java books under ₹500',
  'What should I read next?',
  'Show highly rated Python books',
  'Recommend a fantasy novel',
];

const WELCOME_MESSAGE = {
  role: 'assistant',
  text: "Hi! I'm BookNest AI. Ask me for a genre, price range, or say \"what should I read next?\" and I'll search the real BookNest catalogue for you.",
  books: [],
};

export default function Chat() {
  const [messages, setMessages] = useState([WELCOME_MESSAGE]);
  const [input, setInput] = useState('');
  const [sending, setSending] = useState(false);
  const [error, setError] = useState('');
  const scrollRef = useRef(null);

  useEffect(() => {
    scrollRef.current?.scrollTo({ top: scrollRef.current.scrollHeight, behavior: 'smooth' });
  }, [messages, sending]);

  const send = async (text) => {
    const trimmed = text.trim();
    if (!trimmed || sending) return;

    setMessages((prev) => [...prev, { role: 'user', text: trimmed }]);
    setInput('');
    setError('');
    setSending(true);

    try {
      const res = await sendChatMessage(trimmed);
      setMessages((prev) => [...prev, { role: 'assistant', text: res.reply, books: res.books, aiGenerated: res.aiGenerated }]);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSending(false);
    }
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    send(input);
  };

  return (
    <div className="bn-chat-page">
      <div className="bn-chat-header">
        <h1>BookNest AI</h1>
        <p>Ask for a book, genre, or price range — answers are grounded in our real catalogue.</p>
      </div>

      <div className="bn-chat-window bn-panel" ref={scrollRef}>
        {messages.map((msg, i) => (
          <ChatBubble key={i} message={msg} />
        ))}
        {sending && (
          <div className="bn-chat-bubble bn-chat-bubble--assistant">
            <div className="bn-chat-typing"><span /><span /><span /></div>
          </div>
        )}
      </div>

      {error && <div className="bn-alert bn-alert-error">{error}</div>}

      <div className="bn-chat-suggestions">
        {SUGGESTIONS.map((s) => (
          <button key={s} type="button" className="bn-pill bn-chat-suggestion" onClick={() => send(s)} disabled={sending}>
            {s}
          </button>
        ))}
      </div>

      <form className="bn-chat-input" onSubmit={handleSubmit}>
        <input
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Ask for a book…"
          disabled={sending}
        />
        <button className="bn-btn bn-btn-primary" type="submit" disabled={sending || !input.trim()}>
          Send
        </button>
      </form>
    </div>
  );
}

function ChatBubble({ message }) {
  const isUser = message.role === 'user';
  return (
    <div className={`bn-chat-bubble ${isUser ? 'bn-chat-bubble--user' : 'bn-chat-bubble--assistant'}`}>
      <p>{message.text}</p>
      {!isUser && message.aiGenerated === false && (
        <span className="bn-chat-bubble__fallback-tag">Catalogue fallback (AI unavailable)</span>
      )}
      {message.books?.length > 0 && (
        <div className="bn-chat-bubble__books">
          {message.books.map((book) => (
            <Link to={`/books/${book.id}`} key={book.id} className="bn-chat-book">
              <div className="bn-chat-book__cover">
                <BookCover title={book.title} category={book.category} author={book.author} />
              </div>
              <div className="bn-chat-book__info">
                <strong>{book.title}</strong>
                <span>{book.author}</span>
                <span>₹{book.price} · ★ {book.rating?.toFixed(1)}</span>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
}
