module.exports = {
  content: [
    "./app/src/main/assets/driver-app.html",
    "./app/src/main/assets/driver-app.js"
  ],
  theme: {
    extend: {
      fontFamily: {
        sans: ["Inter", "sans-serif"],
        mono: ["JetBrains Mono", "monospace"]
      },
      colors: {
        artalog: {
          navy: "#0F2A4A",
          blue: "#1D4ED8",
          light: "#EFF6FF",
          amber: "#F59E0B",
          emerald: "#10B981",
          red: "#DC2626"
        }
      }
    }
  },
  plugins: []
};
