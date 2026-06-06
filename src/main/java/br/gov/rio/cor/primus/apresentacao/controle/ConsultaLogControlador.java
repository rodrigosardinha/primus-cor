package br.gov.rio.cor.primus.apresentacao.controle;

import br.gov.rio.cor.primus.dominio.EnumLogOperacao;
import br.gov.rio.cor.primus.dominio.Log;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsLogs;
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
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Named("consultaLogControlador")
@SessionScoped
public class ConsultaLogControlador implements Serializable {

    private static final long serialVersionUID = 2283131567956181072L;

    @Inject
    TodosOsLogs todosOsLogs;

    Date dataInicio;

    Date dataFim;

    EnumLogOperacao operacao;

    List<Log> logs = new ArrayList<Log>();

    String palavras;

    private final EnumModulo modulo = EnumModulo.CONSULTA_HISTORICO;

    @PostConstruct
    public void inicializar() {
        Calendar data = Calendar.getInstance();
        data.set(Calendar.HOUR_OF_DAY, 0);
        data.set(Calendar.MINUTE, 0);
        data.set(Calendar.SECOND, 0);
        dataInicio = data.getTime();
        data.add(Calendar.DAY_OF_YEAR, 1);
        dataFim = data.getTime();
        buscar();
        System.out.println("PostConstruct");
    }

    public String buscar() {
        logs = new ArrayList<Log>();
        logs.addAll(todosOsLogs.obterTodos(dataInicio, dataFim, operacao, palavras));

        for (Log l : logs) {
            l.dadosEmLista();
        }

        return "consulta_log";
    }
    
    public List<Log> getLogs() {
        return logs;
    }

    public void exportar() {
        buscar();

        if (logs == null || logs.size() == 0) {
            Message.send("Não há dados para a exportação, por favor verifique os filtros!");
            return;
        }

        DateFormat dfData = new SimpleDateFormat("dd/MM/yyyy");
        DateFormat dfHora = new SimpleDateFormat("HH:mm");

        Workbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("Exportação - Sistema Primus");
        String[] cabecalho = new String[]{"DATA", "HORA", "USUARIO", "MODULO", "DADOS", "OPERACAO"};
        Row row = null;
        int rowIndex = 1;
        row = sheet.createRow(0);

        for (int i = 0; i < cabecalho.length; i++) {
            row.createCell(i).setCellValue(cabecalho[i]);
        }

        for (Log l : logs) {
            row = sheet.createRow(rowIndex++);
            int columnIndex = 0;

            if (l.getDataHora() != null) {
                row.createCell(columnIndex++).setCellValue(dfData.format(l.getDataHora()));
            } else {
                row.createCell(columnIndex++).setCellValue(" ");
            }

            if (l.getDataHora() != null) {
                row.createCell(columnIndex++).setCellValue(dfHora.format(l.getDataHora()));
            } else {
                row.createCell(columnIndex++).setCellValue(" ");
            }

            if (l.getNomeDoUsuario() != null) {
                row.createCell(columnIndex++).setCellValue(l.getNomeDoUsuario());
            } else {
                row.createCell(columnIndex++).setCellValue(" ");
            }

            if (l.getModulo() != null) {
                row.createCell(columnIndex++).setCellValue(l.getModulo());
            } else {
                row.createCell(columnIndex++).setCellValue(" ");
            }

            if (l.getDados() != null) {
                StringBuilder sb = new StringBuilder();
                for(String[] dados:l.dadosEmLista()){
                	sb.append(sb.length()>0?"\n":"");
                	sb.append(dados[0]+":" + dados[1]);

                }
                row.createCell(columnIndex++).setCellValue(sb.toString());

            } else {
                row.createCell(columnIndex++).setCellValue(" ");
            }

            if (l.getOperacao() != null) {
                row.createCell(columnIndex++).setCellValue(l.getOperacao().getLabel());
            } else {
                row.createCell(columnIndex++).setCellValue(" ");
            }
        }
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            ExternalContext externalContext = context.getExternalContext();
            externalContext.responseReset();
            externalContext.setResponseContentType("application/vnd.ms-excel");
            externalContext.setResponseHeader("Content-Disposition", "attachment;filename=primus_log.xls");
            workbook.write(externalContext.getResponseOutputStream());
            context.responseComplete();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public Date getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(Date dataInicio) {
        this.dataInicio = dataInicio;
    }

    public Date getDataFim() {
        return dataFim;
    }

    public void setDataFim(Date dataFim) {
        this.dataFim = dataFim;
    }

    public EnumLogOperacao getOperacao() {
        return operacao;
    }

    public void setOperacao(EnumLogOperacao operacao) {
        this.operacao = operacao;
    }

    public String getPalavras() {
        return palavras;
    }

    public void setPalavras(String palavras) {
        this.palavras = palavras;
    }

    public EnumModulo getModulo() {
        return modulo;
    }
}
