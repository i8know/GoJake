'use client';

import React from 'react';
import Link from 'next/link';
import { CalendarClock, Home, Leaf, ShieldCheck } from 'lucide-react';

export type NavTab = 'home' | 'commute' | 'green' | 'profile';

interface BottomNavbarProps {
  activeTab: NavTab;
}

export function BottomNavbar({ activeTab }: BottomNavbarProps) {
  const tabs: Array<{
    id: NavTab;
    label: string;
    href: string;
    badge?: string;
    icon: React.ComponentType<{ className?: string }>;
  }> = [
    { id: 'home', label: 'Beranda', href: '/', icon: Home },
    { id: 'commute', label: 'GoCommute', href: '/commute', badge: 'R2.2', icon: CalendarClock },
    { id: 'green', label: 'GoGreen', href: '/gogreen', icon: Leaf },
    { id: 'profile', label: 'Profil', href: '/profile', icon: ShieldCheck },
  ];

  return (
    <nav className="sticky bottom-0 inset-x-0 bg-white/95 backdrop-blur-md border-t border-zinc-200/80 flex items-center justify-around h-16 px-2 z-40 shadow-[0_-4px_20px_rgba(17,24,39,0.06)]">
      {tabs.map((tab) => {
        const Icon = tab.icon;
        const isActive = activeTab === tab.id;
        return (
          <Link
            key={tab.id}
            href={tab.href}
            aria-current={isActive ? 'page' : undefined}
            className={`relative flex flex-col items-center justify-center w-20 h-14 rounded-xl transition-all active:scale-95 ${
              isActive ? 'text-[#00AA13] font-bold' : 'text-zinc-500 hover:text-zinc-800 font-medium'
            }`}
          >
            {tab.badge && (
              <span className="absolute top-0.5 right-2 bg-[#F59E0B] text-white text-[8px] font-extrabold px-1.5 py-0.5 rounded-full uppercase tracking-wider">
                {tab.badge}
              </span>
            )}
            <Icon className="w-5 h-5" />
            <span className="text-[11px] leading-tight mt-0.5">{tab.label}</span>
            {isActive && <span className="w-1 h-1 rounded-full bg-[#00AA13] mt-0.5" />}
          </Link>
        );
      })}
    </nav>
  );
}
