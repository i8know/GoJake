'use client';

import React from 'react';

interface MobileShellProps {
  children: React.ReactNode;
  activeScreenId?: string;
  liteMode?: boolean;
}

export function MobileShell({ children, activeScreenId, liteMode = false }: MobileShellProps) {
  return (
    <div className="min-h-screen bg-slate-950/95 flex justify-center sm:py-6 sm:px-4">
      {/* Mobile Super-App Viewport (390-412px ergonomics) */}
      <main
        data-screen-id={activeScreenId}
        className={`w-full max-w-[412px] min-h-screen sm:min-h-[844px] ${
          liteMode ? 'bg-white' : 'bg-[#F9F9FF]'
        } sm:rounded-[34px] sm:border sm:border-white/15 shadow-2xl relative flex flex-col justify-between overflow-x-hidden`}
      >
        {children}
      </main>
    </div>
  );
}
