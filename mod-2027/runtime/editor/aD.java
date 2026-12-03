package d;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;

/** The editor installs this table after constructing its club search panel. */
class aD extends JTable {
    final n Vh;
    aD(n editor,TableModel model){super(model);Vh=editor;}
    @Override public Component prepareRenderer(TableCellRenderer renderer,int row,int col){
        Component c=super.prepareRenderer(renderer,row,col);
        boolean marcada=Color.RED.equals(c.getForeground());
        c.setBackground(isCellSelected(row,col)?new Color(77,53,113):row%2==0?new Color(44,37,57):new Color(33,28,44));
        c.setForeground(marcada?new Color(255,169,162):new Color(242,237,251));return c;
    }
}
