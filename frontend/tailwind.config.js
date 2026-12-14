/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        cinema: {
          bg: '#0B0E14',
          surface: '#131824',
          elevated: '#1B2232',
          border: '#273147',
          red: '#E50914',
          'red-hover': '#F6121D',
          gold: '#F5B841',
          silver: '#94A3B8',
          premium: '#A855F7',
        },
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', '-apple-system', 'sans-serif'],
      },
    },
  },
  plugins: [],
};
