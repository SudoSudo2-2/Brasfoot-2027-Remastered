package brasil2027;

import a.eg;
import best.A;
import best.F;
import best.I;
import best.ah;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Window;
import java.lang.reflect.Field;
import java.util.List;
import java.util.prefs.Preferences;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Automatic substitutions through the match engine's native substitution API. */
final class AutoSubstituicao {
    private static final String PREFERENCIA = "autoSubstituicao";
    private static final String OBSERVANDO = "brasfoot2027.autoSub.timer";
    private static final int ENERGIA_TROCA = 70;
    private static final Preferences CONFIG = Preferences.userNodeForPackage(AutoSubstituicao.class);
    private static final Field PARTIDA = campoPartida();

    private AutoSubstituicao() {}

    private static Field campoPartida() {
        try {
            Field campo = eg.class.getDeclaredField("bv");
            campo.setAccessible(true);
            return campo;
        } catch (ReflectiveOperationException ex) {
            return null;
        }
    }

    static void adicionarOpcao(JPopupMenu menu) {
        JCheckBoxMenuItem item = new JCheckBoxMenuItem("Auto-substituição", CONFIG.getBoolean(PREFERENCIA, false));
        item.setToolTipText("Com 70% de energia ou menos, troca por reserva apto da mesma posição e lado.");
        item.addActionListener(ev -> CONFIG.putBoolean(PREFERENCIA, item.isSelected()));
        menu.add(item);
    }

    static void observar(eg painel) {
        if (Boolean.TRUE.equals(painel.getClientProperty(OBSERVANDO))) return;
        painel.putClientProperty(OBSERVANDO, Boolean.TRUE);
        Timer timer = new Timer(900, ev -> {
            try {
                avaliar(painel);
            } catch (RuntimeException falha) {
                ((Timer)ev.getSource()).stop();
                falha.printStackTrace();
            }
        });
        timer.setCoalesce(true);
        timer.start();
    }

    private static void avaliar(eg painel) {
        if (!CONFIG.getBoolean(PREFERENCIA, false) || PARTIDA == null || substituicaoManualAberta()) return;
        I jogo;
        try {
            jogo = (I)PARTIDA.get(painel);
        } catch (IllegalAccessException ex) {
            return;
        }
        if (jogo == null || jogo.e() || jogo.hW() == null) return;
        ah clube = painel.qp();
        if (clube == null || !Boolean.TRUE.equals(clube.jZ())) return;
        int lado = jogo.hc() == clube ? 0 : jogo.hd() == clube ? 1 : -1;
        if (lado < 0 || jogo.aR(lado) <= 0) return;

        List titulares = lado == 0 ? jogo.hp() : jogo.hq();
        List reservas = lado == 0 ? jogo.hn() : jogo.ho();
        if (titulares == null || reservas == null || titulares.isEmpty() || reservas.isEmpty()) return;

        F cansado = null;
        F escolhido = null;
        int melhorPontuacao = Integer.MIN_VALUE;
        for (Object objeto : titulares) {
            if (!(objeto instanceof F titular) || titular.fp() > ENERGIA_TROCA) continue;
            F reserva = null;
            int pontuacaoReserva = Integer.MIN_VALUE;
            for (Object item : reservas) {
                if (!(item instanceof F candidato) || !mesmaPosicaoELado(titular, candidato)
                        || !candidato.a(jogo, false)) continue;
                int pontuacao = candidato.fi() * 2 + candidato.fp();
                if (reserva == null || pontuacao > pontuacaoReserva
                        || pontuacao == pontuacaoReserva && candidato.getNome().compareToIgnoreCase(reserva.getNome()) < 0) {
                    reserva = candidato;
                    pontuacaoReserva = pontuacao;
                }
            }
            if (reserva != null && (cansado == null || titular.fp() < cansado.fp()
                    || titular.fp() == cansado.fp() && pontuacaoReserva > melhorPontuacao)) {
                cansado = titular;
                escolhido = reserva;
                melhorPontuacao = pontuacaoReserva;
            }
        }
        if (cansado == null || escolhido == null) return;

        // Match the same native API and event coordinates used by Brasfoot's substitution screen.
        A evento = jogo.a(lado, cansado, escolhido, a.dV.en(), a.dV.qj(), -1);
        if (evento != null) {
            evento.p(true);
            painel.revalidate();
            painel.repaint();
        }
    }

    private static boolean mesmaPosicaoELado(F titular, F reserva) {
        return titular.getPosicao() == reserva.getPosicao() && titular.getLado() == reserva.getLado();
    }

    private static boolean substituicaoManualAberta() {
        for (Window janela : Window.getWindows()) {
            if (janela.isVisible() && janela instanceof Dialog dialogo && dialogo.isModal()
                    && contemEditorDeSubstituicao(janela)) return true;
        }
        return false;
    }

    private static boolean contemEditorDeSubstituicao(Component componente) {
        if ("a.cD".equals(componente.getClass().getName())) return true;
        if (componente instanceof Container container) {
            for (Component filho : container.getComponents())
                if (contemEditorDeSubstituicao(filho)) return true;
        }
        return false;
    }
}
