package brasil2027;

import best.F;
import best.ah;
import java.util.*;

public final class Gestao {
    private Gestao() {}
    private static final String[] OBRAS = {"CT de treinamento", "Academia de musculação", "Fisioterapia", "Piscina de recuperação", "Banho de gelo", "Hidromassagem"};
    private static final int[] CUSTOS = {180000, 85000, 65000, 80000, 24000, 36000};
    private static final String[] PEDIDOS = {"Podemos receber um bônus pelo esforço do grupo?", "Posso fazer um treino individual acompanhado?", "O clube consegue ajudar na minha adaptação?", "Podemos ter uma sessão extra de recuperação?", "Gostaria de conversar sobre meu espaço no time.", "Podemos trabalhar as finalizações depois do treino?", "O elenco pede um adiantamento de 10% da próxima folha. O que acha?"};
    private static final int[] VALORES = {5000,1200,2000,900,0,800,0};
    @com.esotericsoftware.kryo.DefaultSerializer(ListaClubeSerializer.class)
    public static class Elenco extends ArrayList<Object> {
        private static final long serialVersionUID = 1L;
        final Map<F,Integer> moral = new HashMap<F,Integer>();
        Set<String> premios;
        Map<String,String> conquistas;
        Map<Integer,int[]> rankingContinental;
        final int[] niveis = new int[OBRAS.length];
        Financas.Estado financas;
        Folha.Conta folha;
        ArrayList<Folha.Parcela> parcelas;
        long ultimoPagamento;
        int ultimaRevisao;
        AgendaClube.Estado agenda;
        int quinzenaPedido;
        Map<F,Integer> ausencias;
        Profissional.Estado profissional;
        int mes = -1;
        F autor;
        int pedido;
        boolean respondida;
        public Elenco() {}
        Elenco(Collection<?> membros) { super(membros); }
    }
    static Elenco elenco(ah time) {
        if (time.kc() instanceof Elenco) return (Elenco) time.kc();
        Elenco e = new Elenco(time.kc());
        time.N(e);
        return e;
    }
    static boolean registrarPremio(ah time, String chave) {
        Elenco e = elenco(time);
        if (e.premios == null) e.premios = new HashSet<String>();
        return e.premios.add(chave);
    }
    static Folha.Conta folha(ah time) {
        Elenco e = elenco(time);
        if (e.folha == null) e.folha = new Folha.Conta();
        return e.folha;
    }
    static void ajustarMoral(ah time, int delta) {
        Elenco e = elenco(time);
        for (Object membro : e) {
            F jogador = (F)membro;
            e.moral.put(jogador,Math.max(0,Math.min(100,confianca(jogador)+delta)));
        }
    }
    private static Elenco atualizar(ah time) {
        Elenco e = elenco(time);
        Calendar data = c.a.SR.bb();
        int mes = data.get(Calendar.YEAR)*12 + data.get(Calendar.MONTH);
        int quinzena=mes*2+(data.get(Calendar.DAY_OF_MONTH)>15 ? 1 : 0);
        if (quinzena != e.quinzenaPedido && !e.isEmpty()) {
            e.mes=mes;
            e.quinzenaPedido=quinzena;
            Random sorteio=new Random(31L*quinzena+time.getNome().hashCode());
            F escolhido=null;
            int prioridade=-1;
            for(Object membro:e) {
                F candidato=(F)membro;
                int necessidade=(100-candidato.fp())/2+(100-confianca(candidato))/3+sorteio.nextInt(40);
                if(candidato==e.autor && e.size()>1) continue;
                if(necessidade>prioridade) { escolhido=candidato; prioridade=necessidade; }
            }
            e.autor=escolhido;
            e.pedido=e.autor.fp()<70 ? 3 : confianca(e.autor)<40 ? 4 : sorteio.nextInt(PEDIDOS.length);
            e.respondida = false;
            e.moral.keySet().retainAll(e);
        }
        return e;
    }
    public static int confianca(F jogador) {
        ah time = jogador.fg();
        if (time == null || !(time.kc() instanceof Elenco)) return 50;
        return ((Elenco) time.kc()).moral.getOrDefault(jogador,50);
    }
    public static void resultado(ah time, best.I jogo) {
        time.e(jogo);
        if (!(time.kc() instanceof Elenco)) return;
        Elenco e = atualizar(time);
        int saldo = time == jogo.hc() ? jogo.hu()-jogo.hw() : jogo.hw()-jogo.hu();
        if(saldo>0)Financas.vitoria(time,jogo,Folha.data(c.a.SR.bb()));
        if(Boolean.TRUE.equals(time.jZ()) && jogo.hc()!=null && jogo.hd()!=null) {
            AgendaClube.registrar(AgendaClube.estado(time),Folha.data(c.a.SR.bb()).toEpochDay(),
                AgendaClube.descreverPartida(time,jogo,true));
        }
        if(e.ausencias==null) e.ausencias=new HashMap<>();
        e.ausencias.keySet().retainAll(e);
        for (Object membro : e) {
            F jogador = (F)membro;
            int moral = confianca(jogador);
            int mudanca = saldo > 0 ? 2 : saldo < 0 ? -2 : Integer.signum(50-moral);
            boolean atuou=(time==jogo.hc() ? jogo.hp() : jogo.hq()).contains(jogador);
            int ausente=atuou ? 0 : Math.min(8,e.ausencias.getOrDefault(jogador,0)+1);
            e.ausencias.put(jogador,ausente);
            if(atuou && moral<85) mudanca++;
            if(ausente>=4) mudanca--;
            e.moral.put(jogador, Math.max(0, Math.min(100, moral+mudanca)));
            Profissional.Estado infra=Profissional.estado(time);
            if(atuou && Math.random()*100<Profissional.bonus(infra,6)) jogador.ak(1);
        }
    }
    private static final java.lang.reflect.Field PARTIDA = campoPartida();
    private static java.lang.reflect.Field campoPartida() {
        try {
            java.lang.reflect.Field campo = c.b.class.getDeclaredField("zz");
            campo.setAccessible(true);
            return campo;
        } catch (ReflectiveOperationException ex) { throw new ExceptionInInitializerError(ex); }
    }
    public static double forcaSimulada(c.b simulacao, F jogador) {
        return simulacao.B(jogador) * forca(10,jogador,simulacao);
    }
    public static double forca(int base, F jogador, c.b simulacao) {
        try {
            best.I jogo = (best.I) PARTIDA.get(simulacao);
            if (jogo == null) return base/10.0;
            int moral = confianca(jogador);
            if (jogador.fg() == jogo.hc()) moral = Math.min(100, Math.round(moral*1.10f));
            double defesa=0;
            if(jogador.fg()!=null&&Profissional.grupo(jogador)==1)defesa=Profissional.bonus(Profissional.estado(jogador.fg()),3)*0.01;
            return base/10.0 * (1.0 + (moral-50)*0.002+defesa);
        } catch (IllegalAccessException ex) { throw new IllegalStateException(ex); }
    }
    public static void casa(F jogador) { desgaste(jogador,true); }
    public static void fora(F jogador) { desgaste(jogador,false); }
    private static void desgaste(F jogador, boolean mandante) {
        int antes = jogador.fp();
        jogador.fq();
        int moral = confianca(jogador);
        if (mandante) moral = Math.min(100, Math.round(moral*1.10f));
        ah time = jogador.fg();
        int preparo = 0;
        if (time != null && time.kc() instanceof Elenco) {
            preparo = Profissional.estado(time).niveis[4];
        }
        double chance = (moral-50)*0.006 + preparo*0.025;
        if (Math.random() < Math.abs(chance)) {
            if (chance > 0 && jogador.fp() < antes) jogador.ak(1);
            if (chance < 0) jogador.aj(1);
        }
    }
    public static String consultar(ah time) {
        Elenco e = atualizar(time);
        String divida = Folha.consultar(time);
        if (e.autor == null || e.respondida || !e.contains(e.autor)) return divida;
        return (divida.isEmpty() ? "" : divida+"\n") + e.autor.getNome() + " (" + confianca(e.autor) + "% de confiança) — " + PEDIDOS[e.pedido] + "  R$ " + (e.pedido == 6 ? Folha.parcelaAdiantada(time) : VALORES[e.pedido]);
    }
    public static boolean responder(ah time, int indice, boolean aceitar) {
        if (indice < 0 || consultar(time).isEmpty()) return false;
        if (!Folha.consultar(time).isEmpty()) {
            if (indice == 0) return Folha.responder(time,aceitar);
            indice--;
        }
        if (indice != 0) return false;
        Elenco e = elenco(time);
        if (e.respondida || !e.contains(e.autor)) return false;
        if (aceitar && VALORES[e.pedido] > time.kb()) return false;
        if (aceitar && e.pedido == 6) {
            if (!Folha.adiantar(time)) return false;
        } else if (aceitar) time.f(VALORES[e.pedido]);
        e.moral.put(e.autor, Math.max(0, Math.min(100, confianca(e.autor) + (aceitar ? 5 : -2))));
        if(aceitar && e.pedido==3) e.autor.ak(5);
        e.respondida = true;
        return true;
    }
    public static String instalacoes(ah time) {
        Profissional.Estado e=Profissional.estado(time);
        StringJoiner linhas=new StringJoiner("\n");
        for(int i=0;i<9;i++) linhas.add(Profissional.NOMES[i]+" — nível "+e.niveis[i]+" • "+Profissional.EFEITOS[i]+" +"+Profissional.bonus(e,i)+"%");
        return linhas.toString();
    }
    public static boolean investir(ah time,int indice){return Profissional.investir(time,indice);}
}
