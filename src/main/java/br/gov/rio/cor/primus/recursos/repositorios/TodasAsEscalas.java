package br.gov.rio.cor.primus.recursos.repositorios;

import br.gov.rio.cor.primus.dominio.Escala;
import br.gov.rio.cor.primus.dominio.Orgao;
import br.gov.rio.cor.primus.dominio.Regiao;
import br.gov.rio.cor.primus.dominio.Workspace;

import javax.annotation.Resource;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.UserTransaction;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("todasAsEscalas")
@RequestScoped
public class TodasAsEscalas {

    @PersistenceContext
    EntityManager entityManager;
    
    @Resource
    UserTransaction transaction;

    @SuppressWarnings("unchecked")
	public List<Escala> obterTodas() {
        return (List<Escala>) entityManager.createQuery("select e from Escala e ").getResultList();
    }

    public Escala obterPorId(Long id) {
        return (Escala) entityManager.createQuery("select e from Escala e left join fetch e.clusters where e.id = :id ")
                .setParameter("id", id).getSingleResult();
    }
    
    public List<Escala> obterPorData(Date data) {
    	try {
            return (List<Escala>) entityManager.createQuery("select e from Escala e where e.data = :data ").setParameter("data",data).getResultList();
    	} catch (Exception e) {
            return null;
    	}
    }

    public List<Escala> obterPorOrgao(Orgao orgao){
        try {
            return (List<Escala>) entityManager.createQuery("select e from Escala e where e.contato.orgao = :orgao ").setParameter("orgao",orgao).getResultList();
        } catch (Exception e) {
            return null;
        }
    }
    
    @SuppressWarnings("unchecked")
	public List<Escala> obterEscalaPadrao(Workspace workspace){
        try {
            return (List<Escala>) entityManager.createQuery("select e from Escala e left join e.clusters c where e.data is null and c.workspace = :workspace").setParameter("workspace", workspace).getResultList();
        } catch (Exception e) {
            return null;
        }
    }

    public List<Escala> obterPorDataClusterOrgao(Date data, Regiao cluster, Orgao orgao) {
    	try {
            return (List<Escala>) entityManager.createQuery("select e from Escala e where e.data = :data and e.contato.orgao = :orgao and :cluster member of e.clusters").setParameter("data",data).setParameter("orgao",orgao).setParameter("cluster",cluster).getResultList();
    	} catch (Exception e) {
            return null;
    	}
    }

    public List<Escala> obterPorDataCluster(Date data, Regiao cluster) {
    	try {
            return (List<Escala>) entityManager.createQuery("select e from Escala e where e.data = :data and :cluster member of e.clusters").setParameter("data",data).setParameter("cluster",cluster).getResultList();
    	} catch (Exception e) {
            return null;
    	}
    }

    public List<Escala> obterPorClusterOrgao(Regiao cluster, Orgao orgao){
        try {
            return (List<Escala>) entityManager.createQuery("select e from Escala e where e.contato.orgao = :orgao and :cluster member of e.clusters").setParameter("orgao",orgao).setParameter("cluster",cluster).getResultList();
        } catch (Exception e) {
            return null;
        }
    }

    public boolean colocar(Escala escala) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (escala.getId() != null) {
                escala = entityManager.merge(escala);
            }//if
            entityManager.persist(escala);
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

    public void remover(Escala escala) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (escala.getId() != null) {
                escala = entityManager.merge(escala);
            }//if
            entityManager.remove(escala);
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
