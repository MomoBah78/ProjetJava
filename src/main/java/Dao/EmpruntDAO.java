package Dao;

import com.example.javafx.entities.Emprunt;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import java.util.List;

public class EmpruntDAO {

    private EntityManager entityManager;

    public EmpruntDAO() {
        this.entityManager = Persistence.createEntityManagerFactory("bibliothequePU").createEntityManager();
    }

    public void save(Emprunt emprunt) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.persist(emprunt);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public Emprunt findById(Long id) {
        return entityManager.find(Emprunt.class, id);
    }

    public List<Emprunt> findAll() {
        TypedQuery<Emprunt> query = entityManager.createQuery("SELECT e FROM Emprunt e", Emprunt.class);
        return query.getResultList();
    }

    public void update(Emprunt emprunt) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.merge(emprunt);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public void delete(Emprunt emprunt) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.remove(entityManager.contains(emprunt) ? emprunt : entityManager.merge(emprunt));
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public List<Emprunt> findByAdherentId(Long adherentId) {
        TypedQuery<Emprunt> query = entityManager.createQuery("SELECT e FROM Emprunt e WHERE e.adherent.id = :adherentId", Emprunt.class);
        query.setParameter("adherentId", adherentId);
        return query.getResultList();
    }

    public void close() {
        if (entityManager != null && entityManager.isOpen()) {
            entityManager.close();
        }
    }
}