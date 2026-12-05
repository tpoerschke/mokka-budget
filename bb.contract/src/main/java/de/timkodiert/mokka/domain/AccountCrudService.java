package de.timkodiert.mokka.domain;

import java.util.List;

public interface AccountCrudService {

    List<Reference<AccountDTO>> findAllAsReference();
    List<AccountDTO> readAll();
    AccountDTO readById(int id);

    boolean create(AccountDTO accountDTO);
    boolean update(AccountDTO accountDTO);
    boolean delete(int id);
}
