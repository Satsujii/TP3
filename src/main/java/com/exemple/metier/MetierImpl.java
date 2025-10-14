package com.exemple.metier;

import com.exemple.metier.IMetier;
import com.exemple.dao.IDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component("metier")
public class MetierImpl implements IMetier {

    @Autowired
    @Qualifier("dao")  // Utilise le bean "dao" (DaoAliasConfig ou PropertyDrivenConfig)
    private IDao dao;

    @PostConstruct
    private void init() {
        System.out.println("[TRACE] DAO injecté = " + dao.getClass().getSimpleName());
    }

    @Override
    public double calcul() {
        return dao.getValue() * 2;
    }

    public void setDao(IDao dao) {
        this.dao = dao;
    }
}