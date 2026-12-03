package brasil2027;

import a.ds;
import best.F;
import best.ah;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;

public final class TabelaAcademia extends b.N {
    private final ah clube;
    private static final int FORCA=11;
    private static final int[] LARGURA={24,30,56,131,41,28,114,78,74,101,74,105};

    public TabelaAcademia(ah clube,ds painel){
        super(clube,painel);
        this.clube=clube;
        SwingUtilities.invokeLater(()->configurar(painel));
    }

    public int getColumnCount(){return super.getColumnCount()+1;}
    public String getColumnName(int col){
        return col==FORCA?"Força estimada":super.getColumnName(col);
    }
    public Class<?> getColumnClass(int col){
        return col==FORCA?Integer.class:super.getColumnClass(col);
    }
    public Object getValueAt(int row,int col){
        Object atleta=super.getValueAt(row,col);
        if(col!=FORCA || atleta==null)return atleta;
        return CentrosBase.forcaPromocao((F)atleta,clube);
    }

    private void configurar(ds painel){
        JTable tabela=JunioresUI.campo(painel,"FR",JTable.class);
        if(tabela.getModel()!=this)return;
        JScrollPane scroll=JunioresUI.campo(painel,"ut",JScrollPane.class);
        if(!Boolean.TRUE.equals(painel.getClientProperty("bf.academia.layout"))){
            painel.putClientProperty("bf.academia.layout",true);
            JPanel cabecalho=JunioresUI.campo(painel,"vd",JPanel.class);
            JPanel botoes=new JPanel(new FlowLayout(FlowLayout.LEADING,8,2));
            botoes.setOpaque(false);
            for(String campo:new String[]{"FQ","FP","FN","FO"})
                botoes.add(JunioresUI.campo(painel,campo,JButton.class));
            painel.removeAll();
            painel.setLayout(new BorderLayout(0,8));
            painel.setBorder(BorderFactory.createEmptyBorder(8,12,8,12));
            painel.add(cabecalho,BorderLayout.NORTH);
            painel.add(scroll,BorderLayout.CENTER);
            painel.add(botoes,BorderLayout.SOUTH);
            scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            scroll.getHorizontalScrollBar().setUnitIncrement(32);
        }
        tabela.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabela.setRowHeight(Math.max(25,tabela.getFontMetrics(tabela.getFont()).getHeight()+8));
        for(int i=0;i<LARGURA.length;i++){
            TableColumn c=tabela.getColumnModel().getColumn(i);
            int header=tabela.getTableHeader().getFontMetrics(tabela.getTableHeader().getFont()).stringWidth(getColumnName(i));
            int largura=Math.max(header+14,LARGURA[i]);
            c.setPreferredWidth(largura);
            c.setWidth(largura);
        }
        tabela.getColumnModel().getColumn(7).setCellRenderer(new Potencial());
        painel.revalidate();
        painel.repaint();
    }

    private static final class Potencial extends DefaultTableCellRenderer{
        public Component getTableCellRendererComponent(JTable t,Object v,boolean selected,boolean focus,int row,int col){
            super.getTableCellRendererComponent(t,v,selected,focus,row,col);
            int meias=Math.clamp(((F)v).fH(),0,10);
            setText("★".repeat(meias/2)+(meias%2==1?"½":""));
            setHorizontalAlignment(CENTER);
            setToolTipText(JunioresUI.estrelas(meias)+" de 5");
            return this;
        }
    }
}
