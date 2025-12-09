package uk.ac.cf.clientprojectgpten.submission.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase; // ✅ 新增 Import
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import uk.ac.cf.clientprojectgpten.outcome.model.Complexity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class QuestionnaireSubmissionRepositoryTest {

    @Autowired
    private QuestionnaireSubmissionRepository repository;

    @Test
    public void shouldCountCategoryByComplexity() {
        List<Object[]> results = repository.countCategoryByComplexity(Complexity.COMPLEX, null);

        assertThat(results).isNotEmpty();
        assertThat(results.get(0)[0]).isInstanceOf(String.class);
        assertThat(results.get(0)[1]).isInstanceOf(Long.class);
    }
}