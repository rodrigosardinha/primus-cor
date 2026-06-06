package br.gov.rio.cor.primus.recursos.util;

import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Centraliza o acesso a parâmetros sensíveis de configuração — tokens,
 * credenciais e endpoints — mantendo-os <strong>fora</strong> do código-fonte.
 *
 * <p>Ordem de precedência na resolução de uma chave:</p>
 * <ol>
 *   <li>Variável de ambiente (chave em maiúsculas, com {@code .} e {@code -}
 *       convertidos em {@code _} — ex.: {@code telegram.bot.token} &rarr;
 *       {@code TELEGRAM_BOT_TOKEN});</li>
 *   <li>Propriedade de sistema JVM (ex.: {@code -Dtelegram.bot.token=...});</li>
 *   <li>Arquivo {@code primus.properties} no classpath (não versionado —
 *       ver {@code primus.properties.example});</li>
 *   <li>Valor padrão informado pelo chamador.</li>
 * </ol>
 */
public final class Configuracao {

    private static final Logger LOG = Logger.getLogger(Configuracao.class.getName());
    private static final Properties PROPRIEDADES = new Properties();

    static {
        try (InputStream in = Configuracao.class.getResourceAsStream("/primus.properties")) {
            if (in != null) {
                PROPRIEDADES.load(in);
            } else {
                LOG.info("primus.properties não encontrado no classpath; usando variáveis de ambiente e valores padrão.");
            }
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Falha ao carregar primus.properties do classpath.", e);
        }
    }

    private Configuracao() {
    }

    /**
     * Resolve o valor de uma chave de configuração seguindo a ordem de
     * precedência da classe.
     *
     * @param chave       chave no formato pontilhado (ex.: {@code ftp.host})
     * @param valorPadrao valor usado quando nenhuma fonte define a chave
     * @return o valor resolvido, nunca {@code null} se {@code valorPadrao} não o for
     */
    public static String obter(String chave, String valorPadrao) {
        String ambiente = System.getenv(paraVariavelDeAmbiente(chave));
        if (preenchido(ambiente)) {
            return ambiente;
        }

        String sistema = System.getProperty(chave, PROPRIEDADES.getProperty(chave));
        if (preenchido(sistema)) {
            return sistema;
        }

        return valorPadrao;
    }

    private static boolean preenchido(String valor) {
        return valor != null && !valor.trim().isEmpty();
    }

    private static String paraVariavelDeAmbiente(String chave) {
        return chave.toUpperCase().replace('.', '_').replace('-', '_');
    }
}
