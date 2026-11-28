import React from 'react';
import { ArrowLeft, ChevronRight, Info, SearchCheck } from 'lucide-react';
import { MAINTENANCE_CATEGORIES_SEED, MaintenanceCategoryRecord } from '../../types';
import { categoryIcon } from './maintenanceUi';

interface MaintenanceCategoriesViewProps {
  categories?: MaintenanceCategoryRecord[];
  onBack: () => void;
  onSelectCategory: (categoryId: number) => void;
  onOpenMyRequests: () => void;
}

export const MaintenanceCategoriesView: React.FC<MaintenanceCategoriesViewProps> = ({
  categories = MAINTENANCE_CATEGORIES_SEED,
  onBack,
  onSelectCategory,
  onOpenMyRequests
}) => {
  return (
    <div className="flex min-h-full flex-col bg-[#F6F8FB]">
      <header className="sticky top-0 z-20 flex h-14 items-center justify-between bg-[#0F2744] px-3 text-white">
        <button
          type="button"
          onClick={onBack}
          aria-label="Back"
          className="flex h-11 w-11 items-center justify-center rounded-lg hover:bg-white/10"
        >
          <ArrowLeft className="h-5 w-5" />
        </button>
        <h1 className="truncate px-2 text-base font-semibold">Report Maintenance Issue</h1>
        <button
          type="button"
          onClick={onOpenMyRequests}
          aria-label="Open my maintenance requests"
          className="flex h-11 w-11 items-center justify-center rounded-lg hover:bg-white/10"
        >
          <SearchCheck className="h-5 w-5" />
        </button>
      </header>

      <div className="flex flex-col gap-4 px-4 py-4">
        <div>
          <h2 className="text-lg font-bold text-[#102033]">Select a Service Category</h2>
          <p className="mt-1 text-xs leading-relaxed text-[#516275]">
            Choose the municipal maintenance area that best matches the problem you want to report.
          </p>
        </div>

        <button
          type="button"
          onClick={onOpenMyRequests}
          className="flex min-h-[46px] w-full items-center justify-center rounded-[12px] border border-[#0F2744] bg-white px-4 text-xs font-semibold text-[#0F2744] hover:bg-[#EEF4FB]"
        >
          Track My Submitted Requests
        </button>

        <div className="flex flex-col gap-2.5">
          {categories
            .filter((c) => c.isActive)
            .sort((a, b) => a.displayOrder - b.displayOrder)
            .map((category) => {
              const IconComponent = categoryIcon(category.iconKey);
              return (
                <button
                  key={category.categoryId}
                  type="button"
                  onClick={() => onSelectCategory(category.categoryId)}
                  className="flex w-full items-center gap-3.5 rounded-[16px] border border-[#E4EAF2] bg-white p-4 text-left transition-colors hover:border-[#2B5B84]"
                >
                  <span className="flex h-11 w-11 shrink-0 items-center justify-center rounded-[12px] bg-[#DCE8F5] text-[#0F2744]">
                    <IconComponent className="h-5 w-5" />
                  </span>
                  <div className="min-w-0 flex-1">
                    <p className="text-sm font-semibold text-[#102033]">{category.name}</p>
                    <p className="mt-0.5 text-xs leading-relaxed text-[#516275]">
                      {category.description}
                    </p>
                    <p className="mt-1.5 text-[11px] font-medium text-[#0F2744]">
                      {category.subTypesSummary}
                    </p>
                  </div>
                  <ChevronRight className="h-4 w-4 shrink-0 text-[#738496]" />
                </button>
              );
            })}
        </div>

        <div className="flex items-start gap-2.5 rounded-[14px] bg-[#EEF4FB] p-3.5 text-[#0F2744]">
          <Info className="mt-0.5 h-4 w-4 shrink-0" />
          <p className="text-xs leading-relaxed">
            Categories are loaded from the Room category store. After selecting one, add street
            details, optional ward &amp; GPS coordinates, and supporting photos before reviewing.
          </p>
        </div>
      </div>
    </div>
  );
};
