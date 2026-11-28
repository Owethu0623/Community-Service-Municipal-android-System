import React, { useMemo, useRef, useState } from 'react';
import {
  AlertCircle,
  ArrowLeft,
  Camera,
  CheckCircle2,
  Info,
  LocateFixed,
  X
} from 'lucide-react';
import {
  AuthenticatedUser,
  MAINTENANCE_CATEGORIES_SEED,
  MUNICIPAL_WARDS,
  MaintenanceAttachmentRecord,
  MaintenanceCategoryRecord,
  MaintenanceRequestRecord
} from '../../types';
import { formatBytesReadable } from './maintenanceUi';

const MAX_PHOTOS = 5;
const MAX_PHOTO_BYTES = 5 * 1024 * 1024;
const ALLOWED_MIME_TYPES = new Set(['image/jpeg', 'image/jpg', 'image/png', 'image/webp']);

interface StagedPhoto {
  localId: string;
  existingAttachmentId?: number;
  fileName: string;
  dataUrl: string;
  mimeType: string;
  fileSizeBytes: number;
}

export interface MaintenanceSubmitPayload {
  categoryId: number;
  title: string;
  description: string;
  streetName: string;
  suburbOrArea: string;
  locationDescription: string;
  municipalWard: string | null;
  additionalInstructions: string | null;
  latitude: number | null;
  longitude: number | null;
  locationSource: string;
  photos: StagedPhoto[];
}

interface SubmitMaintenanceRequestViewProps {
  currentUser: AuthenticatedUser | null;
  categories?: MaintenanceCategoryRecord[];
  initialCategoryId: number | null;
  editingRequest: MaintenanceRequestRecord | null;
  onBack: () => void;
  onSubmitNew: (payload: MaintenanceSubmitPayload) => {
    ok: boolean;
    error?: string;
    requestId?: number;
    requestReference?: string;
  };
  onSaveEdit: (
    requestId: number,
    payload: MaintenanceSubmitPayload
  ) => { ok: boolean; error?: string; message?: string };
  onOpenRequestDetail: (requestId: number) => void;
  onOpenMyRequests: () => void;
  onReturnToDashboard: () => void;
}

