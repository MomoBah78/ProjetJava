package Dao;

import com.example.javafx.entities.Adherent;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import java.util.List;

public class DaoAdherent {

    private EntityManager entityManager;

    public DaoAdherent() {
        this.entityManager = Persistence.createEntityManagerFactory("bibliothequePU").createEntityManager();
    }

    public void save(Adherent adherent) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.persist(adherent);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public Adherent findById(Long id) {
        return entityManager.find(Adherent.class, id);
    }

    public List<Adherent> findAll() {
        TypedQuery<Adherent> query = entityManager.createQuery("SELECT a FROM Adherent a", Adherent.class);
        return query.getResultList();
    }

    public void update(Adherent adherent) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.merge(adherent);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public void delete(Adherent adherent) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.remove(entityManager.contains(adherent) ? adherent : entityManager.merge(adherent));
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public Adherent findByMatricule(String matricule) {
        TypedQuery<Adherent> query = entityManager.createQuery("SELECT a FROM Adherent a WHERE a.matricule = :matricule", Adherent.class);
        query.setParameter("matricule", matricule);
        return query.getSingleResult();
    }

    public void close() {
        if (entityManager != null && entityManager.isOpen()) {
            entityManager.close();
        }
    }
}
