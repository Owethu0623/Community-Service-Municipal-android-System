import React from 'react';

interface MsmpEmblemProps {
  size?: number;
  containerBg?: string;
  foreground?: string;
  accent?: string;
}

export const MsmpEmblem: React.FC<MsmpEmblemProps> = ({
  size = 64,
  containerBg = 'rgba(255, 255, 255, 0.14)',
  foreground = '#FFFFFF',
  accent = '#DCE8F5'
}) => {
  const radius = Math.round(size * 0.24);
  const svgSize = Math.round(size * 0.64);

  return (
    <div
      style={{
        width: size,
        height: size,
        borderRadius: radius,
        backgroundColor: containerBg
      }}
      className="flex shrink-0 items-center justify-center"
      aria-hidden="true"
    >
      <svg width={svgSize} height={svgSize} viewBox="0 0 100 100" fill="none">
        <path d="M50 8 L92 34 L8 34 Z" fill={foreground} />
        <rect x="11" y="37" width="78" height="7" rx="2" fill={accent} />
        <rect x="16" y="47" width="9" height="34" rx="2" fill={foreground} />
        <rect x="36" y="47" width="9" height="34" rx="2" fill={foreground} />
        <rect x="55" y="47" width="9" height="34" rx="2" fill={foreground} />
        <rect x="75" y="47" width="9" height="34" rx="2" fill={foreground} />
        <rect x="6" y="84" width="88" height="9" rx="3" fill={accent} />
      </svg>
    </div>
  );
};
