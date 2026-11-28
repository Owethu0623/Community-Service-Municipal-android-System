export type MsmpRoute =
  | 'splash'
  | 'welcome'
  | 'login'
  | 'registration'
  | 'forgot_password'
  | 'profile'
  | 'citizen_dashboard'
  | 'citizen_account_settings'
  | 'public_announcements'
  | 'maintenance_categories'
  | 'submit_maintenance_request'
  | 'my_maintenance_requests'
  | 'maintenance_request_detail'
  | 'citizen_book_facility'
  | 'citizen_submit_complaint'
  | 'citizen_apply_municipal_job'
  | 'citizen_municipal_projects'
  | 'citizen_documents'
  | 'candidate_dashboard'
  | 'technician_dashboard'
  | 'supervisor_dashboard'
  | 'administrator_dashboard'
  | 'hr_dashboard'
  | 'finance_dashboard'
  | 'facility_booking_dashboard'
  | 'procurement_dashboard'
  | 'projects_dashboard'
  | 'compliance_dashboard'
  | 'audit_dashboard'
  | 'department_management_dashboard'
  | 'fleet_dashboard'
  | 'stores_inventory_dashboard'
  | 'system_administration_dashboard'
  | 'admin_request_management'
  | 'admin_request_detail'
  | 'technician_management'
  | 'technician_assigned_jobs'
  | 'technician_job_detail'
  | 'supervisor_verification';

export type UserRoleType =
  | 'CITIZEN'
  | 'CANDIDATE'
  | 'TECHNICIAN'
  | 'SUPERVISOR'
  | 'ADMINISTRATOR'
  | 'HR_OFFICER'
  | 'FINANCE_OFFICER'
  | 'BOOKING_OFFICER'
  | 'PROCUREMENT_OFFICER'
  | 'PROJECT_MANAGER'
  | 'COMPLIANCE_OFFICER'
  | 'AUDITOR'
  | 'DEPARTMENT_MANAGER'
  | 'FLEET_OFFICER'
  | 'STORES_OFFICER'
  | 'SYSTEM_ADMINISTRATOR';

export type AccountStatus = 'ACTIVE' | 'SUSPENDED' | 'DEACTIVATED' | 'LOCKED';

export interface RoleDefinition {
  roleId: number;
  roleCode: UserRoleType;
  displayName: string;
  dashboardTitle: string;
  dashboardSubtitle: string;
  dashboardRoute: MsmpRoute;
  description: string;
  plannedCapabilities: string[];
}

