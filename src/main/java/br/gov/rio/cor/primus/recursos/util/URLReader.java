package br.gov.rio.cor.primus.recursos.util;

import org.apache.commons.codec.binary.Base64;

import javax.net.ssl.X509TrustManager;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.logging.Level;
import java.util.logging.Logger;


public class URLReader {
    
    public String read(String url) throws Exception{
        BufferedReader in = null;
        String retorno = " ";
        String inputLine = " ";
        boolean erro = false; 
        String msgErro = "";
        try {
            URL urlPointer = new URL(url);
            URLConnection con = urlPointer.openConnection();
            con.setUseCaches(false);
            in = new BufferedReader(new InputStreamReader(con.getInputStream()));
            while ((inputLine = in.readLine()) != null) {
                retorno = retorno + inputLine + "\n";
            }//while
        } catch (Exception ex) {
        	erro = true;
        	msgErro = ex.getMessage();
            Logger.getLogger(URLReader.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            try {
                in.close();
            } catch (IOException ex) {
                Logger.getLogger(URLReader.class.getName()).log(Level.SEVERE, null, ex);
            }//try//try
        }//try
        if(erro ){
        	throw new Exception(msgErro);
        }
        return retorno;
    }
    
    public String read(String url, String charset) throws Exception{
        BufferedReader in = null;
        String retorno = " ";
        String inputLine = " ";
        boolean erro = false; 
        String msgErro = "";
        try {
            URL urlPointer = new URL(url);
            URLConnection conn = urlPointer.openConnection();
            conn.setConnectTimeout(40000);
            
            in = new BufferedReader(new InputStreamReader(conn.getInputStream(),charset));
            while ((inputLine = in.readLine()) != null) {
                retorno = retorno + inputLine + "\n";
            }//while
        } catch (Exception ex) {
        	erro = true;
        	msgErro = ex.getMessage();
            Logger.getLogger(URLReader.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            try {
                in.close();
            } catch (IOException ex) {
                Logger.getLogger(URLReader.class.getName()).log(Level.SEVERE, null, ex);
            }//try//try
        }//try
        if(erro ){
        	throw new Exception(msgErro);
        }
        return retorno;
    }

    public String read(String url, String charset, String usuario, String senha) {
        BufferedReader in = null;
        String retorno = " ";
        String inputLine = " ";
        try {
            URL urlPointer = new URL(url);
            URLConnection conn = urlPointer.openConnection();
            
            String credentials = usuario + ":" + senha;
            byte[] bytes = credentials.getBytes(charset);
            String encoding = new String(Base64.encodeBase64(bytes));
            conn.setRequestProperty("Authorization", String.format("Basic %s", encoding));            
            
            conn.setConnectTimeout(40000);
            
            in = new BufferedReader(new InputStreamReader(conn.getInputStream(),charset));
            while ((inputLine = in.readLine()) != null) {
                retorno = retorno + inputLine + "\n";
            }//while
        } catch (MalformedURLException ex) {
            Logger.getLogger(URLReader.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(URLReader.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            try {
                in.close();
            } catch (IOException ex) {
                Logger.getLogger(URLReader.class.getName()).log(Level.SEVERE, null, ex);
            }//try//try
        }//try
        return retorno;
    }

    
      	 private static class DefaultTrustManager implements X509TrustManager {
		 
	        @Override
	        public void checkClientTrusted(X509Certificate[] xcs, String string) throws CertificateException {
	        }
	 
	        @Override
	        public void checkServerTrusted(X509Certificate[] xcs, String string) throws CertificateException {
	        }
	 
	        @Override
	        public X509Certificate[] getAcceptedIssuers() {
	            return null;
	        }
	 
	    }

    
    
    
}
