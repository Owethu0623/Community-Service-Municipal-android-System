/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import React, { useCallback, useEffect, useState } from 'react';
import { RotateCcw, Smartphone, Tablet, Trash2 } from 'lucide-react';
import { hashDemoPassword, verifyDemoPassword } from './preview/crypto';
import { ForgotPasswordView } from './preview/screens/ForgotPasswordView';
import { LoginView } from './preview/screens/LoginView';
import { PlaceholderView } from './preview/screens/PlaceholderView';
import { ProfileView } from './preview/screens/ProfileView';
import { RegistrationView } from './preview/screens/RegistrationView';
import { SplashView } from './preview/screens/SplashView';
import { WelcomeView } from './preview/screens/WelcomeView';
import { CitizenAccountSettingsView } from './preview/screens/citizen/CitizenAccountSettingsView';
import { CitizenDashboardView } from './preview/screens/citizen/CitizenDashboardView';
import { PublicAnnouncementsView } from './preview/screens/citizen/PublicAnnouncementsView';
import { MaintenanceCategoriesView } from './preview/screens/maintenance/MaintenanceCategoriesView';
import { MaintenanceRequestDetailView } from './preview/screens/maintenance/MaintenanceRequestDetailView';
import { MyMaintenanceRequestsView } from './preview/screens/maintenance/MyMaintenanceRequestsView';
import {
  MaintenanceSubmitPayload,
  SubmitMaintenanceRequestView
} from './preview/screens/maintenance/SubmitMaintenanceRequestView';
import {
  AdminMaintenanceDashboardView,
  AdminRequestDetailView,
  AdminRequestManagementView
} from './preview/screens/operations/AdminMaintenanceViews';
import {
  SupervisorDashboardView,
  SupervisorVerificationView
} from './preview/screens/operations/SupervisorViews';
import { TechnicianManagementView } from './preview/screens/operations/TechnicianManagementView';
import {
  TechnicianAssignedJobsView,
  TechnicianDashboardView,
  TechnicianJobDetailView
} from './preview/screens/operations/TechnicianViews';
import {
  StagedEvidenceDraft,
  WorkflowActionResponse
} from './preview/screens/operations/operationsUi';
import {
  AccountHistoryRecord,
  AccountStatus,
  AdminRequestFilter,
  AuthenticatedUser,
  CITIZEN_SERVICE_SHORTCUTS,
  COMPLETION_CHECKLIST_SEED,
  CitizenNotificationItem,
  CitizenPortalTab,
  DEPARTMENTS_SEED,
  EmployeeEmploymentStatus,
  EmployeeProfileRecord,
  EvidenceType,
  HOLD_REASON_LABELS,
  HoldReason,
  INITIAL_DEMO_NOTIFICATIONS,
  LocalDemoUserRecord,
  LoginAttemptRecord,
  MAINTENANCE_CATEGORIES_SEED,
  MAINTENANCE_STATUS_META,
  MUNICIPAL_ROLES,
  MaintenancePriority,
  MaintenanceRequestRecord,
  MsmpRoute,
  OperationalNotificationRecord,
  REASSIGNMENT_REASON_LABELS,
  REVIEW_DECISION_LABELS,
  ReassignmentReason,
  ReviewDecision,
  TechnicianDirectoryEntry,
  TechnicianJobFilter,
  UserRoleType,
  VerificationDecision,
  WorkNoteCategory
} from './preview/types';

const STORAGE_USERS_KEY = 'msmp_preview_room_users_v2';
const STORAGE_REMEMBER_KEY = 'msmp_preview_remember_prefs_v2';
const STORAGE_ATTEMPTS_KEY = 'msmp_preview_login_attempts_v2';
const STORAGE_HISTORY_KEY = 'msmp_preview_account_history_v2';
const STORAGE_MAINTENANCE_KEY = 'msmp_preview_maintenance_requests_v3';
const STORAGE_EMPLOYEE_PROFILES_KEY = 'msmp_preview_employee_profiles_v4';
const STORAGE_OP_NOTIFICATIONS_KEY = 'msmp_preview_op_notifications_v4';
const EMAIL_REGEX = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
const MAX_FAILED_ATTEMPTS = 5;

