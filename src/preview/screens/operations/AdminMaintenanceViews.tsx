import React, { useMemo, useState } from 'react';
import {
  ClipboardList,
  Filter,
  HardHat,
  LogOut,
  MapPin,
  Search,
  UserCheck,
  Users
} from 'lucide-react';
import {
  AdminRequestFilter,
  AuthenticatedUser,
  DepartmentRecord,
  LocalDemoUserRecord,
  MAINTENANCE_CATEGORIES_SEED,
  MAINTENANCE_STATUS_META,
  MUNICIPAL_WARDS,
  MaintenancePriority,
  MaintenanceRequestRecord,
  REVIEW_DECISION_LABELS,
  ReviewDecision,
  TechnicianDirectoryEntry
} from '../../types';
import { MaintenancePriorityBadge, MaintenanceStatusBadge } from '../maintenance/maintenanceUi';
import {
  EvidenceGalleryPanel,
  FeedbackBanner,
  OperationsHeader,
  OperationalRequestSummaryCard,
  RoleAccessDeniedView,
  SlaStatusChip,
  WorkflowActionResponse,
  isRequestOverdue
} from './operationsUi';

const ADMIN_FILTER_LABELS: Record<AdminRequestFilter, string> = {
  ALL: 'All Requests',
  NEWLY_SUBMITTED: 'Newly Submitted',
  AWAITING_REVIEW: 'Awaiting Review',
  APPROVED: 'Approved',
  ASSIGNED: 'Assigned',
  IN_PROGRESS: 'In Progress',
  ON_HOLD: 'On Hold',
  AWAITING_VERIFICATION: 'Awaiting Verification',
  COMPLETED: 'Completed',
  OVERDUE: 'Overdue',
  REJECTED_OR_CANCELLED: 'Rejected / Cancelled'
};

export function matchesAdminFilter(
  req: MaintenanceRequestRecord,
  filter: AdminRequestFilter
): boolean {
  switch (filter) {
    case 'ALL':
      return true;
    case 'NEWLY_SUBMITTED':
      return req.currentStatus === 'SUBMITTED';
    case 'AWAITING_REVIEW':
      return (
        req.currentStatus === 'SUBMITTED' ||
        req.currentStatus === 'UNDER_REVIEW' ||
        req.currentStatus === 'INFORMATION_REQUIRED'
      );
    case 'APPROVED':
      return req.currentStatus === 'APPROVED' || req.currentStatus === 'PLANNING';
    case 'ASSIGNED':
      return req.currentStatus === 'ASSIGNED' || req.currentStatus === 'ACKNOWLEDGED';
    case 'IN_PROGRESS':
      return (
        req.currentStatus === 'IN_PROGRESS' || req.currentStatus === 'RETURNED_FOR_REWORK'
      );
    case 'ON_HOLD':
      return req.currentStatus === 'ON_HOLD';
    case 'AWAITING_VERIFICATION':
      return (
        req.currentStatus === 'COMPLETION_SUBMITTED' ||
        req.currentStatus === 'VERIFICATION_REQUIRED'
      );
    case 'COMPLETED':
      return req.currentStatus === 'COMPLETED' || req.currentStatus === 'CLOSED';
    case 'OVERDUE':
      return isRequestOverdue(req);
    case 'REJECTED_OR_CANCELLED':
      return req.currentStatus === 'REJECTED' || req.currentStatus === 'CANCELLED';
  }
}

interface AdminDashboardProps {
  currentUser: AuthenticatedUser | null;
  requests: MaintenanceRequestRecord[];
  technicians: TechnicianDirectoryEntry[];
  onOpenRequestManagement: (initialFilter?: AdminRequestFilter) => void;
  onOpenRequestDetail: (requestId: number) => void;
  onOpenTechnicianManagement: () => void;
  onOpenProfile: () => void;
  onSignOut: () => void;
  onGoToLogin: () => void;
  onBack: () => void;
}

