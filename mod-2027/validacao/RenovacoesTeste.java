package brasil2027;

import best.F;
import best.ah;
import java.time.*;
import java.util.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public final class RenovacoesTeste {
    static void verificar(boolean condicao,String mensagem) {if(!condicao)throw new AssertionError(mensagem);}
    static F adicionar(ah clube,String nome,int forca) {
        F p=new F(); p.setNome(nome); p.n(clube); p.setIdade(29); p.ad(forca);p.ae(1000);p.af(100000);p.a(10,true);
        clube.kc().add(p);return p;
    }
    static void manual(F p)throws Exception {
        JDialog janela=new JDialog();
        a.fy painel=new a.fy(janela,p);
        java.lang.reflect.Field confirmar=a.fy.class.getDeclaredField("ID");
        confirmar.setAccessible(true);
        ((JButton)confirmar.get(painel)).doClick();
        janela.dispose();
    }
    static JButton botao(Container c,String texto) {
        for(Component item:c.getComponents()){
            if(item instanceof JButton && texto.equals(((JButton)item).getText()))return (JButton)item;
            if(item instanceof Container){JButton b=botao((Container)item,texto);if(b!=null)return b;}
        }
        return null;
    }
    static int dias(Container c) {
        int total=0;
        for(Component item:c.getComponents()){
            if(item instanceof JButton && String.valueOf(((JButton)item).getText()).startsWith("<html><center>"))total++;
            else if(item instanceof Container)total+=dias((Container)item);
        }
        return total;
    }
    static void navegar(ah clube)throws Exception {
        Throwable[] erro={null};
        AWTEventListener evento=ev->{
            if(ev.getID()!=WindowEvent.WINDOW_OPENED || !(ev.getSource() instanceof JDialog))return;
            JDialog dlg=(JDialog)ev.getSource();
            if(!dlg.getTitle().startsWith("Calendário"))return;
            SwingUtilities.invokeLater(()->{
                try {
                    verificar(dias(dlg)==29,"fevereiro bissexto na grade");
                    botao(dlg,"− Ano").doClick();verificar(dias(dlg)==28,"fevereiro comum na grade");
                    botao(dlg,"‹").doClick();verificar(dias(dlg)==31,"janeiro");
                    botao(dlg,"‹").doClick();verificar(dias(dlg)==31,"dezembro do ano anterior");
                    botao(dlg,"‹").doClick();verificar(dias(dlg)==30,"novembro");
                }catch(Throwable ex){erro[0]=ex;}finally{dlg.dispose();}
            });
        };
        Toolkit.getDefaultToolkit().addAWTEventListener(evento,AWTEvent.WINDOW_EVENT_MASK);
        try{SwingUtilities.invokeAndWait(()->new AgendaUI.Calendario(new JPanel(),clube));}
        finally{Toolkit.getDefaultToolkit().removeAWTEventListener(evento);}
        if(erro[0]!=null)throw new AssertionError(erro[0]);
    }
    static String intervalo(boolean normal) {
        c.a.SR=new best.f();
        c.a.SR.setSalarioMensal(true);
        for(int i=0;i<5;i++){best.a data=new best.a();data.a(2028,Calendar.FEBRUARY,26+i);c.a.SR.a(data);}
        c.a.SR.l(0);
        ah clube=new ah(){public boolean bY(int mes){return false;}};
        clube.bX(1);clube.k(Boolean.TRUE);clube.e(100);
        c.a.SR.P().add(clube);c.a.SR.aN().add(clube);
        F p=adicionar(clube,"Titular",50);p.ae(60);
        best.a.b(1,2,0);
        best.a fim=(best.a)c.a.SR.R().get(4);fim.a(1);
        best.I partida=new best.I();partida.s(clube);partida.t(new ah());fim.a(partida);
        LocalDate destino=Folha.data(fim.a());
        AgendaClube.marcar(clube,1,AgendaUI.hoje().plusDays(2));
        if(normal)verificar(c.a.SR.az()==4,"entrada nativa da próxima rodada");
        else while(c.a.SR.J()<4)verificar(AgendaClube.passo(c.a.SR,destino),"avanço diário");
        AgendaClube.Estado agenda=AgendaClube.estado(clube);
        verificar(clube.kb()==40 && "Cancelada por falta de saldo".equals(agenda.atividades.get(0).resultado),"ordem folha antes de atividade");
        return AgendaUI.hoje()+" "+p.fp()+" "+p.fi()+" "+Profissional.estado(clube).xp.get(p)+" "+Gestao.confianca(p)+" "+clube.kb()+" "+agenda.historico;
    }
    public static void main(String[] args)throws Exception {
        c.a.SR=new best.f();
        for(int i=0;i<5;i++){best.a d=new best.a();d.a(2028,Calendar.FEBRUARY,26+i);c.a.SR.a(d);}
        c.a.SR.l(0);
        ah clube=new ah();clube.bX(1);clube.k(Boolean.TRUE);clube.e(100000);
        F a=adicionar(clube,"Titular",65), b=adicionar(clube,"Reserva",35),jovem=adicionar(clube,"Revelação",52);
        AgendaClube.Estado e=AgendaClube.estado(clube);
        verificar(!e.negociar,"Manter padrão");
        e.automatica=true;e.minima=50;
        AgendaClube.selecionar(clube,true,true);
        verificar(e.escolhidos.size()==2 && !e.escolhidos.contains(b),"seleção por força");
        AgendaClube.selecionar(clube,true,false);verificar(e.escolhidos.size()==3,"todos");
        AgendaClube.selecionar(clube,false,false);verificar(e.escolhidos.isEmpty(),"nenhum");
        e.escolhidos.add(a);
        LocalDate fim=AgendaClube.vencimento(a);
        AgendaClube.dia(clube,c.a.SR.bb());AgendaClube.dia(clube,c.a.SR.bb());
        verificar(AgendaClube.vencimento(a).equals(fim.plusDays(365)) && a.fj()==1000,"individual, manter e idempotência");
        verificar(AgendaClube.vencimento(b).equals(fim),"preservado não selecionado");
        AgendaClube.renovacaoOriginal(b,180,true);verificar(AgendaClube.vencimento(b).equals(fim),"política substitui renovação geral");
        verificar(AgendaClube.renovar(clube,b,true).startsWith("Renovado") && b.fj()==970,"negociação para baixo");
        jovem.setIdade(21);jovem.af(1000000);Gestao.elenco(clube).moral.put(jovem,70);
        verificar(AgendaClube.renovar(clube,jovem,false).contains("aumento")&&AgendaClube.vencimento(jovem).equals(fim),"recusa em manter");
        verificar(AgendaClube.renovar(clube,jovem,true).startsWith("Contraproposta")&&jovem.fj()==1050,"contraproposta");
        F manual=adicionar(clube,"Manual",45);
        clube.e(0);verificar(AgendaClube.renovar(clube,manual,true).contains("orçamento") && manual.fj()==1000 && AgendaClube.vencimento(manual).equals(fim),"sem orçamento");
        clube.e(100000);
        if(!java.awt.GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeAndWait(()->{try{manual(manual);}catch(Exception ex){throw new IllegalStateException(ex);}});
            verificar(AgendaClube.vencimento(manual).equals(fim.plusDays(180)),"botão do diálogo nativo manual");
            navegar(clube);
        }
        c.a.SR.l(3);verificar(AgendaUI.hoje().equals(LocalDate.of(2028,2,29)),"bissexto");
        c.a.SR.l(4);verificar(AgendaUI.hoje().equals(LocalDate.of(2028,3,1)),"março");
        verificar(intervalo(true).equals(intervalo(false)),"equivalência entre o motor normal e o calendário");
        System.out.println("Renovações individual, lote, filtro, recusa, contraproposta, verba e calendário bissexto OK. Manual Swing: "+!java.awt.GraphicsEnvironment.isHeadless());
    }
}





