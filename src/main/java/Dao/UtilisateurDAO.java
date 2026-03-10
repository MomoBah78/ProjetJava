package Dao;

import com.example.javafx.entities.Utilisateur;

import javax.persistence.*;
import java.util.List;

public class UtilisateurDAO {

    private EntityManager entityManager;

    public UtilisateurDAO() {
        this.entityManager = Persistence.createEntityManagerFactory("bibliothequePU").createEntityManager();
    }

    public void save(Utilisateur utilisateur) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.persist(utilisateur);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public Utilisateur findById(Long id) {
        return entityManager.find(Utilisateur.class, id);
    }

    public List<Utilisateur> findAll() {
        TypedQuery<Utilisateur> query = entityManager.createQuery("SELECT u FROM Utilisateur u", Utilisateur.class);
        return query.getResultList();
    }

    public void update(Utilisateur utilisateur) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.merge(utilisateur);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public void delete(Utilisateur utilisateur) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.remove(entityManager.contains(utilisateur) ? utilisateur : entityManager.merge(utilisateur));
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public Utilisateur findByLogin(String login) {
        TypedQuery<Utilisateur> query = entityManager.createQuery("SELECT u FROM Utilisateur u WHERE u.login = :login", Utilisateur.class);
        query.setParameter("login", login);
        try {
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public void close() {
        if (entityManager != null && entityManager.isOpen()) {
            entityManager.close();
        }
    }
    public Utilisateur getConnexion(String login, String password) {
        String jpql = "SELECT u FROM Utilisateur u WHERE u.login = :login AND u.motDePasse = :password";

        try {
            return entityManager.createQuery(jpql, Utilisateur.class)
                    .setParameter("login", login)
                    .setParameter("password", password)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}