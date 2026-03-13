package com.nakshee.repository;

import com.nakshee.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByProductAndApprovedTrue(Product product);
    List<Review> findByUser(User user);
    boolean existsByProductAndUser(Product product, User user);
}