export const AdminMaintenanceDashboardView: React.FC<AdminDashboardProps> = ({
  currentUser,
  requests,
  technicians,
  onOpenRequestManagement,
  onOpenRequestDetail,
  onOpenTechnicianManagement,
  onOpenProfile,
  onSignOut,
  onGoToLogin,
  onBack
}) => {
  if (!currentUser || currentUser.primaryRole.roleCode !== 'ADMINISTRATOR') {
    return (
      <RoleAccessDeniedView
        title="Administrator Maintenance Dashboard"
        requiredRoles={['ADMINISTRATOR']}
        currentRoleLabel={currentUser?.primaryRole.displayName ?? null}
        onBack={onBack}
        onGoToLogin={onGoToLogin}
      />
    );
  }

  const kpis: Array<{ label: string; count: number; filter: AdminRequestFilter; accent: string }> = [
    { label: 'Total Requests', count: requests.length, filter: 'ALL', accent: '#0F2744' },
    {
      label: 'Newly Submitted',
      count: requests.filter((r) => matchesAdminFilter(r, 'NEWLY_SUBMITTED')).length,
      filter: 'NEWLY_SUBMITTED',
      accent: '#2B5B84'
    },
    {
      label: 'Awaiting Review',
      count: requests.filter((r) => matchesAdminFilter(r, 'AWAITING_REVIEW')).length,
      filter: 'AWAITING_REVIEW',
      accent: '#92400E'
    },
    {
      label: 'Approved',
      count: requests.filter((r) => matchesAdminFilter(r, 'APPROVED')).length,
      filter: 'APPROVED',
      accent: '#0F2744'
    },
    {
      label: 'Assigned',
      count: requests.filter((r) => matchesAdminFilter(r, 'ASSIGNED')).length,
      filter: 'ASSIGNED',
      accent: '#2B5B84'
    },
    {
      label: 'In Progress',
      count: requests.filter((r) => matchesAdminFilter(r, 'IN_PROGRESS')).length,
      filter: 'IN_PROGRESS',
      accent: '#1B3B63'
    },
    {
      label: 'On Hold',
      count: requests.filter((r) => matchesAdminFilter(r, 'ON_HOLD')).length,
      filter: 'ON_HOLD',
      accent: '#92400E'
    },
    {
      label: 'Awaiting Verify',
      count: requests.filter((r) => matchesAdminFilter(r, 'AWAITING_VERIFICATION')).length,
      filter: 'AWAITING_VERIFICATION',
      accent: '#2B5B84'
    },
    {
      label: 'Completed',
      count: requests.filter((r) => matchesAdminFilter(r, 'COMPLETED')).length,
      filter: 'COMPLETED',
      accent: '#166534'
    },
    {
      label: 'Overdue (SLA)',
      count: requests.filter((r) => matchesAdminFilter(r, 'OVERDUE')).length,
      filter: 'OVERDUE',
      accent: '#B91C1C'
    }
  ];

  const pendingReassignmentsCount = requests.reduce(
    (sum, r) =>
      sum +
      (r.reassignmentRequests?.filter((rr) => rr.requestStatus === 'PENDING').length ?? 0),
    0
  );
  const eligibleTechsCount = technicians.filter((t) => t.isEligibleForAssignment).length;
  const triageQueue = requests
    .filter(
      (r) =>
        matchesAdminFilter(r, 'AWAITING_REVIEW') ||
        matchesAdminFilter(r, 'APPROVED') ||
        isRequestOverdue(r)
    )
    .slice(0, 6);

  return (
    <div className="flex min-h-full flex-col bg-[#F6F8FB]">
      <OperationsHeader
        title="Administrator Maintenance"
        subtitle={`${currentUser.fullName} · Intake & Dispatch`}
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
            Module 2 · Municipal Maintenance Administration
          </p>
          <h2 className="mt-1 text-base font-bold">
            Welcome, {currentUser.firstName}
          </h2>
          <p className="mt-1 text-xs leading-relaxed text-[#DCE8F5]">
            Review citizen submissions, set priorities &amp; SLAs, route tickets to departments,
            and dispatch field technicians.
          </p>
          <div className="mt-3 flex flex-wrap gap-2">
            <button
              type="button"
              onClick={() => onOpenRequestManagement('ALL')}
              className="inline-flex min-h-[38px] items-center gap-1.5 rounded-[10px] bg-white px-3 text-xs font-semibold text-[#0F2744] hover:bg-[#EEF4FB]"
            >
              <ClipboardList className="h-3.5 w-3.5" />
              <span>Open Request Queue</span>
            </button>
            <button
              type="button"
              onClick={onOpenTechnicianManagement}
              className="inline-flex min-h-[38px] items-center gap-1.5 rounded-[10px] border border-white/30 bg-white/10 px-3 text-xs font-semibold text-white hover:bg-white/20"
            >
              <Users className="h-3.5 w-3.5" />
              <span>
                Technicians ({eligibleTechsCount}/{technicians.length})
                {pendingReassignmentsCount > 0 ? ` · ${pendingReassignmentsCount} Reassign` : ''}
              </span>
            </button>
          </div>
        </section>

        <section>
          <h3 className="mb-2 text-xs font-bold uppercase tracking-wider text-[#516275]">
            Operational KPIs (Tap to Filter Queue)
          </h3>
          <div className="grid grid-cols-2 gap-2">
            {kpis.map((kpi) => (
              <button
                key={kpi.filter}
                type="button"
                onClick={() => onOpenRequestManagement(kpi.filter)}
                className="flex flex-col rounded-[14px] border border-[#E4EAF2] bg-white p-3 text-left transition-colors hover:border-[#2B5B84]"
              >
                <span
                  className="text-xl font-bold tabular-nums"
                  style={{ color: kpi.accent }}
                >
                  {kpi.count}
                </span>
                <span className="mt-0.5 text-[11px] font-semibold text-[#516275]">
                  {kpi.label}
                </span>
              </button>
            ))}
          </div>
        </section>

        <section>
          <div className="mb-2 flex items-center justify-between">
            <h3 className="text-xs font-bold uppercase tracking-wider text-[#516275]">
              Priority Intake &amp; Dispatch Queue
            </h3>
            <button
              type="button"
              onClick={() => onOpenRequestManagement('AWAITING_REVIEW')}
              className="text-xs font-semibold text-[#2B5B84] hover:underline"
            >
              View All
            </button>
          </div>
          {triageQueue.length === 0 ? (
            <div className="rounded-[14px] border border-[#E4EAF2] bg-white p-4 text-xs text-[#516275]">
              {requests.length === 0
                ? 'No citizen maintenance requests submitted yet. Sign in as a Citizen to submit a request, then triage it here.'
                : 'No tickets currently awaiting intake review or overdue.'}
            </div>
          ) : (
            <div className="flex flex-col gap-2.5">
              {triageQueue.map((req) => (
                <OperationalRequestSummaryCard
                  key={req.requestId}
                  request={req}
                  onClick={() => onOpenRequestDetail(req.requestId)}
                />
              ))}
            </div>
          )}
        </section>
      </div>
    </div>
  );
};

