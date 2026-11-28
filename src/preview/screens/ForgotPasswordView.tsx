import React, { useState } from 'react';
import {
  AlertCircle,
  ArrowLeft,
  CheckCircle2,
  Eye,
  EyeOff,
  Info,
  Lock,
  Mail
} from 'lucide-react';

interface ForgotPasswordViewProps {
  onBack: () => void;
  onReturnToLogin: () => void;
  onVerifyAccount: (email: string) => { ok: boolean; error?: string };
  onCompleteReset: (
    email: string,
    newPassword: string
  ) => Promise<{ ok: boolean; error?: string }>;
}

export const ForgotPasswordView: React.FC<ForgotPasswordViewProps> = ({
  onBack,
  onReturnToLogin,
  onVerifyAccount,
  onCompleteReset
}) => {
  const [step, setStep] = useState<'verify' | 'reset' | 'done'>('verify');
  const [email, setEmail] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [showNew, setShowNew] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  const handleVerify = (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMsg(null);
    const res = onVerifyAccount(email);
    if (!res.ok) {
      setErrorMsg(res.error || 'Account not found.');
      return;
    }
    setStep('reset');
  };

  const handleReset = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newPassword || newPassword.length < 8) {
      setErrorMsg('Password must be at least 8 characters long.');
      return;
    }
    if (newPassword !== confirmPassword) {
      setErrorMsg('Password confirmation does not match.');
      return;
    }
    setIsLoading(true);
    setErrorMsg(null);
    const res = await onCompleteReset(email, newPassword);
    setIsLoading(false);
    if (!res.ok) {
      setErrorMsg(res.error || 'Unable to reset password.');
      return;
    }
    setNewPassword('');
    setConfirmPassword('');
    setStep('done');
  };

  return (
    <div className="flex min-h-full flex-col bg-[#F6F8FB]">
      <header className="sticky top-0 z-20 flex h-14 items-center bg-[#0F2744] px-2 text-white">
        <button
          type="button"
          onClick={onBack}
          aria-label="Navigate back"
          className="flex h-11 w-11 items-center justify-center rounded-lg text-white transition-colors hover:bg-white/10"
        >
          <ArrowLeft className="h-5 w-5" />
        </button>
        <h1 className="flex-1 pr-11 text-center text-lg font-semibold">Password Recovery</h1>
      </header>

      <div className="flex flex-1 flex-col gap-4 px-5 py-5">
        <div className="flex items-start gap-2.5 rounded-[14px] bg-[#FEF3C7] p-3.5 text-[#92400E]">
          <Info className="mt-0.5 h-4 w-4 shrink-0" />
          <div>
            <p className="text-xs font-semibold">Demonstration Password Reset Flow</p>
            <p className="mt-1 text-xs leading-relaxed">
              No municipal email server is connected in this local prototype, so no recovery email
              is sent. Production email-based recovery will replace this local reset step in a later
              batch.
            </p>
          </div>
        </div>

        {step === 'verify' && (
          <form
            onSubmit={handleVerify}
            className="flex flex-col gap-3.5 rounded-[18px] border border-[#E4EAF2] bg-white p-5 shadow-[0_1px_2px_rgba(16,32,51,0.04)]"
          >
            <h2 className="text-lg font-semibold text-[#102033]">Locate Local Account</h2>
            <p className="text-sm text-[#516275]">
              Enter the email address registered on this device to verify account eligibility for a
              local password reset.
            </p>

            {errorMsg && (
              <div className="flex items-start gap-2 rounded-[12px] bg-[#FEE2E2] p-3 text-xs text-[#B91C1C]">
                <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
                <span>{errorMsg}</span>
              </div>
            )}

            <div>
              <label className="mb-1.5 block text-xs font-semibold text-[#102033]">
                Registered Email Address
              </label>
              <div className="relative flex items-center">
                <Mail className="pointer-events-none absolute left-3.5 h-4 w-4 text-[#516275]" />
                <input
                  type="email"
                  value={email}
                  onChange={(e) => {
                    setEmail(e.target.value);
                    setErrorMsg(null);
                  }}
                  placeholder="name@municipality.gov"
                  className="min-h-[48px] w-full rounded-[12px] border border-[#D5DEE9] pl-10 pr-3.5 text-sm focus:border-[#0F2744] focus:outline-none"
                />
              </div>
            </div>

            <button
              type="submit"
              className="flex min-h-[52px] w-full items-center justify-center rounded-[14px] bg-[#0F2744] px-5 py-3 text-sm font-semibold text-white hover:bg-[#1B3B63]"
            >
              Verify Account
            </button>

            <button
              type="button"
              onClick={onReturnToLogin}
              className="flex min-h-[52px] w-full items-center justify-center rounded-[14px] border border-[#0F2744] bg-white px-5 py-3 text-sm font-semibold text-[#0F2744] hover:bg-[#EEF4FB]"
            >
              Return to Sign In
            </button>
          </form>
        )}

        {step === 'reset' && (
          <form
            onSubmit={handleReset}
            className="flex flex-col gap-3.5 rounded-[18px] border border-[#E4EAF2] bg-white p-5 shadow-[0_1px_2px_rgba(16,32,51,0.04)]"
          >
            <h2 className="text-lg font-semibold text-[#102033]">Set New Local Password</h2>
            <p className="text-sm text-[#516275]">
              Account verified for {email.trim()}. Enter a new password to replace the stored
              credential hash.
            </p>

            {errorMsg && (
              <div className="flex items-start gap-2 rounded-[12px] bg-[#FEE2E2] p-3 text-xs text-[#B91C1C]">
                <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
                <span>{errorMsg}</span>
              </div>
            )}

            <div>
              <label className="mb-1 block text-xs font-semibold text-[#102033]">
                New Password
              </label>
              <div className="relative flex items-center">
                <Lock className="pointer-events-none absolute left-3.5 h-4 w-4 text-[#516275]" />
                <input
                  type={showNew ? 'text' : 'password'}
                  value={newPassword}
                  onChange={(e) => {
                    setNewPassword(e.target.value);
                    setErrorMsg(null);
                  }}
                  placeholder="Minimum 8 characters"
                  className="min-h-[48px] w-full rounded-[12px] border border-[#D5DEE9] pl-10 pr-12 text-sm focus:border-[#0F2744] focus:outline-none"
                />
                <button
                  type="button"
                  onClick={() => setShowNew((v) => !v)}
                  className="absolute right-1 flex h-10 w-10 items-center justify-center text-[#516275]"
                >
                  {showNew ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                </button>
              </div>
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-[#102033]">
                Confirm New Password
              </label>
              <div className="relative flex items-center">
                <Lock className="pointer-events-none absolute left-3.5 h-4 w-4 text-[#516275]" />
                <input
                  type={showConfirm ? 'text' : 'password'}
                  value={confirmPassword}
                  onChange={(e) => {
                    setConfirmPassword(e.target.value);
                    setErrorMsg(null);
                  }}
                  placeholder="Re-enter new password"
                  className="min-h-[48px] w-full rounded-[12px] border border-[#D5DEE9] pl-10 pr-12 text-sm focus:border-[#0F2744] focus:outline-none"
                />
                <button
                  type="button"
                  onClick={() => setShowConfirm((v) => !v)}
                  className="absolute right-1 flex h-10 w-10 items-center justify-center text-[#516275]"
                >
                  {showConfirm ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                </button>
              </div>
            </div>

            <button
              type="submit"
              disabled={isLoading}
              className="flex min-h-[52px] w-full items-center justify-center rounded-[14px] bg-[#0F2744] px-5 py-3 text-sm font-semibold text-white hover:bg-[#1B3B63] disabled:opacity-60"
            >
              {isLoading ? 'Updating...' : 'Update Password'}
            </button>
          </form>
        )}

        {step === 'done' && (
          <>
            <div className="flex items-start gap-3 rounded-[14px] bg-[#DCFCE7] p-3.5 text-[#166534]">
              <CheckCircle2 className="mt-0.5 h-5 w-5 shrink-0" />
              <div>
                <p className="text-sm font-semibold">Password Updated</p>
                <p className="mt-0.5 text-xs leading-relaxed">
                  Your local password hash has been updated and any previous sign-in lockout has
                  been cleared.
                </p>
              </div>
            </div>

            <button
              type="button"
              onClick={onReturnToLogin}
              className="flex min-h-[52px] w-full items-center justify-center rounded-[14px] bg-[#0F2744] px-5 py-3 text-sm font-semibold text-white hover:bg-[#1B3B63]"
            >
              Return to Sign In
            </button>
          </>
        )}
      </div>
    </div>
  );
};
