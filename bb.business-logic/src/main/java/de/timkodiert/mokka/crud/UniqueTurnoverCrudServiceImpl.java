package de.timkodiert.mokka.crud;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import jakarta.inject.Inject;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.mapstruct.factory.Mappers;

import de.timkodiert.mokka.account.AccountBalanceCalculatorFactory;
import de.timkodiert.mokka.domain.FixedTurnoverDTO;
import de.timkodiert.mokka.domain.ManageViewContainer;
import de.timkodiert.mokka.domain.Reference;
import de.timkodiert.mokka.domain.SimplifiedUniqueTurnoverDTO;
import de.timkodiert.mokka.domain.UniqueTurnoverCrudService;
import de.timkodiert.mokka.domain.UniqueTurnoverDTO;
import de.timkodiert.mokka.domain.model.Account;
import de.timkodiert.mokka.domain.model.Category;
import de.timkodiert.mokka.domain.model.UniqueTurnover;
import de.timkodiert.mokka.domain.model.UniqueTurnoverInformation;
import de.timkodiert.mokka.domain.repository.AccountsRepository;
import de.timkodiert.mokka.domain.repository.UniqueExpenseInformationRepository;
import de.timkodiert.mokka.domain.repository.UniqueTurnoverRepository;
import de.timkodiert.mokka.representation.RowType;
import de.timkodiert.mokka.util.CollectionUtils;
import de.timkodiert.mokka.util.ObjectUtils;

@RequiredArgsConstructor(onConstructor_ = @Inject)
public class UniqueTurnoverCrudServiceImpl implements UniqueTurnoverCrudService {

    private final ReferenceResolver referenceResolver;
    private final UniqueTurnoverRepository uniqueTurnoverRepository;
    private final UniqueExpenseInformationRepository uniqueTurnoverInformationRepository;
    private final AccountBalanceCalculatorFactory accountBalanceCalculatorFactory;
    private final AccountsRepository accountsRepository;

    @Override
    public ManageViewContainer<UniqueTurnoverDTO> readAll(int page, @Nullable Reference<FixedTurnoverDTO> fixedTurnoverRef) {
        Integer fixedTurnoverId = ObjectUtils.ifNull(fixedTurnoverRef, Reference::id);
        UniqueTurnoverMapper mapper = Mappers.getMapper(UniqueTurnoverMapper.class);
        List<UniqueTurnoverDTO> turnovers = uniqueTurnoverRepository.findPageSortedByDateDesc(page, fixedTurnoverId)
                                                                    .stream()
                                                                    .map(mapper::uniqueTurnoverToUniqueTurnoverDto)
                                                                    .toList();
        int numberOfPages = uniqueTurnoverRepository.getNumberOfPages(fixedTurnoverId);
        return new ManageViewContainer<>(turnovers, numberOfPages);
    }

    @Override
    public List<SimplifiedUniqueTurnoverDTO> readSortedByDateDesc(int limit) {
        return uniqueTurnoverRepository.findByLimitSortedByDateDesc(limit)
                                       .stream()
                                       .map(ut -> new SimplifiedUniqueTurnoverDTO(ut.getId(), ut.getBiller(), ut.getDate(), ut.getTotalValue(), RowType.DEFAULT))
                                       .toList();
    }

    @Override
    public UniqueTurnoverDTO readById(int id) {
        UniqueTurnoverMapper mapper = Mappers.getMapper(UniqueTurnoverMapper.class);
        return mapper.uniqueTurnoverToUniqueTurnoverDto(uniqueTurnoverRepository.findById(id));
    }

    @Override
    public boolean create(UniqueTurnoverDTO uniqueTurnoverDTO) {
        UniqueTurnover uniqueTurnover = new UniqueTurnover();
        UniqueTurnoverMapper uniqueTurnoverMapper = Mappers.getMapper(UniqueTurnoverMapper.class);
        uniqueTurnoverMapper.updateUniqueTurnover(uniqueTurnoverDTO, uniqueTurnover, referenceResolver);
        linkTurnoverInformation(uniqueTurnover);
        uniqueTurnoverRepository.merge(uniqueTurnover);
        calculateAccountBalances(uniqueTurnover);
        return true;
    }

    @Override
    public boolean update(UniqueTurnoverDTO uniqueTurnoverDTO) {
        UniqueTurnover uniqueTurnover = uniqueTurnoverRepository.findById(uniqueTurnoverDTO.getId());
        Set<Account> accountsPreUpdate = getAccounts(uniqueTurnover);
        UniqueTurnoverMapper uniqueTurnoverMapper = Mappers.getMapper(UniqueTurnoverMapper.class);
        uniqueTurnoverMapper.updateUniqueTurnover(uniqueTurnoverDTO, uniqueTurnover, referenceResolver);
        linkTurnoverInformation(uniqueTurnover);
        uniqueTurnoverRepository.merge(uniqueTurnover);
        Set<Account> accountsAfterUpdate = getAccounts(uniqueTurnover);
        calculateAccountBalances(CollectionUtils.union(accountsPreUpdate, accountsAfterUpdate));
        return true;
    }

    @Override
    public boolean delete(int id) {
        UniqueTurnover uniqueTurnover = uniqueTurnoverRepository.findById(id);
        if (uniqueTurnover == null) {
            return false;
        }
        uniqueTurnoverRepository.remove(uniqueTurnover);
        calculateAccountBalances(uniqueTurnover);
        return true;
    }

    private void linkTurnoverInformation(UniqueTurnover uniqueTurnover) {
        uniqueTurnover.getPaymentInformations().forEach(info -> {
            info.setExpense(uniqueTurnover);
            if (info.getId() < 0) {
                info.setId(0);
            }
        });
        uniqueTurnover.getPaymentInformations().forEach(info -> {
            Category category = info.getCategory();
            if (category == null) {
                return;
            }
            boolean notYetLinked = category.getUniqueExpenseInformation().stream().noneMatch(i -> i.getId() == info.getId());
            if (notYetLinked) {
                category.getUniqueExpenseInformation().add(info);
            }
        });
    }

    private void calculateAccountBalances(UniqueTurnover turnover) {
        calculateBalanceAndPersist(turnover.getAccount());
        if (turnover.isTransfer()) {
            calculateBalanceAndPersist(turnover.getTargetAccount());
        }
    }

    private Set<Account> getAccounts(UniqueTurnover turnover) {
        if (turnover.isTransfer()) {
            return Set.of(turnover.getAccount(), turnover.getTargetAccount());
        }
        return Set.of(turnover.getAccount());
    }

    private void calculateAccountBalances(Collection<Account> accounts) {
        accounts.forEach(this::calculateBalanceAndPersist);
    }

    private void calculateBalanceAndPersist(Account account) {
        accountBalanceCalculatorFactory.createBalanceCalculator(account).calculateBalanceSinceReferenceDate();
        accountsRepository.merge(account);
    }

    @Override
    public List<String> getUniqueTurnoverLabels() {
        return uniqueTurnoverRepository.findAll().stream().map(UniqueTurnover::getBiller).distinct().toList();
    }

    @Override
    public List<String> getUniqueTurnoverInformationLabels() {
        return uniqueTurnoverInformationRepository.findAll().stream().map(UniqueTurnoverInformation::getLabel).distinct().toList();
    }
}
