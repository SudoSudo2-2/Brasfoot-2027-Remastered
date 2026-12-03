package brasil2027;

import best.ah;
import est.InfoArquivoSalvoType;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

public final class CarreiraRemaster {
    private static final Color FUNDO=new Color(25,19,39), CARTAO=new Color(43,35,61), BORDA=new Color(77,63,101),
        ATIVO=new Color(84,54,131), CLARO=new Color(245,240,255), SUAVE=new Color(204,190,226), OURO=new Color(239,208,138);
    private static final String MARCA="remastered.carreira";
    private static final String[] UF="AC AL AM AP BA CE DF ES GO MA MG MS MT PA PB PE PI PR RJ RN RO RR RS SC SE SP TO".split(" ");
    private static final String[] ESTADOS=("Acre|Alagoas|Amazonas|Amapá|Bahia|Ceará|Distrito Federal|Espírito Santo|Goiás|Maranhão|Minas Gerais|Mato Grosso do Sul|Mato Grosso|Pará|Paraíba|Pernambuco|Piauí|Paraná|Rio de Janeiro|Rio Grande do Norte|Rondônia|Roraima|Rio Grande do Sul|Santa Catarina|Sergipe|São Paulo|Tocantins").split("\\|");
    private CarreiraRemaster(){}

    public static void observar(Component c){
        if(!(c instanceof a.hU || c instanceof a.bV || c instanceof a.dN))return;
        JPanel p=(JPanel)c;
        if(p.getClientProperty(MARCA)!=null)return;
        p.putClientProperty(MARCA,Boolean.TRUE);
        EventQueue.invokeLater(()->{
            if(p instanceof a.hU)configuracao((a.hU)p);
            else if(p instanceof a.bV)new Escolha((a.bV)p);
            else salvos((a.dN)p);
            p.revalidate();p.repaint();
        });
    }

