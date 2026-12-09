import React from 'react';
import Sidebar from './Sidebar';
import Navbar from './Navbar';

export default function AppLayout({ children }) {
  return (
    <div className="bn-app-shell">
      <Sidebar />
      <div>
        <Navbar />
        <main className="bn-main">{children}</main>
      </div>
    </div>
  );
}
