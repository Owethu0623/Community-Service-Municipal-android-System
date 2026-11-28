import React, { useState } from 'react';
import {
  AlertTriangle,
  CheckCircle2,
  ClipboardCheck,
  LogOut,
  Package,
  RotateCcw,
  ShieldCheck,
  Users
} from 'lucide-react';
import {
  AuthenticatedUser,
  MAINTENANCE_CATEGORIES_SEED,
  MaintenanceRequestRecord,
  VerificationDecision,
  WORK_NOTE_CATEGORY_LABELS
} from '../../types';
import { MaintenancePriorityBadge, MaintenanceStatusBadge } from '../maintenance/maintenanceUi';
import {
  EvidenceGalleryPanel,
  FeedbackBanner,
  OperationsHeader,
  OperationalRequestSummaryCard,
  RoleAccessDeniedView,
  SlaStatusChip,
  WorkflowActionResponse
} from './operationsUi';

interface SupervisorDashboardProps {
  currentUser: AuthenticatedUser | null;
  requests: MaintenanceRequestRecord[];
  onOpenVerification: (requestId: number) => void;
  onOpenTechnicianManagement: () => void;
  onOpenProfile: () => void;
  onSignOut: () => void;
  onGoToLogin: () => void;
  onBack: () => void;
}

export const SupervisorDashboardView: React.FC<SupervisorDashboardProps> = ({
  currentUser,
  requests,
  onOpenVerification,
  onOpenTechnicianManagement,
  onOpenProfile,
  onSignOut,
  onGoToLogin,
  onBack
}) => {
  if (!currentUser || currentUser.primaryRole.roleCode !== 'SUPERVISOR') {
    return (
      <RoleAccessDeniedView
        title="Supervisor Oversight Dashboard"
        requiredRoles={['SUPERVISOR']}
        currentRoleLabel={currentUser?.primaryRole.displayName ?? null}
        onBack={onBack}
        onGoToLogin={onGoToLogin}
      />
    );
  }

  const awaitingVerification = requests.filter(
    (r) =>
      r.currentStatus === 'COMPLETION_SUBMITTED' || r.currentStatus === 'VERIFICATION_REQUIRED'
  );
  const returnedForRework = requests.filter((r) => r.currentStatus === 'RETURNED_FOR_REWORK');
  const onHold = requests.filter((r) => r.currentStatus === 'ON_HOLD');
  const inProgress = requests.filter((r) => r.currentStatus === 'IN_PROGRESS');
  const pendingReassignments = requests.filter((r) =>
    r.reassignmentRequests?.some((rr) => rr.requestStatus === 'PENDING')
  );

  const kpis = [
    { label: 'Total Requests', value: requests.length, color: '#0F2744' },
    { label: 'Awaiting Verification', value: awaitingVerification.length, color: '#2B5B84' },
    { label: 'In Progress', value: inProgress.length, color: '#1B3B63' },
    { label: 'Jobs On Hold', value: onHold.length, color: '#92400E' },
    { label: 'Returned for Rework', value: returnedForRework.length, color: '#B91C1C' },
    { label: 'Pending Reassignments', value: pendingReassignments.length, color: '#92400E' }
  ];

  return (
    <div className="flex min-h-full flex-col bg-[#F6F8FB]">
      <OperationsHeader
        title="Supervisor Oversight"
        subtitle={`${currentUser.fullName} · Verification & Escalation`}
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
            Module 2 · Independent Supervisor Quality Verification
          </p>
          <h2 className="mt-1 text-base font-bold">Welcome, {currentUser.firstName}</h2>
          <p className="mt-1 text-xs leading-relaxed text-[#DCE8F5]">
            Inspect before-and-after evidence, work notes, materials, and checklists before approving
            completions or returning jobs for rework.
          </p>
          <button
            type="button"
            onClick={onOpenTechnicianManagement}
            className="mt-3 inline-flex min-h-[38px] items-center gap-1.5 rounded-[10px] bg-white px-3.5 text-xs font-semibold text-[#0F2744] hover:bg-[#EEF4FB]"
          >
            <Users className="h-3.5 w-3.5" />
            <span>
              Technician Roster &amp; Reassignments ({pendingReassignments.length})
            </span>
          </button>
        </section>

        <section className="grid grid-cols-2 gap-2">
          {kpis.map((kpi) => (
            <div
              key={kpi.label}
              className="flex flex-col rounded-[14px] border border-[#E4EAF2] bg-white p-3"
            >
              <span className="text-xl font-bold tabular-nums" style={{ color: kpi.color }}>
                {kpi.value}
              </span>
              <span className="mt-0.5 text-[11px] font-semibold text-[#516275]">{kpi.label}</span>
            </div>
          ))}
        </section>

        <section>
          <h3 className="mb-2 text-xs font-bold uppercase tracking-wider text-[#516275]">
            Completion Verification Queue ({awaitingVerification.length})
          </h3>
          {awaitingVerification.length === 0 ? (
            <div className="rounded-[14px] border border-[#E4EAF2] bg-white p-4 text-xs text-[#516275]">
              No completed field submissions are currently awaiting supervisor verification.
            </div>
          ) : (
            <div className="flex flex-col gap-2.5">
              {awaitingVerification.map((req) => (
                <OperationalRequestSummaryCard
                  key={req.requestId}
                  request={req}
                  onClick={() => onOpenVerification(req.requestId)}
                />
              ))}
            </div>
          )}
        </section>

        {(returnedForRework.length > 0 || onHold.length > 0) && (
          <section>
            <h3 className="mb-2 text-xs font-bold uppercase tracking-wider text-[#516275]">
              Attention Required (On Hold / Rework)
            </h3>
            <div className="flex flex-col gap-2.5">
              {[...returnedForRework, ...onHold].map((req) => (
                <OperationalRequestSummaryCard
                  key={req.requestId}
                  request={req}
                  onClick={() => onOpenVerification(req.requestId)}
                />
              ))}
            </div>
          </section>
        )}
      </div>
    </div>
  );
};

