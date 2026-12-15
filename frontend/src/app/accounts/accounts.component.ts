import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule } from "@angular/forms";
import { ActivatedRoute } from "@angular/router";
import { AccountsService } from "../services/accounts.service";
import { catchError, Observable, throwError } from "rxjs";
import { AccountDetails } from "../model/account.model";
import { CommonModule } from "@angular/common";
import { AuthService } from "../services/auth.service";

@Component({
  selector: 'app-accounts',
  templateUrl: './accounts.component.html',
  styleUrls: ['./accounts.component.css'],
  imports: [ReactiveFormsModule, CommonModule],
  standalone: true,
})
export class AccountsComponent implements OnInit {
  accountFormGroup!: FormGroup;
  currentPage: number = 0;
  pageSize: number = 5;
  accountObservable!: Observable<AccountDetails>;
  operationFromGroup!: FormGroup;
  errorMessage!: string;
  operationError?: string;

  constructor(private fb: FormBuilder, private accountService: AccountsService,
              private route: ActivatedRoute, public auth: AuthService) { }

  ngOnInit(): void {
    this.accountFormGroup = this.fb.group({
      accountId: this.fb.control('')
    });
    this.operationFromGroup = this.fb.group({
      operationType: this.fb.control(null),
      amount: this.fb.control(0),
      description: this.fb.control(null),
      accountDestination: this.fb.control(null)
    });
    // Opened from a customer's page: /accounts?accountId=...
    const accountId = this.route.snapshot.queryParamMap.get('accountId');
    if (accountId) {
      this.accountFormGroup.patchValue({ accountId });
      this.handleSearchAccount();
    }
  }

  handleSearchAccount() {
    this.errorMessage = '';
    let accountId: string = this.accountFormGroup.value.accountId;
    this.accountObservable = this.accountService.getAccount(accountId, this.currentPage, this.pageSize).pipe(
      catchError(err => {
        this.errorMessage = err.error?.message ?? err.message;
        return throwError(() => err);
      })
    );
  }

  gotoPage(page: number) {
    this.currentPage = page;
    this.handleSearchAccount();
  }

  handleAccountOperation() {
    this.operationError = undefined;
    let accountId: string = this.accountFormGroup.value.accountId;
    let operationType = this.operationFromGroup.value.operationType;
    let amount: number = Number(this.operationFromGroup.value.amount);
    let description: string = this.operationFromGroup.value.description;
    let accountDestination: string = this.operationFromGroup.value.accountDestination;
    let request;
    if (operationType == 'DEBIT') {
      request = this.accountService.debit(accountId, amount, description);
    } else if (operationType == 'CREDIT') {
      request = this.accountService.credit(accountId, amount, description);
    } else if (operationType == 'TRANSFER') {
      request = this.accountService.transfer(accountId, accountDestination, amount, description);
    } else {
      this.operationError = 'Choose an operation type';
      return;
    }
    request.subscribe({
      next: () => {
        alert(`${operationType} saved`);
        this.operationFromGroup.reset({ amount: 0 });
        this.currentPage = 0;
        this.handleSearchAccount();
      },
      error: err => this.operationError = err.error?.message ?? 'Operation failed'
    });
  }
}
