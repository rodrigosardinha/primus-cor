package br.gov.rio.cor.primus.apresentacao.controle;

import br.gov.rio.cor.primus.dominio.*;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsAtividades;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsDemandas;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsOrgaos;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsWorkspaces;
import br.gov.rio.cor.primus.recursos.seguranca.Autenticador;
import br.gov.rio.cor.primus.recursos.util.Message;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

@Named("consultaControlador")
@SessionScoped
public class ConsultaControlador implements Serializable {

    private static final long serialVersionUID = -8613780575781646106L;

    @Inject
    TodasAsAtividades todasAsAtividades;

    @Inject
    TodasAsDemandas todasAsDemandas;

    @Inject
    TodosOsOrgaos todosOsOrgaos;

    @Inject
    TodosOsWorkspaces todosOsWorkspaces;

    @Inject
    Autenticador autenticador;

    private Date inicio;

    private Date fim;

    private Regiao regiao;

    private List<Regiao> regioes = new ArrayList<Regiao>();

    private List<Label> labels = new ArrayList<Label>();

    private List<Orgao> orgaos = new ArrayList<Orgao>();

    private List<Task> tasks;

    private Orgao responsavel;

    private Atividade atividade;

    private Demanda demanda;

    private EnumStatusAtividade statusAtividade = null;

    private EnumStatusDemanda statusDemanda = null;

    private boolean exibirAtividades = true;

    private boolean exibirDemandas = true;

    private final EnumModulo modulo = EnumModulo.CONSULTA_CONSULTA;

    @PostConstruct
    public void inicializar() {
        limpar();
    }

    public void atualizarListaTasks() {
        try {

            tasks = new ArrayList<Task>();
            Workspace workspace = todosOsWorkspaces.obterPorId(autenticador.getUsuario().getWorkspaceSelecionado().getId());

            if (exibirAtividades) {
                List<Atividade> atividades = new ArrayList<Atividade>();

                atividades.addAll(todasAsAtividades.obterTodasParaConsulta(inicio, fim, responsavel, workspace, statusAtividade, regioes));

                /*filtro de labels*/
                if (labels.size() > 0) {
                    Iterator<Atividade> iAtividade = atividades.iterator();
                    while (iAtividade.hasNext()) {
                        Atividade a = iAtividade.next();

                        if (labels.size() > 0 && !labelInTask(a)) {
                            iAtividade.remove();
                        }
                    }
                }
                tasks.addAll(atividades);
            }

            if (exibirDemandas) {
                List<Demanda> demandas = new ArrayList<Demanda>();
                demandas.addAll(todasAsDemandas.obterTodasParaConsulta(inicio, fim, responsavel, workspace, statusDemanda, regioes));

                if (labels.size() > 0) {
                    Iterator<Demanda> iDemanda = demandas.iterator();
                    while (iDemanda.hasNext()) {
                        Demanda d = iDemanda.next();

                        if (labels.size() > 0 && !labelInTask(d)) {
                            iDemanda.remove();
                        }
                    }
                }
                tasks.addAll(demandas);
            }
        } catch (Exception e) {
            tasks = new ArrayList<Task>();
        }//try


        /* Adicionando fim das tarefas iniciadas*/
        List<Task> tasksAux = new ArrayList<Task>();
        for (Task t : tasks) {
            if (!t.getClassName().equals("Atividade")) {
                continue;
            }
            Atividade a = (Atividade) t;
            if ((a.getStatus().equals(EnumStatusAtividade.INICIADA) || a.getStatus().equals(EnumStatusAtividade.CONCLUIDA)) && a.getFim() != null && a.getId() != null) {
                Atividade atividadeFim;
                try {
                    atividadeFim = (Atividade) a.clone();
                } catch (CloneNotSupportedException e) {
                    e.printStackTrace();
                    continue;
                }
                atividadeFim.setDescricao("[FECHAMENTO] " + a.getDescricao());
                atividadeFim.setInicio(a.getFim());
                atividadeFim.setId(null);
                atividadeFim.setAtividadeOrigem(a.getId());
                tasksAux.add(atividadeFim);
            }
        }
        tasks.addAll(tasksAux);
        Collections.sort(tasks);
    }


    public List<Regiao> obterRegioes() {

        Workspace workspace = todosOsWorkspaces.obterPorId(autenticador.getUsuario().getWorkspaceSelecionado().getId());
        workspace = todosOsWorkspaces.obterRegioes(workspace);
        List<Regiao> lista = new ArrayList<Regiao>();
        lista.addAll(workspace.getRegioes());

        return lista;
    }

    public List<Label> obterLabelsOrdenados() {
        Workspace workspace = todosOsWorkspaces.obterPorId(autenticador.getUsuario().getWorkspaceSelecionado().getId());
        workspace = todosOsWorkspaces.obterLabels(workspace);

        List<Label> lista = new ArrayList<Label>();
        lista.addAll(workspace.getLabels());

        Collections.sort(lista);
        return lista;
    }

