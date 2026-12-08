package brasil2027;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.TableCellRenderer;

public final class TemaPreto {
    private static final Color FUNDO=new Color(23,19,34);
    private static final Color SUPERFICIE=new Color(39,33,53);
    private static final Color TEXTO=new Color(235,237,241);
    private static final Color SELECAO=new Color(19,58,94);
    private static final Color LINHA=new Color(55,59,67);

    private static final java.util.prefs.Preferences CONFIG=java.util.prefs.Preferences.userNodeForPackage(TemaPreto.class);
    private static final String CHAVE="temaPreto";

    private TemaPreto() {}

    static void opcoes(a.eg painel) {
        AutoSubstituicao.observar(painel);
        try {
            java.lang.reflect.Field campo=a.eg.class.getDeclaredField("Hx");
            campo.setAccessible(true);
            JPopupMenu menu=(JPopupMenu)campo.get(painel);
            if(menu==null || Boolean.TRUE.equals(menu.getClientProperty(CHAVE)))return;
            menu.putClientProperty(CHAVE,Boolean.TRUE);
            menu.addSeparator();
            JCheckBoxMenuItem escuro=new JCheckBoxMenuItem("Tema preto",CONFIG.getBoolean(CHAVE,true));
            escuro.addActionListener(e->{
                CONFIG.putBoolean(CHAVE,escuro.isSelected());
                JOptionPane.showMessageDialog(painel,"A preferência foi salva. Reabra o Brasfoot para aplicar o tema.");
            });
            menu.add(escuro);
            AutoSubstituicao.adicionarOpcao(menu);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Menu Opções indisponível",e);
        }
    }

    public static void main(String[] args) {
        Apresentacao.instalar();
        Toolkit.getDefaultToolkit().addAWTEventListener(event->{
            if(event instanceof HierarchyEvent && event.getSource() instanceof JTree &&
                    (((HierarchyEvent)event).getChangeFlags() & HierarchyEvent.SHOWING_CHANGED)!=0 && ((JTree)event.getSource()).isShowing())
                EventQueue.invokeLater(()->TimesUI.abrir((JTree)event.getSource()));
            if(event instanceof WindowEvent && event.getID()==WindowEvent.WINDOW_OPENED)
                EventQueue.invokeLater(()->catalogos(((WindowEvent)event).getWindow()));
        },AWTEvent.WINDOW_EVENT_MASK|AWTEvent.HIERARCHY_EVENT_MASK);
        if(CONFIG.getBoolean(CHAVE,true))instalar();
        best.h2.main(args);
    }

    private static void catalogos(Component c){
        if(c instanceof a.gx)TimesUI.observarProcura((a.gx)c);
        if(c instanceof JTree){TimesUI.abrir((JTree)c);return;}
        if(c instanceof Container)for(Component child:((Container)c).getComponents())catalogos(child);
    }
    private static Icon icone(String texto){
        String nome=texto.toLowerCase(java.util.Locale.ROOT);
        String arquivo=nome.contains("calend")?"calendarsmall":nome.contains("mensag")?"messageicon":
            nome.contains("procur")?"icon_search":nome.contains("instala")?"build":
            nome.contains("escala")?"campo":nome.contains("junior")||nome.contains("júnior")||nome.contains("avalia")?"ic_small_player":
            nome.contains("elenco")?"escudo":nome.contains("trofé")?"icontrophy":null;
        java.net.URL r=arquivo==null?null:TemaPreto.class.getResource("/aicons/"+arquivo+".png");
        return r==null?null:new ImageIcon(new ImageIcon(r).getImage().getScaledInstance(16,16,Image.SCALE_SMOOTH));
    }
    static void instalar() {
        for(String tipo:new String[]{"Panel","Viewport","ScrollPane","OptionPane","SplitPane","TabbedPane",
                "Table","List","Tree","TextArea","TextField","FormattedTextField","PasswordField","EditorPane","TextPane",
                "ComboBox","Button","ToggleButton","CheckBox","RadioButton","Menu","MenuItem","PopupMenu","ProgressBar",
                "ToolBar","Label","TableHeader","ToolTip","CheckBoxMenuItem"}) {
            UIManager.put(tipo+".background",tipo.equals("Table")?FUNDO:SUPERFICIE);
            UIManager.put(tipo+".foreground",TEXTO);
            UIManager.put(tipo+".selectionBackground",SELECAO);
            UIManager.put(tipo+".selectionForeground",TEXTO);
            UIManager.put(tipo+".caretForeground",TEXTO);
        }
        UIManager.put("Table.gridColor",LINHA);
        UIManager.put("TabbedPane.selected",SELECAO);
        UIManager.put("TitledBorder.titleColor",TEXTO);
        Toolkit.getDefaultToolkit().addAWTEventListener(event->{
            if(event instanceof WindowEvent && event.getID()==WindowEvent.WINDOW_OPENED)
                aplicar(((WindowEvent)event).getWindow());
            if(event instanceof ContainerEvent && event.getID()==ContainerEvent.COMPONENT_ADDED)
                EventQueue.invokeLater(()->aplicar(((ContainerEvent)event).getChild()));
        },AWTEvent.WINDOW_EVENT_MASK|AWTEvent.CONTAINER_EVENT_MASK);
    }

