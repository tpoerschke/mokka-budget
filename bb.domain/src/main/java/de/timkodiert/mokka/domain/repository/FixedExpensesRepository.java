package de.timkodiert.mokka.domain.repository;

import javax.inject.Inject;

import de.timkodiert.mokka.domain.model.BaseEntity_;
import de.timkodiert.mokka.domain.model.FixedTurnover;
import de.timkodiert.mokka.domain.model.FixedTurnover_;
import de.timkodiert.mokka.domain.util.EntityManager;

public class FixedExpensesRepository extends Repository<FixedTurnover> {

    @Inject
    public FixedExpensesRepository(EntityManager entityManager) {
        super(entityManager, FixedTurnover.class);
    }

    public boolean existsByAccount(int accountId) {
        var context = getQueryContext();
        var root = context.root();
        var cb = context.criteriaBuilder();
        var query = context.query();
        query.select(root).where(cb.or(cb.equal(root.get(FixedTurnover_.account).get(BaseEntity_.id), accountId),
                                       cb.equal(root.get(FixedTurnover_.targetAccount).get(BaseEntity_.id), accountId)));
        return !executeQuery(query, 1).isEmpty();
    }
}
