import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { EmployeeStatus } from '../../../models/EmployeeStatus';
import { EmployeeStatusLabels } from '../../../models/EmployeeStatus';
import { OfficeService } from '../../../services/office.service';
import { DepartmentService } from '../../../services/department.service';
import { FormsModule } from '@angular/forms';
import { NgSelectModule } from '@ng-select/ng-select';
import { EmployeeFilter } from '../../../models/EmployeeFilter';
import { Office } from '../../../models/office';
import { Department } from '../../../models/department';
import { LookupService } from '../../../services/lookup.service';

@Component({
  selector: 'app-employee-filters',
  standalone: true,
  imports: [CommonModule, FormsModule, NgSelectModule],
  templateUrl: './employee-filters.component.html',
  styleUrls: ['./employee-filters.component.css'],
})
export class EmployeeFiltersComponent implements OnInit {
  @Output() filtersApplied = new EventEmitter<EmployeeFilter>();

  // Static options
  statusOptions = Object.entries(EmployeeStatusLabels).map(([value, label]) => ({
    value: value as EmployeeStatus,
    label,
  }));

  // Dynamic filter options
  officeOptions: Office[] = [];
  departmentOptions: Department[] = [];

  // Default filter values
  defaultFilters: EmployeeFilter = {
    statuses: [EmployeeStatus.ACTIVE],
    officeIds: [],
    departmentIds: [],
  };

  // Selected filters (initialized with default values)
  selectedFilters: EmployeeFilter = structuredClone(this.defaultFilters);

  constructor(private officeService: OfficeService, private departmentService: DepartmentService, private lookupService: LookupService) {}

  ngOnInit(): void {
    this.loadOfficeOptions();
    this.loadDepartmentOptions();

    // Emit initial filters
    this.applyFilters();
  }

  // ------- Actions -------

  applyFilters(): void {
    this.filtersApplied.emit(this.normalizeFilters());
  }

  onClearFilters(): void {
    this.selectedFilters = structuredClone(this.defaultFilters);
    this.applyFilters();
  }

  // ------- Dropdown Data Loading -------

  private loadOfficeOptions(): void {
    this.officeService.getAllOffices().subscribe((offices) => {
      this.officeOptions = offices ?? [];
       this.lookupService.setOffices(offices);
    });
  }

  private loadDepartmentOptions(): void {
    this.departmentService.getAllDepartments().subscribe((depts) => {
      this.departmentOptions = depts ?? [];
      this.lookupService.setDepartments(depts);
    });
  }

  // -------------- Normalize filters to avoid sending unnecessary data - backend interprets [] as "all"  --------

  private normalizeFilters(): EmployeeFilter {
    return {
      statuses: this.selectedFilters.statuses.length === this.statusOptions.length ? [] : this.selectedFilters.statuses,

      officeIds:
        this.selectedFilters.officeIds.length === this.officeOptions.length ? [] : this.selectedFilters.officeIds,

      departmentIds:
        this.selectedFilters.departmentIds.length === this.departmentOptions.length
          ? []
          : this.selectedFilters.departmentIds,
    };
  }
}
