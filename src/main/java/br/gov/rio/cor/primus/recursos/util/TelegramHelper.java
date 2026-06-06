
package br.gov.rio.cor.primus.recursos.util;


import br.gov.rio.cor.primus.dominio.GrupoTelegram;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.fluent.Form;
import org.apache.http.client.fluent.Request;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import static br.gov.rio.cor.primus.recursos.util.CharsetConverter.convertToUTF8;


public class TelegramHelper {

    // Grupo de destino padrão (chat_id do Telegram), resolvido por configuração.
    private final static Integer DESTINATARIO = Integer.valueOf(Configuracao.obter("telegram.chat.id", "0"));

    // Token do bot do Telegram — provido por variável de ambiente / primus.properties.
    public static String TOKEN_COR_GRUPO = Configuracao.obter("telegram.bot.token", "SEU_TOKEN_DO_BOT_AQUI");

//    public static String enviarMensagem(List<String> mensagem) {
//        String retorno = "";
//        try {
//            Servico_PortType servico = new Servico_ServiceLocator().getServicoPort();
//            retorno =  servico.enviarMensagemViaBot(DESTINATARIO, listToString(mensagem));
//        } catch (Exception ex) {
//            Logger.getLogger(TelegramHelper.class.getName()).log(Level.SEVERE, null, ex);
//        }//try
//        return retorno;
//    }

    public static String enviarMensagem(List<GrupoTelegram> destinatarios, List<String> mensagem) {
        String retorno = "";
        HttpResponse response = null;
        String msg = listToString(mensagem);
        msg = convertToUTF8(msg);
        try {
            for (GrupoTelegram grupo : destinatarios) {
                response = Request.Post("https://api.telegram.org/bot" + TOKEN_COR_GRUPO + "/sendMessage")
                        .bodyForm(Form.form().add("chat_id", String.valueOf(grupo.getNumero())).add("text", msg).build())
                        .execute().returnResponse();
            }//for
            JSONObject respostaJSON = new JSONObject(EntityUtils.toString(response.getEntity()));
            if ((response.getStatusLine().getStatusCode() == 200) && (respostaJSON.get("ok").equals(true))) {
                retorno = "OK";
            } else {
                retorno = "Error: " + respostaJSON.get("error_code") + " - Description: " + respostaJSON.get("description");
            }//if
        } catch (Exception ex) {
            Logger.getLogger(br.gov.rio.cor.primus.recursos.util.TelegramHelper.class.getName()).log(Level.SEVERE, null, ex);
        }//try
        return retorno;
    }

    public static String enviarMensagem(Long destinatario, List<String> mensagem) {
        String retorno = "";
        HttpResponse response = null;
        String msg = listToString(mensagem);
        msg = convertToUTF8(msg);
        try {

            response = Request.Post("https://api.telegram.org/bot" + TOKEN_COR_GRUPO + "/sendMessage")
                    .bodyForm(Form.form().add("chat_id", String.valueOf(destinatario)).add("text", msg).build())
                    .execute().returnResponse();

            JSONObject respostaJSON = new JSONObject(EntityUtils.toString(response.getEntity()));
            if ((response.getStatusLine().getStatusCode() == 200) && (respostaJSON.get("ok").equals(true))) {
                retorno = "OK";
            } else {
                retorno = "Error: " + respostaJSON.get("error_code") + " - Description: " + respostaJSON.get("description");
            }//if
        } catch (Exception ex) {
            Logger.getLogger(br.gov.rio.cor.primus.recursos.util.TelegramHelper.class.getName()).log(Level.SEVERE, null, ex);
        }//try
        return retorno;
    }


    //    public static String enviarMensagem(Set<GrupoTelegram> destinatarios, List<String> mensagem) {
//        String retorno = "";
//        try {
//            Servico_PortType servico = new Servico_ServiceLocator().getServicoPort();
//            for (GrupoTelegram grupo: destinatarios) {
//                retorno =  servico.enviarMensagemViaBot(grupo.getIdTelegram(), listToString(mensagem));
//            }//for
//        } catch (Exception ex) {
//            Logger.getLogger(TelegramHelper.class.getName()).log(Level.SEVERE, null, ex);
//        }//try
//        return retorno;
//    }
//    
    public static String buscaCaminhoArquivo(String idArquivoTelegram) {
        String retorno = "";
        try {
            HttpResponse response = Request.Post("https://api.telegram.org/bot" + TOKEN_COR_GRUPO + "/getFile?file_id=" + idArquivoTelegram)
                    .execute().returnResponse();
            JSONObject respostaJSON = new JSONObject(EntityUtils.toString(response.getEntity()));
            if (response.getStatusLine().getStatusCode() == 200) {
                retorno = respostaJSON.getJSONObject("result").getString("file_path").replace("\\", "");
                retorno = "https://api.telegram.org/file/bot" + TOKEN_COR_GRUPO + "/" + retorno;
            }//if
            //{"ok":true,"result":{"file_id":"AgADAQADBbExGz9E1Aa0Im0rjEILvKfF5y8ABO9Ig4HYsTf3IBYCAAEC","file_size":1142,"file_path":"photo\/file_0.jpg"}}
        } catch (IOException ex) {
            Logger.getLogger(br.gov.rio.cor.primus.recursos.util.TelegramHelper.class.getName()).log(Level.SEVERE, null, ex);
        }
        return retorno;
    }

    public static HttpResponse enviarFoto(int destinatario, InputStream stream, String nomeArquivo, String caption) throws IOException {
        HttpResponse response = null;
        MultipartEntityBuilder builder = MultipartEntityBuilder.create();

        builder = MultipartEntityBuilder.create();
        builder.addTextBody("chat_id", String.valueOf(destinatario));
        builder.addBinaryBody("photo", stream, ContentType.MULTIPART_FORM_DATA, nomeArquivo);
        builder.addTextBody("caption", caption);
        HttpEntity multipart = builder.build();

        try {

            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpPost uploadFile = new HttpPost("https://api.telegram.org/bot" + TOKEN_COR_GRUPO + "/sendPhoto");

            uploadFile.setEntity(multipart);

            //CloseableHttpResponse responseNovo = httpClient.execute(uploadFile);
            response = httpClient.execute(uploadFile);
//            HttpEntity responseEntity = response.getEntity();
//            JSONObject respostaJSON = new JSONObject(EntityUtils.toString(responseEntity));
//            respostaJSON.toString();

        } catch (IOException ex) {
            Logger.getLogger(br.gov.rio.cor.primus.recursos.util.TelegramHelper.class.getName()).log(Level.SEVERE, null, ex);
        }

        return response;
    }

    public static String listToString(List<String> lista) {

        StringBuilder sb = new StringBuilder();

        for (String s : lista) {
            sb.append(s).append("\n");
        }//for

        return sb.toString();
    }


}
