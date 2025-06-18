import {Component, OnInit} from '@angular/core';
import {CommonModule} from "@angular/common";
import {Employee} from "../../models/employee";
import {EmployeeService} from "../../services/employee.service";
import {Router} from "@angular/router";
import {EmployeeFiltersComponent} from "./employee-filters/employee-filters.component";
import {EmployeeStatus} from "../../models/EmployeeStatus";
import {EmployeeFilter} from "../../models/EmployeeFilter";

@Component({
  selector: 'app-employee-list',
  standalone: true,
  imports: [CommonModule, EmployeeFiltersComponent],
  templateUrl: './employee-list.component.html',
  styleUrl: './employee-list.component.css'
})
export class EmployeeListComponent implements OnInit {

  employees: Employee[] = [];

  filters: EmployeeFilter = {
    statuses: [EmployeeStatus.ACTIVE],
    officeIds: null,
    departmentIds: null
  };

  constructor(
    private employeeService: EmployeeService,
    private router: Router) {
  }

  ngOnInit(): void {
    this.getFilteredEmployees(this.filters);
  }



  viewEmployee(id: number) {
    this.router.navigate(['employee-details', id]);
  }

  deleteEmployee(id: number): void {
    this.employeeService.deleteEmployee(id).subscribe(() => {
      this.getFilteredEmployees(this.filters);
    })
  }

  onFiltersApplied(newFilters: EmployeeFilter): void {
    this.filters = newFilters;
    this.getFilteredEmployees(newFilters);
  }

  private getFilteredEmployees(newFilters: EmployeeFilter): void {
    this.employeeService.getFilteredEmployees(newFilters).subscribe(employees => {
      this.employees = employees;
    });
  }
}




