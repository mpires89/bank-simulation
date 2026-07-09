package com.mpires.banksimulation.service;

import com.mpires.banksimulation.dto.EventRequest;
import com.mpires.banksimulation.dto.EventResponse;
import com.mpires.banksimulation.entity.Account;
import com.mpires.banksimulation.enums.EventType;
import com.mpires.banksimulation.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository repository;
    private final Map<EventType, EventProcessor> processorMap;

    @Autowired
    public AccountService(AccountRepository repository, List<EventProcessor> processors) {
        this.repository = repository;
        this.processorMap = processors.stream()
                .collect(Collectors.toMap(EventProcessor::getType, Function.identity()));
    }

    @Transactional
    public void reset() {
        repository.deleteAll();
    }

    public Account getAccount(String accountId) {
        return repository.findById(accountId).orElse(null);
    }

    public EventResponse processEvent(EventRequest request) {
        if (request.getAmount() <= 0) {
            return null;
        }
        EventProcessor processor = processorMap.get(request.getType());
        if (processor == null) {
            throw new IllegalArgumentException(com.mpires.banksimulation.enums.ErrorMessage.INVALID_EVENT_TYPE.getMessage());
        }
        return processor.process(request);
    }
}
