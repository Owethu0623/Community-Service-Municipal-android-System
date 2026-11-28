import React, { useState } from 'react';
import {
  AlertCircle,
  ArrowLeft,
  BadgeCheck,
  CheckCircle2,
  Eye,
  EyeOff,
  Info,
  Lock,
  Mail,
  Phone,
  User
} from 'lucide-react';

interface RegistrationViewProps {
  onBack: () => void;
  onGoToLogin: (prefillEmail?: string) => void;
  onRegisterCitizen: (input: {
    firstName: string;
    lastName: string;
    email: string;
    phoneNumber: string;
    nationalIdNumber: string;
    password: string;
    confirmPassword: string;
  }) => Promise<{ ok: boolean; error?: string; fieldError?: string; createdEmail?: string }>;
}

const EMAIL_REGEX = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;

export const RegistrationView: React.FC<RegistrationViewProps> = ({
  onBack,
  onGoToLogin,
  onRegisterCitizen
}) => {
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [email, setEmail] = useState('');
  const [phoneNumber, setPhoneNumber] = useState('');
  const [nationalIdNumber, setNationalIdNumber] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);

  const [errors, setErrors] = useState<Record<string, string>>({});
  const [formError, setFormError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [registeredEmail, setRegisteredEmail] = useState<string | null>(null);

  const clearFieldError = (key: string) => {
    setErrors((prev) => {
      if (!prev[key]) return prev;
      const copy = { ...prev };
      delete copy[key];
      return copy;
    });
    setFormError(null);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const nextErrors: Record<string, string> = {};

    if (firstName.trim().length < 2) {
      nextErrors.firstName = 'First name must be at least 2 characters.';
    }
    if (lastName.trim().length < 2) {
      nextErrors.lastName = 'Last name must be at least 2 characters.';
    }
    if (!email.trim()) {
      nextErrors.email = 'Email address is required.';
    } else if (!EMAIL_REGEX.test(email.trim())) {
      nextErrors.email = 'Enter a valid email address.';
    }
    const digits = phoneNumber.replace(/\D/g, '');
    if (!phoneNumber.trim()) {
      nextErrors.phoneNumber = 'Phone number is required.';
    } else if (digits.length < 7 || digits.length > 15) {
      nextErrors.phoneNumber = 'Enter a valid phone number.';
    }
    const trimmedId = nationalIdNumber.trim();
    if (trimmedId && !/^[A-Za-z0-9-]{6,20}$/.test(trimmedId)) {
      nextErrors.nationalIdNumber = 'National ID must be 6–20 alphanumeric characters if provided.';
    }
    if (!password || password.length < 8) {
      nextErrors.password = 'Password must be at least 8 characters long.';
    }
    if (!confirmPassword) {
      nextErrors.confirmPassword = 'Please confirm your password.';
    } else if (password !== confirmPassword) {
      nextErrors.confirmPassword = 'Password confirmation does not match.';
    }

    if (Object.keys(nextErrors).length > 0) {
      setErrors(nextErrors);
      return;
    }

    setIsLoading(true);
    setFormError(null);

    const res = await onRegisterCitizen({
      firstName,
      lastName,
      email,
      phoneNumber,
      nationalIdNumber,
      password,
      confirmPassword
    });
    setIsLoading(false);

    if (!res.ok) {
      if (res.fieldError === 'email') {
        setErrors({ email: res.error || 'Duplicate email.' });
      } else {
        setFormError(res.error || 'Unable to register.');
      }
      return;
    }

    setPassword('');
    setConfirmPassword('');
    setRegisteredEmail(res.createdEmail || email.trim().toLowerCase());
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
        <h1 className="flex-1 pr-11 text-center text-lg font-semibold">Create Citizen Account</h1>
      </header>

      <div className="flex flex-1 flex-col gap-4 px-5 py-5">
        {registeredEmail ? (
          <>
            <div className="flex items-start gap-3 rounded-[14px] bg-[#DCFCE7] p-3.5 text-[#166534]">
              <CheckCircle2 className="mt-0.5 h-5 w-5 shrink-0" />
              <div>
                <p className="text-sm font-semibold">Citizen Account Created</p>
                <p className="mt-0.5 text-xs leading-relaxed">
                  Your Citizen account ({registeredEmail}) has been saved in the local MSMP identity
                  database. Sign in using your email and password.
                </p>
              </div>
            </div>

            <section className="rounded-[18px] border border-[#E4EAF2] bg-white p-5 shadow-[0_1px_2px_rgba(16,32,51,0.04)]">
              <h2 className="text-lg font-semibold text-[#102033]">Registration Complete</h2>
              <p className="mt-2 text-sm leading-relaxed text-[#516275]">
                Public registration assigns the Citizen role by default. Municipal employee and
                administrative roles are provisioned exclusively through authorized municipal
                administration.
              </p>
              <button
                type="button"
                onClick={() => onGoToLogin(registeredEmail)}
                className="mt-4 flex min-h-[52px] w-full items-center justify-center rounded-[14px] bg-[#0F2744] px-5 py-3 text-sm font-semibold text-white hover:bg-[#1B3B63]"
              >
                Proceed to Sign In
              </button>
            </section>
          </>
        ) : (
          <>
            <div className="flex items-start gap-2.5 rounded-[14px] bg-[#EEF4FB] p-3.5 text-[#0F2744]">
              <Info className="mt-0.5 h-4 w-4 shrink-0" />
              <div>
                <p className="text-xs font-semibold">
                  Public Citizen Registration (Local Demonstration)
                </p>
                <p className="mt-1 text-xs leading-relaxed">
                  New public accounts are registered with the Citizen role only. Employee,
                  candidate, and administrative roles require authorized onboarding.
                </p>
              </div>
            </div>

            <form
              onSubmit={handleSubmit}
              className="flex flex-col gap-3 rounded-[18px] border border-[#E4EAF2] bg-white p-5 shadow-[0_1px_2px_rgba(16,32,51,0.04)]"
            >
              {formError && (
                <div className="flex items-start gap-2.5 rounded-[12px] bg-[#FEE2E2] p-3 text-[#B91C1C]">
                  <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
                  <p className="text-xs">{formError}</p>
                </div>
              )}

              <div>
                <label className="mb-1 block text-xs font-semibold text-[#102033]">First Name</label>
                <div className="relative flex items-center">
                  <User className="pointer-events-none absolute left-3.5 h-4 w-4 text-[#516275]" />
                  <input
                    type="text"
                    value={firstName}
                    onChange={(e) => {
                      setFirstName(e.target.value);
                      clearFieldError('firstName');
                    }}
                    placeholder="e.g., Lerato"
                    disabled={isLoading}
                    className={`min-h-[46px] w-full rounded-[12px] border pl-10 pr-3 text-sm focus:outline-none ${
                      errors.firstName ? 'border-[#B91C1C]' : 'border-[#D5DEE9] focus:border-[#0F2744]'
                    }`}
                  />
                </div>
                {errors.firstName && (
                  <p className="mt-1 text-xs text-[#B91C1C]">{errors.firstName}</p>
                )}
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
                      clearFieldError('lastName');
                    }}
                    placeholder="e.g., Dlamini"
                    disabled={isLoading}
                    className={`min-h-[46px] w-full rounded-[12px] border pl-10 pr-3 text-sm focus:outline-none ${
                      errors.lastName ? 'border-[#B91C1C]' : 'border-[#D5DEE9] focus:border-[#0F2744]'
                    }`}
                  />
                </div>
                {errors.lastName && (
                  <p className="mt-1 text-xs text-[#B91C1C]">{errors.lastName}</p>
                )}
              </div>

              <div>
                <label className="mb-1 block text-xs font-semibold text-[#102033]">
                  Email Address
                </label>
                <div className="relative flex items-center">
                  <Mail className="pointer-events-none absolute left-3.5 h-4 w-4 text-[#516275]" />
                  <input
                    type="email"
                    value={email}
                    onChange={(e) => {
                      setEmail(e.target.value);
                      clearFieldError('email');
                    }}
                    placeholder="name@example.com"
                    disabled={isLoading}
                    className={`min-h-[46px] w-full rounded-[12px] border pl-10 pr-3 text-sm focus:outline-none ${
                      errors.email ? 'border-[#B91C1C]' : 'border-[#D5DEE9] focus:border-[#0F2744]'
                    }`}
                  />
                </div>
                {errors.email && <p className="mt-1 text-xs text-[#B91C1C]">{errors.email}</p>}
              </div>

              <div>
                <label className="mb-1 block text-xs font-semibold text-[#102033]">
                  Phone Number
                </label>
                <div className="relative flex items-center">
                  <Phone className="pointer-events-none absolute left-3.5 h-4 w-4 text-[#516275]" />
                  <input
                    type="tel"
                    value={phoneNumber}
                    onChange={(e) => {
                      setPhoneNumber(e.target.value);
                      clearFieldError('phoneNumber');
                    }}
                    placeholder="e.g., +27 82 555 0148"
                    disabled={isLoading}
                    className={`min-h-[46px] w-full rounded-[12px] border pl-10 pr-3 text-sm focus:outline-none ${
                      errors.phoneNumber
                        ? 'border-[#B91C1C]'
                        : 'border-[#D5DEE9] focus:border-[#0F2744]'
                    }`}
                  />
                </div>
                {errors.phoneNumber && (
                  <p className="mt-1 text-xs text-[#B91C1C]">{errors.phoneNumber}</p>
                )}
              </div>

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
                      clearFieldError('nationalIdNumber');
                    }}
                    placeholder="Optional for demonstration"
                    disabled={isLoading}
                    className={`min-h-[46px] w-full rounded-[12px] border pl-10 pr-3 text-sm focus:outline-none ${
                      errors.nationalIdNumber
                        ? 'border-[#B91C1C]'
                        : 'border-[#D5DEE9] focus:border-[#0F2744]'
                    }`}
                  />
                </div>
                {errors.nationalIdNumber && (
                  <p className="mt-1 text-xs text-[#B91C1C]">{errors.nationalIdNumber}</p>
                )}
              </div>

              <div>
                <label className="mb-1 block text-xs font-semibold text-[#102033]">Password</label>
                <div className="relative flex items-center">
                  <Lock className="pointer-events-none absolute left-3.5 h-4 w-4 text-[#516275]" />
                  <input
                    type={showPassword ? 'text' : 'password'}
                    value={password}
                    onChange={(e) => {
                      setPassword(e.target.value);
                      clearFieldError('password');
                    }}
                    placeholder="Minimum 8 characters"
                    disabled={isLoading}
                    className={`min-h-[46px] w-full rounded-[12px] border pl-10 pr-12 text-sm focus:outline-none ${
                      errors.password ? 'border-[#B91C1C]' : 'border-[#D5DEE9] focus:border-[#0F2744]'
                    }`}
                  />
                  <button
                    type="button"
                    onClick={() => setShowPassword((v) => !v)}
                    aria-label={showPassword ? 'Hide password' : 'Show password'}
                    className="absolute right-1 flex h-10 w-10 items-center justify-center text-[#516275]"
                  >
                    {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                  </button>
                </div>
                {errors.password && (
                  <p className="mt-1 text-xs text-[#B91C1C]">{errors.password}</p>
                )}
              </div>

              <div>
                <label className="mb-1 block text-xs font-semibold text-[#102033]">
                  Confirm Password
                </label>
                <div className="relative flex items-center">
                  <Lock className="pointer-events-none absolute left-3.5 h-4 w-4 text-[#516275]" />
                  <input
                    type={showConfirm ? 'text' : 'password'}
                    value={confirmPassword}
                    onChange={(e) => {
                      setConfirmPassword(e.target.value);
                      clearFieldError('confirmPassword');
                    }}
                    placeholder="Re-enter password"
                    disabled={isLoading}
                    className={`min-h-[46px] w-full rounded-[12px] border pl-10 pr-12 text-sm focus:outline-none ${
                      errors.confirmPassword
                        ? 'border-[#B91C1C]'
                        : 'border-[#D5DEE9] focus:border-[#0F2744]'
                    }`}
                  />
                  <button
                    type="button"
                    onClick={() => setShowConfirm((v) => !v)}
                    aria-label={showConfirm ? 'Hide password' : 'Show password'}
                    className="absolute right-1 flex h-10 w-10 items-center justify-center text-[#516275]"
                  >
                    {showConfirm ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                  </button>
                </div>
                {errors.confirmPassword && (
                  <p className="mt-1 text-xs text-[#B91C1C]">{errors.confirmPassword}</p>
                )}
              </div>

              <button
                type="submit"
                disabled={isLoading}
                className="mt-1 flex min-h-[52px] w-full items-center justify-center rounded-[14px] bg-[#0F2744] px-5 py-3 text-sm font-semibold text-white transition-colors hover:bg-[#1B3B63] disabled:opacity-60"
              >
                {isLoading ? 'Creating Account...' : 'Register Citizen Account'}
              </button>

              <div className="my-1 h-px bg-[#E4EAF2]" />

              <div className="flex items-center justify-center gap-1.5 text-sm">
                <span className="text-[#516275]">Already registered?</span>
                <button
                  type="button"
                  onClick={() => onGoToLogin()}
                  className="min-h-[44px] px-1 text-sm font-semibold text-[#2B5B84] hover:underline"
                >
                  Sign In
                </button>
              </div>
            </form>
          </>
        )}
      </div>
    </div>
  );
};
