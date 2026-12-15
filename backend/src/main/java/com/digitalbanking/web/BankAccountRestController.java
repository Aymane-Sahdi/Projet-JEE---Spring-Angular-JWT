package com.digitalbanking.web;

import com.digitalbanking.dtos.*;
import com.digitalbanking.services.BankAccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
public class BankAccountRestController {

    private final BankAccountService service;

    public BankAccountRestController(BankAccountService service) {
        this.service = service;
    }

    @GetMapping
    public List<BankAccountDTO> accounts() {
        return service.listAccounts();
    }

    @GetMapping("/{accountId}")
    public BankAccountDTO account(@PathVariable String accountId) {
        return service.getAccount(accountId);
    }

    @GetMapping("/{accountId}/operations")
    public List<AccountOperationDTO> operations(@PathVariable String accountId) {
        return service.accountOperations(accountId);
    }

    @GetMapping("/{accountId}/pageOperations")
    public AccountHistoryDTO history(@PathVariable String accountId,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "5") int size) {
        return service.accountHistory(accountId, page, size);
    }

    @PostMapping("/current")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public BankAccountDTO newCurrentAccount(@Valid @RequestBody NewAccountRequestDTO request) {
        return service.saveCurrentAccount(request.initialBalance(), request.overDraft(), request.customerId());
    }

    @PostMapping("/saving")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public BankAccountDTO newSavingAccount(@Valid @RequestBody NewAccountRequestDTO request) {
        return service.saveSavingAccount(request.initialBalance(), request.interestRate(), request.customerId());
    }

    @PostMapping("/debit")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public OperationRequestDTO debit(@Valid @RequestBody OperationRequestDTO request) {
        service.debit(request.accountId(), request.amount(), request.description());
        return request;
    }

    @PostMapping("/credit")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public OperationRequestDTO credit(@Valid @RequestBody OperationRequestDTO request) {
        service.credit(request.accountId(), request.amount(), request.description());
        return request;
    }

    @PostMapping("/transfer")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public TransferRequestDTO transfer(@Valid @RequestBody TransferRequestDTO request) {
        service.transfer(request.accountSource(), request.accountDestination(),
                request.amount(), request.description());
        return request;
    }
}