export const SubmitMaintenanceRequestView: React.FC<SubmitMaintenanceRequestViewProps> = ({
  currentUser,
  categories = MAINTENANCE_CATEGORIES_SEED,
  initialCategoryId,
  editingRequest,
  onBack,
  onSubmitNew,
  onSaveEdit,
  onOpenRequestDetail,
  onOpenMyRequests,
  onReturnToDashboard
}) => {
  const isEditMode = Boolean(editingRequest);
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const [step, setStep] = useState<'form' | 'review' | 'confirmed'>('form');
  const [categoryId, setCategoryId] = useState<number>(
    editingRequest?.categoryId ?? initialCategoryId ?? categories[0]?.categoryId ?? 1
  );
  const [title, setTitle] = useState(editingRequest?.title ?? '');
  const [description, setDescription] = useState(editingRequest?.description ?? '');
  const [streetName, setStreetName] = useState(editingRequest?.location.streetName ?? '');
  const [suburbOrArea, setSuburbOrArea] = useState(editingRequest?.location.suburbOrArea ?? '');
  const [locationDescription, setLocationDescription] = useState(
    editingRequest?.location.locationDescription ?? ''
  );
  const [municipalWard, setMunicipalWard] = useState(editingRequest?.location.municipalWard ?? '');
  const [additionalInstructions, setAdditionalInstructions] = useState(
    editingRequest?.location.additionalInstructions ?? ''
  );
  const [latitude, setLatitude] = useState<number | null>(
    editingRequest?.location.latitude ?? null
  );
  const [longitude, setLongitude] = useState<number | null>(
    editingRequest?.location.longitude ?? null
  );
  const [locationSource, setLocationSource] = useState<string>(
    editingRequest?.location.locationSource ?? 'MANUAL'
  );
  const [locationNote, setLocationNote] = useState<string | null>(null);
  const [photos, setPhotos] = useState<StagedPhoto[]>(() =>
    editingRequest
      ? editingRequest.attachments.map((att: MaintenanceAttachmentRecord) => ({
          localId: `existing_${att.attachmentId}`,
          existingAttachmentId: att.attachmentId,
          fileName: att.fileName,
          dataUrl: att.dataUrl,
          mimeType: att.mimeType,
          fileSizeBytes: att.fileSizeBytes
        }))
      : []
  );
  const [photoError, setPhotoError] = useState<string | null>(null);
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [submitError, setSubmitError] = useState<string | null>(null);
  const [confirmedInfo, setConfirmedInfo] = useState<{
    requestId: number;
    reference: string;
    message: string;
  } | null>(null);

  const selectedCategory = useMemo(
    () => categories.find((c) => c.categoryId === categoryId) ?? categories[0],
    [categories, categoryId]
  );

  const validateAll = (): boolean => {
    const nextErrors: Record<string, string> = {};
    if (title.trim().length < 5) nextErrors.title = 'Request title must be at least 5 characters.';
    if (title.trim().length > 100) nextErrors.title = 'Request title cannot exceed 100 characters.';
    if (description.trim().length < 15) {
      nextErrors.description = 'Provide at least 15 characters describing the problem.';
    }
    if (streetName.trim().length < 3) {
      nextErrors.streetName = 'Street name or nearest road is required.';
    }
    if (suburbOrArea.trim().length < 2) {
      nextErrors.suburbOrArea = 'Suburb or area is required.';
    }
    if (locationDescription.trim().length < 5) {
      nextErrors.locationDescription = 'Provide at least 5 characters describing the exact spot.';
    }
    setErrors(nextErrors);
    if (Object.keys(nextErrors).length > 0) {
      setSubmitError('Please fix the highlighted fields before reviewing.');
      return false;
    }
    setSubmitError(null);
    return true;
  };

  const handleRequestBrowserLocation = () => {
    setLocationNote(null);
    if (!navigator.geolocation) {
      setLocationNote(
        'Device geolocation is unavailable in this browser. Manual street entry remains primary.'
      );
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        setLatitude(pos.coords.latitude);
        setLongitude(pos.coords.longitude);
        setLocationSource('MANUAL_WITH_GPS');
        setLocationNote('GPS coordinates captured. Manual street details remain primary.');
      },
      () => {
        setLocationNote(
          'Location permission declined or unavailable. Enter street, suburb, and location description manually.'
        );
      },
      { timeout: 6000 }
    );
  };

  const handleFilesSelected = async (fileList: FileList | null) => {
    if (!fileList || fileList.length === 0) return;
    setPhotoError(null);
    const remaining = MAX_PHOTOS - photos.length;
    if (remaining <= 0) {
      setPhotoError(`Maximum ${MAX_PHOTOS} photographs already attached.`);
      return;
    }

    const candidates = Array.from(fileList).slice(0, remaining);
    const added: StagedPhoto[] = [];
    const failures: string[] = [];

    for (const file of candidates) {
      const mime = (file.type || '').toLowerCase();
      if (!ALLOWED_MIME_TYPES.has(mime)) {
        failures.push(`"${file.name}" is unsupported. Use JPG, PNG, or WEBP.`);
        continue;
      }
      if (file.size <= 0 || file.size > MAX_PHOTO_BYTES) {
        failures.push(`"${file.name}" exceeds the 5 MB photograph limit.`);
        continue;
      }
      const dataUrl = await new Promise<string | null>((resolve) => {
        const reader = new FileReader();
        reader.onload = () => resolve(typeof reader.result === 'string' ? reader.result : null);
        reader.onerror = () => resolve(null);
        reader.readAsDataURL(file);
      });
      if (!dataUrl) {
        failures.push(`Unable to read "${file.name}".`);
        continue;
      }
      added.push({
        localId: `photo_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`,
        fileName: file.name,
        dataUrl,
        mimeType: mime === 'image/jpg' ? 'image/jpeg' : mime,
        fileSizeBytes: file.size
      });
    }

    if (fileList.length > remaining) {
      failures.push(`Only ${MAX_PHOTOS} photographs can be attached per request.`);
    }

    if (added.length > 0) setPhotos((prev) => [...prev, ...added]);
    if (failures.length > 0) setPhotoError(failures[0]);
    if (fileInputRef.current) fileInputRef.current.value = '';
  };

  const handleConfirmSubmit = () => {
    if (!currentUser) {
      setSubmitError('Active citizen session expired. Sign in again to submit.');
      return;
    }
    const payload: MaintenanceSubmitPayload = {
      categoryId,
      title: title.trim(),
      description: description.trim(),
      streetName: streetName.trim(),
      suburbOrArea: suburbOrArea.trim(),
      locationDescription: locationDescription.trim(),
      municipalWard: municipalWard.trim() || null,
      additionalInstructions: additionalInstructions.trim() || null,
      latitude,
      longitude,
      locationSource,
      photos
    };

    if (editingRequest) {
      const res = onSaveEdit(editingRequest.requestId, payload);
      if (!res.ok) {
        setSubmitError(res.error || 'Unable to save request updates.');
        return;
      }
      setConfirmedInfo({
        requestId: editingRequest.requestId,
        reference: editingRequest.requestReference,
        message: res.message || `Request ${editingRequest.requestReference} updated successfully.`
      });
      setStep('confirmed');
    } else {
      const res = onSubmitNew(payload);
      if (!res.ok || !res.requestId || !res.requestReference) {
        setSubmitError(res.error || 'Unable to submit maintenance request.');
        return;
      }
      setConfirmedInfo({
        requestId: res.requestId,
        reference: res.requestReference,
        message: `Your maintenance service request has been recorded and assigned reference ${res.requestReference}.`
      });
      setStep('confirmed');
    }
  };

  const topBarTitle =
    step === 'form'
      ? isEditMode
        ? 'Edit Maintenance Request'
        : 'Report Maintenance Issue'
      : step === 'review'
      ? isEditMode
        ? 'Review Request Updates'
        : 'Review Before Submitting'
      : isEditMode
      ? 'Request Updated'
      : 'Request Submitted';

  return (
    <div className="flex min-h-full flex-col bg-[#F6F8FB]">
      <header className="sticky top-0 z-20 flex h-14 items-center bg-[#0F2744] px-3 text-white">
        {step !== 'confirmed' ? (
          <button
            type="button"
            onClick={() => (step === 'review' ? setStep('form') : onBack())}
            aria-label="Back"
            className="flex h-11 w-11 items-center justify-center rounded-lg hover:bg-white/10"
          >
            <ArrowLeft className="h-5 w-5" />
          </button>
        ) : (
          <div className="w-11" />
        )}
        <h1 className="flex-1 truncate text-center text-base font-semibold">{topBarTitle}</h1>
        <div className="w-11" />
      </header>

      <div className="flex flex-col gap-4 px-4 py-4">
        {!currentUser && (
          <div className="flex items-start gap-2.5 rounded-[14px] bg-[#FEE2E2] p-3.5 text-[#B91C1C]">
            <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
            <p className="text-xs leading-relaxed">
              Sign in with a Citizen account before submitting a maintenance service request.
            </p>
          </div>
        )}

        {step === 'form' && (
          <>
            {isEditMode && editingRequest && (
              <div className="flex items-start gap-2.5 rounded-[14px] bg-[#EEF4FB] p-3.5 text-[#0F2744]">
                <Info className="mt-0.5 h-4 w-4 shrink-0" />
                <p className="text-xs leading-relaxed">
                  Editing <strong className="font-mono-code">{editingRequest.requestReference}</strong>{' '}
                  prior to municipal assessment.
                </p>
              </div>
            )}

            {submitError && (
              <div className="flex items-start gap-2.5 rounded-[14px] bg-[#FEE2E2] p-3.5 text-[#B91C1C]">
                <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
                <p className="text-xs leading-relaxed">{submitError}</p>
              </div>
            )}

            {/* 1. Problem Details */}
            <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
              <h2 className="text-sm font-semibold text-[#0F2744]">1. Problem Details</h2>

              <label className="mt-3 block text-xs font-medium text-[#102033]">
                Maintenance Category *
                <select
                  value={categoryId}
                  onChange={(e) => setCategoryId(Number(e.target.value))}
                  className="mt-1 min-h-[44px] w-full rounded-[10px] border border-[#D5DEE9] bg-white px-3 text-xs text-[#102033] focus:border-[#0F2744] focus:outline-none"
                >
                  {categories.map((cat) => (
                    <option key={cat.categoryId} value={cat.categoryId}>
                      {cat.name}
                    </option>
                  ))}
                </select>
                {selectedCategory && (
                  <span className="mt-1 block text-[11px] font-normal text-[#516275]">
                    {selectedCategory.subTypesSummary}
                  </span>
                )}
              </label>

              <label className="mt-3 block text-xs font-medium text-[#102033]">
                Request Title *
                <input
                  type="text"
                  value={title}
                  onChange={(e) => {
                    setTitle(e.target.value);
                    setErrors((p) => ({ ...p, title: '' }));
                  }}
                  placeholder="e.g. Burst water pipe near Oak Avenue corner"
                  className="mt-1 min-h-[44px] w-full rounded-[10px] border border-[#D5DEE9] bg-white px-3 text-xs text-[#102033] focus:border-[#0F2744] focus:outline-none"
                />
                {errors.title && (
                  <span className="mt-1 block text-[11px] text-[#B91C1C]">{errors.title}</span>
                )}
              </label>

              <label className="mt-3 block text-xs font-medium text-[#102033]">
                Problem Description *
                <textarea
                  rows={4}
                  value={description}
                  onChange={(e) => {
                    setDescription(e.target.value);
                    setErrors((p) => ({ ...p, description: '' }));
                  }}
                  placeholder="Describe severity, visible damage, safety risks, and duration..."
                  className="mt-1 w-full rounded-[10px] border border-[#D5DEE9] bg-white p-3 text-xs text-[#102033] focus:border-[#0F2744] focus:outline-none"
                />
                {errors.description ? (
                  <span className="mt-1 block text-[11px] text-[#B91C1C]">
                    {errors.description}
                  </span>
                ) : (
                  <span className="mt-1 block text-[11px] font-normal text-[#738496] tabular-nums">
                    {description.length}/1500 characters (minimum 15)
                  </span>
                )}
              </label>
            </section>

            {/* 2. Problem Location */}
            <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
              <h2 className="text-sm font-semibold text-[#0F2744]">2. Problem Location</h2>

              <label className="mt-3 block text-xs font-medium text-[#102033]">
                Street Name / Nearest Road *
                <input
                  type="text"
                  value={streetName}
                  onChange={(e) => {
                    setStreetName(e.target.value);
                    setErrors((p) => ({ ...p, streetName: '' }));
                  }}
                  placeholder="e.g. 48 Jacaranda Road"
                  className="mt-1 min-h-[44px] w-full rounded-[10px] border border-[#D5DEE9] bg-white px-3 text-xs text-[#102033] focus:border-[#0F2744] focus:outline-none"
                />
                {errors.streetName && (
                  <span className="mt-1 block text-[11px] text-[#B91C1C]">{errors.streetName}</span>
                )}
              </label>

              <label className="mt-3 block text-xs font-medium text-[#102033]">
                Suburb / Area *
                <input
                  type="text"
                  value={suburbOrArea}
                  onChange={(e) => {
                    setSuburbOrArea(e.target.value);
                    setErrors((p) => ({ ...p, suburbOrArea: '' }));
                  }}
                  placeholder="e.g. Westview North"
                  className="mt-1 min-h-[44px] w-full rounded-[10px] border border-[#D5DEE9] bg-white px-3 text-xs text-[#102033] focus:border-[#0F2744] focus:outline-none"
                />
                {errors.suburbOrArea && (
                  <span className="mt-1 block text-[11px] text-[#B91C1C]">
                    {errors.suburbOrArea}
                  </span>
                )}
              </label>

              <label className="mt-3 block text-xs font-medium text-[#102033]">
                Exact Location Description *
                <input
                  type="text"
                  value={locationDescription}
                  onChange={(e) => {
                    setLocationDescription(e.target.value);
                    setErrors((p) => ({ ...p, locationDescription: '' }));
                  }}
                  placeholder="e.g. Opposite municipal library entrance, south kerb"
                  className="mt-1 min-h-[44px] w-full rounded-[10px] border border-[#D5DEE9] bg-white px-3 text-xs text-[#102033] focus:border-[#0F2744] focus:outline-none"
                />
                {errors.locationDescription && (
                  <span className="mt-1 block text-[11px] text-[#B91C1C]">
                    {errors.locationDescription}
                  </span>
                )}
              </label>

              <label className="mt-3 block text-xs font-medium text-[#102033]">
                Municipal Ward (Optional)
                <select
                  value={municipalWard}
                  onChange={(e) => setMunicipalWard(e.target.value)}
                  className="mt-1 min-h-[44px] w-full rounded-[10px] border border-[#D5DEE9] bg-white px-3 text-xs text-[#102033] focus:border-[#0F2744] focus:outline-none"
                >
                  <option value="">Not specified</option>
                  {MUNICIPAL_WARDS.map((w) => (
                    <option key={w} value={w}>
                      {w}
                    </option>
                  ))}
                </select>
              </label>

              <label className="mt-3 block text-xs font-medium text-[#102033]">
                Additional Instructions (Optional)
                <input
                  type="text"
                  value={additionalInstructions}
                  onChange={(e) => setAdditionalInstructions(e.target.value)}
                  placeholder="e.g. Landmark or daytime access note"
                  className="mt-1 min-h-[44px] w-full rounded-[10px] border border-[#D5DEE9] bg-white px-3 text-xs text-[#102033] focus:border-[#0F2744] focus:outline-none"
                />
              </label>

              <div className="mt-3 rounded-[12px] border border-[#D5DEE9] bg-[#EEF4FB] p-3">
                <div className="flex items-center gap-2 text-xs font-semibold text-[#0F2744]">
                  <LocateFixed className="h-4 w-4" />
                  <span>Optional GPS Coordinates</span>
                </div>
                {latitude !== null && longitude !== null ? (
                  <div className="mt-1.5">
                    <p className="font-mono-code text-[11px] font-semibold text-[#166534] tabular-nums">
                      Attached: {latitude.toFixed(5)}, {longitude.toFixed(5)}
                    </p>
                    <button
                      type="button"
                      onClick={() => {
                        setLatitude(null);
                        setLongitude(null);
                        setLocationSource('MANUAL');
                        setLocationNote('GPS coordinates removed.');
                      }}
                      className="mt-1 text-xs font-semibold text-[#2B5B84] hover:underline"
                    >
                      Remove GPS Coordinates
                    </button>
                  </div>
                ) : (
                  <button
                    type="button"
                    onClick={handleRequestBrowserLocation}
                    className="mt-2 flex min-h-[42px] w-full items-center justify-center rounded-[10px] border border-[#0F2744] bg-white px-3 text-xs font-semibold text-[#0F2744] hover:bg-[#F6F8FB]"
                  >
                    Use Current Device Location (Optional)
                  </button>
                )}
                {locationNote && (
                  <p className="mt-1.5 text-[11px] leading-relaxed text-[#516275]">
                    {locationNote}
                  </p>
                )}
              </div>
            </section>

            {/* 3. Photographs */}
            <section className="rounded-[16px] border border-[#E4EAF2] bg-white p-4">
              <div className="flex items-center justify-between gap-2">
                <div>
                  <h2 className="text-sm font-semibold text-[#0F2744]">
                    3. Supporting Photographs (Optional)
                  </h2>
                  <p className="text-[11px] text-[#516275]">
                    Up to {MAX_PHOTOS} images (JPG, PNG, WEBP · max 5 MB each)
                  </p>
                </div>
                <span className="font-mono-code text-xs font-semibold text-[#0F2744] tabular-nums">
                  {photos.length}/{MAX_PHOTOS}
                </span>
              </div>

              {photoError && (
                <div className="mt-2.5 flex items-start gap-2 rounded-[10px] bg-[#FEE2E2] p-2.5 text-[11px] text-[#B91C1C]">
                  <AlertCircle className="mt-0.5 h-3.5 w-3.5 shrink-0" />
                  <span>{photoError}</span>
                </div>
              )}

              {photos.length > 0 && (
                <div className="mt-3 flex gap-2.5 overflow-x-auto pb-1">
                  {photos.map((photo) => (
                    <div
                      key={photo.localId}
                      className="relative w-[124px] shrink-0 rounded-[12px] border border-[#E4EAF2] bg-[#F6F8FB] p-2"
                    >
                      <img
                        src={photo.dataUrl}
                        alt={photo.fileName}
                        className="h-20 w-full rounded-[8px] object-cover"
                      />
                      <button
                        type="button"
                        aria-label={`Remove ${photo.fileName}`}
                        onClick={() =>
                          setPhotos((prev) => prev.filter((p) => p.localId !== photo.localId))
                        }
                        className="absolute right-3 top-3 flex h-6 w-6 items-center justify-center rounded-full bg-[#FEE2E2] text-[#B91C1C] shadow"
                      >
                        <X className="h-3.5 w-3.5" />
                      </button>
                      <p className="mt-1.5 truncate text-[11px] font-medium text-[#102033]">
                        {photo.fileName}
                      </p>
                      <p className="text-[10px] text-[#738496] tabular-nums">
                        {formatBytesReadable(photo.fileSizeBytes)}
                      </p>
                    </div>
                  ))}
                </div>
              )}

              <input
                ref={fileInputRef}
                type="file"
                accept="image/jpeg,image/png,image/webp"
                multiple
                className="hidden"
                onChange={(e) => handleFilesSelected(e.target.files)}
              />

              <button
                type="button"
                disabled={photos.length >= MAX_PHOTOS}
                onClick={() => fileInputRef.current?.click()}
                className="mt-3 flex min-h-[44px] w-full items-center justify-center gap-2 rounded-[12px] border border-[#0F2744] bg-white px-4 text-xs font-semibold text-[#0F2744] hover:bg-[#EEF4FB] disabled:opacity-45"
              >
                <Camera className="h-4 w-4" />
                <span>Add Photographs from Device</span>
              </button>
            </section>

            <button
              type="button"
              onClick={() => {
                if (validateAll()) setStep('review');
              }}
              className="flex min-h-[48px] w-full items-center justify-center rounded-[12px] bg-[#0F2744] px-4 text-sm font-semibold text-white hover:bg-[#1B3B63]"
            >
              {isEditMode ? 'Review Changes' : 'Review Before Submission'}
            </button>
          </>
        )}

        {step === 'review' && (
          <>
            <div className="flex items-start gap-2.5 rounded-[14px] bg-[#EEF4FB] p-3.5 text-[#0F2744]">
              <Info className="mt-0.5 h-4 w-4 shrink-0" />
              <p className="text-xs leading-relaxed">
                Verify your category, street location, and photographs before creating your
                municipal service ticket.
              </p>
            </div>

            {submitError && (
              <div className="flex items-start gap-2.5 rounded-[14px] bg-[#FEE2E2] p-3.5 text-[#B91C1C]">
                <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
                <p className="text-xs leading-relaxed">{submitError}</p>
              </div>
            )}

            <section className="flex flex-col gap-3 rounded-[16px] border border-[#E4EAF2] bg-white p-4">
              <h2 className="text-sm font-semibold text-[#0F2744]">
                Summary of Maintenance Request
              </h2>
              <ReviewRow label="Service Category" value={selectedCategory?.name ?? 'Category'} />
              <ReviewRow label="Title" value={title.trim()} />
              <ReviewRow label="Description" value={description.trim()} />
              <ReviewRow label="Street / Nearest Road" value={streetName.trim()} />
              <ReviewRow label="Suburb / Area" value={suburbOrArea.trim()} />
              <ReviewRow label="Location Description" value={locationDescription.trim()} />
              {municipalWard && <ReviewRow label="Municipal Ward" value={municipalWard} />}
              {additionalInstructions.trim() && (
                <ReviewRow label="Additional Instructions" value={additionalInstructions.trim()} />
              )}
              {latitude !== null && longitude !== null && (
                <ReviewRow
                  label="GPS Coordinates"
                  value={`${latitude.toFixed(5)}, ${longitude.toFixed(5)}`}
                />
              )}
              <ReviewRow
                label="Supporting Photographs"
                value={photos.length === 0 ? 'None attached' : `${photos.length} photograph(s)`}
              />
              {photos.length > 0 && (
                <div className="flex gap-2 overflow-x-auto">
                  {photos.map((p) => (
                    <img
                      key={p.localId}
                      src={p.dataUrl}
                      alt={p.fileName}
                      className="h-16 w-16 shrink-0 rounded-[8px] border border-[#E4EAF2] object-cover"
                    />
                  ))}
                </div>
              )}
            </section>

            <button
              type="button"
              onClick={handleConfirmSubmit}
              className="flex min-h-[48px] w-full items-center justify-center rounded-[12px] bg-[#0F2744] px-4 text-sm font-semibold text-white hover:bg-[#1B3B63]"
            >
              {isEditMode ? 'Save Request Updates' : 'Confirm & Submit Request'}
            </button>
            <button
              type="button"
              onClick={() => setStep('form')}
              className="flex min-h-[46px] w-full items-center justify-center rounded-[12px] border border-[#0F2744] bg-white px-4 text-sm font-semibold text-[#0F2744] hover:bg-[#EEF4FB]"
            >
              Back to Edit Details
            </button>
          </>
        )}

        {step === 'confirmed' && confirmedInfo && (
          <div className="flex flex-col gap-3">
            <section className="rounded-[16px] border border-[#166534]/35 bg-[#DCFCE7]/55 p-4">
              <div className="flex items-center gap-3">
                <CheckCircle2 className="h-8 w-8 shrink-0 text-[#166534]" />
                <div>
                  <p className="text-base font-bold text-[#166534]">
                    {isEditMode ? 'Request Updated' : 'Maintenance Request Submitted'}
                  </p>
                  <p className="font-mono-code text-sm font-bold text-[#0F2744] tabular-nums">
                    Reference: {confirmedInfo.reference}
                  </p>
                </div>
              </div>
              <p className="mt-3 text-xs leading-relaxed text-[#102033]">{confirmedInfo.message}</p>
              <div className="mt-3 rounded-[12px] border border-[#E4EAF2] bg-white p-3 text-xs">
                <p className="font-semibold text-[#102033]">{title.trim()}</p>
                <p className="mt-0.5 text-[#516275]">
                  {streetName.trim()}, {suburbOrArea.trim()}
                </p>
              </div>
            </section>

            <button
              type="button"
              onClick={() => onOpenRequestDetail(confirmedInfo.requestId)}
              className="flex min-h-[48px] w-full items-center justify-center rounded-[12px] bg-[#0F2744] px-4 text-sm font-semibold text-white hover:bg-[#1B3B63]"
            >
              View Request Details &amp; Timeline
            </button>
            <button
              type="button"
              onClick={onOpenMyRequests}
              className="flex min-h-[46px] w-full items-center justify-center rounded-[12px] border border-[#0F2744] bg-white px-4 text-sm font-semibold text-[#0F2744] hover:bg-[#EEF4FB]"
            >
              View My Maintenance Requests
            </button>
            <button
              type="button"
              onClick={onReturnToDashboard}
              className="min-h-[42px] w-full text-xs font-semibold text-[#2B5B84] hover:underline"
            >
              Return to Citizen Dashboard
            </button>
          </div>
        )}
      </div>
    </div>
  );
};

const ReviewRow: React.FC<{ label: string; value: string }> = ({ label, value }) => (
  <div>
    <p className="text-[11px] font-medium text-[#738496]">{label}</p>
    <p className="mt-0.5 text-xs text-[#102033]">{value}</p>
  </div>
);
