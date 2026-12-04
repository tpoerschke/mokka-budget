package de.timkodiert.mokka.account;

import java.util.Arrays;
import java.util.List;

import jakarta.inject.Inject;
import jakarta.inject.Provider;
import lombok.RequiredArgsConstructor;

import de.timkodiert.mokka.domain.model.Account;
import de.timkodiert.mokka.domain.repository.UniqueTurnoverRepository;

@RequiredArgsConstructor(onConstructor_ = @Inject)
public class AccountBalanceCalculatorFactory {

    private final Provider<UniqueTurnoverRepository> uniqueTurnoverRepositoryProvider;

    public List<AccountBalanceCalculator> createBalanceCalculators(Account... accounts) {
        return Arrays.stream(accounts).map(this::createBalanceCalculator).toList();
    }

    public AccountBalanceCalculator createBalanceCalculator(Account account) {
        return new AccountBalanceCalculator(uniqueTurnoverRepositoryProvider.get(), account);
    }
}
