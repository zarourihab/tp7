package com.example.service;

import com.example.model.Auteur;
import com.example.model.Categorie;
import com.example.model.Livre;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import java.util.List;

public class DataInitService {

    private final EntityManagerFactory entityManagerFactory;

    public DataInitService(EntityManagerFactory emf) {
        this.entityManagerFactory = emf;
    }

    public void initData() {

        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            em.getTransaction().begin();

            // --- Création des catégories ---
            Categorie catRoman = new Categorie("Roman", "Œuvres de fiction narrative");
            Categorie catSF = new Categorie("Science-Fiction", "Histoires basées sur des innovations scientifiques");
            Categorie catFantasy = new Categorie("Fantasy", "Univers imaginaire et magique");
            Categorie catPolicier = new Categorie("Policier", "Intrigues et enquêtes criminelles");
            Categorie catBio = new Categorie("Biographie", "Récits de vie de personnalités");

            em.persist(catRoman);
            em.persist(catSF);
            em.persist(catFantasy);
            em.persist(catPolicier);
            em.persist(catBio);

            // --- Auteur 1 ---
            Auteur hugo = new Auteur("Hugo", "Victor", "victor.hugo@example.com");

            Livre mis = new Livre("Les Misérables", 1862, "9782253096344");
            mis.setResume("Histoire de Jean Valjean et de sa quête de rédemption.");
            mis.addCategorie(catRoman);

            Livre notreDame = new Livre("Notre-Dame de Paris", 1831, "9782253096337");
            notreDame.setResume("Le destin tragique de Quasimodo dans la cathédrale de Paris.");
            notreDame.addCategorie(catRoman);

            hugo.addLivre(mis);
            hugo.addLivre(notreDame);

            // --- Auteur 2 ---
            Auteur asimov = new Auteur("Asimov", "Isaac", "isaac.asimov@example.com");

            Livre fondation = new Livre("Fondation", 1951, "9782070415700");
            fondation.setResume("La création d'une fondation pour sauver la civilisation galactique.");
            fondation.addCategorie(catSF);

            Livre robots = new Livre("Les Robots", 1950, "9782290055120");
            robots.setResume("Nouvelles autour des lois de la robotique.");
            robots.addCategorie(catSF);

            asimov.addLivre(fondation);
            asimov.addLivre(robots);

            // --- Auteur 3 ---
            Auteur tolkien = new Auteur("Tolkien", "J.R.R.", "jrr.tolkien@example.com");

            Livre lotr = new Livre("Le Seigneur des Anneaux", 1954, "9782070612888");
            lotr.setResume("La quête pour détruire l'anneau unique.");
            lotr.addCategorie(catFantasy);

            Livre hobbit = new Livre("Le Hobbit", 1937, "9782075134156");
            hobbit.setResume("Les aventures de Bilbon Sacquet.");
            hobbit.addCategorie(catFantasy);

            tolkien.addLivre(lotr);
            tolkien.addLivre(hobbit);

            // --- Auteur 4 avec plusieurs livres ---
            Auteur christie = new Auteur("Christie", "Agatha", "agatha.christie@example.com");

            for (int i = 1; i <= 20; i++) {
                Livre mystere = new Livre("Mystère " + i, 1920 + i, "978020000000" + i);
                mystere.setResume("Une enquête menée par un célèbre détective.");
                mystere.addCategorie(catPolicier);
                christie.addLivre(mystere);
            }

            em.persist(hugo);
            em.persist(asimov);
            em.persist(tolkien);
            em.persist(christie);

            em.getTransaction().commit();

            System.out.println("✔ Données insérées avec succès !");

        } catch (Exception ex) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            ex.printStackTrace();

        } finally {
            em.close();
        }
    }

    public List<Auteur> findAllAuteurs() {

        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            return em.createQuery("SELECT a FROM Auteur a", Auteur.class).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Categorie> findAllCategories() {

        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            return em.createQuery("SELECT c FROM Categorie c", Categorie.class).getResultList();
        } finally {
            em.close();
        }
    }
}

