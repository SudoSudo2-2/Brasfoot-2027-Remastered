package brasil2027;

import best.G;
import best.I;
import best.ah;
import f.s;
import f.z;
import java.util.*;

/** Repescagem entre os segundos da Sul-Americana e os terceiros da Libertadores. */
@SuppressWarnings({"rawtypes","unchecked"})
public final class Repescagem extends z {
    private static final long serialVersionUID = 202702L;
    private final s groups;
    private final z lastSixteen;
    private final ArrayList<ah> leaders = new ArrayList<ah>();
    private boolean completed;

    private Repescagem(s groups, z next) {
        super(groups,16,next.b(),0,new boolean[]{true},next.yT(),-1);
        this.groups=groups;
        lastSixteen=next;
    }

    public static void start(f.G round,z next,ArrayList ignored,int phase,boolean legs,
                             int start,int end,int type,boolean extra) {
        s groups=(s)next.zy();
        s libertadores=c.a.SR.aF().yd();
        Repescagem playoff=new Repescagem(groups,next);
        ArrayList<ah> seconds=ranked(groups,1),thirds=ranked(libertadores,2);
        Collections.reverse(thirds);
        playoff.leaders.addAll(ranked(groups,0));
        ArrayList<ah> pairs=new ArrayList<ah>();
        for(int i=0;i<8;i++) {pairs.add(thirds.get(i));pairs.add(seconds.get(i));}
        ArrayList<Integer> reserved=new ArrayList<Integer>();
        for(int i=c.a.SR.J()+1;i<c.a.SR.R().size() && reserved.size()<2;i++) {
            best.a day=(best.a)c.a.SR.R().get(i);
            if(day.e() || day.b()!=0 || !day.h().isEmpty()) continue;
            if(!reserved.isEmpty() && i-reserved.get(0)<3) continue;
            reserved.add(i);
        }
        if(reserved.size()!=2) throw new IllegalStateException("Datas da repescagem indisponíveis");
        for(int i:reserved) ((best.a)c.a.SR.R().get(i)).a(76);
        try {round.a(playoff,pairs,0,true,0,0,76,false);}
        finally {for(int i:reserved) ((best.a)c.a.SR.R().get(i)).a(0);}
        groups.c(playoff);
        playoff.fe(0);
        playoff.fg(1);
    }

    public static void retomar() {
        if(c.a.SR==null || c.a.SR.aH()==null) return;
        for(best.L phase:c.a.SR.aH().mB()) if(phase instanceof s groups) {
            f.z next=groups.yY();
            if(next instanceof Repescagem playoff) playoff.retomarEtapa();
        }
    }

    private void retomarEtapa() {
        if(completed || zp().isEmpty() || !(zp().get(0) instanceof f.G round)) return;
        if(zr()==1 && todasJogadas(round.zW())) pO();
        if(zr()>=2) {
            if(todasJogadas(round.zX())) pO();
            else AgendaClube.assegurarPartidasFuturas(round.zX(),76);
        }
    }

    private static boolean todasJogadas(List matches) {
        if(matches==null || matches.isEmpty()) return false;
        for(Object item:matches) if(!(item instanceof I jogo) || !jogo.e()) return false;
        return true;
    }

    private static ArrayList<ah> ranked(s league,int position) {
        ArrayList<ah> clubs=new ArrayList<ah>();
        final Map<ah,int[]> totals=new HashMap<ah,int[]>();
        for(Object value:league.yQ()) {
            ah club=(ah)((G)value).gR().get(position);
            clubs.add(club);totals.put(club,new int[4]);
        }
        for(Object index:league.yF()) for(Object value:((best.a)c.a.SR.R().get((Integer)index)).h()) {
            I match=(I)value;
            if(match.ht()!=league) continue;
            tally(totals.get(match.hc()),match.hu(),match.hw(),false);
            tally(totals.get(match.hd()),match.hw(),match.hu(),true);
        }
        Collections.sort(clubs,(left,right)->{
            for(int i=0;i<4;i++) {
                int cmp=Integer.compare(totals.get(right)[i],totals.get(left)[i]);
                if(cmp!=0) return cmp;
            }
            return left.jY().compareTo(right.jY());
        });
        return clubs;
    }

    private static void tally(int[] totals,int goals,int against,boolean away) {
        if(totals==null) return;
        totals[0]+=goals>against ? 3 : goals==against ? 1 : 0;
        totals[1]+=goals-against;totals[2]+=goals;
        if(away) totals[3]+=goals;
    }

    public void pO() {
        if(completed || zp().isEmpty()) return;
        f.G round=(f.G)zp().get(0);
        if(zr()==1) {
            if(!todasJogadas(round.zW())) return;
            fg(2);
            AgendaClube.assegurarPartidasFuturas(round.zX(),76);
            return;
        }
        if(zr()<2 || !todasJogadas(round.zW()) || !todasJogadas(round.zX())) return;
        ArrayList<ah> pairs=new ArrayList<ah>();
        ArrayList<ah> winners=new ArrayList<ah>();
        for(int i=0;i<8;i++) {
            I first=(I)round.zW().get(i),second=(I)round.zX().get(i);
            int margin=first.hu()+second.hw()-first.hw()-second.hu();
            ah winner=margin>0?first.hc():margin<0?first.hd():second.hR();
            if(winner==null) return;
            winners.add(winner);
        }
        round.zY().addAll(winners);
        Collections.shuffle(leaders);
        for(int i=0;i<8;i++){pairs.add(winners.get(i));pairs.add(leaders.get(i));}
        groups.c(lastSixteen);
        new f.G().a(lastSixteen,pairs,0,true,0,0,lastSixteen.b(),false);
        completed=true;
    }
    public String is(){return "Playoffs das oitavas";}
}
