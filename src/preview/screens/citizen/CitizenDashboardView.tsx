import React, { useMemo, useState } from 'react';
import {
  AlertTriangle,
  Bell,
  Briefcase,
  Building2,
  CalendarCheck2,
  CheckCircle2,
  ChevronRight,
  Construction,
  FolderOpen,
  History,
  Home,
  Info,
  LayoutGrid,
  ListChecks,
  Mail,
  MailOpen,
  Megaphone,
  MessageSquareWarning,
  SearchCheck,
  ShieldAlert,
  User,
  Wrench,
  X
} from 'lucide-react';
import {
  AccountHistoryRecord,
  AuthenticatedUser,
  CITIZEN_SERVICE_SHORTCUTS,
  CitizenNotificationItem,
  CitizenPortalTab,
  CitizenServiceShortcut,
  CitizenServiceShortcutId,
  DEMO_ANNOUNCEMENTS,
  LoginAttemptRecord,
  MAINTENANCE_CATEGORIES_SEED,
  MAINTENANCE_STATUS_META,
  MaintenanceRequestRecord,
  MsmpRoute,
  PublicAnnouncement
} from '../../types';
import { ProfileView } from '../ProfileView';

interface CitizenDashboardViewProps {
  user: AuthenticatedUser | null;
  accountHistory: AccountHistoryRecord[];
  loginAttempts: LoginAttemptRecord[];
  maintenanceRequests: MaintenanceRequestRecord[];
  notifications: CitizenNotificationItem[];
  activeTab: CitizenPortalTab;
  onSelectTab: (tab: CitizenPortalTab) => void;
  onNavigateToRoute: (route: MsmpRoute) => void;
  onOpenMaintenanceRequestDetail: (requestId: number) => void;
  onMarkNotificationRead: (id: string) => void;
  onMarkAllNotificationsRead: () => void;
  onSaveProfile: (input: {
    firstName: string;
    lastName: string;
    phoneNumber: string;
    nationalIdNumber: string;
  }) => { ok: boolean; error?: string };
  onSignOut: () => void;
}

interface UnifiedActivityItem {
  id: string;
  title: string;
  type: 'Account Activity' | 'Security Activity' | 'Service Request' | 'Facility Booking' | 'Complaint & Appeal';
  timestampEpochMillis: number;
  statusLabel: string;
  summary: string;
  actionLabel?: string;
  targetTab?: CitizenPortalTab;
  targetRoute?: MsmpRoute;
  maintenanceRequestId?: number;
}

function getCitizenInitials(user: AuthenticatedUser | null): string {
  if (!user) return 'CT';
  const f = user.firstName.trim().charAt(0).toUpperCase();
  const l = user.lastName.trim().charAt(0).toUpperCase();
  if (f && l) return `${f}${l}`;
  const parts = user.fullName.trim().split(/\s+/).filter(Boolean);
  if (parts.length >= 2) return `${parts[0][0]}${parts[parts.length - 1][0]}`.toUpperCase();
  if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase();
  return 'CT';
}

function shortcutIcon(id: CitizenServiceShortcutId) {
  switch (id) {
    case 'REPORT_MAINTENANCE':
      return Wrench;
    case 'TRACK_SERVICE_REQUEST':
      return SearchCheck;
    case 'BOOK_FACILITY':
      return CalendarCheck2;
    case 'SUBMIT_COMPLAINT':
      return MessageSquareWarning;
    case 'APPLY_MUNICIPAL_JOB':
      return Briefcase;
    case 'VIEW_MUNICIPAL_PROJECTS':
      return Building2;
    case 'VIEW_PUBLIC_ANNOUNCEMENTS':
      return Megaphone;
    case 'VIEW_MY_DOCUMENTS':
      return FolderOpen;
  }
}

function formatHistoryTitle(eventType: AccountHistoryRecord['eventType']): string {
  switch (eventType) {
    case 'REGISTERED':
      return 'Citizen Account Registered';
    case 'PROFILE_UPDATED':
      return 'Personal Profile Updated';
    case 'SIGNED_IN':
      return 'Portal Sign-In Recorded';
    case 'PASSWORD_RESET_DEMO':
      return 'Account Password Reset';
    case 'ACCOUNT_LOCKED':
      return 'Temporary Sign-In Lockout';
    case 'DEMO_PROVISIONED':
      return 'Local Account Provisioned';
    case 'MAINTENANCE_SUBMITTED':
      return 'Maintenance Request Submitted';
    case 'MAINTENANCE_CANCELLED':
      return 'Maintenance Request Cancelled';
  }
}

function formatHistoryStatus(eventType: AccountHistoryRecord['eventType']): string {
  switch (eventType) {
    case 'REGISTERED':
      return 'Verified';
    case 'PROFILE_UPDATED':
      return 'Saved';
    case 'SIGNED_IN':
      return 'Active';
    case 'PASSWORD_RESET_DEMO':
      return 'Completed';
    case 'ACCOUNT_LOCKED':
      return 'Locked';
    default:
      return 'Recorded';
  }
}

