package com.clinicmanager.controller;

import com.clinicmanager.util.DataInitializer;
import com.clinicmanager.util.JPAUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppServletContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println(">>> Initialisation de ClinicManager App <<<");
        try {
            DataInitializer.initializeData();
        } catch (Exception e) {
            System.err.println("Erreur lors de l'initialisation des données: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        JPAUtil.closeFactory();
        System.out.println(">>> Fermeture de ClinicManager App <<<");
    }
}
