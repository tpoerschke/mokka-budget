package de.timkodiert.mokka.account;

import java.time.LocalDate;
import java.time.Month;
import java.util.Arrays;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.timkodiert.mokka.TestDataProvider;
import de.timkodiert.mokka.domain.model.Account;
import de.timkodiert.mokka.domain.model.UniqueTurnover;
import de.timkodiert.mokka.domain.repository.UniqueTurnoverRepository;
import de.timkodiert.mokka.domain.util.EntityManager;
import de.timkodiert.mokka.properties.DatabasePropertiesProvider;

class AccountBalanceCalculatorTest {

    private static final int INITIAL_BALANCE = 1000;
    private static final int YEAR = 2026;
    private static final LocalDate REFERENCE_DATE = LocalDate.of(YEAR, Month.NOVEMBER, 1);

    private EntityManager em;
    private UniqueTurnoverRepository uniqueTurnoverRepository;

    private Account testAccount;
    private Account testTargetAccount;

    @BeforeEach
    void setUp() {
        em = new EntityManager(new DbPath());
        em.openNewSession();
        uniqueTurnoverRepository = new UniqueTurnoverRepository(em);

        testAccount = TestDataProvider.createAccount("TEST ACCOUNT", INITIAL_BALANCE, REFERENCE_DATE);
        testTargetAccount = TestDataProvider.createAccount("TEST TARGET ACCOUNT", INITIAL_BALANCE, REFERENCE_DATE);
        em.persist(testAccount, testTargetAccount);
    }

    @AfterEach
    void tearDown() {
        em.closeSession();
    }

    @Test
    @DisplayName("No turnover after reference date => balance not changed")
    void noTurnoverAfterReferenceDate() {
        persist(TestDataProvider.createUniqueTurnover(REFERENCE_DATE.minusDays(1), "NOT RELEVANT", -100, testAccount),
                TestDataProvider.createUniqueTurnover(REFERENCE_DATE, "NOT RELEVANT", -100, testAccount));

        create(testAccount).calculateBalanceSinceReferenceDate();

        assertEquals(INITIAL_BALANCE, testAccount.getBalance());
    }

    @Test
    @DisplayName("Existing turnover after reference date => balance is changed")
    void turnoverAfterReferenceDate() {
        persist(TestDataProvider.createUniqueTurnover(REFERENCE_DATE.plusDays(1), "RELEVANT", -200, testAccount),
                TestDataProvider.createUniqueTurnover(REFERENCE_DATE.plusDays(2), "RELEVANT", 100, testAccount));

        create(testAccount).calculateBalanceSinceReferenceDate();

        assertEquals(INITIAL_BALANCE - 100, testAccount.getBalance());
    }

    @Test
    @DisplayName("Transfer between accounts")
    void transferBetweenAccounts() {
        persist(TestDataProvider.createTransfer(REFERENCE_DATE.plusDays(1), "TRANSFER", 100, testAccount, testTargetAccount));

        create(testAccount).calculateBalanceSinceReferenceDate();
        create(testTargetAccount).calculateBalanceSinceReferenceDate();

        assertEquals(INITIAL_BALANCE - 100, testAccount.getBalance());
        assertEquals(INITIAL_BALANCE + 100, testTargetAccount.getBalance());
    }

    @Test
    @DisplayName("Transfer between accounts (amount of 0)")
    void transferBetweenAccountsAmountOf0() {
        persist(TestDataProvider.createTransfer(REFERENCE_DATE.plusDays(1), "TRANSFER", 0, testAccount, testTargetAccount));

        create(testAccount).calculateBalanceSinceReferenceDate();
        create(testTargetAccount).calculateBalanceSinceReferenceDate();

        assertEquals(INITIAL_BALANCE, testAccount.getBalance());
        assertEquals(INITIAL_BALANCE, testTargetAccount.getBalance());
    }

    @Test
    @DisplayName("Several calculations => same account balance")
    void severalCalculationsSameAccountBalance() {
        persist(TestDataProvider.createUniqueTurnover(REFERENCE_DATE.plusDays(2), "RELEVANT", 100, testAccount));

        AccountBalanceCalculator accountBalanceCalculator = create(testAccount);
        accountBalanceCalculator.calculateBalanceSinceReferenceDate();
        accountBalanceCalculator.calculateBalanceSinceReferenceDate();

        assertEquals(INITIAL_BALANCE + 100, testAccount.getBalance());
    }

    private void persist(UniqueTurnover... uniqueTurnoverList) {
        uniqueTurnoverRepository.persist(Arrays.asList(uniqueTurnoverList));
    }

    private AccountBalanceCalculator create(Account account) {
        return new AccountBalanceCalculator(uniqueTurnoverRepository, account);
    }

    private static class DbPath implements DatabasePropertiesProvider {

        @Override
        public String getFullDbPath() {
            return "jdbc:sqlite::memory:";
        }

        @Override
        public String getFullDbPath(String dbPassword) {
            return null;
        }

        @Override
        public void setDbPassphrase(String dbPassword) {
            // noop
        }
    }
}