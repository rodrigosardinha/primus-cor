package br.gov.rio.cor.primus.recursos.util;

import javax.annotation.Resource;
import javax.servlet.*;
import javax.transaction.UserTransaction;
import java.io.IOException;


public class ConnectionFilter implements Filter {
	/*
	 * Filtro para resolver o problema do Fetch Lazy do hibernate
	 * 
	 * */
	
	@Override
    public void destroy() {
 
    }
 
    @Resource
    private UserTransaction transaction;
 
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        try {
        	if(transaction.getStatus() == 6){ // Iniciar a transação somente se não existir nenhuma ativa
        		transaction.begin();
        	}
            chain.doFilter(request, response);
            if(transaction.getStatus() == 0){ // "Commitar" somente se tiver alguma transação ativa
            	transaction.commit();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
 
    }
 
    @Override
    public void init(FilterConfig arg0) throws ServletException {
 
    }
}
