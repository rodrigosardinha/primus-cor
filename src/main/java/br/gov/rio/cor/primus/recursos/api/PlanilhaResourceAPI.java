
package br.gov.rio.cor.primus.recursos.api;

import br.gov.rio.cor.primus.dominio.*;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsAtividades;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsDemandas;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsUsuarios;
import br.gov.rio.cor.primus.recursos.util.Configuracao;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONObject;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.UriInfo;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;



@Path("planilha")
@Consumes("application/json")
@RequestScoped
public class PlanilhaResourceAPI {

    @Context
    private UriInfo context;
    
    @Inject
    TodosOsUsuarios todosOsUsuarios;
    
    @Inject
    TodasAsAtividades todasAsAtividades;
    
    @Inject
    TodasAsDemandas todasAsDemandas;
    
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    
    private JSONObject retorno = new JSONObject();

    
    public PlanilhaResourceAPI() {
        
    }
    
    @GET
    @Path("/exportar")
    public String exportar(@QueryParam("usuario_id") String usuario_id) {
        Usuario usuario = todosOsUsuarios.obterPorId(Integer.valueOf(usuario_id));
        try { 
            
            dateFormat.setLenient(false);
            
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY,0);
            cal.set(Calendar.MINUTE,0);
            cal.set(Calendar.SECOND,0);        
            Date dataInicioPesquisa = cal.getTime();

            cal.add(Calendar.DATE, 1);
            cal.set(Calendar.HOUR_OF_DAY,23);
            cal.set(Calendar.MINUTE,59);
            cal.set(Calendar.SECOND,59);        
            Date dataFimPesquisa = cal.getTime();            
            
            List<Atividade> atividades = todasAsAtividades.obterTodasDoPeriodo(usuario.getWorkspaceSelecionado(), dataInicioPesquisa, dataFimPesquisa);
            List<Demanda> demandas = todasAsDemandas.obterTodasDoPeriodo(usuario.getWorkspaceSelecionado(), dataInicioPesquisa, dataFimPesquisa);
            
            List<Task> tarefas = new ArrayList<Task>();
            
            tarefas.addAll(atividades);
            tarefas.addAll(demandas);
            
            Collections.sort(tarefas);
            
            gerarPlanilha(tarefas);
            
            retorno.put("retorno", "OK");
            retorno.put("mensagem", "");
            retorno.put("objeto", "");
            return retorno.toString();
        } catch(Exception e) {
            retorno.put("retorno", "ERRO");
            retorno.put("mensagem", e.getMessage());
            retorno.put("objeto", "");
            return retorno.toString();
        }//try
            
    }
    
    
     public void gerarPlanilha(List<Task> tarefas) throws Exception {
            String fileName = "PRIMUS - Planilha de Atividades.xlsx";
            XSSFWorkbook workbook = new XSSFWorkbook(); 
            File arquivo = new File("/tmp/" + fileName);
            FileOutputStream out = new FileOutputStream(arquivo);
            long idTemp = 0;

            try {

               XSSFSheet sheet = workbook.createSheet("Atividades e Demandas");

               int numeroDaLinha = 0;
               Cell cell;


               Row row = sheet.createRow((short)numeroDaLinha++);
               row.createCell(0).setCellValue("Centro de Operações Rio");

               row = sheet.createRow((short)numeroDaLinha++);
               row.createCell(0).setCellValue("Sistema PRIMUS");

               numeroDaLinha += 2;

               row = sheet.createRow((short)numeroDaLinha++);
               row.createCell(0).setCellValue("Total listado: " + String.valueOf(tarefas.size()));

               numeroDaLinha += 2;

               row = sheet.createRow((short)numeroDaLinha++);

               Font font = workbook.createFont();
               font.setBold(true);

               CellStyle styleHeader = workbook.createCellStyle();
               //styleHeader.setFillBackgroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
               //styleHeader.setFillPattern(CellStyle.BIG_SPOTS);
               styleHeader.setFont(font);

               cell = row.createCell(0);
               cell.setCellValue("Data");
               cell.setCellStyle(styleHeader);
               cell = row.createCell(1);
               cell.setCellValue("Natureza");
               cell.setCellStyle(styleHeader);
               cell = row.createCell(2);
               cell.setCellValue("Instalação");
               cell.setCellStyle(styleHeader);
               cell = row.createCell(3);
               cell.setCellValue("Tipo");
               cell.setCellStyle(styleHeader);
               cell = row.createCell(4);
               cell.setCellValue("Label");
               cell.setCellStyle(styleHeader);
               cell = row.createCell(5);
               cell.setCellValue("Descrição");
               cell.setCellStyle(styleHeader);
               cell = row.createCell(6);
               cell.setCellValue("Responsável");
               cell.setCellStyle(styleHeader);
               cell = row.createCell(7);
               cell.setCellValue("Status");
               cell.setCellStyle(styleHeader);

               for (Task tarefa: tarefas) {
                   idTemp = tarefa.getId();
                   Row linha = sheet.createRow(numeroDaLinha++);
                   int cellnum = 0;
                   cell = linha.createCell(cellnum++);
                   cell.setCellValue(dateFormat.format(tarefa.getInicio()));
                   cell = linha.createCell(cellnum++);
                   cell.setCellValue(tarefa.getClassName());
                   cell = linha.createCell(cellnum++);
                   if (tarefa.getClassName().equals("Demanda")) {
                       cell.setCellValue(((Demanda)tarefa).getInstalacao() == null ? "" : ((Demanda)tarefa).getInstalacao().getDescricao());
                   } else {
                       cell.setCellValue(((Atividade)tarefa).getInstalacao() == null ? "" : ((Atividade)tarefa).getInstalacao().getDescricao());
                   }//if
                   cell = linha.createCell(cellnum++);
                   if (tarefa.getClassName().equals("Demanda")) {
                       cell.setCellValue(((Demanda)tarefa).getTipo().getLabel());
                   } else {
                       cell.setCellValue(((Atividade)tarefa).getTipoAtividade() == null ? "" : ((Atividade)tarefa).getTipoAtividade().getDescricao());
                   }//if    
                   cell = linha.createCell(cellnum++);
                   String s = "";
                   if (tarefa.getClassName().equals("Demanda")) {
                       for (Label l : ((Demanda)tarefa).getLabelsList()) {
                           s += l.getDescricao() + "   ";
                       }//for
                       cell.setCellValue(s);
                   } else {
                       for (Label l : ((Atividade)tarefa).getLabelsList()) {
                           s += l.getDescricao() + "   ";
                       }//for
                       cell.setCellValue(s);
                   }//if    
                   cell = linha.createCell(cellnum++);
                   cell.setCellValue(tarefa.getDescricao());
                   cell = linha.createCell(cellnum++);
                   if (tarefa.getClassName().equals("Demanda")) {
                       cell.setCellValue(((Demanda)tarefa).getOrigem().getSigla());
                   } else {
                       cell.setCellValue(((Atividade)tarefa).getResponsavel().getSigla());
                   }//if    
                   cell = linha.createCell(cellnum++);
                   if (tarefa.getClassName().equals("Demanda")) {
                       cell.setCellValue(((Demanda)tarefa).getStatus() == null ? "" : ((Demanda)tarefa).getStatus().getLabel());
                   } else {
                       cell.setCellValue(((Atividade)tarefa).getStatus().getLabel());
                   }//if    
               }//for

               sheet.autoSizeColumn(0);
               sheet.autoSizeColumn(1);
               sheet.autoSizeColumn(2);
               sheet.autoSizeColumn(3);
               sheet.autoSizeColumn(4);
               sheet.autoSizeColumn(5);
               sheet.autoSizeColumn(6);
               sheet.autoSizeColumn(7);
            } catch (Exception e) {
                throw new Exception("Erro na montagem da planilha: ID - " + String.valueOf(idTemp) + " - " + e.getMessage());
            }//try
         
            try {
                
                workbook.write(out);
                out.close();
                
                FTPClient client = new FTPClient();
        
                FileInputStream fis = new FileInputStream("/tmp/" + fileName);

                try {
                    client.connect(Configuracao.obter("ftp.host", "localhost"));
                    client.login(Configuracao.obter("ftp.usuario", "usuario"), Configuracao.obter("ftp.senha", "senha"));
                    client.setFileType(org.apache.commons.net.ftp.FTP.BINARY_FILE_TYPE);
                    client.storeFile(fileName, fis);
                    client.logout();
                } catch (IOException e) {
                    Logger.getLogger(FTPClient.class.getName()).log(Level.SEVERE, null, e);
                } finally {
                    try {
                        fis.close();
                        client.disconnect();
                    } catch (IOException e) {
                        Logger.getLogger(FTPClient.class.getName()).log(Level.SEVERE, null, e);
                    }
                }//try
                
            } catch (Exception e) {
                throw new Exception("Erro na gravação da planilha:" + e.getMessage());
            }//try
            
            
        }
    
}