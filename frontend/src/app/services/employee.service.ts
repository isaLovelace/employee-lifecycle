import {Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {Employee} from "../models/employee";
import {environment} from "../../environment/environment";

@Injectable({
  providedIn: 'root'
})
export class EmployeeService {

  constructor(private httpClient: HttpClient) {
  }

  getEmployeeActiveList(): Observable<Employee[]> {
    return this.httpClient.get<Employee[]>(`${environment.apiURL}`);
  }

  deleteEmployee(id: number): Observable<void> {
    return this.httpClient.delete<void>(`${environment.apiURL}/${id}`);
  }
}

