package Utils;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class JpaUtil {

    private static final EntityManagerFactory emf;
    private static final ThreadLocal<EntityManager> threadLocalEntityManager;

    static {
        System.out.println("🔄 Initialisation de JpaUtil...");
        try {
            emf = Persistence.createEntityManagerFactory("bibliothequePU");
            threadLocalEntityManager = new ThreadLocal<>();
            System.out.println("✅ EntityManagerFactory créée avec succès !");

            // Test rapide de connexion
            testConnexion();

        } catch (Exception e) {
            System.err.println("❌ ERREUR : " + e.getMessage());
            e.printStackTrace();
            throw new ExceptionInInitializerError(e);
        }
    }

    private static void testConnexion() {
        EntityManager em = null;
        try {
            em = emf.createEntityManager();
            Object result = em.createNativeQuery("SELECT 1").getSingleResult();
            System.out.println("✅ Connexion à la base OK (test: " + result + ")");

            // Afficher les tables créées
            afficherTables(em);

        } catch (Exception e) {
            System.err.println("❌ Échec connexion : " + e.getMessage());
        } finally {
            if (em != null) em.close();
        }
    }

    private static void afficherTables(EntityManager em) {
        try {
            @SuppressWarnings("unchecked")
            java.util.List<String> tables = em.createNativeQuery(
                            "SHOW TABLES FROM dbbiblioll")
                    .getResultList();

            System.out.println("📊 Tables dans la base :");
            if (tables.isEmpty()) {
                System.out.println("   ⚠️ Aucune table trouvée");
            } else {
                for (String table : tables) {
                    System.out.println("   - " + table);
                }
            }
        } catch (Exception e) {
            // Ignorer si la base n'existe pas encore
        }
    }

    public static EntityManager getEntityManager() {
        EntityManager em = threadLocalEntityManager.get();
        if (em == null || !em.isOpen()) {
            em = emf.createEntityManager();
            threadLocalEntityManager.set(em);
        }
        return em;
    }

    public static void closeEntityManager() {
        EntityManager em = threadLocalEntityManager.get();
        if (em != null) {
            em.close();
            threadLocalEntityManager.remove();
        }
    }

    public static void closeEntityManagerFactory() {
        if (emf != null && emf.isOpen()) {
            emf.close();
            System.out.println("🛑 EntityManagerFactory fermée");
        }
    }
}