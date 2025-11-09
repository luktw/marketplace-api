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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for LeadClosedRepository
 * Tests custom queries for closed lead filtering and revenue aggregation
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Lead Closed Repository Tests")
class LeadClosedRepositoryTest {

    private final TestEntityManager entityManager;
    private final LeadClosedRepository leadClosedRepository;

    private LocalDateTime baseDate;
    private UUID sellerId1;
    private UUID sellerId2;
    private UUID mqlId1;
    private UUID mqlId2;
    private UUID mqlId3;

    LeadClosedRepositoryTest(
            @Autowired TestEntityManager entityManager,
            @Autowired LeadClosedRepository leadClosedRepository) {
        this.entityManager = entityManager;
        this.leadClosedRepository = leadClosedRepository;
    }

    @BeforeEach
    void setUp() {
        baseDate = LocalDateTime.now();

        // Create sellers first
        Seller seller1 = Seller.builder()
                .sellerZipCodePrefix("01000")
                .sellerCity("São Paulo")
                .sellerState("SP")
                .build();

        Seller seller2 = Seller.builder()
                .sellerZipCodePrefix("20000")
                .sellerCity("Rio de Janeiro")
                .sellerState("RJ")
                .build();

        seller1 = entityManager.persist(seller1);
        seller2 = entityManager.persist(seller2);

        sellerId1 = seller1.getSellerId();
        sellerId2 = seller2.getSellerId();

        // Create qualified leads
        LeadQualified qualified1 = LeadQualified.builder()
                .firstContactDate(baseDate.minusDays(30))
                .landingPageId("landing_page_1")
                .origin("organic_search")
                .build();

        LeadQualified qualified2 = LeadQualified.builder()
                .firstContactDate(baseDate.minusDays(25))
                .landingPageId("landing_page_2")
                .origin("social_media")
                .build();

        LeadQualified qualified3 = LeadQualified.builder()
                .firstContactDate(baseDate.minusDays(20))
                .landingPageId("landing_page_3")
                .origin("direct")
                .build();

        qualified1 = entityManager.persist(qualified1);
        qualified2 = entityManager.persist(qualified2);
        qualified3 = entityManager.persist(qualified3);

        mqlId1 = qualified1.getMqlId();
        mqlId2 = qualified2.getMqlId();
        mqlId3 = qualified3.getMqlId();

        // Create sample closed leads
        LeadClosed lead1 = LeadClosed.builder()
                .mqlId(mqlId1)
                .sellerId(sellerId1)
                .sdrId("sdr_123")
                .srId("sr_456")
                .wonDate(baseDate.minusDays(20))
                .businessSegment("retail")
                .leadType("new_business")
                .leadBehaviourProfile("innovator")
                .hasCompany(true)
                .hasGtin(true)
                .averageStock(100)
                .businessType("marketplace")
                .declaredProductCatalogSize(500)
                .declaredMonthlyRevenue(new BigDecimal("50000.00"))
                .build();

        LeadClosed lead2 = LeadClosed.builder()
                .mqlId(mqlId2)
                .sellerId(sellerId1)
                .sdrId("sdr_789")
                .srId("sr_456")
                .wonDate(baseDate.minusDays(15))
                .businessSegment("wholesale")
                .leadType("expansion")
                .leadBehaviourProfile("early_adopter")
                .hasCompany(true)
                .hasGtin(false)
                .averageStock(250)
                .businessType("direct_sales")
                .declaredProductCatalogSize(200)
                .declaredMonthlyRevenue(new BigDecimal("25000.00"))
                .build();

        LeadClosed lead3 = LeadClosed.builder()
                .mqlId(mqlId3)
                .sellerId(sellerId2)
                .sdrId("sdr_123")
                .srId("sr_101")
                .wonDate(baseDate.minusDays(10))
                .businessSegment("retail")
                .leadType("new_business")
                .leadBehaviourProfile("majority")
                .hasCompany(false)
                .hasGtin(false)
                .averageStock(50)
                .businessType("marketplace")
                .declaredProductCatalogSize(100)
                .declaredMonthlyRevenue(new BigDecimal("15000.00"))
                .build();

        entityManager.persist(lead1);
        entityManager.persist(lead2);
        entityManager.persist(lead3);
        entityManager.flush();
    }

    @Nested
    @DisplayName("Custom Query Methods")
    class CustomQueryMethodsTests {

        @Test
        @DisplayName("Should find leads by seller ID")
        void shouldFindLeadsBySellerId() {
            // When
            List<LeadClosed> result = leadClosedRepository.findBySellerId(sellerId1);

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(2);
            assertThat(result).extracting("mqlId").containsExactlyInAnyOrder(mqlId1, mqlId2);
        }

