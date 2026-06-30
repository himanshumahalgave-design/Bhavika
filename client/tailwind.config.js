/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        darkBg: "#07050A",
        neonGreen: "#00FFCC",
        neonCyan: "#00E5FF",
        darkCard: "rgba(255, 255, 255, 0.03)"
      }
    },
  },
  plugins: [],
}
