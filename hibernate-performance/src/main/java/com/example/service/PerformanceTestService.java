package com.example.service;

import com.example.model.Auteur;
import com.example.model.Livre;
import org.hibernate.Session;
import org.hibernate.stat.Statistics;

import javax.persistence.EntityGraph;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.TypedQuery;
import java.util.List;

public class PerformanceTestService {

    private final EntityManagerFactory emf;

    public PerformanceTestService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    // --- Utilitaires statistiques (sans fuite de EntityManager) ---
    private Statistics getStats() {
        EntityManager em = emf.createEntityManager();
        try {
            Session session = em.unwrap(Session.class);
            return session.getSessionFactory().getStatistics();
        } finally {
            em.close();
        }
    }

    public void resetStatistics() {
        getStats().clear();
    }

    public void printStatistics(String label) {
        Statistics stats = getStats();

        long hit = stats.getSecondLevelCacheHitCount();
        long miss = stats.getSecondLevelCacheMissCount();
        double ratio = (hit + miss) > 0 ? (double) hit / (hit + miss) : 0.0;

        System.out.println("\n=== Stats : " + label + " ===");
        System.out.println("Query count        : " + stats.getQueryExecutionCount());
        System.out.println("Max query time (ms): " + stats.getQueryExecutionMaxTime());
        System.out.println("Entities loaded    : " + stats.getEntityLoadCount());
        System.out.println("L2 cache hit/miss  : " + hit + " / " + miss);
        System.out.println("L2 hit ratio       : " + ratio);
    }

    // --- TEST 1 : N+1 sans optimisation ---
    public void testN1Problem() {
        resetStatistics();
        long t0 = System.currentTimeMillis();

        EntityManager em = emf.createEntityManager();
        try {
            List<Auteur> auteurs = em.createQuery("select a from Auteur a", Auteur.class).getResultList();

            for (Auteur a : auteurs) {
                System.out.println("Auteur: " + a.getNom() + " " + a.getPrenom()
                        + " | livres=" + a.getLivres().size());

                for (Livre l : a.getLivres()) {
                    System.out.println("  * " + l.getTitre() + " (" + l.getAnneePublication() + ")"
                            + " | catégories=" + l.getCategories().size());
                }
            }
        } finally {
            em.close();
        }

        System.out.println("Temps: " + (System.currentTimeMillis() - t0) + "ms");
        printStatistics("N+1 (sans optimisation)");
    }

    // --- TEST 2 : JOIN FETCH (auteurs + livres) ---
    public void testJoinFetch() {
        resetStatistics();
        long t0 = System.currentTimeMillis();

        EntityManager em = emf.createEntityManager();
        try {
            List<Auteur> auteurs = em.createQuery(
                    "select distinct a from Auteur a left join fetch a.livres", Auteur.class
            ).getResultList();

            for (Auteur a : auteurs) {
                System.out.println("Auteur: " + a.getNom() + " " + a.getPrenom()
                        + " | livres=" + a.getLivres().size());

                for (Livre l : a.getLivres()) {
                    // catégories encore potentiellement N+1 (normal ici)
                    System.out.println("  * " + l.getTitre() + " (" + l.getAnneePublication() + ")"
                            + " | catégories=" + l.getCategories().size());
                }
            }
        } finally {
            em.close();
        }

        System.out.println("Temps: " + (System.currentTimeMillis() - t0) + "ms");
        printStatistics("JOIN FETCH (auteurs+livres)");
    }

