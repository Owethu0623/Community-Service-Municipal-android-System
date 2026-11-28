import React, { useMemo, useState } from 'react';
import {
  ArrowRightLeft,
  Bell,
  Camera,
  CheckCircle2,
  ClipboardCheck,
  HardHat,
  LogOut,
  MapPin,
  Package,
  PauseCircle,
  Play,
  Plus,
  Search,
  Trash2
} from 'lucide-react';
import {
  AuthenticatedUser,
  COMPLETION_CHECKLIST_SEED,
  EVIDENCE_TYPE_LABELS,
  EvidenceType,
  HOLD_REASON_LABELS,
  HoldReason,
  MAINTENANCE_CATEGORIES_SEED,
  MaintenanceRequestRecord,
  OperationalNotificationRecord,
  REASSIGNMENT_REASON_LABELS,
  ReassignmentReason,
  TechnicianJobFilter,
  WORK_NOTE_CATEGORY_LABELS,
  WorkNoteCategory
} from '../../types';
import {
  MaintenancePriorityBadge,
  MaintenanceStatusBadge,
  formatBytesReadable
} from '../maintenance/maintenanceUi';
import {
  EvidenceGalleryPanel,
  FeedbackBanner,
  OperationsHeader,
  OperationalRequestSummaryCard,
  RoleAccessDeniedView,
  SlaStatusChip,
  StagedEvidenceDraft,
  WorkflowActionResponse,
  readSelectedImageFiles
} from './operationsUi';

const TECH_FILTER_LABELS: Record<TechnicianJobFilter, string> = {
  ALL: 'All Jobs',
  NEW_ASSIGNMENTS: 'New assignments',
  ACKNOWLEDGED_JOBS: 'Acknowledged jobs',
  IN_PROGRESS_JOBS: 'In-progress jobs',
  ON_HOLD_JOBS: 'On-hold jobs',
  COMPLETED_JOBS: 'Completed jobs'
};

export function matchesTechnicianFilter(
  req: MaintenanceRequestRecord,
  filter: TechnicianJobFilter
): boolean {
  switch (filter) {
    case 'ALL':
      return true;
    case 'NEW_ASSIGNMENTS':
      return req.currentStatus === 'ASSIGNED';
    case 'ACKNOWLEDGED_JOBS':
      return req.currentStatus === 'ACKNOWLEDGED';
    case 'IN_PROGRESS_JOBS':
      return (
        req.currentStatus === 'IN_PROGRESS' ||
        req.currentStatus === 'RETURNED_FOR_REWORK' ||
        req.currentStatus === 'COMPLETION_SUBMITTED' ||
        req.currentStatus === 'VERIFICATION_REQUIRED'
      );
    case 'ON_HOLD_JOBS':
      return req.currentStatus === 'ON_HOLD';
    case 'COMPLETED_JOBS':
      return req.currentStatus === 'COMPLETED' || req.currentStatus === 'CLOSED';
  }
}

interface TechnicianDashboardProps {
  currentUser: AuthenticatedUser | null;
  assignedRequests: MaintenanceRequestRecord[];
  notifications: OperationalNotificationRecord[];
  onOpenAssignedJobs: (initialFilter?: TechnicianJobFilter) => void;
  onOpenJobDetail: (requestId: number) => void;
  onMarkNotificationRead: (notificationId: number) => void;
  onMarkAllNotificationsRead: () => void;
  onOpenProfile: () => void;
  onSignOut: () => void;
  onGoToLogin: () => void;
  onBack: () => void;
}

