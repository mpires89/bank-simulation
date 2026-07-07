package com.mpires.banksimulation.service;

import com.mpires.banksimulation.dto.EventRequest;
import com.mpires.banksimulation.dto.EventResponse;
import com.mpires.banksimulation.entity.Account;
import com.mpires.banksimulation.enums.EventType;
import com.mpires.banksimulation.repository.AccountRepository;
import com.mpires.banksimulation.service.impl.WithdrawProcessor;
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
public class WithdrawProcessorTest {

    @Mock
    private AccountRepository repository;

    @InjectMocks
    private WithdrawProcessor processor;

    @Test
    public void testProcessWithdrawSuccess() {
        EventRequest request = new EventRequest(EventType.WITHDRAW, null, "100", 5);
        Account existingAccount = new Account("100", 20);

        // Nota: O método agora é findByIdWithLock
        when(repository.findByIdWithLock("100")).thenReturn(Optional.of(existingAccount));
        when(repository.save(any(Account.class))).thenAnswer(i -> i.getArgument(0));

        EventResponse response = processor.process(request);

        assertNotNull(response.getOrigin());
        assertEquals(15, response.getOrigin().getBalance());
        verify(repository, times(1)).save(any(Account.class));
    }

    @Test
    public void testProcessWithdrawNotFound() {
        EventRequest request = new EventRequest(EventType.WITHDRAW, null, "100", 5);
        when(repository.findByIdWithLock("100")).thenReturn(Optional.empty());

        EventResponse response = processor.process(request);

        assertNull(response);
        verify(repository, never()).save(any(Account.class));
    }

    @Test
    public void testProcessWithdrawInsufficientBalance() {
        EventRequest request = new EventRequest(EventType.WITHDRAW, null, "100", 50);
        Account existingAccount = new Account("100", 20);
        when(repository.findByIdWithLock("100")).thenReturn(Optional.of(existingAccount));

        EventResponse response = processor.process(request);

        assertNull(response);
        verify(repository, never()).save(any(Account.class));
    }
}
