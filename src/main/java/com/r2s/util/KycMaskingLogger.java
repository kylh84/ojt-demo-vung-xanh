package com.r2s.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class KycMaskingLogger {

    private static final Logger log = LoggerFactory.getLogger(KycMaskingLogger.class);

    public void logCustomerVerification(Long customerId, String phoneNumber) {
        log.info("Verified customerId={}, maskedPhone={}", customerId, maskPhone(phoneNumber));
    }

    public static String maskPhone(String rawPhone) {
        if (rawPhone == null || rawPhone.length() < 7) {
            return "***";
        }
        return rawPhone.substring(0, 3) + "****" + rawPhone.substring(rawPhone.length() - 3);
    }
}