interface SupervisorVerificationProps {
  currentUser: AuthenticatedUser | null;
  request: MaintenanceRequestRecord | null;
  onBack: () => void;
  onVerifyCompletion: (input: {
    requestId: number;
    decision: VerificationDecision;
    comments: string;
  }) => WorkflowActionResponse;
  onGoToLogin: () => void;
}

export const SupervisorVerificationView: React.FC<SupervisorVerificationProps> = ({
  currentUser,
  request,
  onBack,
  onVerifyCompletion,
  onGoToLogin
}) => {
  const [comments, setComments] = useState('');
  const [successMsg, setSuccessMsg] = useState<string | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  if (!currentUser || currentUser.primaryRole.roleCode !== 'SUPERVISOR') {
    return (
      <RoleAccessDeniedView
        title="Supervisor Completion Verification"
        requiredRoles={['SUPERVISOR']}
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
          <FeedbackBanner error="Maintenance request could not be found." />
        </div>
      </div>
    );
  }

  const category = MAINTENANCE_CATEGORIES_SEED.find((c) => c.categoryId === request.categoryId);
  const verifications = request.verifications ?? [];
  const latestVerification =
    verifications.length > 0 ? verifications[verifications.length - 1] : null;
  const isSelfVerificationBlocked =
    request.assignedTechnicianUserId === currentUser.userId ||
    latestVerification?.submittedByUserId === currentUser.userId;
  const isAwaitingDecision =
    request.currentStatus === 'COMPLETION_SUBMITTED' ||
    request.currentStatus === 'VERIFICATION_REQUIRED';

  const handleDecision = (decision: VerificationDecision) => {
    setSuccessMsg(null);
    setErrorMsg(null);
    const res = onVerifyCompletion({
      requestId: request.requestId,
      decision,
      comments
    });
    if (res.ok) {
      setSuccessMsg(res.message || 'Verification recorded.');
      setComments('');
    } else {
      setErrorMsg(res.error || 'Verification failed.');
    }
  };

  return (
    <div className="flex min-h-full flex-col bg-[#F6F8FB]">
      <OperationsHeader
        title={request.requestReference}
        subtitle="Independent Supervisor Verification"
        onBack={onBack}
      />

      <div className="flex flex-col gap-3.5 px-4 py-4">
        <FeedbackBanner success={successMsg} error={errorMsg} />

        {/* Summary */}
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
          {request.assignedTechnicianPublicLabel && (
            <p className="mt-2 text-xs text-[#516275]">
              Assigned Crew: <strong className="text-[#102033]">{request.assignedTechnicianPublicLabel}</strong>
            </p>
          )}
        </section>

        {/* Evidence Gallery */}
        <EvidenceGalleryPanel
          evidence={request.evidence ?? []}
          title="Before & After Photographic Evidence"
        />

        {/* Work Notes & Materials */}
        <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4 text-xs">
          <h3 className="text-sm font-bold text-[#0F2744]">
            Technician Work Notes ({request.workNotes?.length ?? 0}) &amp; Materials (
            {request.materials?.length ?? 0})
          </h3>
          {(request.workNotes?.length ?? 0) === 0 ? (
            <p className="mt-1.5 text-[#516275]">No internal technician notes recorded.</p>
          ) : (
            <div className="mt-2 flex flex-col gap-1.5">
              {request.workNotes?.map((wn) => (
                <div key={wn.workNoteId} className="rounded-[8px] bg-[#F6F8FB] p-2">
                  <p className="font-semibold text-[#0F2744]">
                    {WORK_NOTE_CATEGORY_LABELS[wn.noteCategory]} · {wn.authorName}
                  </p>
                  <p className="text-[#102033]">{wn.noteText}</p>
                </div>
              ))}
            </div>
          )}

          {(request.materials?.length ?? 0) > 0 && (
            <div className="mt-3">
              <div className="mb-1 flex items-center gap-1 font-semibold text-[#0F2744]">
                <Package className="h-3.5 w-3.5" />
                <span>Materials Logged</span>
              </div>
              {request.materials?.map((mat) => (
                <p key={mat.materialUsageId} className="text-[#516275]">
                  • {mat.materialDescription}: {mat.quantity} {mat.unitOfMeasurement}
                  {mat.inventoryItemCode ? ` (${mat.inventoryItemCode})` : ''}
                </p>
              ))}
            </div>
          )}
        </section>

        {/* Checklist Responses */}
        {(request.checklistResponses?.length ?? 0) > 0 && (
          <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4 text-xs">
            <div className="flex items-center gap-1.5 text-sm font-bold text-[#0F2744]">
              <ClipboardCheck className="h-4 w-4" />
              <span>Completion Checklist Responses</span>
            </div>
            <div className="mt-2 flex flex-col gap-1.5">
              {request.checklistResponses?.map((resp) => (
                <div
                  key={resp.responseId}
                  className="flex items-center justify-between gap-2 rounded-[8px] bg-[#F6F8FB] px-2.5 py-2"
                >
                  <span className="text-[#102033]">
                    Round {resp.submissionRound} · {resp.checklistTitle}
                  </span>
                  <span
                    className={`shrink-0 font-bold ${
                      resp.isChecked ? 'text-[#166534]' : 'text-[#B91C1C]'
                    }`}
                  >
                    {resp.isChecked ? 'PASSED' : 'UNCHECKED'}
                  </span>
                </div>
              ))}
            </div>
          </section>
        )}

        {/* Completion Submission Rounds History */}
        {verifications.length > 0 && (
          <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4 text-xs">
            <h3 className="text-sm font-bold text-[#0F2744]">
              Completion Submission &amp; Verification History ({verifications.length} round
              {verifications.length === 1 ? '' : 's'})
            </h3>
            <div className="mt-2 flex flex-col gap-2">
              {verifications.map((ver) => (
                <div key={ver.verificationId} className="rounded-[10px] bg-[#F6F8FB] p-3">
                  <div className="flex items-center justify-between gap-2">
                    <span className="font-bold text-[#0F2744]">
                      Round #{ver.submissionRound} · {ver.submittedByName}
                    </span>
                    <span
                      className={`rounded-[6px] px-2 py-0.5 text-[10px] font-bold ${
                        ver.verificationStatus === 'APPROVED'
                          ? 'bg-[#DCFCE7] text-[#166534]'
                          : ver.verificationStatus === 'RETURNED_FOR_REWORK'
                          ? 'bg-[#FEE2E2] text-[#B91C1C]'
                          : 'bg-[#EEF4FB] text-[#0F2744]'
                      }`}
                    >
                      {ver.verificationStatus}
                    </span>
                  </div>
                  <p className="mt-1 text-[#102033]">{ver.workCompletedDescription}</p>
                  {ver.outstandingIssues && (
                    <p className="mt-0.5 text-[#92400E]">
                      Outstanding: {ver.outstandingIssues}
                    </p>
                  )}
                  {ver.verificationComments && (
                    <p className="mt-1 font-medium text-[#0F2744]">
                      Supervisor ({ver.verifiedByName}): {ver.verificationComments}
                    </p>
                  )}
                </div>
              ))}
            </div>
          </section>
        )}

        {/* Supervisor Decision Form */}
        {isAwaitingDecision && (
          <section className="rounded-[16px] border border-[#0F2744] bg-white p-4">
            <div className="flex items-center gap-1.5 text-sm font-bold text-[#0F2744]">
              <ShieldCheck className="h-4 w-4" />
              <span>Supervisor Verification Decision</span>
            </div>

            {isSelfVerificationBlocked ? (
              <div className="mt-2 flex items-start gap-2 rounded-[10px] bg-[#FEE2E2] p-3 text-xs text-[#B91C1C]">
                <AlertTriangle className="mt-0.5 h-4 w-4 shrink-0" />
                <span>
                  Separation-of-duties rule: A technician or submitter cannot verify their own
                  work. Another independent supervisor must perform this verification.
                </span>
              </div>
            ) : (
              <>
                <textarea
                  rows={3}
                  value={comments}
                  onChange={(e) => setComments(e.target.value)}
                  placeholder="Inspection comments (required if returning for rework, min 5 chars)..."
                  className="mt-2.5 w-full rounded-[10px] border border-[#D5DEE9] p-2.5 text-xs"
                />
                <div className="mt-3 flex flex-col gap-2">
                  <button
                    type="button"
                    onClick={() => handleDecision('APPROVE_COMPLETION')}
                    className="inline-flex min-h-[42px] items-center justify-center gap-1.5 rounded-[10px] bg-[#166534] px-4 text-xs font-semibold text-white hover:bg-[#15803D]"
                  >
                    <CheckCircle2 className="h-4 w-4" />
                    <span>Approve Completion &amp; Mark Completed</span>
                  </button>
                  <button
                    type="button"
                    onClick={() => handleDecision('RETURN_FOR_REWORK')}
                    className="inline-flex min-h-[42px] items-center justify-center gap-1.5 rounded-[10px] border border-[#B91C1C] bg-white px-4 text-xs font-semibold text-[#B91C1C] hover:bg-[#FEE2E2]/40"
                  >
                    <RotateCcw className="h-4 w-4" />
                    <span>Return to Technician for Rework</span>
                  </button>
                </div>
              </>
            )}
          </section>
        )}
      </div>
    </div>
  );
};
