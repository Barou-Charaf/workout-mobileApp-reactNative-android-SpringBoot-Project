/** @type {import('tailwindcss').Config} */
module.exports = {
  content: ["./App.{js,jsx,ts,tsx}", "./src/**/*.{js,jsx,ts,tsx}"],
  presets: [require("nativewind/preset")],
  theme: {
    extend: {
      colors: {
        gym: {
          bg: "#080C0F",
          panel: "#11181D",
          card: "#182127",
          line: "#29363E",
          green: "#4ADE80",
          orange: "#F97316",
          text: "#F8FAFC",
          muted: "#94A3B8",
          danger: "#EF4444"
        }
      },
      boxShadow: {
        soft: "0 18px 40px rgba(0,0,0,0.28)"
      }
    }
  },
  plugins: []
};
