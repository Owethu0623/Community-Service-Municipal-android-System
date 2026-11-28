import React from 'react';
import {
  Building2,
  Construction,
  Droplets,
  Flame,
  Trash2,
  Wrench,
  Zap
} from 'lucide-react';
import {
  MAINTENANCE_STATUS_META,
  MaintenanceCategoryRecord,
  MaintenancePriority,
  MaintenanceRequestStatus
} from '../../types';

export function categoryIcon(iconKey: MaintenanceCategoryRecord['iconKey']) {
  switch (iconKey) {
    case 'ROAD':
      return Construction;
    case 'WATER':
      return Droplets;
    case 'ELECTRICITY':
      return Zap;
    case 'SEWERAGE':
      return Flame;
    case 'WASTE':
      return Trash2;
    case 'FACILITIES':
      return Building2;
    case 'OTHER':
    default:
      return Wrench;
  }
}

export function statusColors(status: MaintenanceRequestStatus): { bg: string; text: string } {
  switch (status) {
    case 'SUBMITTED':
      return { bg: '#EEF4FB', text: '#0F2744' };
    case 'UNDER_REVIEW':
    case 'APPROVED':
    case 'PLANNING':
      return { bg: '#DCE8F5', text: '#0F2744' };
    case 'INFORMATION_REQUIRED':
    case 'ON_HOLD':
    case 'RETURNED_FOR_REWORK':
      return { bg: '#FEF3C7', text: '#92400E' };
    case 'ASSIGNED':
    case 'ACKNOWLEDGED':
    case 'IN_PROGRESS':
    case 'COMPLETION_SUBMITTED':
    case 'VERIFICATION_REQUIRED':
      return { bg: '#DCE8F5', text: '#2B5B84' };
    case 'COMPLETED':
    case 'CLOSED':
      return { bg: '#DCFCE7', text: '#166534' };
    case 'REJECTED':
      return { bg: '#FEE2E2', text: '#B91C1C' };
    case 'CANCELLED':
      return { bg: '#EDF1F7', text: '#516275' };
  }
}

export const MaintenanceStatusBadge: React.FC<{ status: MaintenanceRequestStatus }> = ({
  status
}) => {
  const colors = statusColors(status);
  return (
    <span
      className="inline-flex items-center rounded-[6px] px-2 py-1 text-[11px] font-semibold"
      style={{ backgroundColor: colors.bg, color: colors.text }}
    >
      {MAINTENANCE_STATUS_META[status].citizenLabel}
    </span>
  );
};

export const MaintenancePriorityBadge: React.FC<{ priority: MaintenancePriority }> = ({
  priority
}) => {
  const styles: Record<MaintenancePriority, { bg: string; text: string; label: string }> = {
    URGENT: { bg: '#FEE2E2', text: '#B91C1C', label: 'Urgent Priority' },
    HIGH: { bg: '#FEF3C7', text: '#92400E', label: 'High Priority' },
    MEDIUM: { bg: '#EEF4FB', text: '#0F2744', label: 'Medium Priority' },
    LOW: { bg: '#EDF1F7', text: '#516275', label: 'Low Priority' }
  };
  const s = styles[priority];
  return (
    <span
      className="inline-flex items-center rounded-[6px] px-2 py-0.5 text-[11px] font-semibold"
      style={{ backgroundColor: s.bg, color: s.text }}
    >
      {s.label}
    </span>
  );
};

export function formatBytesReadable(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  const kb = bytes / 1024;
  if (kb < 1024) return `${Math.round(kb)} KB`;
  return `${(kb / 1024).toFixed(2)} MB`;
}
