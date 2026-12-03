package brasil2027;

import a.ds;
import best.ah;
import java.awt.*;
import java.awt.event.*;
import java.lang.reflect.Field;
import java.text.NumberFormat;
import java.util.*;
import javax.swing.*;

public final class JunioresUI {
    private static final Map<ah,JButton> botoes=new WeakHashMap<>();
    private static final Locale BR=new Locale("pt","BR");
    static String moeda(long valor){return NumberFormat.getCurrencyInstance(BR).format(valor);}
    static String estrelas(int meias){return String.format(BR,"%.1f ★",meias/2.0);}
    static Calendar hoje(){return c.a.SR.bb();}
    static <T>T campo(ds painel,String nome,Class<T> tipo){
        try{Field f=ds.class.getDeclaredField(nome);f.setAccessible(true);return tipo.cast(f.get(painel));}
        catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}
    }
    public static void configurar(JButton botao, ah clube){
        if(clube==null||botao==null)return;
        botoes.put(clube,botao);
        boolean pendente=false;
        if(clube.ky() instanceof Academia){
            Academia base=(Academia)clube.ky();
            base.atualizar(hoje());
            for(Academia.Relatorio r:base.relatorios)if(!r.lido){pendente=true;break;}
        }
        botao.setToolTipText(pendente?"Juniores • Novo relatório disponível":"Juniores");
        Icon atual=botao.getIcon();
        if(pendente && !(atual instanceof Alerta))botao.setIcon(new Alerta(atual));
        if(!pendente && atual instanceof Alerta)botao.setIcon(((Alerta)atual).original);
    }
    static void atualizarCaixa(ah time) {
        JButton botao = botoes.get(time);
        if (botao == null) return;
        a.eg painel = (a.eg)SwingUtilities.getAncestorOfClass(a.eg.class,botao);
        if (painel != null && painel.qp() == time) GestaoUI.atualizarCaixa(painel);
    }
    static class Alerta implements Icon{
        final Icon original;Alerta(Icon i){original=i;}
        public int getIconWidth(){return original==null?18:original.getIconWidth();}
        public int getIconHeight(){return original==null?18:original.getIconHeight();}
        public void paintIcon(Component c,Graphics g,int x,int y){
            if(original!=null)original.paintIcon(c,g,x,y);
            Graphics v=g.create();int left=x+getIconWidth()-12;
            v.setColor(new Color(193,40,44));v.fillOval(left,y,12,13);v.setColor(Color.WHITE);
            v.setFont(new Font("Dialog",Font.BOLD,11));v.drawString("!",left+4,y+10);v.dispose();
        }
    }

    // Called at the end of the original academy constructor, before its caller attaches the panel.
    public static void preparar(ds nativo,Color cor){
        nativo.setBackground(cor);
        ah time=campo(nativo,"zu",ah.class);
        if(time==null||time!=campo(nativo,"Af",ah.class))return;
        JDialog janela=campo(nativo,"ub",JDialog.class);
        SwingUtilities.invokeLater(()->{
            if(nativo.getParent()==null)return;
            Academia base=Academia.doClube(time);base.atualizar(hoje());
            JTabbedPane abas=new JTabbedPane();
            Dimension antiga=janela.getSize();
            janela.getContentPane().remove(nativo);
            abas.addTab("Olheiros",new JPanel());abas.addTab("Relatórios",new JPanel());
            abas.addTab("Estrutura da base",new JPanel());abas.addTab("Promoção",nativo);
            abas.addTab("Jogadores",CentroUI.atletas(time,base,abas,false));abas.addTab("Desenvolvimento",CentroUI.atletas(time,base,abas,true));
            abas.addChangeListener(ev->{int idx=abas.getSelectedIndex();if(idx==4||idx==5)CentroUI.atualizar(abas.getComponentAt(idx));});
            JPanel corpo=new JPanel(new BorderLayout());corpo.setBackground(cor);
            JButton fechar=new JButton("Voltar ao clube");fechar.addActionListener(e->janela.dispose());
            JPanel barra=new JPanel(new BorderLayout(12,0));barra.setBorder(BorderFactory.createEmptyBorder(8,12,8,12));barra.setBackground(cor);
            JLabel cabecalho=new JLabel(time.getNome()+"  ·  Categorias de base",time.x(34,34),SwingConstants.LEFT);cabecalho.setFont(cabecalho.getFont().deriveFont(Font.BOLD,17f));barra.add(cabecalho);barra.add(fechar,BorderLayout.EAST);
            corpo.add(barra,BorderLayout.NORTH);corpo.add(abas);
            abas.setComponentAt(0,olheiros(time,base,abas));abas.setComponentAt(1,relatorios(time,base));
            abas.setComponentAt(2,estrutura(time,base));
            Rectangle area=TelaUtil.getUsableBounds(janela.getGraphicsConfiguration().getDevice());
            janela.setContentPane(corpo);janela.setResizable(true);
            janela.setSize(Math.min(area.width,Math.max(980,antiga.width)),Math.min(area.height,antiga.height+74));
            janela.setLocationRelativeTo(janela.getOwner());janela.validate();
        });
    }
    static JPanel grade(){
        JPanel p=new JPanel();p.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));return p;
    }
    static JPanel olheiros(ah t, Academia a,JTabbedPane abas){
        JPanel p=grade();
        p.add(new JLabel("Rede de olheiros  •  seis meses por contrato"));
        p.add(Box.createVerticalStrut(12));
        for(int i=0;i<3;i++){
            final int n=i;Academia.Missao m=a.missoes[i];
            JPanel linha=new JPanel(new FlowLayout(FlowLayout.LEFT));
            linha.add(new JLabel(Academia.niveis[i]+"   "+estrelas(a.estrelas[i])+"   "));
            if(m!=null)linha.add(new JLabel(m.pais+"   •   "+m.entregues+"/6 relatórios"));
            else{
                JButton b=new JButton("Escolher destino");linha.add(b);
                b.addActionListener(e->{
                    MapaJuniores mapa=MapaJuniores.escolher(p,"W","Destino do olheiro");
                    if(mapa==null)return;
                    long viagem=Academia.viagem(mapa.longitude,mapa.latitude),honorarios=a.honorarios(n);
                    String msg=mapa.local.nome+"   •   "+estrelas(a.estrelas[n])+"\nContrato de seis meses: "+moeda(honorarios)+"\nPassagens: "+moeda(viagem)+"\nTotal: "+moeda(honorarios+viagem);
                    if(JOptionPane.showConfirmDialog(p,msg,"Contratar olheiro",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
                    if(!Academia.cobrar(t,viagem+honorarios)){aviso(p,"Saldo insuficiente.");return;}
                    atualizarCaixa(t);
                    Academia.Missao nova=new Academia.Missao();nova.pais=mapa.local.nome;
                    nova.id=mapa.local.pais>=0?mapa.local.pais:t.getPais();nova.inicio=(Calendar)hoje().clone();a.missoes[n]=nova;
                    abas.setComponentAt(0,olheiros(t,a,abas));abas.setSelectedIndex(0);
                });
            }
            linha.setMaximumSize(new Dimension(Integer.MAX_VALUE,50));linha.setAlignmentX(Component.LEFT_ALIGNMENT);p.add(linha);
        }
        return p;
    }
    static JPanel relatorios(ah t,Academia a){
        JPanel p=new JPanel(new BorderLayout(8,8));p.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        DefaultListModel<Academia.Relatorio> modelo=new DefaultListModel<>();
        for(int i=a.relatorios.size()-1;i>=0;i--)modelo.addElement(a.relatorios.get(i));
        JList<Academia.Relatorio> lista=new JList<>(modelo);
        p.add(new JLabel(modelo.isEmpty()?"O primeiro relatório chega um mês após a contratação.":"Relatórios dos olheiros"),BorderLayout.NORTH);
        p.add(new JScrollPane(lista));JButton aceitar=new JButton("Inscrever na academia");aceitar.setEnabled(false);
        lista.addListSelectionListener(e->{
            Academia.Relatorio r=lista.getSelectedValue();
            aceitar.setEnabled(r!=null&&!r.contratado&&CentrosBase.livre(a,null)!=null);
            if(r!=null){r.lido=true;lista.repaint();configurar(botoes.get(t),t);}
        });
        aceitar.addActionListener(e->{
            Academia.Relatorio r=lista.getSelectedValue();if(r==null)return;
            a.aceitar(t,r);aceitar.setEnabled(false);lista.repaint();
            Container guias=SwingUtilities.getAncestorOfClass(JTabbedPane.class,p);
            if(guias instanceof JTabbedPane){
                ds nativo=(ds)((JTabbedPane)guias).getComponentAt(3);nativo.pK();nativo.pJ();
            }
            aviso(p,r.nome+" foi inscrito no CT da base.");
        });p.add(aceitar,BorderLayout.SOUTH);return p;
    }
    static JPanel estrutura(ah t,Academia a){
        JPanel p=new JPanel(new BorderLayout(8,8));p.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        DefaultListModel<Academia.Obra> modelo=new DefaultListModel<>();for(Academia.Obra o:a.obras)modelo.addElement(o);
        JList<Academia.Obra> lista=new JList<>(modelo);p.add(new JScrollPane(lista));
        JPanel barra=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel saldo = new JLabel("Caixa: " + moeda(t.kb()));
        p.add(saldo,BorderLayout.SOUTH);
        for(String tipo:new String[]{"Agência","CT da base","Sede da base"}){
            JButton b=new JButton(tipo);barra.add(b);b.addActionListener(e->{
                MapaJuniores mapa=MapaJuniores.escolher(p,"B","Local da construção no Brasil");
                if(mapa==null)return;
                String uf=mapa.local.codigo;
                if(uf.equals("33")){mapa=MapaJuniores.escolher(p,"R","Município no Rio de Janeiro");if(mapa==null)return;}
                String regiao=mapa.local.nome;
                for(Academia.Obra o:a.obras)if(o.tipo.equals(tipo)&&o.regiao.equals(regiao)){aviso(p,"Já existe uma unidade neste local.");return;}
                long custo=tipo.equals("Agência")?75000:tipo.equals("CT da base")?185000:240000;
                String efeito=tipo.equals("Agência")?"Capta um jovem local adicional nos relatórios brasileiros.":"Melhora o potencial avaliado e oferece treino mensal à base (até dois níveis).";
                if(JOptionPane.showConfirmDialog(p,tipo+" • "+regiao+"\n"+efeito+"\nInvestimento: "+moeda(custo),"Construir",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
                if(!Academia.cobrar(t,custo)){aviso(p,"Saldo insuficiente.");return;}
                atualizarCaixa(t);
                saldo.setText("Investimento: " + moeda(custo) + "    Caixa: " + moeda(t.kb()));
                Academia.Obra o=new Academia.Obra();o.tipo=tipo;o.estado=uf;o.regiao=regiao;o.lat=mapa.latitude;o.lon=mapa.longitude;a.obras.add(o);modelo.addElement(o);
            });
        }
        CentroUI.menu(lista,t,a,modelo,()->{atualizarCaixa(t);saldo.setText("Caixa: "+moeda(t.kb()));});
        lista.setCellRenderer(new DefaultListCellRenderer(){public Component getListCellRendererComponent(JList<?> l,Object value,int index,boolean selected,boolean focus){super.getListCellRendererComponent(l,value,index,selected,focus);if(value instanceof Academia.Obra){CentrosBase.Dados d=CentrosBase.dados(a,(Academia.Obra)value);setText(d.nome+" • nível "+d.nivel);}return this;}});
        p.add(barra,BorderLayout.NORTH);return p;
    }
    static void aviso(Component p,String msg){JOptionPane.showMessageDialog(p,msg);}
}


