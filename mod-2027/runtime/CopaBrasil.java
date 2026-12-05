package brasil2027;

import best.I;
import best.Z;
import best.ah;
import f.G;
import f.f;
import f.z;
import java.util.*;

@SuppressWarnings({"unchecked","rawtypes"})
public final class CopaBrasil extends f {
    private static final long serialVersionUID = 202701L;
    private static final String[] FASES = {"Primeira fase","Segunda fase","Terceira fase","Quarta fase","Quinta fase","Oitavas de final","Quartas de final","Semifinais","Final"};
    private final ArrayList<ArrayList<ah>> entradas = new ArrayList<ArrayList<ah>>();
    private int[] datas;
    private int rodada;
    private int ano;
    private ah campeao, vice;
    public static f criar(Z pais) { return pais.jc()==29 ? new CopaBrasil(pais) : new f(pais); }
    private CopaBrasil(Z pais) { super(pais); setNome("Copa do Brasil"); }
    public void a(f copa, ArrayList times, boolean[] pernas) { abrir(times); }
    public void b(f copa, ArrayList times, boolean[] pernas) { abrir(times); }
    public int getnTimes() { return 128; }
    public String[] yh() { return FASES.clone(); }
    public String[] b(best.L fase) { return yh(); }
    public void mr() { if(campeao!=null) super.mr(); }

    private void abrir(ArrayList candidatos) {
        int atual=Temporada.ano();
        if (ano==atual && yf()!=null) return;
        Set<ah> pool=new LinkedHashSet<ah>();
        for(Object obj:c.a.SR.P()) {ah t=(ah)obj;if(t.getPais()==29)pool.add(t);}
        if(pool.size()<128) {super.a(this,candidatos,new boolean[7]);return;}
        List<ah> ranking=new ArrayList<ah>(pool);
        Collections.sort(ranking,Comparator.comparingInt(ah::getNivel).reversed().thenComparing(ah::jY));
        entradas.clear();
        for(int i=0;i<9;i++) entradas.add(new ArrayList<ah>());
        for(ah clube:ranking) if(clube.getDivisao()==1 && entradas.get(4).size()<20) entradas.get(4).add(clube);
        ranking.removeAll(entradas.get(4));
        completar(entradas.get(4),ranking,20);
        if(atual==2027) for(String ref:new String[]{"maringapr","uberlandia_ec","paysandu","anapolisgo_bra","avai_bra","vitoria"})
            for(ah clube:new ArrayList<ah>(ranking)) if(ref.equals(clube.jY())) {entradas.get(2).add(clube);ranking.remove(clube);break;}
        completar(entradas.get(2),ranking,6);
        // Represent each available state before filling remaining projected berths by strength.
        Set<Integer> estados=new HashSet<Integer>();
        for(ah clube:new ArrayList<ah>(ranking)) if(estados.add(clube.getEstado())) {entradas.get(1).add(clube);ranking.remove(clube);}
        completar(entradas.get(1),ranking,66);
        completar(entradas.get(0),ranking,36);
        ano=atual; campeao=null;vice=null;rodada=0;datas=new int[13];
        List dias=c.a.SR.R();
        int ultimo=Math.max(0,c.a.SR.J());
        int[] alvo={5,19,26,40,54,80,131,153,211,232,274,298,338};
        for(int i=0;i<datas.length;i++) {
            int dia=Math.max(ultimo+2,alvo[i]);
            while(dia<dias.size()) {
                best.a livre=(best.a)dias.get(dia);
                if(livre.b()==0 && !livre.e() && livre.h().isEmpty()) break;
                dia++;
            }
            if(dia>=dias.size())throw new IllegalStateException("Calendário da Copa do Brasil incompleto");
            datas[i]=dia;ultimo=dia;
        }
        for(int dia:datas) ((best.a)dias.get(dia)).a(79);
        b(new Chave(this));
        fase(0,Collections.<ah>emptyList());
    }
    private static void completar(List<ah> destino,List<ah> ranking,int tamanho) {
        while(destino.size()<tamanho) destino.add(ranking.remove(0));
    }
    private void fase(int n,List<ah> anteriores) {
        List<ah> times=CopaBrasil2027.participantes(n+1,anteriores,entradas.get(n));
        Collections.shuffle(times);
        boolean volta=CopaBrasil2027.idaVolta(n+1);
        best.a ida=(best.a)c.a.SR.R().get(datas[rodada++]);
        best.a retorno=volta?(best.a)c.a.SR.R().get(datas[rodada++]):null;
        int tipo=ida.b(),tipo2=volta?retorno.b():0;
        try {
            ida.a(78);if(volta)retorno.a(78);
            new G().a(yf(),new ArrayList<ah>(times),n,volta,0,0,78,false);
            yf().fe(n);yf().fg(1);
        } finally {ida.a(tipo);if(volta)retorno.a(tipo2);}
    }
    private void avancar() {
        if(campeao!=null)return;
        int n=yf().zb();
        boolean volta=CopaBrasil2027.idaVolta(n+1);
        if(volta && yf().zr()==1){yf().fg(2);return;}
        G etapa=(G)yf().zp().get(n);
        ArrayList<ah> vencedores=new ArrayList<ah>();
        for(int i=0;i<etapa.zW().size();i++){
            I ida=(I)etapa.zW().get(i);
            I fim=volta?(I)etapa.zX().get(i):ida;
            int saldo=ida.hu()-ida.hw()+(volta?fim.hw()-fim.hu():0);
            ah vencedor=saldo>0?ida.hc():saldo<0?ida.hd():fim.hR();
            if(vencedor==null) {
                // Motor requires the phase to provide a penalty winner in CPU simulations.
                int a,b; Random sorte=new Random();do{a=sorte.nextInt(6);b=sorte.nextInt(6);}while(a==b);
                vencedor=a>b?fim.hc():fim.hd();
            }
            vencedores.add(vencedor);
            if(n==8) {campeao=vencedor;vice=vencedor==ida.hc()?ida.hd():ida.hc();}
        }
        etapa.zY().addAll(vencedores);
        Premiacao.pagarCopaBrasilFase(n+1,etapa.zW(),campeao,vice);
        if(n==8)new best.i(this,null,campeao,vice);else fase(n+1,vencedores);
    }
    public static final class Chave extends z {
        private static final long serialVersionUID=202701L;
        private final CopaBrasil copa;
        Chave(CopaBrasil parent){super(null,128,2,0,new boolean[]{false,false,false,false,true,true,true,true,false},parent,-1);copa=parent;}
        public void pO(){copa.avancar();}
        public String io() {
            int fase = zb();
            String nome = FASES[fase];
            return CopaBrasil2027.idaVolta(fase + 1) ? nome + " - " + zr() + "\u00ba jogo" : nome;
        }
        public String[] zB(){return FASES.clone();}
    }
}

