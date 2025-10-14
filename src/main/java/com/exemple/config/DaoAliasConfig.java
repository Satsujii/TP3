package com.exemple.config;

import com.exemple.dao.DaoApi;
import com.exemple.dao.DaoFile;
import com.exemple.dao.DaoImpl;
import com.exemple.dao.DaoImpl2;
import com.exemple.dao.IDao;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// @Configuration  // Désactivé pour utiliser PropertyDrivenConfig (Variante C)
public class DaoAliasConfig {
    // VARIANTE B — Alias via @Bean
    // Pour activer cette variante, décommenter @Configuration ci-dessus
    // et commenter @Configuration dans PropertyDrivenConfig
    
    // Alias "dao" qui renvoie DaoApi comme implémentation
    // Pour changer l'implémentation, modifier seulement le paramètre ci-dessous:
    
    @Bean(name = "dao")
    public IDao daoAlias(DaoApi target) {
        return target; // alias "dao" -> "daoApi" (220.0)
    }
    
    // Exemples d'autres configurations possibles:
    // public IDao daoAlias(DaoFile target) { return target; }     // -> 180.0
    // public IDao daoAlias(DaoImpl target) { return target; }     // -> 100.0 (bean: daoImpl)
    // public IDao daoAlias(DaoImpl2 target) { return target; }    // -> 150.0
}
