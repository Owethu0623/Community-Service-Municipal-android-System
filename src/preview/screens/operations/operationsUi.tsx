import React, { useState } from 'react';
import {
  AlertCircle,
  ArrowLeft,
  Camera,
  CheckCircle2,
  Clock,
  ShieldAlert,
  X
} from 'lucide-react';
import {
  EVIDENCE_TYPE_LABELS,
  EvidenceType,
  MAINTENANCE_CATEGORIES_SEED,
  MaintenanceEvidenceRecord,
  MaintenanceRequestRecord,
  UserRoleType
} from '../../types';
import {
  MaintenancePriorityBadge,
  MaintenanceStatusBadge,
  formatBytesReadable
} from '../maintenance/maintenanceUi';

export interface WorkflowActionResponse {
  ok: boolean;
  error?: string;
  message?: string;
}

export interface StagedEvidenceDraft {
  draftId: string;
  fileName: string;
  dataUrl: string;
  mimeType: string;
  fileSizeBytes: number;
}

export const MAX_PHOTO_BYTES = 5 * 1024 * 1024;
export const ALLOWED_IMAGE_MIME = ['image/jpeg', 'image/png', 'image/webp'];

export function isRequestOverdue(request: MaintenanceRequestRecord, now = Date.now()): boolean {
  if (!request.slaDeadlineEpochMillis) return false;
  const terminal =
    request.currentStatus === 'COMPLETED' ||
    request.currentStatus === 'REJECTED' ||
    request.currentStatus === 'CANCELLED' ||
    request.currentStatus === 'CLOSED';
  return !terminal && now > request.slaDeadlineEpochMillis;
}

export async function readSelectedImageFiles(
  fileList: FileList | null
): Promise<{ drafts: StagedEvidenceDraft[]; errors: string[] }> {
  if (!fileList || fileList.length === 0) return { drafts: [], errors: [] };
  const drafts: StagedEvidenceDraft[] = [];
  const errors: string[] = [];

  for (const file of Array.from(fileList)) {
    if (!ALLOWED_IMAGE_MIME.includes(file.type)) {
      errors.push(`${file.name}: Only JPG, PNG, or WEBP photographs are supported.`);
      continue;
    }
    if (file.size > MAX_PHOTO_BYTES) {
      errors.push(`${file.name}: Exceeds 5 MB maximum attachment size.`);
      continue;
    }
    const dataUrl = await new Promise<string>((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = () => resolve(String(reader.result || ''));
      reader.onerror = () => reject(new Error(`Unable to read ${file.name}`));
      reader.readAsDataURL(file);
    }).catch(() => '');

    if (!dataUrl) {
      errors.push(`${file.name}: Failed to load image preview.`);
      continue;
    }
    drafts.push({
      draftId: `${Date.now()}_${Math.random().toString(36).slice(2, 8)}`,
      fileName: file.name,
      dataUrl,
      mimeType: file.type,
      fileSizeBytes: file.size
    });
  }

  return { drafts, errors };
}

export const OperationsHeader: React.FC<{
  title: string;
  subtitle?: string;
  onBack?: () => void;
  rightAction?: React.ReactNode;
}> = ({ title, subtitle, onBack, rightAction }) => (
  <header className="sticky top-0 z-20 flex min-h-14 items-center gap-2 bg-[#0F2744] px-3 py-2 text-white">
    {onBack ? (
      <button
        type="button"
        onClick={onBack}
        aria-label="Navigate back"
        className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg hover:bg-white/10"
      >
        <ArrowLeft className="h-5 w-5" />
      </button>
    ) : (
      <div className="w-2 shrink-0" />
    )}
    <div className="min-w-0 flex-1">
      <h1 className="truncate text-sm font-bold leading-tight">{title}</h1>
      {subtitle && <p className="truncate text-[11px] text-[#DCE8F5]">{subtitle}</p>}
    </div>
    {rightAction}
  </header>
);

