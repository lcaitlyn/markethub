package edu.lcaitlyn.MarketHub.category.repository;

import edu.lcaitlyn.MarketHub.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
}
