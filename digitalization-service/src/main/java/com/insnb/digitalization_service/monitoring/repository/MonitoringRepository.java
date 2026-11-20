package com.insnb.digitalization_service.monitoring.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import com.insnb.digitalization_service.document.entity.MedicalDocument;
import com.insnb.digitalization_service.processing.entity.JobProcess;
import com.insnb.digitalization_service.processing.entity.BatchProcess;
import com.insnb.digitalization_service.processing.entity.ExecutionProcess;
import com.insnb.digitalization_service.ai.entity.AIProcess;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Repository;

@Repository
public class MonitoringRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public Long countDocuments() {

        return entityManager.createQuery(
                "SELECT COUNT(d) FROM MedicalDocument d",
                Long.class
        ).getSingleResult();

    }

    public Long countJobsByStatus(String status) {

        return entityManager.createQuery(
                        "SELECT COUNT(j) FROM JobProcess j WHERE j.status = :status",
                        Long.class
                )
                .setParameter("status", status)
                .getSingleResult();

    }

    public Long countBatchesByStatus(String status) {

        return entityManager.createQuery(
                        "SELECT COUNT(b) FROM BatchProcess b WHERE b.status = :status",
                        Long.class
                )
                .setParameter("status", status)
                .getSingleResult();

    }

    public Long countExecutionsByStatus(String status) {

        return entityManager.createQuery(
                        "SELECT COUNT(e) FROM ExecutionProcess e WHERE e.status = :status",
                        Long.class
                )
                .setParameter("status", status)
                .getSingleResult();

    }

    public Long countAIProcessesByStatus(String status) {

        return entityManager.createQuery(
                        "SELECT COUNT(a) FROM AIProcess a WHERE a.status = :status",
                        Long.class
                )
                .setParameter("status", status)
                .getSingleResult();

    }


}
