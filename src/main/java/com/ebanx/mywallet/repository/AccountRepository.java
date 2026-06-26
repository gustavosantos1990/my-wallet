package com.ebanx.mywallet.repository;

import com.ebanx.mywallet.model.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<AccountEntity, String> {

    default AccountEntity selectPersistAccount(final String accountId) {
        return this.findById(accountId)
                .orElseGet(() -> this.save(new AccountEntity(accountId, 0L)));
    }

}
