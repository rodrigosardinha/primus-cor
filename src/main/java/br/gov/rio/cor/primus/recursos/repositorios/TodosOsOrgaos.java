package br.gov.rio.cor.primus.recursos.repositorios;

import br.gov.rio.cor.primus.dominio.Orgao;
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

@Named("todosOsOrgaos")
@RequestScoped
public class TodosOsOrgaos {

    @PersistenceContext
    EntityManager entityManager;
    
    @Resource
    UserTransaction transaction;
    
    public List<Orgao> obterTodos() {
        return (List<Orgao>) entityManager.createQuery("select o from Orgao o order by o.sigla").getResultList();

    }

    public Orgao obterPorId(Long id) {
        return (Orgao) entityManager.createQuery("select a from Orgao a where a.id = :id ")
                .setParameter("id", id).getSingleResult();
    }

    @SuppressWarnings("unchecked")
    public List<Orgao> obterTodosSimilares(String query) {
        return (List<Orgao>) entityManager.createQuery("select o from Orgao o where o.nome like :query or o.sigla like :query")
                .setParameter("query", '%' + query + '%')
                .getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Orgao> obterPorWorkspace(Workspace workspace){
        return (List<Orgao>) entityManager.createQuery("select o from Orgao o where o.workspace = :workspace")
                .setParameter("workspace", workspace)
                .getResultList();
    }
    
    public boolean colocar(Orgao orgao) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (orgao.getId() != null) {
                orgao = entityManager.merge(orgao);
            }//if
            entityManager.persist(orgao);
            entityManager.flush();
            transaction.commit();
        } catch (Exception e) {
            try {
                transaction.rollback();
            } catch (Exception ex) {
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, ex.getMessage());
            }//try
        }//try
        return true;
    }

    public void remover(Orgao orgao) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (orgao.getId() != null) {
                orgao = entityManager.merge(orgao);
            }//if
            entityManager.remove(orgao);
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
