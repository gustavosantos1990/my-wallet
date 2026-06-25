package com.ebanx.mywallet.repository;

import com.ebanx.mywallet.model.entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface EventRepository extends JpaRepository<EventEntity, Long> {

    @Query("SELECT SUM(e.amount) FROM EventEntity e WHERE e.account.id = :accountId")
    Long selectSumAmountByAccountId(String accountId);

    @Query("SELECT SUM(e.amount) FROM EventEntity e WHERE e.account.id = :accountId")
    Optional<Long> selectOptionalSumAmountByAccountId(String accountId);

}
