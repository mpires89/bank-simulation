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
public class TransferProcessor implements EventProcessor {

    private final AccountRepository repository;

    @Override
    @Transactional
    public EventResponse process(EventRequest request) {
        String id1 = request.getOrigin();
        String id2 = request.getDestination();

        Account originT;
        Account destT;

        if (id1.compareTo(id2) < 0) {
            originT = repository.findByIdWithLock(id1).orElse(null);
            destT = repository.findByIdWithLock(id2).orElse(new Account(id2, 0));
        } else {
            destT = repository.findByIdWithLock(id2).orElse(new Account(id2, 0));
            originT = repository.findByIdWithLock(id1).orElse(null);
        }

        if (originT == null || originT.getBalance() < request.getAmount()) {
            return null;
        }

        originT.setBalance(originT.getBalance() - request.getAmount());
        destT.setBalance(destT.getBalance() + request.getAmount());

        repository.save(originT);
        repository.save(destT);

        return new EventResponse(originT, destT);
    }

    @Override
    public EventType getType() {
        return EventType.TRANSFER;
    }

}
