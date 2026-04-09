export enum EmployeeStatus {
  ONBOARDING = 'ONBOARDING',
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
  TERMINATED = 'TERMINATED'
}

export const EmployeeStatusLabels: Record<EmployeeStatus, string> = {
  [EmployeeStatus.ONBOARDING]: "Onboarding",
  [EmployeeStatus.ACTIVE]: "Active",
  [EmployeeStatus.INACTIVE]: "Inactive",
  [EmployeeStatus.TERMINATED]: "Terminated"
};
  