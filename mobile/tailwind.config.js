const fs = require('fs');
const paletteSource = fs.readFileSync('./src/constants/colors.ts', 'utf8');
const token = (name) => {
  const match = paletteSource.match(new RegExp(`\\b${name}:\\s*[\"'](#[0-9A-Fa-f]{6})`));
  if (!match) throw new Error(`Missing color token: ${name}`);
  return match[1];
};

/** @type {import('tailwindcss').Config} */
module.exports = {
  darkMode: 'class',
  content: ['./src/**/*.{js,jsx,ts,tsx}', './components/**/*.{js,jsx,ts,tsx}'],
  presets: [require('nativewind/preset')],
  theme: {
    extend: {
      colors: {
        appBackground: token('background'),
        appSurface: token('surface'),
        textPrimary: token('text'),
        textSecondary: token('textSecondary'),
        appPrimary: token('primary'),
        appBorder: token('border'),
      },
    },
  },
  plugins: [],
};
