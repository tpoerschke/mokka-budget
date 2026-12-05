package de.timkodiert.mokka;

import java.time.LocalDate;
import java.time.Month;
import java.util.Arrays;

import org.jspecify.annotations.Nullable;

import de.timkodiert.mokka.domain.PaymentType;
import de.timkodiert.mokka.domain.TurnoverDirection;
import de.timkodiert.mokka.domain.model.Account;
import de.timkodiert.mokka.domain.model.Category;
import de.timkodiert.mokka.domain.model.FixedTurnover;
import de.timkodiert.mokka.domain.model.MonthYear;
import de.timkodiert.mokka.domain.model.PaymentInformation;
import de.timkodiert.mokka.domain.model.UniqueTurnover;
import de.timkodiert.mokka.domain.model.UniqueTurnoverInformation;

public class TestDataProvider {

    private TestDataProvider() {}

    public static UniqueTurnover createUniqueTurnover(LocalDate date, String receiver, int amount) {
        return createUniqueTurnover(date, receiver, amount, null);
    }

    public static UniqueTurnover createUniqueTurnover(LocalDate date, String receiver, int amount, Account account) {
        UniqueTurnover turnover = new UniqueTurnover();
        turnover.setDate(date);
        turnover.setBiller(receiver);
        turnover.setAccount(account);
        UniqueTurnoverInformation info = UniqueTurnoverInformation.total(turnover, amount);
        turnover.getPaymentInformations().add(info);
        return turnover;
    }

    @SuppressWarnings("UnusedReturnValue")
    public static UniqueTurnover createUniqueTurnoverWithCategory(LocalDate date, String receiver, int amount, Category category) {
        UniqueTurnover turnover = createUniqueTurnover(date, receiver, amount);
        UniqueTurnoverInformation info = turnover.getPaymentInformations().getFirst();
        info.setCategory(category);
        category.getUniqueTurnoverInformation().add(info);
        return turnover;
    }

    public static UniqueTurnover createTransfer(LocalDate date, String receiver, int amount, Account account, Account targetAccount) {
        UniqueTurnover turnover = createUniqueTurnover(date, receiver, amount, account);
        turnover.setTargetAccount(targetAccount);
        turnover.getPaymentInformations().getFirst().setDirection(TurnoverDirection.TRANSFER);
        return turnover;
    }

    public static FixedTurnover createFixedTurnover(String position, int value, MonthYear start, @Nullable MonthYear end) {
        PaymentInformation info = new PaymentInformation();
        info.setType(PaymentType.MONTHLY);
        info.setMonthsOfPayment(Arrays.stream(Month.values()).map(Month::getValue).toList());
        info.setValue(Math.abs(value));
        info.setStart(start);
        info.setEnd(end);
        FixedTurnover turnover = new FixedTurnover();
        turnover.setPosition(position);
        turnover.setDirection(value > 0 ? TurnoverDirection.IN : TurnoverDirection.OUT);
        turnover.getPaymentInformations().add(info);
        return turnover;
    }

    @SuppressWarnings("UnusedReturnValue")
    public static FixedTurnover createFixedTurnoverWithCategory(String position, int value, MonthYear start, @Nullable MonthYear end, Category category) {
        FixedTurnover turnover = createFixedTurnover(position, value, start, end);
        turnover.setCategory(category);
        category.getFixedExpenses().add(turnover);
        return turnover;
    }

    public static Account createAccount(String name, int balance, LocalDate referenceDate) {
        Account account = new Account();
        account.setName(name);
        account.setBalanceReference(balance);
        account.setBalanceReferenceDate(referenceDate);
        return account;
    }

    public static Category createCategory(String name) {
        Category category = new Category();
        category.setName(name);
        return category;
    }
}
