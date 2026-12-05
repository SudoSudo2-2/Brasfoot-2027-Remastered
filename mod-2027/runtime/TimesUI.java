package brasil2027;

import best.ah;
import java.awt.*;
import java.lang.reflect.Field;
import java.util.*;
import java.text.Normalizer;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.tree.*;

final class TimesUI {
    private static final String OBSERVADA="brasfoot.procura.monitorada";
    private static volatile java.lang.ref.WeakReference<a.gx> telaProcura=new java.lang.ref.WeakReference<>(null);
    private static volatile java.lang.ref.WeakReference<best.F> jogadorSelecionadoProcura=new java.lang.ref.WeakReference<>(null);
    private static final String[] UF="AC AL AM AP BA CE DF ES GO MA MG MS MT PA PB PE PI PR RJ RN RO RR RS SC SE SP TO".split(" ");
    private static final String[] ESTADOS=("Acre|Alagoas|Amazonas|Amapá|Bahia|Ceará|Distrito Federal|Espírito Santo|Goiás|Maranhão|Minas Gerais|Mato Grosso do Sul|Mato Grosso|Pará|Paraíba|Pernambuco|Piauí|Paraná|Rio de Janeiro|Rio Grande do Norte|Rondônia|Roraima|Rio Grande do Sul|Santa Catarina|Sergipe|São Paulo|Tocantins").split("\\|");
    static void observarProcura(a.gx busca){
        try{
            JTable tabela=(JTable)campo(a.gx.class,"zj").get(busca);
            if(Boolean.TRUE.equals(tabela.getClientProperty(OBSERVADA)))return;
            tabela.putClientProperty(OBSERVADA,Boolean.TRUE);
            telaProcura=new java.lang.ref.WeakReference<>(busca);
            tabela.getSelectionModel().addListSelectionListener(e->{
                if(!e.getValueIsAdjusting()){
                    telaProcura=new java.lang.ref.WeakReference<>(busca);
                    jogadorSelecionadoProcura=new java.lang.ref.WeakReference<>(selecionado(busca));
                }
            });
        }catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}
    }

    static void abrir(JTree tree){
        if(!(SwingUtilities.getAncestorOfClass(a.iA.class,tree) instanceof a.iA))return;
        Window window=SwingUtilities.getWindowAncestor(tree);
        if(!(window instanceof JDialog)||!tree.isShowing())return;
        JDialog dialog=(JDialog)window;
        if(dialog.getRootPane().getClientProperty("catalogo")!=null)return;
        DefaultMutableTreeNode root=(DefaultMutableTreeNode)tree.getModel().getRoot();
        Map<String,java.util.List<DefaultMutableTreeNode>> groups=new LinkedHashMap<>();
        Map<String,Icon> icons=new HashMap<>();
        Enumeration nodes=root.depthFirstEnumeration();
        while(nodes.hasMoreElements()){
            DefaultMutableTreeNode n=(DefaultMutableTreeNode)nodes.nextElement();
            if(!(n.getUserObject() instanceof ah))continue;
            ah club=(ah)n.getUserObject();
            String group=n.getParent().toString();
            if(group.equalsIgnoreCase("Regionais") && club.getPais()==29){
                int state=club.getEstado();
                if(state>=0 && state<UF.length){group=ESTADOS[state];java.net.URL img=TimesUI.class.getResource("bandeiras/"+UF[state].toLowerCase(Locale.ROOT)+".png");if(img!=null&&!icons.containsKey(group))icons.put(group,new ImageIcon(img));}
            } else if(group.matches(".*[Ss]érie [ABCD]$")&&!icons.containsKey(group)){
                int div=group.charAt(group.length()-1)-'A'+1;
                ImageIcon trophy=new ImageIcon("trofeus/tr_nacional_BRA_d"+div+".png");
                if(trophy.getIconWidth()>0)icons.put(group,new ImageIcon(trophy.getImage().getScaledInstance(30,32,Image.SCALE_SMOOTH)));
            }
            groups.computeIfAbsent(group,k->new ArrayList<>()).add(n);
        }
        if(groups.isEmpty())return;
        dialog.getRootPane().putClientProperty("catalogo",true);
        Container original=dialog.getContentPane();
        CardLayout cards=new CardLayout();JPanel pages=new JPanel(cards);
        JPanel detail=new JPanel(new BorderLayout()),catalog=new JPanel(new BorderLayout(12,12));
        catalog.setBorder(BorderFactory.createEmptyBorder(14,14,14,14));
        JPanel cardsGrid=new JPanel(new GridLayout(0,4,8,8)), gridTop=new JPanel(new BorderLayout());
        gridTop.add(cardsGrid,BorderLayout.NORTH);
        JTextField search=new JTextField();
        search.setToolTipText("Pesquisar clubes da competição ou estado selecionado");
        search.getAccessibleContext().setAccessibleName("Pesquisar clube no grupo selecionado");
        JCheckBox todosClubes=new JCheckBox("Todos os clubes");
        todosClubes.setToolTipText("Marque para pesquisar também em outras séries, estados e clubes internacionais.");
        JPanel searchBar=new JPanel(new BorderLayout(8,0));
        searchBar.add(new JLabel("Pesquisar clube"),BorderLayout.WEST);
        searchBar.add(search,BorderLayout.CENTER);
        searchBar.add(todosClubes,BorderLayout.EAST);
        JList<String> leagues=new JList<>(groups.keySet().toArray(new String[0]));
        leagues.setFixedCellHeight(43);
        leagues.setCellRenderer(new DefaultListCellRenderer(){
            public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){
                super.getListCellRendererComponent(l,v,i,s,f);setIcon(icons.get(v));setIconTextGap(9);return this;
            }
        });
        JLabel heading=new JLabel();heading.setFont(heading.getFont().deriveFont(Font.BOLD,20f));
        Runnable exibirClubes=()->{
            String termo=normalizar(search.getText().trim());
            java.util.List<DefaultMutableTreeNode> clubs=new ArrayList<>();
            String name=leagues.getSelectedValue();
            if(name==null)return;
            java.util.List<DefaultMutableTreeNode> base=groups.get(name);
            if(todosClubes.isSelected()){
                base=new ArrayList<>();
                Set<ah> incluidos=Collections.newSetFromMap(new IdentityHashMap<>());
                for(java.util.List<DefaultMutableTreeNode> grupo:groups.values())
                    for(DefaultMutableTreeNode node:grupo){
                        ah clube=(ah)node.getUserObject();
                        if(incluidos.add(clube))base.add(node);
                    }
            }
            int total=base.size();
            for(DefaultMutableTreeNode node:base){
                ah clube=(ah)node.getUserObject();
                if(termo.isEmpty()||normalizar(clube.getNome()).contains(termo))clubs.add(node);
            }
            heading.setText(todosClubes.isSelected()?"Todos os clubes   ·   "+clubs.size()+" resultados":
                name+"   ·   "+(termo.isEmpty()?total:clubs.size()+" de "+total)+" clubes");
            cardsGrid.removeAll();
            for(DefaultMutableTreeNode n:clubs){
                ah t=(ah)n.getUserObject();JButton tile=new JButton(t.getNome(),t.x(42,42));
                tile.setVerticalTextPosition(SwingConstants.BOTTOM);tile.setHorizontalTextPosition(SwingConstants.CENTER);
                tile.setPreferredSize(new Dimension(128,84));tile.setToolTipText(t.getNome());
                tile.putClientProperty("clube",t);
                tile.addActionListener(ev->{tree.clearSelection();tree.setSelectionPath(new TreePath(n.getPath()));cards.show(pages,"clube");});
                cardsGrid.add(tile);
            }
            cardsGrid.revalidate();cardsGrid.repaint();
        };
        leagues.addListSelectionListener(e->{if(!e.getValueIsAdjusting())exibirClubes.run();});
        search.getDocument().addDocumentListener(new DocumentListener(){
            public void insertUpdate(DocumentEvent e){exibirClubes.run();}
            public void removeUpdate(DocumentEvent e){exibirClubes.run();}
            public void changedUpdate(DocumentEvent e){exibirClubes.run();}
        });
        todosClubes.addActionListener(e->exibirClubes.run());
        JScrollPane side=new JScrollPane(leagues);side.setPreferredSize(new Dimension(200,300));
        JPanel catalogHead=new JPanel(new BorderLayout(8,8));
        catalogHead.add(heading,BorderLayout.NORTH);catalogHead.add(searchBar,BorderLayout.SOUTH);
        catalog.add(catalogHead,BorderLayout.NORTH);catalog.add(side,BorderLayout.WEST);catalog.add(new JScrollPane(gridTop));
        JButton back=new JButton("‹  Voltar aos times");back.addActionListener(e->cards.show(pages,"times"));
        JScrollPane old=(JScrollPane)SwingUtilities.getAncestorOfClass(JScrollPane.class,tree);
        dialog.setContentPane(pages);detail.add(original);detail.add(back,BorderLayout.NORTH);
        if(old!=null)old.setVisible(false);
        pages.add(catalog,"times");pages.add(detail,"clube");leagues.setSelectedIndex(0);
        cards.show(pages,"times");dialog.validate();dialog.repaint();
        EventQueue.invokeLater(()->abrirJogadorSelecionado(tree,groups,leagues,cardsGrid,pages,cards));
    }

    private static void abrirJogadorSelecionado(JTree tree,
            Map<String,java.util.List<DefaultMutableTreeNode>> grupos,JList<String> ligas,
            JPanel grade,JPanel paginas,CardLayout cards){
        Component raiz=SwingUtilities.getAncestorOfClass(a.iA.class,tree);
        if(!(raiz instanceof a.iA))return;
        a.iA times=(a.iA)raiz;
        best.ah clubeAtual;
        try{clubeAtual=(best.ah)campo(a.iA.class,"uk").get(times);}
        catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}
        best.F jogador=jogadorPesquisado(clubeAtual);
        if(jogador==null||jogador.fg()==null)return;
        DefaultMutableTreeNode clube=null;
        String grupoSelecionado=null;
        for(Map.Entry<String,java.util.List<DefaultMutableTreeNode>> grupo:grupos.entrySet()){
            for(DefaultMutableTreeNode node:grupo.getValue())if(node.getUserObject()==jogador.fg()){
                clube=node;grupoSelecionado=grupo.getKey();break;
            }
            if(clube!=null)break;
        }
        if(clube==null)return;
        ligas.setSelectedValue(grupoSelecionado,true);
        DefaultMutableTreeNode destino=clube;
        tree.clearSelection();
        tree.setSelectionPath(new TreePath(destino.getPath()));
        for(Component item:grade.getComponents())
            if(item instanceof JButton && ((JButton)item).getClientProperty("clube")==jogador.fg()){
                ((JButton)item).doClick();
                break;
            }
        times.F(jogador.fg());
        try{
            java.util.List<?> jogadores=(java.util.List<?>)campo(a.iA.class,"uK").get(times);
            JTable lista=(JTable)campo(a.iA.class,"zj").get(times);
            for(int i=0;i<jogadores.size();i++)if(jogadores.get(i)==jogador){
                int linha=lista.convertRowIndexToView(i);
                if(linha>=0){
                    lista.setRowSelectionInterval(linha,linha);
                    lista.scrollRectToVisible(lista.getCellRect(linha,0,true));
                    times.s(jogador);
                    cards.show(paginas,"clube");
                    return;
                }
            }
            times.s(jogador);
        }catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}
    }

    private static best.F jogadorPesquisado(best.ah clube){
        if(clube==null)return null;
        a.gx procura=telaProcura.get();
        if(procura!=null && procura.isShowing()){
            best.F selecionado=selecionado(procura);
            if(selecionado!=null && selecionado.fg()==clube)return selecionado;
            best.F anterior=jogadorSelecionadoProcura.get();
            if(anterior!=null && anterior.fg()==clube)return anterior;
        }
        for(Window janela:Window.getWindows()){
            if(!janela.isShowing())continue;
            best.F jogador=procurado(janela,clube);
            if(jogador!=null)return jogador;
        }
        return null;
    }

    private static best.F selecionado(a.gx busca){
        try{
            JTable tabela=(JTable)campo(a.gx.class,"zj").get(busca);
            int linha=tabela.getSelectedRow();
            if(linha<0)return null;
            int indice=tabela.convertRowIndexToModel(linha);
            java.util.List<?> jogadores=(java.util.List<?>)campo(a.gx.class,"uK").get(busca);
            return indice>=0&&indice<jogadores.size()&&jogadores.get(indice) instanceof best.F?
                (best.F)jogadores.get(indice):null;
        }catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}
    }

    private static best.F procurado(Container raiz,best.ah clube){
        if(raiz instanceof a.gx){
            try{
                JTable tabela=(JTable)campo(a.gx.class,"zj").get(raiz);
                int linha=tabela.getSelectedRow();
                if(linha>=0){
                    java.util.List<?> jogadores=(java.util.List<?>)campo(a.gx.class,"uK").get(raiz);
                    int indice=tabela.convertRowIndexToModel(linha);
                    if(indice>=0&&indice<jogadores.size()&&jogadores.get(indice) instanceof best.F){
                        best.F jogador=(best.F)jogadores.get(indice);
                        if(jogador.fg()==clube)return jogador;
                    }
                }
            }catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}
        }
        for(Component filho:raiz.getComponents())if(filho instanceof Container){
            best.F jogador=procurado((Container)filho,clube);
            if(jogador!=null)return jogador;
        }
        return null;
    }

    private static String normalizar(String texto){
        return Normalizer.normalize(texto,Normalizer.Form.NFD)
            .replaceAll("\\p{M}+","").toLowerCase(Locale.ROOT);
    }

    private static Field campo(Class<?> tipo,String nome)throws ReflectiveOperationException{
        Field campo=tipo.getDeclaredField(nome);
        campo.setAccessible(true);
        return campo;
    }
}
