package de.timkodiert.mokka.domain;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import de.timkodiert.mokka.representation.HasRowType;
import de.timkodiert.mokka.representation.RowType;

@Setter
@Getter
public class AccountDTO implements HasRowType {

    private int id = 0;
    @NotBlank(message = "{account.name.notBlank}")
    private String name;
    private int balanceReference;
    @NotNull(message = "{attribute.notNull}")
    private LocalDate balanceReferenceDate;
    private int balance;

    public boolean isNew() {
        return id <= 0;
    }

    @Override
    public RowType getRowType() {
        return RowType.DEFAULT;
    }
}
