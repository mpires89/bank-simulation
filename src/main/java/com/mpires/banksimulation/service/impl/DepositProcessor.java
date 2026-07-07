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
public class DepositProcessor implements EventProcessor {
    private final AccountRepository repository;

    @Override
    @Transactional
    public EventResponse process(EventRequest request) {
        Account dest = repository.findByIdWithLock(request.getDestination())
                .orElse(new Account(request.getDestination(), 0));

        dest.setBalance(dest.getBalance() + request.getAmount());
        repository.save(dest);

        return new EventResponse(null, dest);
    }

    @Override
    public EventType getType() {
        return EventType.DEPOSIT;
    }
}
