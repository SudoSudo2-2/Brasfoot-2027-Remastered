package brasil2027;

import best.I;
import best.L;
import best.ah;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import f.G;
import f.z;

/** Annual six-confederation competition displayed with the original World Cup screen. */
public final class Intercontinental extends f.A {
    private static final long serialVersionUID = 202701L;
    private final ArrayList<z> stages = new ArrayList<z>();
    private int[] dates;
    private ah europe, south, north, second;
    private int year;
    private static final String[] LABELS = {"Eliminatória África–Ásia–Pacífico", "Copa África–Ásia–Pacífico e Dérbi das Américas", "Copa Challenger", "Final intercontinental"};

    public Intercontinental() {setNome("Copa Intercontinental da FIFA");}

    @Override public String[] mA() { return new String[]{"tr_intercontinental", getNome()}; }
    @Override public boolean cw(int category) { return category==1 || super.cw(category); }

    public static void install() {
        if (!c.a.SR.isJogaIntClubes()) return;
        if (!(c.a.SR.aR() instanceof Intercontinental))
            c.a.SR.a(new Intercontinental());
        retomar();
        // The native world-cup trigger may run before Libertadores has a champion.
        for (int i=0;i<c.a.SR.R().size();i++) {
            best.a day=(best.a)c.a.SR.R().get(i);
            if (day.c()==java.util.Calendar.DECEMBER && !day.r().contains("cw"))
                best.a.b(i,1,0);
        }
    }

    public static void retomar() {
        if(c.a.SR!=null && c.a.SR.aR() instanceof Intercontinental cup)
            cup.retomarEtapa();
    }

    private void retomarEtapa() {
        Stage active=null;
        for(int i=stages.size()-1;i>=0;i--) {
            Stage candidate=(Stage)stages.get(i);
            if(!candidate.done) {active=candidate;break;}
        }
        if(active==null || active.zp().isEmpty()) return;
        G round=(G)active.zp().get(0);
        if(round.zW().isEmpty()) return;
        boolean completa=true;
        for(Object item:round.zW()) if(!((I)item).e()) {completa=false;break;}
        if(completa) advance(active);
        else AgendaClube.assegurarPartidasFuturas(round.zW(),96);
    }

    public void zC() {
        if(!stages.isEmpty()) {
            retomarEtapa();
            for(z stage:stages) if(!((Stage)stage).done) return;
        }
        if (c.a.SR.aI()==null || c.a.SR.aF()==null || c.a.SR.aP()==null
                || c.a.SR.aO()==null || c.a.SR.aL()==null || c.a.SR.aQ()==null) return;
        ah eu=c.a.SR.aI().cS(), sa=c.a.SR.aF().cS(), na=c.a.SR.aP().cS();
        ah af=c.a.SR.aO().cS(), as=c.a.SR.aL().cS(), oc=c.a.SR.aQ().cS();
        if (Arrays.asList(eu,sa,na,af,as,oc).contains(null)) return;
        if (year == Temporada.ano() && !stages.isEmpty()) return;
        // These records feed Recopa and continental qualification next season.
        c.a.SR.aI().N(eu); c.a.SR.aF().N(sa); c.a.SR.aP().N(na);
        c.a.SR.aO().N(af); c.a.SR.aL().N(as); c.a.SR.aQ().N(oc);
        start(eu,sa,na,af,as,oc);
    }

    public void start(ah uefa, ah conmebol, ah concacaf, ah caf, ah afc, ah ofc) {
        int season = Temporada.ano();
        if (!stages.isEmpty()) {
            retomarEtapa();
            for(z stage:stages) if(!((Stage)stage).done) return;
            if(year==season) return;
        }
        if (Arrays.asList(uefa,conmebol,concacaf,caf,afc,ofc).contains(null)) return;
        if (new HashSet<ah>(Arrays.asList(uefa,conmebol,concacaf,caf,afc,ofc)).size()!=6) return;
        ArrayList<Integer> slots = new ArrayList<Integer>();
        for (int i=c.a.SR.J(); i<c.a.SR.R().size(); i++) {
            best.a day=(best.a)c.a.SR.R().get(i);
            if (day.e() || day.c()!=java.util.Calendar.DECEMBER || i<=c.a.SR.J()) continue;
            boolean busy=false;
            for(Object value:day.h()) {
                I match=(I)value;
                for(ah entrant:Arrays.asList(uefa,conmebol,concacaf,caf,afc,ofc))
                    if(match.hc()==entrant || match.hd()==entrant) busy=true;
            }
            if(!busy)slots.add(i);
        }
        if (slots.size()<4) return;
        if(dates==null || dates.length!=4) dates=new int[4];
        Arrays.fill(dates,-1);
        for (int i=0;i<4;i++) dates[i]=slots.get(i*(slots.size()-1)/3);
        year=season;
        stages.clear(); europe=uefa; south=conmebol; north=concacaf;
        boolean africaFirst=year%2!=0;
        second=africaFirst?afc:caf;
        draw(africaFirst?caf:afc, ofc);
    }

