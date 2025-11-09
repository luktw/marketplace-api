package com.marketplace.service.validator;

import com.marketplace.entity.Order;

/**
 * Interface for Order entity validation operations.
 * Provides contract for validating business rules and data integrity for orders.
 *
 * <p>By using an interface instead of static utility methods, we enable:
 * <ul>
 *   <li>Dependency injection for better testability</li>
 *   <li>Multiple validation strategies if needed</li>
 *   <li>Mocking in unit tests</li>
 *   <li>Configuration-based validation rules</li>
 * </ul>
 */
public interface OrderValidator {

    /**
     * Validates that order timestamps follow logical chronological order.
     * Purchase must come before approval, approval before delivery, etc.
     *
     * @param order The order to validate
     * @throws IllegalArgumentException if timestamps are not in logical order
     */
    void validateTimestampChronology(Order order);

    /**
     * Checks if an order is overdue based on estimated delivery date.
     * An order is overdue if:
     * - Estimated delivery date has passed
     * - Order has not been delivered yet
     * - Order is not cancelled or refunded
     *
     * @param order The order to check
     * @return true if the order is overdue, false otherwise
     */
    boolean isOrderOverdue(Order order);

    /**
     * Calculates the processing time for an order in hours.
     * Processing time is the duration between purchase and approval.
     *
     * @param order The order to calculate processing time for
     * @return Processing time in hours, or null if cannot be calculated
     */
    Long calculateProcessingTimeHours(Order order);
}
