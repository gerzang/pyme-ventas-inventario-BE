package com.pyme.backend.entity;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class EntityLifecycleTest {

    @Test
    void userPrePersist_setsCreatedAtOnlyWhenNull() {
        User userNullDate = new User();
        userNullDate.prePersist();
        assertThat(userNullDate.getCreatedAt()).isNotNull();

        Instant fixed = Instant.parse("2026-01-01T00:00:00Z");
        User userPresetDate = User.builder().createdAt(fixed).build();
        userPresetDate.prePersist();
        assertThat(userPresetDate.getCreatedAt()).isEqualTo(fixed);
    }

    @Test
    void categoryPrePersist_setsCreatedAtOnlyWhenNull() {
        Category catNullDate = new Category();
        catNullDate.prePersist();
        assertThat(catNullDate.getCreatedAt()).isNotNull();

        Instant fixed = Instant.parse("2026-01-01T00:00:00Z");
        Category catPresetDate = Category.builder().createdAt(fixed).build();
        catPresetDate.prePersist();
        assertThat(catPresetDate.getCreatedAt()).isEqualTo(fixed);
    }

    @Test
    void productLifecycle_prePersistAndPreUpdate() {
        Product prodNullDates = new Product();
        prodNullDates.prePersist();
        assertThat(prodNullDates.getCreatedAt()).isNotNull();
        assertThat(prodNullDates.getUpdatedAt()).isNotNull();

        Instant fixed = Instant.parse("2026-01-01T00:00:00Z");
        Product prodPresetDates = Product.builder().createdAt(fixed).updatedAt(fixed).build();
        prodPresetDates.prePersist();
        assertThat(prodPresetDates.getCreatedAt()).isEqualTo(fixed);
        assertThat(prodPresetDates.getUpdatedAt()).isEqualTo(fixed);

        prodPresetDates.preUpdate();
        assertThat(prodPresetDates.getUpdatedAt()).isAfter(fixed);
    }
}
