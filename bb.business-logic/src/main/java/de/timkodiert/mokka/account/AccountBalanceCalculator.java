package de.timkodiert.mokka.account;

import java.time.LocalDate;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import de.timkodiert.mokka.domain.model.Account;
import de.timkodiert.mokka.domain.model.UniqueTurnover;
import de.timkodiert.mokka.domain.repository.UniqueTurnoverRepository;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class AccountBalanceCalculator {

    private final UniqueTurnoverRepository uniqueTurnoverRepository;
    private final Account account;

    public void calculateBalanceSinceReferenceDate() {
        LocalDate referenceDate = account.getBalanceReferenceDate();
        int turnoverSum = uniqueTurnoverRepository.findAllForAccountAfterReferenceDate(account, referenceDate)
                                                  .stream()
                                                  .mapToInt(this::amountForAccount)
                                                  .sum();
        account.setBalance(account.getBalanceReference() + turnoverSum);
    }

    private int amountForAccount(UniqueTurnover turnover) {
        if (turnover.isTransfer()) {
            int transferValue = turnover.getPaymentInformations().getFirst().getValue();
            return turnover.getAccount().getId() == account.getId() ? -transferValue : transferValue;
        }
        return turnover.getTotalValue();
    }
}