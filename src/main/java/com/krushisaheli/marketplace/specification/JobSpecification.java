
package com.krushisaheli.marketplace.specification;

import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.enums.JobCategory;
import com.krushisaheli.marketplace.enums.JobStatus;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Locale;

public final class JobSpecification {

    private JobSpecification() {
    }

    // Filter jobs by status
    public static Specification<Job> hasStatus(JobStatus status) {
        return (root, query, cb) ->
                status == null
                        ? cb.conjunction()
                        : cb.equal(root.get("status"), status);
    }

    // Filter by job category
    public static Specification<Job> hasCategory(JobCategory category) {
        return (root, query, cb) ->
                category == null
                        ? cb.conjunction()
                        : cb.equal(root.get("category"), category);
    }

    // Filter by village
    public static Specification<Job> hasVillage(String village) {
        return locationFilter("village", village);
    }

    // Filter by district
    public static Specification<Job> hasDistrict(String district) {
        return locationFilter("district", district);
    }

    // Filter by state
    public static Specification<Job> hasState(String state) {
        return locationFilter("state", state);
    }

    // Filter by exact PIN code
    public static Specification<Job> hasPinCode(String pinCode) {
        return (root, query, cb) ->
                pinCode == null || pinCode.isBlank()
                        ? cb.conjunction()
                        : cb.equal(root.get("pinCode"), pinCode.trim());
    }

    // Filter by minimum daily wage
    public static Specification<Job> hasMinimumWage(BigDecimal minWage) {
        return (root, query, cb) ->
                minWage == null
                        ? cb.conjunction()
                        : cb.greaterThanOrEqualTo(
                        root.<BigDecimal>get("wagePerDay"),
                        minWage
                );
    }

    // Filter by maximum daily wage
    public static Specification<Job> hasMaximumWage(BigDecimal maxWage) {
        return (root, query, cb) ->
                maxWage == null
                        ? cb.conjunction()
                        : cb.lessThanOrEqualTo(
                        root.<BigDecimal>get("wagePerDay"),
                        maxWage
                );
    }

    // Show only jobs that still have vacancies
    public static Specification<Job> hasAvailableVacancies() {
        return (root, query, cb) ->
                cb.greaterThan(
                        root.<Integer>get("requiredWorkers"),
                        root.<Integer>get("vacanciesFilled")
                );
    }

    // Combine filters for the alternative search implementation
    public static Specification<Job> search(
            com.krushisaheli.marketplace.dto.JobSearchRequest request) {

        return hasStatus(JobStatus.OPEN)
                .and(hasAvailableVacancies())
                .and(hasCategory(request.getCategory()))
                .and(hasVillage(request.getVillage()))
                .and(hasDistrict(request.getDistrict()))
                .and(hasState(request.getState()))
                .and(hasPinCode(request.getPinCode()))
                .and(hasMinimumWage(request.getMinWage()))
                .and(hasMaximumWage(request.getMaxWage()));
    }

    // Case-insensitive partial location matching
    private static Specification<Job> locationFilter(
            String field,
            String value) {

        return (root, query, cb) -> {

            if (value == null || value.isBlank()) {
                return cb.conjunction();
            }

            return cb.like(
                    cb.lower(root.get(field)),
                    "%" + value.trim().toLowerCase(Locale.ROOT) + "%"
            );
        };
    }
}
