import React, { useState } from 'react';
import { AlertTriangle, ArrowLeft, Info } from 'lucide-react';
import { DEMO_ANNOUNCEMENTS, PublicAnnouncement } from '../../types';

interface PublicAnnouncementsViewProps {
  onBack: () => void;
}

export const PublicAnnouncementsView: React.FC<PublicAnnouncementsViewProps> = ({ onBack }) => {
  const [selectedCategory, setSelectedCategory] = useState<string>('ALL');
  const [selectedNotice, setSelectedNotice] = useState<PublicAnnouncement | null>(null);

  const categories = [
    'ALL',
    'Water & Utilities',
    'Public Facilities',
    'Community Safety',
    'Municipal Governance'
  ];

  const filtered =
    selectedCategory === 'ALL'
      ? DEMO_ANNOUNCEMENTS
      : DEMO_ANNOUNCEMENTS.filter((a) => a.category === selectedCategory);

  return (
    <div className="relative flex min-h-full flex-col bg-[#F6F8FB]">
      <header className="sticky top-0 z-20 flex h-14 items-center bg-[#0F2744] px-2 text-white">
        <button
          type="button"
          onClick={onBack}
          aria-label="Navigate back"
          className="flex h-11 w-11 items-center justify-center rounded-lg text-white hover:bg-white/10"
        >
          <ArrowLeft className="h-5 w-5" />
        </button>
        <h1 className="flex-1 pr-11 text-center text-base font-semibold">Public Announcements</h1>
      </header>

      <div className="flex flex-1 flex-col gap-4 px-4 py-4">
        <div className="flex items-start gap-2.5 rounded-[14px] bg-[#EEF4FB] p-3.5 text-[#0F2744]">
          <Info className="mt-0.5 h-4 w-4 shrink-0" />
          <div>
            <p className="text-xs font-semibold">Local Demonstration Announcements</p>
            <p className="mt-0.5 text-xs leading-relaxed">
              Stored locally for demonstration and structured to connect to Module 6 (Notifications,
              Communication &amp; Document Management) in an upcoming batch.
            </p>
          </div>
        </div>

        <div className="flex flex-wrap gap-1.5">
          {categories.map((cat) => {
            const active = selectedCategory === cat;
            return (
              <button
                key={cat}
                type="button"
                onClick={() => setSelectedCategory(cat)}
                className={`min-h-[36px] rounded-[8px] border px-2.5 text-xs font-medium ${
                  active
                    ? 'border-[#0F2744] bg-[#0F2744] text-white'
                    : 'border-[#D5DEE9] bg-white text-[#516275]'
                }`}
              >
                {cat === 'ALL' ? `All (${DEMO_ANNOUNCEMENTS.length})` : cat}
              </button>
            );
          })}
        </div>

        <div className="flex flex-col gap-2.5">
          {filtered.map((ann) => (
            <button
              key={ann.id}
              type="button"
              onClick={() => setSelectedNotice(ann)}
              className={`w-full rounded-[16px] border bg-white p-4 text-left hover:border-[#2B5B84] ${
                ann.isUrgent ? 'border-[#B91C1C]/40' : 'border-[#E4EAF2]'
              }`}
            >
              <div className="flex items-center justify-between gap-2 text-[11px]">
                <span className="text-[#516275] tabular-nums">
                  {ann.category} · {ann.publishedDateLabel}
                </span>
                {ann.isUrgent && (
                  <span className="inline-flex items-center gap-1 font-semibold text-[#B91C1C]">
                    <AlertTriangle className="h-3 w-3" />
                    <span>Urgent</span>
                  </span>
                )}
              </div>
              <p className="mt-1.5 text-sm font-semibold text-[#102033]">{ann.title}</p>
              <p className="mt-1 text-xs leading-relaxed text-[#516275]">{ann.shortDescription}</p>
              <p className="mt-2 text-[11px] text-[#738496]">
                {ann.departmentSource} · Local Demo Notice
              </p>
            </button>
          ))}
        </div>
      </div>

      {selectedNotice && (
        <div className="absolute inset-0 z-40 flex items-center justify-center bg-[#091A2E]/60 p-4">
          <div className="w-full max-w-[340px] rounded-[18px] bg-white p-5 shadow-xl">
            <h3 className="text-base font-bold text-[#102033]">{selectedNotice.title}</h3>
            <p className="mt-1.5 text-xs font-semibold text-[#0F2744]">
              {selectedNotice.category} · {selectedNotice.publishedDateLabel}
            </p>
            <p className="mt-3 text-xs leading-relaxed text-[#516275]">
              {selectedNotice.fullBody}
            </p>
            <p className="mt-2.5 text-[11px] text-[#738496]">
              Source: {selectedNotice.departmentSource} (Local Demo)
            </p>
            <div className="mt-4 flex justify-end">
              <button
                type="button"
                onClick={() => setSelectedNotice(null)}
                className="min-h-[40px] rounded-[10px] bg-[#0F2744] px-4 text-xs font-semibold text-white hover:bg-[#1B3B63]"
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