function loadStoredUsers(): LocalDemoUserRecord[] {
  try {
    const raw = localStorage.getItem(STORAGE_USERS_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

function loadStoredAttempts(): LoginAttemptRecord[] {
  try {
    const raw = localStorage.getItem(STORAGE_ATTEMPTS_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

function loadRememberPrefs(): { rememberMe: boolean; email: string; sessionToken: string | null } {
  try {
    const raw = localStorage.getItem(STORAGE_REMEMBER_KEY);
    if (!raw) return { rememberMe: false, email: '', sessionToken: null };
    const parsed = JSON.parse(raw);
    return {
      rememberMe: Boolean(parsed?.rememberMe),
      email: parsed?.rememberMe && typeof parsed?.email === 'string' ? parsed.email : '',
      sessionToken:
        parsed?.rememberMe && typeof parsed?.sessionToken === 'string'
          ? parsed.sessionToken
          : null
    };
  } catch {
    return { rememberMe: false, email: '', sessionToken: null };
  }
}

function loadStoredHistory(): AccountHistoryRecord[] {
  try {
    const raw = localStorage.getItem(STORAGE_HISTORY_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

function loadStoredMaintenanceRequests(): MaintenanceRequestRecord[] {
  try {
    const raw = localStorage.getItem(STORAGE_MAINTENANCE_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

function loadStoredEmployeeProfiles(): EmployeeProfileRecord[] {
  try {
    const raw = localStorage.getItem(STORAGE_EMPLOYEE_PROFILES_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

function loadStoredOperationalNotifications(): OperationalNotificationRecord[] {
  try {
    const raw = localStorage.getItem(STORAGE_OP_NOTIFICATIONS_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

function backfillProfilesForUsers(
  users: LocalDemoUserRecord[],
  existingProfiles: EmployeeProfileRecord[]
): EmployeeProfileRecord[] {
  const now = Date.now();
  const next = [...existingProfiles];
  let seq =
    next.length > 0 ? Math.max(...next.map((p) => p.employeeProfileId)) + 1 : 1;

  for (const user of users) {
    const isEmployee = user.roleCode !== 'CITIZEN' && user.roleCode !== 'CANDIDATE';
    if (!isEmployee) continue;
    if (next.some((p) => p.userId === user.userId)) continue;
    const roleMeta = MUNICIPAL_ROLES.find((r) => r.roleCode === user.roleCode);
    const empStatus: EmployeeEmploymentStatus =
      user.accountStatus === 'ACTIVE' ? 'ACTIVE' : 'INACTIVE';
    next.push({
      employeeProfileId: seq,
      userId: user.userId,
      employeeNumber: `EMP-${String(seq).padStart(4, '0')}`,
      departmentId: DEPARTMENTS_SEED[0].departmentId,
      jobTitle: roleMeta?.displayName ?? user.roleCode,
      employmentStatus: empStatus,
      isFieldAvailable: empStatus === 'ACTIVE',
      skills: [],
      createdAtEpochMillis: now,
      updatedAtEpochMillis: now
    });
    seq += 1;
  }
  return next;
}

export default function App() {
  const [currentRoute, setCurrentRoute] = useState<MsmpRoute>('splash');
  const [routeHistory, setRouteHistory] = useState<MsmpRoute[]>([]);
  const [splashKey, setSplashKey] = useState(0);
  const [viewportMode, setViewportMode] = useState<'phone' | 'tablet'>('phone');
  const [prefillLoginEmail, setPrefillLoginEmail] = useState<string | null>(null);
  const [citizenTab, setCitizenTab] = useState<CitizenPortalTab>('home');
  const [selectedCategoryIdForSubmit, setSelectedCategoryIdForSubmit] = useState<number | null>(
    null
  );
  const [editingRequestIdForSubmit, setEditingRequestIdForSubmit] = useState<number | null>(null);
  const [selectedRequestIdForDetail, setSelectedRequestIdForDetail] = useState<number | null>(null);
  const [adminQueueFilter, setAdminQueueFilter] = useState<AdminRequestFilter>('ALL');
  const [techJobsFilter, setTechJobsFilter] = useState<TechnicianJobFilter>('ALL');

  const [localAccounts, setLocalAccounts] = useState<LocalDemoUserRecord[]>(() =>
    loadStoredUsers()
  );
  const [employeeProfiles, setEmployeeProfiles] = useState<EmployeeProfileRecord[]>(() =>
    backfillProfilesForUsers(loadStoredUsers(), loadStoredEmployeeProfiles())
  );
  const [loginAttempts, setLoginAttempts] = useState<LoginAttemptRecord[]>(() =>
    loadStoredAttempts()
  );
  const [accountHistory, setAccountHistory] = useState<AccountHistoryRecord[]>(() =>
    loadStoredHistory()
  );
  const [maintenanceRequests, setMaintenanceRequests] = useState<MaintenanceRequestRecord[]>(() =>
    loadStoredMaintenanceRequests()
  );
  const [operationalNotifications, setOperationalNotifications] = useState<
    OperationalNotificationRecord[]
  >(() => loadStoredOperationalNotifications());
  const [demoNotifications, setDemoNotifications] = useState<CitizenNotificationItem[]>(
    () => INITIAL_DEMO_NOTIFICATIONS
  );
  const [rememberPrefs, setRememberPrefs] = useState(() => loadRememberPrefs());
  const [currentUser, setCurrentUser] = useState<AuthenticatedUser | null>(null);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_USERS_KEY, JSON.stringify(localAccounts));
    } catch {
      // Ignore storage quota errors
    }
  }, [localAccounts]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_EMPLOYEE_PROFILES_KEY, JSON.stringify(employeeProfiles));
    } catch {
      // Ignore storage quota errors
    }
  }, [employeeProfiles]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_ATTEMPTS_KEY, JSON.stringify(loginAttempts.slice(0, 25)));
    } catch {
      // Ignore storage quota errors
    }
  }, [loginAttempts]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_HISTORY_KEY, JSON.stringify(accountHistory.slice(0, 50)));
    } catch {
      // Ignore storage quota errors
    }
  }, [accountHistory]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_MAINTENANCE_KEY, JSON.stringify(maintenanceRequests));
    } catch {
      // Ignore storage quota errors
    }
  }, [maintenanceRequests]);

  useEffect(() => {
    try {
      localStorage.setItem(
        STORAGE_OP_NOTIFICATIONS_KEY,
        JSON.stringify(operationalNotifications.slice(0, 100))
      );
    } catch {
      // Ignore storage quota errors
    }
  }, [operationalNotifications]);

  const navigateTo = useCallback(
    (nextRoute: MsmpRoute, options?: { clearHistory?: boolean }) => {
      if (options?.clearHistory) {
        setRouteHistory([]);
      } else {
        setRouteHistory((prev) => [...prev, currentRoute]);
      }
      setCurrentRoute(nextRoute);
    },
    [currentRoute]
  );

  const navigateBack = useCallback(() => {
    setRouteHistory((prev) => {
      if (prev.length === 0) {
        setCurrentRoute('welcome');
        return [];
      }
      const next = [...prev];
      const last = next.pop() || 'welcome';
      setCurrentRoute(last);
      return next;
    });
  }, []);

  const handleSplashComplete = useCallback(() => {
    setRouteHistory([]);
    if (rememberPrefs.rememberMe && rememberPrefs.sessionToken && rememberPrefs.email) {
      const matched = localAccounts.find(
        (u) => u.email.toLowerCase() === rememberPrefs.email.toLowerCase()
      );
      if (matched && matched.accountStatus === 'ACTIVE') {
        const roleDef = MUNICIPAL_ROLES.find((r) => r.roleCode === matched.roleCode);
        if (roleDef) {
          setCurrentUser({
            userId: matched.userId,
            email: matched.email,
            firstName: matched.firstName,
            lastName: matched.lastName,
            fullName: matched.fullName,
            phoneNumber: matched.phoneNumber,
            nationalIdNumber: matched.nationalIdNumber,
            accountStatus: matched.accountStatus,
            primaryRole: roleDef,
            createdAtEpochMillis: matched.createdAtEpochMillis,
            sessionToken: rememberPrefs.sessionToken,
            isDemonstrationSession: true
          });
          setCurrentRoute(roleDef.dashboardRoute);
          return;
        }
      }
    }
    setCurrentRoute('welcome');
  }, [localAccounts, rememberPrefs]);

  const handleReplaySplash = () => {
    setRouteHistory([]);
    setSplashKey((k) => k + 1);
    setCurrentRoute('splash');
  };

  const handleSignOut = () => {
    setCurrentUser(null);
    const updated = {
      rememberMe: rememberPrefs.rememberMe,
      email: rememberPrefs.rememberMe ? rememberPrefs.email : '',
      sessionToken: null
    };
    setRememberPrefs(updated);
    try {
      localStorage.setItem(STORAGE_REMEMBER_KEY, JSON.stringify(updated));
    } catch {
      // Ignore storage errors
    }
    setRouteHistory([]);
    setCurrentRoute('welcome');
  };

  const appendAttempt = (email: string, wasSuccessful: boolean, failureReason: string | null) => {
    setLoginAttempts((prev) => [
      {
        attemptId: Date.now() + Math.floor(Math.random() * 1000),
        email,
        wasSuccessful,
        failureReason,
        attemptedAtEpochMillis: Date.now()
      },
      ...prev
    ]);
  };

  const appendHistory = (
    userId: number,
    eventType: AccountHistoryRecord['eventType'],
    summary: string
  ) => {
    setAccountHistory((prev) => [
      {
        historyId: Date.now() + Math.floor(Math.random() * 1000),
        userId,
        eventType,
        summary,
        createdAtEpochMillis: Date.now()
      },
      ...prev
    ]);
  };

  const handleRegisterCitizen = async (input: {
    firstName: string;
    lastName: string;
    email: string;
    phoneNumber: string;
    nationalIdNumber: string;
    password: string;
    confirmPassword: string;
  }): Promise<{ ok: boolean; error?: string; fieldError?: string; createdEmail?: string }> => {
    const normalizedEmail = input.email.trim().toLowerCase();
    const exists = localAccounts.some((u) => u.email.toLowerCase() === normalizedEmail);
    if (exists) {
      return {
        ok: false,
        fieldError: 'email',
        error: 'An account with this email address already exists.'
      };
    }

    const passwordHash = await hashDemoPassword(input.password);
    const nextId =
      localAccounts.length > 0 ? Math.max(...localAccounts.map((u) => u.userId)) + 1 : 1;
    const first = input.firstName.trim();
    const last = input.lastName.trim();

    const newUser: LocalDemoUserRecord = {
      userId: nextId,
      email: normalizedEmail,
      firstName: first,
      lastName: last,
      fullName: `${first} ${last}`,
      phoneNumber: input.phoneNumber.trim(),
      nationalIdNumber: input.nationalIdNumber.trim() || null,
      passwordHash,
      roleCode: 'CITIZEN',
      accountStatus: 'ACTIVE',
      failedLoginAttempts: 0,
      lockedUntilEpochMillis: null,
      createdAtEpochMillis: Date.now()
    };

    setLocalAccounts((prev) => [newUser, ...prev]);
    appendHistory(
      nextId,
      'REGISTERED',
      'Public Citizen account registered via local demonstration flow.'
    );
    return { ok: true, createdEmail: normalizedEmail };
  };

  const handleAuthenticate = async (
    email: string,
    password: string,
    rememberMe: boolean
  ): Promise<{ ok: boolean; error?: string }> => {
    const normalizedEmail = email.trim().toLowerCase();
    const record = localAccounts.find((u) => u.email.toLowerCase() === normalizedEmail);
    const now = Date.now();

    if (!record) {
      appendAttempt(normalizedEmail, false, 'UNKNOWN_ACCOUNT');
      return {
        ok: false,
        error:
          localAccounts.length === 0
            ? 'No local accounts exist yet. Register as a Citizen or provision a local demo user below.'
            : 'Invalid email address or password.'
      };
    }

    if (record.accountStatus === 'SUSPENDED') {
      appendAttempt(normalizedEmail, false, 'ACCOUNT_SUSPENDED');
      return {
        ok: false,
        error: 'This account has been suspended and cannot sign in. Contact municipal administration.'
      };
    }

    if (record.accountStatus === 'DEACTIVATED') {
      appendAttempt(normalizedEmail, false, 'ACCOUNT_DEACTIVATED');
      return { ok: false, error: 'This account is deactivated and cannot sign in.' };
    }

    if (
      record.accountStatus === 'LOCKED' &&
      (record.lockedUntilEpochMillis === null || record.lockedUntilEpochMillis > now)
    ) {
      appendAttempt(normalizedEmail, false, 'ACCOUNT_LOCKED');
      return {
        ok: false,
        error:
          'This account is temporarily locked due to repeated failed sign-in attempts. Use Forgot password to reset.'
      };
    }

    const matches = await verifyDemoPassword(password, record.passwordHash);
    if (!matches) {
      const updatedFailures = record.failedLoginAttempts + 1;
      const shouldLock = updatedFailures >= MAX_FAILED_ATTEMPTS;
      const lockUntil = shouldLock ? now + 5 * 60 * 1000 : null;

      setLocalAccounts((prev) =>
        prev.map((u) =>
          u.userId === record.userId
            ? {
                ...u,
                failedLoginAttempts: updatedFailures,
                accountStatus: shouldLock ? 'LOCKED' : 'ACTIVE',
                lockedUntilEpochMillis: lockUntil
              }
            : u
        )
      );

      appendAttempt(
        normalizedEmail,
        false,
        shouldLock ? 'LOCKED_AFTER_FAILURES' : 'INVALID_PASSWORD'
      );

      if (shouldLock) {
        return {
          ok: false,
          error:
            'This account is temporarily locked due to repeated failed sign-in attempts. Use Forgot password to reset.'
        };
      }

      const remaining = MAX_FAILED_ATTEMPTS - updatedFailures;
      return {
        ok: false,
        error: `Invalid email address or password. (${remaining} attempt${
          remaining === 1 ? '' : 's'
        } remaining before temporary lockout)`
      };
    }

    const roleDef = MUNICIPAL_ROLES.find((r) => r.roleCode === record.roleCode);
    if (!roleDef) {
      return { ok: false, error: 'No valid municipal role is assigned to this account.' };
    }

    const sessionToken = crypto.randomUUID ? crypto.randomUUID() : `sess_${now}`;

    setLocalAccounts((prev) =>
      prev.map((u) =>
        u.userId === record.userId
          ? {
              ...u,
              failedLoginAttempts: 0,
              lockedUntilEpochMillis: null,
              accountStatus: 'ACTIVE'
            }
          : u
      )
    );
    appendAttempt(normalizedEmail, true, null);
    appendHistory(
      record.userId,
      'SIGNED_IN',
      `Signed in to ${roleDef.displayName} portal via local demonstration.`
    );

    const updatedPrefs = {
      rememberMe,
      email: rememberMe ? record.email : '',
      sessionToken: rememberMe ? sessionToken : null
    };
    setRememberPrefs(updatedPrefs);
    try {
      localStorage.setItem(STORAGE_REMEMBER_KEY, JSON.stringify(updatedPrefs));
    } catch {
      // Ignore storage errors
    }

    setCurrentUser({
      userId: record.userId,
      email: record.email,
      firstName: record.firstName,
      lastName: record.lastName,
      fullName: record.fullName,
      phoneNumber: record.phoneNumber,
      nationalIdNumber: record.nationalIdNumber,
      accountStatus: 'ACTIVE',
      primaryRole: roleDef,
      createdAtEpochMillis: record.createdAtEpochMillis,
      sessionToken,
      isDemonstrationSession: true
    });

    setCitizenTab('home');
    navigateTo(roleDef.dashboardRoute);
    return { ok: true };
  };

  const handleProvisionDemoUser = async (input: {
    firstName: string;
    lastName: string;
    email: string;
    phoneNumber: string;
    password: string;
    roleCode: UserRoleType;
    accountStatus: AccountStatus;
    departmentId?: number | null;
    skillCategoryIds?: number[];
  }): Promise<{ ok: boolean; error?: string; createdEmail?: string; summary?: string }> => {
    const first = input.firstName.trim();
    const last = input.lastName.trim();
    const normalizedEmail = input.email.trim().toLowerCase();
    const phone = input.phoneNumber.trim();

    if (first.length < 2) return { ok: false, error: 'First name must be at least 2 characters.' };
    if (last.length < 2) return { ok: false, error: 'Last name must be at least 2 characters.' };
    if (!EMAIL_REGEX.test(normalizedEmail)) {
      return { ok: false, error: 'Enter a valid email address.' };
    }
    const digits = phone.replace(/\D/g, '');
    if (digits.length < 7 || digits.length > 15) {
      return { ok: false, error: 'Enter a valid phone number.' };
    }
    if (!input.password || input.password.length < 8) {
      return { ok: false, error: 'Password must be at least 8 characters long.' };
    }
    if (localAccounts.some((u) => u.email.toLowerCase() === normalizedEmail)) {
      return {
        ok: false,
        error: 'An account with this email already exists in the local database.'
      };
    }

    const passwordHash = await hashDemoPassword(input.password);
    const nextId =
      localAccounts.length > 0 ? Math.max(...localAccounts.map((u) => u.userId)) + 1 : 1;
    const now = Date.now();

    const newRecord: LocalDemoUserRecord = {
      userId: nextId,
      email: normalizedEmail,
      firstName: first,
      lastName: last,
      fullName: `${first} ${last}`,
      phoneNumber: phone,
      nationalIdNumber: null,
      passwordHash,
      roleCode: input.roleCode,
      accountStatus: input.accountStatus,
      failedLoginAttempts: 0,
      lockedUntilEpochMillis: null,
      createdAtEpochMillis: now
    };

    setLocalAccounts((prev) => [newRecord, ...prev]);

    const roleDef = MUNICIPAL_ROLES.find((r) => r.roleCode === input.roleCode);
    const isEmployee = input.roleCode !== 'CITIZEN' && input.roleCode !== 'CANDIDATE';
    if (isEmployee) {
      const nextProfileId =
        employeeProfiles.length > 0
          ? Math.max(...employeeProfiles.map((p) => p.employeeProfileId)) + 1
          : 1;
      const empStatus: EmployeeEmploymentStatus =
        input.accountStatus === 'ACTIVE' ? 'ACTIVE' : 'INACTIVE';
      const skills = (input.skillCategoryIds ?? []).map((catId, idx) => {
        const cat = MAINTENANCE_CATEGORIES_SEED.find((c) => c.categoryId === catId);
        return {
          employeeSkillId: now + idx,
          skillCode: cat?.categoryCode ?? `CAT_${catId}`,
          skillName: cat?.name ?? `Category ${catId}`,
          categoryId: catId,
          proficiencyLevel: 'STANDARD' as const
        };
      });
      setEmployeeProfiles((prev) => [
        ...prev,
        {
          employeeProfileId: nextProfileId,
          userId: nextId,
          employeeNumber: `EMP-${String(nextProfileId).padStart(4, '0')}`,
          departmentId: input.departmentId ?? DEPARTMENTS_SEED[0].departmentId,
          jobTitle: roleDef?.displayName ?? input.roleCode,
          employmentStatus: empStatus,
          isFieldAvailable: empStatus === 'ACTIVE',
          skills,
          createdAtEpochMillis: now,
          updatedAtEpochMillis: now
        }
      ]);
    }

    appendHistory(
      nextId,
      'DEMO_PROVISIONED',
      `Local demonstration account created with role ${input.roleCode} and status ${input.accountStatus}.`
    );

    return {
      ok: true,
      createdEmail: normalizedEmail,
      summary: `Demo account created for ${normalizedEmail} (${
        roleDef?.displayName || input.roleCode
      } · ${input.accountStatus}).`
    };
  };

  const handleVerifyResetAccount = (email: string): { ok: boolean; error?: string } => {
    const normalized = email.trim().toLowerCase();
    if (!EMAIL_REGEX.test(normalized)) {
      return { ok: false, error: 'Enter a valid email address.' };
    }
    const user = localAccounts.find((u) => u.email.toLowerCase() === normalized);
    if (!user) {
      return { ok: false, error: 'No local account was found for that email address.' };
    }
    if (user.accountStatus === 'SUSPENDED' || user.accountStatus === 'DEACTIVATED') {
      return {
        ok: false,
        error: `${user.accountStatus} accounts cannot reset passwords locally. Contact system administration.`
      };
    }
    return { ok: true };
  };

  const handleCompleteReset = async (
    email: string,
    newPassword: string
  ): Promise<{ ok: boolean; error?: string }> => {
    const normalized = email.trim().toLowerCase();
    const newHash = await hashDemoPassword(newPassword);
    setLocalAccounts((prev) =>
      prev.map((u) =>
        u.email.toLowerCase() === normalized
          ? {
              ...u,
              passwordHash: newHash,
              failedLoginAttempts: 0,
              lockedUntilEpochMillis: null,
              accountStatus: 'ACTIVE'
            }
          : u
      )
    );
    return { ok: true };
  };

  const handleSaveProfile = (input: {
    firstName: string;
    lastName: string;
    phoneNumber: string;
    nationalIdNumber: string;
  }): { ok: boolean; error?: string } => {
    if (!currentUser) return { ok: false, error: 'No active user session.' };
    const first = input.firstName.trim();
    const last = input.lastName.trim();
    const phone = input.phoneNumber.trim();
    const natId = input.nationalIdNumber.trim();

    if (first.length < 2) return { ok: false, error: 'First name must be at least 2 characters.' };
    if (last.length < 2) return { ok: false, error: 'Last name must be at least 2 characters.' };
    const digits = phone.replace(/\D/g, '');
    if (digits.length < 7 || digits.length > 15) {
      return { ok: false, error: 'Enter a valid phone number.' };
    }
    if (natId && !/^[A-Za-z0-9-]{6,20}$/.test(natId)) {
      return { ok: false, error: 'National ID must be 6–20 alphanumeric characters if provided.' };
    }

    const fullName = `${first} ${last}`;
    const isCitizen = currentUser.primaryRole.roleCode === 'CITIZEN';

    setLocalAccounts((prev) =>
      prev.map((u) =>
        u.userId === currentUser.userId
          ? {
              ...u,
              firstName: first,
              lastName: last,
              fullName,
              phoneNumber: phone,
              nationalIdNumber: isCitizen ? natId || null : u.nationalIdNumber
            }
          : u
      )
    );

    setCurrentUser((prev) =>
      prev
        ? {
            ...prev,
            firstName: first,
            lastName: last,
            fullName,
            phoneNumber: phone,
            nationalIdNumber: isCitizen ? natId || null : prev.nationalIdNumber
          }
        : null
    );

    appendHistory(
      currentUser.userId,
      'PROFILE_UPDATED',
      'Permitted profile details updated by account holder.'
    );

    return { ok: true };
  };

  const handleSubmitMaintenanceRequest = (
    payload: MaintenanceSubmitPayload
  ): { ok: boolean; error?: string; requestId?: number; requestReference?: string } => {
    if (!currentUser) {
      return { ok: false, error: 'Active citizen account could not be verified.' };
    }
    const category = MAINTENANCE_CATEGORIES_SEED.find((c) => c.categoryId === payload.categoryId);
    if (!category) return { ok: false, error: 'Selected maintenance category is unavailable.' };

    const now = Date.now();
    const year = new Date(now).getFullYear();
    const nextId =
      maintenanceRequests.length > 0
        ? Math.max(...maintenanceRequests.map((r) => r.requestId)) + 1
        : 1;
    const reference = `MSR-${year}-${String(nextId).padStart(5, '0')}`;

    const newRecord: MaintenanceRequestRecord = {
      requestId: nextId,
      requestReference: reference,
      citizenUserId: currentUser.userId,
      categoryId: payload.categoryId,
      title: payload.title,
      description: payload.description,
      currentStatus: 'SUBMITTED',
      currentPriority: null,
      assignedDepartmentName: null,
      assignedTechnicianPublicLabel: null,
      location: {
        locationDescription: payload.locationDescription,
        streetName: payload.streetName,
        suburbOrArea: payload.suburbOrArea,
        municipalWard: payload.municipalWard,
        additionalInstructions: payload.additionalInstructions,
        latitude: payload.latitude,
        longitude: payload.longitude,
        locationSource: payload.locationSource
      },
      attachments: payload.photos.map((p, idx) => ({
        attachmentId: now + idx,
        fileName: p.fileName,
        dataUrl: p.dataUrl,
        mimeType: p.mimeType,
        fileSizeBytes: p.fileSizeBytes,
        uploadedAtEpochMillis: now
      })),
      statusHistory: [
        {
          statusHistoryId: now,
          previousStatus: null,
          newStatus: 'SUBMITTED',
          changeReason: `Maintenance request submitted by citizen (${category.name}).`,
          isCitizenVisible: true,
          changedAtEpochMillis: now
        }
      ],
      comments: [],
      submittedAtEpochMillis: now,
      updatedAtEpochMillis: now,
      closedAtEpochMillis: null
    };

    setMaintenanceRequests((prev) => [newRecord, ...prev]);
    appendHistory(
      currentUser.userId,
      'MAINTENANCE_SUBMITTED',
      `Submitted maintenance request ${reference}: ${payload.title}`
    );
    return { ok: true, requestId: nextId, requestReference: reference };
  };

  const handleSaveMaintenanceEdit = (
    requestId: number,
    payload: MaintenanceSubmitPayload
  ): { ok: boolean; error?: string; message?: string } => {
    if (!currentUser) return { ok: false, error: 'Active citizen session required.' };
    const existing = maintenanceRequests.find(
      (r) => r.requestId === requestId && r.citizenUserId === currentUser.userId
    );
    if (!existing) {
      return { ok: false, error: 'Maintenance request not found for the active citizen account.' };
    }
    const meta = MAINTENANCE_STATUS_META[existing.currentStatus];
    if (!meta.isCitizenEditable) {
      return {
        ok: false,
        error: `Requests in ${meta.citizenLabel} status can no longer be edited directly.`
      };
    }

    const now = Date.now();
    const nextStatus =
      existing.currentStatus === 'INFORMATION_REQUIRED' ? 'UNDER_REVIEW' : existing.currentStatus;

    setMaintenanceRequests((prev) =>
      prev.map((r) =>
        r.requestId === requestId
          ? {
              ...r,
              categoryId: payload.categoryId,
              title: payload.title,
              description: payload.description,
              currentStatus: nextStatus,
              updatedAtEpochMillis: now,
              location: {
                locationDescription: payload.locationDescription,
                streetName: payload.streetName,
                suburbOrArea: payload.suburbOrArea,
                municipalWard: payload.municipalWard,
                additionalInstructions: payload.additionalInstructions,
                latitude: payload.latitude,
                longitude: payload.longitude,
                locationSource: payload.locationSource
              },
              attachments: payload.photos.map((p, idx) => ({
                attachmentId: p.existingAttachmentId ?? now + idx,
                fileName: p.fileName,
                dataUrl: p.dataUrl,
                mimeType: p.mimeType,
                fileSizeBytes: p.fileSizeBytes,
                uploadedAtEpochMillis: now
              })),
              statusHistory: [
                ...r.statusHistory,
                {
                  statusHistoryId: now,
                  previousStatus: existing.currentStatus,
                  newStatus: nextStatus,
                  changeReason:
                    existing.currentStatus === 'INFORMATION_REQUIRED'
                      ? 'Citizen updated request details in response to information request.'
                      : 'Citizen updated request details prior to assessment.',
                  isCitizenVisible: true,
                  changedAtEpochMillis: now
                }
              ]
            }
          : r
      )
    );

    return { ok: true, message: `Request ${existing.requestReference} updated successfully.` };
  };

  const handleCancelOrRequestCancellation = (
    requestId: number,
    reason: string
  ): { ok: boolean; error?: string; message?: string } => {
    if (!currentUser) return { ok: false, error: 'Active citizen session required.' };
    const cleanReason = reason.trim();
    if (cleanReason.length < 5) {
      return { ok: false, error: 'Please provide a brief cancellation reason (min 5 characters).' };
    }
    const existing = maintenanceRequests.find(
      (r) => r.requestId === requestId && r.citizenUserId === currentUser.userId
    );
    if (!existing) {
      return { ok: false, error: 'Maintenance request not found for the active citizen account.' };
    }
    const meta = MAINTENANCE_STATUS_META[existing.currentStatus];
    if (meta.isTerminal) {
      return {
        ok: false,
        error: `This request is already ${meta.citizenLabel.toLowerCase()} and cannot be cancelled.`
      };
    }

    const now = Date.now();
    if (meta.isDirectCancelEligible) {
      setMaintenanceRequests((prev) =>
        prev.map((r) =>
          r.requestId === requestId
            ? {
                ...r,
                currentStatus: 'CANCELLED',
                updatedAtEpochMillis: now,
                closedAtEpochMillis: now,
                statusHistory: [
                  ...r.statusHistory,
                  {
                    statusHistoryId: now,
                    previousStatus: existing.currentStatus,
                    newStatus: 'CANCELLED',
                    changeReason: `Cancelled by citizen: ${cleanReason}`,
                    isCitizenVisible: true,
                    changedAtEpochMillis: now
                  }
                ]
              }
            : r
        )
      );
      appendHistory(
        currentUser.userId,
        'MAINTENANCE_CANCELLED',
        `Cancelled maintenance request ${existing.requestReference}.`
      );
      return {
        ok: true,
        message: `Request ${existing.requestReference} has been cancelled and preserved in your history.`
      };
    }

    if (meta.isPostAssignmentCancellationRequestEligible) {
      setMaintenanceRequests((prev) =>
        prev.map((r) =>
          r.requestId === requestId
            ? {
                ...r,
                comments: [
                  ...r.comments,
                  {
                    commentId: now,
                    authorUserId: currentUser.userId,
                    isCitizenAuthor: true,
                    commentText: `Citizen cancellation request: ${cleanReason}`,
                    commentVisibility: 'CITIZEN_PUBLIC',
                    createdAtEpochMillis: now
                  }
                ],
                statusHistory: [
                  ...r.statusHistory,
                  {
                    statusHistoryId: now,
                    previousStatus: existing.currentStatus,
                    newStatus: existing.currentStatus,
                    changeReason: `Citizen submitted a cancellation request while work is ${meta.citizenLabel.toLowerCase()}: ${cleanReason}`,
                    isCitizenVisible: true,
                    changedAtEpochMillis: now
                  }
                ]
              }
            : r
        )
      );
      return {
        ok: true,
        message: `Because field work is already ${meta.citizenLabel.toLowerCase()}, your cancellation request has been logged for supervisor review.`
      };
    }

    return { ok: false, error: 'Cancellation is unavailable for this status.' };
  };

  const handleAddFollowUpComment = (
    requestId: number,
    commentText: string
  ): { ok: boolean; error?: string; message?: string } => {
    if (!currentUser) return { ok: false, error: 'Active citizen session required.' };
    const clean = commentText.trim();
    if (clean.length < 3) return { ok: false, error: 'Comment cannot be empty.' };
    const existing = maintenanceRequests.find(
      (r) => r.requestId === requestId && r.citizenUserId === currentUser.userId
    );
    if (!existing) return { ok: false, error: 'Maintenance request not found.' };

    const now = Date.now();
    setMaintenanceRequests((prev) =>
      prev.map((r) =>
        r.requestId === requestId
          ? {
              ...r,
              comments: [
                ...r.comments,
                {
                  commentId: now,
                  authorUserId: currentUser.userId,
                  isCitizenAuthor: true,
                  commentText: clean,
                  commentVisibility: 'CITIZEN_PUBLIC',
                  createdAtEpochMillis: now
                }
              ]
            }
          : r
      )
    );
    return { ok: true, message: `Follow-up note added to ${existing.requestReference}.` };
  };

  const technicianDirectory: TechnicianDirectoryEntry[] = localAccounts
    .filter((u) => u.roleCode === 'TECHNICIAN')
    .map((user) => {
      const profile = employeeProfiles.find((p) => p.userId === user.userId) ?? {
        employeeProfileId: user.userId,
        userId: user.userId,
        employeeNumber: `EMP-${String(user.userId).padStart(4, '0')}`,
        departmentId: DEPARTMENTS_SEED[0].departmentId,
        jobTitle: 'Technician',
        employmentStatus: (user.accountStatus === 'ACTIVE'
          ? 'ACTIVE'
          : 'INACTIVE') as EmployeeEmploymentStatus,
        isFieldAvailable: user.accountStatus === 'ACTIVE',
        skills: [],
        createdAtEpochMillis: user.createdAtEpochMillis,
        updatedAtEpochMillis: user.createdAtEpochMillis
      };
      const dept = DEPARTMENTS_SEED.find((d) => d.departmentId === profile.departmentId);
      const activeWorkloadCount = maintenanceRequests.filter(
        (r) =>
          !MAINTENANCE_STATUS_META[r.currentStatus].isTerminal &&
          r.assignedTechnicianUserId === user.userId
      ).length;
      const isEligibleForAssignment =
        user.accountStatus === 'ACTIVE' && profile.employmentStatus === 'ACTIVE';
      return {
        user,
        profile,
        departmentName: dept?.name ?? null,
        activeWorkloadCount,
        isEligibleForAssignment
      };
    });

  const requireOperationalRole = (allowed: UserRoleType[]): string | null => {
    if (!currentUser) return 'An active authenticated municipal employee session is required.';
    if (currentUser.accountStatus !== 'ACTIVE') {
      return 'Only active accounts may execute maintenance operations.';
    }
    if (!allowed.includes(currentUser.primaryRole.roleCode)) {
      return `Access denied: ${currentUser.primaryRole.displayName} does not hold permission for this operational action.`;
    }
    return null;
  };

  const pushOperationalNotification = (
    recipientUserId: number,
    maintenanceRequestId: number,
    title: string,
    message: string,
    notificationType: OperationalNotificationRecord['notificationType']
  ) => {
    const now = Date.now();
    setOperationalNotifications((prev) => [
      {
        notificationId: now + Math.floor(Math.random() * 1000),
        recipientUserId,
        maintenanceRequestId,
        title,
        message,
        notificationType,
        isRead: false,
        createdAtEpochMillis: now
      },
      ...prev
    ]);
  };

  const handleAdminReviewRequest = (input: {
    requestId: number;
    decision: ReviewDecision;
    citizenFacingExplanation: string;
    internalNotes: string;
    duplicateOfRequestId: number | null;
  }): WorkflowActionResponse => {
    const authErr = requireOperationalRole(['ADMINISTRATOR']);
    if (authErr || !currentUser) return { ok: false, error: authErr ?? 'Unauthorized.' };

    const req = maintenanceRequests.find((r) => r.requestId === input.requestId);
    if (!req) return { ok: false, error: 'Maintenance request not found.' };
    if (MAINTENANCE_STATUS_META[req.currentStatus].isTerminal) {
      return { ok: false, error: 'Terminal requests cannot undergo intake review.' };
    }

    const cleanExplanation = input.citizenFacingExplanation.trim();
    const cleanInternal = input.internalNotes.trim();

    if (
      (input.decision === 'REJECT' || input.decision === 'REQUEST_INFO') &&
      cleanExplanation.length < 5
    ) {
      return {
        ok: false,
        error: 'A citizen-facing explanation (min 5 characters) is required for this decision.'
      };
    }

    let duplicateTarget: MaintenanceRequestRecord | undefined;
    if (input.decision === 'MARK_DUPLICATE') {
      if (!input.duplicateOfRequestId || input.duplicateOfRequestId === req.requestId) {
        return {
          ok: false,
          error: 'Select a distinct original maintenance request to link as duplicate.'
        };
      }
      duplicateTarget = maintenanceRequests.find(
        (r) => r.requestId === input.duplicateOfRequestId
      );
      if (!duplicateTarget) {
        return { ok: false, error: 'Original request for duplicate linking was not found.' };
      }
    }

    const now = Date.now();
    const nextStatus =
      input.decision === 'APPROVE'
        ? 'APPROVED'
        : input.decision === 'REJECT'
        ? 'REJECTED'
        : input.decision === 'REQUEST_INFO'
        ? 'INFORMATION_REQUIRED'
        : 'CLOSED';

    const citizenNote =
      input.decision === 'MARK_DUPLICATE' && duplicateTarget
        ? `Linked as duplicate of ${duplicateTarget.requestReference}. ${cleanExplanation}`.trim()
        : cleanExplanation || `Administrative review recorded: ${REVIEW_DECISION_LABELS[input.decision]}.`;

    setMaintenanceRequests((prev) =>
      prev.map((item) => {
        if (item.requestId !== req.requestId) return item;
        return {
          ...item,
          currentStatus: nextStatus,
          duplicateOfRequestId: duplicateTarget?.requestId ?? item.duplicateOfRequestId ?? null,
          updatedAtEpochMillis: now,
          closedAtEpochMillis: nextStatus === 'REJECTED' || nextStatus === 'CLOSED' ? now : item.closedAtEpochMillis,
          reviews: [
            ...(item.reviews ?? []),
            {
              reviewId: now,
              maintenanceRequestId: req.requestId,
              reviewedByUserId: currentUser.userId,
              reviewedByName: currentUser.fullName,
              decision: input.decision,
              citizenFacingExplanation: cleanExplanation || null,
              internalNotes: cleanInternal || null,
              duplicateOfRequestId: duplicateTarget?.requestId ?? null,
              reviewedAtEpochMillis: now
            }
          ],
          statusHistory: [
            ...item.statusHistory,
            {
              statusHistoryId: now,
              previousStatus: item.currentStatus,
              newStatus: nextStatus,
              changeReason: citizenNote,
              isCitizenVisible: true,
              changedAtEpochMillis: now
            }
          ],
          comments: cleanExplanation
            ? [
                ...item.comments,
                {
                  commentId: now,
                  authorUserId: currentUser.userId,
                  isCitizenAuthor: false,
                  commentText: cleanExplanation,
                  commentVisibility: 'CITIZEN_PUBLIC',
                  createdAtEpochMillis: now
                }
              ]
            : item.comments
        };
      })
    );

    return {
      ok: true,
      message: `${REVIEW_DECISION_LABELS[input.decision]} saved for ${req.requestReference}.`
    };
  };

  const handleAssignPriority = (input: {
    requestId: number;
    newPriority: MaintenancePriority;
    reason: string;
    slaHours: number | null;
  }): WorkflowActionResponse => {
    const authErr = requireOperationalRole(['ADMINISTRATOR']);
    if (authErr || !currentUser) return { ok: false, error: authErr ?? 'Unauthorized.' };

    const cleanReason = input.reason.trim();
    if (cleanReason.length < 3) {
      return { ok: false, error: 'Provide a priority rationale (min 3 characters).' };
    }
    const req = maintenanceRequests.find((r) => r.requestId === input.requestId);
    if (!req) return { ok: false, error: 'Request not found.' };
    if (MAINTENANCE_STATUS_META[req.currentStatus].isTerminal) {
      return { ok: false, error: 'Cannot modify priority of a closed request.' };
    }

    const now = Date.now();
    const slaDeadlineEpochMillis =
      input.slaHours !== null ? now + input.slaHours * 3600 * 1000 : req.slaDeadlineEpochMillis ?? null;

    setMaintenanceRequests((prev) =>
      prev.map((item) =>
        item.requestId === req.requestId
          ? {
              ...item,
              currentPriority: input.newPriority,
              slaDeadlineEpochMillis,
              updatedAtEpochMillis: now,
              priorityHistory: [
                ...(item.priorityHistory ?? []),
                {
                  priorityHistoryId: now,
                  previousPriority: item.currentPriority,
                  newPriority: input.newPriority,
                  changedByUserId: currentUser.userId,
                  changedByName: currentUser.fullName,
                  changeReason: cleanReason,
                  changedAtEpochMillis: now
                }
              ]
            }
          : item
      )
    );

    return { ok: true, message: `Priority updated to ${input.newPriority} for ${req.requestReference}.` };
  };

  const handleAssignDepartment = (input: {
    requestId: number;
    departmentId: number;
    reason: string;
  }): WorkflowActionResponse => {
    const authErr = requireOperationalRole(['ADMINISTRATOR']);
    if (authErr || !currentUser) return { ok: false, error: authErr ?? 'Unauthorized.' };

    const dept = DEPARTMENTS_SEED.find((d) => d.departmentId === input.departmentId);
    if (!dept) return { ok: false, error: 'Selected department was not found.' };
    const req = maintenanceRequests.find((r) => r.requestId === input.requestId);
    if (!req) return { ok: false, error: 'Request not found.' };
    if (MAINTENANCE_STATUS_META[req.currentStatus].isTerminal) {
      return { ok: false, error: 'Cannot assign department to a terminal request.' };
    }

    const now = Date.now();
    const nextStatus = req.currentStatus === 'SUBMITTED' ? 'UNDER_REVIEW' : req.currentStatus;
    setMaintenanceRequests((prev) =>
      prev.map((item) =>
        item.requestId === req.requestId
          ? {
              ...item,
              assignedDepartmentId: dept.departmentId,
              assignedDepartmentName: dept.name,
              currentStatus: nextStatus,
              updatedAtEpochMillis: now,
              statusHistory: [
                ...item.statusHistory,
                {
                  statusHistoryId: now,
                  previousStatus: item.currentStatus,
                  newStatus: nextStatus,
                  changeReason: `Routed to ${dept.name}${input.reason.trim() ? `: ${input.reason.trim()}` : '.'}`,
                  isCitizenVisible: true,
                  changedAtEpochMillis: now
                }
              ]
            }
          : item
      )
    );
    return { ok: true, message: `Assigned to ${dept.name}.` };
  };

  const handleAssignTechnician = (input: {
    requestId: number;
    technicianUserId: number;
    notes: string;
  }): WorkflowActionResponse => {
    const authErr = requireOperationalRole(['ADMINISTRATOR', 'SUPERVISOR']);
    if (authErr || !currentUser) return { ok: false, error: authErr ?? 'Unauthorized.' };

    const tech = technicianDirectory.find((t) => t.user.userId === input.technicianUserId);
    if (!tech) return { ok: false, error: 'Selected technician was not found.' };
    if (!tech.isEligibleForAssignment) {
      return {
        ok: false,
        error: `${tech.user.fullName} is ${tech.profile.employmentStatus} / ${tech.user.accountStatus} and cannot be assigned.`
      };
    }

    const req = maintenanceRequests.find((r) => r.requestId === input.requestId);
    if (!req) return { ok: false, error: 'Request not found.' };
    if (MAINTENANCE_STATUS_META[req.currentStatus].isTerminal) {
      return { ok: false, error: 'Cannot assign a technician to a closed request.' };
    }

    const now = Date.now();
    const deptId = req.assignedDepartmentId ?? tech.profile.departmentId ?? null;
    const deptName =
      DEPARTMENTS_SEED.find((d) => d.departmentId === deptId)?.name ??
      req.assignedDepartmentName;

    setMaintenanceRequests((prev) =>
      prev.map((item) => {
        if (item.requestId !== req.requestId) return item;
        const closedPrevAssignments = (item.assignments ?? []).map((a) =>
          a.isActiveAssignment
            ? { ...a, isActiveAssignment: false, assignmentStatus: 'REASSIGNED', endedAtEpochMillis: now }
            : a
        );
        return {
          ...item,
          currentStatus: 'ASSIGNED',
          assignedDepartmentId: deptId,
          assignedDepartmentName: deptName,
          assignedTechnicianUserId: tech.user.userId,
          assignedTechnicianPublicLabel: `${tech.user.fullName} (${tech.profile.employeeNumber})`,
          updatedAtEpochMillis: now,
          assignments: [
            ...closedPrevAssignments,
            {
              assignmentId: now,
              maintenanceRequestId: req.requestId,
              departmentId: deptId,
              departmentName: deptName,
              technicianUserId: tech.user.userId,
              technicianName: tech.user.fullName,
              technicianEmployeeNumber: tech.profile.employeeNumber,
              assignedByUserId: currentUser.userId,
              assignedByName: currentUser.fullName,
              assignmentStatus: 'ASSIGNED',
              assignmentNotes: input.notes.trim() || null,
              isActiveAssignment: true,
              assignedAtEpochMillis: now,
              acknowledgedAtEpochMillis: null,
              startedAtEpochMillis: null,
              completedSubmittedAtEpochMillis: null,
              endedAtEpochMillis: null
            }
          ],
          statusHistory: [
            ...item.statusHistory,
            {
              statusHistoryId: now,
              previousStatus: item.currentStatus,
              newStatus: 'ASSIGNED',
              changeReason: `Work order dispatched to municipal technician (${tech.profile.employeeNumber}).`,
              isCitizenVisible: true,
              changedAtEpochMillis: now
            }
          ]
        };
      })
    );

    pushOperationalNotification(
      tech.user.userId,
      req.requestId,
      `New Job Assigned: ${req.requestReference}`,
      `${req.title} (${req.location.streetName}, ${req.location.suburbOrArea}) has been assigned to you.`,
      'ASSIGNMENT'
    );

    return { ok: true, message: `Dispatched ${req.requestReference} to ${tech.user.fullName}.` };
  };

  const handleUpdateTechnicianProfile = (input: {
    technicianUserId: number;
    departmentId: number | null;
    employmentStatus: EmployeeEmploymentStatus;
    isFieldAvailable: boolean;
  }): WorkflowActionResponse => {
    const authErr = requireOperationalRole(['ADMINISTRATOR', 'SUPERVISOR']);
    if (authErr) return { ok: false, error: authErr };
    const now = Date.now();
    setEmployeeProfiles((prev) =>
      prev.map((p) =>
        p.userId === input.technicianUserId
          ? {
              ...p,
              departmentId: input.departmentId,
              employmentStatus: input.employmentStatus,
              isFieldAvailable: input.isFieldAvailable,
              updatedAtEpochMillis: now
            }
          : p
      )
    );
    return { ok: true, message: 'Technician profile updated.' };
  };

  const handleAddTechnicianSkill = (input: {
    technicianUserId: number;
    categoryId: number;
    skillName: string;
  }): WorkflowActionResponse => {
    const authErr = requireOperationalRole(['ADMINISTRATOR', 'SUPERVISOR']);
    if (authErr) return { ok: false, error: authErr };
    const now = Date.now();
    const cat = MAINTENANCE_CATEGORIES_SEED.find((c) => c.categoryId === input.categoryId);
    setEmployeeProfiles((prev) =>
      prev.map((p) => {
        if (p.userId !== input.technicianUserId) return p;
        if (p.skills.some((s) => s.categoryId === input.categoryId)) return p;
        return {
          ...p,
          updatedAtEpochMillis: now,
          skills: [
            ...p.skills,
            {
              employeeSkillId: now,
              skillCode: cat?.categoryCode ?? `CAT_${input.categoryId}`,
              skillName: input.skillName,
              categoryId: input.categoryId,
              proficiencyLevel: 'STANDARD'
            }
          ]
        };
      })
    );
    return { ok: true, message: `Added skill "${input.skillName}".` };
  };

  const handleResolveReassignment = (input: {
    requestId: number;
    reassignmentRequestId: number;
    approve: boolean;
    replacementTechnicianUserId: number | null;
    reviewNotes: string;
  }): WorkflowActionResponse => {
    const authErr = requireOperationalRole(['ADMINISTRATOR', 'SUPERVISOR']);
    if (authErr || !currentUser) return { ok: false, error: authErr ?? 'Unauthorized.' };

    if (input.approve && !input.replacementTechnicianUserId) {
      return { ok: false, error: 'Select an eligible replacement technician to approve reassignment.' };
    }

    const req = maintenanceRequests.find((r) => r.requestId === input.requestId);
    if (!req) return { ok: false, error: 'Request not found.' };

    let replacement: TechnicianDirectoryEntry | undefined;
    if (input.approve && input.replacementTechnicianUserId) {
      replacement = technicianDirectory.find(
        (t) => t.user.userId === input.replacementTechnicianUserId
      );
      if (!replacement || !replacement.isEligibleForAssignment) {
        return { ok: false, error: 'Replacement technician is not active/eligible.' };
      }
    }

    const now = Date.now();
    setMaintenanceRequests((prev) =>
      prev.map((item) => {
        if (item.requestId !== req.requestId) return item;
        const updatedReassigns = (item.reassignmentRequests ?? []).map((rr) =>
          rr.reassignmentRequestId === input.reassignmentRequestId
            ? {
                ...rr,
                requestStatus: (input.approve ? 'APPROVED' : 'DECLINED') as 'APPROVED' | 'DECLINED',
                reviewedByUserId: currentUser.userId,
                reviewedByName: currentUser.fullName,
                reviewNotes: input.reviewNotes.trim() || null,
                reviewedAtEpochMillis: now
              }
            : rr
        );

        if (!input.approve || !replacement) {
          return { ...item, reassignmentRequests: updatedReassigns, updatedAtEpochMillis: now };
        }

        const closedPrev = (item.assignments ?? []).map((a) =>
          a.isActiveAssignment
            ? { ...a, isActiveAssignment: false, assignmentStatus: 'REASSIGNED', endedAtEpochMillis: now }
            : a
        );

        return {
          ...item,
          currentStatus: 'ASSIGNED',
          assignedTechnicianUserId: replacement.user.userId,
          assignedTechnicianPublicLabel: `${replacement.user.fullName} (${replacement.profile.employeeNumber})`,
          updatedAtEpochMillis: now,
          reassignmentRequests: updatedReassigns,
          assignments: [
            ...closedPrev,
            {
              assignmentId: now,
              maintenanceRequestId: req.requestId,
              departmentId: item.assignedDepartmentId ?? replacement.profile.departmentId ?? null,
              departmentName: item.assignedDepartmentName ?? replacement.departmentName,
              technicianUserId: replacement.user.userId,
              technicianName: replacement.user.fullName,
              technicianEmployeeNumber: replacement.profile.employeeNumber,
              assignedByUserId: currentUser.userId,
              assignedByName: currentUser.fullName,
              assignmentStatus: 'ASSIGNED',
              assignmentNotes: `Reassigned via supervisor approval: ${input.reviewNotes.trim()}`.trim(),
              isActiveAssignment: true,
              assignedAtEpochMillis: now,
              acknowledgedAtEpochMillis: null,
              startedAtEpochMillis: null,
              completedSubmittedAtEpochMillis: null,
              endedAtEpochMillis: null
            }
          ],
          statusHistory: [
            ...item.statusHistory,
            {
              statusHistoryId: now,
              previousStatus: item.currentStatus,
              newStatus: 'ASSIGNED',
              changeReason: `Work order reassigned to ${replacement.profile.employeeNumber}.`,
              isCitizenVisible: true,
              changedAtEpochMillis: now
            }
          ]
        };
      })
    );

    if (input.approve && replacement) {
      pushOperationalNotification(
        replacement.user.userId,
        req.requestId,
        `Reassigned Job: ${req.requestReference}`,
        `You have been assigned ${req.title} following reassignment approval.`,
        'ASSIGNMENT'
      );
    }

    return {
      ok: true,
      message: input.approve
        ? `Reassigned ${req.requestReference} to ${replacement?.user.fullName}.`
        : 'Reassignment request declined.'
    };
  };

  const getActiveTechnicianJob = (requestId: number): { req?: MaintenanceRequestRecord; error?: string } => {
    const authErr = requireOperationalRole(['TECHNICIAN']);
    if (authErr || !currentUser) return { error: authErr ?? 'Unauthorized.' };
    const req = maintenanceRequests.find((r) => r.requestId === requestId);
    if (!req) return { error: 'Maintenance request not found.' };
    if (req.assignedTechnicianUserId !== currentUser.userId) {
      return { error: 'You are not the assigned technician for this work order.' };
    }
    if (MAINTENANCE_STATUS_META[req.currentStatus].isTerminal) {
      return { error: 'Completed or closed jobs cannot be modified.' };
    }
    return { req };
  };

  const handleAcknowledgeJob = (requestId: number, notes: string): WorkflowActionResponse => {
    const { req, error } = getActiveTechnicianJob(requestId);
    if (error || !req || !currentUser) return { ok: false, error: error ?? 'Unauthorized.' };
    if (req.currentStatus !== 'ASSIGNED') {
      return { ok: false, error: 'Only newly assigned jobs can be acknowledged.' };
    }
    const now = Date.now();
    setMaintenanceRequests((prev) =>
      prev.map((item) =>
        item.requestId === req.requestId
          ? {
              ...item,
              currentStatus: 'ACKNOWLEDGED',
              updatedAtEpochMillis: now,
              assignments: (item.assignments ?? []).map((a) =>
                a.isActiveAssignment
                  ? { ...a, assignmentStatus: 'ACKNOWLEDGED', acknowledgedAtEpochMillis: now }
                  : a
              ),
              statusHistory: [
                ...item.statusHistory,
                {
                  statusHistoryId: now,
                  previousStatus: item.currentStatus,
                  newStatus: 'ACKNOWLEDGED',
                  changeReason: `Job acknowledged by assigned technician.${notes.trim() ? ` ${notes.trim()}` : ''}`,
                  isCitizenVisible: true,
                  changedAtEpochMillis: now
                }
              ]
            }
          : item
      )
    );
    return { ok: true, message: `${req.requestReference} acknowledged.` };
  };

  const handleStartOrResumeJob = (requestId: number): WorkflowActionResponse => {
    const { req, error } = getActiveTechnicianJob(requestId);
    if (error || !req) return { ok: false, error: error ?? 'Unauthorized.' };
    const now = Date.now();
    setMaintenanceRequests((prev) =>
      prev.map((item) =>
        item.requestId === req.requestId
          ? {
              ...item,
              currentStatus: 'IN_PROGRESS',
              updatedAtEpochMillis: now,
              assignments: (item.assignments ?? []).map((a) =>
                a.isActiveAssignment
                  ? {
                      ...a,
                      assignmentStatus: 'IN_PROGRESS',
                      startedAtEpochMillis: a.startedAtEpochMillis ?? now
                    }
                  : a
              ),
              statusHistory: [
                ...item.statusHistory,
                {
                  statusHistoryId: now,
                  previousStatus: item.currentStatus,
                  newStatus: 'IN_PROGRESS',
                  changeReason: 'Field maintenance repair work started / resumed.',
                  isCitizenVisible: true,
                  changedAtEpochMillis: now
                }
              ]
            }
          : item
      )
    );
    return { ok: true, message: `${req.requestReference} is now In Progress.` };
  };

  const handleLogProgress = (input: {
    requestId: number;
    progressDescription: string;
    percentageCompleted: number;
    isCitizenVisible: boolean;
  }): WorkflowActionResponse => {
    const { req, error } = getActiveTechnicianJob(input.requestId);
    if (error || !req || !currentUser) return { ok: false, error: error ?? 'Unauthorized.' };
    const desc = input.progressDescription.trim();
    if (desc.length < 5) {
      return { ok: false, error: 'Enter a progress description (min 5 characters).' };
    }
    const now = Date.now();
    const activeAssignId = req.assignments?.find((a) => a.isActiveAssignment)?.assignmentId ?? now;
    setMaintenanceRequests((prev) =>
      prev.map((item) =>
        item.requestId === req.requestId
          ? {
              ...item,
              updatedAtEpochMillis: now,
              updates: [
                ...(item.updates ?? []),
                {
                  updateId: now,
                  assignmentId: activeAssignId,
                  updatedByUserId: currentUser.userId,
                  updatedByName: currentUser.fullName,
                  progressDescription: desc,
                  workStatus: item.currentStatus,
                  percentageCompleted: input.percentageCompleted,
                  isCitizenVisible: input.isCitizenVisible,
                  createdAtEpochMillis: now
                }
              ],
              statusHistory: input.isCitizenVisible
                ? [
                    ...item.statusHistory,
                    {
                      statusHistoryId: now,
                      previousStatus: item.currentStatus,
                      newStatus: item.currentStatus,
                      changeReason: `Field progress (${input.percentageCompleted}%): ${desc}`,
                      isCitizenVisible: true,
                      changedAtEpochMillis: now
                    }
                  ]
                : item.statusHistory
            }
          : item
      )
    );
    return { ok: true, message: 'Progress update logged.' };
  };

  const handlePlaceOnHold = (input: {
    requestId: number;
    holdReason: HoldReason;
    explanation: string;
  }): WorkflowActionResponse => {
    const { req, error } = getActiveTechnicianJob(input.requestId);
    if (error || !req || !currentUser) return { ok: false, error: error ?? 'Unauthorized.' };
    const clean = input.explanation.trim();
    if (clean.length < 5) {
      return { ok: false, error: 'Provide an explanation for placing this job on hold.' };
    }
    const now = Date.now();
    const activeAssignId = req.assignments?.find((a) => a.isActiveAssignment)?.assignmentId ?? now;
    const reasonLabel = HOLD_REASON_LABELS[input.holdReason];
    setMaintenanceRequests((prev) =>
      prev.map((item) =>
        item.requestId === req.requestId
          ? {
              ...item,
              currentStatus: 'ON_HOLD',
              updatedAtEpochMillis: now,
              workNotes: [
                ...(item.workNotes ?? []),
                {
                  workNoteId: now,
                  assignmentId: activeAssignId,
                  authorUserId: currentUser.userId,
                  authorName: currentUser.fullName,
                  noteCategory: 'HOLD_REASON',
                  noteText: `${reasonLabel}: ${clean}`,
                  createdAtEpochMillis: now
                }
              ],
              statusHistory: [
                ...item.statusHistory,
                {
                  statusHistoryId: now,
                  previousStatus: item.currentStatus,
                  newStatus: 'ON_HOLD',
                  changeReason: `Work paused (${reasonLabel}).`,
                  isCitizenVisible: true,
                  changedAtEpochMillis: now
                }
              ]
            }
          : item
      )
    );
    return { ok: true, message: `${req.requestReference} placed On Hold.` };
  };

  const handleRequestReassignment = (input: {
    requestId: number;
    reasonCategory: ReassignmentReason;
    explanation: string;
  }): WorkflowActionResponse => {
    const { req, error } = getActiveTechnicianJob(input.requestId);
    if (error || !req || !currentUser) return { ok: false, error: error ?? 'Unauthorized.' };
    const clean = input.explanation.trim();
    if (clean.length < 5) {
      return { ok: false, error: 'Provide a reason for reassignment (min 5 characters).' };
    }
    const now = Date.now();
    const activeAssignId = req.assignments?.find((a) => a.isActiveAssignment)?.assignmentId ?? now;
    setMaintenanceRequests((prev) =>
      prev.map((item) =>
        item.requestId === req.requestId
          ? {
              ...item,
              updatedAtEpochMillis: now,
              reassignmentRequests: [
                ...(item.reassignmentRequests ?? []),
                {
                  reassignmentRequestId: now,
                  assignmentId: activeAssignId,
                  requestedByUserId: currentUser.userId,
                  requestedByName: currentUser.fullName,
                  reasonCategory: input.reasonCategory,
                  explanation: clean,
                  requestStatus: 'PENDING',
                  reviewedByUserId: null,
                  reviewedByName: null,
                  reviewNotes: null,
                  requestedAtEpochMillis: now,
                  reviewedAtEpochMillis: null
                }
              ]
            }
          : item
      )
    );
    return {
      ok: true,
      message: `Reassignment request submitted (${REASSIGNMENT_REASON_LABELS[input.reasonCategory]}). Job stays assigned to you until reviewed.`
    };
  };

  const handleAddWorkNote = (input: {
    requestId: number;
    category: WorkNoteCategory;
    noteText: string;
  }): WorkflowActionResponse => {
    const { req, error } = getActiveTechnicianJob(input.requestId);
    if (error || !req || !currentUser) return { ok: false, error: error ?? 'Unauthorized.' };
    const clean = input.noteText.trim();
    if (clean.length < 3) {
      return { ok: false, error: 'Work note cannot be empty.' };
    }
    const now = Date.now();
    const activeAssignId = req.assignments?.find((a) => a.isActiveAssignment)?.assignmentId ?? now;
    setMaintenanceRequests((prev) =>
      prev.map((item) =>
        item.requestId === req.requestId
          ? {
              ...item,
              updatedAtEpochMillis: now,
              workNotes: [
                ...(item.workNotes ?? []),
                {
                  workNoteId: now,
                  assignmentId: activeAssignId,
                  authorUserId: currentUser.userId,
                  authorName: currentUser.fullName,
                  noteCategory: input.category,
                  noteText: clean,
                  createdAtEpochMillis: now
                }
              ]
            }
          : item
      )
    );
    return { ok: true, message: 'Internal work note recorded.' };
  };

  const handleRecordMaterial = (input: {
    requestId: number;
    materialDescription: string;
    quantity: number;
    unitOfMeasurement: string;
    inventoryItemCode: string;
    notes: string;
  }): WorkflowActionResponse => {
    const { req, error } = getActiveTechnicianJob(input.requestId);
    if (error || !req || !currentUser) return { ok: false, error: error ?? 'Unauthorized.' };
    if (input.materialDescription.trim().length < 2) {
      return { ok: false, error: 'Material description is required.' };
    }
    if (input.quantity <= 0) {
      return { ok: false, error: 'Quantity must be greater than zero.' };
    }
    if (input.unitOfMeasurement.trim().length < 1) {
      return { ok: false, error: 'Unit of measurement is required.' };
    }
    const now = Date.now();
    const activeAssignId = req.assignments?.find((a) => a.isActiveAssignment)?.assignmentId ?? now;
    setMaintenanceRequests((prev) =>
      prev.map((item) =>
        item.requestId === req.requestId
          ? {
              ...item,
              updatedAtEpochMillis: now,
              materials: [
                ...(item.materials ?? []),
                {
                  materialUsageId: now,
                  assignmentId: activeAssignId,
                  recordedByUserId: currentUser.userId,
                  recordedByName: currentUser.fullName,
                  materialDescription: input.materialDescription.trim(),
                  quantity: input.quantity,
                  unitOfMeasurement: input.unitOfMeasurement.trim(),
                  inventoryItemCode: input.inventoryItemCode.trim() || null,
                  notes: input.notes.trim() || null,
                  recordedAtEpochMillis: now
                }
              ]
            }
          : item
      )
    );
    return { ok: true, message: 'Material usage recorded.' };
  };

  const handleUploadEvidence = (input: {
    requestId: number;
    evidenceType: EvidenceType;
    drafts: StagedEvidenceDraft[];
    isCitizenExposed: boolean;
  }): WorkflowActionResponse => {
    const { req, error } = getActiveTechnicianJob(input.requestId);
    if (error || !req || !currentUser) return { ok: false, error: error ?? 'Unauthorized.' };
    const now = Date.now();
    const activeAssignId = req.assignments?.find((a) => a.isActiveAssignment)?.assignmentId ?? now;
    setMaintenanceRequests((prev) =>
      prev.map((item) =>
        item.requestId === req.requestId
          ? {
              ...item,
              updatedAtEpochMillis: now,
              evidence: [
                ...(item.evidence ?? []),
                ...input.drafts.map((d, idx) => ({
                  evidenceId: now + idx,
                  assignmentId: activeAssignId,
                  uploadedByUserId: currentUser.userId,
                  uploadedByName: currentUser.fullName,
                  evidenceType: input.evidenceType,
                  fileName: d.fileName,
                  dataUrl: d.dataUrl,
                  mimeType: d.mimeType,
                  fileSizeBytes: d.fileSizeBytes,
                  isCitizenExposed: input.isCitizenExposed,
                  uploadedAtEpochMillis: now
                }))
              ]
            }
          : item
      )
    );
    return {
      ok: true,
      message: `Uploaded ${input.drafts.length} ${input.evidenceType.toLowerCase()} photo(s).`
    };
  };

  const handleSubmitCompletion = (input: {
    requestId: number;
    workCompletedDescription: string;
    outstandingIssues: string;
    technicianComments: string;
    checklistAnswers: Array<{ checklistItemId: number; isChecked: boolean; remarks: string }>;
    afterWorkPhotos: StagedEvidenceDraft[];
  }): WorkflowActionResponse => {
    const { req, error } = getActiveTechnicianJob(input.requestId);
    if (error || !req || !currentUser) return { ok: false, error: error ?? 'Unauthorized.' };

    const cleanSummary = input.workCompletedDescription.trim();
    if (cleanSummary.length < 10) {
      return {
        ok: false,
        error: 'Provide a completion work summary of at least 10 characters.'
      };
    }

    const uncheckedMandatory = COMPLETION_CHECKLIST_SEED.filter((item) => {
      if (!item.isMandatory) return false;
      const ans = input.checklistAnswers.find((a) => a.checklistItemId === item.checklistItemId);
      return !ans?.isChecked;
    });
    if (uncheckedMandatory.length > 0) {
      return {
        ok: false,
        error: `All mandatory completion checklist items must be checked (${uncheckedMandatory[0].title}).`
      };
    }

    const existingAfterCount = (req.evidence ?? []).filter(
      (e) => e.evidenceType === 'AFTER_WORK'
    ).length;
    if (existingAfterCount + input.afterWorkPhotos.length === 0) {
      return {
        ok: false,
        error: 'At least one After-Work photograph is required before completion submission.'
      };
    }

    const now = Date.now();
    const activeAssignId = req.assignments?.find((a) => a.isActiveAssignment)?.assignmentId ?? now;
    const nextRound =
      (req.verifications && req.verifications.length > 0
        ? Math.max(...req.verifications.map((v) => v.submissionRound))
        : 0) + 1;

    setMaintenanceRequests((prev) =>
      prev.map((item) =>
        item.requestId === req.requestId
          ? {
              ...item,
              currentStatus: 'COMPLETION_SUBMITTED',
              updatedAtEpochMillis: now,
              assignments: (item.assignments ?? []).map((a) =>
                a.isActiveAssignment
                  ? {
                      ...a,
                      assignmentStatus: 'COMPLETION_SUBMITTED',
                      completedSubmittedAtEpochMillis: now
                    }
                  : a
              ),
              evidence: [
                ...(item.evidence ?? []),
                ...input.afterWorkPhotos.map((d, idx) => ({
                  evidenceId: now + idx,
                  assignmentId: activeAssignId,
                  uploadedByUserId: currentUser.userId,
                  uploadedByName: currentUser.fullName,
                  evidenceType: 'AFTER_WORK' as EvidenceType,
                  fileName: d.fileName,
                  dataUrl: d.dataUrl,
                  mimeType: d.mimeType,
                  fileSizeBytes: d.fileSizeBytes,
                  isCitizenExposed: false,
                  uploadedAtEpochMillis: now
                }))
              ],
              checklistResponses: [
                ...(item.checklistResponses ?? []),
                ...input.checklistAnswers.map((ans, idx) => {
                  const clItem = COMPLETION_CHECKLIST_SEED.find(
                    (c) => c.checklistItemId === ans.checklistItemId
                  );
                  return {
                    responseId: now + idx,
                    assignmentId: activeAssignId,
                    checklistItemId: ans.checklistItemId,
                    checklistTitle: clItem?.title ?? `Checklist #${ans.checklistItemId}`,
                    submissionRound: nextRound,
                    isChecked: ans.isChecked,
                    remarks: ans.remarks.trim() || null,
                    respondedByUserId: currentUser.userId,
                    respondedAtEpochMillis: now
                  };
                })
              ],
              verifications: [
                ...(item.verifications ?? []),
                {
                  verificationId: now,
                  assignmentId: activeAssignId,
                  submittedByUserId: currentUser.userId,
                  submittedByName: currentUser.fullName,
                  workCompletedDescription: cleanSummary,
                  workCompletionDateEpochMillis: now,
                  outstandingIssues: input.outstandingIssues.trim() || null,
                  technicianComments: input.technicianComments.trim() || null,
                  submittedAtEpochMillis: now,
                  submissionRound: nextRound,
                  verificationStatus: 'PENDING',
                  verifiedByUserId: null,
                  verifiedByName: null,
                  verificationComments: null,
                  verifiedAtEpochMillis: null
                }
              ],
              statusHistory: [
                ...item.statusHistory,
                {
                  statusHistoryId: now,
                  previousStatus: item.currentStatus,
                  newStatus: 'COMPLETION_SUBMITTED',
                  changeReason: `Field repair completion submitted (Round #${nextRound}); awaiting supervisor verification.`,
                  isCitizenVisible: true,
                  changedAtEpochMillis: now
                }
              ]
            }
          : item
      )
    );

    return {
      ok: true,
      message: `Completion Round #${nextRound} submitted for independent supervisor verification.`
    };
  };

  const handleSupervisorVerify = (input: {
    requestId: number;
    decision: VerificationDecision;
    comments: string;
  }): WorkflowActionResponse => {
    const authErr = requireOperationalRole(['SUPERVISOR']);
    if (authErr || !currentUser) return { ok: false, error: authErr ?? 'Unauthorized.' };

    const req = maintenanceRequests.find((r) => r.requestId === input.requestId);
    if (!req) return { ok: false, error: 'Maintenance request not found.' };
    if (
      req.currentStatus !== 'COMPLETION_SUBMITTED' &&
      req.currentStatus !== 'VERIFICATION_REQUIRED'
    ) {
      return { ok: false, error: 'Request is not awaiting completion verification.' };
    }

    const verifications = req.verifications ?? [];
    const latestVer = verifications.length > 0 ? verifications[verifications.length - 1] : null;
    if (
      req.assignedTechnicianUserId === currentUser.userId ||
      latestVer?.submittedByUserId === currentUser.userId
    ) {
      return {
        ok: false,
        error:
          'Separation-of-duties violation: A supervisor cannot verify work they executed or submitted.'
      };
    }

    const cleanComments = input.comments.trim();
    if (input.decision === 'RETURN_FOR_REWORK' && cleanComments.length < 5) {
      return {
        ok: false,
        error: 'Provide supervisor rework instructions (min 5 characters) when returning work.'
      };
    }

    const now = Date.now();
    const isApprove = input.decision === 'APPROVE_COMPLETION';
    const nextStatus = isApprove ? 'COMPLETED' : 'RETURNED_FOR_REWORK';

    setMaintenanceRequests((prev) =>
      prev.map((item) => {
        if (item.requestId !== req.requestId) return item;
        return {
          ...item,
          currentStatus: nextStatus,
          updatedAtEpochMillis: now,
          closedAtEpochMillis: isApprove ? now : item.closedAtEpochMillis,
          verifications: (item.verifications ?? []).map((v) =>
            latestVer && v.verificationId === latestVer.verificationId
              ? {
                  ...v,
                  verificationStatus: isApprove ? 'APPROVED' : 'RETURNED_FOR_REWORK',
                  verifiedByUserId: currentUser.userId,
                  verifiedByName: currentUser.fullName,
                  verificationComments: cleanComments || null,
                  verifiedAtEpochMillis: now
                }
              : v
          ),
          assignments: (item.assignments ?? []).map((a) =>
            a.isActiveAssignment
              ? {
                  ...a,
                  assignmentStatus: isApprove ? 'COMPLETED' : 'RETURNED_FOR_REWORK',
                  endedAtEpochMillis: isApprove ? now : null
                }
              : a
          ),
          statusHistory: [
            ...item.statusHistory,
            {
              statusHistoryId: now,
              previousStatus: item.currentStatus,
              newStatus: nextStatus,
              changeReason: isApprove
                ? 'Repair work independently verified and approved as Completed.'
                : `Returned to technician for rework: ${cleanComments}`,
              isCitizenVisible: true,
              changedAtEpochMillis: now
            }
          ]
        };
      })
    );

    if (!isApprove && req.assignedTechnicianUserId) {
      pushOperationalNotification(
        req.assignedTechnicianUserId,
        req.requestId,
        `Rework Required: ${req.requestReference}`,
        `Supervisor ${currentUser.fullName} returned this job for rework: ${cleanComments}`,
        'REWORK_REQUIRED'
      );
    }

    return {
      ok: true,
      message: isApprove
        ? `${req.requestReference} approved and marked Completed.`
        : `${req.requestReference} returned for rework and technician notified.`
    };
  };

  const handleClearDemoAccounts = () => {
    setLocalAccounts([]);
    setEmployeeProfiles([]);
    setLoginAttempts([]);
    setAccountHistory([]);
    setMaintenanceRequests([]);
    setOperationalNotifications([]);
    setDemoNotifications(INITIAL_DEMO_NOTIFICATIONS);
    setCurrentUser(null);
    setRememberPrefs({ rememberMe: false, email: '', sessionToken: null });
    try {
      localStorage.removeItem(STORAGE_USERS_KEY);
      localStorage.removeItem(STORAGE_EMPLOYEE_PROFILES_KEY);
      localStorage.removeItem(STORAGE_ATTEMPTS_KEY);
      localStorage.removeItem(STORAGE_HISTORY_KEY);
      localStorage.removeItem(STORAGE_REMEMBER_KEY);
      localStorage.removeItem(STORAGE_MAINTENANCE_KEY);
      localStorage.removeItem(STORAGE_OP_NOTIFICATIONS_KEY);
    } catch {
      // Ignore storage errors
    }
  };

  const handleToggleRememberPreference = (enabled: boolean) => {
    const updated = {
      rememberMe: enabled,
      email: enabled && currentUser ? currentUser.email : '',
      sessionToken: enabled && currentUser ? currentUser.sessionToken : null
    };
    setRememberPrefs(updated);
    try {
      localStorage.setItem(STORAGE_REMEMBER_KEY, JSON.stringify(updated));
    } catch {
      // Ignore storage errors
    }
  };

  const renderAndroidScreen = () => {
    if (currentRoute === 'splash') {
      return <SplashView key={splashKey} onComplete={handleSplashComplete} />;
    }
    if (currentRoute === 'welcome') {
      return (
        <WelcomeView
          onLoginClick={() => navigateTo('login')}
          onCreateAccountClick={() => navigateTo('registration')}
        />
      );
    }
    if (currentRoute === 'login') {
      return (
        <LoginView
          initialEmail={prefillLoginEmail ?? rememberPrefs.email}
          initialRememberMe={rememberPrefs.rememberMe}
          localAccounts={localAccounts}
          onBack={navigateBack}
          onCreateAccountClick={() => navigateTo('registration')}
          onForgotPasswordClick={() => navigateTo('forgot_password')}
          onAuthenticate={handleAuthenticate}
          onProvisionDemoUser={handleProvisionDemoUser}
        />
      );
    }
    if (currentRoute === 'registration') {
      return (
        <RegistrationView
          onBack={navigateBack}
          onGoToLogin={(emailToFill) => {
            if (emailToFill) setPrefillLoginEmail(emailToFill);
            navigateTo('login');
          }}
          onRegisterCitizen={handleRegisterCitizen}
        />
      );
    }
    if (currentRoute === 'forgot_password') {
      return (
        <ForgotPasswordView
          onBack={navigateBack}
          onReturnToLogin={() => navigateTo('login')}
          onVerifyAccount={handleVerifyResetAccount}
          onCompleteReset={handleCompleteReset}
        />
      );
    }
    if (currentRoute === 'profile') {
      return (
        <ProfileView
          user={currentUser}
          onBack={navigateBack}
          onSaveProfile={handleSaveProfile}
          onSignOut={handleSignOut}
        />
      );
    }
    if (currentRoute === 'citizen_dashboard') {
      return (
        <CitizenDashboardView
          user={currentUser}
          accountHistory={accountHistory}
          loginAttempts={loginAttempts}
          maintenanceRequests={maintenanceRequests}
          notifications={demoNotifications}
          activeTab={citizenTab}
          onSelectTab={setCitizenTab}
          onNavigateToRoute={(route) => navigateTo(route)}
          onOpenMaintenanceRequestDetail={(requestId) => {
            setSelectedRequestIdForDetail(requestId);
            navigateTo('maintenance_request_detail');
          }}
          onMarkNotificationRead={(id) =>
            setDemoNotifications((prev) =>
              prev.map((item) => (item.id === id ? { ...item, isRead: true } : item))
            )
          }
          onMarkAllNotificationsRead={() =>
            setDemoNotifications((prev) => prev.map((item) => ({ ...item, isRead: true })))
          }
          onSaveProfile={handleSaveProfile}
          onSignOut={handleSignOut}
        />
      );
    }
    if (currentRoute === 'maintenance_categories') {
      return (
        <MaintenanceCategoriesView
          onBack={navigateBack}
          onSelectCategory={(catId) => {
            setSelectedCategoryIdForSubmit(catId);
            setEditingRequestIdForSubmit(null);
            navigateTo('submit_maintenance_request');
          }}
          onOpenMyRequests={() => navigateTo('my_maintenance_requests')}
        />
      );
    }
    if (currentRoute === 'submit_maintenance_request') {
      const editingRequest =
        editingRequestIdForSubmit !== null
          ? maintenanceRequests.find(
              (r) =>
                r.requestId === editingRequestIdForSubmit &&
                r.citizenUserId === currentUser?.userId
            ) ?? null
          : null;
      return (
        <SubmitMaintenanceRequestView
          key={`submit_${editingRequest?.requestId ?? 'new'}_${selectedCategoryIdForSubmit ?? 'default'}`}
          currentUser={currentUser}
          initialCategoryId={selectedCategoryIdForSubmit}
          editingRequest={editingRequest}
          onBack={navigateBack}
          onSubmitNew={handleSubmitMaintenanceRequest}
          onSaveEdit={handleSaveMaintenanceEdit}
          onOpenRequestDetail={(reqId) => {
            setSelectedRequestIdForDetail(reqId);
            navigateTo('maintenance_request_detail');
          }}
          onOpenMyRequests={() => navigateTo('my_maintenance_requests')}
          onReturnToDashboard={() => navigateTo('citizen_dashboard', { clearHistory: true })}
        />
      );
    }
    if (currentRoute === 'my_maintenance_requests') {
      return (
        <MyMaintenanceRequestsView
          currentUser={currentUser}
          requests={maintenanceRequests}
          onBack={navigateBack}
          onReportNewIssue={() => navigateTo('maintenance_categories')}
          onSelectRequest={(reqId) => {
            setSelectedRequestIdForDetail(reqId);
            navigateTo('maintenance_request_detail');
          }}
        />
      );
    }
    if (currentRoute === 'maintenance_request_detail') {
      const detailRequest =
        selectedRequestIdForDetail !== null
          ? maintenanceRequests.find((r) => r.requestId === selectedRequestIdForDetail) ?? null
          : null;
      return (
        <MaintenanceRequestDetailView
          currentUser={currentUser}
          request={detailRequest}
          onBack={navigateBack}
          onEditRequest={(reqId, catId) => {
            setEditingRequestIdForSubmit(reqId);
            setSelectedCategoryIdForSubmit(catId);
            navigateTo('submit_maintenance_request');
          }}
          onCancelOrRequestCancellation={handleCancelOrRequestCancellation}
          onAddFollowUpComment={handleAddFollowUpComment}
        />
      );
    }
    if (currentRoute === 'public_announcements') {
      return <PublicAnnouncementsView onBack={navigateBack} />;
    }
    if (currentRoute === 'citizen_account_settings') {
      return (
        <CitizenAccountSettingsView
          user={currentUser}
          rememberSignInEnabled={rememberPrefs.rememberMe}
          onToggleRememberSignIn={handleToggleRememberPreference}
          onOpenRecovery={() => navigateTo('forgot_password')}
          onSignOut={handleSignOut}
          onBack={navigateBack}
        />
      );
    }

    if (currentRoute === 'administrator_dashboard') {
      return (
        <AdminMaintenanceDashboardView
          currentUser={currentUser}
          requests={maintenanceRequests}
          technicians={technicianDirectory}
          onOpenRequestManagement={(filter) => {
            setAdminQueueFilter(filter ?? 'ALL');
            navigateTo('admin_request_management');
          }}
          onOpenRequestDetail={(reqId) => {
            setSelectedRequestIdForDetail(reqId);
            navigateTo('admin_request_detail');
          }}
          onOpenTechnicianManagement={() => navigateTo('technician_management')}
          onOpenProfile={() => navigateTo('profile')}
          onSignOut={handleSignOut}
          onGoToLogin={() => navigateTo('login')}
          onBack={navigateBack}
        />
      );
    }
    if (currentRoute === 'admin_request_management') {
      return (
        <AdminRequestManagementView
          key={`admin_queue_${adminQueueFilter}`}
          currentUser={currentUser}
          requests={maintenanceRequests}
          departments={DEPARTMENTS_SEED}
          initialFilter={adminQueueFilter}
          onBack={navigateBack}
          onOpenRequestDetail={(reqId) => {
            setSelectedRequestIdForDetail(reqId);
            navigateTo('admin_request_detail');
          }}
          onGoToLogin={() => navigateTo('login')}
        />
      );
    }
    if (currentRoute === 'admin_request_detail') {
      const detailRequest =
        selectedRequestIdForDetail !== null
          ? maintenanceRequests.find((r) => r.requestId === selectedRequestIdForDetail) ?? null
          : null;
      return (
        <AdminRequestDetailView
          currentUser={currentUser}
          request={detailRequest}
          allRequests={maintenanceRequests}
          localAccounts={localAccounts}
          departments={DEPARTMENTS_SEED}
          technicians={technicianDirectory}
          onBack={navigateBack}
          onOpenTechnicianManagement={() => navigateTo('technician_management')}
          onReviewRequest={handleAdminReviewRequest}
          onAssignPriority={handleAssignPriority}
          onAssignDepartment={handleAssignDepartment}
          onAssignTechnician={handleAssignTechnician}
          onGoToLogin={() => navigateTo('login')}
        />
      );
    }
    if (currentRoute === 'technician_management') {
      return (
        <TechnicianManagementView
          currentUser={currentUser}
          technicians={technicianDirectory}
          departments={DEPARTMENTS_SEED}
          requests={maintenanceRequests}
          onBack={navigateBack}
          onUpdateProfile={handleUpdateTechnicianProfile}
          onAddSkill={handleAddTechnicianSkill}
          onResolveReassignment={handleResolveReassignment}
          onGoToLogin={() => navigateTo('login')}
        />
      );
    }
    if (currentRoute === 'technician_dashboard') {
      const myJobs = currentUser
        ? maintenanceRequests.filter((r) => r.assignedTechnicianUserId === currentUser.userId)
        : [];
      const myAlerts = currentUser
        ? operationalNotifications.filter((n) => n.recipientUserId === currentUser.userId)
        : [];
      return (
        <TechnicianDashboardView
          currentUser={currentUser}
          assignedRequests={myJobs}
          notifications={myAlerts}
          onOpenAssignedJobs={(filter) => {
            setTechJobsFilter(filter ?? 'ALL');
            navigateTo('technician_assigned_jobs');
          }}
          onOpenJobDetail={(reqId) => {
            setSelectedRequestIdForDetail(reqId);
            navigateTo('technician_job_detail');
          }}
          onMarkNotificationRead={(id) =>
            setOperationalNotifications((prev) =>
              prev.map((n) => (n.notificationId === id ? { ...n, isRead: true } : n))
            )
          }
          onMarkAllNotificationsRead={() => {
            if (!currentUser) return;
            setOperationalNotifications((prev) =>
              prev.map((n) =>
                n.recipientUserId === currentUser.userId ? { ...n, isRead: true } : n
              )
            );
          }}
          onOpenProfile={() => navigateTo('profile')}
          onSignOut={handleSignOut}
          onGoToLogin={() => navigateTo('login')}
          onBack={navigateBack}
        />
      );
    }
    if (currentRoute === 'technician_assigned_jobs') {
      const myJobs = currentUser
        ? maintenanceRequests.filter((r) => r.assignedTechnicianUserId === currentUser.userId)
        : [];
      return (
        <TechnicianAssignedJobsView
          key={`tech_jobs_${techJobsFilter}`}
          currentUser={currentUser}
          assignedRequests={myJobs}
          initialFilter={techJobsFilter}
          onBack={navigateBack}
          onOpenJobDetail={(reqId) => {
            setSelectedRequestIdForDetail(reqId);
            navigateTo('technician_job_detail');
          }}
          onGoToLogin={() => navigateTo('login')}
        />
      );
    }
    if (currentRoute === 'technician_job_detail') {
      const detailRequest =
        selectedRequestIdForDetail !== null
          ? maintenanceRequests.find((r) => r.requestId === selectedRequestIdForDetail) ?? null
          : null;
      return (
        <TechnicianJobDetailView
          currentUser={currentUser}
          request={detailRequest}
          onBack={navigateBack}
          onAcknowledgeJob={handleAcknowledgeJob}
          onStartOrResumeJob={handleStartOrResumeJob}
          onLogProgress={handleLogProgress}
          onPlaceOnHold={handlePlaceOnHold}
          onRequestReassignment={handleRequestReassignment}
          onAddWorkNote={handleAddWorkNote}
          onRecordMaterial={handleRecordMaterial}
          onUploadEvidence={handleUploadEvidence}
          onSubmitCompletion={handleSubmitCompletion}
          onGoToLogin={() => navigateTo('login')}
        />
      );
    }
    if (currentRoute === 'supervisor_dashboard') {
      return (
        <SupervisorDashboardView
          currentUser={currentUser}
          requests={maintenanceRequests}
          onOpenVerification={(reqId) => {
            setSelectedRequestIdForDetail(reqId);
            navigateTo('supervisor_verification');
          }}
          onOpenTechnicianManagement={() => navigateTo('technician_management')}
          onOpenProfile={() => navigateTo('profile')}
          onSignOut={handleSignOut}
          onGoToLogin={() => navigateTo('login')}
          onBack={navigateBack}
        />
      );
    }
    if (currentRoute === 'supervisor_verification') {
      const detailRequest =
        selectedRequestIdForDetail !== null
          ? maintenanceRequests.find((r) => r.requestId === selectedRequestIdForDetail) ?? null
          : null;
      return (
        <SupervisorVerificationView
          currentUser={currentUser}
          request={detailRequest}
          onBack={navigateBack}
          onVerifyCompletion={handleSupervisorVerify}
          onGoToLogin={() => navigateTo('login')}
        />
      );
    }

    const citizenShortcutPlaceholder = CITIZEN_SERVICE_SHORTCUTS.find(
      (s) => s.route === currentRoute && !s.isModuleImplemented
    );
    if (citizenShortcutPlaceholder) {
      return (
        <PlaceholderView
          title={citizenShortcutPlaceholder.title}
          subtitle={citizenShortcutPlaceholder.moduleReference}
          moduleSummary={citizenShortcutPlaceholder.shortDescription}
          plannedItems={citizenShortcutPlaceholder.plannedCapabilities}
          onBack={navigateBack}
          authenticatedUser={currentUser}
          primaryActionLabel="Return to Citizen Dashboard"
          onPrimaryAction={navigateBack}
        />
      );
    }

    const roleDashboard = MUNICIPAL_ROLES.find((r) => r.dashboardRoute === currentRoute);
    if (roleDashboard) {
      return (
        <PlaceholderView
          title={roleDashboard.dashboardTitle}
          subtitle={roleDashboard.dashboardSubtitle}
          moduleSummary={roleDashboard.description}
          plannedItems={roleDashboard.plannedCapabilities}
          authenticatedUser={currentUser}
          onOpenProfile={() => navigateTo('profile')}
          primaryActionLabel="Sign Out"
          onPrimaryAction={handleSignOut}
        />
      );
    }

    return null;
  };

  return (
    <div className="min-h-screen bg-[#EDF1F7] text-[#102033]">
      <header className="border-b border-[#D5DEE9] bg-white">
        <div className="mx-auto flex max-w-7xl items-center justify-between gap-8 px-6 py-3.5">
          <span className="text-base font-bold tracking-tight text-[#0F2744] whitespace-nowrap shrink-0">
            MSMP Android Preview
          </span>

          <nav className="hidden md:flex items-center gap-6 text-sm font-medium text-[#516275]">
            <button
              type="button"
              onClick={() => navigateTo('welcome', { clearHistory: true })}
              className="hover:text-[#0F2744] hover:underline whitespace-nowrap shrink-0"
            >
              Welcome
            </button>
            <button
              type="button"
              onClick={() => navigateTo('registration')}
              className="hover:text-[#0F2744] hover:underline whitespace-nowrap shrink-0"
            >
              Registration
            </button>
            <button
              type="button"
              onClick={() => navigateTo('login')}
              className="hover:text-[#0F2744] hover:underline whitespace-nowrap shrink-0"
            >
              Login
            </button>
            <button
              type="button"
              onClick={() => navigateTo('forgot_password')}
              className="hover:text-[#0F2744] hover:underline whitespace-nowrap shrink-0"
            >
              Recovery
            </button>
            <button
              type="button"
              onClick={() => navigateTo('profile')}
              className="hover:text-[#0F2744] hover:underline whitespace-nowrap shrink-0"
            >
              Profile
            </button>
          </nav>

          <button
            type="button"
            onClick={handleReplaySplash}
            className="inline-flex min-h-[40px] items-center gap-2 rounded-[10px] bg-[#0F2744] px-4 py-2 text-xs font-semibold text-white transition-colors hover:bg-[#1B3B63] whitespace-nowrap shrink-0"
          >
            <RotateCcw className="h-3.5 w-3.5" />
            <span>Replay Splash</span>
          </button>
        </div>
      </header>

      <main className="mx-auto flex max-w-7xl flex-col gap-6 px-4 py-6 sm:px-6 lg:flex-row lg:items-start lg:gap-8">
        <section className="flex flex-1 flex-col items-center">
          <div className="mb-3 flex w-full max-w-[600px] items-center justify-between gap-4">
            <div className="text-xs text-[#516275]">
              <span>Batch 5 Municipal Employee Maintenance Workflow Preview</span>
              <span aria-hidden="true"> · </span>
              <span>com.municipal.msmp</span>
            </div>

            <div className="flex items-center gap-1 rounded-[10px] border border-[#D5DEE9] bg-white p-1">
              <button
                type="button"
                onClick={() => setViewportMode('phone')}
                className={`inline-flex min-h-[34px] items-center gap-1.5 rounded-[7px] px-2.5 text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                  viewportMode === 'phone'
                    ? 'bg-[#0F2744] text-white'
                    : 'text-[#516275] hover:text-[#102033]'
                }`}
              >
                <Smartphone className="h-3.5 w-3.5" />
                <span>Phone</span>
              </button>
              <button
                type="button"
                onClick={() => setViewportMode('tablet')}
                className={`inline-flex min-h-[34px] items-center gap-1.5 rounded-[7px] px-2.5 text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                  viewportMode === 'tablet'
                    ? 'bg-[#0F2744] text-white'
                    : 'text-[#516275] hover:text-[#102033]'
                }`}
              >
                <Tablet className="h-3.5 w-3.5" />
                <span>Tablet</span>
              </button>
            </div>
          </div>

          <div
            className={`w-full overflow-hidden rounded-[28px] border-[8px] border-[#102033] bg-[#F6F8FB] shadow-xl transition-all duration-200 ${
              viewportMode === 'phone' ? 'max-w-[392px]' : 'max-w-[600px]'
            }`}
          >
            <div
              className={`flex h-7 items-center justify-between px-5 text-[11px] font-medium tabular-nums ${
                currentRoute === 'splash'
                  ? 'bg-[#091A2E] text-white/80'
                  : 'bg-[#0F2744] text-white/90'
              }`}
            >
              <span>10:35</span>
              <span>Android 15 · Room DB v4</span>
            </div>

            <div className="h-[720px] overflow-y-auto">{renderAndroidScreen()}</div>

            <div
              className={`flex h-5 items-center justify-center ${
                currentRoute === 'splash' ? 'bg-[#1B3B63]' : 'bg-[#F6F8FB]'
              }`}
            >
              <div
                className={`h-1 w-28 rounded-full ${
                  currentRoute === 'splash' ? 'bg-white/35' : 'bg-[#102033]/25'
                }`}
              />
            </div>
          </div>
        </section>

        <aside className="flex w-full flex-col gap-5 lg:w-[440px] lg:shrink-0">
          <div className="rounded-[16px] border border-[#D5DEE9] bg-white p-5">
            <h2 className="text-base font-semibold text-[#102033]">
              MSMP Flows &amp; 16 Role Dashboards
            </h2>
            <p className="mt-1 text-xs leading-relaxed text-[#516275]">
              Jump to Module 1 identity screens, Module 2 maintenance workflows, or any role-specific
              dashboard directly.
            </p>

            <div className="mt-3 grid grid-cols-2 gap-1.5">
              {[
                { route: 'welcome' as MsmpRoute, label: 'Welcome' },
                { route: 'registration' as MsmpRoute, label: 'Registration' },
                { route: 'login' as MsmpRoute, label: 'Login' },
                { route: 'citizen_dashboard' as MsmpRoute, label: 'Citizen Dashboard' },
                { route: 'maintenance_categories' as MsmpRoute, label: 'Report Issue' },
                { route: 'my_maintenance_requests' as MsmpRoute, label: 'My Requests' },
                { route: 'administrator_dashboard' as MsmpRoute, label: 'Admin Maintenance' },
                { route: 'technician_management' as MsmpRoute, label: 'Tech Roster' },
                { route: 'technician_dashboard' as MsmpRoute, label: 'Technician Portal' },
                { route: 'supervisor_dashboard' as MsmpRoute, label: 'Supervisor Verify' }
              ].map((item) => {
                const active = currentRoute === item.route;
                return (
                  <button
                    key={item.route}
                    type="button"
                    onClick={() => navigateTo(item.route)}
                    className={`min-h-[38px] rounded-[9px] border px-2.5 text-left text-xs font-semibold transition-colors ${
                      active
                        ? 'border-[#0F2744] bg-[#0F2744] text-white'
                        : 'border-[#E4EAF2] bg-[#F6F8FB] text-[#102033] hover:border-[#2B5B84]'
                    }`}
                  >
                    {item.label}
                  </button>
                );
              })}
            </div>

            <div className="my-3.5 h-px bg-[#E4EAF2]" />

            <p className="mb-2 text-xs font-semibold text-[#0F2744]">
              16 Role-Specific Dashboards
            </p>
            <div className="grid max-h-[220px] grid-cols-1 gap-1.5 overflow-y-auto pr-1 sm:grid-cols-2 lg:grid-cols-1">
              {MUNICIPAL_ROLES.map((role) => {
                const active = currentRoute === role.dashboardRoute;
                return (
                  <button
                    key={role.roleCode}
                    type="button"
                    onClick={() => navigateTo(role.dashboardRoute)}
                    className={`flex min-h-[36px] items-center justify-between gap-2 rounded-[9px] border px-3 py-1.5 text-left text-xs transition-colors ${
                      active
                        ? 'border-[#0F2744] bg-[#0F2744] text-white'
                        : 'border-[#E4EAF2] bg-[#F6F8FB] text-[#102033] hover:border-[#2B5B84]'
                    }`}
                  >
                    <span className="font-semibold truncate">{role.dashboardTitle}</span>
                    <span
                      className={`text-[10px] shrink-0 ${
                        active ? 'text-[#DCE8F5]' : 'text-[#738496]'
                      }`}
                    >
                      {role.roleCode}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>

          <div className="rounded-[16px] border border-[#D5DEE9] bg-white p-5">
            <div className="flex items-center justify-between gap-2">
              <h2 className="text-base font-semibold text-[#102033]">
                Room v4 Database Inspector
              </h2>
              {(localAccounts.length > 0 ||
                loginAttempts.length > 0 ||
                maintenanceRequests.length > 0) && (
                <button
                  type="button"
                  onClick={handleClearDemoAccounts}
                  className="inline-flex min-h-[34px] items-center gap-1 rounded-[8px] px-2.5 text-xs font-medium text-[#B91C1C] hover:bg-[#FEE2E2] whitespace-nowrap shrink-0"
                >
                  <Trash2 className="h-3.5 w-3.5" />
                  <span>Reset DB</span>
                </button>
              )}
            </div>

            <div className="mt-2 flex flex-wrap items-center gap-2 text-xs text-[#516275] tabular-nums">
              <span>{MUNICIPAL_ROLES.length} Roles</span>
              <span aria-hidden="true">·</span>
              <span>{DEPARTMENTS_SEED.length} Departments</span>
              <span aria-hidden="true">·</span>
              <span>{MAINTENANCE_CATEGORIES_SEED.length} Categories</span>
              <span aria-hidden="true">·</span>
              <span>{localAccounts.length} Users</span>
              <span aria-hidden="true">·</span>
              <span>{maintenanceRequests.length} Requests</span>
            </div>

            <div className="my-3 h-px bg-[#E4EAF2]" />

            <p className="text-xs font-semibold text-[#0F2744]">Active Session</p>
            {currentUser ? (
              <p className="mt-1 text-xs text-[#516275]">
                Signed in as <strong className="text-[#102033]">{currentUser.fullName}</strong> (
                {currentUser.primaryRole.displayName}) · {currentUser.email}
              </p>
            ) : (
              <p className="mt-1 text-xs text-[#738496]">No active user session.</p>
            )}

            <div className="my-3 h-px bg-[#E4EAF2]" />

            <p className="text-xs font-semibold text-[#0F2744]">Recent Login Attempts</p>
            {loginAttempts.length === 0 ? (
              <p className="mt-1 text-xs text-[#738496]">No sign-in attempts recorded yet.</p>
            ) : (
              <div className="mt-1.5 flex max-h-[120px] flex-col gap-1.5 overflow-y-auto">
                {loginAttempts.slice(0, 6).map((attempt) => (
                  <div
                    key={attempt.attemptId}
                    className="flex items-center justify-between gap-2 rounded-[8px] bg-[#F6F8FB] px-2.5 py-1.5 text-[11px]"
                  >
                    <span className="truncate text-[#102033]">{attempt.email}</span>
                    <span
                      className={`shrink-0 font-medium ${
                        attempt.wasSuccessful ? 'text-[#166534]' : 'text-[#B91C1C]'
                      }`}
                    >
                      {attempt.wasSuccessful ? 'SUCCESS' : attempt.failureReason || 'FAILED'}
                    </span>
                  </div>
                ))}
              </div>
            )}

            <div className="my-3 h-px bg-[#E4EAF2]" />

            <p className="text-xs leading-relaxed text-[#516275]">
              Native Android Room v4 schema (Batch 5 Active) &amp; Kotlin Compose screens updated under{' '}
              <span className="font-mono-code text-[11px] text-[#0F2744]">
                app/src/main/java/com/municipal/msmp/
              </span>
              .
            </p>
          </div>
        </aside>
      </main>
    </div>
  );
}
