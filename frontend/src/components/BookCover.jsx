import React from 'react';

// Category -> gradient palette. Purely local/generated, no network image dependency.
const PALETTES = {
  Programming: ['#7A4B2A', '#C77B3E'],
  Java: ['#5A3419', '#B4623A'],
  Python: ['#2F5D50', '#6FA98A'],
  'Web Development': ['#3E5C76', '#7FA6C9'],
  Database: ['#4A4E69', '#9A8C98'],
  AI: ['#5B3A66', '#A26DB0'],
  'Machine Learning': ['#3D405B', '#81B29A'],
  'Data Science': ['#264653', '#2A9D8F'],
  Cloud: ['#1D3557', '#457B9D'],
  Cybersecurity: ['#2B2118', '#B4443A'],
  DevOps: ['#3A506B', '#5BC0BE'],
  'Software Engineering': ['#403D39', '#CCC5B9'],
  Fiction: ['#6B4226', '#D9A066'],
  Mystery: ['#22223B', '#4A4E69'],
  Fantasy: ['#4C1D95', '#A78BFA'],
  'Self Development': ['#7A4B2A', '#E9C46A'],
  Business: ['#1B4332', '#40916C'],
};

function hashString(str) {
  let hash = 0;
  for (let i = 0; i < str.length; i++) {
    hash = (hash << 5) - hash + str.charCodeAt(i);
    hash |= 0;
  }
  return Math.abs(hash);
}

function wrapTitle(title, maxCharsPerLine = 16) {
  const words = title.split(' ');
  const lines = [];
  let current = '';
  words.forEach((word) => {
    if ((current + ' ' + word).trim().length > maxCharsPerLine) {
      lines.push(current.trim());
      current = word;
    } else {
      current = (current + ' ' + word).trim();
    }
  });
  if (current) lines.push(current.trim());
  return lines.slice(0, 4);
}

export default function BookCover({ title, category, author, className }) {
  const [colorA, colorB] = PALETTES[category] || ['#7A4B2A', '#C77B3E'];
  const seed = hashString(title || category || 'booknest');
  const patternId = `bn-pattern-${seed}`;
  const gradId = `bn-grad-${seed}`;
  const lines = wrapTitle(title || 'Untitled');

  return (
    <svg viewBox="0 0 240 320" className={className} role="img" aria-label={`Cover for ${title}`}>
      <defs>
        <linearGradient id={gradId} x1="0" y1="0" x2="1" y2="1">
          <stop offset="0%" stopColor={colorA} />
          <stop offset="100%" stopColor={colorB} />
        </linearGradient>
        <pattern id={patternId} width="24" height="24" patternUnits="userSpaceOnUse" patternTransform={`rotate(${seed % 45})`}>
          <circle cx="2" cy="2" r="1.4" fill="rgba(255,255,255,0.18)" />
        </pattern>
      </defs>
      <rect width="240" height="320" rx="10" fill={`url(#${gradId})`} />
      <rect width="240" height="320" rx="10" fill={`url(#${patternId})`} />
      <rect x="14" y="14" width="212" height="292" rx="6" fill="none" stroke="rgba(255,255,255,0.35)" strokeWidth="1.5" />
      <text x="30" y="60" fontSize="11" fill="rgba(255,255,255,0.85)" fontFamily="Georgia, serif" letterSpacing="2">
        BOOKNEST
      </text>
      <g transform="translate(30, 130)">
        {lines.map((line, i) => (
          <text
            key={i}
            x="0"
            y={i * 26}
            fontSize="19"
            fontWeight="700"
            fill="#fff"
            fontFamily="Georgia, serif"
          >
            {line}
          </text>
        ))}
      </g>
      {author && (
        <text x="30" y="284" fontSize="12" fill="rgba(255,255,255,0.8)" fontFamily="Georgia, serif">
          {author}
        </text>
      )}
    </svg>
  );
}
