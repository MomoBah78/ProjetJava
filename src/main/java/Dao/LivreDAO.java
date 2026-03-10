package Dao;

import com.example.javafx.entities.Livre;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import java.util.List;

public class LivreDAO {

    private EntityManager entityManager;

    public LivreDAO() {
        this.entityManager = Persistence.createEntityManagerFactory("bibliothequePU").createEntityManager();
    }

    public void save(Livre livre) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.persist(livre);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public Livre findById(Long id) {
        return entityManager.find(Livre.class, id);
    }

    public List<Livre> findAll() {
        TypedQuery<Livre> query = entityManager.createQuery("SELECT l FROM Livre l", Livre.class);
        return query.getResultList();
    }

    public void update(Livre livre) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.merge(livre);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public void delete(Livre livre) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.remove(entityManager.contains(livre) ? livre : entityManager.merge(livre));
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) transaction.rollback();
            throw e;
        }
    }
}
