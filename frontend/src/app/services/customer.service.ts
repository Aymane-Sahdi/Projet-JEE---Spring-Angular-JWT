import { Injectable } from '@angular/core';
import { HttpClient } from "@angular/common/http";
import { Observable } from "rxjs";
import { Customer } from "../model/customer.model";
import { BankAccount } from "../model/account.model";
import { environment } from "../../environments/environment";

@Injectable({
  providedIn: 'root'
})
export class CustomerService {
  constructor(private http: HttpClient) { }

  public getCustomers(): Observable<Array<Customer>> {
    return this.http.get<Array<Customer>>(environment.backendHost + "/customers");
  }
  public searchCustomers(keyword: string): Observable<Array<Customer>> {
    return this.http.get<Array<Customer>>(environment.backendHost + "/customers/search",
      { params: { keyword: keyword ?? '' } });
  }
  public getCustomer(id: number): Observable<Customer> {
    return this.http.get<Customer>(environment.backendHost + "/customers/" + id);
  }
  public getCustomerAccounts(id: number): Observable<Array<BankAccount>> {
    return this.http.get<Array<BankAccount>>(environment.backendHost + "/customers/" + id + "/accounts");
  }
  public saveCustomer(customer: Customer): Observable<Customer> {
    return this.http.post<Customer>(environment.backendHost + "/customers", customer);
  }
  public deleteCustomer(id: number) {
    return this.http.delete(environment.backendHost + "/customers/" + id);
  }
}