    private static Field campo(Object dono,String nome){
        try{Field f=dono.getClass().getDeclaredField(nome);f.setAccessible(true);return f;}
        catch(ReflectiveOperationException ex){throw new IllegalStateException(nome,ex);}
    }
    private static <T> T ler(Object dono,String nome,Class<T> tipo){
        try{return tipo.cast(campo(dono,nome).get(dono));}
        catch(IllegalAccessException ex){throw new IllegalStateException(nome,ex);}
    }
    private static JComponent item(Object dono,String nome){return ler(dono,nome,JComponent.class);}
    private static JLabel texto(String str,int tamanho,Color cor){
        JLabel l=new JLabel(str);l.setForeground(cor);l.setFont(new Font("Dialog",Font.BOLD,tamanho));return l;
    }
    private static JPanel liso(LayoutManager layout){JPanel p=new JPanel(layout);p.setOpaque(false);return p;}
    private static JPanel caixa(String titulo){
        JPanel p=new JPanel(new BorderLayout(5,6));p.setBackground(CARTAO);
        p.setBorder(new CompoundBorder(BorderFactory.createLineBorder(BORDA),BorderFactory.createEmptyBorder(8,10,8,10)));
        if(titulo!=null)p.add(texto(titulo,14,CLARO),BorderLayout.NORTH);
        return p;
    }
    private static JPanel linha(Component... itens){
        JPanel p=liso(new FlowLayout(FlowLayout.LEADING,5,2));
        for(Component c:itens){if(c instanceof JCheckBox||c instanceof JRadioButton){((AbstractButton)c).setOpaque(false);c.setForeground(CLARO);}p.add(c);}
        return p;
    }
    private static JPanel coluna(Component... itens){
        JPanel p=liso(new GridLayout(0,1,2,2));for(Component c:itens)p.add(c);return p;
    }
    private static void inicio(JPanel p,String titulo){
        p.removeAll();p.setLayout(new BorderLayout(8,8));p.setBackground(FUNDO);
        p.setBorder(BorderFactory.createEmptyBorder(12,14,12,14));
        JLabel label=texto(titulo,23,CLARO);label.setBorder(BorderFactory.createEmptyBorder(0,1,5,0));p.add(label,BorderLayout.NORTH);
    }
    private static JToggleButton cartao(String nome,Icon icone){
        JToggleButton b=new JToggleButton(nome,icone){
            protected void paintComponent(Graphics g){
                Graphics2D q=(Graphics2D)g.create();
                q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                boolean ativo=isSelected(), hover=isEnabled() && getModel().isRollover();
                q.setColor(ativo?ATIVO:hover?new Color(59,45,77):CARTAO);
                q.fillRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
                q.setColor(ativo?new Color(194,159,247):BORDA);
                q.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
                q.dispose();super.paintComponent(g);
            }
        };
        b.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI(){
            protected void paintButtonPressed(Graphics g,AbstractButton b){}
            protected void paintText(Graphics g,AbstractButton b,Rectangle r,String t){
                if(b.isEnabled()){super.paintText(g,b,r,t);return;}
                g.setColor(SUAVE);g.drawString(t,r.x,r.y+g.getFontMetrics().getAscent());
            }
        });
        b.setContentAreaFilled(false);b.setOpaque(false);b.setBorderPainted(false);b.setRolloverEnabled(true);b.setForeground(CLARO);
        return b;
    }
    private static void principal(JButton b){b.setBackground(ATIVO);b.setForeground(Color.WHITE);b.setFocusPainted(false);}
    private static void configuracao(a.hU p){
        inicio(p,"Nova carreira");
        JPanel ligas=caixa("Ligas nacionais");ligas.add(item(p,"ut"));
        ligas.add(linha(item(p,"Md"),item(p,"Mf")),BorderLayout.SOUTH);
        JPanel estaduais=caixa("Competições estaduais e regionais");estaduais.add(item(p,"My"));
        estaduais.add(coluna(linha(item(p,"Mi"),item(p,"Mb")),linha(item(p,"Mk"),item(p,"Me"))),BorderLayout.SOUTH);
        JPanel copas=caixa("Competições internacionais");copas.add(coluna(linha(item(p,"Mj")),linha(item(p,"Mh")),linha(item(p,"afz")),linha(item(p,"Mc"))));
        JPanel regras=caixa("Regras da temporada");regras.add(coluna(
            linha(texto("Salários",12,SUAVE),item(p,"Mw"),item(p,"Mx")),linha(texto("Força",12,SUAVE),item(p,"Mv"),item(p,"Mu")),
            linha(texto("Ano inicial",12,SUAVE),item(p,"afA"))));
        JPanel colunaE=liso(new BorderLayout(8,8)),colunaD=liso(new BorderLayout(8,8));
        colunaE.add(ligas);colunaE.add(copas,BorderLayout.SOUTH);colunaD.add(estaduais);colunaD.add(regras,BorderLayout.SOUTH);
        JPanel corpo=liso(new GridLayout(1,2,8,8));corpo.add(colunaE);corpo.add(colunaD);p.add(corpo);
        JPanel rodape=liso(new BorderLayout());JLabel aviso=ler(p,"ug",JLabel.class);
        if(aviso.getText()!=null && aviso.getText().startsWith("<html>")){
            aviso.setText(aviso.getText().replace("<html>","<html><div style='width:320px'>").replace("</html>","</div></html>"));
            aviso.setFont(new Font("Dialog",Font.PLAIN,11));aviso.setForeground(SUAVE);
        }
        rodape.add(aviso);JButton proximo=ler(p,"Bw",JButton.class);principal(proximo);
        rodape.add(linha(item(p,"Mg"),proximo),BorderLayout.EAST);p.add(rodape,BorderLayout.SOUTH);
    }

    private static final class Grupo {
        final String nome;final Icon icone;final List<ah> clubes=new ArrayList<>();
        Grupo(String nome,Icon icone){this.nome=nome;this.icone=icone;}
        public String toString(){return nome;}
    }

    private static final class Escolha {
        final a.bV p;final JComboBox<?> pais;
        final JComboBox<?>[] originais;
        final DefaultListModel<Grupo> grupos=new DefaultListModel<>();
        final JList<Grupo> abas=new JList<>(grupos);
        final JPanel clubes=liso(new GridLayout(0,3,5,5));
        final Set<ah> elegiveis=Collections.newSetFromMap(new IdentityHashMap<ah,Boolean>());
        final JLabel total=texto("",13,OURO);final ButtonGroup selecao=new ButtonGroup();
        Escolha(a.bV p){
            this.p=p;pais=ler(p,"ue",JComboBox.class);originais=ler(p,"Bu",JComboBox[].class);
            inicio(p,"Escolha seu clube");
            pais.setPreferredSize(new Dimension(145,27));item(p,"BD").setPreferredSize(new Dimension(145,27));
            JPanel tecnico=caixa("Perfil do treinador");JTextField nome=ler(p,"uf",JTextField.class);nome.setColumns(14);
            tecnico.add(coluna(linha(texto("Nome",12,SUAVE),nome),linha(texto("Nacionalidade",12,SUAVE),item(p,"BD"))));
            JPanel preferencias=caixa("Destino");preferencias.add(coluna(linha(texto("Treinar no país",12,SUAVE),pais),linha(item(p,"By"))));
            JPanel topo=liso(new GridLayout(1,2,8,0));topo.add(tecnico);topo.add(preferencias);
            JPanel centro=liso(new BorderLayout(6,8));centro.add(topo,BorderLayout.NORTH);
            abas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);abas.setFixedCellHeight(32);
            abas.setCellRenderer(new DefaultListCellRenderer(){
                public Component getListCellRendererComponent(JList<?> l,Object o,int i,boolean s,boolean foco){
                    super.getListCellRendererComponent(l,o,i,s,foco);Grupo g=(Grupo)o;setIcon(g.icone);setIconTextGap(6);
                    setBackground(s?ATIVO:CARTAO);setForeground(CLARO);return this;
                }
            });
            JPanel galeria=caixa(null);galeria.add(total,BorderLayout.NORTH);
            JPanel topoClubes=liso(new BorderLayout());topoClubes.add(clubes,BorderLayout.NORTH);
            JScrollPane scroll=new JScrollPane(topoClubes,ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.setPreferredSize(new Dimension(486,310));
            scroll.getViewport().setBackground(FUNDO);scroll.setBorder(BorderFactory.createEmptyBorder());scroll.getVerticalScrollBar().setUnitIncrement(24);galeria.add(scroll);
            JScrollPane secoes=new JScrollPane(abas);secoes.setPreferredSize(new Dimension(177,120));galeria.add(secoes,BorderLayout.WEST);
            centro.add(galeria);p.add(centro);
            JPanel rodape=liso(new BorderLayout());rodape.add(linha(texto("Clube",12,SUAVE),item(p,"BN")));
            JButton jogar=ler(p,"Bw",JButton.class);principal(jogar);rodape.add(linha(item(p,"Bx"),jogar),BorderLayout.EAST);p.add(rodape,BorderLayout.SOUTH);
            abas.addListSelectionListener(e->{if(!e.getValueIsAdjusting())exibir();});
            pais.addActionListener(e->EventQueue.invokeLater(this::preencher));
            ler(p,"By",JCheckBox.class).addActionListener(e->EventQueue.invokeLater(this::exibir));
            preencher();
        }
        void preencher(){
            grupos.clear();
            best.Z liga=ler(p,"Bs",best.Z.class);
            boolean brasil=liga.jc()==29;
            Set<ah> disponiveis=new LinkedHashSet<>();
            elegiveis.clear();
            for(JComboBox<?> c:originais)for(int i=0;i<c.getItemCount();i++)if(c.getItemAt(i) instanceof ah){
                ah t=(ah)c.getItemAt(i);disponiveis.add(t);if(c.isEnabled())elegiveis.add(t);
            }
            for(int i=0;i<liga.eb().size();i++){
                f.B divisao=(f.B)liga.eb().get(i);
                Grupo g=new Grupo(brasil && i<4?"Série "+(char)('A'+i):divisao.getNome(),trofeu(brasil,i));
                if(divisao.yi()==null)continue;
                for(Object o:divisao.yi().yK()){
                    ah t=(ah)o;if(Boolean.TRUE.equals(t.jZ()))continue;
                    g.clubes.add(t);disponiveis.add(t);
                    if(brasil && i==3 && c.a.vL())elegiveis.add(t);
                }
                if(brasil && i==3 && g.clubes.isEmpty() && Temporada.ano()==2027){
                    // Antes do sorteio a quarta divisão ainda não tem yK; o motor usa essa lista em 2027.
                    try(InputStream in=SerieD.class.getResourceAsStream("serie-d-2027.txt")){
                        if(in!=null)try(BufferedReader linhas=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){
                            Set<String> referencias=new HashSet<>();for(String n;(n=linhas.readLine())!=null;)referencias.add(n.trim());
                            for(Object o:liga.jg()){ah t=(ah)o;if(t.getDivisao()==0 && referencias.contains(t.jY()) && !Boolean.TRUE.equals(t.jZ())){
                                g.clubes.add(t);disponiveis.add(t);if(c.a.vL())elegiveis.add(t);
                            }}
                        }
                    }catch(IOException ex){throw new UncheckedIOException(ex);}
                }
                if(!g.clubes.isEmpty())grupos.addElement(g);
            }
            if(brasil){
                for(int uf=0;uf<ESTADOS.length;uf++){
                    java.net.URL res=CarreiraRemaster.class.getResource("bandeiras/"+UF[uf].toLowerCase(Locale.ROOT)+".png");
                    Grupo g=new Grupo(ESTADOS[uf],res==null?null:new ImageIcon(res));
                    for(ah t:disponiveis)if(t.getEstado()==uf)g.clubes.add(t);
                    if(!g.clubes.isEmpty())grupos.addElement(g);
                }
            }
            if(grupos.isEmpty()&&!disponiveis.isEmpty()){Grupo g=new Grupo("Clubes",null);g.clubes.addAll(disponiveis);grupos.addElement(g);}
            if(grupos.isEmpty())exibir();
            else{
                ah atual=ler(p,"zu",ah.class);int inicial=0;
                for(int i=0;i<grupos.size();i++)if(grupos.get(i).clubes.contains(atual)){inicial=i;break;}
                abas.setSelectedIndex(inicial);
            }
        }
        Icon trofeu(boolean brasil,int i){
            if(!brasil||i>=4)return null;
            File f=new File("trofeus","tr_nacional_BRA_d"+(i+1)+".png");
            return f.isFile()?redimensionar(f,24):null;
        }
        void exibir(){
            Grupo g=abas.getSelectedValue();
            while(selecao.getButtonCount()>0)selecao.remove(selecao.getElements().nextElement());
            clubes.removeAll();total.setText(g==null?"Nenhum clube disponível":g.nome+"   ·   "+g.clubes.size()+" clubes");
            if(g!=null){
                g.clubes.sort(Comparator.comparing(ah::getNome,String.CASE_INSENSITIVE_ORDER));
                ah escolhido=ler(p,"zu",ah.class);
                for(ah t:g.clubes){
                    JToggleButton b=cartao(t.getNome(),t.x(32,32));
                    b.setVerticalTextPosition(SwingConstants.BOTTOM);b.setHorizontalTextPosition(SwingConstants.CENTER);
                    b.setPreferredSize(new Dimension(112,64));b.setToolTipText(t.getNome());selecao.add(b);
                    b.setSelected(escolhido==t&&!ler(p,"By",JCheckBox.class).isSelected());
                    b.addItemListener(e->{b.setBackground(b.isSelected()?ATIVO:CARTAO);b.setForeground(CLARO);});b.setBackground(b.isSelected()?ATIVO:CARTAO);b.setForeground(CLARO);
                    b.setEnabled(elegiveis.contains(t));
                    if(!b.isEnabled())b.setToolTipText("Clube indisponível para o treinador nesta configuração.");
                    b.addActionListener(e->selecionar(t));clubes.add(b);
                }
            }
            clubes.revalidate();clubes.repaint();
            JViewport viewport=(JViewport)SwingUtilities.getAncestorOfClass(JViewport.class,clubes);
            if(viewport!=null)viewport.setViewPosition(new Point());
        }
        void selecionar(ah t){
            for(int i=0;i<originais.length;i++){
                JComboBox<?> c=originais[i];for(int n=0;n<c.getItemCount();n++)if(c.getItemAt(n)==t){c.setSelectedIndex(n);p.cW(i);return;}
            }
            // Na liga brasileira a quarta caixa nativa é reaproveitada pelos estaduais.
            try{campo(p,"zu").set(p,t);}catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
            p.ou();p.on();
        }
    }

    private static Map<String,String> indice;
    private static String referencia(String clube){
        if(indice==null){
            Map<String,String> novo=new HashMap<>();
            InputStream dados=CarreiraRemaster.class.getResourceAsStream("escudos-carreira.tsv");
            if(dados!=null)try(BufferedReader in=new BufferedReader(new InputStreamReader(dados,StandardCharsets.UTF_8))){
                for(String s;(s=in.readLine())!=null;){String[] parts=s.split("\\t");
                    if(parts.length==2)novo.merge(parts[0],parts[1],(a,b)->a.equals(b)?a:"");}
            }catch(IOException ex){System.err.println(ex);}
            indice=novo;
        }
        return indice.get(clube);
    }
    private static Icon redimensionar(File f,int tam){
        ImageIcon img=new ImageIcon(f.getPath());if(img.getIconWidth()<=0||img.getIconHeight()<=0)return null;
        double s=Math.min((double)tam/img.getIconWidth(),(double)tam/img.getIconHeight());
        return new ImageIcon(img.getImage().getScaledInstance(Math.max(1,(int)(img.getIconWidth()*s)),Math.max(1,(int)(img.getIconHeight()*s)),Image.SCALE_SMOOTH));
    }
    private static String html(String valor){return valor==null?"":valor.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}
    private static void salvos(a.dN p){
        JTable tabela=ler(p,"GQ",JTable.class);
        inicio(p,"Carreiras salvas");
        JPanel grade=liso(new GridLayout(0,2,8,8));JPanel topo=liso(new BorderLayout());topo.add(grade,BorderLayout.NORTH);
        JScrollPane scroll=new JScrollPane(topo);scroll.setBorder(BorderFactory.createEmptyBorder());scroll.getViewport().setBackground(FUNDO);scroll.getVerticalScrollBar().setUnitIncrement(30);p.add(scroll);
        JButton carregar=ler(p,"vb",JButton.class);principal(carregar);
        JPanel acoes=liso(new BorderLayout());
        JLabel estado=texto("",13,SUAVE), origem=ler(p,"yA",JLabel.class);
        origem.addPropertyChangeListener("text",e->{String t=origem.getText();estado.setText("carregando...".equalsIgnoreCase(t)?t:"");});
        acoes.add(estado);
        acoes.add(linha(item(p,"GP"),item(p,"vc"),carregar),BorderLayout.EAST);p.add(acoes,BorderLayout.SOUTH);
        Runnable montar=()->{
            grade.removeAll();ButtonGroup grupo=new ButtonGroup();
            for(int i=0;i<tabela.getRowCount();i++){
                final int linha=i;String slot=String.valueOf(tabela.getValueAt(i,0));InfoArquivoSalvoType info=c.a.af(slot);
                String clube=info==null?"":info.getN(),tec=info==null?"":info.getTc();
                String ref=clube==null?null:referencia(clube);Icon escudo=null;
                if(ref!=null&&!ref.isEmpty())escudo=redimensionar(new File("teams/escudos",ref+".png"),46);
                if(escudo==null){java.net.URL r=CarreiraRemaster.class.getResource("/aicons/escudo.png");if(r!=null)escudo=new ImageIcon(r);}
                JToggleButton card=cartao("<html><b>"+html(slot)+"</b>"+(info==null?"":"<br>"+html(clube)+" · "+info.getA()+"<br>"+html(tec)+"<br>"+html(info.getI()))+"</html>",escudo);
                card.setHorizontalAlignment(SwingConstants.LEFT);card.setIconTextGap(10);card.setMargin(new Insets(8,10,8,10));card.setPreferredSize(new Dimension(230,100));grupo.add(card);
                card.setForeground(CLARO);card.setBackground(i==tabela.getSelectedRow()?ATIVO:CARTAO);card.setSelected(i==tabela.getSelectedRow());
                card.addItemListener(e->card.setBackground(card.isSelected()?ATIVO:CARTAO));card.addActionListener(e->tabela.setRowSelectionInterval(linha,linha));
                card.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){if(e.getClickCount()==2&&SwingUtilities.isLeftMouseButton(e)){tabela.setRowSelectionInterval(linha,linha);carregar.doClick();}}});grade.add(card);
            }
            if(tabela.getRowCount()==0)grade.add(texto("Nenhuma carreira salva",14,SUAVE));
            grade.revalidate();grade.repaint();
        };
        tabela.addPropertyChangeListener("model",ev->EventQueue.invokeLater(montar));montar.run();
        Window w=SwingUtilities.getWindowAncestor(p);if(w instanceof JDialog){Rectangle area=w.getGraphicsConfiguration().getBounds();w.setSize(Math.min(850,area.width-36),Math.min(580,area.height-60));w.setLocationRelativeTo(w.getOwner());}
    }
}
