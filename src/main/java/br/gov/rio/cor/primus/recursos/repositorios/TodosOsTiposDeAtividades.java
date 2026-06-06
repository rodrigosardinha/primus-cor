package br.gov.rio.cor.primus.recursos.repositorios;

import br.gov.rio.cor.primus.dominio.TipoAtividade;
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

@Named("todosOsTiposDeAtividades")
@RequestScoped
public class TodosOsTiposDeAtividades {

    @PersistenceContext
    EntityManager entityManager;
    
    @Resource
    UserTransaction transaction;

    public List<TipoAtividade> obterTodos() {
        return entityManager.createQuery("select t from TipoAtividade t").getResultList();
    }

    public List<TipoAtividade> obterTodosDoWorkspace(Workspace workspace) {
        return entityManager.createQuery("select t from TipoAtividade t where t.workspace = :workspace")
                .setParameter("workspace", workspace).getResultList();
    }

    public TipoAtividade obterPorId(Long id) {
    	try{
    		return (TipoAtividade) entityManager.createQuery("select t from TipoAtividade t where t.id = :id ")
                .setParameter("id", id).getSingleResult();
    	} catch (Exception e) {
    		return null;
    	}
    }

    public void colocar(TipoAtividade tipoAtividade) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (tipoAtividade.getId() != null) {
                tipoAtividade = entityManager.merge(tipoAtividade);
            }//if
            entityManager.persist(tipoAtividade);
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

    public void remover(TipoAtividade tipoAtividade) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (tipoAtividade.getId() != null) {
                tipoAtividade = entityManager.merge(tipoAtividade);
            }//if
            entityManager.remove(tipoAtividade);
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
