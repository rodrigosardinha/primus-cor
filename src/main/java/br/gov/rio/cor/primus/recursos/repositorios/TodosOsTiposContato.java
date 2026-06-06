package br.gov.rio.cor.primus.recursos.repositorios;

import br.gov.rio.cor.primus.dominio.TipoContato;

import javax.annotation.Resource;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.UserTransaction;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("todosOsTiposContato")
@RequestScoped
public class TodosOsTiposContato {

    @PersistenceContext
    EntityManager entityManager;
    
    @Resource
    UserTransaction transaction;

    public List<TipoContato> obterTodos() {
        return entityManager.createQuery("select t from TipoContato t").getResultList();
    }

    public TipoContato obterPorId(Long id) {
        return (TipoContato) entityManager.createQuery("select t from TipoContato t where t.id = :id ")
                .setParameter("id", id).getSingleResult();
    }

    public void colocar(TipoContato tipoContato) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (tipoContato.getId() != null) {
                tipoContato = entityManager.merge(tipoContato);
            }//if
            entityManager.persist(tipoContato);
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

    public void remover(TipoContato tipoContato) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (tipoContato.getId() != null) {
                tipoContato = entityManager.merge(tipoContato);
            }//if
            entityManager.remove(tipoContato);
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
