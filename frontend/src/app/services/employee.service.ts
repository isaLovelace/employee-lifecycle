import {Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {Employee} from "../models/employee";
import {environment} from "../../environment/environment";
import {EmployeeStatus} from "../models/EmployeeStatus";

@Injectable({
  providedIn: 'root'
})
export class EmployeeService {

  constructor(private httpClient: HttpClient) {
  }

  getFilteredEmployees(filters: {
    statuses: EmployeeStatus[];
    officeIds: number[] | null;
    departmentIds: number[] | null;}): Observable<Employee[]> {
    return this.httpClient.get<Employee[]>(`${environment.apiURL}employees`);
  }


  deleteEmployee(id: number): Observable<void> {
    return this.httpClient.delete<void>(`${environment.apiURL}employees/${id}`);
  }
}

