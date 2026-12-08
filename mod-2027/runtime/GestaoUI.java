package brasil2027;

import a.eg;
import best.ah;
import best.F;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.lang.reflect.Field;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Extends the club toolbar when Brasfoot refreshes its date and current club. */
public final class GestaoUI {
    private GestaoUI() {}

    public static void data(JLabel date, String text) {
        date.setText(text);
        // qv() precedes mH(), which attaches the original stadium action.
        SwingUtilities.invokeLater(() -> atualizarBarra(date));
    }

    private static void atualizarBarra(JLabel date) {
        if (!(date.getParent() instanceof JToolBar)) return;
        JToolBar bar = (JToolBar)date.getParent();
        eg panel = (eg)SwingUtilities.getAncestorOfClass(eg.class, bar);
        if (panel == null || panel.qp() == null) return;
        EstadiosCarreira.migrar(c.a.SR);
        TemaPreto.opcoes(panel);
        redirecionarSaldo(panel);
        ocultarFinancasNativas(bar);
        JButton stadium = null, youth = null;
        for (Component item : bar.getComponents()) {
            if (!(item instanceof JButton)) continue;
            JButton button = (JButton)item;
            if ("Estádio".equals(button.getText()) || button.getClientProperty("brasfoot.estadio") != null)
                stadium = button;
            if ("Juniores".equals(button.getText()) || button.getClientProperty("brasfoot.juniores") != null)
                youth = button;
        }
        if (youth != null) {
            youth.putClientProperty("brasfoot.juniores", true);
            JunioresUI.configurar(youth, panel.qp());
        }
        if (stadium != null && stadium.getClientProperty("brasfoot.estadio") == null) {
            final JButton original = stadium;
            ActionListener[] actions = stadium.getActionListeners();
            for (ActionListener listener : actions) stadium.removeActionListener(listener);
            stadium.putClientProperty("brasfoot.estadio", true);
            stadium.setText("Instalações");
            stadium.addActionListener(click -> abrir(panel, true, () -> {
                for (ActionListener listener : actions) listener.actionPerformed(
                    new ActionEvent(original, ActionEvent.ACTION_PERFORMED, "Estádio"));
            }));
        }
        JButton inbox = (JButton)date.getClientProperty("brasfoot.mensagens");
        if (inbox == null) {
            inbox = new JButton("Mensagens", new ImageIcon(GestaoUI.class.getResource("/aicons/messageicon.png")));
            inbox.setForeground(date.getForeground());
            inbox.setFocusable(false);
            inbox.setBorderPainted(false);
            inbox.setContentAreaFilled(false);
            inbox.setHorizontalTextPosition(SwingConstants.CENTER);
            inbox.setVerticalTextPosition(SwingConstants.BOTTOM);
            inbox.addActionListener(click -> abrir(panel, false, null));
            date.putClientProperty("brasfoot.mensagens", inbox);
            bar.add(inbox, bar.getComponentZOrder(date));
            bar.revalidate();
        }
        inbox.setVisible(stadium == null || stadium.isVisible());
        AgendaUI.botao(bar,date,panel,"Renovações",inbox.isVisible());
        AgendaUI.botao(bar,date,panel,"Calendário",inbox.isVisible());
        FinancasUI.botao(bar,date,panel,inbox.isVisible());
        if (inbox.isVisible()) inbox.setText(Gestao.consultar(panel.qp()).isEmpty() ? "Mensagens" : "Mensagens •");
        organizarBarra(bar,date);
    }

