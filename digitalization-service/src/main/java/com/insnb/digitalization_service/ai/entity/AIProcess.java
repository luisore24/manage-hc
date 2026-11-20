package com.insnb.digitalization_service.ai.entity;

import com.insnb.digitalization_service.processing.entity.JobProcess;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "proceso_ia",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_proceso_ia_trabajo",
                        columnNames = {"trabajo_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_proceso_ia_estado",
                        columnList = "estado"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIProcess {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "trabajo_id",
            nullable = false,
            unique = true
    )
    private JobProcess job;

    @Column(
            name = "estado",
            nullable = false,
            length = 20
    )
    @Builder.Default
    private String status = "PENDING";

    @Column(
            name = "modelo",
            length = 150
    )
    private String modelName;

    @Min(0)
    @Column(
            name = "cantidad_intentos",
            nullable = false
    )
    @Builder.Default
    private Integer attemptCount = 0;

    @Column(
            name = "fecha_solicitud",
            nullable = false
    )
    private Instant requestDate;

    @Column(name = "fecha_inicio")
    private Instant beginDate;

    @Column(name = "fecha_fin")
    private Instant endDate;

    @Column(
            name = "mensaje_error",
            columnDefinition = "TEXT"
    )
    private String errorMessage;

    @PrePersist
    protected void onCreate() {

        if (requestDate == null) {
            requestDate = Instant.now();
        }

        if (attemptCount == null) {
            attemptCount = 0;
        }

        if (status == null) {
            status = "PENDING";
        }
    }


}
