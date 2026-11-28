import React, { useState } from 'react';
import {
  AlertCircle,
  ArrowLeft,
  CheckCircle2,
  HardHat,
  Info,
  MapPin,
  X
} from 'lucide-react';
import {
  AuthenticatedUser,
  MAINTENANCE_CATEGORIES_SEED,
  MAINTENANCE_STATUS_META,
  MaintenanceAttachmentRecord,
  MaintenanceRequestRecord
} from '../../types';
import {
  MaintenancePriorityBadge,
  MaintenanceStatusBadge,
  formatBytesReadable
} from './maintenanceUi';

interface MaintenanceRequestDetailViewProps {
  currentUser: AuthenticatedUser | null;
  request: MaintenanceRequestRecord | null;
  onBack: () => void;
  onEditRequest: (requestId: number, categoryId: number) => void;
  onCancelOrRequestCancellation: (
    requestId: number,
    reason: string
  ) => { ok: boolean; error?: string; message?: string };
  onAddFollowUpComment: (
    requestId: number,
    commentText: string
  ) => { ok: boolean; error?: string; message?: string };
}

export const MaintenanceRequestDetailView: React.FC<MaintenanceRequestDetailViewProps> = ({
  currentUser,
  request,
  onBack,
  onEditRequest,
  onCancelOrRequestCancellation,
  onAddFollowUpComment
}) => {
  const [followUpText, setFollowUpText] = useState('');
  const [actionSuccess, setActionSuccess] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);
  const [showCancelModal, setShowCancelModal] = useState(false);
  const [cancelReason, setCancelReason] = useState('');
  const [enlargedPhoto, setEnlargedPhoto] = useState<MaintenanceAttachmentRecord | null>(null);

  const isAuthorizedOwner =
    Boolean(currentUser) && Boolean(request) && request?.citizenUserId === currentUser?.userId;

  if (!request || !isAuthorizedOwner) {
    return (
      <div className="flex min-h-full flex-col bg-[#F6F8FB]">
        <header className="sticky top-0 z-20 flex h-14 items-center bg-[#0F2744] px-3 text-white">
          <button
            type="button"
            onClick={onBack}
            aria-label="Back"
            className="flex h-11 w-11 items-center justify-center rounded-lg hover:bg-white/10"
          >
            <ArrowLeft className="h-5 w-5" />
          </button>
          <h1 className="flex-1 truncate text-center text-base font-semibold">Request Details</h1>
          <div className="w-11" />
        </header>
        <div className="p-4">
          <div className="flex items-start gap-2.5 rounded-[14px] bg-[#FEE2E2] p-4 text-[#B91C1C]">
            <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
            <p className="text-xs leading-relaxed">
              This maintenance request could not be found for the active citizen account.
            </p>
          </div>
        </div>
      </div>
    );
  }

  const statusMeta = MAINTENANCE_STATUS_META[request.currentStatus];
  const category = MAINTENANCE_CATEGORIES_SEED.find((c) => c.categoryId === request.categoryId);
  const visibleHistory = request.statusHistory.filter((h) => h.isCitizenVisible);
  const publicComments = request.comments.filter((c) => c.commentVisibility === 'CITIZEN_PUBLIC');
  const exposedEvidence = (request.evidence ?? []).filter((e) => e.isCitizenExposed);

  const handleConfirmCancel = () => {
    setActionError(null);
    setActionSuccess(null);
    const res = onCancelOrRequestCancellation(request.requestId, cancelReason);
    setShowCancelModal(false);
    setCancelReason('');
    if (!res.ok) {
      setActionError(res.error || 'Unable to process cancellation.');
    } else {
      setActionSuccess(res.message || 'Request updated.');
    }
  };

  const handleSubmitNote = () => {
    setActionError(null);
    setActionSuccess(null);
    const res = onAddFollowUpComment(request.requestId, followUpText);
    if (!res.ok) {
      setActionError(res.error || 'Unable to save follow-up note.');
    } else {
      setFollowUpText('');
      setActionSuccess(res.message || 'Follow-up note added.');
    }
  };

  return (
    <div className="relative flex min-h-full flex-col bg-[#F6F8FB]">
      <header className="sticky top-0 z-20 flex h-14 items-center bg-[#0F2744] px-3 text-white">
        <button
          type="button"
          onClick={onBack}
          aria-label="Back"
          className="flex h-11 w-11 items-center justify-center rounded-lg hover:bg-white/10"
        >
          <ArrowLeft className="h-5 w-5" />
        </button>
        <h1 className="font-mono-code flex-1 truncate text-center text-base font-semibold">
          {request.requestReference}
        </h1>
        <div className="w-11" />
      </header>

      <div className="flex flex-col gap-3.5 px-4 py-4">
        {actionSuccess && (
          <div className="flex items-start gap-2.5 rounded-[14px] bg-[#DCFCE7] p-3.5 text-[#166534]">
            <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0" />
            <p className="text-xs leading-relaxed">{actionSuccess}</p>
          </div>
        )}

        {actionError && (
          <div className="flex items-start gap-2.5 rounded-[14px] bg-[#FEE2E2] p-3.5 text-[#B91C1C]">
            <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
            <p className="text-xs leading-relaxed">{actionError}</p>
          </div>
        )}

        {/* Header Card */}
        <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
          <div className="flex items-center justify-between gap-2">
            <span className="font-mono-code rounded-[6px] bg-[#EEF4FB] px-2.5 py-1 text-xs font-bold text-[#0F2744] tabular-nums">
              {request.requestReference}
            </span>
            <MaintenanceStatusBadge status={request.currentStatus} />
          </div>

          <h2 className="mt-2.5 text-base font-bold text-[#102033]">{request.title}</h2>
          <div className="mt-1.5 flex flex-wrap items-center gap-2">
            <span className="text-xs font-semibold text-[#0F2744]">
              {category?.name ?? 'Municipal Service'}
            </span>
            {request.currentPriority && (
              <MaintenancePriorityBadge priority={request.currentPriority} />
            )}
          </div>

          <div className="mt-3 rounded-[10px] bg-[#EEF4FB] p-3 text-xs text-[#0F2744]">
            {statusMeta.citizenDescription}
          </div>

          <div className="mt-3">
            <p className="text-[11px] font-medium text-[#738496]">Problem Description</p>
            <p className="mt-1 text-xs leading-relaxed text-[#102033]">{request.description}</p>
          </div>

          {(request.assignedDepartmentName || request.assignedTechnicianPublicLabel) && (
            <div className="mt-3 flex items-start gap-2.5 rounded-[10px] bg-[#EDF1F7] p-3">
              <HardHat className="mt-0.5 h-4 w-4 shrink-0 text-[#0F2744]" />
              <div className="text-xs">
                {request.assignedDepartmentName && (
                  <p className="font-semibold text-[#102033]">
                    Department: {request.assignedDepartmentName}
                  </p>
                )}
                {request.assignedTechnicianPublicLabel && (
                  <p className="text-[#516275]">Crew: {request.assignedTechnicianPublicLabel}</p>
                )}
              </div>
            </div>
          )}

          <p className="mt-3 text-[11px] text-[#738496] tabular-nums">
            Submitted: {new Date(request.submittedAtEpochMillis).toLocaleString()} · Updated:{' '}
            {new Date(request.updatedAtEpochMillis).toLocaleString()}
          </p>
        </section>

        {/* Location */}
        <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
          <div className="flex items-center gap-2 text-sm font-semibold text-[#0F2744]">
            <MapPin className="h-4 w-4" />
            <span>Location Details</span>
          </div>
          <p className="mt-2 text-xs font-semibold text-[#102033]">
            {request.location.streetName}, {request.location.suburbOrArea}
          </p>
          <p className="mt-1 text-xs leading-relaxed text-[#516275]">
            {request.location.locationDescription}
          </p>
          {request.location.municipalWard && (
            <p className="mt-1.5 text-xs font-medium text-[#0F2744]">
              Municipal Ward: {request.location.municipalWard}
            </p>
          )}
          {request.location.additionalInstructions && (
            <p className="mt-1 text-xs text-[#516275]">
              Access Notes: {request.location.additionalInstructions}
            </p>
          )}
          {request.location.latitude !== null && request.location.longitude !== null && (
            <p className="font-mono-code mt-1 text-[11px] text-[#738496] tabular-nums">
              GPS: {request.location.latitude.toFixed(5)}, {request.location.longitude.toFixed(5)}
            </p>
          )}
        </section>

        {/* Photos */}
        <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
          <h3 className="text-sm font-semibold text-[#0F2744]">
            Uploaded Photographs ({request.attachments.length})
          </h3>
          {request.attachments.length === 0 ? (
            <p className="mt-1.5 text-xs text-[#516275]">
              No photographs were attached to this service request.
            </p>
          ) : (
            <div className="mt-2.5 flex gap-2.5 overflow-x-auto pb-1">
              {request.attachments.map((att) => (
                <button
                  key={att.attachmentId}
                  type="button"
                  onClick={() => setEnlargedPhoto(att)}
                  className="w-28 shrink-0 text-left"
                >
                  <img
                    src={att.dataUrl}
                    alt={att.fileName}
                    className="h-20 w-28 rounded-[10px] border border-[#E4EAF2] object-cover"
                  />
                  <p className="mt-1 truncate text-[11px] text-[#516275]">{att.fileName}</p>
                </button>
              ))}
            </div>
          )}
        </section>

        {exposedEvidence.length > 0 && (
          <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
            <h3 className="text-sm font-semibold text-[#0F2744]">
              Municipal Repair Photos ({exposedEvidence.length})
            </h3>
            <div className="mt-2.5 flex gap-2.5 overflow-x-auto pb-1">
              {exposedEvidence.map((ev) => (
                <button
                  key={ev.evidenceId}
                  type="button"
                  onClick={() =>
                    setEnlargedPhoto({
                      attachmentId: ev.evidenceId,
                      fileName: ev.fileName,
                      dataUrl: ev.dataUrl,
                      mimeType: ev.mimeType,
                      fileSizeBytes: ev.fileSizeBytes,
                      uploadedAtEpochMillis: ev.uploadedAtEpochMillis
                    })
                  }
                  className="w-28 shrink-0 text-left"
                >
                  <img
                    src={ev.dataUrl}
                    alt={ev.fileName}
                    className="h-20 w-28 rounded-[10px] border border-[#E4EAF2] object-cover"
                  />
                  <p className="mt-1 truncate text-[11px] text-[#516275]">{ev.fileName}</p>
                </button>
              ))}
            </div>
          </section>
        )}

        {/* Visual Status Timeline */}
        <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
          <h3 className="text-sm font-semibold text-[#0F2744]">Status Progress Timeline</h3>
          <div className="mt-3 flex flex-col">
            {visibleHistory.map((item, idx) => {
              const isLast = idx === visibleHistory.length - 1;
              return (
                <div key={item.statusHistoryId} className="flex gap-3">
                  <div className="flex flex-col items-center">
                    <span
                      className={`mt-1 h-3 w-3 shrink-0 rounded-full ${
                        isLast ? 'bg-[#0F2744]' : 'bg-[#DCE8F5]'
                      }`}
                    />
                    {!isLast && <span className="my-0.5 w-0.5 flex-1 bg-[#E4EAF2]" />}
                  </div>
                  <div className={`flex-1 ${isLast ? '' : 'pb-3.5'}`}>
                    <div className="flex flex-wrap items-center justify-between gap-1.5">
                      <MaintenanceStatusBadge status={item.newStatus} />
                      <span className="text-[11px] text-[#738496] tabular-nums">
                        {new Date(item.changedAtEpochMillis).toLocaleString(undefined, {
                          month: 'short',
                          day: 'numeric',
                          hour: '2-digit',
                          minute: '2-digit'
                        })}
                      </span>
                    </div>
                    <p className="mt-1 text-xs leading-relaxed text-[#102033]">
                      {item.changeReason}
                    </p>
                  </div>
                </div>
              );
            })}
          </div>
        </section>

        {/* Public Comments / Follow-up */}
        <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
          <div className="flex items-center gap-2 text-sm font-semibold text-[#0F2744]">
            <Info className="h-4 w-4" />
            <span>Citizen Updates &amp; Follow-Up Notes</span>
          </div>
          {publicComments.length === 0 ? (
            <p className="mt-1.5 text-xs text-[#516275]">
              No citizen-visible comments or updates yet.
            </p>
          ) : (
            <div className="mt-2.5 flex flex-col gap-2">
              {publicComments.map((comment) => (
                <div
                  key={comment.commentId}
                  className={`rounded-[12px] p-3 text-xs ${
                    comment.isCitizenAuthor ? 'bg-[#EEF4FB]' : 'bg-[#EDF1F7]'
                  }`}
                >
                  <div className="flex items-center justify-between gap-2 text-[11px]">
                    <span className="font-semibold text-[#0F2744]">
                      {comment.isCitizenAuthor ? 'You (Citizen)' : 'Municipal Service Update'}
                    </span>
                    <span className="text-[#738496] tabular-nums">
                      {new Date(comment.createdAtEpochMillis).toLocaleString(undefined, {
                        month: 'short',
                        day: 'numeric',
                        hour: '2-digit',
                        minute: '2-digit'
                      })}
                    </span>
                  </div>
                  <p className="mt-1 text-[#102033]">{comment.commentText}</p>
                </div>
              ))}
            </div>
          )}

          {!statusMeta.isTerminal && (
            <div className="mt-3">
              <textarea
                rows={2}
                value={followUpText}
                onChange={(e) => setFollowUpText(e.target.value)}
                placeholder="Add access update or additional context..."
                className="w-full rounded-[10px] border border-[#D5DEE9] bg-white p-2.5 text-xs text-[#102033] focus:border-[#0F2744] focus:outline-none"
              />
              <button
                type="button"
                disabled={followUpText.trim().length < 3}
                onClick={handleSubmitNote}
                className="mt-2 flex min-h-[42px] w-full items-center justify-center rounded-[10px] border border-[#0F2744] bg-white px-4 text-xs font-semibold text-[#0F2744] hover:bg-[#EEF4FB] disabled:opacity-45"
              >
                Post Follow-Up Note
              </button>
            </div>
          )}
        </section>

        {/* Actions */}
        {statusMeta.isCitizenEditable && (
          <button
            type="button"
            onClick={() => onEditRequest(request.requestId, request.categoryId)}
            className="flex min-h-[48px] w-full items-center justify-center rounded-[12px] bg-[#0F2744] px-4 text-sm font-semibold text-white hover:bg-[#1B3B63]"
          >
            Edit Request Details
          </button>
        )}

        {(statusMeta.isDirectCancelEligible ||
          statusMeta.isPostAssignmentCancellationRequestEligible) && (
          <button
            type="button"
            onClick={() => setShowCancelModal(true)}
            className="flex min-h-[46px] w-full items-center justify-center rounded-[12px] border border-[#B91C1C] bg-white px-4 text-sm font-semibold text-[#B91C1C] hover:bg-[#FEE2E2]/45"
          >
            {statusMeta.isDirectCancelEligible
              ? 'Cancel Maintenance Request'
              : 'Request Cancellation'}
          </button>
        )}
      </div>

      {/* Cancel Confirmation Modal */}
      {showCancelModal && (
        <div className="absolute inset-0 z-40 flex items-center justify-center bg-[#091A2E]/60 p-4">
          <div className="w-full max-w-[340px] rounded-[18px] bg-white p-5 shadow-xl">
            <h4 className="text-base font-bold text-[#102033]">
              {statusMeta.isDirectCancelEligible
                ? 'Cancel Service Request'
                : 'Request Cancellation'}
            </h4>
            <p className="mt-2 text-xs leading-relaxed text-[#516275]">
              {statusMeta.isDirectCancelEligible
                ? `Cancelling ${request.requestReference} preserves the ticket and status timeline in your history as Cancelled.`
                : `Field work is already ${statusMeta.citizenLabel.toLowerCase()}. Submitting this logs a cancellation request for supervisor review.`}
            </p>
            <textarea
              rows={3}
              value={cancelReason}
              onChange={(e) => setCancelReason(e.target.value)}
              placeholder="Provide cancellation reason (min 5 characters)..."
              className="mt-3 w-full rounded-[10px] border border-[#D5DEE9] p-2.5 text-xs text-[#102033] focus:border-[#0F2744] focus:outline-none"
            />
            <div className="mt-4 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setShowCancelModal(false)}
                className="min-h-[40px] rounded-[10px] px-3 text-xs font-semibold text-[#516275] hover:bg-[#F6F8FB]"
              >
                Keep Request
              </button>
              <button
                type="button"
                onClick={handleConfirmCancel}
                className="min-h-[40px] rounded-[10px] bg-[#B91C1C] px-3.5 text-xs font-semibold text-white hover:bg-[#991B1B]"
              >
                {statusMeta.isDirectCancelEligible ? 'Confirm Cancel' : 'Submit Request'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Enlarged Photo Modal */}
      {enlargedPhoto && (
        <div className="absolute inset-0 z-40 flex items-center justify-center bg-[#091A2E]/75 p-4">
          <div className="w-full max-w-[340px] rounded-[18px] bg-white p-4 shadow-xl">
            <div className="flex items-center justify-between gap-2">
              <p className="truncate text-xs font-semibold text-[#102033]">
                {enlargedPhoto.fileName}
              </p>
              <button
                type="button"
                onClick={() => setEnlargedPhoto(null)}
                className="flex h-8 w-8 items-center justify-center rounded-lg text-[#516275] hover:bg-[#F6F8FB]"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
            <img
              src={enlargedPhoto.dataUrl}
              alt={enlargedPhoto.fileName}
              className="mt-2.5 max-h-[280px] w-full rounded-[12px] object-contain bg-[#F6F8FB]"
            />
            <p className="mt-2 text-[11px] text-[#738496] tabular-nums">
              {enlargedPhoto.mimeType} · {formatBytesReadable(enlargedPhoto.fileSizeBytes)}
            </p>
          </div>
        </div>
      )}
    </div>
  );
};