    private static void ocultarFinancasNativas(JToolBar bar) {
        for (Component item : bar.getComponents()) if (item instanceof JButton button
                && button.getClientProperty("brasfoot.financas") == null && button.getText() != null) {
            String nome = java.text.Normalizer.normalize(button.getText().trim(), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(java.util.Locale.ROOT);
            if (nome.equals("financas") || nome.equals("financeiro") || nome.equals("finance")) button.setVisible(false);
        }
    }

    private static void redirecionarSaldo(eg painel) {
        try {
            Field campo = eg.class.getDeclaredField("Iw");
            campo.setAccessible(true);
            JLabel saldo = (JLabel)campo.get(painel);
            if (saldo == null || Boolean.TRUE.equals(saldo.getClientProperty("brasfoot.financas.patch"))) return;
            for (MouseListener listener : saldo.getMouseListeners()) saldo.removeMouseListener(listener);
            saldo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            saldo.setToolTipText("Abrir as finanças do patch");
            saldo.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent evento) {
                    if (SwingUtilities.isLeftMouseButton(evento) && painel.qp() != null)
                        new FinancasUI(painel).abrir();
                }
            });
            saldo.putClientProperty("brasfoot.financas.patch", Boolean.TRUE);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Atalho nativo do caixa indisponível", ex);
        }
    }

    private static void organizarBarra(JToolBar bar, JLabel data) {
        Dimension aba = new Dimension(68, 60);
        for (Component item : bar.getComponents()) if (item instanceof JButton button) {
            button.setPreferredSize(aba);
            button.setMinimumSize(aba);
            button.setMaximumSize(aba);
            button.setHorizontalAlignment(SwingConstants.CENTER);
            button.setHorizontalTextPosition(SwingConstants.CENTER);
            button.setVerticalTextPosition(SwingConstants.BOTTOM);
            button.setIconTextGap(2);
            button.setMargin(new Insets(1, 1, 1, 1));
            button.setFont(button.getFont().deriveFont(Font.BOLD, 11f));
            if (button.getIcon() instanceof ImageIcon icone && icone.getIconWidth() > 0
                    && !Boolean.TRUE.equals(button.getClientProperty("brasfoot.icone.uniforme"))) {
                button.setIcon(new ImageIcon(icone.getImage().getScaledInstance(28, 28, java.awt.Image.SCALE_SMOOTH)));
                button.putClientProperty("brasfoot.icone.uniforme", Boolean.TRUE);
            }
        }
        int larguraData = Math.max(86, data.getPreferredSize().width);
        Dimension dataUniforme = new Dimension(larguraData, 60);
        data.setPreferredSize(dataUniforme);
        data.setMinimumSize(dataUniforme);
        data.setMaximumSize(dataUniforme);
        data.setHorizontalAlignment(SwingConstants.CENTER);
        data.setVerticalAlignment(SwingConstants.CENTER);
        bar.revalidate();
        bar.repaint();
    }

    static void atualizarCaixa(eg painel) {
        try {
            java.lang.reflect.Method atualizar = eg.class.getDeclaredMethod("qx");
            atualizar.setAccessible(true);
            atualizar.invoke(painel);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static void abrir(eg panel, boolean facilities, Runnable nativeStadium) {
        ah club = panel.qp();
        if (club == null) return;
        Window window = SwingUtilities.getWindowAncestor(panel);
        String title = facilities ? "Instalações" : "Mensagens";
        JDialog dialog = new JDialog(window, title, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel body = new JPanel(new BorderLayout(5, 6));
        body.setBorder(new EmptyBorder(8,8,8,8));
        JLabel header = new JLabel(title + "   ·   " + club.getNome());
        header.setOpaque(true);
        header.setBackground(club.kB());
        header.setForeground(club.kC());
        header.setBorder(new EmptyBorder(5,8,5,8));
        JLabel saldo = new JLabel("Caixa: " + best.C.c(club.kb()));
        header.setLayout(new BorderLayout());
        saldo.setForeground(header.getForeground());
        header.add(saldo, BorderLayout.EAST);
        body.add(header, BorderLayout.NORTH);

        DefaultListModel<String> model = new DefaultListModel<String>();
        JList<String> items = new JList<String>(model);
        items.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JTextArea details = new JTextArea(4,36);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setFont(items.getFont());
        details.setBorder(new EmptyBorder(4,6,4,6));
        JPanel center = new JPanel(new BorderLayout(0,4));
        center.add(new JScrollPane(items),BorderLayout.CENTER);
        center.add(new JScrollPane(details),BorderLayout.SOUTH);
        JTabbedPane tabs = new JTabbedPane();
        if (facilities) {
            tabs.addTab("Instalações", ProfissionalUI.centros(club, () -> { atualizarCaixa(panel); saldo.setText("Caixa: " + best.C.c(club.kb())); }));
            tabs.addTab("Treinamento", ProfissionalUI.rotina(club));
            body.add(tabs, BorderLayout.CENTER);
        }
        else {
            tabs.addTab("Caixa de entrada", center);
            tabs.addTab("Atividades do elenco",AgendaUI.acoes(club));
            DefaultListModel<String> contratos=new DefaultListModel<>();
            AgendaClube.Estado agenda=AgendaClube.estado(club);
            for(Object membro:club.kc()) {
                F jogador=(F)membro;
                String retorno=agenda.negociacoes.get(jogador);
                if(retorno!=null) contratos.addElement(jogador.getNome()+" — "+retorno);
            }
            if(!contratos.isEmpty()) tabs.addTab("Respostas de contratos",new JScrollPane(new JList<>(contratos)));
            body.add(tabs, BorderLayout.CENTER);
        }
        DefaultListModel<String> confidence = new DefaultListModel<String>();
        if (!facilities) tabs.addTab("Confiança do elenco", new JScrollPane(new JList<String>(confidence)));

        JButton yes = new JButton(facilities ? "Investir" : "Aceitar pedido");
        JButton no = new JButton("Recusar pedido");
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT,4,0));
        if (nativeStadium != null) {
            JButton stadium = new JButton("Administrar estádio");
            stadium.addActionListener(event -> { dialog.dispose(); nativeStadium.run(); });
            footer.add(stadium);
        }
        if (!facilities) footer.add(yes);
        if (!facilities) footer.add(no);
        JButton close = new JButton("Fechar");
        close.addActionListener(event -> dialog.dispose());
        footer.add(close);
        body.add(footer, BorderLayout.SOUTH);
        tabs.addChangeListener(event -> {
            yes.setVisible(tabs.getSelectedIndex() == 0);
            no.setVisible(tabs.getSelectedIndex() == 0);
        });
        items.addListSelectionListener(event -> {
            boolean selected = items.getSelectedIndex() >= 0;
            yes.setEnabled(selected);
            no.setEnabled(selected);
            if (selected) {
                details.setText(items.getSelectedValue());
                details.setCaretPosition(0);
            }
        });
        Runnable refresh = () -> {
            int old = Math.max(0,items.getSelectedIndex());
            model.clear();
            if (!facilities) {
                confidence.clear();
                for (Object member : club.kc()) {
                    F player = (F)member;
                    confidence.addElement(String.format("%3d%%   %s", Gestao.confianca(player), player.getNome()));
                }
            }
            String rows = facilities ? Gestao.instalacoes(club) : Gestao.consultar(club);
            if (rows != null && !rows.trim().isEmpty())
                for (String row : rows.split("\\r?\\n")) model.addElement(row);
            if (!model.isEmpty()) items.setSelectedIndex(Math.min(old, model.size()-1));
            else {
                details.setText(facilities ? "Nenhuma melhoria disponível." : "Nenhuma mensagem pendente.");
                yes.setEnabled(false);
                no.setEnabled(false);
            }
        };
        ActionListener choose = event -> {
            int index = items.getSelectedIndex();
            if (index < 0) return;
            long antes = club.kb();
            boolean ok = facilities ? Gestao.investir(club,index)
                                    : Gestao.responder(club,index,event.getSource()==yes);
            if (!ok) JOptionPane.showMessageDialog(dialog,
                "A operação não foi concluída. Confira o saldo e a disponibilidade.",
                title, JOptionPane.INFORMATION_MESSAGE);
            refresh.run();
            if (ok && club.kb() != antes) {
                atualizarCaixa(panel);
                saldo.setText("Caixa: " + best.C.c(club.kb()));
                if (facilities) details.setText("Investimento realizado: " + best.C.c(antes - club.kb())
                    + "\nSaldo anterior: " + best.C.c(antes) + "    Saldo atual: " + best.C.c(club.kb()));
            }
        };
        yes.addActionListener(choose);
        no.addActionListener(choose);
        refresh.run();
        dialog.setContentPane(body);
        dialog.setSize(facilities ? 790 : 560, facilities ? 460 : 340);
        dialog.setLocationRelativeTo(panel);
        dialog.setVisible(true);
    }
}
