package de.timkodiert.mokka.domain.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Account extends BaseEntity {

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int balanceReference;

    @NotNull
    @Column(nullable = false)
    private LocalDate balanceReferenceDate;

    @Column(nullable = false)
    private int balance;
}
