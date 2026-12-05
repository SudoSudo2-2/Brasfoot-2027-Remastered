package brasil2027;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class Apresentacao {
    static final Color NOITE=new Color(23,16,39), PAINEL=new Color(43,32,62), LILAS=new Color(205,186,245);
    private static final Map<String,BufferedImage> imagens=new HashMap<>();

    static BufferedImage imagem(String nome){
        if(!imagens.containsKey(nome)){
            URL url=Apresentacao.class.getResource("/brasil2027/arte/"+nome);
            try{imagens.put(nome,url==null?null:ImageIO.read(url));}
            catch(IOException e){imagens.put(nome,null);}
        }
        return imagens.get(nome);
    }
    static void instalar(){
        Toolkit.getDefaultToolkit().addAWTEventListener(event->{
            if(event instanceof WindowEvent && event.getID()==WindowEvent.WINDOW_OPENED){
                Window w=((WindowEvent)event).getWindow();
                EventQueue.invokeLater(()->abrir(w));
            }else if(event instanceof HierarchyEvent){
                HierarchyEvent h=(HierarchyEvent)event;
                if((h.getChangeFlags()&HierarchyEvent.SHOWING_CHANGED)==0 || !h.getComponent().isShowing())return;
                Component c=h.getComponent();
                if(c instanceof JPanel){
                    Container p=c.getParent();
                    if(p!=null && (c instanceof components.E || c instanceof components.F || p.getLayout() instanceof CardLayout || p instanceof JTabbedPane || 
                            c.getClass().getName().startsWith("a.") && p.getWidth()>0 && c.getWidth()>=p.getWidth()*0.7)){
                        JRootPane root=SwingUtilities.getRootPane(c);if(root!=null)transicao(root);
                    }
                }
            }
        },AWTEvent.WINDOW_EVENT_MASK|AWTEvent.HIERARCHY_EVENT_MASK);
    }
    // Called by the native navigator after it attaches the page, before showing the window.
    public static void exibir(Window janela,boolean visivel){
        if(visivel && janela instanceof RootPaneContainer raiz && prepararPagina(raiz.getContentPane())){
            janela.validate();
            centralizar(janela);
        }
        janela.setVisible(visivel);
    }
    private static boolean prepararPagina(Component c){
        if(c instanceof a.hU || c instanceof a.bV || c instanceof a.dN){
            CarreiraRemaster.observar(c);
            return true;
        }
        if(c instanceof Container container && !c.getClass().getName().startsWith("a.")){
            for(Component filho:container.getComponents())if(prepararPagina(filho))return true;
        }
        return false;
    }
    private static void abrir(Window w){
        if(!(w instanceof RootPaneContainer))return;
        if(w instanceof JFrame){
            JFrame f=(JFrame)w;
            if(f instanceof a.gq)inicio(f);
            if(f.getTitle()!=null && f.getTitle().matches("(?i)brasfoot( 22/?23)?"))f.setTitle("Brasfoot Remastered 2027");
            BufferedImage icon=imagem("icone.png");if(icon!=null)f.setIconImage(icon);
        }
        centralizar(w);
        transicao(((RootPaneContainer)w).getRootPane());
    }
    static void centralizar(Window w){
        if(!(w instanceof Frame || w instanceof Dialog) || w.getType()==Window.Type.POPUP)return;
        if(w instanceof Frame && (((Frame)w).getExtendedState() & Frame.MAXIMIZED_BOTH)!=0)return;
        Rectangle area=TelaUtil.getUsableBounds(w.getGraphicsConfiguration().getDevice());
        w.setLocation(area.x+Math.max(0,(area.width-w.getWidth())/2),
                      area.y+Math.max(0,(area.height-w.getHeight())/2));
    }
    private static final class Cortina extends JComponent {
        long inicio=System.nanoTime();
        public boolean contains(int x,int y){return false;}
        protected void paintComponent(Graphics g){
            float t=Math.min(1f,(System.nanoTime()-inicio)/160000000f);
            g.setColor(new Color(24,13,41,(int)(135*(1-t)*(1-t))));g.fillRect(0,0,getWidth(),getHeight());
        }
    }
    private static void transicao(JRootPane root){
        if(!EventQueue.isDispatchThread()){EventQueue.invokeLater(()->transicao(root));return;}
        if(!root.isShowing() || root.getClientProperty("bf.transicao")!=null)return;
        JLayeredPane pane=root.getLayeredPane();Cortina layer=new Cortina();root.putClientProperty("bf.transicao",layer);
        layer.setBounds(0,0,pane.getWidth(),pane.getHeight());pane.add(layer,Integer.valueOf(JLayeredPane.DRAG_LAYER+1));
        Timer timer=new Timer(16,e->{
            if(System.nanoTime()-layer.inicio>=160000000L || !root.isShowing()){
                ((Timer)e.getSource()).stop();pane.remove(layer);root.putClientProperty("bf.transicao",null);pane.repaint();
            }else layer.repaint();
        });timer.start();
    }
    static class Fundo extends JPanel {
        final BufferedImage img;
        Fundo(String arquivo){img=imagem(arquivo);setBackground(NOITE);}
        protected void paintComponent(Graphics g){
            super.paintComponent(g);
            if(img==null)return;
            double escala=Math.max(getWidth()/(double)img.getWidth(),getHeight()/(double)img.getHeight());
            int largura=(int)Math.ceil(img.getWidth()*escala),altura=(int)Math.ceil(img.getHeight()*escala);
            g.drawImage(img,(getWidth()-largura)/2,(getHeight()-altura)/2,largura,altura,null);
        }
    }
    private static void mapear(Container parent,Map<String,JLabel> acoes){
        for(Component c:parent.getComponents()){
            if(c instanceof JLabel)for(MouseListener l:c.getMouseListeners())acoes.put(l.getClass().getName(),(JLabel)c);
            if(c instanceof Container)mapear((Container)c,acoes);
        }
    }
    private static JButton botao(String nome,JLabel nativo,boolean principal){
        JButton b=new JButton(nome);b.setHorizontalAlignment(SwingConstants.LEFT);b.setFocusPainted(true);
        b.setFont(new Font("Dialog",Font.BOLD,16));b.setForeground(Color.WHITE);b.setBackground(principal?new Color(95,56,160):PAINEL);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(principal?LILAS:new Color(95,78,119)),new EmptyBorder(8,16,8,16)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e->nativo.dispatchEvent(new MouseEvent(nativo,MouseEvent.MOUSE_CLICKED,System.currentTimeMillis(),0,1,1,1,false,MouseEvent.BUTTON1)));
        return b;
    }
    static void inicio(JFrame frame){
        if(frame.getRootPane().getClientProperty("bf.inicio")!=null)return;
        Map<String,JLabel> labels=new HashMap<>();mapear(frame.getContentPane(),labels);
        if(!labels.keySet().containsAll(java.util.Arrays.asList("a.gr","a.gu","a.gs","a.gv")))return;
        frame.getRootPane().putClientProperty("bf.inicio",true);
        Fundo fundo=new Fundo("menu.jpg");fundo.setLayout(new GridBagLayout());
        JPanel bloco=new JPanel();bloco.setOpaque(false);bloco.setLayout(new BoxLayout(bloco,BoxLayout.Y_AXIS));
        JLabel nome=new JLabel("BRASFOOT");nome.setForeground(Color.WHITE);nome.setFont(new Font("Dialog",Font.BOLD,48));
        JLabel ano=new JLabel("REMASTERED 2027");ano.setForeground(LILAS);ano.setFont(new Font("Dialog",Font.BOLD,23));
        bloco.add(nome);bloco.add(ano);bloco.add(Box.createVerticalStrut(25));
        String[][] items={{"Novo jogo","a.gr"},{"Jogo salvo","a.gu"},{"Editor","a.gs"},{"Sair","a.gv"}};
        for(String[] item:items){
            JButton b=botao(item[0],labels.get(item[1]),item==items[0]);b.setMaximumSize(new Dimension(236,44));
            bloco.add(b);bloco.add(Box.createVerticalStrut(7));
        }
        GridBagConstraints pos=new GridBagConstraints();pos.anchor=GridBagConstraints.WEST;pos.weightx=1;pos.insets=new Insets(8,34,8,0);
        fundo.add(bloco,pos);frame.setContentPane(fundo);Rectangle area=frame.getGraphicsConfiguration().getBounds();
        frame.setSize(Math.min(950,area.width-30),Math.min(550,area.height-45));frame.setLocationRelativeTo(null);frame.validate();
    }
    private static void estiloEditor(Component c){
        if(c instanceof JPanel){
            JPanel p=(JPanel)c;
            p.setBackground(PAINEL);
            p.addPropertyChangeListener("background",e->{
                if(!PAINEL.equals(e.getNewValue()))p.setBackground(PAINEL);
            });
        }
        if(c instanceof JLabel){
            c.setForeground(Color.WHITE);
            c.addPropertyChangeListener("foreground",e->{
                if(!Color.WHITE.equals(e.getNewValue()))c.setForeground(Color.WHITE);
            });
        }
        if(c instanceof JPanel)for(Component filho:((JPanel)c).getComponents())estiloEditor(filho);
    }
    public static void editor(d.n frame){
        if(frame.getRootPane().getClientProperty("bf.editor")!=null)return;
        frame.getRootPane().putClientProperty("bf.editor",true);frame.setTitle("Editor · Brasfoot Remastered 2027");
        Container original=frame.getContentPane();
        Fundo fundo=new Fundo("editor.jpg");fundo.setLayout(new GridBagLayout());frame.setContentPane(fundo);
        JPanel centro=new JPanel(new GridBagLayout());centro.setOpaque(false);
        JPanel linha=new JPanel(new GridLayout(1,0,10,0));linha.setOpaque(false);
        for(Component child:original.getComponents())if(child instanceof JPanel){
            JPanel card=(JPanel)child;estiloEditor(card);linha.add(card);
        }
        centro.add(linha);
        JScrollPane scroll=new JScrollPane(centro);scroll.setBorder(null);scroll.setOpaque(false);scroll.getViewport().setOpaque(false);
        fundo.setLayout(new BorderLayout());fundo.add(scroll);
        for(JTable t:new JTable[]{frame.wJ(),frame.wO()})if(t!=null){
            TemaPreto.colunas(t);t.setSelectionBackground(new Color(58,43,99));t.setSelectionForeground(Color.WHITE);
        }
        frame.validate();
    }
}
