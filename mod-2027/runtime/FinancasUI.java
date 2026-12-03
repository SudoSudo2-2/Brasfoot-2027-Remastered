package brasil2027;

import a.eg;
import best.ah;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;

final class FinancasUI {
    private final ah clube;
    private final eg painel;
    private final LocalDate hoje;
    private final JDialog janela;
    private final JLabel saldo=new JLabel();
    private final JTabbedPane abas=new JTabbedPane();
    private final DefaultTableModel extrato=modelo("Data","Origem ou destino","Entrada","Saída","Saldo");
    private final DefaultTableModel contas=modelo("Vencimento","Conta","Situação","A pagar");
    private final DefaultTableModel contratos=modelo("Empresa","Espaço","Início","Término","Parcela","Bônus por vitória","Próximo pagamento");
    private final JButton amortizar=new JButton("Amortizar crédito anterior");
    private final JButton credito=new JButton("Solicitar empréstimo");
    static String dinheiro(long valor){return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(valor);}
    static String data(long dia){return AgendaUI.DATA.format(LocalDate.ofEpochDay(dia));}
    static void botao(JToolBar bar,JLabel ancora,eg painel,boolean visivel){
        JButton botao=(JButton)ancora.getClientProperty("brasfoot.financas");
        if(botao==null){
            botao=new JButton("Finanças",new ImageIcon(FinancasUI.class.getResource("/aicons/contract.png")));
            botao.setHorizontalTextPosition(SwingConstants.CENTER);botao.setVerticalTextPosition(SwingConstants.BOTTOM);
            botao.setFocusable(false);botao.setBorderPainted(false);botao.setContentAreaFilled(false);botao.setForeground(ancora.getForeground());
            botao.addActionListener(ev->{if(painel.qp()!=null)new FinancasUI(painel).abrir();});
            ancora.putClientProperty("brasfoot.financas",botao);
            int posicao=bar.getComponentZOrder(ancora);
            for(Component item:bar.getComponents())if(item instanceof JButton nativo && nativo.getClientProperty("brasfoot.estadio")!=null){
                posicao=bar.getComponentZOrder(item)+1;break;
            }
            bar.add(botao,posicao);bar.revalidate();
        }
        botao.setVisible(visivel);
    }
    private static DefaultTableModel modelo(String... campos){
        return new DefaultTableModel(campos,0){public boolean isCellEditable(int r,int c){return false;}};
    }
    private static JScrollPane tabela(DefaultTableModel m){
        JTable t=new JTable(m);t.setFillsViewportHeight(true);t.setRowHeight(25);t.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        if(m.getColumnCount()>1)t.getColumnModel().getColumn(1).setPreferredWidth(185);
        return new JScrollPane(t);
    }
    FinancasUI(eg painel){
        this.painel=painel;clube=painel.qp();hoje=AgendaUI.hoje();
        janela=new JDialog(SwingUtilities.getWindowAncestor(painel),"Finanças · "+clube.getNome(),Dialog.ModalityType.APPLICATION_MODAL);
        janela.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel corpo=new JPanel(new BorderLayout(8,8));corpo.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        JLabel titulo=new JLabel("Finanças   ·   "+clube.getNome());titulo.setFont(titulo.getFont().deriveFont(Font.BOLD,20f));
        JPanel topo=new JPanel(new BorderLayout());topo.add(titulo);topo.add(saldo,BorderLayout.EAST);corpo.add(topo,BorderLayout.NORTH);
        abas.addTab("Extrato",tabela(extrato));
        JPanel dividas=new JPanel(new BorderLayout(4,4));dividas.add(tabela(contas));JPanel acoes=new JPanel(new FlowLayout(FlowLayout.RIGHT));acoes.add(amortizar);acoes.add(credito);dividas.add(acoes,BorderLayout.SOUTH);
        amortizar.addActionListener(ev->{
            if(JOptionPane.showConfirmDialog(janela,"Amortizar R$ 500.000 do crédito anterior?","Confirmar amortização",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
                clube.kL().l(clube);atualizar();
            }
        });
        credito.addActionListener(ev->emprestar());abas.addTab("Contas e crédito",dividas);
        abas.addTab("Campeonatos",ProjecaoFinanceira.painel(clube));
        abas.addTab("Contratos",tabela(contratos));abas.addTab("Interessados",catalogo(true));abas.addTab("Propor contrato",catalogo(false));
        corpo.add(abas);janela.setContentPane(corpo);
    }
    void abrir(){
        atualizar();
        Rectangle area=TelaUtil.getUsableBounds(painel.getGraphicsConfiguration().getDevice());
        janela.setSize(Math.min(950,area.width),Math.min(610,area.height));janela.setLocationRelativeTo(painel);janela.setVisible(true);
    }
    private void atualizar(){
        Financas.dia(clube,hoje);GestaoUI.atualizarCaixa(painel);
        Financas.Estado e=Financas.estado(clube);saldo.setText("Caixa   "+dinheiro(clube.kb()));
        extrato.setRowCount(0);for(int i=e.extrato.size()-1;i>=0;i--){
            Financas.Lancamento l=e.extrato.get(i);
            extrato.addRow(new Object[]{data(l.dia),l.origem,l.valor>0?dinheiro(l.valor):"",l.valor<0?dinheiro(-l.valor):"",dinheiro(l.saldo)});
        }
        contas.setRowCount(0);Gestao.Elenco elenco=Gestao.elenco(clube);
        long anterior=clube.kL()==null?0:clube.kL().eN();
        amortizar.setVisible(anterior>0);amortizar.setEnabled(clube.kb()>=500000);
        if(anterior>0)contas.addRow(new Object[]{"Sob demanda","Crédito bancário anterior","Em aberto",dinheiro(anterior)});
        if(elenco.parcelas!=null)for(Folha.Parcela p:elenco.parcelas)contas.addRow(new Object[]{data(p.data),"Salário · "+p.beneficiario,"Em aberto",dinheiro(p.valor)});
        else if(elenco.folha!=null && elenco.folha.divida>0)contas.addRow(new Object[]{"Anterior","Folha anterior","Em aberto",dinheiro(elenco.folha.divida)});
        for(Financas.Credito c:e.creditos)for(int i=c.proxima();i<=c.meses;i++){
            long valor=i==c.proxima()?c.total*i/c.meses-c.quitado:c.parcela(i);
            contas.addRow(new Object[]{AgendaUI.DATA.format(c.data(i)),"Crédito · "+i+"/"+c.meses,c.data(i).isAfter(hoje)?"Agendada":"Vencida",dinheiro(valor)});
        }
        if(elenco.agenda!=null)for(AgendaClube.Atividade a:elenco.agenda.atividades)if(a.resultado==null)
            contas.addRow(new Object[]{data(a.dia),AgendaClube.ATIVIDADES[a.tipo],"Agendada",dinheiro(a.custo)});
        contratos.setRowCount(0);for(Financas.Contrato c:e.contratos){
            contratos.addRow(new Object[]{c.nome,Financas.ESPACOS[c.espaco],data(c.inicio),AgendaUI.DATA.format(c.data((int)c.parcelas())),
                dinheiro(c.valor)+(c.meses==12?" / ano":" / mês"),dinheiro(c.bonusVitoria),c.pagos<c.parcelas()?AgendaUI.DATA.format(c.data(c.pagos)):c.ativo(hoje)?"Quitado":"Encerrado"});
        }
        credito.setEnabled(Financas.limite(clube)>=1000);
    }
    private static JPanel formulario(){return new JPanel(new GridLayout(0,2,8,8));}
    private static void campo(JPanel p,String nome,JComponent c){p.add(new JLabel(nome));p.add(c);}
    private static JSpinner numero(long v,long min,long max,long passo){return new JSpinner(new SpinnerNumberModel(v,min,max,passo));}
    private static long valor(JSpinner n){return ((Number)n.getValue()).longValue();}
    private boolean confirmar(JPanel form,String titulo,JSpinner... editores){
        if(JOptionPane.showConfirmDialog(janela,form,titulo,JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)!=JOptionPane.OK_OPTION)return false;
        try{for(JSpinner ed:editores)ed.commitEdit();return true;}
        catch(java.text.ParseException ex){JOptionPane.showMessageDialog(janela,"Informe um valor numérico dentro dos limites.");return false;}
    }
    private void emprestar(){
        long limite=Financas.limite(clube);if(limite<1000)return;
        JSpinner principal=numero(Math.min(50000,limite),1000,limite,1000),prazo=numero(12,1,36,1);
        int taxa=Financas.taxa(clube);
        JPanel p=formulario();campo(p,"Crédito disponível",new JLabel(dinheiro(limite)));campo(p,"Valor solicitado (R$)",principal);campo(p,"Prazo em meses",prazo);
        campo(p,"Juros simples por mês",new JLabel(taxa+"%"));JLabel total=new JLabel(),parcela=new JLabel();campo(p,"Total com juros",total);campo(p,"Parcela mensal aproximada",parcela);
        Runnable atualizar=()->{long devido=Financas.total(valor(principal),(int)valor(prazo),taxa);total.setText(dinheiro(devido));parcela.setText(dinheiro(devido/valor(prazo)));};
        principal.addChangeListener(ev->atualizar.run());prazo.addChangeListener(ev->atualizar.run());atualizar.run();
        if(confirmar(p,"Contrato de crédito",principal,prazo))try{Financas.emprestar(clube,hoje,valor(principal),(int)valor(prazo));atualizar();}catch(IllegalArgumentException ex){JOptionPane.showMessageDialog(janela,ex.getMessage());}
    }
    private JPanel catalogo(boolean interessados){
        JPanel p=new JPanel(new BorderLayout(6,6));
        JTextField filtro=new JTextField(18);JPanel cab=new JPanel(new BorderLayout(6,4));cab.add(new JLabel("Procurar empresa"),BorderLayout.WEST);cab.add(filtro);
        cab.add(new JLabel("Condições, valores e interesse das empresas são simulados para esta carreira."),BorderLayout.SOUTH);
        p.add(cab,BorderLayout.NORTH);
        DefaultListModel<Financas.Marca> itens=new DefaultListModel<>();JList<Financas.Marca> lista=new JList<>(itens);
        lista.setLayoutOrientation(JList.HORIZONTAL_WRAP);lista.setVisibleRowCount(-1);lista.setFixedCellWidth(168);lista.setFixedCellHeight(84);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setCellRenderer((l,m,i,sel,foco)->{
            JLabel label=new JLabel("<html><center>"+m.nome.replace("&","&amp;").replace("<","&lt;")+"<br>"+Financas.ESPACOS[m.espaco]+"</center></html>",m.icone(),JLabel.CENTER);
            label.setVerticalTextPosition(JLabel.BOTTOM);label.setHorizontalTextPosition(JLabel.CENTER);
            label.setOpaque(true);label.setBackground(sel?new Color(61,48,105):new Color(43,35,61));label.setForeground(Color.WHITE);
            label.setBorder(BorderFactory.createLineBorder(sel?new Color(190,168,240):new Color(82,67,99)));
            return label;
        });
        JLabel detalhe=new JLabel(" ");JButton propor=new JButton("Negociar");propor.setEnabled(false);
        Runnable filtrar=()->{
            String termo=filtro.getText().strip().toLowerCase(Locale.ROOT);itens.clear();
            for(Financas.Marca marca:Financas.marcas())if((!interessados||marca.interessa(clube)) && marca.nome.toLowerCase(Locale.ROOT).contains(termo))itens.addElement(marca);
            if(itens.isEmpty())detalhe.setText("Nenhuma empresa encontrada.");
        };
        filtro.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){filtrar.run();}public void removeUpdate(DocumentEvent e){filtrar.run();}public void changedUpdate(DocumentEvent e){filtrar.run();}});
        lista.addListSelectionListener(ev->{Financas.Marca m=lista.getSelectedValue();propor.setEnabled(m!=null);
            detalhe.setToolTipText(m==null?null:m.fonte);detalhe.setText(m==null?" ":("Divisão mínima: "+(m.divisao>=5?"Regional":"Série "+(char)('A'+m.divisao-1))+"    ·    Reputação: "+m.reputacao+"    ·    Referência anual: "+dinheiro(m.anual)));});
        propor.addActionListener(ev->{if(lista.getSelectedValue()!=null)negociar(lista.getSelectedValue());});
        lista.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){if(e.getClickCount()==2&&lista.getSelectedValue()!=null)negociar(lista.getSelectedValue());}});
        filtrar.run();p.add(new JScrollPane(lista));
        JPanel rodape=new JPanel(new BorderLayout());rodape.add(detalhe);rodape.add(propor,BorderLayout.EAST);p.add(rodape,BorderLayout.SOUTH);return p;
    }
    private void negociar(Financas.Marca m){
        JPanel p=formulario();
        JComboBox<String> local=new JComboBox<>(Financas.ESPACOS);local.setSelectedIndex(m.espaco);
        JComboBox<String> periodo=new JComboBox<>(new String[]{"Anual","Mensal"});JSpinner anos=numero(1,1,5,1),base=numero(m.anual,1,1000000000,1000),luvas=numero(0,0,1000000000,1000),bonus=numero(0,0,1000000000,1000);
        periodo.addActionListener(ev->base.setValue(periodo.getSelectedIndex()==0?m.anual:m.anual/12));
        campo(p,"Espaço",local);campo(p,"Período de pagamento",periodo);campo(p,"Anos de contrato",anos);campo(p,"Valor por período (R$)",base);campo(p,"Bônus de assinatura (R$)",luvas);
        campo(p,"Bônus por vitória (R$)",bonus);campo(p,"Primeiro pagamento",new JLabel(AgendaUI.DATA.format(hoje)));
        while(confirmar(p,"Proposta · "+m.nome,anos,base,luvas,bonus))try{
            Financas.contratar(clube,hoje,m,local.getSelectedIndex(),(int)valor(anos),periodo.getSelectedIndex()==0?12:1,valor(base),valor(luvas),valor(bonus));
            atualizar();abas.setSelectedIndex(3);return;
        }catch(IllegalArgumentException ex){JOptionPane.showMessageDialog(janela,ex.getMessage());if(!m.interessa(clube))return;}
    }
}
