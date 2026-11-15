package com.insnb.digitalization_service.ocr.entity;

import com.insnb.digitalization_service.processing.entity.ExecutionProcess;
import com.insnb.digitalization_service.processing.entity.JobProcess;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "resultado_pagina_ocr",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_resultado_ejecucion_pagina",
                        columnNames = {"ejecucion_id", "numero_pagina"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_resultado_ejecucion",
                        columnList = "ejecucion_id"
                ),
                @Index(
                        name = "idx_resultado_estado",
                        columnList = "estado"
                )
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResultPageOCR {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ejecucion_id", nullable = false)
    private ExecutionProcess execution;

    @Column(name = "numero_pagina", nullable = false)
    private Integer pageNumber;

    @Column(name = "estado", nullable = false, length = 30)
    private String status;

    @Column(name = "texto_completo", columnDefinition = "text")
    private String textComplete;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "lineas_ocr", columnDefinition = "jsonb")
    private JsonNode lineOcr;

    @Column(name = "confianza_promedio", precision = 5, scale = 4)
    private BigDecimal averageConfidence;

    @Column(name = "motor_ocr", length = 50)
    private String motorOcr;

    @Column(name = "version_motor", length = 30)
    private String versionMotor;

    @Column(name = "fecha_procesamiento")
    private Instant processDate;

}
