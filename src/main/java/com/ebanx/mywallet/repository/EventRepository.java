package com.ebanx.mywallet.repository;

import com.ebanx.mywallet.model.entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<EventEntity, Long> {

}