export const MUNICIPAL_ROLES: RoleDefinition[] = [
  {
    roleId: 1,
    roleCode: 'CITIZEN',
    displayName: 'Citizen',
    dashboardTitle: 'Citizen Dashboard',
    dashboardSubtitle: 'Public Municipal Services Portal',
    dashboardRoute: 'citizen_dashboard',
    description:
      'Dedicated citizen workspace for submitting municipal service requests, booking public venues, reviewing billing, and tracking complaints.',
    plannedCapabilities: [
      'Module 2: Municipal Maintenance & Service Requests',
      'Module 3: Municipal Facility Booking & Management',
      'Module 7: Municipal Financial Management & Revenue',
      'Module 9: Citizen Engagement, Complaints & Appeals'
    ]
  },
  {
    roleId: 2,
    roleCode: 'CANDIDATE',
    displayName: 'Candidate',
    dashboardTitle: 'Candidate Dashboard',
    dashboardSubtitle: 'Municipal Recruitment & Applicant Portal',
    dashboardRoute: 'candidate_dashboard',
    description:
      'Dedicated applicant workspace for viewing municipal vacancies, submitting applications, and tracking recruitment milestones.',
    plannedCapabilities: [
      'Module 4: Human Resources & Recruitment Management',
      'Module 6: Notifications, Communication & Document Management'
    ]
  },
  {
    roleId: 3,
    roleCode: 'TECHNICIAN',
    displayName: 'Technician',
    dashboardTitle: 'Technician Dashboard',
    dashboardSubtitle: 'Field Maintenance & Service Execution',
    dashboardRoute: 'technician_dashboard',
    description:
      'Operational workspace for field technicians to execute assigned maintenance work orders, log inspections, and update asset status.',
    plannedCapabilities: [
      'Module 2: Municipal Maintenance & Service Requests',
      'Module 10: GIS, Mapping & Asset Inspections',
      'Module 15: Workforce Scheduling & Field Operations'
    ]
  },
  {
    roleId: 4,
    roleCode: 'SUPERVISOR',
    displayName: 'Supervisor',
    dashboardTitle: 'Supervisor Dashboard',
    dashboardSubtitle: 'Field Crew Dispatch & Operational Oversight',
    dashboardRoute: 'supervisor_dashboard',
    description:
      'Supervisor workspace for dispatching field teams, balancing technician workloads, and reviewing completed maintenance work.',
    plannedCapabilities: [
      'Module 2: Work Order Dispatch & Escalation',
      'Module 15: Municipal Workforce Scheduling & Field Operations'
    ]
  },
  {
    roleId: 5,
    roleCode: 'ADMINISTRATOR',
    displayName: 'Administrator',
    dashboardTitle: 'Administrator Dashboard',
    dashboardSubtitle: 'Municipal Administration & Employee Operations',
    dashboardRoute: 'administrator_dashboard',
    description:
      'Workspace for municipal administrators managing departmental operations, employee directories, and internal administrative workflows.',
    plannedCapabilities: [
      'Module 5: Municipal Administration & Employee Management',
      'Module 6: Notifications, Communication & Document Management'
    ]
  },
  {
    roleId: 6,
    roleCode: 'HR_OFFICER',
    displayName: 'HR Officer',
    dashboardTitle: 'HR Dashboard',
    dashboardSubtitle: 'Human Resources & Recruitment Management',
    dashboardRoute: 'hr_dashboard',
    description:
      'HR workspace for publishing municipal vacancies, reviewing candidate applications, and managing employee onboarding.',
    plannedCapabilities: [
      'Module 4: Human Resources & Recruitment Management',
      'Module 5: Municipal Administration & Employee Management'
    ]
  },
  {
    roleId: 7,
    roleCode: 'FINANCE_OFFICER',
    displayName: 'Finance Officer',
    dashboardTitle: 'Finance Dashboard',
    dashboardSubtitle: 'Municipal Financial Management & Revenue',
    dashboardRoute: 'finance_dashboard',
    description:
      'Finance workspace for municipal billing cycles, revenue collections, budget tracking, and payment reconciliation.',
    plannedCapabilities: [
      'Module 7: Municipal Financial Management & Revenue',
      'Module 13: Financial Verification & Procurement Payables'
    ]
  },
  {
    roleId: 8,
    roleCode: 'BOOKING_OFFICER',
    displayName: 'Booking Officer',
    dashboardTitle: 'Facility Booking Dashboard',
    dashboardSubtitle: 'Municipal Venues & Public Facility Operations',
    dashboardRoute: 'facility_booking_dashboard',
    description:
      'Booking officer workspace for approving hall/venue reservations, scheduling municipal facilities, and managing usage calendars.',
    plannedCapabilities: [
      'Module 3: Municipal Facility Booking & Management',
      'Module 6: Booking Confirmations & Document Management'
    ]
  },
  {
    roleId: 9,
    roleCode: 'PROCUREMENT_OFFICER',
    displayName: 'Procurement Officer',
    dashboardTitle: 'Procurement Dashboard',
    dashboardSubtitle: 'Supply Chain, Tenders & Supplier Management',
    dashboardRoute: 'procurement_dashboard',
    description:
      'Procurement officer workspace for managing supplier onboarding, tender evaluations, purchase orders, and contract compliance.',
    plannedCapabilities: [
      'Module 13: Municipal Procurement & Supplier Management',
      'Module 14: Procurement Compliance & Risk Checks'
    ]
  },
  {
    roleId: 10,
    roleCode: 'PROJECT_MANAGER',
    displayName: 'Project Manager',
    dashboardTitle: 'Projects Dashboard',
    dashboardSubtitle: 'Capital Projects & Infrastructure Development',
    dashboardRoute: 'projects_dashboard',
    description:
      'Project manager workspace for monitoring municipal infrastructure timelines, milestones, and capital expenditure progress.',
    plannedCapabilities: [
      'Module 12: Municipal Projects & Infrastructure Development',
      'Module 10: GIS Infrastructure Project Mapping'
    ]
  },
  {
    roleId: 11,
    roleCode: 'COMPLIANCE_OFFICER',
    displayName: 'Compliance Officer',
    dashboardTitle: 'Compliance Dashboard',
    dashboardSubtitle: 'Regulatory Compliance, Risk & Performance',
    dashboardRoute: 'compliance_dashboard',
    description:
      'Compliance officer workspace for tracking municipal statutory obligations, risk registers, and departmental performance metrics.',
    plannedCapabilities: ['Module 14: Municipal Compliance, Risk & Performance Management']
  },
  {
    roleId: 12,
    roleCode: 'AUDITOR',
    displayName: 'Auditor',
    dashboardTitle: 'Audit Dashboard',
    dashboardSubtitle: 'Independent Municipal Audit & Assurance',
    dashboardRoute: 'audit_dashboard',
    description:
      'Auditor workspace for reviewing immutable audit trails, control testing evidence, and assurance findings across modules.',
    plannedCapabilities: [
      'Module 8: Audit Log Inspection & Security Verification',
      'Module 14: Assurance & Risk Findings'
    ]
  },
  {
    roleId: 13,
    roleCode: 'DEPARTMENT_MANAGER',
    displayName: 'Department Manager',
    dashboardTitle: 'Department Management Dashboard',
    dashboardSubtitle: 'Departmental Leadership & Service Targets',
    dashboardRoute: 'department_management_dashboard',
    description:
      'Department manager workspace for overseeing service delivery SLAs, staffing capacity, and cross-unit municipal execution.',
    plannedCapabilities: [
      'Module 5: Departmental Staffing & Operations',
      'Module 14: Departmental Performance Scorecards'
    ]
  },
  {
    roleId: 14,
    roleCode: 'FLEET_OFFICER',
    displayName: 'Fleet Officer',
    dashboardTitle: 'Fleet Dashboard',
    dashboardSubtitle: 'Municipal Fleet, Equipment & Resource Control',
    dashboardRoute: 'fleet_dashboard',
    description:
      'Fleet officer workspace for municipal vehicle assignments, preventative maintenance schedules, and fuel/equipment tracking.',
    plannedCapabilities: ['Module 11: Municipal Fleet, Equipment & Resource Management']
  },
  {
    roleId: 15,
    roleCode: 'STORES_OFFICER',
    displayName: 'Stores Officer',
    dashboardTitle: 'Stores and Inventory Dashboard',
    dashboardSubtitle: 'Warehouse Stock & Material Issuance',
    dashboardRoute: 'stores_inventory_dashboard',
    description:
      'Stores officer workspace for municipal spare parts, stock levels, reorder thresholds, and field material issuance.',
    plannedCapabilities: [
      'Module 11: Equipment & Stores Inventory Control',
      'Module 13: Supply Replenishment Requisitions'
    ]
  },
  {
    roleId: 16,
    roleCode: 'SYSTEM_ADMINISTRATOR',
    displayName: 'System Administrator',
    dashboardTitle: 'System Administration Dashboard',
    dashboardSubtitle: 'Technical Identity, Security & Platform Configuration',
    dashboardRoute: 'system_administration_dashboard',
    description:
      'Technical system administration console scoped to identity configuration, security policies, and system health—separate from financial or operational business approvals.',
    plannedCapabilities: [
      'Module 1: Technical Identity & Role Provisioning',
      'Module 8: System Administration, Security & Audit Configuration'
    ]
  }
];

export interface LocalDemoUserRecord {
  userId: number;
  email: string;
  firstName: string;
  lastName: string;
  fullName: string;
  phoneNumber: string;
  nationalIdNumber: string | null;
  passwordHash: string;
  roleCode: UserRoleType;
  accountStatus: AccountStatus;
  failedLoginAttempts: number;
  lockedUntilEpochMillis: number | null;
  createdAtEpochMillis: number;
}

