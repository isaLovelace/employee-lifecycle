import {Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {environment} from "../../environment/environment";
import {Office} from "../models/office";

@Injectable({
  providedIn: 'root'
})
export class OfficeService {

  constructor(private httpClient: HttpClient) {
  }

  getAllOffices(): Observable<Office[]> {
    return this.httpClient.get<Office[]>(`${environment.apiURL}offices`);
  }
}
