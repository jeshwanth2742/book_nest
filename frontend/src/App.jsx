import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { CartProvider } from './context/CartContext';
import ProtectedRoute from './components/ProtectedRoute';
import AppLayout from './components/AppLayout';

import Login from './pages/Login';
import Register from './pages/Register';
import Dashboard from './pages/Dashboard';
import Books from './pages/Books';
import BookDetailPage from './pages/BookDetailPage';
import Cart from './pages/Cart';
import Wishlist from './pages/Wishlist';
import Orders from './pages/Orders';
import Library from './pages/Library';
import Chat from './pages/Chat';
import AdminBooks from './pages/AdminBooks';

function Shell({ children }) {
  return <AppLayout>{children}</AppLayout>;
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <CartProvider>
          <Routes>
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />

            <Route path="/books" element={<Shell><Books /></Shell>} />
            <Route path="/books/:id" element={<Shell><BookDetailPage /></Shell>} />

            <Route
              path="/dashboard"
              element={<ProtectedRoute><Shell><Dashboard /></Shell></ProtectedRoute>}
            />
            <Route
              path="/cart"
              element={<ProtectedRoute><Shell><Cart /></Shell></ProtectedRoute>}
            />
            <Route
              path="/wishlist"
              element={<ProtectedRoute><Shell><Wishlist /></Shell></ProtectedRoute>}
            />
            <Route
              path="/orders"
              element={<ProtectedRoute><Shell><Orders /></Shell></ProtectedRoute>}
            />
            <Route
              path="/library"
              element={<ProtectedRoute><Shell><Library /></Shell></ProtectedRoute>}
            />
            <Route
              path="/chat"
              element={<ProtectedRoute><Shell><Chat /></Shell></ProtectedRoute>}
            />
            <Route
              path="/admin/books"
              element={<ProtectedRoute adminOnly><Shell><AdminBooks /></Shell></ProtectedRoute>}
            />

            <Route path="/" element={<Navigate to="/dashboard" replace />} />
            <Route path="*" element={<Navigate to="/dashboard" replace />} />
          </Routes>
        </CartProvider>
      </AuthProvider>
    </BrowserRouter>
  );
}
