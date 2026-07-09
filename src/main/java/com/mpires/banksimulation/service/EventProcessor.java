package com.mpires.banksimulation.service;

import com.mpires.banksimulation.dto.EventRequest;
import com.mpires.banksimulation.dto.EventResponse;
import com.mpires.banksimulation.enums.EventType;

public interface EventProcessor {
    EventResponse process(EventRequest request);
    EventType getType();
}
