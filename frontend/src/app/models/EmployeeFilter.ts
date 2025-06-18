import {EmployeeStatus} from "./EmployeeStatus";

export interface EmployeeFilter {
  statuses: EmployeeStatus[];
  officeIds: number[] | null;
  departmentIds: number[] | null;
}
