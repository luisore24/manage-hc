package com.insnb.digitalization_service.processing.entity;


import com.insnb.digitalization_service.ocr.entity.FieldExtracted;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "revision_campo",
        indexes = {
                @Index(
                        name = "idx_revision_campo_revision",
                        columnList = "revision_documental_id"
                ),
                @Index(
                        name = "idx_revision_campo_extraido",
                        columnList = "campo_extraido_id"
                )
        }
)
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewField {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "revision_documental_id", nullable = false)
    private ReviewDocument reviewDocument;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campo_extraido_id")
    private FieldExtracted fieldExtracted;

    @Column(name = "nombre_campo", nullable = false, length = 50)
    private String nameField;

    @Column(name = "valor_original", columnDefinition = "text")
    private String originalValue;

    @Column(name = "valor_corregido", nullable = false, columnDefinition = "text")
    private String valorCorregido;

    @Column(name = "fecha_correccion", nullable = false)
    private Instant correctionDate;

    @PrePersist
    protected void onCreate() {
        if (correctionDate == null) {
            correctionDate = Instant.now();
        }
    }

}