export const TechnicianDashboardView: React.FC<TechnicianDashboardProps> = ({
  currentUser,
  assignedRequests,
  notifications,
  onOpenAssignedJobs,
  onOpenJobDetail,
  onMarkNotificationRead,
  onMarkAllNotificationsRead,
  onOpenProfile,
  onSignOut,
  onGoToLogin,
  onBack
}) => {
  if (!currentUser || currentUser.primaryRole.roleCode !== 'TECHNICIAN') {
    return (
      <RoleAccessDeniedView
        title="Technician Dashboard"
        requiredRoles={['TECHNICIAN']}
        currentRoleLabel={currentUser?.primaryRole.displayName ?? null}
        onBack={onBack}
        onGoToLogin={onGoToLogin}
      />
    );
  }

  const unreadAlerts = notifications.filter((n) => !n.isRead);
  const kpis: Array<{ label: string; count: number; filter: TechnicianJobFilter; accent: string }> =
    [
      {
        label: 'Total Assigned',
        count: assignedRequests.length,
        filter: 'ALL',
        accent: '#0F2744'
      },
      {
        label: 'New Assignments',
        count: assignedRequests.filter((r) => matchesTechnicianFilter(r, 'NEW_ASSIGNMENTS')).length,
        filter: 'NEW_ASSIGNMENTS',
        accent: '#2B5B84'
      },
      {
        label: 'Acknowledged',
        count: assignedRequests.filter((r) => matchesTechnicianFilter(r, 'ACKNOWLEDGED_JOBS'))
          .length,
        filter: 'ACKNOWLEDGED_JOBS',
        accent: '#0F2744'
      },
      {
        label: 'In Progress / Rework',
        count: assignedRequests.filter((r) => matchesTechnicianFilter(r, 'IN_PROGRESS_JOBS'))
          .length,
        filter: 'IN_PROGRESS_JOBS',
        accent: '#1B3B63'
      },
      {
        label: 'On Hold',
        count: assignedRequests.filter((r) => matchesTechnicianFilter(r, 'ON_HOLD_JOBS')).length,
        filter: 'ON_HOLD_JOBS',
        accent: '#92400E'
      },
      {
        label: 'Completed Jobs',
        count: assignedRequests.filter((r) => matchesTechnicianFilter(r, 'COMPLETED_JOBS')).length,
        filter: 'COMPLETED_JOBS',
        accent: '#166534'
      }
    ];

  return (
    <div className="flex min-h-full flex-col bg-[#F6F8FB]">
      <OperationsHeader
        title="Technician Dashboard"
        subtitle={`${currentUser.fullName} · Field Execution`}
        rightAction={
          <div className="flex items-center gap-1">
            <button
              type="button"
              onClick={onOpenProfile}
              className="rounded-lg px-2.5 py-1.5 text-xs font-semibold text-white hover:bg-white/10"
            >
              Profile
            </button>
            <button
              type="button"
              onClick={onSignOut}
              aria-label="Sign out"
              className="flex h-9 w-9 items-center justify-center rounded-lg text-white hover:bg-white/10"
            >
              <LogOut className="h-4 w-4" />
            </button>
          </div>
        }
      />

      <div className="flex flex-col gap-4 px-4 py-4">
        <section className="rounded-[16px] bg-[#0F2744] p-4 text-white">
          <p className="text-[11px] font-medium text-[#DCE8F5]">
            Module 2 · Field Maintenance Execution
          </p>
          <h2 className="mt-1 text-base font-bold">Welcome, {currentUser.firstName}</h2>
          <p className="mt-1 text-xs leading-relaxed text-[#DCE8F5]">
            Acknowledge dispatched jobs, update field progress, log work notes and materials, attach
            before-and-after evidence, and submit completions for verification.
          </p>
          <button
            type="button"
            onClick={() => onOpenAssignedJobs('ALL')}
            className="mt-3 inline-flex min-h-[38px] items-center gap-1.5 rounded-[10px] bg-white px-3.5 text-xs font-semibold text-[#0F2744] hover:bg-[#EEF4FB]"
          >
            <HardHat className="h-3.5 w-3.5" />
            <span>Open My Assigned Jobs ({assignedRequests.length})</span>
          </button>
        </section>

        {/* Operational Notifications */}
        <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-1.5 text-xs font-bold text-[#0F2744]">
              <Bell className="h-4 w-4" />
              <span>Operational Alerts ({unreadAlerts.length} unread)</span>
            </div>
            {unreadAlerts.length > 0 && (
              <button
                type="button"
                onClick={onMarkAllNotificationsRead}
                className="text-[11px] font-semibold text-[#2B5B84] hover:underline"
              >
                Mark all read
              </button>
            )}
          </div>
          {notifications.length === 0 ? (
            <p className="mt-1.5 text-xs text-[#516275]">
              No dispatch or rework alerts received yet.
            </p>
          ) : (
            <div className="mt-2.5 flex flex-col gap-2">
              {notifications.slice(0, 5).map((n) => (
                <button
                  key={n.notificationId}
                  type="button"
                  onClick={() => {
                    onMarkNotificationRead(n.notificationId);
                    if (n.maintenanceRequestId) {
                      onOpenJobDetail(n.maintenanceRequestId);
                    }
                  }}
                  className={`rounded-[10px] border p-2.5 text-left text-xs ${
                    n.isRead
                      ? 'border-[#E4EAF2] bg-[#F6F8FB] text-[#516275]'
                      : n.notificationType === 'REWORK_REQUIRED'
                      ? 'border-[#FCA5A5] bg-[#FEF2F2] text-[#991B1B]'
                      : 'border-[#BFDBFE] bg-[#EEF4FB] text-[#0F2744]'
                  }`}
                >
                  <p className="font-bold">{n.title}</p>
                  <p className="mt-0.5 leading-relaxed">{n.message}</p>
                </button>
              ))}
            </div>
          )}
        </section>

        {/* KPIs */}
        <section>
          <h3 className="mb-2 text-xs font-bold uppercase tracking-wider text-[#516275]">
            Work Order Summary
          </h3>
          <div className="grid grid-cols-2 gap-2">
            {kpis.map((kpi) => (
              <button
                key={kpi.filter}
                type="button"
                onClick={() => onOpenAssignedJobs(kpi.filter)}
                className="flex flex-col rounded-[14px] border border-[#E4EAF2] bg-white p-3 text-left transition-colors hover:border-[#2B5B84]"
              >
                <span className="text-xl font-bold tabular-nums" style={{ color: kpi.accent }}>
                  {kpi.count}
                </span>
                <span className="mt-0.5 text-[11px] font-semibold text-[#516275]">
                  {kpi.label}
                </span>
              </button>
            ))}
          </div>
        </section>

        {/* Active Jobs Preview */}
        <section>
          <div className="mb-2 flex items-center justify-between">
            <h3 className="text-xs font-bold uppercase tracking-wider text-[#516275]">
              Active Work Orders
            </h3>
            <button
              type="button"
              onClick={() => onOpenAssignedJobs('ALL')}
              className="text-xs font-semibold text-[#2B5B84] hover:underline"
            >
              View All
            </button>
          </div>
          {assignedRequests.length === 0 ? (
            <div className="rounded-[14px] border border-[#E4EAF2] bg-white p-4 text-xs text-[#516275]">
              No maintenance jobs are currently assigned to your account.
            </div>
          ) : (
            <div className="flex flex-col gap-2.5">
              {assignedRequests.slice(0, 5).map((req) => (
                <OperationalRequestSummaryCard
                  key={req.requestId}
                  request={req}
                  onClick={() => onOpenJobDetail(req.requestId)}
                />
              ))}
            </div>
          )}
        </section>
      </div>
    </div>
  );
};

interface TechnicianAssignedJobsProps {
  currentUser: AuthenticatedUser | null;
  assignedRequests: MaintenanceRequestRecord[];
  initialFilter: TechnicianJobFilter;
  onBack: () => void;
  onOpenJobDetail: (requestId: number) => void;
  onGoToLogin: () => void;
}

export const TechnicianAssignedJobsView: React.FC<TechnicianAssignedJobsProps> = ({
  currentUser,
  assignedRequests,
  initialFilter,
  onBack,
  onOpenJobDetail,
  onGoToLogin
}) => {
  const [filter, setFilter] = useState<TechnicianJobFilter>(initialFilter);
  const [searchQuery, setSearchQuery] = useState('');

  const filtered = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return assignedRequests.filter((req) => {
      if (!matchesTechnicianFilter(req, filter)) return false;
      if (q) {
        const hay = `${req.requestReference} ${req.title} ${req.location.streetName} ${req.location.suburbOrArea}`.toLowerCase();
        if (!hay.includes(q)) return false;
      }
      return true;
    });
  }, [assignedRequests, filter, searchQuery]);

  if (!currentUser || currentUser.primaryRole.roleCode !== 'TECHNICIAN') {
    return (
      <RoleAccessDeniedView
        title="My Assigned Jobs"
        requiredRoles={['TECHNICIAN']}
        currentRoleLabel={currentUser?.primaryRole.displayName ?? null}
        onBack={onBack}
        onGoToLogin={onGoToLogin}
      />
    );
  }

  return (
    <div className="flex min-h-full flex-col bg-[#F6F8FB]">
      <OperationsHeader
        title="My Assigned Jobs"
        subtitle={`${filtered.length} of ${assignedRequests.length} jobs`}
        onBack={onBack}
      />

      <div className="flex flex-col gap-3 px-4 py-4">
        <div className="relative flex items-center">
          <Search className="pointer-events-none absolute left-3 h-4 w-4 text-[#516275]" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Search reference, title, or street..."
            className="min-h-[42px] w-full rounded-[12px] border border-[#D5DEE9] bg-white pl-9 pr-3 text-xs focus:border-[#0F2744] focus:outline-none"
          />
        </div>

        <div className="flex gap-1.5 overflow-x-auto pb-1">
          {(Object.keys(TECH_FILTER_LABELS) as TechnicianJobFilter[]).map((key) => {
            const active = filter === key;
            return (
              <button
                key={key}
                type="button"
                onClick={() => setFilter(key)}
                className={`shrink-0 rounded-[9px] border px-3 py-1.5 text-xs font-semibold transition-colors ${
                  active
                    ? 'border-[#0F2744] bg-[#0F2744] text-white'
                    : 'border-[#D5DEE9] bg-white text-[#516275]'
                }`}
              >
                {TECH_FILTER_LABELS[key]}
              </button>
            );
          })}
        </div>

        {filtered.length === 0 ? (
          <div className="rounded-[14px] border border-[#E4EAF2] bg-white p-4 text-xs text-[#516275]">
            No assigned jobs in the "{TECH_FILTER_LABELS[filter]}" category.
          </div>
        ) : (
          <div className="flex flex-col gap-2.5">
            {filtered.map((req) => (
              <OperationalRequestSummaryCard
                key={req.requestId}
                request={req}
                onClick={() => onOpenJobDetail(req.requestId)}
              />
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

interface TechnicianJobDetailProps {
  currentUser: AuthenticatedUser | null;
  request: MaintenanceRequestRecord | null;
  onBack: () => void;
  onAcknowledgeJob: (requestId: number, notes: string) => WorkflowActionResponse;
  onStartOrResumeJob: (requestId: number) => WorkflowActionResponse;
  onLogProgress: (input: {
    requestId: number;
    progressDescription: string;
    percentageCompleted: number;
    isCitizenVisible: boolean;
  }) => WorkflowActionResponse;
  onPlaceOnHold: (input: {
    requestId: number;
    holdReason: HoldReason;
    explanation: string;
  }) => WorkflowActionResponse;
  onRequestReassignment: (input: {
    requestId: number;
    reasonCategory: ReassignmentReason;
    explanation: string;
  }) => WorkflowActionResponse;
  onAddWorkNote: (input: {
    requestId: number;
    category: WorkNoteCategory;
    noteText: string;
  }) => WorkflowActionResponse;
  onRecordMaterial: (input: {
    requestId: number;
    materialDescription: string;
    quantity: number;
    unitOfMeasurement: string;
    inventoryItemCode: string;
    notes: string;
  }) => WorkflowActionResponse;
  onUploadEvidence: (input: {
    requestId: number;
    evidenceType: EvidenceType;
    drafts: StagedEvidenceDraft[];
    isCitizenExposed: boolean;
  }) => WorkflowActionResponse;
  onSubmitCompletion: (input: {
    requestId: number;
    workCompletedDescription: string;
    outstandingIssues: string;
    technicianComments: string;
    checklistAnswers: Array<{ checklistItemId: number; isChecked: boolean; remarks: string }>;
    afterWorkPhotos: StagedEvidenceDraft[];
  }) => WorkflowActionResponse;
  onGoToLogin: () => void;
}

export const TechnicianJobDetailView: React.FC<TechnicianJobDetailProps> = ({
  currentUser,
  request,
  onBack,
  onAcknowledgeJob,
  onStartOrResumeJob,
  onLogProgress,
  onPlaceOnHold,
  onRequestReassignment,
  onAddWorkNote,
  onRecordMaterial,
  onUploadEvidence,
  onSubmitCompletion,
  onGoToLogin
}) => {
  const [ackNotes, setAckNotes] = useState('');
  const [progressDesc, setProgressDesc] = useState('');
  const [progressPct, setProgressPct] = useState(50);
  const [progressPublic, setProgressPublic] = useState(true);

  const [holdReason, setHoldReason] = useState<HoldReason>('AWAITING_PARTS');
  const [holdExplanation, setHoldExplanation] = useState('');

  const [reassignReason, setReassignReason] = useState<ReassignmentReason>('MISSING_EQUIPMENT');
  const [reassignExplanation, setReassignExplanation] = useState('');

  const [noteCategory, setNoteCategory] = useState<WorkNoteCategory>('WORK_PERFORMED');
  const [noteText, setNoteText] = useState('');

  const [matDesc, setMatDesc] = useState('');
  const [matQty, setMatQty] = useState('1');
  const [matUnit, setMatUnit] = useState('units');
  const [matCode, setMatCode] = useState('');
  const [matNotes, setMatNotes] = useState('');

  const [evidenceType, setEvidenceType] = useState<EvidenceType>('BEFORE_WORK');
  const [evidenceCitizenExposed, setEvidenceCitizenExposed] = useState(false);

  const [completionDesc, setCompletionDesc] = useState('');
  const [outstandingIssues, setOutstandingIssues] = useState('');
  const [techComments, setTechComments] = useState('');
  const [checkedItems, setCheckedItems] = useState<Record<number, boolean>>({});
  const [completionPhotos, setCompletionPhotos] = useState<StagedEvidenceDraft[]>([]);

  const [successMsg, setSuccessMsg] = useState<string | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  if (!currentUser || currentUser.primaryRole.roleCode !== 'TECHNICIAN') {
    return (
      <RoleAccessDeniedView
        title="Technician Job Execution"
        requiredRoles={['TECHNICIAN']}
        currentRoleLabel={currentUser?.primaryRole.displayName ?? null}
        onBack={onBack}
        onGoToLogin={onGoToLogin}
      />
    );
  }

  if (!request || request.assignedTechnicianUserId !== currentUser.userId) {
    return (
      <div className="flex min-h-full flex-col bg-[#F6F8FB]">
        <OperationsHeader title="Job Unavailable" onBack={onBack} />
        <div className="p-4">
          <FeedbackBanner error="This job could not be found under your active technician assignments." />
        </div>
      </div>
    );
  }

  const category = MAINTENANCE_CATEGORIES_SEED.find((c) => c.categoryId === request.categoryId);
  const existingAfterPhotos = (request.evidence ?? []).filter(
    (e) => e.evidenceType === 'AFTER_WORK'
  );
  const latestVerification =
    request.verifications && request.verifications.length > 0
      ? request.verifications[request.verifications.length - 1]
      : null;

  const canExecuteWork =
    request.currentStatus === 'IN_PROGRESS' || request.currentStatus === 'RETURNED_FOR_REWORK';
  const canStartOrResume =
    request.currentStatus === 'ACKNOWLEDGED' ||
    request.currentStatus === 'ON_HOLD' ||
    request.currentStatus === 'RETURNED_FOR_REWORK';

  const applyResult = (res: WorkflowActionResponse, onOk?: () => void) => {
    setSuccessMsg(null);
    setErrorMsg(null);
    if (res.ok) {
      setSuccessMsg(res.message || 'Saved.');
      onOk?.();
    } else {
      setErrorMsg(res.error || 'Operation failed.');
    }
  };

  return (
    <div className="flex min-h-full flex-col bg-[#F6F8FB]">
      <OperationsHeader
        title={request.requestReference}
        subtitle="Technician Field Job Detail"
        onBack={onBack}
      />

      <div className="flex flex-col gap-3.5 px-4 py-4">
        <FeedbackBanner success={successMsg} error={errorMsg} />

        {/* Rework Alert if returned */}
        {request.currentStatus === 'RETURNED_FOR_REWORK' && latestVerification && (
          <section className="rounded-[14px] border border-[#FCA5A5] bg-[#FEF2F2] p-3.5 text-xs text-[#991B1B]">
            <p className="font-bold">Supervisor Returned Work for Rework</p>
            <p className="mt-1">
              {latestVerification.verificationComments || 'Review supervisor feedback and resubmit.'}
            </p>
          </section>
        )}

        {/* Job Summary */}
        <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
          <div className="flex items-center justify-between gap-2">
            <span className="font-mono-code rounded-[6px] bg-[#EEF4FB] px-2 py-0.5 text-xs font-bold text-[#0F2744]">
              {request.requestReference}
            </span>
            <MaintenanceStatusBadge status={request.currentStatus} />
          </div>
          <h2 className="mt-2 text-base font-bold text-[#102033]">{request.title}</h2>
          <p className="mt-1 text-xs leading-relaxed text-[#516275]">{request.description}</p>
          <div className="mt-2 flex flex-wrap gap-1.5">
            <span className="rounded-[6px] bg-[#EDF1F7] px-2 py-0.5 text-[11px] font-semibold text-[#0F2744]">
              {category?.name ?? 'Municipal Service'}
            </span>
            {request.currentPriority && (
              <MaintenancePriorityBadge priority={request.currentPriority} />
            )}
            <SlaStatusChip request={request} />
          </div>
          <div className="mt-3 rounded-[10px] bg-[#F6F8FB] p-2.5 text-xs text-[#516275]">
            <p className="flex items-center gap-1 font-semibold text-[#102033]">
              <MapPin className="h-3.5 w-3.5 text-[#0F2744]" />
              <span>
                {request.location.streetName}, {request.location.suburbOrArea}
                {request.location.municipalWard ? ` (${request.location.municipalWard})` : ''}
              </span>
            </p>
            <p className="mt-0.5">{request.location.locationDescription}</p>
            {request.location.additionalInstructions && (
              <p className="mt-0.5 text-[#0F2744]">
                Access: {request.location.additionalInstructions}
              </p>
            )}
          </div>
        </section>

        {/* Lifecycle Quick Actions */}
        {request.currentStatus === 'ASSIGNED' && (
          <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
            <h3 className="text-sm font-bold text-[#0F2744]">Acknowledge Assignment</h3>
            <input
              type="text"
              value={ackNotes}
              onChange={(e) => setAckNotes(e.target.value)}
              placeholder="Optional acknowledgement note..."
              className="mt-2 min-h-[38px] w-full rounded-[10px] border border-[#D5DEE9] px-3 text-xs"
            />
            <button
              type="button"
              onClick={() =>
                applyResult(onAcknowledgeJob(request.requestId, ackNotes), () => setAckNotes(''))
              }
              className="mt-2.5 inline-flex min-h-[42px] w-full items-center justify-center gap-1.5 rounded-[10px] bg-[#0F2744] text-xs font-semibold text-white hover:bg-[#1B3B63]"
            >
              <CheckCircle2 className="h-4 w-4" />
              <span>Acknowledge Job</span>
            </button>
          </section>
        )}

        {canStartOrResume && (
          <button
            type="button"
            onClick={() => applyResult(onStartOrResumeJob(request.requestId))}
            className="inline-flex min-h-[44px] w-full items-center justify-center gap-2 rounded-[12px] bg-[#0F2744] text-xs font-semibold text-white hover:bg-[#1B3B63]"
          >
            <Play className="h-4 w-4" />
            <span>
              {request.currentStatus === 'ON_HOLD'
                ? 'Resume Work (In Progress)'
                : request.currentStatus === 'RETURNED_FOR_REWORK'
                ? 'Start Rework (In Progress)'
                : 'Start Field Work'}
            </span>
          </button>
        )}

        {/* Progress Update */}
        {canExecuteWork && (
          <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
            <h3 className="text-sm font-bold text-[#0F2744]">Progress Update</h3>
            <div className="mt-2 flex items-center justify-between text-xs text-[#516275]">
              <span>Completion Estimate</span>
              <strong className="text-[#0F2744] tabular-nums">{progressPct}%</strong>
            </div>
            <input
              type="range"
              min={0}
              max={100}
              step={5}
              value={progressPct}
              onChange={(e) => setProgressPct(Number(e.target.value))}
              className="mt-1 w-full accent-[#0F2744]"
            />
            <textarea
              rows={2}
              value={progressDesc}
              onChange={(e) => setProgressDesc(e.target.value)}
              placeholder="Describe current work progress..."
              className="mt-2 w-full rounded-[10px] border border-[#D5DEE9] p-2.5 text-xs"
            />
            <label className="mt-2 flex items-center gap-2 text-xs text-[#102033]">
              <input
                type="checkbox"
                checked={progressPublic}
                onChange={(e) => setProgressPublic(e.target.checked)}
                className="h-4 w-4 accent-[#0F2744]"
              />
              <span>Visible on citizen timeline</span>
            </label>
            <button
              type="button"
              onClick={() =>
                applyResult(
                  onLogProgress({
                    requestId: request.requestId,
                    progressDescription: progressDesc,
                    percentageCompleted: progressPct,
                    isCitizenVisible: progressPublic
                  }),
                  () => setProgressDesc('')
                )
              }
              className="mt-2.5 min-h-[40px] w-full rounded-[10px] border border-[#0F2744] bg-white text-xs font-semibold text-[#0F2744] hover:bg-[#EEF4FB]"
            >
              Log Progress Update
            </button>
          </section>
        )}

        {/* Place on Hold */}
        {(canExecuteWork || request.currentStatus === 'ACKNOWLEDGED') && (
          <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
            <div className="flex items-center gap-1.5 text-sm font-bold text-[#92400E]">
              <PauseCircle className="h-4 w-4" />
              <span>Place Job On Hold</span>
            </div>
            <select
              value={holdReason}
              onChange={(e) => setHoldReason(e.target.value as HoldReason)}
              className="mt-2 min-h-[38px] w-full rounded-[10px] border border-[#D5DEE9] bg-white px-2.5 text-xs"
            >
              {(Object.keys(HOLD_REASON_LABELS) as HoldReason[]).map((hr) => (
                <option key={hr} value={hr}>
                  {HOLD_REASON_LABELS[hr]}
                </option>
              ))}
            </select>
            <input
              type="text"
              value={holdExplanation}
              onChange={(e) => setHoldExplanation(e.target.value)}
              placeholder="Explain why job is placed on hold..."
              className="mt-2 min-h-[38px] w-full rounded-[10px] border border-[#D5DEE9] px-3 text-xs"
            />
            <button
              type="button"
              onClick={() =>
                applyResult(
                  onPlaceOnHold({
                    requestId: request.requestId,
                    holdReason,
                    explanation: holdExplanation
                  }),
                  () => setHoldExplanation('')
                )
              }
              className="mt-2 min-h-[38px] w-full rounded-[10px] border border-[#92400E] bg-[#FEF3C7]/40 text-xs font-semibold text-[#92400E]"
            >
              Place On Hold
            </button>
          </section>
        )}

        {/* Work Notes (Internal) */}
        <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
          <h3 className="text-sm font-bold text-[#0F2744]">
            Work Notes ({request.workNotes?.length ?? 0}) — Internal Only
          </h3>
          {(request.workNotes?.length ?? 0) > 0 && (
            <div className="mt-2 flex flex-col gap-1.5 text-xs">
              {request.workNotes?.map((wn) => (
                <div key={wn.workNoteId} className="rounded-[8px] bg-[#F6F8FB] p-2">
                  <p className="font-semibold text-[#0F2744]">
                    {WORK_NOTE_CATEGORY_LABELS[wn.noteCategory]}
                  </p>
                  <p className="text-[#102033]">{wn.noteText}</p>
                </div>
              ))}
            </div>
          )}
          <div className="mt-2.5 flex flex-col gap-2">
            <select
              value={noteCategory}
              onChange={(e) => setNoteCategory(e.target.value as WorkNoteCategory)}
              className="min-h-[38px] rounded-[10px] border border-[#D5DEE9] bg-white px-2.5 text-xs"
            >
              {(Object.keys(WORK_NOTE_CATEGORY_LABELS) as WorkNoteCategory[]).map((cat) => (
                <option key={cat} value={cat}>
                  {WORK_NOTE_CATEGORY_LABELS[cat]}
                </option>
              ))}
            </select>
            <textarea
              rows={2}
              value={noteText}
              onChange={(e) => setNoteText(e.target.value)}
              placeholder="Record technical observations or repairs performed..."
              className="w-full rounded-[10px] border border-[#D5DEE9] p-2.5 text-xs"
            />
            <button
              type="button"
              onClick={() =>
                applyResult(
                  onAddWorkNote({
                    requestId: request.requestId,
                    category: noteCategory,
                    noteText
                  }),
                  () => setNoteText('')
                )
              }
              className="inline-flex min-h-[38px] items-center justify-center gap-1 rounded-[10px] border border-[#0F2744] text-xs font-semibold text-[#0F2744]"
            >
              <Plus className="h-3.5 w-3.5" />
              <span>Add Work Note</span>
            </button>
          </div>
        </section>

        {/* Materials Used */}
        <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
          <div className="flex items-center gap-1.5 text-sm font-bold text-[#0F2744]">
            <Package className="h-4 w-4" />
            <span>Materials Used ({request.materials?.length ?? 0})</span>
          </div>
          {(request.materials?.length ?? 0) > 0 && (
            <div className="mt-2 flex flex-col gap-1.5 text-xs">
              {request.materials?.map((mat) => (
                <div key={mat.materialUsageId} className="rounded-[8px] bg-[#F6F8FB] p-2">
                  <p className="font-semibold text-[#102033]">
                    {mat.materialDescription} — {mat.quantity} {mat.unitOfMeasurement}
                    {mat.inventoryItemCode ? ` (${mat.inventoryItemCode})` : ''}
                  </p>
                  {mat.notes && <p className="text-[#516275]">{mat.notes}</p>}
                </div>
              ))}
            </div>
          )}
          <div className="mt-2.5 flex flex-col gap-2">
            <input
              type="text"
              value={matDesc}
              onChange={(e) => setMatDesc(e.target.value)}
              placeholder="Material description (e.g. PVC Coupling 50mm)"
              className="min-h-[38px] rounded-[10px] border border-[#D5DEE9] px-3 text-xs"
            />
            <div className="grid grid-cols-3 gap-2">
              <input
                type="number"
                step="0.5"
                min="0.1"
                value={matQty}
                onChange={(e) => setMatQty(e.target.value)}
                placeholder="Qty"
                className="min-h-[38px] rounded-[10px] border border-[#D5DEE9] px-2.5 text-xs"
              />
              <input
                type="text"
                value={matUnit}
                onChange={(e) => setMatUnit(e.target.value)}
                placeholder="Unit"
                className="min-h-[38px] rounded-[10px] border border-[#D5DEE9] px-2.5 text-xs"
              />
              <input
                type="text"
                value={matCode}
                onChange={(e) => setMatCode(e.target.value)}
                placeholder="Stock code (opt)"
                className="min-h-[38px] rounded-[10px] border border-[#D5DEE9] px-2.5 text-xs"
              />
            </div>
            <input
              type="text"
              value={matNotes}
              onChange={(e) => setMatNotes(e.target.value)}
              placeholder="Optional material remarks..."
              className="min-h-[38px] rounded-[10px] border border-[#D5DEE9] px-3 text-xs"
            />
            <button
              type="button"
              onClick={() => {
                const qtyNum = Number(matQty);
                applyResult(
                  onRecordMaterial({
                    requestId: request.requestId,
                    materialDescription: matDesc,
                    quantity: Number.isFinite(qtyNum) ? qtyNum : 0,
                    unitOfMeasurement: matUnit,
                    inventoryItemCode: matCode,
                    notes: matNotes
                  }),
                  () => {
                    setMatDesc('');
                    setMatCode('');
                    setMatNotes('');
                  }
                );
              }}
              className="min-h-[38px] rounded-[10px] border border-[#0F2744] text-xs font-semibold text-[#0F2744]"
            >
              Record Material Usage
            </button>
          </div>
        </section>

        {/* Photographic Evidence Upload */}
        <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
          <div className="flex items-center gap-1.5 text-sm font-bold text-[#0F2744]">
            <Camera className="h-4 w-4" />
            <span>Upload Before / During / After Photos</span>
          </div>
          <div className="mt-2 grid grid-cols-3 gap-1.5">
            {(['BEFORE_WORK', 'DURING_WORK', 'AFTER_WORK'] as EvidenceType[]).map((et) => (
              <button
                key={et}
                type="button"
                onClick={() => setEvidenceType(et)}
                className={`min-h-[36px] rounded-[8px] border text-[11px] font-semibold ${
                  evidenceType === et
                    ? 'border-[#0F2744] bg-[#0F2744] text-white'
                    : 'border-[#D5DEE9] bg-white text-[#516275]'
                }`}
              >
                {EVIDENCE_TYPE_LABELS[et]}
              </button>
            ))}
          </div>
          <label className="mt-2 flex items-center gap-2 text-xs text-[#102033]">
            <input
              type="checkbox"
              checked={evidenceCitizenExposed}
              onChange={(e) => setEvidenceCitizenExposed(e.target.checked)}
              className="h-4 w-4 accent-[#0F2744]"
            />
            <span>Expose photo to citizen portal (uncheck for internal-only)</span>
          </label>
          <label className="mt-2.5 flex min-h-[42px] cursor-pointer items-center justify-center gap-2 rounded-[10px] border border-dashed border-[#2B5B84] bg-[#EEF4FB] px-3 text-xs font-semibold text-[#0F2744] hover:bg-[#DCE8F5]">
            <Camera className="h-4 w-4" />
            <span>Select {EVIDENCE_TYPE_LABELS[evidenceType]} Image(s) (max 5 MB)</span>
            <input
              type="file"
              accept="image/jpeg,image/png,image/webp"
              multiple
              className="hidden"
              onChange={async (e) => {
                const { drafts, errors } = await readSelectedImageFiles(e.target.files);
                e.target.value = '';
                if (errors.length > 0) {
                  setErrorMsg(errors.join(' '));
                  return;
                }
                if (drafts.length > 0) {
                  applyResult(
                    onUploadEvidence({
                      requestId: request.requestId,
                      evidenceType,
                      drafts,
                      isCitizenExposed: evidenceCitizenExposed
                    })
                  );
                }
              }}
            />
          </label>
        </section>

        <EvidenceGalleryPanel evidence={request.evidence ?? []} />

        {/* Request Reassignment */}
        {request.currentStatus !== 'COMPLETED' && request.currentStatus !== 'CLOSED' && (
          <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
            <div className="flex items-center gap-1.5 text-sm font-bold text-[#0F2744]">
              <ArrowRightLeft className="h-4 w-4" />
              <span>Request Reassignment (Requires Supervisor/Admin Approval)</span>
            </div>
            <select
              value={reassignReason}
              onChange={(e) => setReassignReason(e.target.value as ReassignmentReason)}
              className="mt-2 min-h-[38px] w-full rounded-[10px] border border-[#D5DEE9] bg-white px-2.5 text-xs"
            >
              {(Object.keys(REASSIGNMENT_REASON_LABELS) as ReassignmentReason[]).map((rr) => (
                <option key={rr} value={rr}>
                  {REASSIGNMENT_REASON_LABELS[rr]}
                </option>
              ))}
            </select>
            <input
              type="text"
              value={reassignExplanation}
              onChange={(e) => setReassignExplanation(e.target.value)}
              placeholder="Explain why job needs reassignment..."
              className="mt-2 min-h-[38px] w-full rounded-[10px] border border-[#D5DEE9] px-3 text-xs"
            />
            <button
              type="button"
              onClick={() =>
                applyResult(
                  onRequestReassignment({
                    requestId: request.requestId,
                    reasonCategory: reassignReason,
                    explanation: reassignExplanation
                  }),
                  () => setReassignExplanation('')
                )
              }
              className="mt-2 min-h-[38px] w-full rounded-[10px] border border-[#0F2744] text-xs font-semibold text-[#0F2744]"
            >
              Submit Reassignment Request
            </button>
          </section>
        )}

        {/* Completion Submission + Mandatory Checklist */}
        {canExecuteWork && (
          <section className="rounded-[16px] border border-[#0F2744] bg-white p-4">
            <div className="flex items-center gap-1.5 text-sm font-bold text-[#0F2744]">
              <ClipboardCheck className="h-4 w-4" />
              <span>Submit Completion for Verification</span>
            </div>
            <p className="mt-1 text-xs text-[#516275]">
              All mandatory checklist items and at least one After-Work photograph are required.
            </p>

            <div className="mt-3 flex flex-col gap-2">
              {COMPLETION_CHECKLIST_SEED.map((item) => (
                <label
                  key={item.checklistItemId}
                  className="flex items-start gap-2 rounded-[10px] border border-[#E4EAF2] bg-[#F6F8FB] p-2.5 text-xs"
                >
                  <input
                    type="checkbox"
                    checked={Boolean(checkedItems[item.checklistItemId])}
                    onChange={(e) =>
                      setCheckedItems((prev) => ({
                        ...prev,
                        [item.checklistItemId]: e.target.checked
                      }))
                    }
                    className="mt-0.5 h-4 w-4 shrink-0 accent-[#0F2744]"
                  />
                  <div>
                    <p className="font-semibold text-[#102033]">
                      {item.title} {item.isMandatory ? '*' : ''}
                    </p>
                    <p className="text-[11px] text-[#516275]">{item.description}</p>
                  </div>
                </label>
              ))}
            </div>

            <textarea
              rows={3}
              value={completionDesc}
              onChange={(e) => setCompletionDesc(e.target.value)}
              placeholder="Summary of repair work completed (min 10 chars)..."
              className="mt-3 w-full rounded-[10px] border border-[#D5DEE9] p-2.5 text-xs"
            />
            <input
              type="text"
              value={outstandingIssues}
              onChange={(e) => setOutstandingIssues(e.target.value)}
              placeholder="Outstanding follow-up issues (optional)..."
              className="mt-2 min-h-[38px] w-full rounded-[10px] border border-[#D5DEE9] px-3 text-xs"
            />
            <input
              type="text"
              value={techComments}
              onChange={(e) => setTechComments(e.target.value)}
              placeholder="Technician closing comments (optional)..."
              className="mt-2 min-h-[38px] w-full rounded-[10px] border border-[#D5DEE9] px-3 text-xs"
            />

            <div className="mt-3 rounded-[10px] bg-[#EEF4FB] p-3 text-xs">
              <p className="font-semibold text-[#0F2744]">
                After-Work Evidence: {existingAfterPhotos.length + completionPhotos.length}{' '}
                attached
              </p>
              <label className="mt-2 inline-flex min-h-[36px] cursor-pointer items-center gap-1.5 rounded-[8px] border border-[#0F2744] bg-white px-3 text-[11px] font-semibold text-[#0F2744]">
                <Camera className="h-3.5 w-3.5" />
                <span>Attach After-Work Photo</span>
                <input
                  type="file"
                  accept="image/jpeg,image/png,image/webp"
                  multiple
                  className="hidden"
                  onChange={async (e) => {
                    const { drafts, errors } = await readSelectedImageFiles(e.target.files);
                    e.target.value = '';
                    if (errors.length > 0) setErrorMsg(errors.join(' '));
                    if (drafts.length > 0) setCompletionPhotos((prev) => [...prev, ...drafts]);
                  }}
                />
              </label>
              {completionPhotos.length > 0 && (
                <div className="mt-2 flex flex-col gap-1">
                  {completionPhotos.map((p) => (
                    <div
                      key={p.draftId}
                      className="flex items-center justify-between rounded bg-white px-2 py-1 text-[11px]"
                    >
                      <span className="truncate">
                        {p.fileName} ({formatBytesReadable(p.fileSizeBytes)})
                      </span>
                      <button
                        type="button"
                        onClick={() =>
                          setCompletionPhotos((prev) =>
                            prev.filter((item) => item.draftId !== p.draftId)
                          )
                        }
                        className="text-[#B91C1C]"
                      >
                        <Trash2 className="h-3.5 w-3.5" />
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </div>

            <button
              type="button"
              onClick={() =>
                applyResult(
                  onSubmitCompletion({
                    requestId: request.requestId,
                    workCompletedDescription: completionDesc,
                    outstandingIssues,
                    technicianComments: techComments,
                    checklistAnswers: COMPLETION_CHECKLIST_SEED.map((item) => ({
                      checklistItemId: item.checklistItemId,
                      isChecked: Boolean(checkedItems[item.checklistItemId]),
                      remarks: ''
                    })),
                    afterWorkPhotos: completionPhotos
                  }),
                  () => {
                    setCompletionDesc('');
                    setOutstandingIssues('');
                    setTechComments('');
                    setCompletionPhotos([]);
                  }
                )
              }
              className="mt-3 min-h-[44px] w-full rounded-[12px] bg-[#0F2744] text-xs font-semibold text-white hover:bg-[#1B3B63]"
            >
              Submit Completion for Verification
            </button>
          </section>
        )}
      </div>
    </div>
  );
};
