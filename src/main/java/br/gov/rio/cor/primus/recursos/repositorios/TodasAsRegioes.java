package br.gov.rio.cor.primus.recursos.repositorios;

import br.gov.rio.cor.primus.dominio.Regiao;
import br.gov.rio.cor.primus.dominio.Workspace;

import javax.annotation.Resource;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.UserTransaction;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("todasAsRegioes")
@RequestScoped
public class TodasAsRegioes {

    @PersistenceContext
    EntityManager entityManager;
    
    @Resource
    UserTransaction transaction;

    public List<Regiao> obterTodas() {
        return (List<Regiao>) entityManager.createQuery("select r from Regiao r").getResultList();
    }

    public List<Regiao> obterTodasDoWorkspace(Workspace workspace) {
        return (List<Regiao>) entityManager.createQuery("select r from Regiao r where r.workspace = :workspace")
                .setParameter("workspace", workspace).getResultList();
    }

    public Regiao obterPorId(Long id) {
    	try{
    		return (Regiao) entityManager.createQuery("select r from Regiao r  left join fetch r.instalacoes where r.id = :id ")
                .setParameter("id", id).getSingleResult();
    	} catch (Exception e){
    		return null;
    	}

    }

    public void colocar(Regiao regiao) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (regiao.getId() != null) {
                regiao = entityManager.merge(regiao);
            }//if
            entityManager.persist(regiao);
            entityManager.flush();
            transaction.commit();
        } catch (Exception e) {
            try {
                transaction.rollback();
            } catch (Exception ex) {
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, ex.getMessage());
            }//try
        }//try
    }

    public void remover(Regiao regiao) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (regiao.getId() != null) {
                regiao = entityManager.merge(regiao);
            }//if
            entityManager.remove(regiao);
            entityManager.flush();
            transaction.commit();
        } catch (Exception e) {
            try {
                transaction.rollback();
            } catch (Exception ex) {
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, ex.getMessage());
            }//try
        }//try
    }
}
