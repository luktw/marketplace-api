package com.marketplace.service.validator;

import com.marketplace.entity.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Default implementation of OrderValidator.
 * Validates Order entity business rules and data integrity.
 *
 * <p>This is an injectable Spring component that can be mocked in tests
 * and configured with different validation strategies if needed.
 */
@Component
public class OrderValidatorImpl implements OrderValidator {

    @Override
    public void validateTimestampChronology(Order order) {
        if (order == null) {
            return;
        }

        LocalDateTime purchaseTime = order.getOrderPurchaseTimestamp();
        LocalDateTime approvalTime = order.getOrderApprovedAt();
        LocalDateTime carrierTime = order.getOrderDeliveredCarrierDate();
        LocalDateTime deliveryTime = order.getOrderDeliveredCustomerDate();
        LocalDateTime estimatedTime = order.getOrderEstimatedDeliveryDate();

        // Purchase timestamp should come before approval
        if (purchaseTime != null && approvalTime != null && approvalTime.isBefore(purchaseTime)) {
            throw new IllegalArgumentException("Order approval time cannot be before purchase time");
        }

        // Approval should come before carrier delivery
        if (approvalTime != null && carrierTime != null && carrierTime.isBefore(approvalTime)) {
            throw new IllegalArgumentException("Carrier delivery time cannot be before approval time");
        }

        // Carrier delivery should come before customer delivery
        if (carrierTime != null && deliveryTime != null && deliveryTime.isBefore(carrierTime)) {
            throw new IllegalArgumentException("Customer delivery time cannot be before carrier delivery time");
        }

        // Estimated delivery should be reasonable (not too far in the past relative to purchase)
        if (purchaseTime != null && estimatedTime != null && estimatedTime.isBefore(purchaseTime.minusDays(1))) {
            throw new IllegalArgumentException("Estimated delivery time cannot be more than 1 day before purchase time");
        }
    }

    @Override
    public boolean isOrderOverdue(Order order) {
        if (order == null || order.getOrderEstimatedDeliveryDate() == null) {
            return false;
        }

        // Order is overdue if estimated delivery has passed and it's not delivered yet
        boolean estimatedPassed = order.getOrderEstimatedDeliveryDate().isBefore(LocalDateTime.now());
        boolean notDelivered = order.getOrderDeliveredCustomerDate() == null;
        boolean notCancelled = !"CANCELLED".equalsIgnoreCase(order.getOrderStatus()) &&
                              !"REFUNDED".equalsIgnoreCase(order.getOrderStatus());

        return estimatedPassed && notDelivered && notCancelled;
    }

    @Override
    public Long calculateProcessingTimeHours(Order order) {
        if (order == null || order.getOrderPurchaseTimestamp() == null || order.getOrderApprovedAt() == null) {
            return null;
        }

        return java.time.temporal.ChronoUnit.HOURS.between(
            order.getOrderPurchaseTimestamp(),
            order.getOrderApprovedAt()
        );
    }
}
