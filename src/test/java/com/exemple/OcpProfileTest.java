package com.exemple;

import com.exemple.dao.DaoApi;
import com.exemple.dao.DaoFile;
import com.exemple.dao.DaoImpl;
import com.exemple.dao.DaoImpl2;
import com.exemple.dao.IDao;
import com.exemple.metier.IMetier;
import org.junit.After;
import org.junit.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import static org.junit.Assert.assertEquals;

/**
 * Tests de non-régression avec profils Spring.
 * Démontre comment les profils peuvent être utilisés pour sélectionner l'implémentation.
 * Note: Les DAOs actuels n'ont plus de @Profile, donc ce test utilise une configuration dédiée.
 */
public class OcpProfileTest {

    private AnnotationConfigApplicationContext ctx;

    @After
    public void tearDown() {
        if (ctx != null) {
            ctx.close();
        }
    }

    /**
     * Configuration de test avec profils
     */
    @Configuration
    @ComponentScan(basePackages = {"com.exemple.metier"})
    static class ProfileTestConfig {
        
        @Bean(name = "dao")
        @Profile("dev")
        public IDao devDao() {
            return new DaoImpl2(); // 150.0
        }
        
        @Bean(name = "dao")
        @Profile("prod")
        public IDao prodDao() {
            return new DaoImpl(); // 100.0
        }
        
        @Bean(name = "dao")
        @Profile("file")
        public IDao fileDao() {
            return new DaoFile(); // 180.0
        }
        
        @Bean(name = "dao")
        @Profile("api")
        public IDao apiDao() {
            return new DaoApi(); // 220.0
        }
    }

    @Test
    public void devProfile_choisitDao2_300() {
        ctx = new AnnotationConfigApplicationContext();
        ctx.getEnvironment().setActiveProfiles("dev");     // DaoImpl2 (150)
        ctx.register(ProfileTestConfig.class);
        ctx.refresh();
        
        IMetier metier = ctx.getBean(IMetier.class);
        assertEquals("Profile 'dev' devrait utiliser DaoImpl2: 150.0 * 2 = 300.0", 
                     300.0, metier.calcul(), 1e-6);
    }

    @Test
    public void prodProfile_choisitDao_200() {
        ctx = new AnnotationConfigApplicationContext();
        ctx.getEnvironment().setActiveProfiles("prod");    // DaoImpl (100)
        ctx.register(ProfileTestConfig.class);
        ctx.refresh();
        
        IMetier metier = ctx.getBean(IMetier.class);
        assertEquals("Profile 'prod' devrait utiliser DaoImpl: 100.0 * 2 = 200.0", 
                     200.0, metier.calcul(), 1e-6);
    }

    @Test
    public void fileProfile_choisitDaoFile_360() {
        ctx = new AnnotationConfigApplicationContext();
        ctx.getEnvironment().setActiveProfiles("file");    // DaoFile (180)
        ctx.register(ProfileTestConfig.class);
        ctx.refresh();
        
        IMetier metier = ctx.getBean(IMetier.class);
        assertEquals("Profile 'file' devrait utiliser DaoFile: 180.0 * 2 = 360.0", 
                     360.0, metier.calcul(), 1e-6);
    }

    @Test
    public void apiProfile_choisitDaoApi_440() {
        ctx = new AnnotationConfigApplicationContext();
        ctx.getEnvironment().setActiveProfiles("api");     // DaoApi (220)
        ctx.register(ProfileTestConfig.class);
        ctx.refresh();
        
        IMetier metier = ctx.getBean(IMetier.class);
        assertEquals("Profile 'api' devrait utiliser DaoApi: 220.0 * 2 = 440.0", 
                     440.0, metier.calcul(), 1e-6);
    }
}
