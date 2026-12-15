package com.digitalbanking.mappers;

import com.digitalbanking.dtos.AccountOperationDTO;
import com.digitalbanking.dtos.BankAccountDTO;
import com.digitalbanking.dtos.CustomerDTO;
import com.digitalbanking.entities.*;
import org.springframework.stereotype.Component;

@Component
public class BankMapper {

    public CustomerDTO toDto(Customer customer) {
        return new CustomerDTO(customer.getId(), customer.getName(), customer.getEmail());
    }

    public Customer toEntity(CustomerDTO dto) {
        Customer customer = new Customer(dto.name(), dto.email());
        customer.setId(dto.id());
        return customer;
    }

    public BankAccountDTO toDto(BankAccount account) {
        CustomerDTO customer = toDto(account.getCustomer());
        if (account instanceof CurrentAccount current) {
            return new BankAccountDTO(account.getId(), "CurrentAccount", account.getBalance(),
                    account.getCreatedAt(), account.getStatus(), customer, current.getOverDraft(), null);
        }
        SavingAccount saving = (SavingAccount) account;
        return new BankAccountDTO(account.getId(), "SavingAccount", account.getBalance(),
                account.getCreatedAt(), account.getStatus(), customer, null, saving.getInterestRate());
    }

    public AccountOperationDTO toDto(AccountOperation operation) {
        return new AccountOperationDTO(operation.getId(), operation.getOperationDate(),
                operation.getAmount(), operation.getType(), operation.getDescription());
    }
}
