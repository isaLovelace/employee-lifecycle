export enum EmployeeStatus {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
  TERMINATED = 'TERMINATED'
}

export const EmployeeStatusLabels: Record<EmployeeStatus, string> = {
  [EmployeeStatus.ACTIVE]: "Active",
  [EmployeeStatus.INACTIVE]: "Inactive",
  [EmployeeStatus.TERMINATED]: "Terminated"
};
  