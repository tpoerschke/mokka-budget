package de.timkodiert.mokka.crud;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import de.timkodiert.mokka.domain.AccountDTO;
import de.timkodiert.mokka.domain.model.Account;

@Mapper
public interface AccountMapper {

    AccountDTO accountToDto(Account account);

    @Mapping(target = "balance", ignore = true)
    void updateAccount(AccountDTO dto, @MappingTarget Account entity);
}
