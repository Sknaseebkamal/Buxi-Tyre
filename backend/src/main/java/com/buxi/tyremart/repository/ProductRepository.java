package com.buxi.tyremart.repository;

import com.buxi.tyremart.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    List<Product> findByActiveTrue();

    @Query("""
            select p from Product p
            where p.active = true
              and (:query is null or lower(p.name) like lower(concat('%', :query, '%'))
                   or lower(p.brand) like lower(concat('%', :query, '%')))
              and (:categoryId is null or p.categoryId = :categoryId)
            order by p.createdAt desc
            """)
    List<Product> search(String query, UUID categoryId);
}
