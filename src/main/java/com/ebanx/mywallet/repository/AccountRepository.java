package com.ebanx.mywallet.repository;

import com.ebanx.mywallet.model.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<AccountEntity, String> {

    /**
     * Try to select account from database, saves new one in
     * case is not persisted yet.
     * @param accountId the account id
     * @return the account entity
     */
    default AccountEntity selectPersistAccount(final String accountId) {
        return this.findById(accountId)
                .orElseGet(() -> this.save(new AccountEntity(accountId, 0L)));
    }

}
