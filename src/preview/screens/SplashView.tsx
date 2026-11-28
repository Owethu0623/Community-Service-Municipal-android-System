import React, { useEffect } from 'react';
import { MsmpEmblem } from '../MsmpEmblem';

interface SplashViewProps {
  onComplete: () => void;
}

export const SplashView: React.FC<SplashViewProps> = ({ onComplete }) => {
  useEffect(() => {
    const timer = window.setTimeout(() => {
      onComplete();
    }, 1200);
    return () => window.clearTimeout(timer);
  }, [onComplete]);

  return (
    <div
      className="relative flex h-full min-h-[640px] flex-col items-center justify-center px-6 py-10 text-center"
      style={{
        background: 'linear-gradient(180deg, #091A2E 0%, #0F2744 55%, #1B3B63 100%)'
      }}
    >
      <div className="flex flex-col items-center gap-3.5">
        <MsmpEmblem size={88} />

        <h1 className="mt-1 text-[32px] font-bold tracking-tight text-white">MSMP</h1>
        <p className="max-w-[260px] text-base font-medium leading-snug text-[#DCE8F5]">
          Municipal Service Management Platform
        </p>

        <div className="mt-5 flex flex-col items-center gap-3">
          <div
            className="h-7 w-7 animate-spin rounded-full border-[2.5px] border-[#DCE8F5]/30 border-t-[#DCE8F5]"
            aria-label="Initializing"
          />
          <p className="text-xs text-white/80">Initializing municipal identity foundation...</p>
        </div>
      </div>

      <p className="absolute bottom-6 px-6 text-xs text-white/65">
        Unified Municipal Operations &amp; Citizen Services
      </p>
    </div>
  );
};
