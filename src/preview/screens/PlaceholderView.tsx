import React from 'react';
import { ArrowLeft, Construction, LogOut, User, UserCircle2 } from 'lucide-react';
import { AuthenticatedUser } from '../types';

interface PlaceholderViewProps {
  title: string;
  subtitle: string;
  moduleSummary: string;
  plannedItems: string[];
  onBack?: () => void;
  onOpenProfile?: () => void;
  primaryActionLabel?: string;
  onPrimaryAction?: () => void;
  authenticatedUser?: AuthenticatedUser | null;
}

export const PlaceholderView: React.FC<PlaceholderViewProps> = ({
  title,
  subtitle,
  moduleSummary,
  plannedItems,
  onBack,
  onOpenProfile,
  primaryActionLabel,
  onPrimaryAction,
  authenticatedUser
}) => {
  return (
    <div className="flex min-h-full flex-col bg-[#F6F8FB]">
      <header className="sticky top-0 z-20 flex h-14 items-center bg-[#0F2744] px-2 text-white">
        {onBack ? (
          <button
            type="button"
            onClick={onBack}
            aria-label="Navigate back"
            className="flex h-11 w-11 items-center justify-center rounded-lg text-white transition-colors hover:bg-white/10"
          >
            <ArrowLeft className="h-5 w-5" />
          </button>
        ) : (
          <div className="w-11" />
        )}
        <h1 className="flex-1 text-center text-base font-semibold truncate px-2">{title}</h1>
        <div className="flex items-center">
          {authenticatedUser && onOpenProfile && (
            <button
              type="button"
              onClick={onOpenProfile}
              aria-label="Account profile"
              className="flex h-11 w-11 items-center justify-center rounded-lg text-white hover:bg-white/10"
            >
              <UserCircle2 className="h-5 w-5" />
            </button>
          )}
          {authenticatedUser && onPrimaryAction && (
            <button
              type="button"
              onClick={onPrimaryAction}
              aria-label="Sign out"
              className="flex h-11 w-11 items-center justify-center rounded-lg text-white hover:bg-white/10"
            >
              <LogOut className="h-5 w-5" />
            </button>
          )}
          {!authenticatedUser && <div className="w-11" />}
        </div>
      </header>

      <div className="flex flex-1 flex-col gap-4 px-5 py-5">
        <div className="flex items-start gap-3 rounded-[14px] bg-[#FEF3C7] p-3.5 text-[#92400E]">
          <Construction className="mt-0.5 h-5 w-5 shrink-0" />
          <div>
            <p className="text-xs font-semibold">
              Role Workspace Placeholder — Scheduled for Upcoming Batch
            </p>
            <p className="mt-1 text-xs leading-relaxed">
              You have been routed to the role-specific {title}. Operational domain workflows for
              this role will be implemented in subsequent batches.
            </p>
          </div>
        </div>

        {authenticatedUser && (
          <section className="rounded-[18px] border border-[#E4EAF2] bg-white p-5 shadow-[0_1px_2px_rgba(16,32,51,0.04)]">
            <div className="flex items-center gap-3">
              <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-[10px] bg-[#EEF4FB] text-[#0F2744]">
                <User className="h-5 w-5" />
              </div>
              <div className="min-w-0">
                <p className="truncate text-base font-semibold text-[#102033]">
                  {authenticatedUser.fullName}
                </p>
                <p className="truncate text-xs text-[#516275]">{authenticatedUser.email}</p>
              </div>
            </div>

            <div className="my-3.5 h-px bg-[#E4EAF2]" />

            <div className="flex items-center justify-between gap-2">
              <span className="text-sm text-[#516275]">Assigned Role</span>
              <span className="rounded-[6px] bg-[#0F2744] px-2.5 py-1 text-xs font-medium text-white">
                {authenticatedUser.primaryRole.displayName}
              </span>
            </div>

            {onOpenProfile && (
              <button
                type="button"
                onClick={onOpenProfile}
                className="mt-4 flex min-h-[48px] w-full items-center justify-center rounded-[12px] border border-[#0F2744] bg-white px-4 text-sm font-semibold text-[#0F2744] hover:bg-[#EEF4FB]"
              >
                View &amp; Edit Account Profile
              </button>
            )}
          </section>
        )}

        <section className="rounded-[18px] border border-[#E4EAF2] bg-white p-5 shadow-[0_1px_2px_rgba(16,32,51,0.04)]">
          <h2 className="text-xl font-semibold text-[#102033]">{title}</h2>
          <p className="mt-1 text-sm font-medium text-[#2B5B84]">{subtitle}</p>
          <p className="mt-2.5 text-sm leading-relaxed text-[#516275]">{moduleSummary}</p>

          {plannedItems.length > 0 && (
            <>
              <div className="my-4 h-px bg-[#E4EAF2]" />
              <p className="text-xs font-semibold text-[#0F2744]">Planned Role Capabilities</p>
              <ul className="mt-2 flex flex-col gap-1.5 text-sm text-[#516275]">
                {plannedItems.map((item) => (
                  <li key={item}>• {item}</li>
                ))}
              </ul>
            </>
          )}
        </section>

        {primaryActionLabel && onPrimaryAction && (
          <button
            type="button"
            onClick={onPrimaryAction}
            className="flex min-h-[52px] w-full items-center justify-center rounded-[14px] bg-[#0F2744] px-5 py-3 text-sm font-semibold text-white transition-colors hover:bg-[#1B3B63]"
          >
            {primaryActionLabel}
          </button>
        )}
      </div>
    </div>
  );
};