export interface LoginAttemptRecord {
  attemptId: number;
  email: string;
  wasSuccessful: boolean;
  failureReason: string | null;
  attemptedAtEpochMillis: number;
}

export interface AuthenticatedUser {
  userId: number;
  email: string;
  firstName: string;
  lastName: string;
  fullName: string;
  phoneNumber: string;
  nationalIdNumber: string | null;
  accountStatus: AccountStatus;
  primaryRole: RoleDefinition;
  createdAtEpochMillis: number;
  sessionToken: string;
  isDemonstrationSession: boolean;
}

export type CitizenPortalTab = 'home' | 'services' | 'activity' | 'notifications' | 'profile';

export type CitizenServiceShortcutId =
  | 'REPORT_MAINTENANCE'
  | 'TRACK_SERVICE_REQUEST'
  | 'BOOK_FACILITY'
  | 'SUBMIT_COMPLAINT'
  | 'APPLY_MUNICIPAL_JOB'
  | 'VIEW_MUNICIPAL_PROJECTS'
  | 'VIEW_PUBLIC_ANNOUNCEMENTS'
  | 'VIEW_MY_DOCUMENTS';

export interface CitizenServiceShortcut {
  id: CitizenServiceShortcutId;
  title: string;
  shortDescription: string;
  moduleReference: string;
  isModuleImplemented: boolean;
  categoryLabel: 'Core Service' | 'Civic & Careers' | 'Information';
  route: MsmpRoute;
  plannedCapabilities: string[];
}

export const CITIZEN_SERVICE_SHORTCUTS: CitizenServiceShortcut[] = [
  {
    id: 'REPORT_MAINTENANCE',
    title: 'Report a Maintenance Problem',
    shortDescription: 'Log water leaks, streetlights, potholes, or waste issues.',
    moduleReference: 'Module 2 · Active',
    isModuleImplemented: true,
    categoryLabel: 'Core Service',
    route: 'maintenance_categories',
    plannedCapabilities: []
  },
  {
    id: 'TRACK_SERVICE_REQUEST',
    title: 'Track a Service Request',
    shortDescription: 'Follow crew dispatch progress and resolution milestones.',
    moduleReference: 'Module 2 · Active',
    isModuleImplemented: true,
    categoryLabel: 'Core Service',
    route: 'my_maintenance_requests',
    plannedCapabilities: []
  },
  {
    id: 'BOOK_FACILITY',
    title: 'Book a Municipal Facility',
    shortDescription: 'Reserve community halls, sports grounds, and civic venues.',
    moduleReference: 'Module 3 · Upcoming Batch',
    isModuleImplemented: false,
    categoryLabel: 'Core Service',
    route: 'citizen_book_facility',
    plannedCapabilities: [
      'Browse venue availability and booking calendars',
      'Submit reservation applications and capacity details',
      'Track approval status and booking confirmations'
    ]
  },
  {
    id: 'SUBMIT_COMPLAINT',
    title: 'Submit a Complaint',
    shortDescription: 'File service complaints, escalations, or formal appeals.',
    moduleReference: 'Module 9 · Upcoming Batch',
    isModuleImplemented: false,
    categoryLabel: 'Core Service',
    route: 'citizen_submit_complaint',
    plannedCapabilities: [
      'Log structured complaints and appeal references',
      'Attach supporting correspondence',
      'Monitor municipal resolution timelines'
    ]
  },
  {
    id: 'APPLY_MUNICIPAL_JOB',
    title: 'Apply for a Municipal Job',
    shortDescription: 'Browse municipal vacancies and submit candidate applications.',
    moduleReference: 'Module 4 · Upcoming Batch',
    isModuleImplemented: false,
    categoryLabel: 'Civic & Careers',
    route: 'citizen_apply_municipal_job',
    plannedCapabilities: [
      'Browse open municipal job postings',
      'Submit applicant qualifications and Candidate registration',
      'Track recruitment interview and shortlist updates'
    ]
  },
  {
    id: 'VIEW_MUNICIPAL_PROJECTS',
    title: 'View Municipal Projects',
    shortDescription: 'Inspect ward infrastructure upgrades and public works timelines.',
    moduleReference: 'Module 12 · Upcoming Batch',
    isModuleImplemented: false,
    categoryLabel: 'Civic & Careers',
    route: 'citizen_municipal_projects',
    plannedCapabilities: [
      'Inspect ward infrastructure initiatives',
      'View project timelines and delivery phases',
      'Connect to Module 10 GIS infrastructure maps'
    ]
  },
  {
    id: 'VIEW_PUBLIC_ANNOUNCEMENTS',
    title: 'View Public Announcements',
    shortDescription: 'Read local civic notices, service advisories, and schedules.',
    moduleReference: 'Local Demo · Module 6 Preview',
    isModuleImplemented: true,
    categoryLabel: 'Information',
    route: 'public_announcements',
    plannedCapabilities: []
  },
  {
    id: 'VIEW_MY_DOCUMENTS',
    title: 'View My Documents',
    shortDescription: 'Access municipal receipts, permits, and verified notices.',
    moduleReference: 'Module 6 · Upcoming Batch',
    isModuleImplemented: false,
    categoryLabel: 'Information',
    route: 'citizen_documents',
    plannedCapabilities: [
      'Download receipts and municipal permits',
      'Access official PDF confirmations',
      'Archive verified service correspondence'
    ]
  }
];

export interface AccountHistoryRecord {
  historyId: number;
  userId: number;
  eventType:
    | 'REGISTERED'
    | 'PROFILE_UPDATED'
    | 'SIGNED_IN'
    | 'PASSWORD_RESET_DEMO'
    | 'ACCOUNT_LOCKED'
    | 'DEMO_PROVISIONED'
    | 'MAINTENANCE_SUBMITTED'
    | 'MAINTENANCE_CANCELLED';
  summary: string;
  createdAtEpochMillis: number;
}

