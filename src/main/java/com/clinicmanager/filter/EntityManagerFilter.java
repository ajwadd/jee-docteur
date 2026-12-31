package com.clinicmanager.filter;

import com.clinicmanager.util.JPAUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;

import java.io.IOException;

/**
 * Filtre appliquant le pattern "Open Session in View" (Open/Close).
 * 
 * À chaque requête HTTP :
 *   1. Ouvre un EntityManager (via JPAUtil.openEntityManager())
 *   2. Passe la main à la chaîne de filtres/servlets
 *   3. Ferme l'EntityManager (via JPAUtil.closeEntityManager())
 * 
 * Cela garantit un seul EntityManager par requête HTTP et évite
 * les problèmes de LazyInitializationException.
 */
@WebFilter(urlPatterns = "/*")
public class EntityManagerFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Rien à initialiser
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        try {
            // 1. Ouvrir l'EntityManager pour cette requête
            JPAUtil.openEntityManager();

            // 2. Continuer le traitement de la requête
            chain.doFilter(request, response);

        } finally {
            // 3. Fermer l'EntityManager à la fin de la requête (toujours exécuté)
            JPAUtil.closeEntityManager();
        }
    }

    @Override
    public void destroy() {
        // Rien à détruire
    }
}
