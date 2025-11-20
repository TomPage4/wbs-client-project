package uk.ac.cf.clientprojectgpten.hospital.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "hospital")
@Getter
@Setter
@NoArgsConstructor
public class Hospital {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private int address;
    @Column(nullable = false, name = "created_at")
    private Instant createdAt = Instant.now();
    @Column(nullable = false, name = "updated_at")
    private Instant updatedAt = Instant.now();
}
