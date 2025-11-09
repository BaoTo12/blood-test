package com.intern.instrument_service_backend.service.impl;

import com.intern.instrument_service_backend.repository.InstrumentRepository;
import com.intern.instrument_service_backend.repository.ReagentHistoryRepository;
import com.intern.instrument_service_backend.repository.VendorSupplyRepository;
import com.intern.instrument_service_backend.service.VendorService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReagentServiceImpl {

    ReagentHistoryRepository reagentHistoryRepository;
    InstrumentRepository instrumentRepository;
    VendorService vendorService;
    VendorSupplyRepository vendorSupplyRepository;

}
