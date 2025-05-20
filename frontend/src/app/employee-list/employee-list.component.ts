import {Component, OnInit} from '@angular/core';
import {CommonModule} from "@angular/common";
import {Employee} from "../models/employee";

@Component({
  selector: 'app-employee-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './employee-list.component.html',
  styleUrl: './employee-list.component.css'
})
export class EmployeeListComponent implements OnInit{

  employees: Employee[] = [];

  constructor() {}

  ngOnInit(): void {

    this.employees = [{
      id: 1,
      firstName: 'Catia',
      lastName: 'Smith',
      emailId: 'alice@example.com'
    },
    {
      id : 2,
      firstName: 'Bob',
      lastName: 'Jones',
      emailId: 'bob@example.com'
    }];

  }

}
