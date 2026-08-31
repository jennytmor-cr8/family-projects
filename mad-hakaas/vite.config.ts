import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import { viteSingleFile } from 'vite-plugin-singlefile';

// singleFile build produces one self-contained index.html (easy to share / open offline).
export default defineConfig({
  plugins: [react(), viteSingleFile()],
  build: { target: 'es2018', cssCodeSplit: false, assetsInlineLimit: 100000000 },
});
