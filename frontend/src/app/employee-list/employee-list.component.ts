import {Component, OnInit} from '@angular/core';
import {CommonModule} from "@angular/common";
import {Employee} from "../models/employee";
import {EmployeeService} from "../services/employee.service";
import {Router} from "@angular/router";

@Component({
  selector: 'app-employee-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './employee-list.component.html',
  styleUrl: './employee-list.component.css'
})
export class EmployeeListComponent implements OnInit {

  employees: Employee[] = [];

  constructor(
    private employeeService: EmployeeService,
    private router: Router) {
  }

  ngOnInit(): void {
    this.getEmployees();
  }

  viewEmployee(id: number) {
    this.router.navigate(['employee-details', id]);
  }

  deleteEmployee(id: number): void {
    this.employeeService.deleteEmployee(id).subscribe(() => {
      this.getEmployees();
    })
  }

  private getEmployees() {
    return this.employeeService.getEmployeeActiveList().subscribe(data => {
      this.employees = data;
    })
  }
}



