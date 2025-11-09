package com.marketplace.service.impl;

import com.marketplace.exception.ExceptionFactory;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.CrudMapper;
import com.marketplace.service.CrudService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Abstract base class for CRUD service implementations using Template Method pattern.
 * Eliminates code duplication across service implementations by providing common CRUD operations.
 *
 * <p>Subclasses must implement {@link #getRepository()}, {@link #getMapper()}, and
 * {@link #getEntityName()} to provide entity-specific components.</p>
 *
 * <p><strong>Usage example:</strong></p>
 * <pre>
 * {@code
 * @Service
 * @RequiredArgsConstructor
 * @Transactional(readOnly = true)
 * public class CustomerServiceImpl
 *         extends AbstractCrudService<Customer, UUID, CustomerRequestDto, CustomerResponseDto>
 *         implements CustomerService {
 *
 *     private final CustomerRepository customerRepository;
 *     private final CustomerMapper customerMapper;
 *
 *     @Override
 *     protected JpaRepository<Customer, UUID> getRepository() {
 *         return customerRepository;
 *     }
 *
 *     @Override
 *     protected CrudMapper<Customer, CustomerRequestDto, CustomerResponseDto> getMapper() {
 *         return customerMapper;
 *     }
 *
 *     @Override
 *     protected String getEntityName() {
 *         return "Customer";
 *     }
 * }
 * }
 * </pre>
 *
 * @param <ENTITY> The JPA entity type
 * @param <ID> The entity identifier type
 * @param <REQUEST> The request DTO type (for create/update operations)
 * @param <RESPONSE> The response DTO type (for read operations)
 */
@Transactional(readOnly = true)
public abstract class AbstractCrudService<ENTITY, ID, REQUEST, RESPONSE>
        implements CrudService<ID, REQUEST, RESPONSE> {

    @Autowired
    private ExceptionFactory exceptionFactory;

    /**
     * Returns the JPA repository for the entity.
     * Subclasses must implement this to provide their specific repository.
     *
     * @return The entity repository
     */
    protected abstract JpaRepository<ENTITY, ID> getRepository();

    /**
     * Returns the mapper for entity-DTO transformations.
     * Subclasses must implement this to provide their specific mapper.
     *
     * @return The entity mapper
     */
    protected abstract CrudMapper<ENTITY, REQUEST, RESPONSE> getMapper();

    /**
     * Returns the human-readable entity name for error messages.
     * Subclasses must implement this to provide their entity name.
     *
     * @return The entity name (e.g., "Customer", "Product")
     */
    protected abstract String getEntityName();

    /**
     * Template method for retrieving paginated list of entities.
     * Fetches entities from repository and maps them to response DTOs.
     *
     * @param pageable Pagination information
     * @return Page of response DTOs
     */
    @Override
    public Page<RESPONSE> list(Pageable pageable) {
        return getRepository().findAll(pageable).map(getMapper()::toDto);
    }

    /**
     * Template method for retrieving a single entity by ID.
     * Uses {@link #findByIdOrThrow(Object)} to handle not found scenarios.
     *
     * @param id The entity identifier
     * @return The response DTO
     * @throws NotFoundException if entity not found
     */
    @Override
    public RESPONSE getById(ID id) {
        ENTITY entity = findByIdOrThrow(id);
        return getMapper().toDto(entity);
    }

    /**
     * Template method for creating a new entity.
     * Converts request DTO to entity, saves it, and returns response DTO.
     *
     * @param request The request DTO with entity data
     * @return The created entity as response DTO
     */
    @Override
    @Transactional
    public RESPONSE create(REQUEST request) {
        ENTITY entity = getMapper().toEntity(request);
        ENTITY saved = getRepository().save(entity);
        return getMapper().toDto(saved);
    }

    /**
     * Template method for updating an existing entity.
     * Fetches entity, applies updates from DTO, saves, and returns response DTO.
     *
     * @param id The entity identifier
     * @param request The request DTO with updated data
     * @return The updated entity as response DTO
     * @throws NotFoundException if entity not found
     */
    @Override
    @Transactional
    public RESPONSE update(ID id, REQUEST request) {
        ENTITY entity = findByIdOrThrow(id);
        getMapper().updateEntityFromDto(request, entity);
        ENTITY saved = getRepository().save(entity);
        return getMapper().toDto(saved);
    }

    /**
     * Template method for deleting an entity by ID.
     * Verifies entity exists before deletion.
     *
     * @param id The entity identifier
     * @throws NotFoundException if entity not found
     */
    @Override
    @Transactional
    public void delete(ID id) {
        if (!getRepository().existsById(id)) {
            throw exceptionFactory.notFound(getEntityName(), id);
        }
        getRepository().deleteById(id);
    }

    /**
     * Helper method to find entity by ID or throw NotFoundException.
     * Provides consistent error messages across all services using ExceptionFactory.
     *
     * @param id The entity identifier
     * @return The entity
     * @throws NotFoundException if entity not found
     */
    protected ENTITY findByIdOrThrow(ID id) {
        return getRepository().findById(id)
                .orElseThrow(() -> exceptionFactory.notFound(getEntityName(), id));
    }

    /**
     * Helper method to verify entity exists by ID or throw NotFoundException.
     * Useful for validation before operations.
     *
     * @param id The entity identifier
     * @throws NotFoundException if entity not found
     */
    protected void verifyExistsOrThrow(ID id) {
        if (!getRepository().existsById(id)) {
            throw exceptionFactory.notFound(getEntityName(), id);
        }
    }

    /**
     * Provides access to the ExceptionFactory for subclasses.
     * Allows subclasses to create standardized exceptions for their specific needs.
     *
     * @return The exception factory
     */
    protected ExceptionFactory getExceptionFactory() {
        return exceptionFactory;
    }
}