export interface PublicAnnouncement {
  id: string;
  title: string;
  shortDescription: string;
  fullBody: string;
  publishedDateLabel: string;
  category:
    | 'Water & Utilities'
    | 'Public Facilities'
    | 'Municipal Governance'
    | 'Community Safety'
    | 'Municipal Careers';
  isUrgent: boolean;
  departmentSource: string;
}

export const DEMO_ANNOUNCEMENTS: PublicAnnouncement[] = [
  {
    id: 'demo_ann_1',
    title: 'Scheduled Water Valve Maintenance — Ward 4 & Central District',
    shortDescription:
      'Planned pressure reduction between 08:00 and 14:00 for main line inspection. Emergency tankers stationed at Civic Square.',
    fullBody:
      'Municipal Water Services is conducting preventative valve replacements along Main Trunk Sector B. Residents in Ward 4 and Central District may experience temporary low water pressure from 08:00 to 14:00. Store drinking water in advance; tanker stations are active at Civic Square and North Park Hall. Demonstration notice prepared for Module 6.',
    publishedDateLabel: '28 Nov 2026',
    category: 'Water & Utilities',
    isUrgent: true,
    departmentSource: 'Water & Sanitation Directorate'
  },
  {
    id: 'demo_ann_2',
    title: 'Community Hall & Sports Complex Holiday Booking Window Open',
    shortDescription:
      'Public facilities for Q1 civic events can be previewed ahead of the upcoming online reservation release.',
    fullBody:
      'Community halls, municipal auditoriums, and ward sports grounds are publishing their Q1 availability calendar. Direct digital reservations and deposit tracking will open once Module 3 (Facility Booking & Management) is activated in an upcoming release.',
    publishedDateLabel: '26 Nov 2026',
    category: 'Public Facilities',
    isUrgent: false,
    departmentSource: 'Public Facilities Office'
  },
  {
    id: 'demo_ann_3',
    title: 'Stormwater Drain Clearing & Seasonal Flood Preparedness',
    shortDescription:
      'Field crews are inspecting stormwater culverts across low-lying suburbs. Keep kerb inlets clear of garden refuse.',
    fullBody:
      'Municipal field engineering teams have begun pre-season culvert and storm drain clearing across priority flood zones. Citizens are reminded not to sweep garden clippings into street drains. Issue reporting will connect directly through Module 2 in the next release.',
    publishedDateLabel: '22 Nov 2026',
    category: 'Community Safety',
    isUrgent: false,
    departmentSource: 'Roads & Stormwater Division'
  },
  {
    id: 'demo_ann_4',
    title: '2027 Municipal Integrated Budget Public Consultation',
    shortDescription:
      'Citizens may review ward capital priorities and submit civic feedback ahead of council adoption.',
    fullBody:
      'Draft capital infrastructure allocations for roads, street lighting, and neighborhood clinics are available for civic review. Public participation schedules and ward meeting dates will link through the Municipal Projects & Governance modules.',
    publishedDateLabel: '18 Nov 2026',
    category: 'Municipal Governance',
    isUrgent: false,
    departmentSource: 'Office of the Municipal Manager'
  }
];

export interface CitizenNotificationItem {
  id: string;
  title: string;
  shortMessage: string;
  dateTimeLabel: string;
  isRead: boolean;
  categoryLabel: string;
}

export const INITIAL_DEMO_NOTIFICATIONS: CitizenNotificationItem[] = [
  {
    id: 'demo_notif_1',
    title: 'Ward 4 Water Maintenance Advisory',
    shortMessage:
      'Scheduled water pressure reduction starts at 08:00. Tap Public Announcements for tanker locations.',
    dateTimeLabel: 'Today, 07:30',
    isRead: false,
    categoryLabel: 'Urgent Advisory'
  },
  {
    id: 'demo_notif_2',
    title: 'Citizen Portal Account Active',
    shortMessage:
      'Your local MSMP Citizen identity is active. Review your contact details anytime under Profile.',
    dateTimeLabel: 'Today, 07:05',
    isRead: false,
    categoryLabel: 'Account Notice'
  },
  {
    id: 'demo_notif_3',
    title: 'Upcoming Service Modules Notice',
    shortMessage:
      'Maintenance Requests (Module 2) is now active; Facility Booking (Module 3) arrives in the next batch.',
    dateTimeLabel: 'Yesterday, 16:40',
    isRead: true,
    categoryLabel: 'Platform Update'
  }
];

export type MaintenanceRequestStatus =
  | 'SUBMITTED'
  | 'UNDER_REVIEW'
  | 'INFORMATION_REQUIRED'
  | 'APPROVED'
  | 'REJECTED'
  | 'PLANNING'
  | 'ASSIGNED'
  | 'ACKNOWLEDGED'
  | 'IN_PROGRESS'
  | 'ON_HOLD'
  | 'COMPLETION_SUBMITTED'
  | 'VERIFICATION_REQUIRED'
  | 'RETURNED_FOR_REWORK'
  | 'COMPLETED'
  | 'CANCELLED'
  | 'CLOSED';

export type MaintenanceRequestFilter =
  | 'ALL'
  | 'SUBMITTED'
  | 'UNDER_REVIEW'
  | 'IN_PROGRESS'
  | 'COMPLETED'
  | 'REJECTED'
  | 'CANCELLED';

export type MaintenancePriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';

export interface MaintenanceStatusInfo {
  code: MaintenanceRequestStatus;
  citizenLabel: string;
  citizenDescription: string;
  filterBucket: Exclude<MaintenanceRequestFilter, 'ALL'>;
  isCitizenEditable: boolean;
  isDirectCancelEligible: boolean;
  isPostAssignmentCancellationRequestEligible: boolean;
  isTerminal: boolean;
}

