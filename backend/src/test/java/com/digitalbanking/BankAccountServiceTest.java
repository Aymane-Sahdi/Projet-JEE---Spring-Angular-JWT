package com.digitalbanking;

import com.digitalbanking.dtos.BankAccountDTO;
import com.digitalbanking.dtos.CustomerDTO;
import com.digitalbanking.exceptions.BalanceNotSufficientException;
import com.digitalbanking.exceptions.BankAccountNotFoundException;
import com.digitalbanking.exceptions.InvalidOperationException;
import com.digitalbanking.services.BankAccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = "app.seed-data=false")
@Transactional
class BankAccountServiceTest {

    @Autowired
    BankAccountService service;

    CustomerDTO customer;

    @BeforeEach
    void setUp() {
        customer = service.saveCustomer(new CustomerDTO(null, "Test Customer", "test@example.com"));
    }

    @Test
    void creditAndDebitUpdateBalanceAndHistory() {
        BankAccountDTO account = service.saveCurrentAccount(1_000, 500, customer.id());

        service.credit(account.id(), 300, "deposit");
        service.debit(account.id(), 200, "withdrawal");

        assertThat(service.getAccount(account.id()).balance()).isEqualTo(1_100);
        assertThat(service.accountOperations(account.id())).hasSize(2);
    }

    @Test
    void currentAccountCanUseOverdraftButNotMore() {
        BankAccountDTO account = service.saveCurrentAccount(100, 500, customer.id());

        service.debit(account.id(), 600, "within overdraft");
        assertThat(service.getAccount(account.id()).balance()).isEqualTo(-500);

        assertThatThrownBy(() -> service.debit(account.id(), 1, "too much"))
                .isInstanceOf(BalanceNotSufficientException.class);
    }

    @Test
    void savingAccountCannotGoBelowZero() {
        BankAccountDTO account = service.saveSavingAccount(100, 3.5, customer.id());

        assertThatThrownBy(() -> service.debit(account.id(), 101, "too much"))
                .isInstanceOf(BalanceNotSufficientException.class);
    }

    @Test
    void transferMovesMoneyBetweenAccounts() {
        BankAccountDTO source = service.saveCurrentAccount(1_000, 0, customer.id());
        BankAccountDTO destination = service.saveSavingAccount(0, 2, customer.id());

        service.transfer(source.id(), destination.id(), 400, "rent");

        assertThat(service.getAccount(source.id()).balance()).isEqualTo(600);
        assertThat(service.getAccount(destination.id()).balance()).isEqualTo(400);
    }

    @Test
    void transferToSameAccountIsRejected() {
        BankAccountDTO account = service.saveCurrentAccount(1_000, 0, customer.id());

        assertThatThrownBy(() -> service.transfer(account.id(), account.id(), 10, "loop"))
                .isInstanceOf(InvalidOperationException.class);
    }

    @Test
    void historyIsPaged() {
        BankAccountDTO account = service.saveCurrentAccount(0, 0, customer.id());
        for (int i = 0; i < 12; i++) {
            service.credit(account.id(), 10, "op " + i);
        }

        var page = service.accountHistory(account.id(), 1, 5);

        assertThat(page.totalPages()).isEqualTo(3);
        assertThat(page.accountOperationDTOS()).hasSize(5);
        assertThat(page.balance()).isEqualTo(120);
    }

    @Test
    void unknownAccountThrows() {
        assertThatThrownBy(() -> service.getAccount("missing"))
                .isInstanceOf(BankAccountNotFoundException.class);
    }

    @Test
    void searchIsCaseInsensitive() {
        assertThat(service.searchCustomers("test cus")).extracting(CustomerDTO::name)
                .containsExactly("Test Customer");
    }
}
