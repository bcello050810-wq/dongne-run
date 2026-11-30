import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    // 개발 중에는 /api 요청을 스프링 서버(8080)로 넘긴다. 브라우저 입장에서는 같은 주소라 CORS 문제가 없다.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
});