package com.digitalbanking.services;

import com.digitalbanking.dtos.*;
import java.util.List;

public interface BankAccountService {
    List<CustomerDTO> listCustomers();
    List<CustomerDTO> searchCustomers(String keyword);
    CustomerDTO getCustomer(Long customerId);
    CustomerDTO saveCustomer(CustomerDTO customer);
    CustomerDTO updateCustomer(Long customerId, CustomerDTO customer);
    void deleteCustomer(Long customerId);

    BankAccountDTO saveCurrentAccount(double initialBalance, double overDraft, Long customerId);
    BankAccountDTO saveSavingAccount(double initialBalance, double interestRate, Long customerId);
    List<BankAccountDTO> listAccounts();
    List<BankAccountDTO> customerAccounts(Long customerId);
    BankAccountDTO getAccount(String accountId);

    void debit(String accountId, double amount, String description);
    void credit(String accountId, double amount, String description);
    void transfer(String sourceId, String destinationId, double amount, String description);

    List<AccountOperationDTO> accountOperations(String accountId);
    AccountHistoryDTO accountHistory(String accountId, int page, int size);
}
