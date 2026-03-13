package com.nakshee.repository;

import com.nakshee.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findBySlug(String slug);
    Optional<Category> findByName(String name);
    List<Category> findByParentIsNullAndActiveTrue();
    List<Category> findByParentAndActiveTrue(Category parent);
    List<Category> findByActiveTrueOrderByDisplayOrderAsc();
}