interface AdminRequestManagementProps {
  currentUser: AuthenticatedUser | null;
  requests: MaintenanceRequestRecord[];
  departments: DepartmentRecord[];
  initialFilter: AdminRequestFilter;
  onBack: () => void;
  onOpenRequestDetail: (requestId: number) => void;
  onGoToLogin: () => void;
}

export const AdminRequestManagementView: React.FC<AdminRequestManagementProps> = ({
  currentUser,
  requests,
  departments,
  initialFilter,
  onBack,
  onOpenRequestDetail,
  onGoToLogin
}) => {
  const [filter, setFilter] = useState<AdminRequestFilter>(initialFilter);
  const [searchQuery, setSearchQuery] = useState('');
  const [priorityFilter, setPriorityFilter] = useState<MaintenancePriority | 'ALL'>('ALL');
  const [categoryFilter, setCategoryFilter] = useState<number | 'ALL'>('ALL');
  const [departmentFilter, setDepartmentFilter] = useState<number | 'ALL'>('ALL');
  const [wardFilter, setWardFilter] = useState<string>('ALL');

  const filteredRequests = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return requests.filter((req) => {
      if (!matchesAdminFilter(req, filter)) return false;
      if (priorityFilter !== 'ALL' && req.currentPriority !== priorityFilter) return false;
      if (categoryFilter !== 'ALL' && req.categoryId !== categoryFilter) return false;
      if (departmentFilter !== 'ALL' && req.assignedDepartmentId !== departmentFilter) return false;
      if (wardFilter !== 'ALL' && req.location.municipalWard !== wardFilter) return false;
      if (q) {
        const hay = `${req.requestReference} ${req.title} ${req.location.streetName} ${req.location.suburbOrArea}`.toLowerCase();
        if (!hay.includes(q)) return false;
      }
      return true;
    });
  }, [requests, filter, searchQuery, priorityFilter, categoryFilter, departmentFilter, wardFilter]);

  if (!currentUser || currentUser.primaryRole.roleCode !== 'ADMINISTRATOR') {
    return (
      <RoleAccessDeniedView
        title="Request Management Queue"
        requiredRoles={['ADMINISTRATOR']}
        currentRoleLabel={currentUser?.primaryRole.displayName ?? null}
        onBack={onBack}
        onGoToLogin={onGoToLogin}
      />
    );
  }

  return (
    <div className="flex min-h-full flex-col bg-[#F6F8FB]">
      <OperationsHeader
        title="Request Management"
        subtitle={`${filteredRequests.length} of ${requests.length} tickets`}
        onBack={onBack}
      />

      <div className="flex flex-col gap-3 px-4 py-4">
        <div className="relative flex items-center">
          <Search className="pointer-events-none absolute left-3 h-4 w-4 text-[#516275]" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Search reference, title, street, or suburb..."
            className="min-h-[42px] w-full rounded-[12px] border border-[#D5DEE9] bg-white pl-9 pr-3 text-xs text-[#102033] focus:border-[#0F2744] focus:outline-none"
          />
        </div>

        <div className="flex gap-1.5 overflow-x-auto pb-1">
          {(Object.keys(ADMIN_FILTER_LABELS) as AdminRequestFilter[]).map((key) => {
            const active = filter === key;
            return (
              <button
                key={key}
                type="button"
                onClick={() => setFilter(key)}
                className={`shrink-0 rounded-[9px] border px-3 py-1.5 text-xs font-semibold transition-colors ${
                  active
                    ? 'border-[#0F2744] bg-[#0F2744] text-white'
                    : 'border-[#D5DEE9] bg-white text-[#516275] hover:border-[#2B5B84]'
                }`}
              >
                {ADMIN_FILTER_LABELS[key]}
              </button>
            );
          })}
        </div>

        <div className="rounded-[14px] border border-[#E4EAF2] bg-white p-3">
          <div className="mb-2 flex items-center gap-1.5 text-[11px] font-semibold text-[#0F2744]">
            <Filter className="h-3.5 w-3.5" />
            <span>Additional Filters</span>
          </div>
          <div className="grid grid-cols-2 gap-2">
            <select
              value={priorityFilter}
              onChange={(e) => setPriorityFilter(e.target.value as MaintenancePriority | 'ALL')}
              className="min-h-[36px] rounded-[8px] border border-[#D5DEE9] bg-white px-2 text-xs text-[#102033]"
            >
              <option value="ALL">All Priorities</option>
              <option value="URGENT">Urgent</option>
              <option value="HIGH">High</option>
              <option value="MEDIUM">Medium</option>
              <option value="LOW">Low</option>
            </select>
            <select
              value={categoryFilter}
              onChange={(e) =>
                setCategoryFilter(e.target.value === 'ALL' ? 'ALL' : Number(e.target.value))
              }
              className="min-h-[36px] rounded-[8px] border border-[#D5DEE9] bg-white px-2 text-xs text-[#102033]"
            >
              <option value="ALL">All Categories</option>
              {MAINTENANCE_CATEGORIES_SEED.map((c) => (
                <option key={c.categoryId} value={c.categoryId}>
                  {c.name}
                </option>
              ))}
            </select>
            <select
              value={departmentFilter}
              onChange={(e) =>
                setDepartmentFilter(e.target.value === 'ALL' ? 'ALL' : Number(e.target.value))
              }
              className="min-h-[36px] rounded-[8px] border border-[#D5DEE9] bg-white px-2 text-xs text-[#102033]"
            >
              <option value="ALL">All Departments</option>
              {departments.map((d) => (
                <option key={d.departmentId} value={d.departmentId}>
                  {d.name}
                </option>
              ))}
            </select>
            <select
              value={wardFilter}
              onChange={(e) => setWardFilter(e.target.value)}
              className="min-h-[36px] rounded-[8px] border border-[#D5DEE9] bg-white px-2 text-xs text-[#102033]"
            >
              <option value="ALL">All Wards</option>
              {MUNICIPAL_WARDS.map((w) => (
                <option key={w} value={w}>
                  {w}
                </option>
              ))}
            </select>
          </div>
        </div>

        {filteredRequests.length === 0 ? (
          <div className="rounded-[14px] border border-[#E4EAF2] bg-white p-4 text-xs text-[#516275]">
            No maintenance requests match the active filters.
          </div>
        ) : (
          <div className="flex flex-col gap-2.5">
            {filteredRequests.map((req) => (
              <OperationalRequestSummaryCard
                key={req.requestId}
                request={req}
                onClick={() => onOpenRequestDetail(req.requestId)}
              />
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

interface AdminRequestDetailProps {
  currentUser: AuthenticatedUser | null;
  request: MaintenanceRequestRecord | null;
  allRequests: MaintenanceRequestRecord[];
  localAccounts: LocalDemoUserRecord[];
  departments: DepartmentRecord[];
  technicians: TechnicianDirectoryEntry[];
  onBack: () => void;
  onOpenTechnicianManagement: () => void;
  onReviewRequest: (input: {
    requestId: number;
    decision: ReviewDecision;
    citizenFacingExplanation: string;
    internalNotes: string;
    duplicateOfRequestId: number | null;
  }) => WorkflowActionResponse;
  onAssignPriority: (input: {
    requestId: number;
    newPriority: MaintenancePriority;
    reason: string;
    slaHours: number | null;
  }) => WorkflowActionResponse;
  onAssignDepartment: (input: {
    requestId: number;
    departmentId: number;
    reason: string;
  }) => WorkflowActionResponse;
  onAssignTechnician: (input: {
    requestId: number;
    technicianUserId: number;
    notes: string;
  }) => WorkflowActionResponse;
  onGoToLogin: () => void;
}

export const AdminRequestDetailView: React.FC<AdminRequestDetailProps> = ({
  currentUser,
  request,
  allRequests,
  localAccounts,
  departments,
  technicians,
  onBack,
  onOpenTechnicianManagement,
  onReviewRequest,
  onAssignPriority,
  onAssignDepartment,
  onAssignTechnician,
  onGoToLogin
}) => {
  const [reviewDecision, setReviewDecision] = useState<ReviewDecision>('APPROVE');
  const [citizenExplanation, setCitizenExplanation] = useState('');
  const [internalReviewNotes, setInternalReviewNotes] = useState('');
  const [duplicateTargetId, setDuplicateTargetId] = useState<number | ''>('');

  const [selectedPriority, setSelectedPriority] = useState<MaintenancePriority>(
    request?.currentPriority ?? 'MEDIUM'
  );
  const [priorityReason, setPriorityReason] = useState('');
  const [slaHours, setSlaHours] = useState<number | null>(24);

  const [selectedDeptId, setSelectedDeptId] = useState<number>(
    request?.assignedDepartmentId ?? departments[0]?.departmentId ?? 1
  );
  const [deptReason, setDeptReason] = useState('');

  const [selectedTechId, setSelectedTechId] = useState<number | ''>(
    request?.assignedTechnicianUserId ?? ''
  );
  const [assignNotes, setAssignNotes] = useState('');

  const [successMsg, setSuccessMsg] = useState<string | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  if (!currentUser || currentUser.primaryRole.roleCode !== 'ADMINISTRATOR') {
    return (
      <RoleAccessDeniedView
        title="Operational Request Detail"
        requiredRoles={['ADMINISTRATOR']}
        currentRoleLabel={currentUser?.primaryRole.displayName ?? null}
        onBack={onBack}
        onGoToLogin={onGoToLogin}
      />
    );
  }

  if (!request) {
    return (
      <div className="flex min-h-full flex-col bg-[#F6F8FB]">
        <OperationsHeader title="Request Not Found" onBack={onBack} />
        <div className="p-4">
          <FeedbackBanner error="Maintenance request could not be loaded." />
        </div>
      </div>
    );
  }

  const citizen = localAccounts.find((u) => u.userId === request.citizenUserId);
  const category = MAINTENANCE_CATEGORIES_SEED.find((c) => c.categoryId === request.categoryId);
  const duplicateCandidates = allRequests.filter((r) => r.requestId !== request.requestId);
  const isTerminal = MAINTENANCE_STATUS_META[request.currentStatus].isTerminal;

  const handleReviewSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setSuccessMsg(null);
    setErrorMsg(null);
    const res = onReviewRequest({
      requestId: request.requestId,
      decision: reviewDecision,
      citizenFacingExplanation: citizenExplanation,
      internalNotes: internalReviewNotes,
      duplicateOfRequestId:
        reviewDecision === 'MARK_DUPLICATE' && duplicateTargetId !== ''
          ? Number(duplicateTargetId)
          : null
    });
    if (res.ok) {
      setSuccessMsg(res.message || 'Intake review recorded.');
      setCitizenExplanation('');
      setInternalReviewNotes('');
    } else {
      setErrorMsg(res.error || 'Unable to record review.');
    }
  };

  const handlePrioritySubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setSuccessMsg(null);
    setErrorMsg(null);
    const res = onAssignPriority({
      requestId: request.requestId,
      newPriority: selectedPriority,
      reason: priorityReason,
      slaHours
    });
    if (res.ok) {
      setSuccessMsg(res.message || 'Priority updated.');
      setPriorityReason('');
    } else {
      setErrorMsg(res.error || 'Unable to update priority.');
    }
  };

  const handleDepartmentSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setSuccessMsg(null);
    setErrorMsg(null);
    const res = onAssignDepartment({
      requestId: request.requestId,
      departmentId: selectedDeptId,
      reason: deptReason
    });
    if (res.ok) {
      setSuccessMsg(res.message || 'Department assigned.');
      setDeptReason('');
    } else {
      setErrorMsg(res.error || 'Unable to assign department.');
    }
  };

  const handleTechnicianSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setSuccessMsg(null);
    setErrorMsg(null);
    if (selectedTechId === '') {
      setErrorMsg('Select a technician before dispatching.');
      return;
    }
    const res = onAssignTechnician({
      requestId: request.requestId,
      technicianUserId: Number(selectedTechId),
      notes: assignNotes
    });
    if (res.ok) {
      setSuccessMsg(res.message || 'Technician dispatched.');
      setAssignNotes('');
    } else {
      setErrorMsg(res.error || 'Unable to assign technician.');
    }
  };

  return (
    <div className="flex min-h-full flex-col bg-[#F6F8FB]">
      <OperationsHeader
        title={request.requestReference}
        subtitle="Administrative Intake & Dispatch"
        onBack={onBack}
      />

      <div className="flex flex-col gap-3.5 px-4 py-4">
        <FeedbackBanner success={successMsg} error={errorMsg} />

        {/* Summary Card */}
        <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
          <div className="flex items-center justify-between gap-2">
            <span className="font-mono-code rounded-[6px] bg-[#EEF4FB] px-2 py-0.5 text-xs font-bold text-[#0F2744]">
              {request.requestReference}
            </span>
            <MaintenanceStatusBadge status={request.currentStatus} />
          </div>
          <h2 className="mt-2 text-base font-bold text-[#102033]">{request.title}</h2>
          <p className="mt-1 text-xs leading-relaxed text-[#516275]">{request.description}</p>
          <div className="mt-2.5 flex flex-wrap items-center gap-1.5">
            <span className="rounded-[6px] bg-[#EDF1F7] px-2 py-0.5 text-[11px] font-semibold text-[#0F2744]">
              {category?.name ?? 'Municipal Service'}
            </span>
            {request.currentPriority && (
              <MaintenancePriorityBadge priority={request.currentPriority} />
            )}
            <SlaStatusChip request={request} />
          </div>

          <div className="mt-3 rounded-[10px] bg-[#F6F8FB] p-3 text-xs text-[#516275]">
            <p className="font-semibold text-[#102033]">
              Citizen Reporter: {citizen?.fullName ?? `User #${request.citizenUserId}`}
            </p>
            <p>
              {citizen?.email ?? 'N/A'} · {citizen?.phoneNumber ?? 'N/A'}
            </p>
            <p className="mt-1.5 flex items-center gap-1 text-[#102033]">
              <MapPin className="h-3.5 w-3.5 text-[#0F2744]" />
              <span>
                {request.location.streetName}, {request.location.suburbOrArea}
                {request.location.municipalWard ? ` · ${request.location.municipalWard}` : ''}
              </span>
            </p>
            <p className="mt-0.5">{request.location.locationDescription}</p>
          </div>
        </section>

        {/* Citizen Photos */}
        {request.attachments.length > 0 && (
          <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
            <h3 className="text-xs font-bold text-[#0F2744]">
              Citizen Attachments ({request.attachments.length})
            </h3>
            <div className="mt-2 flex gap-2 overflow-x-auto pb-1">
              {request.attachments.map((att) => (
                <img
                  key={att.attachmentId}
                  src={att.dataUrl}
                  alt={att.fileName}
                  className="h-20 w-24 shrink-0 rounded-[10px] border border-[#E4EAF2] object-cover"
                />
              ))}
            </div>
          </section>
        )}

        {/* Section 1: Intake Review */}
        {!isTerminal && (
          <form
            onSubmit={handleReviewSubmit}
            className="flex flex-col gap-2.5 rounded-[16px] border border-[#E4EAF2] bg-white p-4"
          >
            <h3 className="text-sm font-bold text-[#0F2744]">1. Administrative Intake Review</h3>
            <div className="grid grid-cols-2 gap-1.5">
              {(['APPROVE', 'REJECT', 'REQUEST_INFO', 'MARK_DUPLICATE'] as ReviewDecision[]).map(
                (dec) => (
                  <button
                    key={dec}
                    type="button"
                    onClick={() => setReviewDecision(dec)}
                    className={`min-h-[38px] rounded-[9px] border px-2 text-xs font-semibold transition-colors ${
                      reviewDecision === dec
                        ? 'border-[#0F2744] bg-[#0F2744] text-white'
                        : 'border-[#D5DEE9] bg-white text-[#516275]'
                    }`}
                  >
                    {REVIEW_DECISION_LABELS[dec]}
                  </button>
                )
              )}
            </div>

            {reviewDecision === 'MARK_DUPLICATE' && (
              <div>
                <label className="mb-1 block text-xs font-semibold text-[#102033]">
                  Link to Original Request (Preserved Untouched)
                </label>
                <select
                  value={duplicateTargetId}
                  onChange={(e) =>
                    setDuplicateTargetId(e.target.value ? Number(e.target.value) : '')
                  }
                  className="min-h-[40px] w-full rounded-[10px] border border-[#D5DEE9] bg-white px-2.5 text-xs"
                >
                  <option value="">Select original request...</option>
                  {duplicateCandidates.map((cand) => (
                    <option key={cand.requestId} value={cand.requestId}>
                      {cand.requestReference} — {cand.title}
                    </option>
                  ))}
                </select>
              </div>
            )}

            <textarea
              rows={2}
              value={citizenExplanation}
              onChange={(e) => setCitizenExplanation(e.target.value)}
              placeholder={
                reviewDecision === 'REJECT' || reviewDecision === 'REQUEST_INFO'
                  ? 'Required citizen-facing explanation (min 5 chars)...'
                  : 'Optional citizen-facing explanation...'
              }
              className="w-full rounded-[10px] border border-[#D5DEE9] p-2.5 text-xs focus:border-[#0F2744] focus:outline-none"
            />
            <textarea
              rows={2}
              value={internalReviewNotes}
              onChange={(e) => setInternalReviewNotes(e.target.value)}
              placeholder="Internal municipal review notes (hidden from citizens)..."
              className="w-full rounded-[10px] border border-[#D5DEE9] p-2.5 text-xs focus:border-[#0F2744] focus:outline-none"
            />
            <button
              type="submit"
              className="min-h-[42px] rounded-[10px] bg-[#0F2744] px-4 text-xs font-semibold text-white hover:bg-[#1B3B63]"
            >
              Record Intake Review Decision
            </button>
          </form>
        )}

        {/* Section 2: Priority & SLA */}
        {!isTerminal && (
          <form
            onSubmit={handlePrioritySubmit}
            className="flex flex-col gap-2.5 rounded-[16px] border border-[#E4EAF2] bg-white p-4"
          >
            <h3 className="text-sm font-bold text-[#0F2744]">2. Priority &amp; SLA Target</h3>
            <div className="grid grid-cols-4 gap-1.5">
              {(['LOW', 'MEDIUM', 'HIGH', 'URGENT'] as MaintenancePriority[]).map((p) => (
                <button
                  key={p}
                  type="button"
                  onClick={() => setSelectedPriority(p)}
                  className={`min-h-[36px] rounded-[8px] border text-xs font-semibold ${
                    selectedPriority === p
                      ? 'border-[#0F2744] bg-[#0F2744] text-white'
                      : 'border-[#D5DEE9] bg-white text-[#516275]'
                  }`}
                >
                  {p}
                </button>
              ))}
            </div>
            <div className="flex flex-wrap gap-1.5">
              {[
                { label: '4h SLA', hours: 4 },
                { label: '24h SLA', hours: 24 },
                { label: '72h SLA', hours: 72 },
                { label: 'No SLA change', hours: null }
              ].map((opt) => (
                <button
                  key={opt.label}
                  type="button"
                  onClick={() => setSlaHours(opt.hours)}
                  className={`rounded-[8px] border px-2.5 py-1 text-[11px] font-medium ${
                    slaHours === opt.hours
                      ? 'border-[#2B5B84] bg-[#EEF4FB] text-[#0F2744]'
                      : 'border-[#E4EAF2] text-[#516275]'
                  }`}
                >
                  {opt.label}
                </button>
              ))}
            </div>
            <input
              type="text"
              value={priorityReason}
              onChange={(e) => setPriorityReason(e.target.value)}
              placeholder="Reason for priority / SLA change (min 3 chars)..."
              className="min-h-[40px] w-full rounded-[10px] border border-[#D5DEE9] px-3 text-xs focus:border-[#0F2744] focus:outline-none"
            />
            <button
              type="submit"
              className="min-h-[40px] rounded-[10px] border border-[#0F2744] bg-white px-4 text-xs font-semibold text-[#0F2744] hover:bg-[#EEF4FB]"
            >
              Save Priority &amp; SLA
            </button>
          </form>
        )}

        {/* Section 3: Department Assignment */}
        {!isTerminal && (
          <form
            onSubmit={handleDepartmentSubmit}
            className="flex flex-col gap-2.5 rounded-[16px] border border-[#E4EAF2] bg-white p-4"
          >
            <h3 className="text-sm font-bold text-[#0F2744]">3. Department Assignment</h3>
            <select
              value={selectedDeptId}
              onChange={(e) => setSelectedDeptId(Number(e.target.value))}
              className="min-h-[40px] w-full rounded-[10px] border border-[#D5DEE9] bg-white px-3 text-xs"
            >
              {departments.map((d) => (
                <option key={d.departmentId} value={d.departmentId}>
                  {d.name}
                </option>
              ))}
            </select>
            <input
              type="text"
              value={deptReason}
              onChange={(e) => setDeptReason(e.target.value)}
              placeholder="Department routing reason..."
              className="min-h-[40px] w-full rounded-[10px] border border-[#D5DEE9] px-3 text-xs focus:border-[#0F2744] focus:outline-none"
            />
            <button
              type="submit"
              className="min-h-[40px] rounded-[10px] border border-[#0F2744] bg-white px-4 text-xs font-semibold text-[#0F2744] hover:bg-[#EEF4FB]"
            >
              Assign Department
            </button>
          </form>
        )}

        {/* Section 4: Technician Dispatch */}
        {!isTerminal && (
          <form
            onSubmit={handleTechnicianSubmit}
            className="flex flex-col gap-2.5 rounded-[16px] border border-[#E4EAF2] bg-white p-4"
          >
            <div className="flex items-center justify-between">
              <h3 className="text-sm font-bold text-[#0F2744]">4. Technician Assignment</h3>
              <button
                type="button"
                onClick={onOpenTechnicianManagement}
                className="text-[11px] font-semibold text-[#2B5B84] hover:underline"
              >
                Manage Roster
              </button>
            </div>
            {technicians.length === 0 ? (
              <p className="rounded-[10px] bg-[#FEF3C7] p-3 text-xs text-[#92400E]">
                No Technician accounts provisioned yet. Provision a TECHNICIAN user on the Login
                screen to dispatch work orders.
              </p>
            ) : (
              <>
                <div className="flex flex-col gap-1.5">
                  {technicians.map((tech) => {
                    const selected = selectedTechId === tech.user.userId;
                    const skillMatch = tech.profile.skills.some(
                      (s) => s.categoryId === request.categoryId
                    );
                    return (
                      <button
                        key={tech.user.userId}
                        type="button"
                        onClick={() => setSelectedTechId(tech.user.userId)}
                        className={`flex items-center justify-between gap-2 rounded-[10px] border p-2.5 text-left text-xs ${
                          selected
                            ? 'border-[#0F2744] bg-[#EEF4FB]'
                            : 'border-[#E4EAF2] bg-white'
                        }`}
                      >
                        <div className="min-w-0">
                          <p className="font-semibold text-[#102033]">
                            {tech.user.fullName} ({tech.profile.employeeNumber})
                          </p>
                          <p className="text-[11px] text-[#516275]">
                            {tech.departmentName ?? 'Unassigned Dept'} · Workload:{' '}
                            {tech.activeWorkloadCount} active
                            {skillMatch ? ' · Category Skill Match' : ''}
                          </p>
                        </div>
                        <span
                          className={`shrink-0 rounded-[6px] px-2 py-0.5 text-[10px] font-bold ${
                            tech.isEligibleForAssignment
                              ? 'bg-[#DCFCE7] text-[#166534]'
                              : 'bg-[#FEE2E2] text-[#B91C1C]'
                          }`}
                        >
                          {tech.isEligibleForAssignment ? 'ELIGIBLE' : tech.profile.employmentStatus}
                        </span>
                      </button>
                    );
                  })}
                </div>
                <input
                  type="text"
                  value={assignNotes}
                  onChange={(e) => setAssignNotes(e.target.value)}
                  placeholder="Dispatch instructions for technician..."
                  className="min-h-[40px] w-full rounded-[10px] border border-[#D5DEE9] px-3 text-xs focus:border-[#0F2744] focus:outline-none"
                />
                <button
                  type="submit"
                  className="inline-flex min-h-[42px] items-center justify-center gap-1.5 rounded-[10px] bg-[#0F2744] px-4 text-xs font-semibold text-white hover:bg-[#1B3B63]"
                >
                  <UserCheck className="h-4 w-4" />
                  <span>
                    {request.assignedTechnicianUserId ? 'Reassign Technician' : 'Dispatch Technician'}
                  </span>
                </button>
              </>
            )}
          </form>
        )}

        {/* Evidence & Audit Trail */}
        <EvidenceGalleryPanel evidence={request.evidence ?? []} />

        {(request.reviews?.length ?? 0) > 0 && (
          <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
            <h3 className="text-xs font-bold text-[#0F2744]">
              Review &amp; Priority Audit Trail
            </h3>
            <div className="mt-2 flex flex-col gap-2 text-xs">
              {request.reviews?.map((rev) => (
                <div key={rev.reviewId} className="rounded-[10px] bg-[#F6F8FB] p-2.5">
                  <p className="font-semibold text-[#102033]">
                    {REVIEW_DECISION_LABELS[rev.decision]} · {rev.reviewedByName}
                  </p>
                  {rev.citizenFacingExplanation && (
                    <p className="mt-0.5 text-[#516275]">
                      Citizen note: {rev.citizenFacingExplanation}
                    </p>
                  )}
                  {rev.internalNotes && (
                    <p className="mt-0.5 text-[#0F2744]">Internal note: {rev.internalNotes}</p>
                  )}
                </div>
              ))}
              {request.priorityHistory?.map((ph) => (
                <div key={ph.priorityHistoryId} className="rounded-[10px] bg-[#EEF4FB] p-2.5">
                  <p className="font-semibold text-[#0F2744]">
                    Priority {ph.previousPriority ?? 'UNSET'} → {ph.newPriority} · {ph.changedByName}
                  </p>
                  <p className="mt-0.5 text-[#516275]">{ph.changeReason}</p>
                </div>
              ))}
            </div>
          </section>
        )}

        {(request.workNotes?.length ?? 0) > 0 && (
          <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
            <div className="flex items-center gap-1.5 text-xs font-bold text-[#0F2744]">
              <HardHat className="h-4 w-4" />
              <span>Internal Field Notes ({request.workNotes?.length ?? 0})</span>
            </div>
            <div className="mt-2 flex flex-col gap-1.5 text-xs">
              {request.workNotes?.map((note) => (
                <div key={note.workNoteId} className="rounded-[10px] bg-[#F6F8FB] p-2.5">
                  <p className="font-semibold text-[#102033]">
                    {note.noteCategory} · {note.authorName}
                  </p>
                  <p className="mt-0.5 text-[#516275]">{note.noteText}</p>
                </div>
              ))}
            </div>
          </section>
        )}
      </div>
    </div>
  );
};
