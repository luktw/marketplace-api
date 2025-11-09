package com.marketplace.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Generic CRUD service interface defining standard operations for all entities.
 * All entity-specific services should extend this interface for consistency.
 *
 * @param <ID> The entity identifier type
 * @param <REQUEST> The request DTO type (for create/update operations)
 * @param <RESPONSE> The response DTO type (for read operations)
 */
public interface CrudService<ID, REQUEST, RESPONSE> {

    /**
     * Retrieves a paginated list of entities.
     *
     * @param pageable Pagination information
     * @return Page of response DTOs
     */
    Page<RESPONSE> list(Pageable pageable);

    /**
     * Retrieves a single entity by its identifier.
     *
     * @param id The entity identifier
     * @return The response DTO
     * @throws com.marketplace.exception.NotFoundException if entity not found
     */
    RESPONSE getById(ID id);

    /**
     * Creates a new entity.
     *
     * @param request The request DTO with entity data
     * @return The created entity as response DTO
     */
    RESPONSE create(REQUEST request);

    /**
     * Updates an existing entity.
     *
     * @param id The entity identifier
     * @param request The request DTO with updated data
     * @return The updated entity as response DTO
     * @throws com.marketplace.exception.NotFoundException if entity not found
     */
    RESPONSE update(ID id, REQUEST request);

    /**
     * Deletes an entity by its identifier.
     *
     * @param id The entity identifier
     * @throws com.marketplace.exception.NotFoundException if entity not found
     */
    void delete(ID id);
}
