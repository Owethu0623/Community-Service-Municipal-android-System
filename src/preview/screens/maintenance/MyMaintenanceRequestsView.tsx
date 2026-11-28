import React, { useMemo, useState } from 'react';
import {
  ArrowLeft,
  ChevronRight,
  Image as ImageIcon,
  MapPin,
  Plus,
  Search,
  Wrench
} from 'lucide-react';
import {
  AuthenticatedUser,
  MAINTENANCE_CATEGORIES_SEED,
  MAINTENANCE_STATUS_META,
  MaintenanceRequestFilter,
  MaintenanceRequestRecord
} from '../../types';
import { MaintenanceStatusBadge } from './maintenanceUi';

const FILTER_OPTIONS: { key: MaintenanceRequestFilter; label: string }[] = [
  { key: 'ALL', label: 'All' },
  { key: 'SUBMITTED', label: 'Submitted' },
  { key: 'UNDER_REVIEW', label: 'Under review' },
  { key: 'IN_PROGRESS', label: 'In progress' },
  { key: 'COMPLETED', label: 'Completed' },
  { key: 'REJECTED', label: 'Rejected' },
  { key: 'CANCELLED', label: 'Cancelled' }
];

interface MyMaintenanceRequestsViewProps {
  currentUser: AuthenticatedUser | null;
  requests: MaintenanceRequestRecord[];
  onBack: () => void;
  onReportNewIssue: () => void;
  onSelectRequest: (requestId: number) => void;
}

