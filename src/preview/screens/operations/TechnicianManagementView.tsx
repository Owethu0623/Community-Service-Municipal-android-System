import React, { useState } from 'react';
import { ArrowRightLeft, Plus, Wrench } from 'lucide-react';
import {
  AuthenticatedUser,
  DepartmentRecord,
  EmployeeEmploymentStatus,
  MAINTENANCE_CATEGORIES_SEED,
  MaintenanceRequestRecord,
  REASSIGNMENT_REASON_LABELS,
  TechnicianDirectoryEntry
} from '../../types';
import {
  FeedbackBanner,
  OperationsHeader,
  RoleAccessDeniedView,
  WorkflowActionResponse
} from './operationsUi';

interface TechnicianManagementViewProps {
  currentUser: AuthenticatedUser | null;
  technicians: TechnicianDirectoryEntry[];
  departments: DepartmentRecord[];
  requests: MaintenanceRequestRecord[];
  onBack: () => void;
  onUpdateProfile: (input: {
    technicianUserId: number;
    departmentId: number | null;
    employmentStatus: EmployeeEmploymentStatus;
    isFieldAvailable: boolean;
  }) => WorkflowActionResponse;
  onAddSkill: (input: {
    technicianUserId: number;
    categoryId: number;
    skillName: string;
  }) => WorkflowActionResponse;
  onResolveReassignment: (input: {
    requestId: number;
    reassignmentRequestId: number;
    approve: boolean;
    replacementTechnicianUserId: number | null;
    reviewNotes: string;
  }) => WorkflowActionResponse;
  onGoToLogin: () => void;
}

