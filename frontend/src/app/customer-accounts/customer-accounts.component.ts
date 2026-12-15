import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Observable, catchError, throwError } from 'rxjs';
import { Customer } from '../model/customer.model';
import { BankAccount } from '../model/account.model';
import { CustomerService } from '../services/customer.service';

@Component({
  selector: 'app-customer-accounts',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './customer-accounts.component.html',
  styleUrls: ['./customer-accounts.component.css']
})
export class CustomerAccountsComponent implements OnInit {
  customerId!: number;
  customer?: Customer;
  accounts$!: Observable<BankAccount[]>;
  errorMessage?: string;

  constructor(private route: ActivatedRoute, private router: Router,
              private customerService: CustomerService) {
    const nav = this.router.getCurrentNavigation();
    if (nav?.extras?.state) {
      this.customer = nav.extras.state as Customer;
    }
  }

  ngOnInit(): void {
    this.customerId = Number(this.route.snapshot.params['id']);
    if (!this.customer) {
      // Page refreshed: load the customer from the API instead of the router state
      this.customerService.getCustomer(this.customerId).subscribe({
        next: c => this.customer = c,
        error: () => this.router.navigate(['/customers'])
      });
    }
    this.accounts$ = this.customerService.getCustomerAccounts(this.customerId).pipe(
      catchError(err => {
        this.errorMessage = err.error?.message ?? err.message;
        return throwError(() => err);
      })
    );
  }
}
