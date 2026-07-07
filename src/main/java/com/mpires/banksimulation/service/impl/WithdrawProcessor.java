package com.mpires.banksimulation.service.impl;

import com.mpires.banksimulation.dto.EventRequest;
import com.mpires.banksimulation.dto.EventResponse;
import com.mpires.banksimulation.entity.Account;
import com.mpires.banksimulation.enums.EventType;
import com.mpires.banksimulation.repository.AccountRepository;
import com.mpires.banksimulation.service.EventProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class WithdrawProcessor implements EventProcessor {
    private final AccountRepository repository;

    @Override
    @Transactional
    public EventResponse process(EventRequest request) {
        Account origin = repository.findByIdWithLock(request.getOrigin()).orElse(null);

        if (origin == null || origin.getBalance() < request.getAmount()) {
            return null;
        }

        origin.setBalance(origin.getBalance() - request.getAmount());
        repository.save(origin);

        return new EventResponse(origin, null);
    }

    @Override
    public EventType getType() {
        return EventType.WITHDRAW;
    }
}
