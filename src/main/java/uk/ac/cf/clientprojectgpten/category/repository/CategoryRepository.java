package uk.ac.cf.clientprojectgpten.category.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.clientprojectgpten.category.model.Category;

/**
 * Generic repository for WBS categories (ABO, Rh, etc.).
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {
}
