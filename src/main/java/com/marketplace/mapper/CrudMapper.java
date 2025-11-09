package com.marketplace.mapper;

/**
 * Generic CRUD mapper interface for entity-DTO transformations.
 * All entity-specific mappers should extend this interface to ensure consistent mapping methods.
 *
 * @param <ENTITY> The JPA entity type
 * @param <REQUEST> The request DTO type (for create/update operations)
 * @param <RESPONSE> The response DTO type (for read operations)
 */
public interface CrudMapper<ENTITY, REQUEST, RESPONSE> {

    /**
     * Converts an entity to a response DTO.
     *
     * @param entity The entity to convert
     * @return The response DTO
     */
    RESPONSE toDto(ENTITY entity);

    /**
     * Converts a request DTO to an entity.
     * Should ignore ID and relationship fields.
     *
     * @param dto The request DTO
     * @return The entity
     */
    ENTITY toEntity(REQUEST dto);

    /**
     * Updates an existing entity from a request DTO.
     * Should ignore null values and ID/relationship fields.
     *
     * @param dto The request DTO with updates
     * @param entity The existing entity to update
     */
    void updateEntityFromDto(REQUEST dto, ENTITY entity);
}
