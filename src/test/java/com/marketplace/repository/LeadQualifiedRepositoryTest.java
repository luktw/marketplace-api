package com.marketplace.repository;

import com.marketplace.entity.LeadClosed;
import com.marketplace.entity.LeadQualified;
import com.marketplace.entity.Seller;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for LeadQualifiedRepository
 * Tests custom queries for lead filtering and conversion tracking
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Lead Qualified Repository Tests")
class LeadQualifiedRepositoryTest {

    private final TestEntityManager entityManager;
    private final LeadQualifiedRepository leadQualifiedRepository;

    private LocalDateTime baseDate;
    private UUID mqlId1;
    private UUID mqlId2;
    private UUID mqlId3;

    LeadQualifiedRepositoryTest(
            @Autowired TestEntityManager entityManager,
            @Autowired LeadQualifiedRepository leadQualifiedRepository) {
        this.entityManager = entityManager;
        this.leadQualifiedRepository = leadQualifiedRepository;
    }

    @BeforeEach
    void setUp() {
        baseDate = LocalDateTime.now();

        // Create sample qualified leads
        LeadQualified lead1 = LeadQualified.builder()
                .firstContactDate(baseDate.minusDays(10))
                .landingPageId("landing_page_1")
                .origin("organic_search")
                .build();

        LeadQualified lead2 = LeadQualified.builder()
                .firstContactDate(baseDate.minusDays(7))
                .landingPageId("landing_page_2")
                .origin("social_media")
                .build();

        LeadQualified lead3 = LeadQualified.builder()
                .firstContactDate(baseDate.minusDays(3))
                .landingPageId("landing_page_1")
                .origin("organic_search")
                .build();

        lead1 = entityManager.persist(lead1);
        lead2 = entityManager.persist(lead2);
        lead3 = entityManager.persist(lead3);

        mqlId1 = lead1.getMqlId();
        mqlId2 = lead2.getMqlId();
        mqlId3 = lead3.getMqlId();

        // Create a seller for the closed lead
        Seller seller = Seller.builder()
                .sellerZipCodePrefix("01000")
                .sellerCity("São Paulo")
                .sellerState("SP")
                .build();

        seller = entityManager.persist(seller);

        // Create a closed lead for one of the qualified leads
        LeadClosed closedLead = LeadClosed.builder()
                .mqlId(mqlId1)
                .sellerId(seller.getSellerId())
                .sdrId("sdr_123")
                .srId("sr_456")
                .wonDate(baseDate.minusDays(5))
                .businessSegment("retail")
                .leadType("new_business")
                .hasCompany(true)
                .build();

        entityManager.persist(closedLead);
        entityManager.flush();
    }

    @Nested
    @DisplayName("Custom Query Methods")
    class CustomQueryMethodsTests {

        @Test
        @DisplayName("Should find leads by landing page ID")
        void shouldFindLeadsByLandingPageId() {
            // When
            List<LeadQualified> result = leadQualifiedRepository.findByLandingPageId("landing_page_1");

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(2);
            assertThat(result.get(0).getOrigin()).isEqualTo("organic_search");
            assertThat(result.get(1).getOrigin()).isEqualTo("organic_search");
        }

        @Test
        @DisplayName("Should find leads by origin")
        void shouldFindLeadsByOrigin() {
            // When
            List<LeadQualified> result = leadQualifiedRepository.findByOrigin("social_media");

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getLandingPageId()).isEqualTo("landing_page_2");
        }

        @Test
        @DisplayName("Should find leads with first contact after date")
        void shouldFindLeadsByFirstContactDateAfter() {
            // When
            List<LeadQualified> result = leadQualifiedRepository.findByFirstContactDateAfter(baseDate.minusDays(5));

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getMqlId()).isEqualTo(mqlId3);
        }

        @Test
        @DisplayName("Should find leads with first contact in date range")
        void shouldFindLeadsByFirstContactDateBetween() {
            // When
            List<LeadQualified> result = leadQualifiedRepository.findByFirstContactDateBetween(
                    baseDate.minusDays(8), baseDate.minusDays(5));

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getMqlId()).isEqualTo(mqlId2);
        }

        @Test
        @DisplayName("Should find leads with closed deals")
        void shouldFindLeadsWithClosedDeals() {
            // When
            List<LeadQualified> result = leadQualifiedRepository.findLeadsWithClosedDeals();

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getMqlId()).isEqualTo(mqlId1);
        }

        @Test
        @DisplayName("Should find leads without closed deals")
        void shouldFindLeadsWithoutClosedDeals() {
            // When
            List<LeadQualified> result = leadQualifiedRepository.findLeadsWithoutClosedDeals();

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(2);
            assertThat(result).extracting("mqlId").containsExactlyInAnyOrder(mqlId2, mqlId3);
        }

        @Test
        @DisplayName("Should count leads by origin")
        void shouldCountLeadsByOrigin() {
            // When
            List<Object[]> result = leadQualifiedRepository.countLeadsByOrigin();

            // Then
            assertThat(result).hasSize(2);

            // Check that we have the right counts for each origin
            for (Object[] row : result) {
                String origin = (String) row[0];
                Long count = (Long) row[1];

                if ("organic_search".equals(origin)) {
                    assertThat(count).isEqualTo(2L);
                } else if ("social_media".equals(origin)) {
                    assertThat(count).isEqualTo(1L);
                }
            }
        }

        @Test
        @DisplayName("Should find leads by origin and date range")
        void shouldFindLeadsByOriginAndDateRange() {
            // When
            List<LeadQualified> result = leadQualifiedRepository.findByOriginAndDateRange(
                    "organic_search", baseDate.minusDays(12), baseDate.minusDays(5));

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getMqlId()).isEqualTo(mqlId1);
        }
    }
}
