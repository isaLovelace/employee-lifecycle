import {Component, EventEmitter, OnInit, Output} from '@angular/core';
import {CommonModule} from "@angular/common";
import {EmployeeStatus} from "../../../models/EmployeeStatus";
import {OfficeService} from "../../../services/office.service";
import {DepartmentService} from "../../../services/department.service";
import {FormsModule} from "@angular/forms";
import {NgSelectModule} from "@ng-select/ng-select";
import {EmployeeFilter} from "../../../models/EmployeeFilter";

@Component({
    selector: 'app-employee-filters',
    standalone: true,
    imports: [CommonModule, FormsModule, NgSelectModule],
    templateUrl: './employee-filters.component.html',
    styleUrl: './employee-filters.component.css'
})
export class EmployeeFiltersComponent implements OnInit {

    @Output() filtersApplied = new EventEmitter<EmployeeFilter>();


    // Static options
    statusOptions: { value: EmployeeStatus; label: string }[] = [
        {value: EmployeeStatus.ACTIVE, label: 'Active'},
        {value: EmployeeStatus.INACTIVE, label: 'Inactive'},
        {value: EmployeeStatus.TERMINATED, label: 'Terminated'}
    ];

    // Dynamic filter data
    offices: { id: number; name: string; city: string }[] = [];
    departments: { id: number; name: string }[] = [];

    // Initial filter values
    filter: EmployeeFilter = {
        statuses: [EmployeeStatus.ACTIVE],
        officeIds: null,
        departmentIds: null
    }


    constructor(
        private officeService: OfficeService,
        private departmentService: DepartmentService
    ) {
    }

    ngOnInit(): void {
        // Load dropdown data
        this.officeService.getAllOffices().subscribe(offices => this.offices = offices);
        this.departmentService.getAllDepartments().subscribe(departments => this.departments = departments);

        // Initial apply with default filters
        this.applyFilters();
    }

    applyFilters(): void {
        this.filtersApplied.emit({
            statuses: this.filter.statuses,
            officeIds: this.filter.officeIds,
            departmentIds: this.filter.officeIds,
        });
    }

    onClearFilters(): void {
        this.filter.statuses = [EmployeeStatus.ACTIVE]; // default stays active
        this.filter.officeIds = null;
        this.filter.departmentIds = null;

        this.applyFilters();
    }


}
