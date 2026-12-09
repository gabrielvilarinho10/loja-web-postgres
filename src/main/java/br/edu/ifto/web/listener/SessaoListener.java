package br.edu.ifto.web.listener;

import javax.servlet.ServletContext;
import javax.servlet.annotation.WebListener;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Mantém no {@link ServletContext} a quantidade de sessões ativas no atributo
 * {@code sessoesAtivas}, garantindo segurança em cenários concorrentes.
 */
@WebListener
public class SessaoListener implements HttpSessionListener {
    public static final String ATRIBUTO_SESSOES_ATIVAS = "sessoesAtivas";

    private static final Logger LOG = Logger.getLogger(SessaoListener.class.getName());
    private static final AtomicInteger CONTADOR = new AtomicInteger(0);

    static void inicializarContador(ServletContext context) {
        synchronized (CONTADOR) {
            CONTADOR.set(0);
            context.setAttribute(ATRIBUTO_SESSOES_ATIVAS, 0);
        }
    }

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        int atual;
        synchronized (CONTADOR) {
            atual = CONTADOR.incrementAndGet();
            se.getSession().getServletContext().setAttribute(ATRIBUTO_SESSOES_ATIVAS, atual);
        }
        LOG.log(Level.FINE, "Sessão criada. Sessões ativas: {0}", atual);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        int atual;
        synchronized (CONTADOR) {
            atual = CONTADOR.updateAndGet(valor -> valor > 0 ? valor - 1 : 0);
            se.getSession().getServletContext().setAttribute(ATRIBUTO_SESSOES_ATIVAS, atual);
        }
        LOG.log(Level.FINE, "Sessão destruída. Sessões ativas: {0}", atual);
    }
}