export const MyMaintenanceRequestsView: React.FC<MyMaintenanceRequestsViewProps> = ({
  currentUser,
  requests,
  onBack,
  onReportNewIssue,
  onSelectRequest
}) => {
  const [selectedFilter, setSelectedFilter] = useState<MaintenanceRequestFilter>('ALL');
  const [searchQuery, setSearchQuery] = useState('');

  const citizenRequests = useMemo(() => {
    if (!currentUser) return [];
    return requests
      .filter((r) => r.citizenUserId === currentUser.userId)
      .sort((a, b) => b.submittedAtEpochMillis - a.submittedAtEpochMillis);
  }, [currentUser, requests]);

  const filteredRequests = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return citizenRequests.filter((item) => {
      const bucket = MAINTENANCE_STATUS_META[item.currentStatus].filterBucket;
      const matchesFilter = selectedFilter === 'ALL' || bucket === selectedFilter;
      const matchesSearch =
        !q ||
        item.requestReference.toLowerCase().includes(q) ||
        item.title.toLowerCase().includes(q);
      return matchesFilter && matchesSearch;
    });
  }, [citizenRequests, searchQuery, selectedFilter]);

  return (
    <div className="flex min-h-full flex-col bg-[#F6F8FB]">
      <header className="sticky top-0 z-20 flex h-14 items-center justify-between bg-[#0F2744] px-3 text-white">
        <button
          type="button"
          onClick={onBack}
          aria-label="Back"
          className="flex h-11 w-11 items-center justify-center rounded-lg hover:bg-white/10"
        >
          <ArrowLeft className="h-5 w-5" />
        </button>
        <h1 className="truncate px-2 text-base font-semibold">My Maintenance Requests</h1>
        <button
          type="button"
          onClick={onReportNewIssue}
          aria-label="Report new maintenance issue"
          className="flex h-11 w-11 items-center justify-center rounded-lg hover:bg-white/10"
        >
          <Plus className="h-5 w-5" />
        </button>
      </header>

      <div className="flex flex-col gap-3.5 px-4 py-4">
        <button
          type="button"
          onClick={onReportNewIssue}
          className="flex min-h-[46px] w-full items-center justify-center rounded-[12px] bg-[#0F2744] px-4 text-xs font-semibold text-white hover:bg-[#1B3B63]"
        >
          Report a New Maintenance Problem
        </button>

        <div className="relative">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-[#738496]" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Search by reference (e.g. MSR-2026) or title..."
            className="min-h-[44px] w-full rounded-[10px] border border-[#D5DEE9] bg-white pl-9 pr-3 text-xs text-[#102033] focus:border-[#0F2744] focus:outline-none"
          />
        </div>

        <div className="flex gap-1.5 overflow-x-auto pb-1">
          {FILTER_OPTIONS.map((opt) => {
            const count =
              opt.key === 'ALL'
                ? citizenRequests.length
                : citizenRequests.filter(
                    (r) => MAINTENANCE_STATUS_META[r.currentStatus].filterBucket === opt.key
                  ).length;
            const selected = selectedFilter === opt.key;
            return (
              <button
                key={opt.key}
                type="button"
                onClick={() => setSelectedFilter(opt.key)}
                className={`min-h-[36px] shrink-0 rounded-[8px] border px-3 text-xs font-medium tabular-nums ${
                  selected
                    ? 'border-[#0F2744] bg-[#0F2744] text-white'
                    : 'border-[#D5DEE9] bg-white text-[#516275]'
                }`}
              >
                {opt.label} ({count})
              </button>
            );
          })}
        </div>

        {!currentUser ? (
          <div className="rounded-[16px] border border-[#E4EAF2] bg-white p-4 text-xs text-[#516275]">
            Sign in with a Citizen account to view your submitted maintenance requests.
          </div>
        ) : filteredRequests.length === 0 ? (
          <div className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
            <div className="flex items-start gap-2.5 text-[#0F2744]">
              <Wrench className="mt-0.5 h-4 w-4 shrink-0" />
              <div>
                <p className="text-xs font-semibold">
                  {citizenRequests.length === 0
                    ? 'No Maintenance Requests Yet'
                    : 'No Matching Requests'}
                </p>
                <p className="mt-1 text-xs leading-relaxed text-[#516275]">
                  {citizenRequests.length === 0
                    ? 'Submitted maintenance tickets for your citizen account will appear here with full tracking history.'
                    : 'No submitted requests match your current search term or status filter.'}
                </p>
              </div>
            </div>
          </div>
        ) : (
          <div className="flex flex-col gap-2.5">
            {filteredRequests.map((request) => {
              const cat = MAINTENANCE_CATEGORIES_SEED.find(
                (c) => c.categoryId === request.categoryId
              );
              return (
                <button
                  key={request.requestId}
                  type="button"
                  onClick={() => onSelectRequest(request.requestId)}
                  className="flex w-full flex-col gap-2 rounded-[16px] border border-[#E4EAF2] bg-white p-4 text-left transition-colors hover:border-[#2B5B84]"
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="font-mono-code rounded-[6px] bg-[#EEF4FB] px-2 py-1 text-[11px] font-bold text-[#0F2744] tabular-nums">
                      {request.requestReference}
                    </span>
                    <MaintenanceStatusBadge status={request.currentStatus} />
                  </div>

                  <div>
                    <p className="text-sm font-semibold text-[#102033]">{request.title}</p>
                    <p className="mt-0.5 text-[11px] font-medium text-[#0F2744]">
                      {cat?.name ?? 'Municipal Service'}
                    </p>
                  </div>

                  <div className="flex items-center gap-1.5 text-xs text-[#516275]">
                    <MapPin className="h-3.5 w-3.5 shrink-0 text-[#738496]" />
                    <span className="truncate">
                      {request.location.streetName}, {request.location.suburbOrArea}
                    </span>
                  </div>

                  <div className="flex items-center justify-between text-[11px] text-[#738496] tabular-nums">
                    <span>
                      Submitted:{' '}
                      {new Date(request.submittedAtEpochMillis).toLocaleString(undefined, {
                        month: 'short',
                        day: 'numeric',
                        hour: '2-digit',
                        minute: '2-digit'
                      })}
                    </span>
                    <span className="inline-flex items-center gap-1.5">
                      {request.attachments.length > 0 && (
                        <>
                          <ImageIcon className="h-3.5 w-3.5" />
                          <span>{request.attachments.length}</span>
                        </>
                      )}
                      <ChevronRight className="h-4 w-4" />
                    </span>
                  </div>
                </button>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
};