    private static boolean claro(Color cor) {
        if(cor==null || cor.getAlpha()==0)return false;
        int max=Math.max(cor.getRed(),Math.max(cor.getGreen(),cor.getBlue()));
        int min=Math.min(cor.getRed(),Math.min(cor.getGreen(),cor.getBlue()));
        return min>=185 && max-min<=28;
    }

    private static double luz(Color cor) {
        return .2126*canal(cor.getRed())+.7152*canal(cor.getGreen())+.0722*canal(cor.getBlue());
    }

    private static double canal(int valor) {
        double n=valor/255.0;
        return n<=.04045?n/12.92:Math.pow((n+.055)/1.055,2.4);
    }

    private static void texto(Component c,Color fundo) {
        Color frente=c.getForeground();
        if(frente==null || fundo==null || luz(fundo)>.27)return;
        double a=luz(frente),b=luz(fundo);
        if((Math.max(a,b)+.05)/(Math.min(a,b)+.05)<4.5)c.setForeground(TEXTO);
    }

    private static void contraste(Component c) {
        if(claro(c.getBackground()))
            c.setBackground(c instanceof JTable || c instanceof JViewport?FUNDO:SUPERFICIE);
        Color fundo=c.getBackground();
        if(c instanceof JComponent && !((JComponent)c).isOpaque() && c.getParent()!=null)
            fundo=c.getParent().getBackground();
        texto(c,fundo);
    }

    private static void aplicar(Component c) {
        if(c instanceof CellRendererPane || SwingUtilities.getAncestorOfClass(CellRendererPane.class,c)!=null)return;
        if(c instanceof JPanel || c instanceof JTable || c instanceof JViewport || c instanceof JScrollPane
                || c instanceof JList || c instanceof javax.swing.text.JTextComponent || c instanceof JTree
                || c instanceof javax.swing.table.JTableHeader || c instanceof JTabbedPane || c instanceof JComboBox)
            contraste(c);
        if(c instanceof JLabel || c instanceof AbstractButton)contraste(c);
        if(c instanceof javax.swing.text.JTextComponent) {
            javax.swing.text.JTextComponent campo=(javax.swing.text.JTextComponent)c;
            campo.setCaretColor(TEXTO);
            campo.setSelectedTextColor(TEXTO);
            campo.setDisabledTextColor(new Color(175,181,192));
        }
        if(c instanceof JLabel && SwingUtilities.getAncestorOfClass(a.bz.class,c)!=null){
            JLabel label=(JLabel)c;
            if("Banco de reservas".equalsIgnoreCase(label.getText())||"Jogadores disponíveis".equalsIgnoreCase(label.getText())){
                label.setOpaque(true);label.setBackground(new Color(28,65,70));label.setForeground(Color.WHITE);
                label.setFont(label.getFont().deriveFont(Font.BOLD));label.setBorder(BorderFactory.createEmptyBorder(1,8,1,0));
            }
        }
        if(c instanceof JTable && SwingUtilities.getAncestorOfClass(a.bn.class,c)!=null){
            JTable mensagens=(JTable)c;mensagens.setRowHeight(Math.max(27,mensagens.getRowHeight()));
            mensagens.setShowVerticalLines(false);
        }
        if(c instanceof javax.swing.table.JTableHeader){
            c.setBackground(new Color(32,62,76));c.setForeground(Color.WHITE);c.setFont(c.getFont().deriveFont(Font.BOLD));
        }
        if(c instanceof JButton){
            JButton b=(JButton)c;
            if(b.getIcon()==null && b.getText()!=null && b.getClientProperty("iconeMod")==null){
                b.putClientProperty("iconeMod",true);Icon i=icone(b.getText());if(i!=null)b.setIcon(i);
            }
        }
        if(c instanceof JTabbedPane){
            JTabbedPane tabs=(JTabbedPane)c;
            for(int i=0;i<tabs.getTabCount();i++)if(tabs.getIconAt(i)==null && tabs.getTitleAt(i)!=null)tabs.setIconAt(i,icone(tabs.getTitleAt(i)));
        }
        if(c instanceof JTree && ((JTree)c).getCellRenderer() instanceof javax.swing.tree.DefaultTreeCellRenderer){
            javax.swing.tree.DefaultTreeCellRenderer r=(javax.swing.tree.DefaultTreeCellRenderer)((JTree)c).getCellRenderer();
            r.setBackgroundNonSelectionColor(SUPERFICIE);r.setTextNonSelectionColor(TEXTO);
            r.setBackgroundSelectionColor(SELECAO);r.setTextSelectionColor(Color.WHITE);
        }
        if(c instanceof JList)escurecerLista((JList<?>)c);
        if(c instanceof JProgressBar) barra((JProgressBar)c);
        if(c instanceof JTable) {
            JTable tabela=(JTable)c;
            if(!Boolean.TRUE.equals(tabela.getClientProperty(CHAVE))){
                tabela.putClientProperty(CHAVE,Boolean.TRUE);
                tabela.getColumnModel().addColumnModelListener(new javax.swing.event.TableColumnModelListener(){
                    public void columnAdded(javax.swing.event.TableColumnModelEvent e){
                        EventQueue.invokeLater(()->colunas(tabela));
                    }
                    public void columnRemoved(javax.swing.event.TableColumnModelEvent e){}
                    public void columnMoved(javax.swing.event.TableColumnModelEvent e){}
                    public void columnMarginChanged(javax.swing.event.ChangeEvent e){}
                    public void columnSelectionChanged(javax.swing.event.ListSelectionEvent e){}
                });
            }
            colunas(tabela);
            tabela.setGridColor(LINHA);
        }
        if(c instanceof Container)
            for(Component child:((Container)c).getComponents())aplicar(child);
    }
    private static void barra(JProgressBar barra) {
        if(!Boolean.TRUE.equals(barra.getClientProperty(CHAVE))){
            barra.putClientProperty(CHAVE,Boolean.TRUE);
            barra.setUI(new javax.swing.plaf.basic.BasicProgressBarUI(){
                protected Color getSelectionForeground(){return TEXTO;}
                protected Color getSelectionBackground(){return TEXTO;}
            });
            barra.setBorder(BorderFactory.createLineBorder(LINHA));
        }
        barra.setBackground(SUPERFICIE);
        barra.setForeground(new Color(32,101,82));
    }

