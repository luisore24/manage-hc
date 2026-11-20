package com.insnb.digitalization_service.ai.entity;

import com.insnb.digitalization_service.ocr.entity.ResultPageOCR;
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
        name = "campo_extraido",
        indexes = {
                @Index(
                        name = "idx_campo_trabajo",
                        columnList = "trabajo_id"
                ),
                @Index(
                        name = "idx_campo_nombre",
                        columnList = "nombre_campo"
                ),
                @Index(
                        name = "idx_campo_resultado",
                        columnList = "resultado_pagina_ocr_id"
                )
        }
)
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FieldExtracted {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trabajo_id", nullable = false)
    private JobProcess job;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resultado_pagina_ocr_id")
    private ResultPageOCR resultPageOCR;

    @Column(name = "nombre_campo", nullable = false, length = 50)
    private String fieldName;

    @Column(name = "valor_original", columnDefinition = "text")
    private String originalValue;

    @Column(name = "valor_normalizado", columnDefinition = "text")
    private String normalizedValue;

    @Column(name = "confianza", precision = 5, scale = 4)
    private BigDecimal confidence;

    @Column(name = "numero_pagina")
    private Integer pageNumber;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "coordenadas", columnDefinition = "jsonb")
    private JsonNode location;

    @Column(name = "fecha_extraccion", nullable = false)
    private Instant extractionDate;

    @PrePersist
    protected void onCreate() {
        if (extractionDate == null) {
            extractionDate = Instant.now();
        }
    }

}
