package com.digitalbanking.services;

import com.digitalbanking.dtos.*;
import com.digitalbanking.entities.*;
import com.digitalbanking.enums.AccountStatus;
import com.digitalbanking.enums.OperationType;
import com.digitalbanking.exceptions.*;
import com.digitalbanking.mappers.BankMapper;
import com.digitalbanking.repositories.AccountOperationRepository;
import com.digitalbanking.repositories.BankAccountRepository;
import com.digitalbanking.repositories.CustomerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class BankAccountServiceImpl implements BankAccountService {

    private final CustomerRepository customerRepository;
    private final BankAccountRepository bankAccountRepository;
    private final AccountOperationRepository operationRepository;
    private final BankMapper mapper;

    public BankAccountServiceImpl(CustomerRepository customerRepository,
                                  BankAccountRepository bankAccountRepository,
                                  AccountOperationRepository operationRepository,
                                  BankMapper mapper) {
        this.customerRepository = customerRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.operationRepository = operationRepository;
        this.mapper = mapper;
    }

    // ---------- Customers ----------

    @Override
    @Transactional(readOnly = true)
    public List<CustomerDTO> listCustomers() {
        return customerRepository.findAll().stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerDTO> searchCustomers(String keyword) {
        String kw = keyword == null ? "" : keyword.trim();
        return customerRepository.findByNameContainingIgnoreCaseOrderByName(kw)
                .stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDTO getCustomer(Long customerId) {
        return mapper.toDto(findCustomer(customerId));
    }

    @Override
    public CustomerDTO saveCustomer(CustomerDTO dto) {
        Customer customer = mapper.toEntity(new CustomerDTO(null, dto.name(), dto.email()));
        return mapper.toDto(customerRepository.save(customer));
    }

    @Override
    public CustomerDTO updateCustomer(Long customerId, CustomerDTO dto) {
        Customer customer = findCustomer(customerId);
        customer.setName(dto.name());
        customer.setEmail(dto.email());
        return mapper.toDto(customer);
    }

    @Override
    public void deleteCustomer(Long customerId) {
        customerRepository.delete(findCustomer(customerId));
    }

    // ---------- Accounts ----------

    @Override
    public BankAccountDTO saveCurrentAccount(double initialBalance, double overDraft, Long customerId) {
        CurrentAccount account = new CurrentAccount();
        account.setOverDraft(overDraft);
        return mapper.toDto(createAccount(account, initialBalance, customerId));
    }

    @Override
    public BankAccountDTO saveSavingAccount(double initialBalance, double interestRate, Long customerId) {
        SavingAccount account = new SavingAccount();
        account.setInterestRate(interestRate);
        return mapper.toDto(createAccount(account, initialBalance, customerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BankAccountDTO> listAccounts() {
        return bankAccountRepository.findAll().stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BankAccountDTO> customerAccounts(Long customerId) {
        findCustomer(customerId);
        return bankAccountRepository.findByCustomerId(customerId).stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BankAccountDTO getAccount(String accountId) {
        return mapper.toDto(findAccount(accountId));
    }

    // ---------- Operations ----------

    @Override
    public void debit(String accountId, double amount, String description) {
        BankAccount account = findAccount(accountId);
        checkUsable(account);
        checkAmount(amount);
        if (account.getBalance() - amount < account.minimumBalance()) {
            throw new BalanceNotSufficientException(accountId);
        }
        record(account, OperationType.DEBIT, amount, description);
        account.setBalance(account.getBalance() - amount);
    }

    @Override
    public void credit(String accountId, double amount, String description) {
        BankAccount account = findAccount(accountId);
        checkUsable(account);
        checkAmount(amount);
        record(account, OperationType.CREDIT, amount, description);
        account.setBalance(account.getBalance() + amount);
    }

    @Override
    public void transfer(String sourceId, String destinationId, double amount, String description) {
        if (sourceId.equals(destinationId)) {
            throw new InvalidOperationException("Source and destination accounts must be different");
        }
        String label = description == null || description.isBlank() ? "" : " - " + description;
        debit(sourceId, amount, "Transfer to " + destinationId + label);
        credit(destinationId, amount, "Transfer from " + sourceId + label);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountOperationDTO> accountOperations(String accountId) {
        findAccount(accountId);
        return operationRepository.findByBankAccountIdOrderByOperationDateDesc(accountId)
                .stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AccountHistoryDTO accountHistory(String accountId, int page, int size) {
        BankAccount account = findAccount(accountId);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Page<AccountOperation> operations = operationRepository
                .findByBankAccountIdOrderByOperationDateDesc(accountId, PageRequest.of(Math.max(page, 0), safeSize));
        return new AccountHistoryDTO(account.getId(), account.getBalance(), page,
                operations.getTotalPages(), safeSize,
                operations.getContent().stream().map(mapper::toDto).toList());
    }

    // ---------- Helpers ----------

    private Customer findCustomer(Long id) {
        return customerRepository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    private BankAccount findAccount(String id) {
        return bankAccountRepository.findById(id).orElseThrow(() -> new BankAccountNotFoundException(id));
    }

    private BankAccount createAccount(BankAccount account, double initialBalance, Long customerId) {
        if (initialBalance < 0) {
            throw new InvalidOperationException("Initial balance cannot be negative");
        }
        account.setId(UUID.randomUUID().toString());
        account.setCreatedAt(LocalDateTime.now());
        account.setStatus(AccountStatus.ACTIVATED);
        account.setBalance(initialBalance);
        account.setCustomer(findCustomer(customerId));
        return bankAccountRepository.save(account);
    }

    private void checkAmount(double amount) {
        if (amount <= 0) {
            throw new InvalidOperationException("Amount must be greater than zero");
        }
    }

    private void checkUsable(BankAccount account) {
        if (account.getStatus() == AccountStatus.SUSPENDED) {
            throw new InvalidOperationException("Account " + account.getId() + " is suspended");
        }
    }

    private void record(BankAccount account, OperationType type, double amount, String description) {
        AccountOperation operation = new AccountOperation();
        operation.setType(type);
        operation.setAmount(amount);
        operation.setDescription(description);
        operation.setOperationDate(LocalDateTime.now());
        operation.setBankAccount(account);
        operationRepository.save(operation);
    }
}
