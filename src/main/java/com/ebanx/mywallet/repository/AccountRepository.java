package com.ebanx.mywallet.repository;

import com.ebanx.mywallet.model.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<AccountEntity, String> {
}
