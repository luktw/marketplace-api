package com.marketplace.exception;

import org.springframework.stereotype.Component;

/**
 * Factory for creating standardized exceptions with consistent error messages.
 * Centralizes exception creation logic to ensure consistent error messaging across the application.
 *
 * <p>Benefits:
 * <ul>
 *   <li>DRY principle - no duplication of exception creation logic</li>
 *   <li>Consistent error message formats</li>
 *   <li>Easier to add i18n support in the future</li>
 *   <li>Single source of truth for error messages</li>
 *   <li>Simplified testing - only need to test factory</li>
 * </ul>
 *
 * <p>Usage example:
 * <pre>
 * // Instead of: throw new NotFoundException("Customer not found: " + id);
 * throw exceptionFactory.notFound("Customer", id);
 * </pre>
 */
@Component
public class ExceptionFactory {

    private static final String NOT_FOUND_MESSAGE = "%s not found with ID: %s";
    private static final String INVALID_STATE_MESSAGE = "Invalid state: %s";
    private static final String INVALID_ARGUMENT_MESSAGE = "Invalid %s: %s";
    private static final String ALREADY_EXISTS_MESSAGE = "%s already exists with %s: %s";
    private static final String VALIDATION_FAILED_MESSAGE = "Validation failed for %s: %s";

    /**
     * Creates a NotFoundException for an entity not found by ID.
     *
     * @param entityType The type of entity (e.g., "Customer", "Product")
     * @param id The entity identifier
     * @return NotFoundException with standardized message
     */
    public NotFoundException notFound(String entityType, Object id) {
        return new NotFoundException(String.format(NOT_FOUND_MESSAGE, entityType, formatId(id)));
    }

    /**
     * Creates a NotFoundException for an entity not found by a specific field.
     *
     * @param entityType The type of entity
     * @param fieldName The field name used in the search
     * @param fieldValue The field value that wasn't found
     * @return NotFoundException with standardized message
     */
    public NotFoundException notFoundByField(String entityType, String fieldName, Object fieldValue) {
        return new NotFoundException(
            String.format("%s not found with %s: %s", entityType, fieldName, fieldValue)
        );
    }

    /**
     * Creates an IllegalStateException for invalid state transitions or conditions.
     *
     * @param message The state error description
     * @return IllegalStateException with standardized message
     */
    public IllegalStateException invalidState(String message) {
        return new IllegalStateException(String.format(INVALID_STATE_MESSAGE, message));
    }

    /**
     * Creates an IllegalArgumentException for invalid arguments.
     *
     * @param argumentName The name of the invalid argument
     * @param value The invalid value
     * @return IllegalArgumentException with standardized message
     */
    public IllegalArgumentException invalidArgument(String argumentName, Object value) {
        return new IllegalArgumentException(String.format(INVALID_ARGUMENT_MESSAGE, argumentName, value));
    }

    /**
     * Creates an IllegalArgumentException for validation failures.
     *
     * @param entityType The type of entity being validated
     * @param validationMessage The validation error description
     * @return IllegalArgumentException with standardized message
     */
    public IllegalArgumentException validationFailed(String entityType, String validationMessage) {
        return new IllegalArgumentException(String.format(VALIDATION_FAILED_MESSAGE, entityType, validationMessage));
    }

    /**
     * Creates an IllegalStateException for duplicate entities.
     *
     * @param entityType The type of entity
     * @param fieldName The field that has a duplicate value
     * @param fieldValue The duplicate value
     * @return IllegalStateException with standardized message
     */
    public IllegalStateException alreadyExists(String entityType, String fieldName, Object fieldValue) {
        return new IllegalStateException(
            String.format(ALREADY_EXISTS_MESSAGE, entityType, fieldName, fieldValue)
        );
    }

    /**
     * Formats an ID for display in error messages.
     * For UUIDs, shows first 8 characters. For other types, uses toString().
     *
     * @param id The identifier to format
     * @return Formatted ID string
     */
    private String formatId(Object id) {
        if (id == null) {
            return "null";
        }
        String idString = id.toString();
        // For UUIDs (36 chars with dashes), show first 8 characters
        if (idString.length() == 36 && idString.charAt(8) == '-') {
            return idString.substring(0, 8);
        }
        return idString;
    }
}
