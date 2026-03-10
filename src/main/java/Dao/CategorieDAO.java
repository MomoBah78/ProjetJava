package Dao;

import com.example.javafx.entities.Categorie;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import java.util.List;

public class CategorieDAO {

    private EntityManager entityManager;

    public CategorieDAO() {
        this.entityManager = Persistence.createEntityManagerFactory("bibliothequePU").createEntityManager();
    }

    public void save(Categorie categorie) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.persist(categorie);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public Categorie findById(Long id) {
        return entityManager.find(Categorie.class, id);
    }

    public List<Categorie> findAll() {
        TypedQuery<Categorie> query = entityManager.createQuery("SELECT c FROM Categorie c", Categorie.class);
        return query.getResultList();
    }

    public void update(Categorie categorie) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.merge(categorie);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public void delete(Categorie categorie) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.remove(entityManager.contains(categorie) ? categorie : entityManager.merge(categorie));
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public Categorie findByLibelle(String libelle) {
        TypedQuery<Categorie> query = entityManager.createQuery("SELECT c FROM Categorie c WHERE c.libelle = :libelle", Categorie.class);
        query.setParameter("libelle", libelle);
        return query.getSingleResult();
    }

    public void close() {
        if (entityManager != null && entityManager.isOpen()) {
            entityManager.close();
        }
    }
}