export const CitizenDashboardView: React.FC<CitizenDashboardViewProps> = ({
  user,
  accountHistory,
  loginAttempts,
  maintenanceRequests,
  notifications,
  activeTab,
  onSelectTab,
  onNavigateToRoute,
  onOpenMaintenanceRequestDetail,
  onMarkNotificationRead,
  onMarkAllNotificationsRead,
  onSaveProfile,
  onSignOut
}) => {
  const [activityFilter, setActivityFilter] = useState<'ALL' | UnifiedActivityItem['type']>('ALL');
  const [unreadOnly, setUnreadOnly] = useState(false);
  const [selectedActivity, setSelectedActivity] = useState<UnifiedActivityItem | null>(null);
  const [selectedAnnouncement, setSelectedAnnouncement] = useState<PublicAnnouncement | null>(null);

  const initials = getCitizenInitials(user);
  const unreadCount = notifications.filter((n) => !n.isRead).length;
  const currentDateLabel = useMemo(
    () =>
      new Date().toLocaleDateString(undefined, {
        weekday: 'long',
        year: 'numeric',
        month: 'long',
        day: 'numeric'
      }),
    []
  );

  const citizenMaintenanceRequests = useMemo(
    () => (user ? maintenanceRequests.filter((r) => r.citizenUserId === user.userId) : []),
    [maintenanceRequests, user]
  );

  const recentActivity = useMemo<UnifiedActivityItem[]>(() => {
    if (!user) return [];
    const maintenanceItems = citizenMaintenanceRequests.map<UnifiedActivityItem>((req) => {
      const meta = MAINTENANCE_STATUS_META[req.currentStatus];
      const catName =
        MAINTENANCE_CATEGORIES_SEED.find((c) => c.categoryId === req.categoryId)?.name ??
        'Municipal Maintenance';
      return {
        id: `maint_${req.requestId}`,
        title: `${req.requestReference} · ${req.title}`,
        type: 'Service Request',
        timestampEpochMillis: req.updatedAtEpochMillis,
        statusLabel: meta.citizenLabel,
        summary: `${catName} at ${req.location.streetName}, ${req.location.suburbOrArea} — ${meta.citizenDescription}`,
        actionLabel: 'View Request Details',
        maintenanceRequestId: req.requestId
      };
    });

    const userHistory = accountHistory
      .filter(
        (h) =>
          h.userId === user.userId &&
          h.eventType !== 'MAINTENANCE_SUBMITTED' &&
          h.eventType !== 'MAINTENANCE_CANCELLED'
      )
      .map<UnifiedActivityItem>((h) => ({
        id: `hist_${h.historyId}`,
        title: formatHistoryTitle(h.eventType),
        type: 'Account Activity',
        timestampEpochMillis: h.createdAtEpochMillis,
        statusLabel: formatHistoryStatus(h.eventType),
        summary: h.summary,
        actionLabel: 'Open Account Profile',
        targetTab: 'profile'
      }));

    const securityFailures = loginAttempts
      .filter((a) => !a.wasSuccessful && a.email.toLowerCase() === user.email.toLowerCase())
      .map<UnifiedActivityItem>((a) => ({
        id: `att_${a.attemptId}`,
        title: 'Failed Sign-In Attempt Recorded',
        type: 'Security Activity',
        timestampEpochMillis: a.attemptedAtEpochMillis,
        statusLabel: a.failureReason || 'Flagged',
        summary: `An unsuccessful sign-in attempt for ${a.email} was logged in local security records.`,
        actionLabel: 'Review Account Settings',
        targetRoute: 'citizen_account_settings'
      }));

    return [...maintenanceItems, ...userHistory, ...securityFailures].sort(
      (a, b) => b.timestampEpochMillis - a.timestampEpochMillis
    );
  }, [accountHistory, citizenMaintenanceRequests, loginAttempts, user]);

  const inProgressCount = citizenMaintenanceRequests.filter(
    (r) => !MAINTENANCE_STATUS_META[r.currentStatus].isTerminal
  ).length;
  const completedCount = citizenMaintenanceRequests.filter(
    (r) => MAINTENANCE_STATUS_META[r.currentStatus].filterBucket === 'COMPLETED'
  ).length;

  const stats = [
    {
      id: 'total_maintenance',
      label: 'Total Maintenance Requests',
      count: citizenMaintenanceRequests.length,
      hint: 'Room · Module 2 Live',
      active: true
    },
    {
      id: 'in_progress',
      label: 'Requests In Progress',
      count: inProgressCount,
      hint: 'Active & Under Review',
      active: true
    },
    {
      id: 'completed',
      label: 'Completed Requests',
      count: completedCount,
      hint: 'Resolved & Closed',
      active: true
    },
    {
      id: 'pending_bookings',
      label: 'Pending Facility Bookings',
      count: 0,
      hint: 'No booking module data yet',
      active: false
    }
  ];

  const topBarTitle: Record<CitizenPortalTab, string> = {
    home: 'Citizen Dashboard',
    services: 'Municipal Services',
    activity: 'My Activity',
    notifications: 'Notifications',
    profile: 'Citizen Profile'
  };

  const handleShortcutPress = (shortcut: CitizenServiceShortcut) => {
    onNavigateToRoute(shortcut.route);
  };

  if (!user) {
    return (
      <div className="flex min-h-full flex-col bg-[#F6F8FB]">
        <header className="sticky top-0 z-20 flex h-14 items-center justify-center bg-[#0F2744] px-4 text-white">
          <h1 className="text-base font-semibold">Citizen Dashboard</h1>
        </header>
        <div className="p-5">
          <div className="rounded-[16px] border border-[#E4EAF2] bg-white p-5">
            <p className="text-base font-semibold text-[#102033]">Citizen Sign-In Required</p>
            <p className="mt-1.5 text-sm leading-relaxed text-[#516275]">
              Register as a Citizen or sign in with an active Citizen account to view your
              personalized municipal dashboard, Room-backed account activity, and profile controls.
            </p>
            <div className="mt-4 flex flex-col gap-2.5">
              <button
                type="button"
                onClick={() => onNavigateToRoute('login')}
                className="flex min-h-[46px] w-full items-center justify-center rounded-[12px] bg-[#0F2744] px-4 text-sm font-semibold text-white hover:bg-[#1B3B63]"
              >
                Go to Sign In
              </button>
              <button
                type="button"
                onClick={() => onNavigateToRoute('registration')}
                className="flex min-h-[46px] w-full items-center justify-center rounded-[12px] border border-[#0F2744] bg-white px-4 text-sm font-semibold text-[#0F2744] hover:bg-[#EEF4FB]"
              >
                Create Citizen Account
              </button>
            </div>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="relative flex min-h-full flex-col bg-[#F6F8FB]">
      {/* Sticky Top App Bar */}
      <header className="sticky top-0 z-20 flex h-14 items-center justify-between bg-[#0F2744] px-3 text-white">
        <button
          type="button"
          onClick={() => onSelectTab('profile')}
          aria-label="Open citizen profile"
          className="flex h-11 w-11 items-center justify-center rounded-full hover:bg-white/10"
        >
          <span className="flex h-9 w-9 items-center justify-center rounded-full bg-[#1B3B63] text-xs font-bold text-white">
            {initials}
          </span>
        </button>

        <h1 className="truncate px-2 text-base font-semibold">{topBarTitle[activeTab]}</h1>

        <button
          type="button"
          onClick={() => onSelectTab('notifications')}
          aria-label="Open notifications"
          className="relative flex h-11 w-11 items-center justify-center rounded-lg hover:bg-white/10"
        >
          <Bell className="h-5 w-5" />
          {unreadCount > 0 && (
            <span className="absolute right-1.5 top-1.5 flex h-4 min-w-[16px] items-center justify-center rounded-full bg-[#B91C1C] px-1 text-[10px] font-bold text-white tabular-nums">
              {unreadCount}
            </span>
          )}
        </button>
      </header>

      {/* Scrollable Tab Content */}
      <div className="flex-1 overflow-y-auto pb-4">
        {activeTab === 'home' && (
          <div className="flex flex-col gap-5 px-4 py-4">
            {/* Welcome Card */}
            <section className="rounded-[18px] bg-[#0F2744] p-5 text-white">
              <div className="flex items-start justify-between gap-3">
                <div className="min-w-0">
                  <p className="text-xs font-medium text-[#DCE8F5]">{currentDateLabel}</p>
                  <h2 className="mt-1 truncate text-xl font-bold">Welcome, {user.fullName}</h2>
                </div>
                <button
                  type="button"
                  onClick={() => onSelectTab('profile')}
                  className="flex h-11 w-11 shrink-0 items-center justify-center rounded-full bg-[#1B3B63] text-sm font-bold text-white hover:bg-[#2B5B84]"
                >
                  {initials}
                </button>
              </div>
              <p className="mt-2.5 text-xs leading-relaxed text-[#DCE8F5]">
                Access municipal maintenance reporting, facility reservations, public notices, and
                your registered citizen account from one civic portal.
              </p>
            </section>

            {/* Dashboard Statistics */}
            <section>
              <h3 className="mb-2.5 text-base font-semibold text-[#102033]">Service Overview</h3>
              <div className="grid grid-cols-2 gap-2.5">
                {stats.map((metric) => (
                  <div
                    key={metric.id}
                    className="rounded-[16px] border border-[#E4EAF2] bg-white p-3.5 shadow-[0_1px_2px_rgba(16,32,51,0.03)]"
                  >
                    <p
                      className={`text-2xl font-bold tabular-nums ${
                        metric.active ? 'text-[#0F2744]' : 'text-[#516275]'
                      }`}
                    >
                      {metric.count}
                    </p>
                    <p className="mt-1 text-xs font-semibold leading-snug text-[#102033]">
                      {metric.label}
                    </p>
                    <p className="mt-1 text-[11px] text-[#738496]">{metric.hint}</p>
                  </div>
                ))}
              </div>
            </section>

            {/* Quick Service Access (All 8 Shortcuts) */}
            <section>
              <div className="mb-2.5 flex items-center justify-between">
                <h3 className="text-base font-semibold text-[#102033]">Quick Service Access</h3>
                <button
                  type="button"
                  onClick={() => onSelectTab('services')}
                  className="min-h-[36px] px-2 text-xs font-semibold text-[#2B5B84] hover:underline"
                >
                  All Services
                </button>
              </div>
              <div className="grid grid-cols-2 gap-2.5">
                {CITIZEN_SERVICE_SHORTCUTS.map((shortcut) => {
                  const IconComponent = shortcutIcon(shortcut.id);
                  return (
                    <button
                      key={shortcut.id}
                      type="button"
                      onClick={() => handleShortcutPress(shortcut)}
                      className="flex min-h-[124px] flex-col justify-between rounded-[16px] border border-[#E4EAF2] bg-white p-3.5 text-left transition-colors hover:border-[#2B5B84]"
                    >
                      <div className="flex w-full items-center justify-between">
                        <span
                          className={`flex h-9 w-9 items-center justify-center rounded-[10px] text-[#0F2744] ${
                            shortcut.isModuleImplemented ? 'bg-[#DCE8F5]' : 'bg-[#EEF4FB]'
                          }`}
                        >
                          <IconComponent className="h-4 w-4" />
                        </span>
                        <ChevronRight className="h-4 w-4 text-[#738496]" />
                      </div>
                      <div className="mt-2.5">
                        <p className="text-xs font-semibold leading-snug text-[#102033]">
                          {shortcut.title}
                        </p>
                        <p className="mt-1 line-clamp-2 text-[11px] leading-relaxed text-[#516275]">
                          {shortcut.shortDescription}
                        </p>
                      </div>
                      <p
                        className={`mt-2 text-[10px] font-medium ${
                          shortcut.isModuleImplemented ? 'text-[#2B5B84]' : 'text-[#738496]'
                        }`}
                      >
                        {shortcut.moduleReference}
                      </p>
                    </button>
                  );
                })}
              </div>
            </section>

            {/* Recent Activity */}
            <section>
              <div className="mb-2.5 flex items-center justify-between">
                <h3 className="text-base font-semibold text-[#102033]">Recent Activity</h3>
                <button
                  type="button"
                  onClick={() => onSelectTab('activity')}
                  className="min-h-[36px] px-2 text-xs font-semibold text-[#2B5B84] hover:underline"
                >
                  My Activity
                </button>
              </div>
              {recentActivity.length === 0 ? (
                <div className="flex items-start gap-2.5 rounded-[14px] bg-[#EEF4FB] p-3.5 text-[#0F2744]">
                  <History className="mt-0.5 h-4 w-4 shrink-0" />
                  <div>
                    <p className="text-xs font-semibold">No Municipal Activity Yet</p>
                    <p className="mt-0.5 text-xs">
                      Submitted requests, facility bookings, complaints, and account events will
                      appear here once recorded.
                    </p>
                  </div>
                </div>
              ) : (
                <div className="flex flex-col gap-2">
                  {recentActivity.slice(0, 4).map((item) => {
                    const isSecurity = item.type === 'Security Activity';
                    return (
                      <button
                        key={item.id}
                        type="button"
                        onClick={() => setSelectedActivity(item)}
                        className="flex min-h-[64px] w-full items-center gap-3 rounded-[14px] border border-[#E4EAF2] bg-white p-3.5 text-left hover:border-[#2B5B84]"
                      >
                        <span
                          className={`flex h-9 w-9 shrink-0 items-center justify-center rounded-[10px] ${
                            isSecurity
                              ? 'bg-[#FEF3C7] text-[#92400E]'
                              : 'bg-[#EEF4FB] text-[#0F2744]'
                          }`}
                        >
                          {isSecurity ? (
                            <ShieldAlert className="h-4 w-4" />
                          ) : (
                            <CheckCircle2 className="h-4 w-4" />
                          )}
                        </span>
                        <div className="min-w-0 flex-1">
                          <p className="truncate text-xs font-semibold text-[#102033]">
                            {item.title}
                          </p>
                          <p className="mt-0.5 truncate text-[11px] text-[#516275] tabular-nums">
                            {item.type} ·{' '}
                            {new Date(item.timestampEpochMillis).toLocaleString(undefined, {
                              month: 'short',
                              day: 'numeric',
                              hour: '2-digit',
                              minute: '2-digit'
                            })}
                          </p>
                          <p
                            className={`mt-0.5 text-[11px] font-semibold ${
                              isSecurity ? 'text-[#92400E]' : 'text-[#166534]'
                            }`}
                          >
                            Status: {item.statusLabel}
                          </p>
                        </div>
                        <ChevronRight className="h-4 w-4 shrink-0 text-[#738496]" />
                      </button>
                    );
                  })}
                </div>
              )}
            </section>

            {/* Public Announcements */}
            <section>
              <div className="mb-2.5 flex items-center justify-between">
                <h3 className="text-base font-semibold text-[#102033]">Public Announcements</h3>
                <button
                  type="button"
                  onClick={() => onNavigateToRoute('public_announcements')}
                  className="min-h-[36px] px-2 text-xs font-semibold text-[#2B5B84] hover:underline"
                >
                  View All
                </button>
              </div>
              <div className="mb-2.5 flex items-start gap-2.5 rounded-[12px] bg-[#EEF4FB] p-3 text-[#0F2744]">
                <Info className="mt-0.5 h-4 w-4 shrink-0" />
                <p className="text-[11px] leading-relaxed">
                  Local demonstration notices prepared for Module 6 integration.
                </p>
              </div>
              <div className="flex flex-col gap-2.5">
                {DEMO_ANNOUNCEMENTS.slice(0, 2).map((ann) => (
                  <button
                    key={ann.id}
                    type="button"
                    onClick={() => setSelectedAnnouncement(ann)}
                    className={`w-full rounded-[16px] border bg-white p-4 text-left transition-colors hover:border-[#2B5B84] ${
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
                    <p className="mt-1 text-xs leading-relaxed text-[#516275]">
                      {ann.shortDescription}
                    </p>
                    <p className="mt-2 text-[11px] text-[#738496]">
                      {ann.departmentSource} · Local Demo Notice
                    </p>
                  </button>
                ))}
              </div>
            </section>

            {/* Notification Preview */}
            <section>
              <div className="mb-2.5 flex items-center justify-between">
                <h3 className="text-base font-semibold text-[#102033]">
                  {unreadCount > 0 ? `Notifications (${unreadCount} Unread)` : 'Notifications'}
                </h3>
                <button
                  type="button"
                  onClick={() => onSelectTab('notifications')}
                  className="min-h-[36px] px-2 text-xs font-semibold text-[#2B5B84] hover:underline"
                >
                  Open Inbox
                </button>
              </div>
              <div className="flex flex-col gap-2">
                {notifications.slice(0, 2).map((item) => (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => {
                      onMarkNotificationRead(item.id);
                      onSelectTab('notifications');
                    }}
                    className={`flex w-full items-start gap-3 rounded-[14px] border p-3.5 text-left ${
                      item.isRead
                        ? 'border-[#E4EAF2] bg-white'
                        : 'border-[#2B5B84]/40 bg-[#EEF4FB]'
                    }`}
                  >
                    {item.isRead ? (
                      <MailOpen className="mt-0.5 h-4 w-4 shrink-0 text-[#738496]" />
                    ) : (
                      <Mail className="mt-0.5 h-4 w-4 shrink-0 text-[#0F2744]" />
                    )}
                    <div className="min-w-0 flex-1">
                      <div className="flex items-center justify-between gap-2">
                        <p className="truncate text-xs font-semibold text-[#102033]">
                          {item.title}
                        </p>
                        <span
                          className={`shrink-0 text-[11px] font-semibold ${
                            item.isRead ? 'text-[#738496]' : 'text-[#0F2744]'
                          }`}
                        >
                          {item.isRead ? 'Read' : 'Unread'}
                        </span>
                      </div>
                      <p className="mt-1 text-xs leading-relaxed text-[#516275]">
                        {item.shortMessage}
                      </p>
                      <p className="mt-1.5 text-[11px] text-[#738496]">
                        {item.dateTimeLabel} · {item.categoryLabel} · Local Demo
                      </p>
                    </div>
                  </button>
                ))}
              </div>
            </section>
          </div>
        )}

        {activeTab === 'services' && (
          <div className="flex flex-col gap-4 px-4 py-4">
            <div>
              <h2 className="text-lg font-bold text-[#102033]">Municipal Services Directory</h2>
              <p className="mt-1 text-xs leading-relaxed text-[#516275]">
                Select a service shortcut below. Services scheduled for upcoming batches open clearly
                identified module placeholders.
              </p>
            </div>

            <div className="flex items-start gap-2.5 rounded-[14px] bg-[#FEF3C7] p-3.5 text-[#92400E]">
              <Construction className="mt-0.5 h-4 w-4 shrink-0" />
              <p className="text-xs leading-relaxed">
                Account &amp; Identity (Module 1), Citizen Home (Batch 3), Maintenance Requests
                (Module 2), and Local Public Announcements are active. Facility booking, HR,
                complaints, documents, and projects follow in upcoming batches.
              </p>
            </div>

            {(['Core Service', 'Civic & Careers', 'Information'] as const).map((groupName) => (
              <div key={groupName}>
                <h3 className="mb-2 text-sm font-semibold text-[#0F2744]">{groupName}</h3>
                <div className="grid grid-cols-2 gap-2.5">
                  {CITIZEN_SERVICE_SHORTCUTS.filter((s) => s.categoryLabel === groupName).map(
                    (shortcut) => {
                      const IconComponent = shortcutIcon(shortcut.id);
                      return (
                        <button
                          key={shortcut.id}
                          type="button"
                          onClick={() => handleShortcutPress(shortcut)}
                          className="flex min-h-[120px] flex-col justify-between rounded-[16px] border border-[#E4EAF2] bg-white p-3.5 text-left hover:border-[#2B5B84]"
                        >
                          <div className="flex w-full items-center justify-between">
                            <span className="flex h-8 w-8 items-center justify-center rounded-[8px] bg-[#EEF4FB] text-[#0F2744]">
                              <IconComponent className="h-4 w-4" />
                            </span>
                            <ChevronRight className="h-4 w-4 text-[#738496]" />
                          </div>
                          <div className="mt-2">
                            <p className="text-xs font-semibold text-[#102033]">{shortcut.title}</p>
                            <p className="mt-1 line-clamp-2 text-[11px] text-[#516275]">
                              {shortcut.shortDescription}
                            </p>
                          </div>
                          <p className="mt-2 text-[10px] text-[#738496]">
                            {shortcut.moduleReference}
                          </p>
                        </button>
                      );
                    }
                  )}
                </div>
              </div>
            ))}
          </div>
        )}

        {activeTab === 'activity' && (
          <div className="flex flex-col gap-4 px-4 py-4">
            <div>
              <h2 className="text-lg font-bold text-[#102033]">My Activity</h2>
              <p className="mt-1 text-xs leading-relaxed text-[#516275]">
                Live local account &amp; security records plus empty states for upcoming service
                modules.
              </p>
            </div>

            <div className="flex flex-wrap gap-1.5">
              {(
                [
                  'ALL',
                  'Account Activity',
                  'Security Activity',
                  'Service Request',
                  'Facility Booking',
                  'Complaint & Appeal'
                ] as const
              ).map((filterKey) => {
                const selected = activityFilter === filterKey;
                return (
                  <button
                    key={filterKey}
                    type="button"
                    onClick={() => setActivityFilter(filterKey)}
                    className={`min-h-[36px] rounded-[8px] border px-2.5 text-xs font-medium ${
                      selected
                        ? 'border-[#0F2744] bg-[#0F2744] text-white'
                        : 'border-[#D5DEE9] bg-white text-[#516275]'
                    }`}
                  >
                    {filterKey === 'ALL' ? `All (${recentActivity.length})` : filterKey}
                  </button>
                );
              })}
            </div>

            {(() => {
              const filtered =
                activityFilter === 'ALL'
                  ? recentActivity
                  : recentActivity.filter((item) => item.type === activityFilter);

              if (filtered.length === 0) {
                return (
                  <div className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
                    <div className="flex items-start gap-2.5 text-[#0F2744]">
                      <History className="mt-0.5 h-4 w-4 shrink-0" />
                      <div>
                        <p className="text-xs font-semibold">Empty Activity State</p>
                        <p className="mt-1 text-xs leading-relaxed text-[#516275]">
                          {activityFilter === 'Service Request'
                            ? 'No maintenance requests recorded yet. Report a problem via Quick Service Access to track progress here.'
                            : activityFilter === 'Facility Booking'
                            ? 'No facility bookings recorded yet. Module 3 arrives in an upcoming batch.'
                            : activityFilter === 'Complaint & Appeal'
                            ? 'No complaints or appeals filed yet. Module 9 arrives in an upcoming batch.'
                            : 'No stored activity records match this filter.'}
                        </p>
                      </div>
                    </div>
                  </div>
                );
              }

              return (
                <div className="flex flex-col gap-2">
                  {filtered.map((item) => (
                    <button
                      key={item.id}
                      type="button"
                      onClick={() => setSelectedActivity(item)}
                      className="flex min-h-[64px] w-full items-center gap-3 rounded-[14px] border border-[#E4EAF2] bg-white p-3.5 text-left hover:border-[#2B5B84]"
                    >
                      <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-[10px] bg-[#EEF4FB] text-[#0F2744]">
                        {item.type === 'Security Activity' ? (
                          <ShieldAlert className="h-4 w-4 text-[#92400E]" />
                        ) : (
                          <CheckCircle2 className="h-4 w-4" />
                        )}
                      </span>
                      <div className="min-w-0 flex-1">
                        <p className="truncate text-xs font-semibold text-[#102033]">{item.title}</p>
                        <p className="mt-0.5 truncate text-[11px] text-[#516275] tabular-nums">
                          {item.type} ·{' '}
                          {new Date(item.timestampEpochMillis).toLocaleString(undefined, {
                            month: 'short',
                            day: 'numeric',
                            hour: '2-digit',
                            minute: '2-digit'
                          })}
                        </p>
                        <p className="mt-0.5 text-[11px] font-semibold text-[#166534]">
                          Status: {item.statusLabel}
                        </p>
                      </div>
                      <ChevronRight className="h-4 w-4 shrink-0 text-[#738496]" />
                    </button>
                  ))}
                </div>
              );
            })()}
          </div>
        )}

        {activeTab === 'notifications' && (
          <div className="flex flex-col gap-4 px-4 py-4">
            <div>
              <h2 className="text-lg font-bold text-[#102033]">Notifications</h2>
              <p className="mt-1 text-xs leading-relaxed text-[#516275]">
                Local demonstration alerts structured to connect directly to Module 6.
              </p>
            </div>

            <div className="flex items-center justify-between gap-2">
              <div className="flex gap-1.5">
                <button
                  type="button"
                  onClick={() => setUnreadOnly(false)}
                  className={`min-h-[36px] rounded-[8px] border px-3 text-xs font-medium ${
                    !unreadOnly
                      ? 'border-[#0F2744] bg-[#0F2744] text-white'
                      : 'border-[#D5DEE9] bg-white text-[#516275]'
                  }`}
                >
                  All ({notifications.length})
                </button>
                <button
                  type="button"
                  onClick={() => setUnreadOnly(true)}
                  className={`min-h-[36px] rounded-[8px] border px-3 text-xs font-medium ${
                    unreadOnly
                      ? 'border-[#0F2744] bg-[#0F2744] text-white'
                      : 'border-[#D5DEE9] bg-white text-[#516275]'
                  }`}
                >
                  Unread ({unreadCount})
                </button>
              </div>
              {unreadCount > 0 && (
                <button
                  type="button"
                  onClick={onMarkAllNotificationsRead}
                  className="min-h-[36px] px-2 text-xs font-semibold text-[#2B5B84] hover:underline"
                >
                  Mark all read
                </button>
              )}
            </div>

            <div className="flex flex-col gap-2">
              {(unreadOnly ? notifications.filter((n) => !n.isRead) : notifications).map((item) => (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => onMarkNotificationRead(item.id)}
                  className={`flex w-full items-start gap-3 rounded-[14px] border p-3.5 text-left ${
                    item.isRead
                      ? 'border-[#E4EAF2] bg-white'
                      : 'border-[#2B5B84]/40 bg-[#EEF4FB]'
                  }`}
                >
                  {item.isRead ? (
                    <MailOpen className="mt-0.5 h-4 w-4 shrink-0 text-[#738496]" />
                  ) : (
                    <Mail className="mt-0.5 h-4 w-4 shrink-0 text-[#0F2744]" />
                  )}
                  <div className="min-w-0 flex-1">
                    <div className="flex items-center justify-between gap-2">
                      <p className="truncate text-xs font-semibold text-[#102033]">{item.title}</p>
                      <span
                        className={`shrink-0 text-[11px] font-semibold ${
                          item.isRead ? 'text-[#738496]' : 'text-[#0F2744]'
                        }`}
                      >
                        {item.isRead ? 'Read' : 'Unread'}
                      </span>
                    </div>
                    <p className="mt-1 text-xs leading-relaxed text-[#516275]">
                      {item.shortMessage}
                    </p>
                    <p className="mt-1.5 text-[11px] text-[#738496]">
                      {item.dateTimeLabel} · {item.categoryLabel} · Local Demo
                    </p>
                  </div>
                </button>
              ))}
            </div>

            <button
              type="button"
              onClick={() => onNavigateToRoute('public_announcements')}
              className="min-h-[44px] rounded-[12px] border border-[#0F2744] bg-white px-4 text-xs font-semibold text-[#0F2744] hover:bg-[#EEF4FB]"
            >
              Browse Public Announcements
            </button>
          </div>
        )}

        {activeTab === 'profile' && (
          <ProfileView
            user={user}
            onBack={() => onSelectTab('home')}
            onSaveProfile={onSaveProfile}
            showTopBar={false}
            onOpenAccountSettings={() => onNavigateToRoute('citizen_account_settings')}
            onSignOut={onSignOut}
          />
        )}
      </div>

      {/* Bottom Navigation Bar (5 Destinations) */}
      <nav
        aria-label="Citizen portal navigation"
        className="sticky bottom-0 z-20 grid grid-cols-5 border-t border-[#D5DEE9] bg-white px-1 py-1"
      >
        {(
          [
            { id: 'home', label: 'Home', Icon: Home },
            { id: 'services', label: 'Services', Icon: LayoutGrid },
            { id: 'activity', label: 'My Activity', Icon: ListChecks },
            { id: 'notifications', label: 'Notifications', Icon: Bell },
            { id: 'profile', label: 'Profile', Icon: User }
          ] as const
        ).map(({ id, label, Icon }) => {
          const selected = activeTab === id;
          return (
            <button
              key={id}
              type="button"
              onClick={() => onSelectTab(id)}
              className="relative flex min-h-[52px] flex-col items-center justify-center gap-0.5 rounded-[10px] px-1 text-center"
            >
              <span
                className={`relative flex h-7 w-12 items-center justify-center rounded-full transition-colors ${
                  selected ? 'bg-[#DCE8F5] text-[#0F2744]' : 'text-[#738496]'
                }`}
              >
                <Icon className="h-4 w-4" />
                {id === 'notifications' && unreadCount > 0 && (
                  <span className="absolute right-2 top-0.5 flex h-3.5 min-w-[14px] items-center justify-center rounded-full bg-[#B91C1C] px-1 text-[9px] font-bold text-white tabular-nums">
                    {unreadCount}
                  </span>
                )}
              </span>
              <span
                className={`max-w-full truncate text-[10px] font-medium ${
                  selected ? 'text-[#0F2744] font-semibold' : 'text-[#738496]'
                }`}
              >
                {label}
              </span>
            </button>
          );
        })}
      </nav>

      {/* Activity Detail Modal */}
      {selectedActivity && (
        <div className="absolute inset-0 z-40 flex items-center justify-center bg-[#091A2E]/60 p-4">
          <div className="w-full max-w-[340px] rounded-[18px] bg-white p-5 shadow-xl">
            <div className="flex items-start justify-between gap-2">
              <h4 className="text-base font-bold text-[#102033]">{selectedActivity.title}</h4>
              <button
                type="button"
                onClick={() => setSelectedActivity(null)}
                className="flex h-8 w-8 items-center justify-center rounded-lg text-[#516275] hover:bg-[#F6F8FB]"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
            <p className="mt-2 text-xs font-semibold text-[#0F2744]">
              {selectedActivity.type} · Status: {selectedActivity.statusLabel}
            </p>
            <p className="mt-1 text-[11px] text-[#738496] tabular-nums">
              {new Date(selectedActivity.timestampEpochMillis).toLocaleString()}
            </p>
            <p className="mt-3 text-xs leading-relaxed text-[#516275]">
              {selectedActivity.summary}
            </p>
            <div className="mt-4 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setSelectedActivity(null)}
                className="min-h-[40px] rounded-[10px] px-3 text-xs font-semibold text-[#516275] hover:bg-[#F6F8FB]"
              >
                Close
              </button>
              {selectedActivity.actionLabel && (
                <button
                  type="button"
                  onClick={() => {
                    const tab = selectedActivity.targetTab;
                    const route = selectedActivity.targetRoute;
                    const maintenanceId = selectedActivity.maintenanceRequestId;
                    setSelectedActivity(null);
                    if (maintenanceId !== undefined) {
                      onOpenMaintenanceRequestDetail(maintenanceId);
                    } else if (tab) {
                      onSelectTab(tab);
                    } else if (route) {
                      onNavigateToRoute(route);
                    }
                  }}
                  className="min-h-[40px] rounded-[10px] bg-[#0F2744] px-3.5 text-xs font-semibold text-white hover:bg-[#1B3B63]"
                >
                  {selectedActivity.actionLabel}
                </button>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Announcement Detail Modal */}
      {selectedAnnouncement && (
        <div className="absolute inset-0 z-40 flex items-center justify-center bg-[#091A2E]/60 p-4">
          <div className="w-full max-w-[340px] rounded-[18px] bg-white p-5 shadow-xl">
            <h4 className="text-base font-bold text-[#102033]">{selectedAnnouncement.title}</h4>
            <p className="mt-1.5 text-xs font-semibold text-[#0F2744]">
              {selectedAnnouncement.category} · {selectedAnnouncement.publishedDateLabel}
            </p>
            <p className="mt-3 text-xs leading-relaxed text-[#516275]">
              {selectedAnnouncement.fullBody}
            </p>
            <p className="mt-2.5 text-[11px] text-[#738496]">
              Source: {selectedAnnouncement.departmentSource} (Local Demo)
            </p>
            <div className="mt-4 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setSelectedAnnouncement(null)}
                className="min-h-[40px] rounded-[10px] px-3 text-xs font-semibold text-[#516275] hover:bg-[#F6F8FB]"
              >
                Close
              </button>
              <button
                type="button"
                onClick={() => {
                  setSelectedAnnouncement(null);
                  onNavigateToRoute('public_announcements');
                }}
                className="min-h-[40px] rounded-[10px] bg-[#0F2744] px-3.5 text-xs font-semibold text-white hover:bg-[#1B3B63]"
              >
                All Announcements
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
