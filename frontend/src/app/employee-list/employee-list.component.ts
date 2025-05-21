import {Component, OnInit} from '@angular/core';
import {CommonModule} from "@angular/common";
import {Employee} from "../models/employee";
import {EmployeeService} from "../services/employee.service";

@Component({
  selector: 'app-employee-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './employee-list.component.html',
  styleUrl: './employee-list.component.css'
})
export class EmployeeListComponent implements OnInit {

    employees: Employee[] = [];

    constructor(private employeeService: EmployeeService) {
    }

    ngOnInit(): void {
        this.getEmployees();
    }

    private getEmployees() {
        return this.employeeService.getEmployeeList().subscribe(data => {
            this.employees = data;
        })
    }
}