export const RoleAccessDeniedView: React.FC<{
  title: string;
  requiredRoles: UserRoleType[];
  currentRoleLabel: string | null;
  onBack: () => void;
  onGoToLogin: () => void;
}> = ({ title, requiredRoles, currentRoleLabel, onBack, onGoToLogin }) => (
  <div className="flex min-h-full flex-col bg-[#F6F8FB]">
    <OperationsHeader title={title} subtitle="Role Authorization Enforcement" onBack={onBack} />
    <div className="p-4">
      <div className="rounded-[18px] border border-[#FECACA] bg-white p-5">
        <div className="flex items-start gap-3 text-[#B91C1C]">
          <ShieldAlert className="mt-0.5 h-5 w-5 shrink-0" />
          <div>
            <h2 className="text-sm font-bold">Operational Access Restricted</h2>
            <p className="mt-1 text-xs leading-relaxed text-[#516275]">
              {currentRoleLabel
                ? `Signed in as ${currentRoleLabel}. This operational module requires one of: ${requiredRoles.join(
                    ', '
                  )}. System Administrators and Citizens are strictly isolated from operational maintenance approvals and field execution.`
                : `No active employee session. Sign in as ${requiredRoles.join(
                    ' or '
                  )} via the Portal Sign In screen to access this workspace.`}
            </p>
          </div>
        </div>
        <div className="mt-4 flex flex-wrap gap-2">
          <button
            type="button"
            onClick={onGoToLogin}
            className="min-h-[42px] rounded-[10px] bg-[#0F2744] px-4 text-xs font-semibold text-white hover:bg-[#1B3B63]"
          >
            Sign In with Authorized Role
          </button>
          <button
            type="button"
            onClick={onBack}
            className="min-h-[42px] rounded-[10px] border border-[#D5DEE9] bg-white px-4 text-xs font-semibold text-[#102033] hover:bg-[#F6F8FB]"
          >
            Go Back
          </button>
        </div>
      </div>
    </div>
  </div>
);

export const FeedbackBanner: React.FC<{
  success?: string | null;
  error?: string | null;
}> = ({ success, error }) => (
  <>
    {success && (
      <div className="flex items-start gap-2.5 rounded-[14px] bg-[#DCFCE7] p-3.5 text-[#166534]">
        <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0" />
        <p className="text-xs leading-relaxed font-medium">{success}</p>
      </div>
    )}
    {error && (
      <div className="flex items-start gap-2.5 rounded-[14px] bg-[#FEE2E2] p-3.5 text-[#B91C1C]">
        <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
        <p className="text-xs leading-relaxed font-medium">{error}</p>
      </div>
    )}
  </>
);

export const SlaStatusChip: React.FC<{ request: MaintenanceRequestRecord }> = ({ request }) => {
  if (!request.slaDeadlineEpochMillis) return null;
  const overdue = isRequestOverdue(request);
  return (
    <span
      className={`inline-flex items-center gap-1 rounded-[6px] px-2 py-0.5 text-[11px] font-semibold tabular-nums ${
        overdue ? 'bg-[#FEE2E2] text-[#B91C1C]' : 'bg-[#EEF4FB] text-[#0F2744]'
      }`}
    >
      <Clock className="h-3 w-3" />
      <span>
        {overdue ? 'SLA Overdue · ' : 'SLA Due · '}
        {new Date(request.slaDeadlineEpochMillis).toLocaleString(undefined, {
          month: 'short',
          day: 'numeric',
          hour: '2-digit',
          minute: '2-digit'
        })}
      </span>
    </span>
  );
};

export const OperationalRequestSummaryCard: React.FC<{
  request: MaintenanceRequestRecord;
  onClick: () => void;
  extraFooter?: React.ReactNode;
}> = ({ request, onClick, extraFooter }) => {
  const category = MAINTENANCE_CATEGORIES_SEED.find((c) => c.categoryId === request.categoryId);
  const overdue = isRequestOverdue(request);
  return (
    <button
      type="button"
      onClick={onClick}
      className={`w-full rounded-[14px] border bg-white p-3.5 text-left transition-colors hover:border-[#2B5B84] ${
        overdue ? 'border-[#FCA5A5]' : 'border-[#E4EAF2]'
      }`}
    >
      <div className="flex items-center justify-between gap-2">
        <span className="font-mono-code rounded-[6px] bg-[#EEF4FB] px-2 py-0.5 text-[11px] font-bold text-[#0F2744] tabular-nums">
          {request.requestReference}
        </span>
        <MaintenanceStatusBadge status={request.currentStatus} />
      </div>
      <p className="mt-2 line-clamp-2 text-sm font-semibold text-[#102033]">{request.title}</p>
      <p className="mt-1 truncate text-xs text-[#516275]">
        {category?.name ?? 'Municipal Service'} · {request.location.streetName},{' '}
        {request.location.suburbOrArea}
        {request.location.municipalWard ? ` (${request.location.municipalWard})` : ''}
      </p>
      <div className="mt-2 flex flex-wrap items-center gap-1.5">
        {request.currentPriority && (
          <MaintenancePriorityBadge priority={request.currentPriority} />
        )}
        {request.assignedDepartmentName && (
          <span className="rounded-[6px] bg-[#EDF1F7] px-2 py-0.5 text-[11px] font-medium text-[#102033]">
            {request.assignedDepartmentName}
          </span>
        )}
        {request.assignedTechnicianPublicLabel && (
          <span className="rounded-[6px] bg-[#EEF4FB] px-2 py-0.5 text-[11px] font-medium text-[#2B5B84]">
            {request.assignedTechnicianPublicLabel}
          </span>
        )}
        <SlaStatusChip request={request} />
      </div>
      {extraFooter}
    </button>
  );
};

