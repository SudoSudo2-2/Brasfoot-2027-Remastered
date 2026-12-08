package brasil2027;

import a.eg;
import best.F;
import best.ah;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;

final class AgendaUI {
    static final DateTimeFormatter DATA=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    static LocalDate hoje(){return Folha.data(c.a.SR.bb());}
    static Calendar calendario(LocalDate d){return new GregorianCalendar(d.getYear(),d.getMonthValue()-1,d.getDayOfMonth());}
    static void botao(JToolBar bar,JLabel ancora,eg painel,String nome,boolean visivel){
        JButton b=(JButton)ancora.getClientProperty(nome);
        if(b==null){
            String arquivo="Calendário".equals(nome)?"calendarsmall.png":"contract.png";
            ImageIcon arte=new ImageIcon(AgendaUI.class.getResource("/aicons/"+arquivo));
            b=new JButton(nome,new ImageIcon(arte.getImage().getScaledInstance(30,30,Image.SCALE_SMOOTH)));
            b.setHorizontalTextPosition(SwingConstants.CENTER);
            b.setVerticalTextPosition(SwingConstants.BOTTOM); b.setFocusable(false); b.setContentAreaFilled(false); b.setBorderPainted(false);
            b.setForeground(ancora.getForeground());
            b.addActionListener(ev->{if("Calendário".equals(nome)) new Calendario(painel,painel.qp()); else renovacoes(painel,painel.qp());});
            ancora.putClientProperty(nome,b); bar.add(b,bar.getComponentZOrder(ancora));
        }
        b.setVisible(visivel);
    }
    static JPanel acoes(ah clube) {
        JPanel form=new JPanel(new GridLayout(0,1,4,5));
        JComboBox<String> atividades=new JComboBox<>(AgendaClube.ATIVIDADES);
        JSpinner data=new JSpinner(new SpinnerDateModel(calendario(hoje().plusDays(1)).getTime(),null,null,Calendar.DAY_OF_MONTH));
        data.setEditor(new JSpinner.DateEditor(data,"dd/MM/yyyy"));
        JLabel efeito=new JLabel(); JLabel resposta=new JLabel(" ");
        Runnable mostrar=()->{int i=atividades.getSelectedIndex();efeito.setText("R$ "+AgendaClube.POR_ATLETA[i]*clube.kc().size()+"   ·   Confiança +"+AgendaClube.MORAL[i]+"   ·   Energia +"+AgendaClube.ENERGIA[i]);};
        atividades.addActionListener(ev->mostrar.run());mostrar.run();
        JButton marcar=new JButton("Agendar para o elenco");
        marcar.addActionListener(ev->{Calendar d=Calendar.getInstance();d.setTime((Date)data.getValue());
            resposta.setText(AgendaClube.marcar(clube,atividades.getSelectedIndex(),Folha.data(d)));});
        form.add(atividades);form.add(efeito);form.add(data);form.add(marcar);form.add(resposta);return form;
    }
    static void renovacoes(Component painel,ah clube) {
        AgendaClube.Estado e=AgendaClube.estado(clube);
        JDialog dlg=new JDialog(SwingUtilities.getWindowAncestor(painel),"Renovações · "+clube.getNome(),Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JCheckBox ativa=new JCheckBox("Renovação automática",e.automatica);
        JComboBox<String> modo=new JComboBox<>(new String[]{"Manter","Negociar"}); modo.setSelectedIndex(e.negociar?1:0);
        JSpinner minimo=new JSpinner(new SpinnerNumberModel(e.minima,0,100,1));
        java.util.List<F> lista=new ArrayList<>();
        for(Object obj:clube.kc()) if(AgendaClube.elegivel(clube,(F)obj)) lista.add((F)obj);
        AbstractTableModel model=new AbstractTableModel(){
            final String[] col={"Selecionado","Jogador","Pos.","Força","Idade","Salário","Vencimento","Situação"};
            public int getRowCount(){return lista.size();} public int getColumnCount(){return col.length;}
            public String getColumnName(int i){return col[i];} public Class<?> getColumnClass(int i){return i==0?Boolean.class:Object.class;}
            public boolean isCellEditable(int r,int c){return c==0;}
            public Object getValueAt(int r,int c){F p=lista.get(r);
                switch(c){case 0:return e.escolhidos.contains(p);case 1:return p.getNome();case 2:return new String[]{"Goleiro","Defensor","Meia","Atacante"}[Profissional.grupo(p)];
                case 3:return p.fi();case 4:return p.getIdade();case 5:return best.C.c(p.fj());case 6:return p.fQ();
                default:return e.negociacoes.getOrDefault(p,e.automatica && e.escolhidos.contains(p)&&p.fi()>=e.minima?"Programada":"Manual");}}
            public void setValueAt(Object v,int r,int c){e.personalizada=true;if(Boolean.TRUE.equals(v))e.escolhidos.add(lista.get(r));else e.escolhidos.remove(lista.get(r));fireTableRowsUpdated(r,r);}
        };
        JTable tabela=new JTable(model); tabela.setAutoCreateRowSorter(true);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(150);tabela.getColumnModel().getColumn(7).setPreferredWidth(240);
        JPanel controles=new JPanel(new FlowLayout(FlowLayout.LEFT));controles.add(ativa);controles.add(modo);controles.add(new JLabel("Força mínima"));controles.add(minimo);
        ativa.addActionListener(ev->{e.personalizada=true;e.automatica=ativa.isSelected();model.fireTableDataChanged();});
        modo.addActionListener(ev->{e.personalizada=true;e.negociar=modo.getSelectedIndex()==1;});
        minimo.addChangeListener(ev->{e.personalizada=true;e.minima=(Integer)minimo.getValue();model.fireTableDataChanged();});
        for(String acao:new String[]{"Marcar todos","Desmarcar todos","Selecionar por força"}){
            JButton botao=new JButton(acao);controles.add(botao);botao.addActionListener(ev->{
                AgendaClube.selecionar(clube,!acao.equals("Desmarcar todos"),acao.equals("Selecionar por força"));
                model.fireTableDataChanged();});
        }
        JButton manual=new JButton("Negociar contrato selecionado");
        manual.addActionListener(ev->{
            int r=tabela.getSelectedRow();if(r<0)return;
            F p=lista.get(tabela.convertRowIndexToModel(r));
            JDialog proposta=new JDialog(dlg,"Propor contrato · "+p.getNome(),true);
            proposta.setContentPane(new a.fy(proposta,p));
            proposta.pack();
            proposta.setLocationRelativeTo(dlg);
            proposta.setVisible(true);
            model.fireTableDataChanged();
        });
        dlg.add(controles,BorderLayout.NORTH);dlg.add(new JScrollPane(tabela));dlg.add(manual,BorderLayout.SOUTH);
        dlg.setSize(950,440);dlg.setLocationRelativeTo(painel);dlg.setVisible(true);
    }
    static Color cor(String nome,int tipo) {
        String n=nome.toLowerCase(Locale.ROOT);
        if(n.contains("libertadores"))return new Color(30,75,161);
        if(n.contains("sul-americana"))return new Color(157,76,2);
        if(n.contains("brasileir") || n.contains("brasil -"))return new Color(18,102,57);
        if(tipo==10 || n.contains("copa rio") || n.contains("nordeste") || n.contains("copa verde"))return new Color(134,98,0);
        if(n.contains("copa do brasil"))return new Color(100,47,130);
        if(n.contains("champions") || n.contains("liga dos campeões"))return new Color(33,57,104);
        if(n.contains("intercontinental"))return new Color(117,62,95);
        if(n.contains("mundial"))return new Color(104,77,14);
        if(tipo==3)return new Color(152,48,52);
        return new Color(41,85,91);
    }
    static final class Calendario {
        final ah clube;
        final JDialog dlg;
        final JPanel dias=new JPanel(new GridLayout(0,7,2,2));
        final JLabel titulo=new JLabel("",SwingConstants.CENTER);
        final JTextArea detalhe=new JTextArea(3,60);
        final JButton avancar=new JButton("Avançar até a data");
        final javax.swing.Timer timer;
        boolean alterouCarreira;
        LocalDate selecionado=hoje(); YearMonth mes=YearMonth.from(selecionado);
        Calendario(Component panel,ah clube){
            this.clube=clube;dlg=new JDialog(SwingUtilities.getWindowAncestor(panel),"Calendário · "+clube.getNome(),Dialog.ModalityType.APPLICATION_MODAL);
            JPanel nav=new JPanel(new FlowLayout(FlowLayout.CENTER,12,8));
            titulo.setFont(titulo.getFont().deriveFont(Font.BOLD,20f));
            dias.setBorder(BorderFactory.createEmptyBorder(4,12,6,12));
            for(int n:new int[]{-12,-1,0,1,12}){
                if(n==0){nav.add(titulo);continue;}
                JButton b=new JButton(n==-12?"− Ano":n==-1?"‹":n==1?"›":"+ Ano");
                nav.add(b);b.addActionListener(ev->{mes=mes.plusMonths(n);desenhar();});
            }
            JPanel baixo=new JPanel(new BorderLayout());detalhe.setEditable(false);detalhe.setFont(new Font("Dialog",Font.PLAIN,13));detalhe.setMargin(new Insets(8,12,8,12));
            baixo.add(new JScrollPane(detalhe));JPanel botoes=new JPanel();botoes.add(new JLabel("Zzz Descanso   ▲ Treino   ● Partida   ◆ Gestão/finanças   ▤ Relatório"));
            botoes.add(avancar);baixo.add(botoes,BorderLayout.SOUTH);
            timer=new javax.swing.Timer(70,ev->{
                try {
                    alterouCarreira=true;
                    boolean segue=AgendaClube.passo(c.a.SR,selecionado,clube);
                    mes=YearMonth.from(hoje());desenhar();
                    if(c.a.SR.bk || !Boolean.TRUE.equals(clube.jZ())) { parar();dlg.dispose();return; }
                    if(!segue)parar();
                }catch(RuntimeException falha){
                    parar();
                    falha.printStackTrace();
                    JOptionPane.showMessageDialog(dlg,"O avanço parou em "+DATA.format(hoje())+". "+falha,
                            "Calendário",JOptionPane.ERROR_MESSAGE);
                }
            });
            avancar.addActionListener(ev->{if(timer.isRunning())parar();else if(selecionado.isAfter(hoje())){avancar.setText("Interromper");timer.start();}});
            dlg.addWindowListener(new WindowAdapter(){public void windowClosed(WindowEvent ev){
                timer.stop();
                if(alterouCarreira && !c.a.SR.bk && Boolean.TRUE.equals(clube.jZ()))
                    SwingUtilities.invokeLater(()->{
                        if(c.a.SR.az()==0) c.a.SR.ax();
                        else c.a.SR.V();
                    });
            }});
            dlg.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);dlg.add(nav,BorderLayout.NORTH);dlg.add(dias);dlg.add(baixo,BorderLayout.SOUTH);
            desenhar();dlg.setSize(920,590);dlg.setLocationRelativeTo(panel);dlg.setVisible(true);
        }
        void parar(){timer.stop();avancar.setText("Avançar até a data");}
        void desenhar(){
            Map<LocalDate,best.a> agenda=new HashMap<>();
            LocalDate atual=hoje();
            for(Object obj:c.a.SR.R()){best.a dia=(best.a)obj;LocalDate d=Folha.data(dia.a());if(YearMonth.from(d).equals(mes))agenda.put(d,dia);}
            dias.removeAll();for(String dia:new String[]{"Dom","Seg","Ter","Qua","Qui","Sex","Sáb"})dias.add(new JLabel(dia,SwingConstants.CENTER));
            for(int i=0;i<mes.atDay(1).getDayOfWeek().getValue()%7;i++)dias.add(new JLabel());
            titulo.setText(mes.format(DateTimeFormatter.ofPattern("MMMM yyyy",new Locale("pt","BR"))));
            for(int i=1;i<=mes.lengthOfMonth();i++){
                LocalDate data=mes.atDay(i);java.util.List<String> eventos=new ArrayList<>();Calendar cal=calendario(data);best.a dia=agenda.get(data);
                JButton cel=new JButton();cel.setMargin(new Insets(1,1,1,1));
                if(dia!=null){
                    for(Object o:dia.h()){best.I jogo=(best.I)o;boolean casa=jogo.hc()==clube;if(!casa && jogo.hd()!=clube)continue;
                        ah adversario=casa?jogo.hd():jogo.hc();String comp=jogo.hy()==null?"Amistoso":jogo.hy().getNome();
                        eventos.add(AgendaClube.descreverPartida(clube,jogo,jogo.e()));
                        cel.setIcon(adversario.x(18,18));cel.setForeground(cor(comp,jogo.hy()==null?0:jogo.hy().b()));}
                    if(!data.isBefore(hoje()) && dia.r().contains("ds") && Folha.comJogos(c.a.SR,data).contains(clube))eventos.add("◆ Vencimento da folha");
                }
                AgendaClube.Estado e=AgendaClube.estado(clube);
                for(AgendaClube.Atividade a:e.atividades)if(a.dia==data.toEpochDay())eventos.add("◆ "+AgendaClube.ATIVIDADES[a.tipo]+" · "+(a.resultado==null?"Agendada":a.resultado));
                if(e.historico.containsKey(data.toEpochDay()))
                    for(String item:e.historico.get(data.toEpochDay()).split("\n")) if(!eventos.contains(item))eventos.add(item);
                if(clube.ky() instanceof Academia)for(Map.Entry<F,CentrosBase.Avaliacao> r:((Academia)clube.ky()).avaliacoes.entrySet()){
                    Calendar entrega=Calendar.getInstance();entrega.setTimeInMillis(r.getValue().entrega);
                    if(data.equals(Folha.data(entrega)))eventos.add("▤ Avaliação · "+r.getKey().getNome());
                }
                boolean treino=false;
                for(Object o:clube.kc()){
                    F p=(F)o;
                    LocalDate fim=AgendaClube.vencimento(p);
                    if(data.equals(fim))eventos.add("◆ Fim de contrato · "+p.getNome());
                    if(fim!=null && e.automatica && e.escolhidos.contains(p) && p.fi()>=e.minima && fim.minusDays(AgendaClube.ANTECEDENCIA).equals(data))eventos.add("◆ Renovação · "+p.getNome());
                    if(!data.isBefore(atual) && Profissional.treina(clube,p,cal))treino=true;
                }
                boolean conhecido=e.treinos.containsKey(data.toEpochDay());
                if(conhecido)treino=e.treinos.get(data.toEpochDay());
                if(treino)eventos.add("▲ Treinamento");
                if(eventos.isEmpty())eventos.add(!conhecido && data.isBefore(atual)?"Sem registro":"Zzz Descanso");
                String texto=String.join("\n",eventos);String primeiro=eventos.get(0);
                cel.setText("<html><center>"+i+"<br>"+(primeiro.length()>17?primeiro.substring(0,16)+"…":primeiro)+(eventos.size()>1?" +"+(eventos.size()-1):"")+"</center></html>");
                cel.setToolTipText(texto);if(data.isBefore(hoje()))cel.setBackground(new Color(226,226,226));
                if(data.equals(hoje()))cel.setBackground(new Color(194,226,193));if(data.equals(selecionado)){cel.setBorder(BorderFactory.createLineBorder(new Color(36,85,140),2));detalhe.setText(DATA.format(data)+"\n"+texto);}
                cel.addActionListener(ev->{if(timer.isRunning())return;selecionado=data;desenhar();});dias.add(cel);
            }
            while(dias.getComponentCount()%7!=0)dias.add(new JLabel());dias.revalidate();dias.repaint();
        }
    }
}
