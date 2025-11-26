package uk.ac.cf.clientprojectgpten.questions;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "question")
public class Questions {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String text;

    @Column
    private String info;

    @Column(name = "is_start", nullable = false)
    private Boolean isStart;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime created_at;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updated_at;

    @Column(name = "category_id", nullable = false)
    private Long category_id;

    @Column(name = "no_next_question_id")
    private Long no_next_question_id;

    @Column(name = "no_outcome_id")
    private Long no_outcome_id;

    @Column(name = "yes_next_question_id")
    private Long yes_next_question_id;

    @Column(name = "yes_outcome_id")
    private Long yes_outcome_id;

    public Questions() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getInfo() { return info; }
    public void setInfo(String info) { this.info = info; }

    public Boolean getIsStart() { return isStart; }
    public void setIsStart(Boolean isStart) { this.isStart = isStart; }

    public LocalDateTime getCreated_at() { return created_at; }
    public void setCreated_at(LocalDateTime created_at) { this.created_at = created_at; }

    public LocalDateTime getUpdated_at() { return updated_at; }
    public void setUpdated_at(LocalDateTime updated_at) { this.updated_at = updated_at; }

    public Long getCategory_id() { return category_id; }
    public void setCategory_id(Long category_id) { this.category_id = category_id; }

    public Long getNo_next_question_id() { return no_next_question_id; }
    public void setNo_next_question_id(Long no_next_question_id) { this.no_next_question_id = no_next_question_id; }

    public Long getNo_outcome_id() { return no_outcome_id; }
    public void setNo_outcome_id(Long no_outcome_id) { this.no_outcome_id = no_outcome_id; }

    public Long getYes_next_question_id() { return yes_next_question_id; }
    public void setYes_next_question_id(Long yes_next_question_id) { this.yes_next_question_id = yes_next_question_id; }

    public Long getYes_outcome_id() { return yes_outcome_id; }
    public void setYes_outcome_id(Long yes_outcome_id) { this.yes_outcome_id = yes_outcome_id; }
}