export const EvidenceGalleryPanel: React.FC<{
  evidence: MaintenanceEvidenceRecord[];
  title?: string;
}> = ({ evidence, title = 'Operational Before / During / After Evidence' }) => {
  const [selected, setSelected] = useState<MaintenanceEvidenceRecord | null>(null);
  const grouped: EvidenceType[] = ['BEFORE_WORK', 'DURING_WORK', 'AFTER_WORK'];

  return (
    <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
      <div className="flex items-center gap-2 text-sm font-semibold text-[#0F2744]">
        <Camera className="h-4 w-4" />
        <span>
          {title} ({evidence.length})
        </span>
      </div>
      {evidence.length === 0 ? (
        <p className="mt-1.5 text-xs text-[#516275]">
          No technician field evidence uploaded yet.
        </p>
      ) : (
        <div className="mt-3 flex flex-col gap-3">
          {grouped.map((type) => {
            const list = evidence.filter((e) => e.evidenceType === type);
            if (list.length === 0) return null;
            return (
              <div key={type}>
                <p className="mb-1.5 text-[11px] font-semibold text-[#516275]">
                  {EVIDENCE_TYPE_LABELS[type]} ({list.length})
                </p>
                <div className="flex gap-2.5 overflow-x-auto pb-1">
                  {list.map((item) => (
                    <button
                      key={item.evidenceId}
                      type="button"
                      onClick={() => setSelected(item)}
                      className="w-28 shrink-0 text-left"
                    >
                      <img
                        src={item.dataUrl}
                        alt={item.fileName}
                        className="h-20 w-28 rounded-[10px] border border-[#E4EAF2] object-cover"
                      />
                      <p className="mt-1 truncate text-[10px] font-medium text-[#102033]">
                        {item.fileName}
                      </p>
                      <p className="truncate text-[10px] text-[#738496]">
                        {item.isCitizenExposed ? 'Citizen-visible' : 'Internal only'}
                      </p>
                    </button>
                  ))}
                </div>
              </div>
            );
          })}
        </div>
      )}

      {selected && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-[#091A2E]/75 p-4">
          <div className="w-full max-w-[360px] rounded-[18px] bg-white p-4 shadow-xl">
            <div className="flex items-center justify-between gap-2">
              <div className="min-w-0">
                <p className="text-[11px] font-bold text-[#0F2744]">
                  {EVIDENCE_TYPE_LABELS[selected.evidenceType]}
                </p>
                <p className="truncate text-xs font-semibold text-[#102033]">
                  {selected.fileName}
                </p>
              </div>
              <button
                type="button"
                onClick={() => setSelected(null)}
                className="flex h-8 w-8 items-center justify-center rounded-lg text-[#516275] hover:bg-[#F6F8FB]"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
            <img
              src={selected.dataUrl}
              alt={selected.fileName}
              className="mt-2.5 max-h-[280px] w-full rounded-[12px] bg-[#F6F8FB] object-contain"
            />
            <p className="mt-2 text-[11px] text-[#738496] tabular-nums">
              {selected.mimeType} · {formatBytesReadable(selected.fileSizeBytes)} · By{' '}
              {selected.uploadedByName}
            </p>
          </div>
        </div>
      )}
    </section>
  );
};
