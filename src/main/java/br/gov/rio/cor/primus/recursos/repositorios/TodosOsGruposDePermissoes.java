package br.gov.rio.cor.primus.recursos.repositorios;

import br.gov.rio.cor.primus.dominio.controledeacesso.EnumTipoGrupoPermissao;
import br.gov.rio.cor.primus.dominio.controledeacesso.GrupoDePermissoes;

import javax.annotation.Resource;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.UserTransaction;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("todosOsGruposDePermissoes")
@RequestScoped
public class TodosOsGruposDePermissoes {

    @PersistenceContext
    EntityManager entityManager;
    
    @Resource
    UserTransaction transaction;
    
    @SuppressWarnings("unchecked")
	public List<GrupoDePermissoes> obterTodos() {
    	try {
    		return (ArrayList<GrupoDePermissoes>) entityManager.createQuery("select g from GrupoDePermissoes g order by g.nome").getResultList();
    	} catch (Exception e) {
    		System.out.println(e.getMessage());
    		return new ArrayList<GrupoDePermissoes>();
    	}
    }
    
    @SuppressWarnings("unchecked")
	public List<GrupoDePermissoes> obterTodosPorTipo(EnumTipoGrupoPermissao tipo) {
    	try {
    		return (ArrayList<GrupoDePermissoes>) entityManager.createQuery("select g from GrupoDePermissoes g where g.tipoGrupoPermissao = :tipo order by g.nome").setParameter("tipo", tipo).getResultList();
    	} catch (Exception e) {
    		System.out.println(e.getMessage());
    		return new ArrayList<GrupoDePermissoes>();
    	}
    }


    public GrupoDePermissoes obterPorId(Long id) {
        return (GrupoDePermissoes) entityManager.createQuery("select g from GrupoDePermissoes g where g.id = :id ")
                .setParameter("id", id).getSingleResult();
    }

    public boolean colocar(GrupoDePermissoes grupoDePermissoes) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (grupoDePermissoes.getId() != null) {
            	grupoDePermissoes = entityManager.merge(grupoDePermissoes);
            }//if
            entityManager.persist(grupoDePermissoes);
            entityManager.flush();
            transaction.commit();
        } catch (Exception e) {
            try {
                transaction.rollback();
                return false;
            } catch (Exception ex) {
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, ex.getMessage());
            }//try
        }//try
        return true;
    }

    public void remover(GrupoDePermissoes grupoDePermissoes) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (grupoDePermissoes.getId() != null) {
            	grupoDePermissoes = entityManager.merge(grupoDePermissoes);
            }//if
            entityManager.remove(grupoDePermissoes);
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
