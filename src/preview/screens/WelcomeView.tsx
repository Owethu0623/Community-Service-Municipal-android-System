import React from 'react';
import {
  Building2,
  IdCard,
  ShieldCheck,
  UserCheck,
  Users
} from 'lucide-react';
import { MsmpEmblem } from '../MsmpEmblem';
import { MUNICIPAL_ROLES } from '../types';

interface WelcomeViewProps {
  onLoginClick: () => void;
  onCreateAccountClick: () => void;
}

export const WelcomeView: React.FC<WelcomeViewProps> = ({
  onLoginClick,
  onCreateAccountClick
}) => {
  return (
    <div className="flex min-h-full flex-col gap-4 bg-[#F6F8FB] px-5 py-5">
      <section
        className="rounded-[18px] p-5 text-white shadow-sm"
        style={{
          background: 'linear-gradient(135deg, #091A2E 0%, #0F2744 55%, #1B3B63 100%)'
        }}
      >
        <div className="flex items-center gap-4">
          <MsmpEmblem size={60} />
          <div>
            <h1 className="text-2xl font-bold tracking-tight text-white">MSMP</h1>
            <p className="text-sm leading-snug text-[#DCE8F5]">
              Municipal Service Management Platform
            </p>
          </div>
        </div>

        <div className="mt-4 grid grid-cols-4 gap-2">
          {[
            { icon: Building2, label: 'Citizens' },
            { icon: IdCard, label: 'Staff' },
            { icon: Users, label: 'Candidates' },
            { icon: ShieldCheck, label: 'Admins' }
          ].map((tile) => {
            const Icon = tile.icon;
            return (
              <div
                key={tile.label}
                className="flex flex-col items-center gap-1.5 rounded-[10px] bg-white/10 px-1.5 py-2.5"
              >
                <Icon className="h-5 w-5 text-[#DCE8F5]" />
                <span className="text-[11px] font-medium text-white">{tile.label}</span>
              </div>
            );
          })}
        </div>
      </section>

      <section className="rounded-[18px] border border-[#E4EAF2] bg-white p-5 shadow-[0_1px_2px_rgba(16,32,51,0.04)]">
        <div className="flex items-center gap-2.5">
          <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-[10px] bg-[#EEF4FB] text-[#0F2744]">
            <UserCheck className="h-5 w-5" />
          </div>
          <h2 className="text-lg font-semibold text-[#102033]">Unified Municipal Access</h2>
        </div>

        <p className="mt-3 text-sm leading-relaxed text-[#516275]">
          MSMP brings municipal service delivery, facility management, workforce operations, public
          engagement, and administrative oversight into one secure mobile platform.
        </p>

        <div className="my-4 h-px bg-[#E4EAF2]" />

        <p className="text-xs font-semibold tracking-wide text-[#0F2744]">
          Platform Portals ({MUNICIPAL_ROLES.length} Municipal Roles)
        </p>

        <div className="mt-3 flex flex-col gap-3">
          {[
            {
              icon: Building2,
              title: 'Citizens',
              description:
                'Public portal for service requests, facility bookings, and civic engagement.'
            },
            {
              icon: Users,
              title: 'Candidates',
              description:
                'Recruitment portal for municipal job vacancies and application tracking.'
            },
            {
              icon: IdCard,
              title: 'Operations & Specialist Officers',
              description:
                'Dedicated workspaces for technicians, supervisors, HR, finance, booking, procurement, projects, compliance, audit, fleet, and stores.'
            },
            {
              icon: ShieldCheck,
              title: 'Administration & System Governance',
              description:
                'Departmental managers, administrators, and technical system administrators.'
            }
          ].map((item) => {
            const Icon = item.icon;
            return (
              <div key={item.title} className="flex items-start gap-3">
                <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-[10px] bg-[#EDF1F7] text-[#0F2744]">
                  <Icon className="h-4 w-4" />
                </div>
                <div>
                  <p className="text-sm font-semibold text-[#102033]">{item.title}</p>
                  <p className="text-xs leading-relaxed text-[#516275]">{item.description}</p>
                </div>
              </div>
            );
          })}
        </div>
      </section>

      <div className="flex flex-col gap-3">
        <button
          type="button"
          onClick={onLoginClick}
          className="flex min-h-[52px] w-full items-center justify-center rounded-[14px] bg-[#0F2744] px-5 py-3 text-sm font-semibold text-white transition-colors hover:bg-[#1B3B63]"
        >
          Login
        </button>
        <button
          type="button"
          onClick={onCreateAccountClick}
          className="flex min-h-[52px] w-full items-center justify-center rounded-[14px] border border-[#0F2744] bg-white px-5 py-3 text-sm font-semibold text-[#0F2744] transition-colors hover:bg-[#EEF4FB]"
        >
          Create Account
        </button>
      </div>

      <p className="pb-2 pt-1 text-center text-xs text-[#738496]">
        Municipal Service Management Platform · Account &amp; Identity Foundation
      </p>
    </div>
  );
};
