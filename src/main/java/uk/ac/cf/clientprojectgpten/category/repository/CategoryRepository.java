package uk.ac.cf.clientprojectgpten.category.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.clientprojectgpten.category.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}