import React, { useState } from 'react';
import {
  AlertCircle,
  ArrowLeft,
  BadgeCheck,
  CheckCircle2,
  Lock,
  Phone,
  User
} from 'lucide-react';
import { AuthenticatedUser } from '../types';

interface ProfileViewProps {
  user: AuthenticatedUser | null;
  onBack: () => void;
  onSaveProfile: (input: {
    firstName: string;
    lastName: string;
    phoneNumber: string;
    nationalIdNumber: string;
  }) => { ok: boolean; error?: string };
  showTopBar?: boolean;
  onOpenAccountSettings?: () => void;
  onSignOut?: () => void;
}

export const ProfileView: React.FC<ProfileViewProps> = ({
  user,
  onBack,
  onSaveProfile,
  showTopBar = true,
  onOpenAccountSettings,
  onSignOut
}) => {
  const [firstName, setFirstName] = useState(user?.firstName || '');
  const [lastName, setLastName] = useState(user?.lastName || '');
  const [phoneNumber, setPhoneNumber] = useState(user?.phoneNumber || '');
  const [nationalIdNumber, setNationalIdNumber] = useState(user?.nationalIdNumber || '');
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [successMsg, setSuccessMsg] = useState<string | null>(null);

  if (!user) {
    return (
      <div className="flex min-h-full flex-col bg-[#F6F8FB]">
        {showTopBar && (
          <header className="sticky top-0 z-20 flex h-14 items-center bg-[#0F2744] px-2 text-white">
            <button
              type="button"
              onClick={onBack}
              className="flex h-11 w-11 items-center justify-center rounded-lg text-white hover:bg-white/10"
            >
              <ArrowLeft className="h-5 w-5" />
            </button>
            <h1 className="flex-1 pr-11 text-center text-lg font-semibold">Account Profile</h1>
          </header>
        )}
        <div className="p-5">
          <p className="rounded-[14px] border border-[#E4EAF2] bg-white p-5 text-sm text-[#516275]">
            Sign in with a local account first to view and update your account profile.
          </p>
        </div>
      </div>
    );
  }

  const isCitizen = user.primaryRole.roleCode === 'CITIZEN';
  const registrationDate = new Date(user.createdAtEpochMillis).toLocaleDateString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric'
  });

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMsg(null);
    setSuccessMsg(null);

    const res = onSaveProfile({
      firstName,
      lastName,
      phoneNumber,
      nationalIdNumber
    });
    if (!res.ok) {
      setErrorMsg(res.error || 'Unable to update profile.');
      return;
    }
    setSuccessMsg('Profile details updated successfully.');
  };

  return (
    <div className="flex min-h-full flex-col bg-[#F6F8FB]">
      {showTopBar && (
        <header className="sticky top-0 z-20 flex h-14 items-center bg-[#0F2744] px-2 text-white">
          <button
            type="button"
            onClick={onBack}
            aria-label="Navigate back"
            className="flex h-11 w-11 items-center justify-center rounded-lg text-white hover:bg-white/10"
          >
            <ArrowLeft className="h-5 w-5" />
          </button>
          <h1 className="flex-1 pr-11 text-center text-lg font-semibold">Account Profile</h1>
        </header>
      )}

      <div className="flex flex-1 flex-col gap-4 px-5 py-5">
        {successMsg && (
          <div className="flex items-start gap-2.5 rounded-[14px] bg-[#DCFCE7] p-3.5 text-[#166534]">
            <CheckCircle2 className="mt-0.5 h-5 w-5 shrink-0" />
            <div>
              <p className="text-xs font-semibold">Profile Saved</p>
              <p className="mt-0.5 text-xs">{successMsg}</p>
            </div>
          </div>
        )}

        {errorMsg && (
          <div className="flex items-start gap-2.5 rounded-[14px] bg-[#FEE2E2] p-3.5 text-[#B91C1C]">
            <AlertCircle className="mt-0.5 h-5 w-5 shrink-0" />
            <div>
              <p className="text-xs font-semibold">Update Failed</p>
              <p className="mt-0.5 text-xs">{errorMsg}</p>
            </div>
          </div>
        )}

        {/* Read-only Governance Summary */}
        <section className="rounded-[18px] border border-[#E4EAF2] bg-white p-5 shadow-[0_1px_2px_rgba(16,32,51,0.04)]">
          <h2 className="text-lg font-semibold text-[#102033]">{user.fullName}</h2>
          <p className="mt-0.5 text-sm text-[#516275]">{user.email}</p>

          <div className="my-3.5 h-px bg-[#E4EAF2]" />

          <div className="flex flex-col gap-2.5 text-sm">
            <div className="flex items-center justify-between">
              <span className="text-[#516275]">Account Role</span>
              <span className="rounded-[6px] bg-[#EDF1F7] px-2.5 py-1 text-xs font-semibold text-[#102033]">
                {user.primaryRole.displayName}
              </span>
            </div>
            <div className="flex items-center justify-between">
              <span className="text-[#516275]">Account Status</span>
              <span className="rounded-[6px] bg-[#EDF1F7] px-2.5 py-1 text-xs font-semibold text-[#102033]">
                {user.accountStatus}
              </span>
            </div>
            <div className="flex items-center justify-between">
              <span className="text-[#516275]">Registration Date</span>
              <span className="rounded-[6px] bg-[#EDF1F7] px-2.5 py-1 text-xs font-semibold text-[#102033] tabular-nums">
                {registrationDate}
              </span>
            </div>
          </div>

          <div className="mt-3.5 flex items-start gap-2.5 rounded-[12px] bg-[#EEF4FB] p-3 text-[#0F2744]">
            <Lock className="mt-0.5 h-4 w-4 shrink-0" />
            <div>
              <p className="text-xs font-semibold">Protected Governance Fields</p>
              <p className="mt-0.5 text-xs leading-relaxed">
                Role assignments and account status are controlled by municipal governance and
                cannot be altered by the account holder.
              </p>
            </div>
          </div>
        </section>

        {/* Editable Permitted Profile Details */}
        <form
          onSubmit={handleSubmit}
          className="flex flex-col gap-3 rounded-[18px] border border-[#E4EAF2] bg-white p-5 shadow-[0_1px_2px_rgba(16,32,51,0.04)]"
        >
          <h3 className="text-base font-semibold text-[#102033]">Personal Contact Details</h3>
          <p className="text-xs text-[#516275]">
            Update permitted contact fields stored in your local account profile.
          </p>

          <div>
            <label className="mb-1 block text-xs font-semibold text-[#102033]">First Name</label>
            <div className="relative flex items-center">
              <User className="pointer-events-none absolute left-3.5 h-4 w-4 text-[#516275]" />
              <input
                type="text"
                value={firstName}
                onChange={(e) => {
                  setFirstName(e.target.value);
                  setSuccessMsg(null);
                  setErrorMsg(null);
                }}
                className="min-h-[46px] w-full rounded-[12px] border border-[#D5DEE9] pl-10 pr-3 text-sm focus:border-[#0F2744] focus:outline-none"
              />
            </div>
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold text-[#102033]">Last Name</label>
            <div className="relative flex items-center">
              <User className="pointer-events-none absolute left-3.5 h-4 w-4 text-[#516275]" />
              <input
                type="text"
                value={lastName}
                onChange={(e) => {
                  setLastName(e.target.value);
                  setSuccessMsg(null);
                  setErrorMsg(null);
                }}
                className="min-h-[46px] w-full rounded-[12px] border border-[#D5DEE9] pl-10 pr-3 text-sm focus:border-[#0F2744] focus:outline-none"
              />
            </div>
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold text-[#102033]">Phone Number</label>
            <div className="relative flex items-center">
              <Phone className="pointer-events-none absolute left-3.5 h-4 w-4 text-[#516275]" />
              <input
                type="tel"
                value={phoneNumber}
                onChange={(e) => {
                  setPhoneNumber(e.target.value);
                  setSuccessMsg(null);
                  setErrorMsg(null);
                }}
                className="min-h-[46px] w-full rounded-[12px] border border-[#D5DEE9] pl-10 pr-3 text-sm focus:border-[#0F2744] focus:outline-none"
              />
            </div>
          </div>

          {isCitizen && (
            <div>
              <label className="mb-1 block text-xs font-semibold text-[#102033]">
                National ID Number (Optional)
              </label>
              <div className="relative flex items-center">
                <BadgeCheck className="pointer-events-none absolute left-3.5 h-4 w-4 text-[#516275]" />
                <input
                  type="text"
                  value={nationalIdNumber}
                  onChange={(e) => {
                    setNationalIdNumber(e.target.value);
                    setSuccessMsg(null);
                    setErrorMsg(null);
                  }}
                  className="min-h-[46px] w-full rounded-[12px] border border-[#D5DEE9] pl-10 pr-3 text-sm focus:border-[#0F2744] focus:outline-none"
                />
              </div>
            </div>
          )}

          <button
            type="submit"
            className="mt-1 flex min-h-[52px] w-full items-center justify-center rounded-[14px] bg-[#0F2744] px-5 py-3 text-sm font-semibold text-white hover:bg-[#1B3B63]"
          >
            Save Profile Changes
          </button>
        </form>

        {(onOpenAccountSettings || onSignOut) && (
          <section className="flex flex-col gap-3 rounded-[18px] border border-[#E4EAF2] bg-white p-5 shadow-[0_1px_2px_rgba(16,32,51,0.04)]">
            <h3 className="text-base font-semibold text-[#102033]">Account &amp; Session Controls</h3>
            <p className="text-xs text-[#516275]">
              Manage local sign-in preferences, recovery options, or end your active session.
            </p>
            {onOpenAccountSettings && (
              <button
                type="button"
                onClick={onOpenAccountSettings}
                className="flex min-h-[48px] w-full items-center justify-center rounded-[12px] border border-[#0F2744] bg-white px-4 text-sm font-semibold text-[#0F2744] hover:bg-[#EEF4FB]"
              >
                Account Settings
              </button>
            )}
            {onSignOut && (
              <button
                type="button"
                onClick={onSignOut}
                className="flex min-h-[52px] w-full items-center justify-center rounded-[14px] bg-[#0F2744] px-5 py-3 text-sm font-semibold text-white hover:bg-[#1B3B63]"
              >
                Sign Out
              </button>
            )}
          </section>
        )}
      </div>
    </div>
  );
};
