package br.gov.rio.cor.primus.recursos.repositorios;

import br.gov.rio.cor.primus.dominio.EnumTipoProgramacao;
import br.gov.rio.cor.primus.dominio.Programacao;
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

@Named("todasAsProgramacoes")
@RequestScoped
public class TodasAsProgramacoes {

    @PersistenceContext
    EntityManager entityManager;
    
    @Resource
    UserTransaction transaction;

    @SuppressWarnings("unchecked")
	public List<Programacao> obterTodas() {
        return (List<Programacao>) entityManager.createQuery("select p from Programacao p order by p.inicio").getResultList();
    }
    
    @SuppressWarnings("unchecked")
	public List<Programacao> obterTodas(Workspace workspace) {
        return (List<Programacao>) entityManager.createQuery("select p from Programacao p where p.workspace = :ws order by p.inicio DESC").setParameter("ws", workspace).getResultList();
    }
    
    @SuppressWarnings("unchecked")
	public List<Programacao> obterTodasSobDemanda(Workspace workspace) {
        return (List<Programacao>) entityManager.createQuery("select p from Programacao p where p.workspace = :ws and p.tipo = :tipo order by p.inicio DESC")
        			.setParameter("ws", workspace)
        			.setParameter("tipo", EnumTipoProgramacao.SOB_DEMANDA)
        			.getResultList();
    }

    @SuppressWarnings("unchecked")
	public List<Programacao> obterTodasDoPeriodo(Workspace workspace, Date inicio, Date fim) {
        return (List<Programacao>) entityManager.createQuery("select p from Programacao p where p.workspace = :workspace and p.inicio >= :inicio and p.inicio <= :fim ORDER BY p.inicio")
                .setParameter("workspace", workspace)
                .setParameter("inicio", inicio)
                .setParameter("fim", fim).getResultList();
    }
    
    @SuppressWarnings("unchecked")
	public List<Programacao> obterTodasDoPeriodo(Date inicio, Date fim) {
        return (List<Programacao>) entityManager.createQuery("select p from Programacao p where p.tipo = :tipo AND ((:inicio between p.inicio and p.fim) or ( :fim between p.inicio and p.fim)) ORDER BY p.inicio")
        		.setParameter("tipo", EnumTipoProgramacao.RECORRENTE)
                .setParameter("inicio", inicio)
                .setParameter("fim", fim).getResultList();
    }

    public Programacao obterPorId(Long id) {
        return (Programacao) entityManager.createQuery("select distinct p from Programacao p left join fetch p.atividades a left join fetch a.arquivos left join fetch a.comentarios left join fetch a.links l where p.id = :id ")
                .setParameter("id", id).getSingleResult();
    }

    public Programacao colocar(Programacao programacao) throws Exception{
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (programacao.getId() != null) {
                programacao = entityManager.merge(programacao);
            } else {
            	entityManager.persist(programacao);
            }
            entityManager.flush();
            transaction.commit();
        } catch (Exception e) {
            try {
            	System.out.println(e.getMessage());
                transaction.rollback();
                throw new Exception(e.getMessage());
            } catch (Exception ex) {
            	
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, ex.getMessage());
                throw new Exception(ex.getMessage());
            }//try
        }//try
        return programacao;
    }
    
    public void remover(Programacao programacao) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (programacao.getId() != null) {
                programacao = entityManager.merge(programacao);
            }//if
            entityManager.remove(programacao);
            entityManager.flush();
            transaction.commit();
        } catch (Exception e) {
            try {
                transaction.rollback();
            } catch (Exception ex) {
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, ex.getMessage());
            }
        }
    }
}
