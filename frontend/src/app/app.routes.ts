import { Routes } from '@angular/router';
import {EmployeeListComponent} from "./employees/employee-list/employee-list.component";
import {EmployeeDetailsComponent} from "./employees/employee-details/employee-details.component";

export const routes: Routes = [
  { path: 'employees', component: EmployeeListComponent},
  { path: 'employee-details/:id', component: EmployeeDetailsComponent},
  { path: '', redirectTo:'employees', pathMatch:'full'},

];