    // --- TEST 3 : EntityGraph (livres + auteur + catégories) ---
    public void testEntityGraph() {
        resetStatistics();
        long t0 = System.currentTimeMillis();

        EntityManager em = emf.createEntityManager();
        try {
            EntityGraph<?> graph = em.getEntityGraph("graph.Livre.categoriesEtAuteur");

            List<Livre> livres = em.createQuery("select l from Livre l", Livre.class)
                    .setHint("javax.persistence.fetchgraph", graph)
                    .getResultList();

            for (Livre l : livres) {
                System.out.println("Livre: " + l.getTitre() + " (" + l.getAnneePublication() + ")");
                System.out.println("  Auteur    : " + l.getAuteur().getNom() + " " + l.getAuteur().getPrenom());
                System.out.println("  Catégories: " + l.getCategories().size());
            }
        } finally {
            em.close();
        }

        System.out.println("Temps: " + (System.currentTimeMillis() - t0) + "ms");
        printStatistics("EntityGraph (livre+auteur+catégories)");
    }

    // --- TEST 4 : Cache de second niveau ---
    public void testSecondLevelCache() {
        System.out.println("\n=== Cache 2nd niveau ===");

        resetStatistics();
        System.out.println("\n1) Premier accès (MISS attendu)");
        EntityManager em1 = emf.createEntityManager();
        try {
            Auteur a = em1.find(Auteur.class, 1L);
            System.out.println("Auteur: " + a.getNom() + " " + a.getPrenom());
        } finally {
            em1.close();
        }
        printStatistics("L2 - premier find");

        resetStatistics();
        System.out.println("\n2) Deuxième accès (HIT attendu)");
        EntityManager em2 = emf.createEntityManager();
        try {
            Auteur a = em2.find(Auteur.class, 1L);
            System.out.println("Auteur: " + a.getNom() + " " + a.getPrenom());
        } finally {
            em2.close();
        }
        printStatistics("L2 - second find");

        System.out.println("\n3) Query cache (cacheable=true)");

        resetStatistics();
        EntityManager em3 = emf.createEntityManager();
        try {
            TypedQuery<Auteur> q = em3.createQuery(
                            "select a from Auteur a where a.nom = :nom", Auteur.class)
                    .setParameter("nom", "Hugo")
                    .setHint("org.hibernate.cacheable", true);

            q.getResultList().forEach(a -> System.out.println("Auteur: " + a.getNom() + " " + a.getPrenom()));
        } finally {
            em3.close();
        }
        printStatistics("Query cache - 1ère exécution");

        resetStatistics();
        EntityManager em4 = emf.createEntityManager();
        try {
            TypedQuery<Auteur> q = em4.createQuery(
                            "select a from Auteur a where a.nom = :nom", Auteur.class)
                    .setParameter("nom", "Hugo")
                    .setHint("org.hibernate.cacheable", true);

            q.getResultList().forEach(a -> System.out.println("Auteur: " + a.getNom() + " " + a.getPrenom()));
        } finally {
            em4.close();
        }
        printStatistics("Query cache - 2ème exécution");
    }

    // --- TEST 5 : Comparaison perf avec/sans cache ---
    public void testPerformanceComparison() {
        System.out.println("\n=== Comparaison perf cache ON/OFF ===");

        // Sans cache (on vide le cache, puis on fait des find)
        EntityManager em = emf.createEntityManager();
        try {
            em.unwrap(Session.class).getSessionFactory().getCache().evictAllRegions();

            long t0 = System.currentTimeMillis();
            for (int i = 0; i < 100; i++) {
                Auteur a = em.find(Auteur.class, (long) ((i % 4) + 1));
                a.getLivres().size();
            }
            System.out.println("Sans cache: " + (System.currentTimeMillis() - t0) + "ms");
        } finally {
            em.close();
        }

        // Avec cache (EntityManager séparé pour simuler plusieurs sessions)
        resetStatistics();
        long t1 = System.currentTimeMillis();

        for (int i = 0; i < 100; i++) {
            EntityManager em2 = emf.createEntityManager();
            try {
                Auteur a = em2.find(Auteur.class, (long) ((i % 4) + 1));
                a.getLivres().size();
            } finally {
                em2.close();
            }
        }

        System.out.println("Avec cache: " + (System.currentTimeMillis() - t1) + "ms");
        printStatistics("Comparaison (avec cache)");
    }
}