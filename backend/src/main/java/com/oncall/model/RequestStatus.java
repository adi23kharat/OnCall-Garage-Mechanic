package com.oncall.model;

/**
 * Lifecycle states of a roadside breakdown service request.
 */
public enum RequestStatus {
    PENDING,
    ACCEPTED,
    ON_THE_WAY,
    ARRIVED,
    COMPLETED,
    CANCELLED
}
