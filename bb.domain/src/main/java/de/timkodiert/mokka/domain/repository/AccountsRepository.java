package de.timkodiert.mokka.domain.repository;

import javax.inject.Inject;

import de.timkodiert.mokka.domain.model.Account;
import de.timkodiert.mokka.domain.util.EntityManager;

public class AccountsRepository extends Repository<Account> {

    @Inject
    public AccountsRepository(EntityManager entityManager) {
        super(entityManager, Account.class);
    }
}
