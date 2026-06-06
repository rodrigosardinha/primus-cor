package br.gov.rio.cor.primus.recursos.repositorios;


import br.gov.rio.cor.primus.dominio.*;

import javax.annotation.Resource;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.transaction.UserTransaction;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named
@RequestScoped
public class TodasAsNotificacoes implements Serializable {

    private static final long serialVersionUID = 977399709517974382L;

    @PersistenceContext
    EntityManager entityManager;

    @Resource
    UserTransaction transaction;

    @SuppressWarnings("unchecked")
    public List<Notificacao> obterTodas() {
        return (List<Notificacao>) entityManager.createQuery("select n from Notificacao n order by n.descricao").getResultList();
    }



    @SuppressWarnings("unchecked")
    public List<Notificacao> obterNotificacoesAtivas() {
        EnumTempoNotificacao iniciada = EnumTempoNotificacao.INICIADA;
        EnumTempoNotificacao concluida = EnumTempoNotificacao.CONCLUIDA;
        return (List<Notificacao>) entityManager.createQuery("select n from Notificacao n where n.ativa = true and n.tempoNotificacao != :iniciada and n.tempoNotificacao != :concluida order by n.descricao")
                .setParameter("iniciada", iniciada)
                .setParameter("concluida", concluida)
                .getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Notificacao> obterNotificacoesInicioConclusaoAtivas() {
        EnumTempoNotificacao iniciada = EnumTempoNotificacao.INICIADA;
        EnumTempoNotificacao concluida = EnumTempoNotificacao.CONCLUIDA;
        return (List<Notificacao>) entityManager.createQuery("select n from Notificacao n where n.ativa = true and n.tempoNotificacao = :iniciada or n.tempoNotificacao = :concluida order by n.descricao")
                .setParameter("iniciada", iniciada)
                .setParameter("concluida", concluida)
                .getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Notificacao> obterNotificacoesWorkspace(Workspace workspace) {
        return (List<Notificacao>) entityManager.createQuery("select n from Notificacao n where n.workspace = :workspace order by n.descricao")
                .setParameter("workspace", workspace)
                .getResultList();
    }

    @SuppressWarnings("unchecked")
    public Notificacao obterPorId(Long id) {
        return (Notificacao) entityManager.createQuery("select n from Notificacao n where n.id = :id").setParameter("id", id).getSingleResult();
    }

    @SuppressWarnings("unchecked")
    public Notificacao obterPordescricao(String descricao) {
        return (Notificacao) entityManager.createQuery("select n from Notificacao n where n.descricao = :descricao").setParameter("descricao", descricao)
                .getSingleResult();
    }

    @SuppressWarnings("unchecked")
    public List<GrupoTelegram> obterGruposTelegram() {
        return (List<GrupoTelegram>) entityManager.createQuery("select g from GrupoTelegram g order by g.nome").getResultList();
    }

    /*NOTIFICACAO POR TEMPO*/
    @SuppressWarnings("unchecked")
    public List<Atividade> obterAtividades(Workspace workspace, TipoAtividade tipo, EnumCriticidade criticidade, List<Label> labels, Date inicio, Date fim) {

        StringBuilder sql = new StringBuilder();
        sql.append("select distinct a from Atividade a where a.workspace = :workspace and a.inicio between :inicio and :fim");

        if (tipo != null) {
            sql.append(" and a.tipoAtividade = :tipo ");
        }

        if (criticidade != null) {
            sql.append(" and a.criticidade = :criticidade ");
        }

        Query query = entityManager.createQuery(sql.toString());

        query.setParameter("workspace", workspace);
        query.setParameter("inicio", inicio);
        query.setParameter("fim", fim);

        if (tipo != null) {
            query.setParameter("tipo", tipo);
        }

        if (criticidade != null) {
            query.setParameter("criticidade", criticidade);
        }

        List<Atividade> atividades = new ArrayList<Atividade>((List<Atividade>) query.getResultList());
        List<Atividade> atividadesFiltradas = new ArrayList<Atividade>();

        if (labels.size() > 0) {
            for (Atividade a : atividades) {
                for (Label l : a.getLabelsList()) {
                    if (labels.contains(l)) {
                        atividadesFiltradas.add(a);
                    }
                }
            }
        } else {
            atividadesFiltradas.addAll(atividades);
        }

        return atividadesFiltradas;

    }

    @SuppressWarnings("unchecked")
    public List<Demanda> obterDemandas(Workspace workspace, EnumTipoDemanda tipo, EnumCriticidade criticidade, List<Label> labels, Date inicio, Date fim) {

        StringBuilder sql = new StringBuilder();
        sql.append("select distinct d from Demanda d where d.workspace = :workspace and d.inicio between :inicio and :fim");

        if (tipo != null) {
            sql.append(" and d.tipo = :tipo ");
        }

        if (criticidade != null) {
            sql.append(" and d.criticidade = :criticidade ");
        }

        Query query = entityManager.createQuery(sql.toString());

        query.setParameter("workspace", workspace);
        query.setParameter("inicio", inicio);
        query.setParameter("fim", fim);

        if (tipo != null) {
            query.setParameter("tipo", tipo);
        }

        if (criticidade != null) {
            query.setParameter("criticidade", criticidade);
        }

        List<Demanda> demandas = new ArrayList<Demanda>((List<Demanda>) query.getResultList());
        List<Demanda> demandasFiltradas = new ArrayList<Demanda>();

        if (labels.size() > 0) {
            for (Demanda d : demandas) {
                for (Label l : d.getLabelsList()) {
                    if (labels.contains(l)) {
                        demandasFiltradas.add(d);
                    }
                }
            }
        } else {
            demandasFiltradas.addAll(demandas);
        }

        return demandasFiltradas;

    }

    public boolean colocar(Notificacao notificacao) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (notificacao.getId() != null) {
                notificacao = entityManager.merge(notificacao);
            }//if
            entityManager.persist(notificacao);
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

    public void remover(Notificacao notificacao) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (notificacao.getId() != null) {
                notificacao = entityManager.merge(notificacao);
            }//if
            entityManager.remove(notificacao);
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
