import { EmployeeStatus } from "./EmployeeStatus";

export interface Employee {
  id: number,
  firstName: string,
  lastName: string,
  email: string,
  phone:number,
  address: string,
  status: EmployeeStatus;
  departmentId: number;
  officeId: number,
  createdAt: Date,
  updatedAt: Date,
  createdBy: string,
  updatedBy: string 

}

