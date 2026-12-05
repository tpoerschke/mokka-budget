package de.timkodiert.mokka.crud;

import java.util.List;

import jakarta.inject.Inject;
import org.mapstruct.factory.Mappers;

import de.timkodiert.mokka.account.AccountBalanceCalculatorFactory;
import de.timkodiert.mokka.domain.AccountCrudService;
import de.timkodiert.mokka.domain.AccountDTO;
import de.timkodiert.mokka.domain.Reference;
import de.timkodiert.mokka.domain.model.Account;
import de.timkodiert.mokka.domain.repository.AccountsRepository;
import de.timkodiert.mokka.domain.repository.FixedExpensesRepository;
import de.timkodiert.mokka.domain.repository.UniqueTurnoverRepository;

public class AccountCrudServiceImpl implements AccountCrudService {

    private final AccountsRepository accountsRepository;
    private final UniqueTurnoverRepository uniqueTurnoverRepository;
    private final FixedExpensesRepository fixedExpensesRepository;
    private final AccountBalanceCalculatorFactory accountBalanceCalculatorFactory;

    @Inject
    public AccountCrudServiceImpl(AccountsRepository accountsRepository,
                                  UniqueTurnoverRepository uniqueTurnoverRepository,
                                  FixedExpensesRepository fixedExpensesRepository,
                                  AccountBalanceCalculatorFactory accountBalanceCalculatorFactory) {
        this.accountsRepository = accountsRepository;
        this.uniqueTurnoverRepository = uniqueTurnoverRepository;
        this.fixedExpensesRepository = fixedExpensesRepository;
        this.accountBalanceCalculatorFactory = accountBalanceCalculatorFactory;
    }

    @Override
    public List<Reference<AccountDTO>> findAllAsReference() {
        return accountsRepository.findAll().stream().map(a -> new Reference<>(AccountDTO.class, a.getId(), a.getName())).toList();
    }

    @Override
    public List<AccountDTO> readAll() {
        AccountMapper accountMapper = Mappers.getMapper(AccountMapper.class);
        return accountsRepository.findAll().stream().map(accountMapper::accountToDto).toList();
    }

    @Override
    public AccountDTO readById(int id) {
        AccountMapper accountMapper = Mappers.getMapper(AccountMapper.class);
        return accountMapper.accountToDto(accountsRepository.findById(id));
    }

    @Override
    public boolean create(AccountDTO accountDTO) {
        Account newAccount = new Account();
        AccountMapper accountMapper = Mappers.getMapper(AccountMapper.class);
        accountMapper.updateAccount(accountDTO, newAccount);
        newAccount.setBalance(newAccount.getBalanceReference());
        accountBalanceCalculatorFactory.createBalanceCalculator(newAccount).calculateBalanceSinceReferenceDate();
        accountsRepository.persist(newAccount);
        return true;
    }

    @Override
    public boolean update(AccountDTO accountDTO) {
        Account account = accountsRepository.findById(accountDTO.getId());
        AccountMapper accountMapper = Mappers.getMapper(AccountMapper.class);
        accountMapper.updateAccount(accountDTO, account);
        accountBalanceCalculatorFactory.createBalanceCalculator(account).calculateBalanceSinceReferenceDate();
        accountsRepository.merge(account);
        return true;
    }

    @Override
    public boolean delete(int id) {
        Account account = accountsRepository.findById(id);
        if (account == null
                || uniqueTurnoverRepository.existsByAccount(id)
                || fixedExpensesRepository.existsByAccount(id)) {
            return false;
        }
        accountsRepository.remove(account);
        return true;
    }
}
