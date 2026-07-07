package com.mpires.banksimulation.service;

import com.mpires.banksimulation.dto.EventRequest;
import com.mpires.banksimulation.dto.EventResponse;
import com.mpires.banksimulation.entity.Account;
import com.mpires.banksimulation.enums.EventType;
import com.mpires.banksimulation.repository.AccountRepository;
import com.mpires.banksimulation.service.impl.TransferProcessor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransferProcessorTest {

    @Mock
    private AccountRepository repository;

    @InjectMocks
    private TransferProcessor processor;

    @Test
    public void testProcessTransferSuccess() {
        EventRequest request = new EventRequest(EventType.TRANSFER, "300", "100", 15);
        Account originAccount = new Account("100", 20);

        when(repository.findByIdWithLock("100")).thenReturn(Optional.of(originAccount));
        when(repository.findByIdWithLock("300")).thenReturn(Optional.empty());
        when(repository.save(any(Account.class))).thenAnswer(i -> i.getArgument(0));

        EventResponse response = processor.process(request);

        assertNotNull(response.getOrigin());
        assertNotNull(response.getDestination());
        assertEquals(5, response.getOrigin().getBalance());
        assertEquals(15, response.getDestination().getBalance());
        verify(repository, times(2)).save(any(Account.class));
    }
}