export const TechnicianManagementView: React.FC<TechnicianManagementViewProps> = ({
  currentUser,
  technicians,
  departments,
  requests,
  onBack,
  onUpdateProfile,
  onAddSkill,
  onResolveReassignment,
  onGoToLogin
}) => {
  const [successMsg, setSuccessMsg] = useState<string | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [skillCategoryByTech, setSkillCategoryByTech] = useState<Record<number, number>>({});
  const [replacementTechByReq, setReplacementTechByReq] = useState<Record<number, number | ''>>({});
  const [reviewNotesByReq, setReviewNotesByReq] = useState<Record<number, string>>({});

  const allowed =
    currentUser &&
    (currentUser.primaryRole.roleCode === 'ADMINISTRATOR' ||
      currentUser.primaryRole.roleCode === 'SUPERVISOR');

  if (!allowed) {
    return (
      <RoleAccessDeniedView
        title="Technician Management"
        requiredRoles={['ADMINISTRATOR', 'SUPERVISOR']}
        currentRoleLabel={currentUser?.primaryRole.displayName ?? null}
        onBack={onBack}
        onGoToLogin={onGoToLogin}
      />
    );
  }

  const pendingReassignments = requests.flatMap((req) =>
    (req.reassignmentRequests ?? [])
      .filter((rr) => rr.requestStatus === 'PENDING')
      .map((rr) => ({ req, rr }))
  );

  return (
    <div className="flex min-h-full flex-col bg-[#F6F8FB]">
      <OperationsHeader
        title="Technician Management"
        subtitle={`${technicians.length} technicians · ${pendingReassignments.length} pending reassignments`}
        onBack={onBack}
      />

      <div className="flex flex-col gap-4 px-4 py-4">
        <FeedbackBanner success={successMsg} error={errorMsg} />

        {/* Pending Reassignment Requests */}
        <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
          <div className="flex items-center gap-2 text-sm font-bold text-[#0F2744]">
            <ArrowRightLeft className="h-4 w-4" />
            <span>Pending Reassignment Requests ({pendingReassignments.length})</span>
          </div>
          {pendingReassignments.length === 0 ? (
            <p className="mt-1.5 text-xs text-[#516275]">
              No pending technician reassignment requests awaiting review.
            </p>
          ) : (
            <div className="mt-3 flex flex-col gap-3">
              {pendingReassignments.map(({ req, rr }) => {
                const eligibleReplacements = technicians.filter(
                  (t) => t.isEligibleForAssignment && t.user.userId !== rr.requestedByUserId
                );
                return (
                  <div
                    key={rr.reassignmentRequestId}
                    className="rounded-[12px] border border-[#FCD34D] bg-[#FFFBEB] p-3 text-xs"
                  >
                    <p className="font-bold text-[#102033]">
                      {req.requestReference} — {req.title}
                    </p>
                    <p className="mt-0.5 text-[#92400E]">
                      Requested by {rr.requestedByName} ·{' '}
                      {REASSIGNMENT_REASON_LABELS[rr.reasonCategory]}
                    </p>
                    <p className="mt-1 text-[#516275]">{rr.explanation}</p>

                    <div className="mt-2.5 flex flex-col gap-2">
                      <select
                        value={replacementTechByReq[rr.reassignmentRequestId] ?? ''}
                        onChange={(e) =>
                          setReplacementTechByReq((prev) => ({
                            ...prev,
                            [rr.reassignmentRequestId]: e.target.value
                              ? Number(e.target.value)
                              : ''
                          }))
                        }
                        className="min-h-[36px] rounded-[8px] border border-[#D5DEE9] bg-white px-2 text-xs"
                      >
                        <option value="">Select replacement technician (for approval)...</option>
                        {eligibleReplacements.map((t) => (
                          <option key={t.user.userId} value={t.user.userId}>
                            {t.user.fullName} ({t.departmentName ?? 'Unassigned'} · Workload:{' '}
                            {t.activeWorkloadCount})
                          </option>
                        ))}
                      </select>
                      <input
                        type="text"
                        value={reviewNotesByReq[rr.reassignmentRequestId] ?? ''}
                        onChange={(e) =>
                          setReviewNotesByReq((prev) => ({
                            ...prev,
                            [rr.reassignmentRequestId]: e.target.value
                          }))
                        }
                        placeholder="Supervisor / Admin decision notes..."
                        className="min-h-[36px] rounded-[8px] border border-[#D5DEE9] bg-white px-2.5 text-xs"
                      />
                      <div className="flex gap-2">
                        <button
                          type="button"
                          onClick={() => {
                            setSuccessMsg(null);
                            setErrorMsg(null);
                            const repl = replacementTechByReq[rr.reassignmentRequestId];
                            const res = onResolveReassignment({
                              requestId: req.requestId,
                              reassignmentRequestId: rr.reassignmentRequestId,
                              approve: true,
                              replacementTechnicianUserId: repl ? Number(repl) : null,
                              reviewNotes: reviewNotesByReq[rr.reassignmentRequestId] ?? ''
                            });
                            if (res.ok) setSuccessMsg(res.message || 'Reassignment approved.');
                            else setErrorMsg(res.error || 'Unable to approve reassignment.');
                          }}
                          className="flex-1 min-h-[36px] rounded-[8px] bg-[#0F2744] px-3 text-xs font-semibold text-white"
                        >
                          Approve &amp; Reassign
                        </button>
                        <button
                          type="button"
                          onClick={() => {
                            setSuccessMsg(null);
                            setErrorMsg(null);
                            const res = onResolveReassignment({
                              requestId: req.requestId,
                              reassignmentRequestId: rr.reassignmentRequestId,
                              approve: false,
                              replacementTechnicianUserId: null,
                              reviewNotes: reviewNotesByReq[rr.reassignmentRequestId] ?? ''
                            });
                            if (res.ok) setSuccessMsg(res.message || 'Reassignment declined.');
                            else setErrorMsg(res.error || 'Unable to decline reassignment.');
                          }}
                          className="flex-1 min-h-[36px] rounded-[8px] border border-[#B91C1C] bg-white px-3 text-xs font-semibold text-[#B91C1C]"
                        >
                          Decline
                        </button>
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </section>

        {/* Technician Roster */}
        <section className="flex flex-col gap-3">
          <h2 className="text-xs font-bold uppercase tracking-wider text-[#516275]">
            Municipal Technician Roster
          </h2>
          {technicians.length === 0 ? (
            <div className="rounded-[14px] border border-[#E4EAF2] bg-white p-4 text-xs text-[#516275]">
              No Technician accounts provisioned yet. Use "Provision Local Demo Account" on Login
              with role TECHNICIAN.
            </div>
          ) : (
            technicians.map((tech) => {
              const selectedCatId =
                skillCategoryByTech[tech.user.userId] ?? MAINTENANCE_CATEGORIES_SEED[0].categoryId;
              return (
                <div
                  key={tech.user.userId}
                  className="rounded-[16px] border border-[#E4EAF2] bg-white p-4 text-xs"
                >
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <p className="text-sm font-bold text-[#102033]">{tech.user.fullName}</p>
                      <p className="text-[11px] text-[#516275]">
                        {tech.profile.employeeNumber} · {tech.user.email}
                      </p>
                    </div>
                    <span
                      className={`rounded-[6px] px-2 py-0.5 text-[10px] font-bold ${
                        tech.isEligibleForAssignment
                          ? 'bg-[#DCFCE7] text-[#166534]'
                          : 'bg-[#FEE2E2] text-[#B91C1C]'
                      }`}
                    >
                      {tech.isEligibleForAssignment ? 'ELIGIBLE' : tech.profile.employmentStatus}
                    </span>
                  </div>

                  <p className="mt-2 text-[#516275]">
                    Active Workload:{' '}
                    <strong className="text-[#102033]">{tech.activeWorkloadCount}</strong> · Account:{' '}
                    {tech.user.accountStatus}
                  </p>

                  <div className="mt-2.5 grid grid-cols-2 gap-2">
                    <div>
                      <label className="mb-1 block text-[11px] font-semibold text-[#516275]">
                        Department
                      </label>
                      <select
                        value={tech.profile.departmentId ?? ''}
                        onChange={(e) => {
                          const res = onUpdateProfile({
                            technicianUserId: tech.user.userId,
                            departmentId: e.target.value ? Number(e.target.value) : null,
                            employmentStatus: tech.profile.employmentStatus,
                            isFieldAvailable: tech.profile.isFieldAvailable
                          });
                          if (res.ok) setSuccessMsg(res.message || 'Department updated.');
                          else setErrorMsg(res.error || 'Update failed.');
                        }}
                        className="min-h-[36px] w-full rounded-[8px] border border-[#D5DEE9] bg-white px-2 text-xs"
                      >
                        <option value="">Unassigned</option>
                        {departments.map((d) => (
                          <option key={d.departmentId} value={d.departmentId}>
                            {d.name}
                          </option>
                        ))}
                      </select>
                    </div>
                    <div>
                      <label className="mb-1 block text-[11px] font-semibold text-[#516275]">
                        Employment Status
                      </label>
                      <select
                        value={tech.profile.employmentStatus}
                        onChange={(e) => {
                          const status = e.target.value as EmployeeEmploymentStatus;
                          const res = onUpdateProfile({
                            technicianUserId: tech.user.userId,
                            departmentId: tech.profile.departmentId,
                            employmentStatus: status,
                            isFieldAvailable: status === 'ACTIVE'
                          });
                          if (res.ok) setSuccessMsg(res.message || 'Employment status updated.');
                          else setErrorMsg(res.error || 'Update failed.');
                        }}
                        className="min-h-[36px] w-full rounded-[8px] border border-[#D5DEE9] bg-white px-2 text-xs"
                      >
                        <option value="ACTIVE">ACTIVE</option>
                        <option value="ON_LEAVE">ON_LEAVE</option>
                        <option value="INACTIVE">INACTIVE</option>
                      </select>
                    </div>
                  </div>

                  <div className="mt-3">
                    <div className="mb-1 flex items-center gap-1 text-[11px] font-semibold text-[#0F2744]">
                      <Wrench className="h-3.5 w-3.5" />
                      <span>Trade Skills ({tech.profile.skills.length})</span>
                    </div>
                    <div className="flex flex-wrap gap-1.5">
                      {tech.profile.skills.map((s) => (
                        <span
                          key={s.employeeSkillId}
                          className="rounded-[6px] bg-[#EEF4FB] px-2 py-0.5 text-[11px] font-medium text-[#0F2744]"
                        >
                          {s.skillName}
                        </span>
                      ))}
                    </div>
                    <div className="mt-2 flex gap-1.5">
                      <select
                        value={selectedCatId}
                        onChange={(e) =>
                          setSkillCategoryByTech((prev) => ({
                            ...prev,
                            [tech.user.userId]: Number(e.target.value)
                          }))
                        }
                        className="min-h-[34px] flex-1 rounded-[8px] border border-[#D5DEE9] bg-white px-2 text-xs"
                      >
                        {MAINTENANCE_CATEGORIES_SEED.map((c) => (
                          <option key={c.categoryId} value={c.categoryId}>
                            {c.name}
                          </option>
                        ))}
                      </select>
                      <button
                        type="button"
                        onClick={() => {
                          const cat = MAINTENANCE_CATEGORIES_SEED.find(
                            (c) => c.categoryId === selectedCatId
                          );
                          if (!cat) return;
                          const res = onAddSkill({
                            technicianUserId: tech.user.userId,
                            categoryId: cat.categoryId,
                            skillName: cat.name
                          });
                          if (res.ok) setSuccessMsg(res.message || 'Skill added.');
                          else setErrorMsg(res.error || 'Could not add skill.');
                        }}
                        className="inline-flex min-h-[34px] items-center gap-1 rounded-[8px] border border-[#0F2744] px-2.5 text-[11px] font-semibold text-[#0F2744] hover:bg-[#EEF4FB]"
                      >
                        <Plus className="h-3.5 w-3.5" />
                        <span>Add Skill</span>
                      </button>
                    </div>
                  </div>
                </div>
              );
            })
          )}
        </section>
      </div>
    </div>
  );
};
