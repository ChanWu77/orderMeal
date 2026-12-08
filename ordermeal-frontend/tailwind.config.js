/**@type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors:{
        brand:{
          DEFAULT:'#f97316',
          dark:'#ea580c',
        }
      }
    },
  },
  plugins: [],
}