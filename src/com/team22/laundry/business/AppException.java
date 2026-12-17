package com.team22.laundry.business;

/**
 * Single checked exception type for every business-rule violation
 * (invalid login, access denied, invalid quantity, illegal status change, ...).
 * Kept as one class on purpose: this stage is MVP scope only.
 */
public class AppException extends Exception {
    public AppException(String message) {
        super(message);
    }
}
