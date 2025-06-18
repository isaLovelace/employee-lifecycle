import {Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {environment} from "../../environment/environment";
import {Department} from "../models/department";

@Injectable({
  providedIn: 'root'
})
export class DepartmentService {

  constructor(private httpClient: HttpClient) {
  }

  getAllDepartments(): Observable<Department[]> {
    return this.httpClient.get<Department[]>(`${environment.apiURL}departments`);
  }
}
