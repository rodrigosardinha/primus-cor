package br.gov.rio.cor.primus.recursos.api;

import br.gov.rio.cor.primus.dominio.Usuario;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsUsuarios;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsWorkspaces;
import br.gov.rio.cor.primus.recursos.seguranca.Autenticador;
import org.apache.commons.codec.binary.Base64;

import javax.inject.Inject;
import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

public class RestAuthenticationFilter implements javax.servlet.Filter {

    public static final String AUTHENTICATION_HEADER = "Authorization";

    @Inject
   private Autenticador autenticador;

    @Inject
    private TodosOsUsuarios todosOsUsuarios;

    @Inject
    private TodosOsWorkspaces todosOsWorkspaces;

    private String usuarioLocal, senha, funcionalidade, sigla, usuario_id;

    private EnumModulo modulo;

    private Map<String, String[]> extraParams = new TreeMap<String, String[]>();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain filter) throws IOException, ServletException {
        if (request instanceof HttpServletRequest) {
            HttpServletRequest httpServletRequest = (HttpServletRequest) request;
            String authCredentials = httpServletRequest.getHeader(AUTHENTICATION_HEADER);
            if (validaRequisicao(httpServletRequest.getRequestURI())) {

                if (obterCredenciais(authCredentials) && (validaPermissao(httpServletRequest.getRequestURI(), modulo, usuarioLocal, senha))) {
                    montarExtraParams();
                    HttpServletRequest wrappedRequest = new MyWrappedRequest((HttpServletRequest) request, extraParams);
                    request.getRequestDispatcher(httpServletRequest.getRequestURI().substring(httpServletRequest.getRequestURI().indexOf("/api")) + "?usuario_id=" + usuario_id).forward(request, response);
                    //filter.doFilter(wrappedRequest, response);
//                    filter.doFilter(request, response);
                } else {
                    if (response instanceof HttpServletResponse) {
                        HttpServletResponse httpServletResponse = (HttpServletResponse) response;
                        httpServletResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        httpServletResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Sem acesso ao recurso");
                    }//if
                }//if
            } else {
                if (response instanceof HttpServletResponse) {
                    HttpServletResponse httpServletResponse = (HttpServletResponse) response;
                    httpServletResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    httpServletResponse.sendError(HttpServletResponse.SC_BAD_REQUEST, "URL não contém o serviço desejado");
                }//if
            }//if
        } else {
            if (response instanceof HttpServletResponse) {
                HttpServletResponse httpServletResponse = (HttpServletResponse) response;
                httpServletResponse.setStatus(HttpServletResponse.SC_NO_CONTENT);
                httpServletResponse.sendError(HttpServletResponse.SC_NO_CONTENT, "Requisição mal formatada");
            }//if
        }
    }


    private boolean validaRequisicao(String uri) {

         /*= = = Demanda = = = = */

        if (uri.contains("/demanda")) {
            modulo = EnumModulo.DEMANDA;
            return true;
        }//if

        /* = = = Atividade = = = = */

        if (uri.contains("/atividade")) {
            modulo = EnumModulo.ATIVIDADE;
            return true;
        }//if

        if (uri.contains("/agendador")) {
            modulo = EnumModulo.ATIVIDADE;
            return true;
        }//if

        /* = = = Instalação = = = = */

        if (uri.contains("/instalacao")) {
            modulo = EnumModulo.INSTALACAO;
            return true;
        }//if

         /*= = = Sistema = = = = */

        if (uri.contains("/sistema/notificar")) {
            modulo = EnumModulo.NOTIFICACAO;
            return true;
        }//if

        if (uri.contains("/workspace")) {
            modulo = EnumModulo.WORKSPACE;
            return true;
        }

        return false;

    }

    private boolean validaPermissao(String uri, EnumModulo modulo, String login, String senha) {

        Usuario usuario = todosOsUsuarios.obterPorLogin(login);

        try {
            if (usuario.getSenha().equalsIgnoreCase(autenticador.criptografar(senha))) {

                if (uri.contains("/demanda/listar")) {
                    if (autenticador.podeVer(modulo, usuario)) {
                        return true;
                    }
                } else if (uri.contains("/demanda/salvar")) {
                    if (autenticador.podeAdicionarEditar(modulo, usuario)) {
                        return true;
                    }
                } else if (uri.contains("/demanda/listarDemandasDoDiaPorWorkspace")) {
                    if (autenticador.podeVer(modulo, usuario)) {
                        return true;
                    }
                } else if (uri.contains("/atividade/listar")) {
                    if (autenticador.podeVer(modulo, usuario)) {
                        return true;
                    }
                } else if (uri.contains("/atividade/listarAtividadesDoDiaPorWorkspace")) {
                    if (autenticador.podeVer(modulo, usuario)) {
                        return true;
                    }
                } else if (uri.contains("/atividade/salvar")) {
                    if (autenticador.podeAdicionarEditar(modulo, usuario)) {
                        return true;
                    }
                } else if (uri.contains("/atividade/avisar")) {
                    if (autenticador.podeAdicionarEditar(modulo, usuario)) {
                        return true;
                    }
                } else if (uri.contains("/instalacao/listar")) {
                    if (autenticador.podeVer(modulo, usuario)) {
                        return true;
                    }
                } else if (uri.contains("/sistema/notificar")) {
                    if (autenticador.podeAlterarstatus(modulo, usuario)) {
                        return true;
                    }
                } else if (uri.contains("/agendador/atualizar")) {
                    if (autenticador.podeAdicionarEditar(modulo, usuario)) {
                        return true;
                    }
                } else if (uri.contains("workspace/listar")) {
                    if (autenticador.podeVer(modulo, usuario)) {
                        return true;
                    }
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }


    private boolean obterCredenciais(String authCredentials) {

        if (authCredentials == null) {
            return false;
        }//if

        // Header value format will be "Basic encodedstring" for Basic authentication. Example "Basic YWRtaW46YWRtaW4="
        final String encodedUserPassword = authCredentials.replaceFirst("Basic" + " ", "");

        String usernameAndPassword = null;

        try {
            byte[] decodedBytes = Base64.decodeBase64(encodedUserPassword);
            usernameAndPassword = new String(decodedBytes, "UTF-8");
        } catch (IOException e) {

        }//try
        final StringTokenizer tokenizer = new StringTokenizer(usernameAndPassword, ":");
        usuarioLocal = tokenizer.nextToken();
        senha = tokenizer.nextToken();
        return true;
    }

    private void montarExtraParams() {
        Usuario u = todosOsUsuarios.obterPorLogin(usuarioLocal);
//        sigla = u.getOrgao().getSigla();
//        String[] arg = {sigla};
//        extraParams.put("sigla", arg);

        usuario_id = String.valueOf(u.getId());
        String[] arg2 = {usuario_id};
        extraParams.put("usuario_id", arg2);
    }


    @Override
    public void destroy() {
    }

    @Override
    public void init(FilterConfig arg0) throws ServletException {
    }

    //Esta classe serve para incluir QueryParams na URL do request
    public static class MyWrappedRequest extends HttpServletRequestWrapper {

        private final Map<String, String[]> modifiableParameters;
        private Map<String, String[]> allParameters = null;

        /**
         * Create a new request wrapper that will merge additional parameters into
         * the request object without prematurely reading parameters from the
         * original request.
         *
         * @param request
         * @param additionalParams
         */
        public MyWrappedRequest(final HttpServletRequest request, final Map<String, String[]> additionalParams) {
            super(request);
            modifiableParameters = new TreeMap<String, String[]>();
            modifiableParameters.putAll(additionalParams);
        }

        @Override
        public String getParameter(final String name) {
            String[] strings = getParameterMap().get(name);
            if (strings != null) {
                return strings[0];
            }
            return super.getParameter(name);
        }

        @Override
        public Map<String, String[]> getParameterMap() {
            if (allParameters == null) {
                allParameters = new TreeMap<String, String[]>();
                allParameters.putAll(super.getParameterMap());
                allParameters.putAll(modifiableParameters);
            }
            //Return an unmodifiable collection because we need to uphold the interface contract.
            return Collections.unmodifiableMap(allParameters);
        }

        @Override
        public Enumeration<String> getParameterNames() {
            return Collections.enumeration(getParameterMap().keySet());
        }

        @Override
        public String[] getParameterValues(final String name) {
            return getParameterMap().get(name);
        }
    }

}
