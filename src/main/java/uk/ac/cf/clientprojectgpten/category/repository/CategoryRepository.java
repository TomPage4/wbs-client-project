package uk.ac.cf.clientprojectgpten.category.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uk.ac.cf.clientprojectgpten.category.model.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

}