    public List<Orgao> obterOrgaos() {
        orgaos = new ArrayList<Orgao>();
        orgaos.addAll(todosOsOrgaos.obterTodos());
        return orgaos;
    }

    private boolean labelInTask(Task task) {
        for (Label l : labels) {
            if (task instanceof Atividade) {
                if (((Atividade) task).getLabels().contains(l)) {
                    return true;
                }
            } else {
                if (((Demanda) task).getLabels().contains(l)) {
                    return true;
                }
            }
        }
        return false;
    }

    public void exportar() {

        if (tasks == null || tasks.size() == 0) {
            Message.send("Não há dados para a exportação, por favor verifique os filtros!");
            return;
        }

        DateFormat dfData = new SimpleDateFormat("dd/MM/yyyy");
        DateFormat dfHora = new SimpleDateFormat("HH:mm");

        Workbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("Exportação - Sistema Primus");
        String[] cabecalho = new String[]{"ID", "DATA", "INÍCIO", "FIM", "REGIÃO", "ENDERECO", "LATITUDE", "LONGITUDE", "TIPO", "TIPO DE ATIVIDADE / DEMANDA", "LABELS", "ENVOLVIDOS", "DESCRIÇÃO", "ÓRGÃO", "STATUS"};
        Row row = null;
        int rowIndex = 1;
        row = sheet.createRow(0);

        for (int i = 0; i < cabecalho.length; i++) {
            row.createCell(i).setCellValue(cabecalho[i]);
        }

        for (Task t : tasks) {
            if (t instanceof Atividade) {
                Atividade a = (Atividade) t;
                row = sheet.createRow(rowIndex++);
                int columnIndex = 0;

                if (a.getId() != null) {
                    row.createCell(columnIndex++).setCellValue(a.getId());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (a.getInicio() != null) {
                    row.createCell(columnIndex++).setCellValue(dfData.format(a.getInicio()));
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (a.getInicio() != null) {
                    row.createCell(columnIndex++).setCellValue(dfHora.format(a.getInicio()));
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (a.getFim() != null) {
                    row.createCell(columnIndex++).setCellValue(dfHora.format(a.getFim()));
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (a.getRegiao() != null) {
                    row.createCell(columnIndex++).setCellValue(a.getRegiao().getDescricao());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (a.getEndereco() != null) {
                    row.createCell(columnIndex++).setCellValue(a.getEndereco());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (a.getLatitude() != null) {
                    row.createCell(columnIndex++).setCellValue(a.getLatitude());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (a.getLongitude() != null) {
                    row.createCell(columnIndex++).setCellValue(a.getLongitude());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                row.createCell(columnIndex++).setCellValue(t.getClassName());

                if (a.getTipoAtividade() != null) {
                    row.createCell(columnIndex++).setCellValue(a.getTipoAtividade().getDescricao());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (a.getLabelsList().size() > 0) {
                    StringBuilder sb = new StringBuilder();
                    for (Label l : a.getLabelsList()) {
                        sb.append(l.getDescricao());
                        if (a.getLabelsList().indexOf(l) != (a.getLabelsList().size() - 1)) {
                            sb.append(" / ");
                        }
                    }
                    row.createCell(columnIndex++).setCellValue(sb.toString());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                row.createCell(columnIndex++).setCellValue(" ");

                if (a.getDescricao() != null) {
                    row.createCell(columnIndex++).setCellValue(a.getDescricao());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (a.getResponsavel() != null) {
                    row.createCell(columnIndex++).setCellValue(a.getResponsavel().getSigla());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (a.getStatus() != null) {
                    row.createCell(columnIndex++).setCellValue(a.getStatus().getLabel());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }
            }

            if (t instanceof Demanda) {
                Demanda d = (Demanda) t;
                row = sheet.createRow(rowIndex++);
                int columnIndex = 0;

                if (d.getId() != null) {
                    row.createCell(columnIndex++).setCellValue(d.getId());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (d.getInicio() != null) {
                    row.createCell(columnIndex++).setCellValue(dfData.format(d.getInicio()));
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (d.getInicio() != null) {
                    row.createCell(columnIndex++).setCellValue(dfHora.format(d.getInicio()));
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (d.getFim() != null) {
                    row.createCell(columnIndex++).setCellValue(dfHora.format(d.getFim()));
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (d.getRegiao() != null) {
                    row.createCell(columnIndex++).setCellValue(d.getRegiao().getDescricao());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (d.getEndereco() != null) {
                    row.createCell(columnIndex++).setCellValue(d.getEndereco());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (d.getLatitude() != null) {
                    row.createCell(columnIndex++).setCellValue(d.getLatitude());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (d.getLongitude() != null) {
                    row.createCell(columnIndex++).setCellValue(d.getLongitude());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                row.createCell(columnIndex++).setCellValue(t.getClassName());

                if (d.getTipo() != null) {
                    row.createCell(columnIndex++).setCellValue(d.getTipo().getLabel());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (d.getLabelsList().size() > 0) {
                    StringBuilder sb = new StringBuilder();
                    for (Label l : d.getLabelsList()) {
                        sb.append(l.getDescricao());
                        if (d.getLabelsList().indexOf(l) != (d.getLabelsList().size() - 1)) {
                            sb.append(" / ");
                        }
                    }
                    row.createCell(columnIndex++).setCellValue(sb.toString());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (d.getEnvolvidosList().size() > 0) {
                    StringBuilder sb = new StringBuilder();
                    for (Orgao o : d.getEnvolvidosList()) {
                        sb.append(o.getSigla());
                        if (d.getEnvolvidosList().indexOf(o) != (d.getEnvolvidosList().size() - 1)) {
                            sb.append(" / ");
                        }
                    }
                    row.createCell(columnIndex++).setCellValue(sb.toString());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (d.getDescricao() != null) {
                    row.createCell(columnIndex++).setCellValue(d.getDescricao());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (d.getOrigem() != null) {
                    row.createCell(columnIndex++).setCellValue(d.getOrigem().getSigla());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }

                if (d.getStatus() != null) {
                    row.createCell(columnIndex++).setCellValue(d.getStatus().getLabel());
                } else {
                    row.createCell(columnIndex++).setCellValue(" ");
                }
            }
        }

        try {
            FacesContext context = FacesContext.getCurrentInstance();
            ExternalContext externalContext = context.getExternalContext();
            externalContext.responseReset();
            externalContext.setResponseContentType("application/vnd.ms-excel");
            externalContext.setResponseHeader("Content-Disposition", "attachment;filename=primus_consulta.xls");
            workbook.write(externalContext.getResponseOutputStream());
            context.responseComplete();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void limpar() {
        tasks = null;
        inicio = fim = null;
        regioes = new ArrayList<Regiao>();
        responsavel = null;
        statusAtividade = null;
        statusDemanda = null;
        exibirAtividades = true;
        exibirDemandas = true;
        labels = new ArrayList<Label>() {
            /* Sobrescrevendo o toString para exibir no filtro */
            private static final long serialVersionUID = 1L;

            @Override
            public String toString() {
                try {
                    String outputLabels = "";
                    for (Label l : this) {
                        outputLabels = outputLabels.concat(l.getDescricao()).concat(",");
                    }

                    return outputLabels.substring(0, outputLabels.length() - 1);
                } catch (Exception e) {
                    return "";
                }
            }
        };
    }


    public boolean isLabelVazio() {
        return this.labels.isEmpty();
    }

    public List<Task> obterTasks() {
        return tasks;
    }

    public Date getInicio() {
        return inicio;
    }

    public void setInicio(Date inicio) {
        this.inicio = inicio;
    }

    public Date getFim() {
        return fim;
    }

    public void setFim(Date fim) {
        this.fim = fim;
    }

    public Regiao getRegiao() {
        return regiao;
    }

    public void setRegiao(Regiao regiao) {
        this.regiao = regiao;
    }

    public List<Regiao> getRegioes() {
        return regioes;
    }

    public void setRegioes(List<Regiao> regioes) {
        this.regioes = regioes;
    }

    public List<Label> getLabels() {
        return labels;
    }

    public void setLabels(List<Label> labels) {
        this.labels = labels;
    }

    public List<Orgao> getOrgaos() {
        return orgaos;
    }

    public void setOrgaos(List<Orgao> orgaos) {
        this.orgaos = orgaos;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }

    public Orgao getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(Orgao responsavel) {
        this.responsavel = responsavel;
    }

    public Atividade getAtividade() {
        return atividade;
    }

    public void setAtividade(Atividade atividade) {
        this.atividade = atividade;
    }

    public Demanda getDemanda() {
        return demanda;
    }

    public void setDemanda(Demanda demanda) {
        this.demanda = demanda;
    }

    public EnumStatusAtividade getStatusAtividade() {
        return statusAtividade;
    }

    public void setStatusAtividade(EnumStatusAtividade statusAtividade) {
        this.statusAtividade = statusAtividade;
    }

    public EnumStatusDemanda getStatusDemanda() {
        return statusDemanda;
    }

    public void setStatusDemanda(EnumStatusDemanda statusDemanda) {
        this.statusDemanda = statusDemanda;
    }

    public boolean isExibirAtividades() {
        return exibirAtividades;
    }

    public void setExibirAtividades(boolean exibirAtividades) {
        this.exibirAtividades = exibirAtividades;
    }

    public boolean isExibirDemandas() {
        return exibirDemandas;
    }

    public void setExibirDemandas(boolean exibirDemandas) {
        this.exibirDemandas = exibirDemandas;
    }

    public EnumModulo getModulo() {
        return modulo;
    }
}
