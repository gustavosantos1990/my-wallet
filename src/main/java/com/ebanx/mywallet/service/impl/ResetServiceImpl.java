package com.ebanx.mywallet.service.impl;

import com.ebanx.mywallet.repository.AccountRepository;
import com.ebanx.mywallet.repository.EventRepository;
import com.ebanx.mywallet.service.ResetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service clear to clear database state.
 */
@Service
@RequiredArgsConstructor
public class ResetServiceImpl implements ResetService {

    /**
     * The events repository
     */
    private final EventRepository eventRepository;

    /**
     * The accounts repository
     */
    private final AccountRepository accountRepository;

    /**
     * Clear all database records
     */
    @Transactional
    @Override
    public void reset() {
        eventRepository.deleteAll();
        accountRepository.deleteAll();
    }
}
