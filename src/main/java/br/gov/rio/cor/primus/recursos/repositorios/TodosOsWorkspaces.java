package br.gov.rio.cor.primus.recursos.repositorios;


import br.gov.rio.cor.primus.dominio.Workspace;
import br.gov.rio.cor.primus.dominio.vo.WorkspaceVO;

import javax.annotation.Resource;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.UserTransaction;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("todosOsWorkspaces")
@RequestScoped
public class TodosOsWorkspaces {

    @PersistenceContext
    EntityManager entityManager;
    
    @Resource
    UserTransaction transaction;

    public List<Workspace> obterTodos() {
        return (List<Workspace>) entityManager.createQuery("select w from Workspace w order by ativo desc, id desc").getResultList();
    }

    public List<WorkspaceVO> obterTodosOsWorkspacesVO () {
        return (List<WorkspaceVO>) entityManager.createQuery("select new br.gov.rio.cor.primus.dominio.vo.WorkspaceVO(w.id, w.titulo) from Workspace w where 1 = 1 order by id").getResultList();
    }
    
    public List<Workspace> obterTodosAtivos() {
        return (List<Workspace>) entityManager.createQuery("select distinct w from Workspace w left join fetch w.regioes left join fetch w.labels left join fetch w.tiposDeAtividade where w.ativo = true").getResultList();
    }


    public Workspace obterPorId(Long id) {
    	try{
            return (Workspace) entityManager.createQuery("select w from Workspace w left join fetch w.regioes left join fetch w.labels left join fetch w.tiposDeAtividade left join fetch w.arquivos a where w.id = :id")
            .setParameter("id", id).getResultList().get(0);
    	} catch (Exception e) {
    		return null;
    	}
    }
    
    public Workspace obterPorIdComAtividades(Long id) {
    	try{
            return (Workspace) entityManager.createQuery("select w from Workspace w left join fetch w.regioes left join fetch w.labels left join fetch w.tiposDeAtividade left join fetch w.atividades where w.id = :id")
            .setParameter("id", id).getResultList().get(0);
    	} catch (Exception e) {
    		return null;
    	}
    }

    public Workspace obterLabels(Workspace workspace) {
        return (Workspace) entityManager.createQuery("select w from Workspace w left join fetch w.labels where w = :workspace").setParameter("workspace", workspace).getSingleResult();
    }
    
    public Workspace obterRegioes(Workspace workspace) {
        return (Workspace) entityManager.createQuery("select w from Workspace w left join fetch w.regioes where w = :workspace").setParameter("workspace", workspace).getSingleResult();
    }
    
    public Workspace obterTiposDeAtividades(Workspace workspace) {
        return (Workspace) entityManager.createQuery("select w from Workspace w left join fetch w.tiposDeAtividade where w = :workspace").setParameter("workspace", workspace).getSingleResult();
    }
    
    public boolean colocar(Workspace workspace) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (workspace.getId() != null) {
                workspace = entityManager.merge(workspace);
            }//if
            entityManager.persist(workspace);
            entityManager.flush();
            transaction.commit();
        } catch (Exception e) {
            try {
            	System.out.println(e.getMessage());
                transaction.rollback();
            } catch (Exception ex) {
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, ex.getMessage());
            }//try
            return false;
        }//try
        return true;
    }

    public boolean remover(Workspace workspace) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (workspace.getId() != null) {
                workspace = entityManager.merge(workspace);
            }//if
            entityManager.remove(workspace);
            entityManager.flush();
            transaction.commit();
        } catch (Exception e) {
            try {
                transaction.rollback();
            } catch (Exception ex) {
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, ex.getMessage());
            }//try
            return false;
        }//try
        return true;
    }
}