        @Test
        @DisplayName("Should find leads by SDR ID")
        void shouldFindLeadsBySdrId() {
            // When
            List<LeadClosed> result = leadClosedRepository.findBySdrId("sdr_123");

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(2);
            assertThat(result).extracting("mqlId").containsExactlyInAnyOrder(mqlId1, mqlId3);
        }

        @Test
        @DisplayName("Should find leads by SR ID")
        void shouldFindLeadsBySrId() {
            // When
            List<LeadClosed> result = leadClosedRepository.findBySrId("sr_456");

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(2);
            assertThat(result).extracting("mqlId").containsExactlyInAnyOrder(mqlId1, mqlId2);
        }

        @Test
        @DisplayName("Should find leads by business segment")
        void shouldFindLeadsByBusinessSegment() {
            // When
            List<LeadClosed> result = leadClosedRepository.findByBusinessSegment("retail");

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(2);
            assertThat(result).extracting("mqlId").containsExactlyInAnyOrder(mqlId1, mqlId3);
        }

        @Test
        @DisplayName("Should find leads by lead type")
        void shouldFindLeadsByLeadType() {
            // When
            List<LeadClosed> result = leadClosedRepository.findByLeadType("expansion");

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getMqlId()).isEqualTo(mqlId2);
        }

        @Test
        @DisplayName("Should find leads won after date")
        void shouldFindLeadsByWonDateAfter() {
            // When
            List<LeadClosed> result = leadClosedRepository.findByWonDateAfter(baseDate.minusDays(12));

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getMqlId()).isEqualTo(mqlId3);
        }

        @Test
        @DisplayName("Should find leads won in date range")
        void shouldFindLeadsByWonDateBetween() {
            // When
            List<LeadClosed> result = leadClosedRepository.findByWonDateBetween(
                    baseDate.minusDays(18), baseDate.minusDays(12));

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getMqlId()).isEqualTo(mqlId2);
        }

        @Test
        @DisplayName("Should find leads with company")
        void shouldFindLeadsByHasCompanyTrue() {
            // When
            List<LeadClosed> result = leadClosedRepository.findByHasCompanyTrue();

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(2);
            assertThat(result).extracting("mqlId").containsExactlyInAnyOrder(mqlId1, mqlId2);
        }

        @Test
        @DisplayName("Should find leads with GTIN")
        void shouldFindLeadsByHasGtinTrue() {
            // When
            List<LeadClosed> result = leadClosedRepository.findByHasGtinTrue();

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getMqlId()).isEqualTo(mqlId1);
        }

        @Test
        @DisplayName("Should find leads with monthly revenue greater than threshold")
        void shouldFindLeadsByMonthlyRevenueGreaterThan() {
            // When
            List<LeadClosed> result = leadClosedRepository.findByDeclaredMonthlyRevenueGreaterThan(
                    new BigDecimal("20000.00"));

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(2);
            assertThat(result).extracting("mqlId").containsExactlyInAnyOrder(mqlId1, mqlId2);
        }

        @Test
        @DisplayName("Should calculate total revenue by business segment")
        void shouldCalculateTotalRevenueByBusinessSegment() {
            // When
            List<Object[]> result = leadClosedRepository.calculateTotalRevenueByBusinessSegment();

            // Then
            assertThat(result).hasSize(2);

            // Check that we have the right totals for each segment
            for (Object[] row : result) {
                String segment = (String) row[0];
                BigDecimal total = (BigDecimal) row[1];

                if ("retail".equals(segment)) {
                    assertThat(total).isEqualByComparingTo(new BigDecimal("65000.00"));
                } else if ("wholesale".equals(segment)) {
                    assertThat(total).isEqualByComparingTo(new BigDecimal("25000.00"));
                }
            }
        }

        @Test
        @DisplayName("Should count leads by business type")
        void shouldCountLeadsByBusinessType() {
            // When
            List<Object[]> result = leadClosedRepository.countLeadsByBusinessType();

            // Then
            assertThat(result).hasSize(2);

            // Check that we have the right counts for each business type
            for (Object[] row : result) {
                String type = (String) row[0];
                Long count = (Long) row[1];

                if ("marketplace".equals(type)) {
                    assertThat(count).isEqualTo(2L);
                } else if ("direct_sales".equals(type)) {
                    assertThat(count).isEqualTo(1L);
                }
            }
        }

        @Test
        @DisplayName("Should find leads by seller and won date range")
        void shouldFindLeadsBySellerIdAndWonDateBetween() {
            // When
            List<LeadClosed> result = leadClosedRepository.findBySellerIdAndWonDateBetween(
                    sellerId1, baseDate.minusDays(25), baseDate.minusDays(10));

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(2);
            assertThat(result).extracting("mqlId").containsExactlyInAnyOrder(mqlId1, mqlId2);
        }
    }
}
