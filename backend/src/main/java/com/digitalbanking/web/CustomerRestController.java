package com.digitalbanking.web;

import com.digitalbanking.dtos.BankAccountDTO;
import com.digitalbanking.dtos.CustomerDTO;
import com.digitalbanking.services.BankAccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerRestController {

    private final BankAccountService service;

    public CustomerRestController(BankAccountService service) {
        this.service = service;
    }

    @GetMapping
    public List<CustomerDTO> customers() {
        return service.listCustomers();
    }

    @GetMapping("/search")
    public List<CustomerDTO> search(@RequestParam(defaultValue = "") String keyword) {
        return service.searchCustomers(keyword);
    }

    @GetMapping("/{id}")
    public CustomerDTO customer(@PathVariable Long id) {
        return service.getCustomer(id);
    }

    @GetMapping("/{id}/accounts")
    public List<BankAccountDTO> accounts(@PathVariable Long id) {
        return service.customerAccounts(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public CustomerDTO save(@Valid @RequestBody CustomerDTO customer) {
        return service.saveCustomer(customer);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public CustomerDTO update(@PathVariable Long id, @Valid @RequestBody CustomerDTO customer) {
        return service.updateCustomer(id, customer);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public void delete(@PathVariable Long id) {
        service.deleteCustomer(id);
    }
}