    private int escolherData(int phase,ah... clubs) {
        if(dates!=null && phase<dates.length && dataLivre(dates[phase],clubs)) return dates[phase];
        for(int i=c.a.SR.J()+1;i<c.a.SR.R().size();i++) if(dataLivre(i,clubs)) return i;
        return -1;
    }

    private boolean dataLivre(int index,ah... clubs) {
        if(index<=c.a.SR.J() || index>=c.a.SR.R().size()) return false;
        best.a day=(best.a)c.a.SR.R().get(index);
        if(day.e()) return false;
        for(Object item:day.h()) {
            I match=(I)item;
            for(ah club:clubs) if(match.hc()==club || match.hd()==club) return false;
        }
        return true;
    }

    private void draw(ah... clubs) {
        int phase=stages.size();
        int index=escolherData(phase,clubs);
        if(index<0) throw new IllegalStateException("Não há data futura para a Copa Intercontinental");
        dates[phase]=index;
        Stage bracket=new Stage(this, clubs.length, phase);
        stages.add(bracket);
        best.a day=(best.a)c.a.SR.R().get(index);
        int original=day.b();
        try {
            day.a(96);
            new G().a(bracket,new ArrayList<ah>(Arrays.asList(clubs)),0,false,0,0,96,false);
        } finally {day.a(original);}
    }

    private void advance(Stage stage) {
        if (stage.done) return;
        G round=(G)stage.zp().get(0);
        ArrayList<ah> wins=new ArrayList<ah>();
        for (Object obj:round.zW()) {
            I m=(I)obj;
            ah winner=m.hu()>m.hw()?m.hc():m.hu()<m.hw()?m.hd():m.hR();
            if(winner==null) return;
            wins.add(winner);
            ah loser=winner==m.hc()?m.hd():m.hc();
            if(stage.phase==1 && ((m.hc()==south && m.hd()==north) || (m.hc()==north && m.hd()==south)))
                Premiacao.pagarIntercontinental(1,m,winner,loser);
            else if(stage.phase==2)
                Premiacao.pagarIntercontinental(2,m,winner,loser);
        }
        round.zY().addAll(wins);
        stage.done=true;
        switch(stage.phase) {
            case 0: draw(second,wins.get(0),south,north); break;
            case 1: draw(wins.get(0),wins.get(1)); break;
            case 2: draw(europe,wins.get(0)); break;
            case 3:
                I finalGame=(I)round.zW().get(0);
                Premiacao.pagarIntercontinental(3,finalGame,wins.get(0),
                        wins.get(0)==finalGame.hc()?finalGame.hd():finalGame.hc());
                new best.i(this,null,wins.get(0),wins.get(0)==finalGame.hc()?finalGame.hd():finalGame.hc());
                break;
            default: throw new IllegalStateException("Fase intercontinental");
        }
    }

    public L[] mB(){return stages.toArray(new L[stages.size()]);}
    public z zD(){return stages.isEmpty()?null:stages.get(0);}
    public z zE(){return stages.size()==4?stages.get(3):null;}
    public String[] b(L stage){return new String[]{stage.is()};}
    public void mr(){if(zE()!=null) zE().z(this);}
    public static final class Stage extends z {
        private static final long serialVersionUID=1L;
        private final Intercontinental cup;
        private final int phase;
        private boolean done;
        Stage(Intercontinental cup,int count,int phase){
            super(null,count,5,0,new boolean[7],cup,-1);
            this.cup=cup;this.phase=phase;
        }
        public String is(){return LABELS[phase];}
        public void pO(){cup.advance(this);}
    }
}

