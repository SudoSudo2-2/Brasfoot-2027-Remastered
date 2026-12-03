package brasil2027;

import best.F;
import best.ah;
import java.awt.*;
import java.awt.event.*;
import java.util.Calendar;
import javax.swing.*;

final class CentroUI {
    static boolean avaliar(Academia a,F atleta,ah clube){
        Calendar hoje=JunioresUI.hoje(),entrega=(Calendar)hoje.clone();entrega.add(Calendar.DAY_OF_MONTH,10);
        int jogos=0;
        for(Object obj:c.a.SR.R()){
            best.a rodada=(best.a)obj;
            if(rodada.a().after(hoje)&&rodada.a(clube)&&++jogos==2){entrega=rodada.a();break;}
        }
        return CentrosBase.solicitar(a,atleta,hoje,entrega);
    }
    static void menu(JList<Academia.Obra> lista,ah t,Academia a,DefaultListModel<Academia.Obra> modelo,Runnable refresh){
        JPopupMenu m=new JPopupMenu();
        for(String item:new String[]{"Melhorar","Alterar nome","Demolir","Informações","Avaliar todos"}){
            JMenuItem b=new JMenuItem(item);m.add(b);b.addActionListener(ev->{
                Academia.Obra o=lista.getSelectedValue();if(o==null)return;
                CentrosBase.Dados d=CentrosBase.dados(a,o);
                switch(item){
                case "Melhorar":
                    if(d.nivel>=4){JunioresUI.aviso(lista,"Nível máximo.");break;}
                    long custo=(o.tipo.equals("CT da base")?135000L:o.tipo.equals("Agência")?65000L:150000L)*d.nivel;
                    if(JOptionPane.showConfirmDialog(lista,"Melhorar por "+JunioresUI.moeda(custo)+"?",d.nome,JOptionPane.YES_NO_OPTION)!=0)break;
                    if(Academia.cobrar(t,custo)){d.nivel++;refresh.run();}else JunioresUI.aviso(lista,"Saldo insuficiente.");break;
                case "Alterar nome":
                    String nome=JOptionPane.showInputDialog(lista,"Nome da unidade",d.nome);
                    if(nome!=null&&!nome.trim().isEmpty())d.nome=nome.trim();break;
                case "Demolir":
                    if(JOptionPane.showConfirmDialog(lista,"Demolir "+d.nome+" e realocar os atletas?",item,JOptionPane.YES_NO_OPTION)!=0)break;
                    if(CentrosBase.demolir(a,o))modelo.removeElement(o);else JunioresUI.aviso(lista,"Os outros CTs precisam de mais vagas.");break;
                case "Avaliar todos":
                    if(d.nivel<2||!"CT da base".equals(o.tipo)){JunioresUI.aviso(lista,"Selecione um CT de nível 2 ou superior.");break;}
                    for(Object p:a)if(a.lotacao.get(p)==o)avaliar(a,(F)p,t);break;
                default:
                    MapaJuniores mapa=new MapaJuniores("33".equals(o.estado)?"R":"B");
                    for(MapaJuniores.Lugar local:MapaJuniores.atlas)if(local.camada.equals(mapa.layer)&&local.nome.equals(o.regiao)){mapa.lugares.setSelectedItem(local);break;}
                    mapa.longitude=o.lon;mapa.latitude=o.lat;
                    Object descricao=d.nome+" • nível "+d.nivel+"\n"+o.regiao+" • "+o.estado+" • Brasil\n"+o.lat+"°, "+o.lon+"°"+("CT da base".equals(o.tipo)?"\nVagas livres: "+CentrosBase.vagas(a,o)+" de "+CentrosBase.VAGAS[d.nivel]:"");
                    JOptionPane.showMessageDialog(lista,mapa.local==null?descricao:new Object[]{descricao,mapa},d.nome,JOptionPane.PLAIN_MESSAGE);
                }
                lista.repaint();
            });
        }
        lista.addMouseListener(new MouseAdapter(){
            void abrir(MouseEvent ev){if(!ev.isPopupTrigger())return;int i=lista.locationToIndex(ev.getPoint());if(i>=0&&lista.getCellBounds(i,i).contains(ev.getPoint())){lista.setSelectedIndex(i);m.show(lista,ev.getX(),ev.getY());}}
            public void mousePressed(MouseEvent ev){abrir(ev);}public void mouseReleased(MouseEvent ev){abrir(ev);}
        });
    }
    static void atualizar(Component c){((Runnable)((JPanel)c).getClientProperty("refresh")).run();}
    static JPanel atletas(ah clube,Academia a,JTabbedPane abas,boolean desenvolvimento){
        JPanel p=new JPanel(new BorderLayout());
        DefaultListModel<F> modelo=new DefaultListModel<>();JList<F> lista=new JList<F>(modelo){
            private int inicio=-1;
            protected void processMouseEvent(MouseEvent ev){
                if(ev.getID()==MouseEvent.MOUSE_PRESSED && SwingUtilities.isLeftMouseButton(ev))
                    inicio=locationToIndex(ev.getPoint());
                super.processMouseEvent(ev);
            }
            protected void processMouseMotionEvent(MouseEvent ev){
                if(desenvolvimento && ev.getID()==MouseEvent.MOUSE_DRAGGED && SwingUtilities.isLeftMouseButton(ev) && inicio>=0){
                    int fim=locationToIndex(ev.getPoint());
                    if(fim>=0){setSelectionInterval(inicio,fim);ensureIndexIsVisible(fim);}
                }else super.processMouseMotionEvent(ev);
            }
        };
        lista.setCellRenderer(new DefaultListCellRenderer(){public Component getListCellRendererComponent(JList<?> l,Object o,int i,boolean s,boolean f){
            super.getListCellRendererComponent(l,o,i,s,f);F j=(F)o;
            CentrosBase.Avaliacao r=a.avaliacoes.get(j);
            int estimada=CentrosBase.forcaPromocao(j,clube);
            String info="Força estimada "+Math.max(1,estimada-5)+"–"+Math.min(100,estimada+5);
            if(r!=null)info+=r.entrega>JunioresUI.hoje().getTimeInMillis()?String.format(" • entrega %1$td/%1$tm/%1$tY",r.entrega):String.format(" • avaliado em %1$td/%1$tm/%1$tY • força %2$d–%3$d",r.referencia,r.minima,r.maxima);
            if(r!=null && r.entrega>JunioresUI.hoje().getTimeInMillis() && a.anteriores.containsKey(j)){
                CentrosBase.Avaliacao ultimo=a.anteriores.get(j);info+=String.format(" • último %1$td/%1$tm: %2$d–%3$d",ultimo.referencia,ultimo.minima,ultimo.maxima);
            }
            Academia.Obra unidade=a.lotacao.get(j);
            setText((unidade==null?"Sem CT":CentrosBase.dados(a,unidade).nome)+" • "+j.getNome()+" • "+JunioresUI.estrelas(j.fH())+" • "+j.getIdade()+" anos • "+info+(desenvolvimento?" • progresso "+Math.min(100,j.fE())+"%":""));return this;
        }});
        Runnable refresh=()->{
            CentrosBase.migrar(a);
            modelo.clear();
            java.util.List<F> atletas=new java.util.ArrayList<>();
            for(Object obj:a) atletas.add((F)obj);
            atletas.sort(java.util.Comparator.comparing((F j)->{
                Academia.Obra unidade=a.lotacao.get(j);
                return unidade==null?"":CentrosBase.dados(a,unidade).nome;
            }).thenComparing(F::getNome));
            for(F j:atletas)modelo.addElement(j);
        };
        if(desenvolvimento){
            JButton todos=new JButton("Selecionar todos");
            todos.addActionListener(ev->{if(!modelo.isEmpty())lista.setSelectionInterval(0,modelo.size()-1);});
            p.add(todos,BorderLayout.NORTH);
        }else lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.putClientProperty("refresh",refresh);refresh.run();
        JButton acao=new JButton(desenvolvimento?"Solicitar avaliação":"Abrir promoção");
        acao.addActionListener(ev->{F j=lista.getSelectedValue();if(j==null)return;if(desenvolvimento){int feitas=0;
                for(F atleta:lista.getSelectedValuesList())if(avaliar(a,atleta,clube))feitas++;
                JunioresUI.aviso(p,feitas+" avaliação(ões) solicitada(s) de "+lista.getSelectedIndices().length+" selecionado(s). O CT precisa de nível 2 e o atleta precisa estar sem avaliação pendente.");
                lista.repaint();}else {
                a.ds nativo=(a.ds)abas.getComponentAt(3);
                nativo.pJ();JTable tabela=JunioresUI.campo(nativo,"FR",JTable.class);
                int linha=tabela.convertRowIndexToView(a.indexOf(j));
                if(linha>=0){tabela.setRowSelectionInterval(linha,linha);nativo.z(j);nativo.pN();refresh.run();}
            }});
        p.add(new JScrollPane(lista));p.add(acao,BorderLayout.SOUTH);return p;
    }
}
