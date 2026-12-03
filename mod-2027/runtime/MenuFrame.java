package brasil2027;

import javax.swing.JFrame;

/** Prepara a abertura antes que a janela nativa possa pintar o menu original. */
public class MenuFrame extends JFrame {
    @Override public void setVisible(boolean visible){
        if(visible){
            Apresentacao.inicio(this);
            Apresentacao.centralizar(this);
        }
        super.setVisible(visible);
    }
}