export const MAINTENANCE_STATUS_META: Record<MaintenanceRequestStatus, MaintenanceStatusInfo> = {
  SUBMITTED: {
    code: 'SUBMITTED',
    citizenLabel: 'Submitted',
    citizenDescription: 'Your request has been logged and awaits municipal intake review.',
    filterBucket: 'SUBMITTED',
    isCitizenEditable: true,
    isDirectCancelEligible: true,
    isPostAssignmentCancellationRequestEligible: false,
    isTerminal: false
  },
  UNDER_REVIEW: {
    code: 'UNDER_REVIEW',
    citizenLabel: 'Under Review',
    citizenDescription: 'Municipal intake officers are reviewing your report details.',
    filterBucket: 'UNDER_REVIEW',
    isCitizenEditable: false,
    isDirectCancelEligible: true,
    isPostAssignmentCancellationRequestEligible: false,
    isTerminal: false
  },
  INFORMATION_REQUIRED: {
    code: 'INFORMATION_REQUIRED',
    citizenLabel: 'Information Required',
    citizenDescription: 'Additional details or clearer location information is needed from you.',
    filterBucket: 'UNDER_REVIEW',
    isCitizenEditable: true,
    isDirectCancelEligible: true,
    isPostAssignmentCancellationRequestEligible: false,
    isTerminal: false
  },
  APPROVED: {
    code: 'APPROVED',
    citizenLabel: 'Approved',
    citizenDescription: 'Your request has been validated for municipal maintenance action.',
    filterBucket: 'UNDER_REVIEW',
    isCitizenEditable: false,
    isDirectCancelEligible: true,
    isPostAssignmentCancellationRequestEligible: false,
    isTerminal: false
  },
  REJECTED: {
    code: 'REJECTED',
    citizenLabel: 'Rejected',
    citizenDescription: 'The request could not be accepted. Check the status timeline notes for details.',
    filterBucket: 'REJECTED',
    isCitizenEditable: false,
    isDirectCancelEligible: false,
    isPostAssignmentCancellationRequestEligible: false,
    isTerminal: true
  },
  PLANNING: {
    code: 'PLANNING',
    citizenLabel: 'Planning',
    citizenDescription: 'Resource scheduling and repair planning are underway.',
    filterBucket: 'IN_PROGRESS',
    isCitizenEditable: false,
    isDirectCancelEligible: true,
    isPostAssignmentCancellationRequestEligible: false,
    isTerminal: false
  },
  ASSIGNED: {
    code: 'ASSIGNED',
    citizenLabel: 'Assigned',
    citizenDescription: 'A municipal maintenance team or technician has been assigned.',
    filterBucket: 'IN_PROGRESS',
    isCitizenEditable: false,
    isDirectCancelEligible: false,
    isPostAssignmentCancellationRequestEligible: true,
    isTerminal: false
  },
  ACKNOWLEDGED: {
    code: 'ACKNOWLEDGED',
    citizenLabel: 'Acknowledged',
    citizenDescription: 'The assigned field technician has acknowledged the work order.',
    filterBucket: 'IN_PROGRESS',
    isCitizenEditable: false,
    isDirectCancelEligible: false,
    isPostAssignmentCancellationRequestEligible: true,
    isTerminal: false
  },
  IN_PROGRESS: {
    code: 'IN_PROGRESS',
    citizenLabel: 'In Progress',
    citizenDescription: 'Field maintenance repair work is actively underway.',
    filterBucket: 'IN_PROGRESS',
    isCitizenEditable: false,
    isDirectCancelEligible: false,
    isPostAssignmentCancellationRequestEligible: true,
    isTerminal: false
  },
  ON_HOLD: {
    code: 'ON_HOLD',
    citizenLabel: 'On Hold',
    citizenDescription: 'Work is temporarily paused pending parts, access, or coordination.',
    filterBucket: 'IN_PROGRESS',
    isCitizenEditable: false,
    isDirectCancelEligible: false,
    isPostAssignmentCancellationRequestEligible: true,
    isTerminal: false
  },
  COMPLETION_SUBMITTED: {
    code: 'COMPLETION_SUBMITTED',
    citizenLabel: 'Completion Submitted',
    citizenDescription: 'Field repair has been submitted and awaits municipal verification.',
    filterBucket: 'IN_PROGRESS',
    isCitizenEditable: false,
    isDirectCancelEligible: false,
    isPostAssignmentCancellationRequestEligible: true,
    isTerminal: false
  },
  VERIFICATION_REQUIRED: {
    code: 'VERIFICATION_REQUIRED',
    citizenLabel: 'Verification Required',
    citizenDescription: 'A municipal supervisor is inspecting the completed repair.',
    filterBucket: 'IN_PROGRESS',
    isCitizenEditable: false,
    isDirectCancelEligible: false,
    isPostAssignmentCancellationRequestEligible: true,
    isTerminal: false
  },
  RETURNED_FOR_REWORK: {
    code: 'RETURNED_FOR_REWORK',
    citizenLabel: 'Returned for Rework',
    citizenDescription: 'Additional remedial repair work was requested following inspection.',
    filterBucket: 'IN_PROGRESS',
    isCitizenEditable: false,
    isDirectCancelEligible: false,
    isPostAssignmentCancellationRequestEligible: true,
    isTerminal: false
  },
  COMPLETED: {
    code: 'COMPLETED',
    citizenLabel: 'Completed',
    citizenDescription: 'Maintenance repairs are complete and verified.',
    filterBucket: 'COMPLETED',
    isCitizenEditable: false,
    isDirectCancelEligible: false,
    isPostAssignmentCancellationRequestEligible: false,
    isTerminal: true
  },
  CANCELLED: {
    code: 'CANCELLED',
    citizenLabel: 'Cancelled',
    citizenDescription: 'This request was cancelled before field dispatch.',
    filterBucket: 'CANCELLED',
    isCitizenEditable: false,
    isDirectCancelEligible: false,
    isPostAssignmentCancellationRequestEligible: false,
    isTerminal: true
  },
  CLOSED: {
    code: 'CLOSED',
    citizenLabel: 'Closed',
    citizenDescription: 'Administrative closure has been finalized for this service request.',
    filterBucket: 'COMPLETED',
    isCitizenEditable: false,
    isDirectCancelEligible: false,
    isPostAssignmentCancellationRequestEligible: false,
    isTerminal: true
  }
};

export interface MaintenanceCategoryRecord {
  categoryId: number;
  categoryCode: string;
  name: string;
  description: string;
  subTypesSummary: string;
  iconKey: 'ROAD' | 'WATER' | 'ELECTRICITY' | 'SEWERAGE' | 'WASTE' | 'FACILITIES' | 'OTHER';
  displayOrder: number;
  isActive: boolean;
}

