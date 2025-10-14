package com.exemple;

import com.exemple.metier.IMetier;
import org.junit.After;
import org.junit.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import com.exemple.presentation.Presentation2;

import static org.junit.Assert.assertEquals;

/**
 * Tests de non-régression validant le principe OCP (Open/Closed Principle).
 * MetierImpl n'est jamais modifié, seule la configuration change.
 */
public class OcpSelectionTest {

    private AnnotationConfigApplicationContext ctx;

    @After
    public void tearDown() {
        if (ctx != null) {
            ctx.close();
        }
        // Nettoyer les propriétés système après chaque test
        System.clearProperty("dao.target");
    }

    /**
     * Test Variante C : Sélection via propriété externe (dao.target=dao2)
     * Avec la configuration actuelle dans app.properties (dao.target=dao2)
     */
    @Test
    public void propertyDriven_dao2_returns300() {
        // app.properties contient dao.target=dao2 par défaut
        ctx = new AnnotationConfigApplicationContext();
        ctx.register(Presentation2.class);
        ctx.refresh();
        
        IMetier metier = ctx.getBean(IMetier.class);
        assertEquals("DaoImpl2 (150.0) * 2 devrait donner 300.0", 
                     300.0, metier.calcul(), 1e-6);
    }

    /**
     * Test Variante C : Override via System property (dao.target=daoApi)
     * La propriété système override le fichier app.properties
     */
    @Test
    public void propertyDriven_daoApi_returns440() {
        // Override la propriété via System property
        System.setProperty("dao.target", "daoApi");
        
        ctx = new AnnotationConfigApplicationContext();
        ctx.register(Presentation2.class);
        ctx.refresh();
        
        IMetier metier = ctx.getBean(IMetier.class);
        assertEquals("DaoApi (220.0) * 2 devrait donner 440.0", 
                     440.0, metier.calcul(), 1e-6);
    }

    /**
     * Test Variante C : Override via System property (dao.target=daoFile)
     */
    @Test
    public void propertyDriven_daoFile_returns360() {
        System.setProperty("dao.target", "daoFile");
        
        ctx = new AnnotationConfigApplicationContext();
        ctx.register(Presentation2.class);
        ctx.refresh();
        
        IMetier metier = ctx.getBean(IMetier.class);
        assertEquals("DaoFile (180.0) * 2 devrait donner 360.0", 
                     360.0, metier.calcul(), 1e-6);
    }

    /**
     * Test Variante C : Override via System property (dao.target=daoImpl)
     */
    @Test
    public void propertyDriven_daoImpl_returns200() {
        System.setProperty("dao.target", "daoImpl");
        
        ctx = new AnnotationConfigApplicationContext();
        ctx.register(Presentation2.class);
        ctx.refresh();
        
        IMetier metier = ctx.getBean(IMetier.class);
        assertEquals("DaoImpl (100.0) * 2 devrait donner 200.0", 
                     200.0, metier.calcul(), 1e-6);
    }

    /**
     * Test de validation : une valeur invalide doit lever une exception
     */
    @Test(expected = IllegalArgumentException.class)
    public void propertyDriven_invalidTarget_throwsException() {
        System.setProperty("dao.target", "invalidDao");
        
        ctx = new AnnotationConfigApplicationContext();
        ctx.register(Presentation2.class);
        ctx.refresh();
        
        // Ne devrait jamais arriver ici
        ctx.getBean(IMetier.class);
    }
}
