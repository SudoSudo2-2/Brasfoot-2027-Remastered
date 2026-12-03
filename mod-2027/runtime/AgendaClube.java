package brasil2027;

import best.F;
import best.ah;
import best.f;
import java.time.LocalDate;
import java.util.*;

public final class AgendaClube {
    private AgendaClube() {}
    static final String[] ATIVIDADES={"Confraternização","Recuperação extra","Hidromassagem","Integração do elenco"};
    static final int[] POR_ATLETA={150,80,70,40}, MORAL={4,1,2,3}, ENERGIA={0,5,3,1};
    static final int INTERVALO=7, ANTECEDENCIA=30;
    private static final java.lang.reflect.Field FIM_CONTRATO=campoContrato();
    private static java.lang.reflect.Field campoContrato() {
        try {
            java.lang.reflect.Field campo=F.class.getDeclaredField("eJ");
            campo.setAccessible(true);
            return campo;
        } catch(ReflectiveOperationException ex) { throw new ExceptionInInitializerError(ex); }
    }
    static LocalDate vencimento(F jogador) {
        try {
            long t=FIM_CONTRATO.getLong(jogador);
            return t==0 ? null : java.time.Instant.ofEpochMilli(t).atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        } catch(IllegalAccessException ex) { throw new IllegalStateException(ex); }
    }
    static String descreverPartida(ah clube,best.I jogo,boolean encerrada) {
        boolean casa=jogo.hc()==clube;
        String nome=jogo.hy()==null?"Amistoso":jogo.hy().getNome();
        return "● "+nome+" · "+(casa?"Casa":"Fora")+" · "+(casa?jogo.hd():jogo.hc()).getNome()
            +(encerrada?" · "+jogo.hu()+" × "+jogo.hw():"");
    }
    public static class Atividade {
        long dia, custo;
        int tipo;
        String resultado;
    }
    public static class Estado {
        boolean personalizada, automatica, negociar;
        int minima;
        long ultimaData;
        Set<F> escolhidos=new HashSet<>();
        Map<F,Long> tentativas=new HashMap<>();
        Map<F,String> negociacoes=new HashMap<>();
        List<Atividade> atividades=new ArrayList<>();
        Map<Long,String> historico=new HashMap<>();
        Map<Long,Boolean> treinos=new HashMap<>();
    }
    static Estado estado(ah clube) {
        Gestao.Elenco e=Gestao.elenco(clube);
        if(e.agenda==null) e.agenda=new Estado();
        return e.agenda;
    }
    static boolean elegivel(ah clube,F jogador) {
        return clube!=null && jogador.fg()==clube && !Boolean.TRUE.equals(jogador.gl());
    }
    private static final String SEM_ORCAMENTO="Sem orçamento. Negociação manual disponível.";
    static void selecionar(ah clube,boolean todos,boolean filtrar) {
        Estado e=estado(clube);
        e.personalizada=true;
        e.escolhidos.clear();
        if(todos) for(Object obj:clube.kc()) {
            F jogador=(F)obj;
            if(elegivel(clube,jogador) && (!filtrar || jogador.fi()>=e.minima))e.escolhidos.add(jogador);
        }
    }
    static void registrar(Estado e,long dia,String texto) {
        String antes=e.historico.get(dia);
        e.historico.put(dia,antes==null ? texto : antes+"\n"+texto);
    }
    static String marcar(ah clube,int tipo,LocalDate data) {
        if(tipo<0 || tipo>=ATIVIDADES.length || !data.isAfter(Folha.data(c.a.SR.bb()))) return "Escolha uma data futura.";
        Estado e=estado(clube);
        for(Atividade outra:e.atividades)
            if(Math.abs(outra.dia-data.toEpochDay())<INTERVALO) return "Reserve ao menos sete dias entre atividades.";
        Atividade a=new Atividade();
        a.tipo=tipo; a.dia=data.toEpochDay(); a.custo=(long)POR_ATLETA[tipo]*clube.kc().size();
        e.atividades.add(a);
        return "Agendado para "+data+". Custo na execução: R$ "+a.custo+".";
    }
    static void dia(ah clube,Calendar calendario) {
        LocalDate data=Folha.data(calendario);
        Gestao.Elenco elenco=Gestao.elenco(clube);
        if(Boolean.TRUE.equals(clube.jZ())) {
            Estado agenda=estado(clube);
            if(!agenda.treinos.containsKey(data.toEpochDay())) {
                boolean treino=false;
                for(Object obj:elenco) {
                    F jogador=(F)obj;
                    if(jogador.fo()<=calendario.getTimeInMillis() && jogador.fp()>=45 && Profissional.treina(clube,jogador,calendario)) {
                        treino=true;
                        break;
                    }
                }
                agenda.treinos.put(data.toEpochDay(),treino);
            }
        }
        if(Boolean.TRUE.equals(clube.jZ()) || elenco.financas!=null) Financas.dia(clube,data);
        Profissional.dia(clube,calendario);
        if(clube.ky() instanceof Academia) ((Academia)clube.ky()).atualizar(calendario);
        if(!Boolean.TRUE.equals(clube.jZ()) && elenco.agenda==null) return;
        Estado e=estado(clube);
        long hoje=data.toEpochDay();
        if(e.ultimaData>=hoje) return;
        e.ultimaData=hoje;
        for(Atividade a:e.atividades) {
            if(a.dia!=hoje || a.resultado!=null) continue;
            if(a.custo>clube.kb()) { a.resultado="Cancelada por falta de saldo"; continue; }
            clube.f(a.custo);
            Gestao.ajustarMoral(clube,MORAL[a.tipo]);
            for(Object o:elenco) ((F)o).ak(ENERGIA[a.tipo]);
            a.resultado="Concluída por R$ "+a.custo;
        }
        if(!e.automatica) return;
        e.escolhidos.retainAll(elenco);
        e.negociacoes.keySet().retainAll(elenco);
        e.tentativas.keySet().retainAll(elenco);
        for(F p:e.escolhidos) {
            if(p.fi()<e.minima || !elegivel(clube,p)) continue;
            LocalDate vencimento=vencimento(p);
            if(vencimento==null) continue;
            long fim=vencimento.toEpochDay();
            if(fim<hoje || fim-hoje>ANTECEDENCIA) continue;
            boolean repetir=SEM_ORCAMENTO.equals(e.negociacoes.get(p));
            if(Objects.equals(e.tentativas.get(p),fim) && !repetir) continue;
            e.tentativas.put(p,fim);
            String resposta=renovar(clube,p,e.negociar);
            e.negociacoes.put(p,resposta);
            if(!repetir || !SEM_ORCAMENTO.equals(resposta)) registrar(e,hoje,p.getNome()+" — "+resposta);
        }
    }
    // The native one-year negotiation accepts up to 3% reduction within 60 days.
    static String renovar(ah clube,F p,boolean negociar) {
        if(!elegivel(clube,p) || !clube.kc().contains(p)) return "Fora do elenco próprio.";
        int dias=p.fR(), atual=p.fj();
        boolean pedeAumento=p.getIdade()<26 && atual<p.fk()/180 && Gestao.confianca(p)>=60;
        int valor=negociar ? (pedeAumento ? atual+Math.max(1,atual/20) : Math.max(1,atual-atual*3/100)) : atual;
        if(pedeAumento && !negociar) return "Atleta pede aumento. Abra a negociação manual.";
        if(vencimento(p)==null || vencimento(p).isBefore(Folha.data(c.a.SR.bb())) || dias>60 || valor<=0 || valor>=Math.round(p.fk()*0.25))
            return "Proposta recusada. Abra a negociação manual.";
        if(valor>clube.kb() || Gestao.folha(clube).divida>0) return SEM_ORCAMENTO;
        p.c(Boolean.FALSE); p.fm(); p.a(365L,false); p.ae(valor);
        return (pedeAumento?"Contraproposta aceita":"Renovado por um ano")+" · R$ "+atual+" → R$ "+valor;
    }
    public static void renovacaoOriginal(F p,long prazo,boolean atual) {
        ah clube=p.fg();
        if(!elegivel(clube,p) || !clube.kc().contains(p)) return;
        if(clube.kc() instanceof Gestao.Elenco) {
            Estado agenda=((Gestao.Elenco)clube.kc()).agenda;
            if(agenda!=null && agenda.personalizada) return;
        }
        p.a(prazo,atual);
    }
    private static final ThreadLocal<Boolean> SIMULANDO=new ThreadLocal<>();
    private static final ThreadLocal<Boolean> VIRADA=new ThreadLocal<>();
    public static int iniciarAno(f carreira) {
        if(!Boolean.TRUE.equals(VIRADA.get())) return carreira.az();
        carreira.l(0);
        avancar(carreira,0);
        return 0;
    }
    public static void abrirTemporada(f carreira) {
        if(!Boolean.TRUE.equals(VIRADA.get())) carreira.V();
    }
    public static Boolean controlePartida(ah clube) {
        return Boolean.TRUE.equals(SIMULANDO.get()) ? Boolean.FALSE : clube.jZ();
    }
    public static boolean interfaceAtiva(f carreira) {
        return carreira.bs && !Boolean.TRUE.equals(SIMULANDO.get());
    }
    public static int proxima(f carreira) {
        return Boolean.TRUE.equals(SIMULANDO.get()) ? Math.max(1,carreira.J()) : carreira.az();
    }
    static void fecharDiaLivre(best.a dia) {
        if(dia.e() || !dia.h().isEmpty()) return;
        dia.f(0);
        dia.f(1);
        dia.a(true);
    }
    static void prepararEscalacao(ah clube,best.I jogo) {
        boolean casa=jogo.hc()==clube;
        List titulares=clube.kY(), reservas=clube.kZ();
        boolean completa=titulares!=null && titulares.size()==11 && new HashSet(titulares).size()==11;
        if(completa)for(Object obj:titulares) {
            F p=(F)obj;
            if(!clube.kc().contains(p) || !p.a(jogo,false)){completa=false;break;}
        }
        if(!completa){
            int[] tatica=clube.kj();
            ah.a(clube,jogo,casa?1:2,tatica==null||tatica.length==0?-1:tatica[0],false);
            return;
        }
        (casa?jogo.hl():jogo.hm()).addAll(titulares);
        (casa?jogo.hp():jogo.hq()).addAll(titulares);
        if(reservas!=null)for(Object obj:reservas){
            F p=(F)obj;
            if(clube.kc().contains(p) && !titulares.contains(p) && p.a(jogo,false))
                (casa?jogo.hn():jogo.ho()).add(p);
        }
        clube.I(true);
    }
    static boolean passo(f carreira,LocalDate destino) {
        best.a rodada=(best.a)carreira.R().get(carreira.J());
        LocalDate data=Folha.data(rodada.a());
        if(data.isAfter(destino) || carreira.bk) return false;
        if(!rodada.e() && !rodada.h().isEmpty()) {
            // The quick-match path uses the same engine and postseason dispatch as the native round.
            SIMULANDO.set(true);
            try {
                for(Object item:rodada.h()) {
                    best.I jogo=(best.I)item;
                    for(ah clube:new ah[]{jogo.hc(),jogo.hd()})
                        if(Boolean.TRUE.equals(clube.jZ()) && !clube.kf())
                            prepararEscalacao(clube,jogo);
                }
                ah.kh();
                best.I.he();
                carreira.at();
            } finally { SIMULANDO.remove(); }
            return data.isBefore(destino);
        }
        fecharDiaLivre(rodada);
        if(!data.isBefore(destino)) return false;
        if(carreira.J()+1>=carreira.R().size()) {
            // The native year-end screen owns awards, contract decisions and season setup.
            carreira.ax();
            if(!carreira.bs && carreira.bk) {
                VIRADA.set(true);
                try { carreira.V(); } finally { VIRADA.remove(); }
            }
            return !carreira.bk && !Folha.data(carreira.bb()).isAfter(destino);
        }
        avancar(carreira,carreira.J()+1);
        return true;
    }
    /** Native career cursor advancing to its next fixture; dates between rounds run in order. */
    public static void avancar(f carreira,int destino) {
        int inicio=carreira.J();
        for(int i=inicio;i<=destino;i++) {
            carreira.l(i);
            Calendar dia=carreira.bb();
            if(dia.get(Calendar.MONTH)==Calendar.DECEMBER && carreira.isJogaIntClubes()){
                if(!(carreira.aR() instanceof Intercontinental))Intercontinental.install();
                ((Intercontinental)carreira.aR()).zC();
            }
            for(Object objeto:carreira.P()) {
                ah clube=(ah)objeto;
                if(clube.kc()!=null && !clube.kc().isEmpty()) dia(clube,dia);
            }
            if(i<destino) fecharDiaLivre((best.a)carreira.R().get(i));
        }
        carreira.l(destino);
    }
}