export const MAINTENANCE_CATEGORIES_SEED: MaintenanceCategoryRecord[] = [
  {
    categoryId: 1,
    categoryCode: 'ROAD_MAINTENANCE',
    name: 'Road Maintenance',
    description:
      'Report potholes, damaged road surfaces, kerb deterioration, or damaged traffic and street signs.',
    subTypesSummary: 'Potholes · Damaged roads · Damaged road signs',
    iconKey: 'ROAD',
    displayOrder: 1,
    isActive: true
  },
  {
    categoryId: 2,
    categoryCode: 'WATER_SERVICES',
    name: 'Water Services',
    description:
      'Report burst mains, water leaks, supply outages, low pressure, or damaged municipal water pipes.',
    subTypesSummary: 'Water leaks · Water outages · Damaged water pipes',
    iconKey: 'WATER',
    displayOrder: 2,
    isActive: true
  },
  {
    categoryId: 3,
    categoryCode: 'ELECTRICITY',
    name: 'Electricity',
    description:
      'Report non-working streetlights, neighborhood electrical faults, exposed wiring, or damaged distribution boxes.',
    subTypesSummary: 'Streetlight problems · Electrical faults · Damaged electrical infrastructure',
    iconKey: 'ELECTRICITY',
    displayOrder: 3,
    isActive: true
  },
  {
    categoryId: 4,
    categoryCode: 'SEWERAGE',
    name: 'Sewerage',
    description:
      'Report blocked stormwater or sewer drains, sewer leaks, and overflowing municipal manholes.',
    subTypesSummary: 'Blocked drains · Sewer leaks · Overflowing manholes',
    iconKey: 'SEWERAGE',
    displayOrder: 4,
    isActive: true
  },
  {
    categoryId: 5,
    categoryCode: 'WASTE_MANAGEMENT',
    name: 'Waste Management',
    description:
      'Report missed refuse collection schedules, illegal dumping sites, or damaged municipal refuse bins.',
    subTypesSummary: 'Missed refuse collection · Illegal dumping · Damaged refuse bins',
    iconKey: 'WASTE',
    displayOrder: 5,
    isActive: true
  },
  {
    categoryId: 6,
    categoryCode: 'PUBLIC_FACILITIES',
    name: 'Public Facilities',
    description:
      'Report damaged community halls, park structures, public toilets, or municipal building maintenance faults.',
    subTypesSummary: 'Damaged community facilities · Broken public infrastructure · Municipal buildings',
    iconKey: 'FACILITIES',
    displayOrder: 6,
    isActive: true
  },
  {
    categoryId: 7,
    categoryCode: 'OTHER_MUNICIPAL_SERVICES',
    name: 'Other Municipal Services',
    description:
      'Report civic maintenance hazards, fallen municipal trees, fencing damage, or issues outside listed categories.',
    subTypesSummary: 'Fallen trees · Civic parks · Unclassified municipal service faults',
    iconKey: 'OTHER',
    displayOrder: 7,
    isActive: true
  }
];

export const MUNICIPAL_WARDS: string[] = Array.from({ length: 12 }, (_, idx) => `Ward ${idx + 1}`);

export interface RequestLocationRecord {
  locationDescription: string;
  streetName: string;
  suburbOrArea: string;
  municipalWard: string | null;
  additionalInstructions: string | null;
  latitude: number | null;
  longitude: number | null;
  locationSource: string;
}

export interface MaintenanceAttachmentRecord {
  attachmentId: number;
  fileName: string;
  dataUrl: string;
  mimeType: string;
  fileSizeBytes: number;
  uploadedAtEpochMillis: number;
}

export interface RequestStatusHistoryRecord {
  statusHistoryId: number;
  previousStatus: MaintenanceRequestStatus | null;
  newStatus: MaintenanceRequestStatus;
  changeReason: string;
  isCitizenVisible: boolean;
  changedAtEpochMillis: number;
}

export interface MaintenanceCommentRecord {
  commentId: number;
  authorUserId: number;
  isCitizenAuthor: boolean;
  commentText: string;
  commentVisibility: 'CITIZEN_PUBLIC' | 'INTERNAL_ADMIN' | 'TECHNICIAN_NOTE';
  createdAtEpochMillis: number;
}

export interface MaintenanceRequestRecord {
  requestId: number;
  requestReference: string;
  citizenUserId: number;
  categoryId: number;
  title: string;
  description: string;
  currentStatus: MaintenanceRequestStatus;
  currentPriority: MaintenancePriority | null;
  assignedDepartmentId?: number | null;
  assignedDepartmentName: string | null;
  assignedTechnicianUserId?: number | null;
  assignedTechnicianPublicLabel: string | null;
  slaDeadlineEpochMillis?: number | null;
  duplicateOfRequestId?: number | null;
  location: RequestLocationRecord;
  attachments: MaintenanceAttachmentRecord[];
  statusHistory: RequestStatusHistoryRecord[];
  comments: MaintenanceCommentRecord[];
  reviews?: RequestReviewRecord[];
  assignments?: RequestAssignmentRecord[];
  priorityHistory?: RequestPriorityHistoryRecord[];
  updates?: MaintenanceUpdateRecord[];
  workNotes?: MaintenanceWorkNoteRecord[];
  materials?: MaintenanceMaterialRecord[];
  evidence?: MaintenanceEvidenceRecord[];
  checklistResponses?: ChecklistResponseRecord[];
  verifications?: CompletionVerificationRecord[];
  reassignmentRequests?: ReassignmentRequestRecord[];
  submittedAtEpochMillis: number;
  updatedAtEpochMillis: number;
  closedAtEpochMillis: number | null;
}

// ---------------------------------------------------------------------------
// Batch 5: Employee Maintenance Operations, Field Execution & Verification
// ---------------------------------------------------------------------------

export type ReviewDecision = 'APPROVE' | 'REJECT' | 'REQUEST_INFO' | 'MARK_DUPLICATE';

