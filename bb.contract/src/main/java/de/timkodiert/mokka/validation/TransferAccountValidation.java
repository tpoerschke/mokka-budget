package de.timkodiert.mokka.validation;

import org.jspecify.annotations.Nullable;

import de.timkodiert.mokka.domain.AccountDTO;
import de.timkodiert.mokka.domain.Reference;

public final class TransferAccountValidation {

    private TransferAccountValidation() {
    }

    public static boolean areDistinct(@Nullable Reference<AccountDTO> account, @Nullable Reference<AccountDTO> targetAccount) {
        if (account == null || targetAccount == null) {
            return true;
        }
        return account.id() != targetAccount.id();
    }
}