package com.mpires.banksimulation.service;

import com.mpires.banksimulation.dto.EventRequest;
import com.mpires.banksimulation.dto.EventResponse;
import com.mpires.banksimulation.entity.Account;
import com.mpires.banksimulation.enums.EventType;
import com.mpires.banksimulation.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @Mock
    private AccountRepository repository;

    @Mock
    private com.mpires.banksimulation.service.EventProcessor depositProcessor;

    private AccountService service;

    @BeforeEach
    public void setup() {
        lenient().when(depositProcessor.getType()).thenReturn(EventType.DEPOSIT);

        service = new AccountService(repository, List.of(depositProcessor));
    }

    @Test
    public void testReset() {
        service.reset();
        verify(repository, times(1)).deleteAll();
    }

    @Test
    public void testGetAccount() {
        Account mockAccount = new Account("100", 20);
        when(repository.findById("100")).thenReturn(Optional.of(mockAccount));

        Account account = service.getAccount("100");
        assertNotNull(account);
        assertEquals(20, account.getBalance());
    }

    @Test
    public void testProcessEventRoutesCorrectly() {
        EventRequest request = new EventRequest(EventType.DEPOSIT, "100", null, 10);
        EventResponse expectedResponse = new EventResponse(null, new Account("100", 10));

        when(depositProcessor.process(request)).thenReturn(expectedResponse);

        EventResponse response = service.processEvent(request);

        assertNotNull(response);
        verify(depositProcessor, times(1)).process(request);
    }

    @Test
    public void testProcessNegativeAmount() {
        EventRequest request = new EventRequest(EventType.DEPOSIT, "100", null, -10);
        EventResponse response = service.processEvent(request);
        assertNull(response);
    }

    @Test
    public void testProcessZeroAmount() {
        EventRequest request = new EventRequest(EventType.DEPOSIT, "100", null, 0);
        EventResponse response = service.processEvent(request);
        assertNull(response);
    }

    @Test
    public void testProcessUnmappedEventTypeThrowsException() {
        EventRequest request = new EventRequest(EventType.WITHDRAW, null, "100", 10);

        assertThrows(IllegalArgumentException.class, () -> {
            service.processEvent(request);
        });
    }
}