export const REVIEW_DECISION_LABELS: Record<ReviewDecision, string> = {
  APPROVE: 'Approve Request',
  REJECT: 'Reject Request',
  REQUEST_INFO: 'Request Additional Information',
  MARK_DUPLICATE: 'Link as Duplicate'
};

export type WorkNoteCategory =
  | 'WORK_PERFORMED'
  | 'PROBLEM_ENCOUNTERED'
  | 'TECHNICAL_OBSERVATION'
  | 'ADDITIONAL_REQUIREMENT'
  | 'HOLD_REASON';

export const WORK_NOTE_CATEGORY_LABELS: Record<WorkNoteCategory, string> = {
  WORK_PERFORMED: 'Work Performed',
  PROBLEM_ENCOUNTERED: 'Problem Encountered',
  TECHNICAL_OBSERVATION: 'Technical Observation',
  ADDITIONAL_REQUIREMENT: 'Additional Requirement',
  HOLD_REASON: 'Hold Reason'
};

export type EvidenceType = 'BEFORE_WORK' | 'DURING_WORK' | 'AFTER_WORK';

export const EVIDENCE_TYPE_LABELS: Record<EvidenceType, string> = {
  BEFORE_WORK: 'Before Work',
  DURING_WORK: 'During Work',
  AFTER_WORK: 'After Work'
};

export type HoldReason =
  | 'AWAITING_PARTS'
  | 'ACCESS_RESTRICTED'
  | 'SAFETY_HAZARD'
  | 'WEATHER_DELAY'
  | 'REQUIRES_SPECIALIST'
  | 'OTHER';

export const HOLD_REASON_LABELS: Record<HoldReason, string> = {
  AWAITING_PARTS: 'Awaiting Parts / Materials',
  ACCESS_RESTRICTED: 'Site Access Restricted',
  SAFETY_HAZARD: 'Safety Hazard / Isolation Needed',
  WEATHER_DELAY: 'Severe Weather Delay',
  REQUIRES_SPECIALIST: 'Specialist Support Needed',
  OTHER: 'Other Operational Hold'
};

export type ReassignmentReason =
  | 'MISSING_EQUIPMENT'
  | 'WORKLOAD_CONFLICT'
  | 'WRONG_SPECIALIZATION'
  | 'ACCESS_OR_SAFETY_ESCALATION'
  | 'OTHER';

export const REASSIGNMENT_REASON_LABELS: Record<ReassignmentReason, string> = {
  MISSING_EQUIPMENT: 'Specialized Equipment Required',
  WORKLOAD_CONFLICT: 'Workload / Emergency Conflict',
  WRONG_SPECIALIZATION: 'Trade / Category Mismatch',
  ACCESS_OR_SAFETY_ESCALATION: 'Safety / Crew Size Escalation',
  OTHER: 'Other Operational Reason'
};

export type VerificationDecision = 'APPROVE_COMPLETION' | 'RETURN_FOR_REWORK';

export type AdminRequestFilter =
  | 'ALL'
  | 'NEWLY_SUBMITTED'
  | 'AWAITING_REVIEW'
  | 'APPROVED'
  | 'ASSIGNED'
  | 'IN_PROGRESS'
  | 'ON_HOLD'
  | 'AWAITING_VERIFICATION'
  | 'COMPLETED'
  | 'OVERDUE'
  | 'REJECTED_OR_CANCELLED';

export type TechnicianJobFilter =
  | 'ALL'
  | 'NEW_ASSIGNMENTS'
  | 'ACKNOWLEDGED_JOBS'
  | 'IN_PROGRESS_JOBS'
  | 'ON_HOLD_JOBS'
  | 'COMPLETED_JOBS';

export type EmployeeEmploymentStatus = 'ACTIVE' | 'ON_LEAVE' | 'INACTIVE';

export interface DepartmentRecord {
  departmentId: number;
  departmentCode: string;
  name: string;
  description: string;
  isActive: boolean;
}

export const DEPARTMENTS_SEED: DepartmentRecord[] = [
  {
    departmentId: 1,
    departmentCode: 'ROADS_TRANSPORT',
    name: 'Roads and Transport',
    description:
      'Road surfacing, pothole repairs, kerbing, stormwater culverts, and traffic signage.',
    isActive: true
  },
  {
    departmentId: 2,
    departmentCode: 'WATER_SANITATION',
    name: 'Water and Sanitation',
    description:
      'Potable water mains, leak repairs, pump stations, sewer lines, and municipal drains.',
    isActive: true
  },
  {
    departmentId: 3,
    departmentCode: 'ELECTRICITY',
    name: 'Electricity',
    description:
      'Public street lighting, low-voltage distribution faults, and municipal electrical infrastructure.',
    isActive: true
  },
  {
    departmentId: 4,
    departmentCode: 'WASTE_MANAGEMENT',
    name: 'Waste Management',
    description:
      'Refuse collection routes, illegal dumping clearance, and municipal bin maintenance.',
    isActive: true
  },
  {
    departmentId: 5,
    departmentCode: 'PUBLIC_FACILITIES',
    name: 'Public Facilities',
    description:
      'Community halls, civic buildings, parks, and public recreational infrastructure.',
    isActive: true
  }
];

export interface CompletionChecklistItemRecord {
  checklistItemId: number;
  itemCode: string;
  title: string;
  description: string;
  isMandatory: boolean;
  displayOrder: number;
}

