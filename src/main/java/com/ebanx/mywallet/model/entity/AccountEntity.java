package com.ebanx.mywallet.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountEntity {

    @Id
    @NotEmpty(message = "id can't be empty")
    @Pattern(regexp = "^[0-9]+$", message = "id must be numeric")
    private String id;

    @Column(nullable = false)
    @NotNull
    private Long balance;

    public void refreshBalanceAgainstAmount(final Long amount) {
        balance = balance + amount;
    }

}
