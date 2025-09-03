package com.viasoft.product.product.domain;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder                      
@ToString(exclude = "products")
@Entity
@Table(name = "categories",
       uniqueConstraints = @UniqueConstraint(name = "uk_category_name", columnNames = "name"))
public class Category extends BaseEntity {

    @Column(name = "name", nullable = false, length = 80)
    private String name;

    @OneToMany(mappedBy = "category")
    private Set<Product> products = new LinkedHashSet<>();
}
