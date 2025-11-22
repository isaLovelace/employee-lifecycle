import {Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {Employee} from "../models/employee";
import {environment} from "../../environment/environment";
import { EmployeeFilter } from '../models/EmployeeFilter';

@Injectable({
  providedIn: 'root'
})
export class EmployeeService {

  constructor(private httpClient: HttpClient) {
  }

getFilteredEmployees(filters: EmployeeFilter): Observable<Employee[]> {
  return this.httpClient.get<Employee[]>(
    `${environment.apiURL}employees`,
     { params: this.buildParams(filters) }
  );
 
}

  deleteEmployee(id: number): Observable<void> {
    return this.httpClient.delete<void>(`${environment.apiURL}employees/${id}`);
  }


  private buildParams(filters: EmployeeFilter ) {
  return {
    statuses: filters.statuses ?? [],
    officeIds: filters.officeIds ?? [],
    departmentIds: filters.departmentIds ?? []
  };
}

}