    static void colunas(JTable tabela) {
        for(int i=0;i<tabela.getColumnCount();i++){
            javax.swing.table.TableColumn coluna=tabela.getColumnModel().getColumn(i);
            TableCellRenderer original=coluna.getCellRenderer();
            if(!(original instanceof CelulaEscura))coluna.setCellRenderer(new CelulaEscura(original));
        }
    }

    private static final class CelulaEscura implements TableCellRenderer {
        private final TableCellRenderer original;
        CelulaEscura(TableCellRenderer original){this.original=original;}
        public Component getTableCellRendererComponent(JTable tabela,Object valor,boolean selecionada,
                boolean foco,int linha,int coluna){
            TableCellRenderer delegate=original==null?tabela.getDefaultRenderer(tabela.getColumnClass(coluna)):original;
            Component celula=delegate.getTableCellRendererComponent(tabela,valor,selecionada,foco,linha,coluna);
            if(celula instanceof JProgressBar){barra((JProgressBar)celula);return celula;}
            if(selecionada)celula.setBackground(SELECAO);
            else celula.setBackground(linha%2==0?SUPERFICIE:new Color(47,41,62));
            if(celula instanceof JLabel)((JLabel)celula).setOpaque(true);
            texto(celula,celula.getBackground());
            if(celula instanceof JLabel){
                JLabel label=(JLabel)celula;
                String text=label.getText();
                if(text!=null && text.startsWith("<html") && luz(celula.getBackground())<=.27)
                    label.setText(text.replaceAll("(?i)(color\\s*[:=]\\s*['\" ]?)(black|#000000|#000)(?![0-9a-f])","$1#ebedf1"));
            }
            return celula;
        }
    }

    private static <E> void escurecerLista(JList<E> lista) {
        if(Boolean.TRUE.equals(lista.getClientProperty(CHAVE)))return;
        ListCellRenderer<? super E> original=lista.getCellRenderer();
        if(original==null)return;
        lista.putClientProperty(CHAVE,Boolean.TRUE);
        lista.setCellRenderer((l,v,i,selected,focus)->{
            Component celula=original.getListCellRendererComponent(l,v,i,selected,focus);
            contraste(celula);
            if(selected){celula.setBackground(SELECAO);celula.setForeground(TEXTO);}
            return celula;
        });
    }
}
