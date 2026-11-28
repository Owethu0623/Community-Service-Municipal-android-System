import React, { useState } from 'react';
import {
  AlertCircle,
  ArrowLeft,
  CheckCircle2,
  Eye,
  EyeOff,
  Info,
  Lock,
  Mail,
  Phone,
  User,
  UserPlus
} from 'lucide-react';
import { MsmpEmblem } from '../MsmpEmblem';
import {
  AccountStatus,
  DEPARTMENTS_SEED,
  LocalDemoUserRecord,
  MAINTENANCE_CATEGORIES_SEED,
  MUNICIPAL_ROLES,
  UserRoleType
} from '../types';

interface LoginViewProps {
  initialEmail: string;
  initialRememberMe: boolean;
  localAccounts: LocalDemoUserRecord[];
  onBack: () => void;
  onCreateAccountClick: () => void;
  onForgotPasswordClick: () => void;
  onAuthenticate: (
    email: string,
    password: string,
    rememberMe: boolean
  ) => Promise<{ ok: boolean; error?: string }>;
  onProvisionDemoUser: (input: {
    firstName: string;
    lastName: string;
    email: string;
    phoneNumber: string;
    password: string;
    roleCode: UserRoleType;
    accountStatus: AccountStatus;
    departmentId?: number | null;
    skillCategoryIds?: number[];
  }) => Promise<{ ok: boolean; error?: string; createdEmail?: string; summary?: string }>;
}

const EMAIL_REGEX = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;

