import { Injectable } from '@angular/core';
import { Office } from '../models/office';
import { Department } from '../models/department';

@Injectable({ providedIn: 'root' })
export class LookupService {
  private offices: Map<number, string> = new Map();
  private departments: Map<number, string> = new Map();

  setOffices(offices: Office[]) {
    this.offices = new Map(offices.map((o) => [o.id, o.name]));
  }

  setDepartments(departments: Department[]) {
    this.departments = new Map(departments.map((d) => [d.id, d.name]));
  }

  getOfficeName(id: number): string {
    return this.offices.get(id) ?? (console.warn(`Office ID ${id} not found`), '-');
  }

  getDepartmentName(id: number): string {
    return this.departments.get(id) ?? (console.warn(`Department ID ${id} not found`), '-');
  }
}
