package br.gov.rio.cor.primus.recursos.repositorios;

import br.gov.rio.cor.primus.dominio.Instalacao;
import br.gov.rio.cor.primus.dominio.Local;

import javax.annotation.Resource;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.UserTransaction;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("todosOsLocais")
@RequestScoped
public class TodosOsLocais {

    @PersistenceContext
    EntityManager entityManager;
    
    @Resource
    UserTransaction transaction;

    public List<Local> obterTodos() {
        return (List<Local>) entityManager.createQuery("select l from Local l").getResultList();
    }
    
    public List<Instalacao> obterTodasAsInstalacoes() {
        return (List<Instalacao>) entityManager.createQuery("select i from Instalacao).getResultList()");
    }
    
    public Local obterPorId(Long id) {
        return (Local) entityManager.createQuery("select l from Local l where l.id = :id ")
                .setParameter("id", id).getSingleResult();
    }

    public void colocar(Local local) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (local.getId() != null) {
                local = entityManager.merge(local);
            }//if
            entityManager.persist(local);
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

    public void remover(Local local) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (local.getId() != null) {
                local = entityManager.merge(local);
            }//if
            entityManager.remove(local);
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
