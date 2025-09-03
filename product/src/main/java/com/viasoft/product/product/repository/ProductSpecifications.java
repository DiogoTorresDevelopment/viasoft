package com.viasoft.product.product.repository;

import com.viasoft.product.product.domain.Product;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;


public final class ProductSpecifications {

    private ProductSpecifications() {}

    public static Specification<Product> text(String q) {
        if (q == null || q.isBlank()) return null;
        String like = "%" + q.toLowerCase() + "%";
        return (root, cq, cb) -> cb.or(
            cb.like(cb.lower(root.get("name")), like),
            cb.like(cb.lower(root.get("sku")), like)
        );
    }

    public static Specification<Product> category(Long categoryId) {
        if (categoryId == null) return null;
        return (root, cq, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Product> priceBetween(BigDecimal min, BigDecimal max) {
        if (min == null && max == null) return null;
        return (root, cq, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (min != null) ps.add(cb.greaterThanOrEqualTo(root.get("price"), min));
            if (max != null) ps.add(cb.lessThanOrEqualTo(root.get("price"), max));
            return cb.and(ps.toArray(new Predicate[0]));
        };
    }
}
