import type { NextConfig } from 'next';

const nextConfig: NextConfig = {
  serverExternalPackages: ['node:sqlite'],
  // Expose exact PRD paths (/v2/...) as rewrites to Next.js API routes (/api/v2/...)
  async rewrites() {
    return [
      {
        source: '/v2/:path*',
        destination: '/api/v2/:path*',
      },
    ];
  },
};

export default nextConfig;
