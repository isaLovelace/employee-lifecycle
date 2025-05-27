import { Routes } from '@angular/router';
import {EmployeeListComponent} from "./employee-list/employee-list.component";
import {EmployeeDetailsComponent} from "./employee-details/employee-details.component";

export const routes: Routes = [
  { path: 'employees', component: EmployeeListComponent},
  { path: 'employee-details/:id', component: EmployeeDetailsComponent},
  { path: '', redirectTo:'employees', pathMatch:'full'},

];

