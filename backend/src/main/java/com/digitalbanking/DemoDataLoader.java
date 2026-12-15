package com.digitalbanking;

import com.digitalbanking.dtos.BankAccountDTO;
import com.digitalbanking.dtos.CustomerDTO;
import com.digitalbanking.services.BankAccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

/** Fills the database with a few customers, accounts and operations for demos. */
@Component
@ConditionalOnProperty(name = "app.seed-data", havingValue = "true")
public class DemoDataLoader implements CommandLineRunner {

    private final BankAccountService service;

    public DemoDataLoader(BankAccountService service) {
        this.service = service;
    }

    @Override
    public void run(String... args) {
        List.of("Hassan", "Imane", "Mohamed", "Salma").forEach(name ->
                service.saveCustomer(new CustomerDTO(null, name, name.toLowerCase() + "@example.com")));

        for (CustomerDTO customer : service.listCustomers()) {
            BankAccountDTO current = service.saveCurrentAccount(10_000, 2_000, customer.id());
            BankAccountDTO saving = service.saveSavingAccount(25_000, 3.5, customer.id());
            for (int i = 1; i <= 6; i++) {
                service.credit(current.id(), 500 + i * 100, "Salary part " + i);
                service.debit(current.id(), 200 + i * 50, "Card payment " + i);
            }
            service.transfer(current.id(), saving.id(), 1_000, "Monthly saving");
        }
    }
}
