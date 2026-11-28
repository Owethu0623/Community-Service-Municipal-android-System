import React from 'react';
import { ArrowLeft, Lock } from 'lucide-react';
import { AuthenticatedUser } from '../../types';

interface CitizenAccountSettingsViewProps {
  user: AuthenticatedUser | null;
  rememberSignInEnabled: boolean;
  onToggleRememberSignIn: (enabled: boolean) => void;
  onOpenRecovery: () => void;
  onSignOut: () => void;
  onBack: () => void;
}

export const CitizenAccountSettingsView: React.FC<CitizenAccountSettingsViewProps> = ({
  user,
  rememberSignInEnabled,
  onToggleRememberSignIn,
  onOpenRecovery,
  onSignOut,
  onBack
}) => {
  return (
    <div className="flex min-h-full flex-col bg-[#F6F8FB]">
      <header className="sticky top-0 z-20 flex h-14 items-center bg-[#0F2744] px-2 text-white">
        <button
          type="button"
          onClick={onBack}
          aria-label="Navigate back"
          className="flex h-11 w-11 items-center justify-center rounded-lg text-white hover:bg-white/10"
        >
          <ArrowLeft className="h-5 w-5" />
        </button>
        <h1 className="flex-1 pr-11 text-center text-base font-semibold">Account Settings</h1>
      </header>

      <div className="flex flex-1 flex-col gap-4 px-4 py-4">
        <section className="rounded-[18px] border border-[#E4EAF2] bg-white p-5">
          <h2 className="text-base font-semibold text-[#102033]">Session &amp; Sign-In Preferences</h2>
          <div className="mt-3 flex items-center justify-between gap-3">
            <div>
              <p className="text-sm font-medium text-[#102033]">Remember Signed-In Session</p>
              <p className="mt-0.5 text-xs text-[#516275]">
                Keeps your email and local session token active across restarts on this device.
              </p>
            </div>
            <button
              type="button"
              role="switch"
              aria-checked={rememberSignInEnabled}
              onClick={() => onToggleRememberSignIn(!rememberSignInEnabled)}
              className={`relative inline-flex h-7 w-12 shrink-0 items-center rounded-full transition-colors ${
                rememberSignInEnabled ? 'bg-[#0F2744]' : 'bg-[#D5DEE9]'
              }`}
            >
              <span
                className={`inline-block h-5 w-5 transform rounded-full bg-white transition-transform ${
                  rememberSignInEnabled ? 'translate-x-6' : 'translate-x-1'
                }`}
              />
            </button>
          </div>

          <div className="my-3.5 h-px bg-[#E4EAF2]" />

          <p className="text-xs text-[#102033]">
            Account Status: <strong>{user?.accountStatus || 'ACTIVE'}</strong>
          </p>
          <p className="mt-1 text-xs text-[#516275]">
            Signed-in Email: {user?.email || 'No active session'}
          </p>
        </section>

        <section className="rounded-[18px] border border-[#E4EAF2] bg-white p-5">
          <h2 className="text-base font-semibold text-[#102033]">Local Security &amp; Recovery</h2>
          <div className="mt-3 flex items-start gap-2.5 rounded-[12px] bg-[#EEF4FB] p-3 text-[#0F2744]">
            <Lock className="mt-0.5 h-4 w-4 shrink-0" />
            <p className="text-xs leading-relaxed">
              Credentials are stored locally as salted PBKDF2-SHA256 hashes. Production municipal
              SSO and MFA will replace this demonstration provider in a later phase.
            </p>
          </div>
          <button
            type="button"
            onClick={onOpenRecovery}
            className="mt-3.5 flex min-h-[48px] w-full items-center justify-center rounded-[12px] border border-[#0F2744] bg-white px-4 text-sm font-semibold text-[#0F2744] hover:bg-[#EEF4FB]"
          >
            Update Password (Recovery Flow)
          </button>
        </section>

        <button
          type="button"
          onClick={onSignOut}
          className="flex min-h-[52px] w-full items-center justify-center rounded-[14px] bg-[#0F2744] px-5 text-sm font-semibold text-white hover:bg-[#1B3B63]"
        >
          Sign Out of MSMP
        </button>
      </div>
    </div>
  );
};
