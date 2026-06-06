package br.gov.rio.cor.primus.recursos.repositorios;

import br.gov.rio.cor.primus.dominio.*;

import javax.annotation.Resource;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.transaction.UserTransaction;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("todasAsAtividades")
@RequestScoped
public class TodasAsAtividades {

    @PersistenceContext
    EntityManager entityManager;

    @Resource
    UserTransaction transaction;

    @Inject
    TodosOsWorkspaces todosOsWorkspaces;

    @SuppressWarnings("unchecked")
    public List<Atividade> obterTodas() {
        return (List<Atividade>) entityManager.createQuery("select a from Atividade a order by a.inicio").getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Atividade> obterTodas(Workspace workspace) {
        return (List<Atividade>) entityManager.createQuery("select a from Atividade a where a.workspace = :ws order by a.inicio DESC").setParameter("ws", workspace).getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Atividade> obterTodasDoPeriodo(Workspace workspace, Date inicio, Date fim) {
        return (List<Atividade>) entityManager.createQuery("select a from Atividade a where a.workspace = :workspace and a.inicio >= :inicio and a.inicio <= :fim ORDER BY a.inicio")
                .setParameter("workspace", workspace)
                .setParameter("inicio", inicio)
                .setParameter("fim", fim).getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Atividade> obterTodasDoWorkspaceNoPeriodo(Long workspaceId, Date inicio, Date fim) {

        Workspace workspace = todosOsWorkspaces.obterPorId(workspaceId);

        return (List<Atividade>) entityManager.createQuery("select a from Atividade a where a.workspace = :workspace and a.inicio >= :inicio and a.inicio <= :fim ORDER BY a.inicio")
                .setParameter("workspace", workspace)
                .setParameter("inicio", inicio)
                .setParameter("fim", fim).getResultList();
    }


    @SuppressWarnings("unchecked")
    public List<Atividade> obterTodas(Date inicio, Date fim, Orgao responsavel, Workspace workspace, EnumCriticidade criticidade, EnumStatusAtividade status, Regiao regiao, List<Label> labels, TipoAtividade tipoAtividade) {

    	/* 
         * TODO implementar filtro por inicio, fim e labels
    	 * 
    	 */

        List<Atividade> atividades = new ArrayList<Atividade>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT DISTINCT a FROM Atividade a left join fetch a.comentarios WHERE 1=1 ");

        if (responsavel != null) {
            sql.append(" and a.responsavel = :responsavel");
        }

        if (criticidade != null) {
            sql.append(" and a.criticidade = :criticidade");
        }

        if (status != null) {
            sql.append(" and a.status = :status");
        }

        if (workspace != null && workspace.getId() != null) {
            sql.append(" and a.workspace = :workspace");
        }

        if (regiao != null) {
            sql.append(" and a.regiao = :regiao");
        }

        if (tipoAtividade != null) {
            sql.append(" and a.tipoAtividade = :tipoAtividade");
        }

        if (inicio != null) {
            sql.append(" and a.inicio >= :inicio");
        }

        if (fim != null) {
            sql.append(" and a.inicio <= :fim");
        }

        sql.append(" order by a.inicio ");
    	/* TODO implementar where para labels*/
    	/*
    	if(labels != null && labels.size() >0 ){
    		sql.append(" and a.labels all elements (:labels) ");
    	}
    	 */
        Query query = entityManager.createQuery(sql.toString());

        if (responsavel != null) {
            query.setParameter("responsavel", responsavel);
        }

        if (criticidade != null) {
            query.setParameter("criticidade", criticidade);
        }

        if (status != null) {
            query.setParameter("status", status);
        }

        if (workspace != null && workspace.getId() != null) {
            query.setParameter("workspace", workspace);
        }

        if (regiao != null) {
            query.setParameter("regiao", regiao);
        }

        if (tipoAtividade != null) {
            query.setParameter("tipoAtividade", tipoAtividade);
        }

        if (inicio != null) {
            query.setParameter("inicio", inicio);
        }

        if (fim != null) {
            query.setParameter("fim", fim);
        }
    	
    	
    	/*
    	if(labels != null && labels.size() >0 ){

    		Set<Label> labelSet = new HashSet<Label>(labels);
    		query.setParameter("labels", labelSet);
    	}*/

        atividades.addAll(query.getResultList());

        return atividades;
    }

    @SuppressWarnings("unchecked")
    public List<Atividade> obterTodasMonitoramento(Date inicio, Date fim, Orgao responsavel, Workspace workspace, EnumCriticidade criticidade, EnumStatusAtividade status, List<Regiao> regioes, List<Label> labels, TipoAtividade tipoAtividade) {
    	
    	/* 
    	 * TODO implementar filtro por inicio, fim e labels
    	 * 
    	 */

        List<Atividade> atividades = new ArrayList<Atividade>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT distinct a FROM Atividade a left join fetch a.arquivos left join fetch a.comentarios left join fetch a.links l WHERE 1=1 ");

        if (responsavel != null) {
            sql.append(" and a.responsavel = :responsavel");
        }

        if (criticidade != null) {
            sql.append(" and a.criticidade = :criticidade");
        }

        if (status != null) {
            sql.append(" and a.status = :status");
        }

        if (workspace != null && workspace.getId() != null) {
            sql.append(" and a.workspace = :workspace");
        }

        if (regioes != null && regioes.size() > 0) {
            sql.append(" and a.regiao.id in :ids");
        }

        if (tipoAtividade != null) {
            sql.append(" and a.tipoAtividade = :tipoAtividade");
        }

        if (inicio != null) {
            sql.append(" and a.inicio >= :inicio");
        }

        if (fim != null) {
            sql.append(" and a.inicio <= :fim");
        }

        sql.append(" order by a.inicio ");
    	/* TODO implementar where para labels*/
    	/*
    	if(labels != null && labels.size() >0 ){
    		sql.append(" and a.labels all elements (:labels) ");
    	}
    	 */
        Query query = entityManager.createQuery(sql.toString());

        if (responsavel != null) {
            query.setParameter("responsavel", responsavel);
        }

        if (criticidade != null) {
            query.setParameter("criticidade", criticidade);
        }

        if (status != null) {
            query.setParameter("status", status);
        }

        if (workspace != null && workspace.getId() != null) {
            query.setParameter("workspace", workspace);
        }

        if (regioes != null && regioes.size() > 0) {
            List<Long> ids = new ArrayList<Long>();
            for (Regiao r : regioes) {
                ids.add(r.getId());
            }
            query.setParameter("ids", ids);
        }

        if (tipoAtividade != null) {
            query.setParameter("tipoAtividade", tipoAtividade);
        }

        if (inicio != null) {
            query.setParameter("inicio", inicio);
        }

        if (fim != null) {
            query.setParameter("fim", fim);
        }

        atividades.addAll(query.getResultList());

        return atividades;
    }

    @SuppressWarnings("unchecked")
    public List<Atividade> obterTodasParaConsulta(Date inicio, Date fim, Orgao responsavel, Workspace workspace, EnumStatusAtividade status, List<Regiao> regioes) {

        List<Atividade> atividades = new ArrayList<Atividade>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT distinct a FROM Atividade a WHERE 1=1 ");

        if (responsavel != null) {
            sql.append(" and a.responsavel = :responsavel");
        }

        if (workspace != null && workspace.getId() != null) {
            sql.append(" and a.workspace = :workspace");
        }

        if (status != null) {
            sql.append(" and a.status = :status");
        }

        if (regioes != null && regioes.size() > 0) {
            sql.append(" and a.regiao.id in :ids");
        }

        if (inicio != null) {
            sql.append(" and a.inicio >= :inicio");
        }

        if (fim != null) {
            sql.append(" and a.inicio <= :fim");
        }

        sql.append(" order by a.inicio ");

        Query query = entityManager.createQuery(sql.toString());

        if (responsavel != null) {
            query.setParameter("responsavel", responsavel);
        }

        if (workspace != null && workspace.getId() != null) {
            query.setParameter("workspace", workspace);
        }

        if (status != null) {
            query.setParameter("status", status);
        }

        if (regioes != null && regioes.size() > 0) {
            List<Long> ids = new ArrayList<Long>();
            for (Regiao r : regioes) {
                ids.add(r.getId());
            }
            query.setParameter("ids", ids);
        }

        if (inicio != null) {
            query.setParameter("inicio", inicio);
        }

        if (fim != null) {
            query.setParameter("fim", fim);
        }

        atividades.addAll(query.getResultList());


        return atividades;
    }


    public List<Atividade> obterTodasPorRegiao(Regiao regiao, Workspace workspace) {
        return (List<Atividade>) entityManager.createQuery("select a from Atividade a where a.workspace = :workspace and a.regiao = :regiao").setParameter("regiao", regiao).setParameter("workspace", workspace).getResultList();
    }

    public List<Atividade> obterTodasDoTipo(TipoAtividade tipoAtividade, Workspace workspace) {
        return (List<Atividade>) entityManager.createQuery("select a from Atividade a where a.workspace = :workspace and a.tipoAtividade = :tipoAtividade").setParameter("tipoAtividade", tipoAtividade).setParameter("workspace", workspace).getResultList();
    }

    public List<Atividade> obterTodasComLabel(Label label, Workspace workspace) {
        return (List<Atividade>) entityManager.createQuery("select a from Atividade a where a.workspace = :workspace and :label MEMBER OF a.labels").setParameter("label", label).setParameter("workspace", workspace).getResultList();
    }

    public Atividade obterPorId(Long id) {
        return (Atividade) entityManager.createQuery("select a from Atividade a left join fetch a.envolvidos left join fetch a.labels left join fetch a.arquivos left join fetch a.links left join fetch a.comentarios where a.id = :id ")
                .setParameter("id", id).getSingleResult();
    }

    public boolean colocar(Atividade atividade) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (atividade.getId() != null) {
                atividade = entityManager.merge(atividade);
            }//if
            entityManager.persist(atividade);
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

    public void removerPorHql(Atividade atividade) {
        try {
            transaction.begin();

            entityManager.joinTransaction();

            atividade.setLabels(new HashSet<Label>());
            atividade.setArquivos(new HashSet<Arquivo>());
            atividade.setLinks(new HashSet<Arquivo>());
            atividade.setComentarios(new HashSet<Comentario>());
            if (atividade.getId() != null) {
                atividade = entityManager.merge(atividade);
            }
            entityManager.persist(atividade);
            entityManager.flush();

            //entityManager.createQuery("delete from Arquivo a where a.atividade.id = :id").setParameter("id", atividade.getId()).executeUpdate();
            entityManager.createQuery("delete from Atividade where id = :id").setParameter("id", atividade.getId()).executeUpdate();
            entityManager.flush();
            transaction.commit();

        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public void remover(Atividade atividade) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (atividade.getId() != null) {
                atividade = entityManager.merge(atividade);
            }//if
            entityManager.remove(atividade);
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

    public List<Atividade> buscarPorPalavraChave(Date inicio, Date fim, String palavraChave, Workspace workspace) {
        String[] palavras = palavraChave.split(",");
        StringBuilder sql = new StringBuilder();
        sql.append("select distinct a from Atividade a left join fetch a.comentarios c where a.workspace = :workspace and a.inicio between :inicio and :fim ");
        if (palavras.length > 0) {
            sql.append(" and ( ");
            for (int x = 0; x < palavras.length; x++) {
                if (x > 0) {
                    sql.append(" or ");
                }
                sql.append("( a.descricao like '%" + palavras[x].trim() + "%'");
                sql.append(" or c.texto like '%" + palavras[x].trim() + "%') ");
            }
            sql.append(" )");
        }
        Query q = entityManager.createQuery(sql.toString());

        return (List<Atividade>) q.setParameter("inicio", inicio).setParameter("fim", fim).setParameter("workspace", workspace).getResultList();

    }

    public Atividade obterPorWorkspaceChaveEstrangeira(Workspace workspace, String fk) {
        try {
            return (Atividade) entityManager.createQuery("select a from Atividade a left join fetch a.envolvidos where a.workspace = :workspace and a.chaveEstrangeira = :fk ")
                    .setParameter("workspace", workspace).setParameter("fk", fk).getSingleResult();
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

}