export const COMPLETION_CHECKLIST_SEED: CompletionChecklistItemRecord[] = [
  {
    checklistItemId: 1,
    itemCode: 'SAFETY_SITE_SECURED',
    title: 'Worksite safety perimeter secured & cleared',
    description:
      'Confirm all warning cones, barriers, and temporary hazards have been safely handled.',
    isMandatory: true,
    displayOrder: 1
  },
  {
    checklistItemId: 2,
    itemCode: 'ROOT_CAUSE_RESOLVED',
    title: 'Primary maintenance defect repaired',
    description:
      'Verify the reported municipal fault has been fixed according to technical standards.',
    isMandatory: true,
    displayOrder: 2
  },
  {
    checklistItemId: 3,
    itemCode: 'POST_REPAIR_TEST',
    title: 'Post-repair operational test completed',
    description:
      'Confirm pressure, voltage, drainage flow, or structural stability was tested on site.',
    isMandatory: true,
    displayOrder: 3
  },
  {
    checklistItemId: 4,
    itemCode: 'MATERIALS_AND_NOTES_LOGGED',
    title: 'Work notes & materials used recorded',
    description:
      'Ensure technical observations and any consumed materials are documented on the job.',
    isMandatory: true,
    displayOrder: 4
  },
  {
    checklistItemId: 5,
    itemCode: 'AFTER_EVIDENCE_ATTACHED',
    title: 'After-work photographic evidence captured',
    description:
      'Attach clear after-work photographs demonstrating completed repairs for supervisor verification.',
    isMandatory: true,
    displayOrder: 5
  }
];

export interface EmployeeSkillRecord {
  employeeSkillId: number;
  skillCode: string;
  skillName: string;
  categoryId: number | null;
  proficiencyLevel: 'STANDARD' | 'SENIOR' | 'SPECIALIST';
}

export interface EmployeeProfileRecord {
  employeeProfileId: number;
  userId: number;
  employeeNumber: string;
  departmentId: number | null;
  jobTitle: string;
  employmentStatus: EmployeeEmploymentStatus;
  isFieldAvailable: boolean;
  skills: EmployeeSkillRecord[];
  createdAtEpochMillis: number;
  updatedAtEpochMillis: number;
}

export interface RequestReviewRecord {
  reviewId: number;
  maintenanceRequestId: number;
  reviewedByUserId: number;
  reviewedByName: string;
  decision: ReviewDecision;
  citizenFacingExplanation: string | null;
  internalNotes: string | null;
  duplicateOfRequestId: number | null;
  reviewedAtEpochMillis: number;
}

export interface RequestAssignmentRecord {
  assignmentId: number;
  maintenanceRequestId: number;
  departmentId: number | null;
  departmentName: string | null;
  technicianUserId: number;
  technicianName: string;
  technicianEmployeeNumber: string | null;
  assignedByUserId: number;
  assignedByName: string;
  assignmentStatus: string;
  assignmentNotes: string | null;
  isActiveAssignment: boolean;
  assignedAtEpochMillis: number;
  acknowledgedAtEpochMillis: number | null;
  startedAtEpochMillis: number | null;
  completedSubmittedAtEpochMillis: number | null;
  endedAtEpochMillis: number | null;
}

export interface RequestPriorityHistoryRecord {
  priorityHistoryId: number;
  previousPriority: MaintenancePriority | null;
  newPriority: MaintenancePriority;
  changedByUserId: number;
  changedByName: string;
  changeReason: string;
  changedAtEpochMillis: number;
}

export interface MaintenanceUpdateRecord {
  updateId: number;
  assignmentId: number;
  updatedByUserId: number;
  updatedByName: string;
  progressDescription: string;
  workStatus: MaintenanceRequestStatus;
  percentageCompleted: number;
  isCitizenVisible: boolean;
  createdAtEpochMillis: number;
}

export interface MaintenanceWorkNoteRecord {
  workNoteId: number;
  assignmentId: number;
  authorUserId: number;
  authorName: string;
  noteCategory: WorkNoteCategory;
  noteText: string;
  createdAtEpochMillis: number;
}

export interface MaintenanceMaterialRecord {
  materialUsageId: number;
  assignmentId: number;
  recordedByUserId: number;
  recordedByName: string;
  materialDescription: string;
  quantity: number;
  unitOfMeasurement: string;
  notes: string | null;
  inventoryItemCode: string | null;
  recordedAtEpochMillis: number;
}

export interface MaintenanceEvidenceRecord {
  evidenceId: number;
  assignmentId: number | null;
  uploadedByUserId: number;
  uploadedByName: string;
  evidenceType: EvidenceType;
  fileName: string;
  dataUrl: string;
  mimeType: string;
  fileSizeBytes: number;
  isCitizenExposed: boolean;
  uploadedAtEpochMillis: number;
}

export interface ChecklistResponseRecord {
  responseId: number;
  assignmentId: number;
  checklistItemId: number;
  checklistTitle: string;
  submissionRound: number;
  isChecked: boolean;
  remarks: string | null;
  respondedByUserId: number;
  respondedAtEpochMillis: number;
}

export interface CompletionVerificationRecord {
  verificationId: number;
  assignmentId: number;
  submittedByUserId: number;
  submittedByName: string;
  workCompletedDescription: string;
  workCompletionDateEpochMillis: number;
  outstandingIssues: string | null;
  technicianComments: string | null;
  submittedAtEpochMillis: number;
  submissionRound: number;
  verificationStatus: 'PENDING' | 'APPROVED' | 'RETURNED_FOR_REWORK';
  verifiedByUserId: number | null;
  verifiedByName: string | null;
  verificationComments: string | null;
  verifiedAtEpochMillis: number | null;
}

export interface ReassignmentRequestRecord {
  reassignmentRequestId: number;
  assignmentId: number;
  requestedByUserId: number;
  requestedByName: string;
  reasonCategory: ReassignmentReason;
  explanation: string;
  requestStatus: 'PENDING' | 'APPROVED' | 'DECLINED';
  reviewedByUserId: number | null;
  reviewedByName: string | null;
  reviewNotes: string | null;
  requestedAtEpochMillis: number;
  reviewedAtEpochMillis: number | null;
}

export interface OperationalNotificationRecord {
  notificationId: number;
  recipientUserId: number;
  maintenanceRequestId: number | null;
  title: string;
  message: string;
  notificationType: 'ASSIGNMENT' | 'REWORK_REQUIRED' | 'REASSIGNMENT_REVIEW' | 'ESCALATION';
  isRead: boolean;
  createdAtEpochMillis: number;
}

export interface TechnicianDirectoryEntry {
  user: LocalDemoUserRecord;
  profile: EmployeeProfileRecord;
  departmentName: string | null;
  activeWorkloadCount: number;
  isEligibleForAssignment: boolean;
}