export const LoginView: React.FC<LoginViewProps> = ({
  initialEmail,
  initialRememberMe,
  localAccounts,
  onBack,
  onCreateAccountClick,
  onForgotPasswordClick,
  onAuthenticate,
  onProvisionDemoUser
}) => {
  const [email, setEmail] = useState(initialEmail);
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [rememberMe, setRememberMe] = useState(initialRememberMe);
  const [emailError, setEmailError] = useState<string | null>(null);
  const [passwordError, setPasswordError] = useState<string | null>(null);
  const [authError, setAuthError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [demoBanner, setDemoBanner] = useState<string | null>(null);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [provFirst, setProvFirst] = useState('');
  const [provLast, setProvLast] = useState('');
  const [provEmail, setProvEmail] = useState('');
  const [provPhone, setProvPhone] = useState('');
  const [provPassword, setProvPassword] = useState('');
  const [showProvPassword, setShowProvPassword] = useState(false);
  const [provRole, setProvRole] = useState<UserRoleType>('CITIZEN');
  const [provStatus, setProvStatus] = useState<AccountStatus>('ACTIVE');
  const [provDepartmentId, setProvDepartmentId] = useState<number>(DEPARTMENTS_SEED[0].departmentId);
  const [provSkillIds, setProvSkillIds] = useState<number[]>([]);
  const [provError, setProvError] = useState<string | null>(null);
  const [provLoading, setProvLoading] = useState(false);

  const isProvisioningEmployeeRole = provRole !== 'CITIZEN' && provRole !== 'CANDIDATE';

  const handleLoginSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const trimmed = email.trim();

    let hasErr = false;
    if (!trimmed) {
      setEmailError('Email address is required.');
      hasErr = true;
    } else if (!EMAIL_REGEX.test(trimmed)) {
      setEmailError('Enter a valid email address.');
      hasErr = true;
    } else {
      setEmailError(null);
    }

    if (!password) {
      setPasswordError('Password is required.');
      hasErr = true;
    } else {
      setPasswordError(null);
    }

    if (hasErr) return;

    setIsLoading(true);
    setAuthError(null);
    const result = await onAuthenticate(trimmed, password, rememberMe);
    setIsLoading(false);

    if (!result.ok) {
      setAuthError(result.error || 'Authentication failed.');
    }
  };

  const handleProvisionSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setProvLoading(true);
    setProvError(null);

    const res = await onProvisionDemoUser({
      firstName: provFirst,
      lastName: provLast,
      email: provEmail,
      phoneNumber: provPhone,
      password: provPassword,
      roleCode: provRole,
      accountStatus: provStatus,
      departmentId: isProvisioningEmployeeRole ? provDepartmentId : null,
      skillCategoryIds: provRole === 'TECHNICIAN' ? provSkillIds : []
    });
    setProvLoading(false);

    if (!res.ok) {
      setProvError(res.error || 'Unable to provision local demo account.');
      return;
    }

    setIsModalOpen(false);
    setProvFirst('');
    setProvLast('');
    setProvEmail('');
    setProvPhone('');
    setProvPassword('');
    setProvSkillIds([]);
    setShowProvPassword(false);
    if (res.createdEmail) {
      setEmail(res.createdEmail);
      setPassword('');
      setEmailError(null);
      setAuthError(null);
      setDemoBanner(res.summary || `Demo account created for ${res.createdEmail}.`);
    }
  };

  return (
    <div className="relative flex min-h-full flex-col bg-[#F6F8FB]">
      <header className="sticky top-0 z-20 flex h-14 items-center bg-[#0F2744] px-2 text-white">
        <button
          type="button"
          onClick={onBack}
          aria-label="Navigate back"
          className="flex h-11 w-11 items-center justify-center rounded-lg text-white transition-colors hover:bg-white/10"
        >
          <ArrowLeft className="h-5 w-5" />
        </button>
        <h1 className="flex-1 pr-11 text-center text-lg font-semibold">Portal Sign In</h1>
      </header>

      <div className="flex flex-1 flex-col gap-4 px-5 py-5">
        <div className="flex items-center gap-3.5">
          <MsmpEmblem size={50} containerBg="#0F2744" foreground="#FFFFFF" />
          <div>
            <h2 className="text-xl font-semibold text-[#102033]">Sign in to MSMP</h2>
            <p className="text-sm text-[#516275]">Access your role-specific municipal workspace</p>
          </div>
        </div>

        {demoBanner && (
          <div className="flex items-start gap-3 rounded-[14px] bg-[#DCFCE7] p-3.5 text-[#166534]">
            <CheckCircle2 className="mt-0.5 h-5 w-5 shrink-0" />
            <div>
              <p className="text-sm font-semibold">Local Demo Account Ready</p>
              <p className="mt-0.5 text-xs leading-relaxed">{demoBanner}</p>
            </div>
          </div>
        )}

        <form
          onSubmit={handleLoginSubmit}
          className="flex flex-col gap-3.5 rounded-[18px] border border-[#E4EAF2] bg-white p-5 shadow-[0_1px_2px_rgba(16,32,51,0.04)]"
        >
          {authError && (
            <div className="flex items-start gap-2.5 rounded-[12px] bg-[#FEE2E2] p-3 text-[#B91C1C]">
              <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
              <div>
                <p className="text-xs font-semibold">Authentication Failed</p>
                <p className="mt-0.5 text-xs leading-relaxed">{authError}</p>
              </div>
            </div>
          )}

          <div>
            <label htmlFor="login-email" className="mb-1.5 block text-xs font-semibold text-[#102033]">
              Email Address
            </label>
            <div className="relative flex items-center">
              <Mail className="pointer-events-none absolute left-3.5 h-4 w-4 text-[#516275]" />
              <input
                id="login-email"
                type="email"
                value={email}
                onChange={(e) => {
                  setEmail(e.target.value);
                  setEmailError(null);
                  setAuthError(null);
                }}
                placeholder="name@municipality.gov"
                disabled={isLoading}
                className={`min-h-[48px] w-full rounded-[12px] border bg-white pl-10 pr-3.5 text-sm text-[#102033] placeholder:text-[#738496] focus:outline-none ${
                  emailError
                    ? 'border-[#B91C1C] focus:border-[#B91C1C]'
                    : 'border-[#D5DEE9] focus:border-[#0F2744]'
                }`}
              />
            </div>
            {emailError && <p className="mt-1 text-xs text-[#B91C1C]">{emailError}</p>}
          </div>

          <div>
            <label
              htmlFor="login-password"
              className="mb-1.5 block text-xs font-semibold text-[#102033]"
            >
              Password
            </label>
            <div className="relative flex items-center">
              <Lock className="pointer-events-none absolute left-3.5 h-4 w-4 text-[#516275]" />
              <input
                id="login-password"
                type={showPassword ? 'text' : 'password'}
                value={password}
                onChange={(e) => {
                  setPassword(e.target.value);
                  setPasswordError(null);
                  setAuthError(null);
                }}
                placeholder="Enter password"
                disabled={isLoading}
                className={`min-h-[48px] w-full rounded-[12px] border bg-white pl-10 pr-12 text-sm text-[#102033] placeholder:text-[#738496] focus:outline-none ${
                  passwordError
                    ? 'border-[#B91C1C] focus:border-[#B91C1C]'
                    : 'border-[#D5DEE9] focus:border-[#0F2744]'
                }`}
              />
              <button
                type="button"
                onClick={() => setShowPassword((prev) => !prev)}
                aria-label={showPassword ? 'Hide password' : 'Show password'}
                className="absolute right-1 flex h-11 w-11 items-center justify-center rounded-lg text-[#516275] hover:text-[#102033]"
              >
                {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
              </button>
            </div>
            {passwordError && <p className="mt-1 text-xs text-[#B91C1C]">{passwordError}</p>}
          </div>

          <div className="flex items-center justify-between gap-2">
            <label className="flex min-h-[44px] cursor-pointer items-center gap-2 text-sm text-[#102033]">
              <input
                type="checkbox"
                checked={rememberMe}
                onChange={(e) => setRememberMe(e.target.checked)}
                disabled={isLoading}
                className="h-4 w-4 rounded border-[#D5DEE9] accent-[#0F2744]"
              />
              <span>Remember me</span>
            </label>

            <button
              type="button"
              onClick={onForgotPasswordClick}
              disabled={isLoading}
              className="min-h-[44px] px-1 text-xs font-semibold text-[#2B5B84] hover:underline whitespace-nowrap shrink-0"
            >
              Forgot password?
            </button>
          </div>

          <button
            type="submit"
            disabled={isLoading}
            className="flex min-h-[52px] w-full items-center justify-center rounded-[14px] bg-[#0F2744] px-5 py-3 text-sm font-semibold text-white transition-colors hover:bg-[#1B3B63] disabled:opacity-60"
          >
            {isLoading ? 'Signing in...' : 'Login'}
          </button>

          <div className="my-1 h-px bg-[#E4EAF2]" />

          <div className="flex items-center justify-center gap-1.5 text-sm">
            <span className="text-[#516275]">New public citizen?</span>
            <button
              type="button"
              onClick={onCreateAccountClick}
              className="min-h-[44px] px-1 text-sm font-semibold text-[#2B5B84] hover:underline whitespace-nowrap shrink-0"
            >
              Create Account
            </button>
          </div>
        </form>

        <section className="flex flex-col gap-3 rounded-[18px] border border-[#D5DEE9] bg-white p-5">
          <div className="flex items-start gap-2.5 rounded-[12px] bg-[#FEF3C7] p-3.5 text-[#92400E]">
            <Info className="mt-0.5 h-4 w-4 shrink-0" />
            <div>
              <p className="text-xs font-semibold">Local Demonstration Authentication</p>
              <p className="mt-1 text-xs leading-relaxed">
                Batch 2 verifies credentials locally using salted PBKDF2-SHA256 hashes (matching
                the Room SQLite v2 identity schema). Local password storage is for demonstration
                only and does not represent shared municipal production authentication.
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={() => {
              setProvError(null);
              setIsModalOpen(true);
            }}
            className="flex min-h-[48px] w-full items-center justify-center gap-2 rounded-[14px] border border-[#0F2744] bg-white px-4 py-2.5 text-sm font-semibold text-[#0F2744] transition-colors hover:bg-[#EEF4FB]"
          >
            <UserPlus className="h-4 w-4" />
            <span>Provision Local Demo Account (All Roles)</span>
          </button>

          {localAccounts.length > 0 && (
            <div className="pt-1">
              <div className="mb-2.5 h-px bg-[#E4EAF2]" />
              <p className="mb-2 text-xs font-medium text-[#738496]">
                Local Accounts (tap to fill email)
              </p>
              <div className="flex flex-col gap-2">
                {localAccounts.map((acc) => {
                  const roleLabel =
                    MUNICIPAL_ROLES.find((r) => r.roleCode === acc.roleCode)?.displayName ||
                    acc.roleCode;
                  return (
                    <button
                      key={acc.userId}
                      type="button"
                      onClick={() => {
                        setEmail(acc.email);
                        setEmailError(null);
                        setAuthError(null);
                      }}
                      className="flex min-h-[52px] w-full items-center justify-between gap-2 rounded-[10px] border border-[#E4EAF2] bg-[#EEF4FB] px-3 py-2 text-left transition-colors hover:border-[#2B5B84]"
                    >
                      <div className="min-w-0">
                        <p className="truncate text-sm font-semibold text-[#102033]">
                          {acc.fullName}
                        </p>
                        <p className="truncate text-xs text-[#516275]">
                          {acc.email} · {acc.accountStatus}
                        </p>
                      </div>
                      <span
                        className={`shrink-0 rounded-[6px] px-2.5 py-1 text-[11px] font-medium text-white ${
                          acc.accountStatus === 'ACTIVE' ? 'bg-[#0F2744]' : 'bg-[#B91C1C]'
                        }`}
                      >
                        {roleLabel}
                      </span>
                    </button>
                  );
                })}
              </div>
            </div>
          )}
        </section>
      </div>

      {isModalOpen && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-[#091A2E]/60 p-4 backdrop-blur-[2px]"
          role="dialog"
          aria-modal="true"
          aria-labelledby="provision-dialog-title"
        >
          <form
            onSubmit={handleProvisionSubmit}
            className="max-h-[90vh] w-full max-w-[400px] overflow-y-auto rounded-[20px] bg-white p-5 shadow-xl"
          >
            <div className="flex flex-col items-center text-center">
              <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-[#EEF4FB] text-[#0F2744]">
                <UserPlus className="h-5 w-5" />
              </div>
              <h3 id="provision-dialog-title" className="mt-3 text-lg font-semibold text-[#102033]">
                Provision Local Demo User
              </h3>
              <p className="mt-1 text-xs leading-relaxed text-[#516275]">
                Evaluator tool to test any of the 16 municipal roles or suspended status locally
                without hardcoding passwords.
              </p>
            </div>

            {provError && (
              <div className="mt-3 flex items-start gap-2 rounded-[10px] bg-[#FEE2E2] p-3 text-xs text-[#B91C1C]">
                <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
                <span>{provError}</span>
              </div>
            )}

            <div className="mt-4 flex flex-col gap-2.5">
              <div className="grid grid-cols-2 gap-2">
                <div>
                  <label className="mb-1 block text-xs font-semibold text-[#102033]">
                    First Name
                  </label>
                  <div className="relative flex items-center">
                    <User className="pointer-events-none absolute left-3 h-4 w-4 text-[#516275]" />
                    <input
                      type="text"
                      value={provFirst}
                      onChange={(e) => {
                        setProvFirst(e.target.value);
                        setProvError(null);
                      }}
                      placeholder="First"
                      disabled={provLoading}
                      className="min-h-[42px] w-full rounded-[10px] border border-[#D5DEE9] pl-8 pr-2 text-sm focus:border-[#0F2744] focus:outline-none"
                    />
                  </div>
                </div>
                <div>
                  <label className="mb-1 block text-xs font-semibold text-[#102033]">
                    Last Name
                  </label>
                  <input
                    type="text"
                    value={provLast}
                    onChange={(e) => {
                      setProvLast(e.target.value);
                      setProvError(null);
                    }}
                    placeholder="Last"
                    disabled={provLoading}
                    className="min-h-[42px] w-full rounded-[10px] border border-[#D5DEE9] px-3 text-sm focus:border-[#0F2744] focus:outline-none"
                  />
                </div>
              </div>

              <div>
                <label className="mb-1 block text-xs font-semibold text-[#102033]">
                  Email Address
                </label>
                <div className="relative flex items-center">
                  <Mail className="pointer-events-none absolute left-3 h-4 w-4 text-[#516275]" />
                  <input
                    type="email"
                    value={provEmail}
                    onChange={(e) => {
                      setProvEmail(e.target.value);
                      setProvError(null);
                    }}
                    placeholder="user@municipality.gov"
                    disabled={provLoading}
                    className="min-h-[42px] w-full rounded-[10px] border border-[#D5DEE9] pl-9 pr-3 text-sm focus:border-[#0F2744] focus:outline-none"
                  />
                </div>
              </div>

              <div>
                <label className="mb-1 block text-xs font-semibold text-[#102033]">
                  Phone Number
                </label>
                <div className="relative flex items-center">
                  <Phone className="pointer-events-none absolute left-3 h-4 w-4 text-[#516275]" />
                  <input
                    type="tel"
                    value={provPhone}
                    onChange={(e) => {
                      setProvPhone(e.target.value);
                      setProvError(null);
                    }}
                    placeholder="+27 82 555 0100"
                    disabled={provLoading}
                    className="min-h-[42px] w-full rounded-[10px] border border-[#D5DEE9] pl-9 pr-3 text-sm focus:border-[#0F2744] focus:outline-none"
                  />
                </div>
              </div>

              <div>
                <label className="mb-1 block text-xs font-semibold text-[#102033]">
                  Demo Password
                </label>
                <div className="relative flex items-center">
                  <Lock className="pointer-events-none absolute left-3 h-4 w-4 text-[#516275]" />
                  <input
                    type={showProvPassword ? 'text' : 'password'}
                    value={provPassword}
                    onChange={(e) => {
                      setProvPassword(e.target.value);
                      setProvError(null);
                    }}
                    placeholder="Minimum 8 characters"
                    disabled={provLoading}
                    className="min-h-[42px] w-full rounded-[10px] border border-[#D5DEE9] pl-9 pr-10 text-sm focus:border-[#0F2744] focus:outline-none"
                  />
                  <button
                    type="button"
                    onClick={() => setShowProvPassword((v) => !v)}
                    className="absolute right-1 flex h-9 w-9 items-center justify-center text-[#516275]"
                  >
                    {showProvPassword ? (
                      <EyeOff className="h-4 w-4" />
                    ) : (
                      <Eye className="h-4 w-4" />
                    )}
                  </button>
                </div>
              </div>

              <div>
                <label className="mb-1 block text-xs font-semibold text-[#102033]">
                  Municipal Role (16 Supported Roles)
                </label>
                <select
                  value={provRole}
                  onChange={(e) => setProvRole(e.target.value as UserRoleType)}
                  disabled={provLoading}
                  className="min-h-[42px] w-full rounded-[10px] border border-[#D5DEE9] bg-white px-3 text-sm text-[#102033] focus:border-[#0F2744] focus:outline-none"
                >
                  {MUNICIPAL_ROLES.map((r) => (
                    <option key={r.roleCode} value={r.roleCode}>
                      {r.displayName} ({r.dashboardTitle})
                    </option>
                  ))}
                </select>
              </div>

              {isProvisioningEmployeeRole && (
                <div>
                  <label className="mb-1 block text-xs font-semibold text-[#102033]">
                    Municipal Department (Employee Profile)
                  </label>
                  <select
                    value={provDepartmentId}
                    onChange={(e) => setProvDepartmentId(Number(e.target.value))}
                    disabled={provLoading}
                    className="min-h-[42px] w-full rounded-[10px] border border-[#D5DEE9] bg-white px-3 text-sm text-[#102033] focus:border-[#0F2744] focus:outline-none"
                  >
                    {DEPARTMENTS_SEED.map((dept) => (
                      <option key={dept.departmentId} value={dept.departmentId}>
                        {dept.name}
                      </option>
                    ))}
                  </select>
                </div>
              )}

              {provRole === 'TECHNICIAN' && (
                <div>
                  <p className="mb-1 text-xs font-semibold text-[#102033]">
                    Technician Trade Skills (Optional)
                  </p>
                  <div className="flex flex-wrap gap-1.5">
                    {MAINTENANCE_CATEGORIES_SEED.map((cat) => {
                      const active = provSkillIds.includes(cat.categoryId);
                      return (
                        <button
                          key={cat.categoryId}
                          type="button"
                          onClick={() =>
                            setProvSkillIds((prev) =>
                              active
                                ? prev.filter((id) => id !== cat.categoryId)
                                : [...prev, cat.categoryId]
                            )
                          }
                          className={`rounded-[8px] border px-2.5 py-1 text-[11px] font-medium transition-colors ${
                            active
                              ? 'border-[#0F2744] bg-[#0F2744] text-white'
                              : 'border-[#D5DEE9] bg-white text-[#516275]'
                          }`}
                        >
                          {cat.name}
                        </button>
                      );
                    })}
                  </div>
                </div>
              )}

              <div>
                <p className="mb-1 text-xs font-semibold text-[#102033]">Initial Account Status</p>
                <div className="grid grid-cols-2 gap-2">
                  {(['ACTIVE', 'SUSPENDED'] as AccountStatus[]).map((status) => (
                    <button
                      key={status}
                      type="button"
                      onClick={() => setProvStatus(status)}
                      className={`min-h-[40px] rounded-[10px] border px-2.5 text-xs font-medium transition-colors ${
                        provStatus === status
                          ? 'border-[#0F2744] bg-[#0F2744] text-white'
                          : 'border-[#D5DEE9] bg-white text-[#102033]'
                      }`}
                    >
                      {status}
                    </button>
                  ))}
                </div>
              </div>
            </div>

            <div className="mt-5 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setIsModalOpen(false)}
                disabled={provLoading}
                className="min-h-[44px] rounded-[10px] px-4 text-xs font-semibold text-[#516275] hover:bg-[#F6F8FB]"
              >
                Cancel
              </button>
              <button
                type="submit"
                disabled={provLoading}
                className="min-h-[44px] rounded-[10px] bg-[#0F2744] px-4 text-xs font-semibold text-white hover:bg-[#1B3B63] disabled:opacity-60"
              >
                {provLoading ? 'Saving...' : 'Create Account'}
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
