package com.insnb.digitalization_service.processing.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "revision_documental",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_revision_trabajo",
                        columnNames = {"trabajo_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_revision_estado",
                        columnList = "estado"
                ),
                @Index(
                        name = "idx_revision_usuario",
                        columnList = "usuario_revisor_id"
                )
        }
)
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trabajo_id", nullable = false, unique = true)
    private JobProcess job;

    @Column(name = "estado", nullable = false, length = 30)
    private String status = "PENDING";

    @Column(name = "motivo_revision", columnDefinition = "text")
    private String reviewReason;

    @Column(name = "observaciones", columnDefinition = "text")
    private String comment;

    @Column(name = "usuario_revisor_id")
    private UUID userValidator;

    @Column(name = "fecha_asignacion")
    private Instant assignedDate;

    @Column(name = "fecha_revision")
    private Instant reviewDaten;

    @Column(name = "fecha_creacion", nullable = false)
    private Instant creationDate;

    @PrePersist
    protected void onCreate() {
        if (creationDate == null) {
            creationDate = Instant.now();
        }
    }

}
