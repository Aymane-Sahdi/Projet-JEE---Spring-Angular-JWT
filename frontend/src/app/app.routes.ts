import { Routes } from '@angular/router';
import { CustomersComponent } from './customers/customers.component';
import { AccountsComponent } from './accounts/accounts.component';
import { NewCustomerComponent } from './new-customer/new-customer.component';
import { CustomerAccountsComponent } from './customer-accounts/customer-accounts.component';
import { LoginComponent } from './login/login.component';
import { NotAuthorizedComponent } from './not-authorized/not-authorized.component';
import { adminGuard, authGuard } from './guards/auth.guard';

export const routes: Routes = [
  { path: "login", component: LoginComponent },
  { path: "customers", component: CustomersComponent, canActivate: [authGuard] },
  { path: "accounts", component: AccountsComponent, canActivate: [authGuard] },
  { path: "new-customer", component: NewCustomerComponent, canActivate: [adminGuard] },
  { path: "customer-accounts/:id", component: CustomerAccountsComponent, canActivate: [authGuard] },
  { path: "not-authorized", component: NotAuthorizedComponent },
  { path: "", redirectTo: "/customers", pathMatch: "full" },
  { path: "**", redirectTo: "/customers" }
];
