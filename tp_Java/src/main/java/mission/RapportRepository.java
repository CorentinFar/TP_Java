package mission;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

public class RapportRepository implements AutoCloseable {

    private final EntityManagerFactory factory;

    public RapportRepository(String unitePersistance) {
        Objects.requireNonNull(unitePersistance, "L'unité de persistance est obligatoire.");

        this.factory = Persistence.createEntityManagerFactory(unitePersistance);
    }

    public RapportRepository(String unitePersistance, String urlBase) {
        Objects.requireNonNull(unitePersistance, "L'unité de persistance est obligatoire.");
        Objects.requireNonNull(urlBase, "L'URL de la base est obligatoire.");

        this.factory = Persistence.createEntityManagerFactory(
            unitePersistance,
            Map.of("jakarta.persistence.jdbc.url", urlBase)
        );
    }

    public void sauvegarder(RapportMission rapport) {
        Objects.requireNonNull(rapport, "Le rapport est obligatoire.");

        EntityManager em = factory.createEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();
            em.persist(rapport);
            transaction.commit();
        } catch (RuntimeException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
        } finally {
            em.close();
        }
    }

    public List<RapportMission> trouverTous() {
        EntityManager em = factory.createEntityManager();

        try {
            return em.createQuery(
                    "SELECT r FROM RapportMission r ORDER BY r.date, r.id",
                    RapportMission.class
                )
                .getResultList();
        } finally {
            em.close();
        }
    }

    public List<RapportMission> trouverParCorpsCeleste(String corpsCeleste) {
        Objects.requireNonNull(corpsCeleste, "Le corps céleste est obligatoire.");

        EntityManager em = factory.createEntityManager();

        try {
            return em.createQuery(
                    "SELECT r FROM RapportMission r WHERE r.corpsCeleste = :corps ORDER BY r.date, r.id",
                    RapportMission.class
                )
                .setParameter("corps", corpsCeleste)
                .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public void close() {
        factory.close();
    }
}