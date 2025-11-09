package com.marketplace.entity;

import java.util.Arrays;
import java.util.Set;

/**
 * Enum representing valid order statuses and their allowed state transitions.
 * This ensures data integrity and business rule compliance for order processing.
 */
public enum OrderStatus {
    PENDING(Set.of("PROCESSING", "CANCELLED")),
    PROCESSING(Set.of("CONFIRMED", "CANCELLED")),
    CONFIRMED(Set.of("SHIPPED", "CANCELLED")),
    SHIPPED(Set.of("DELIVERED", "RETURNED")),
    DELIVERED(Set.of("RETURNED")),
    CANCELLED(Set.of()), // Terminal state
    RETURNED(Set.of("REFUNDED")),
    REFUNDED(Set.of()); // Terminal state

    private final Set<String> allowedTransitions;

    OrderStatus(Set<String> allowedTransitions) {
        this.allowedTransitions = allowedTransitions;
    }

    /**
     * Validates if transition from current status to new status is allowed.
     * 
     * @param currentStatus Current order status
     * @param newStatus Target order status
     * @return true if transition is valid, false otherwise
     */
    public static boolean isValidTransition(String currentStatus, String newStatus) {
        if (currentStatus == null || newStatus == null) {
            return true; // Allow null transitions for creation/updates
        }
        
        if (currentStatus.equals(newStatus)) {
            return true; // Same status is always allowed
        }
        
        try {
            OrderStatus current = OrderStatus.valueOf(currentStatus.toUpperCase());
            return current.allowedTransitions.contains(newStatus.toUpperCase());
        } catch (IllegalArgumentException e) {
            // Invalid status string
            return false;
        }
    }

    /**
     * Validates if the given status string is a valid order status.
     * 
     * @param status Status string to validate
     * @return true if status is valid, false otherwise
     */
    public static boolean isValidStatus(String status) {
        if (status == null) {
            return false;
        }
        
        return Arrays.stream(OrderStatus.values())
                .anyMatch(s -> s.name().equalsIgnoreCase(status));
    }

    /**
     * Gets the allowed transitions for the current status.
     * 
     * @return Set of allowed status transitions
     */
    public Set<String> getAllowedTransitions() {
        return allowedTransitions;
    }
} 