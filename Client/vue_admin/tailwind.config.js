/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        // --- 既有設定 ---
        background: "#ffffff",
        foreground: "#212121",
        
        // --- 🎨 新增：馬卡龍療癒色票 ---
        "fresh-teal": "#85CBCC",    // 清爽湖水綠 (主按鈕、強調)
        "powder-blue": "#A8DEE0",   // 粉霧天空藍 (背景、次要區塊)
        "cream-vanilla": "#F9E2AE", // 奶油香草黃 (卡片背景、提示)
        "soft-peach": "#FBC78D",    // 柔和蜜桃橘 (警告、柔和強調)
        "spring-green": "#A7D676",  // 初春嫩草綠 (成功、通過)
        
        // --- 延伸深色系 (用於文字或 hover 狀態，基於原色調深) ---
        "teal-dark": "#5BA6A7",
        "peach-dark": "#E5A055",
        "green-dark": "#7CA84D",
      },
      fontSize: {
        base: ['16px', '24px'],
      }
    },
  },
  plugins: [],
}