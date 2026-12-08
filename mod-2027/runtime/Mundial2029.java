package brasil2027;

import best.L;
import best.ah;
import best.at;
import est.LoadLigaOptions;
import f.s;
import java.util.*;

/** Quadrennial competition with the 2025 field allocation pending a 2029 REC. */
@SuppressWarnings({"unchecked","rawtypes"})
public final class Mundial2029 extends at {
    private static final long serialVersionUID=202901L;
    private static final int SLOT=91;
    private s league;
    private Mundial2029(){setNome("Mundial de Clubes da FIFA");F(SLOT,7);}

    // Per edition: confederation, points, best round, goal difference, goals.
    static void registrarContinental(at cup) {
        at[] cups={c.a.SR.aI(),c.a.SR.aF(),c.a.SR.aL(),c.a.SR.aO(),c.a.SR.aP(),c.a.SR.aQ()};
        int conf=Arrays.asList(cups).indexOf(cup);
        if(conf<0)return;
        Map<ah,int[]> scores=new HashMap<>();
        Map<ah,Set<Integer>> phases=new HashMap<>();
        for(Object obj:c.a.SR.R()) {
            best.a day=(best.a)obj;
            for(Object game:day.h()) {
                best.I match=(best.I)game;
                if(match.hy()!=cup || match.hc()==null || match.hd()==null || !match.e())continue;
                int phase=0;
                if(match.ht() instanceof f.z) {
                    f.z bracket=(f.z)match.ht();
                    if(bracket.zp()==null)continue;
                    for(Object value:bracket.zp()) {
                        f.G round=(f.G)value;
                        if(round==null || round.zW()==null)continue;
                        if(round.zW().contains(match) || round.zX()!=null && round.zX().contains(match)) {
                            int fixtures=round.zW().size();
                            phase=fixtures==1?4:fixtures==2?3:fixtures==4?2:fixtures==8?1:-1;
                            break;
                        }
                    }
                }
                if(phase<0)continue;
                for(ah team:Arrays.asList(match.hc(),match.hd())) {
                    int[] season=scores.computeIfAbsent(team,k->new int[5]);
                    season[0]=conf;
                    int goals=team==match.hc()?match.hu():match.hw();
                    int conceded=team==match.hc()?match.hw():match.hu();
                    season[1]+=goals>conceded?(conf==0?2:3):goals==conceded?1:0;
                    if(phases.computeIfAbsent(team,k->new HashSet<>()).add(phase))
                        season[1]+=conf!=0?3:phase==0?4:phase==1?5:1;
                    season[2]=Math.max(season[2],phase+1);
                    season[3]+=goals-conceded;season[4]+=goals;
                }
            }
        }
        int year=Temporada.ano();
        for(Map.Entry<ah,int[]> record:scores.entrySet()) {
            Gestao.Elenco club=Gestao.elenco(record.getKey());
            if(club.rankingContinental==null)club.rankingContinental=new HashMap<>();
            club.rankingContinental.keySet().removeIf(y->y<year-4);
            club.rankingContinental.put(year,record.getValue());
        }
    }
    private static int[] coeficiente(ah team,int conf,int year) {
        int[] result=new int[5];
        if(!(team.kc() instanceof Gestao.Elenco))return result;
        Map<Integer,int[]> seasons=((Gestao.Elenco)team.kc()).rankingContinental;
        if(seasons==null)return result;
        for(int y=year-4;y<year;y++) {
            int[] score=seasons.get(y);
            if(score==null || score[0]!=conf)continue;
            result[0]+=score[1];
            if(score[2]>=result[1]) {result[1]=score[2];result[2]=y;}
            result[3]+=score[3];result[4]+=score[4];
        }
        return result;
    }

    public static Mundial2029 start() {
        int year=Temporada.ano();
        if(year<2029 || (year-2029)%4!=0 || !c.a.SR.isJogaIntClubes()) return null;
        for(Object d:c.a.SR.R()) for(Object cup:((best.a)d).t()) if(cup instanceof Mundial2029) return (Mundial2029)cup;
        if(c.a.SR.aI()==null || c.a.SR.aF()==null || c.a.SR.aL()==null || c.a.SR.aO()==null || c.a.SR.aP()==null || c.a.SR.aQ()==null) return null;
        at[] competitions={c.a.SR.aI(),c.a.SR.aF(),c.a.SR.aL(),c.a.SR.aO(),c.a.SR.aP(),c.a.SR.aQ()};
        List[] pools={c.a.SR.aI().yy(),c.a.SR.aF().yy(),c.a.SR.aL().yy(),c.a.SR.aO().yy(),c.a.SR.aP().yy(),c.a.SR.aQ().yy()};
        for(List group:pools) if(group==null || group.isEmpty()) return null;
        int[] quotas={12,6,4,4,4,1};
        String[][] historical={{"parissaintgermain_fr"},{"flarj","palmeiras"},{"al_ahli_ara"},{"pyramidsfc_egi","mamelodisundows_afs"},{"cruzazul_mex","toluca_mex"},{}};
        Map<String,ah> byRef=new HashMap<String,ah>();
        for(Object value:c.a.SR.P()) {ah team=(ah)value;byRef.put(team.jY(),team);}
        ArrayList<ah> entrants=new ArrayList<ah>(), reserves=new ArrayList<ah>();
        for(int i=0;i<6;i++) {
            LinkedHashSet<ah> eligible=new LinkedHashSet<ah>();
            if(year==2029) for(String ref:historical[i]) if(byRef.containsKey(ref)) eligible.add(byRef.get(ref));
            Map<ah,Integer> points=new HashMap<ah,Integer>();
            int season=c.a.SR.H();
            for(Object record:competitions[i].mn()) {
                best.i title=(best.i)record;
                if(title.H()<season-4 || title.H()>=season) continue;
                ah champion=title.ce(), runnerUp=title.cf();
                if(champion!=null) {
                    eligible.add(champion);
                    points.put(champion,points.getOrDefault(champion,0)+2);
                }
                if(runnerUp!=null) points.put(runnerUp,points.getOrDefault(runnerUp,0)+1);
            }
            Map<ah,int[]> sporting=new HashMap<>();
            for(ah team:byRef.values()) {
                int[] score=coeficiente(team,i,year);
                if(score[1]>0)sporting.put(team,score);
            }
            final int[] none=new int[5];
            Comparator<ah> ranking=(left,right)->{
                int[] a=sporting.getOrDefault(left,none),b=sporting.getOrDefault(right,none);
                for(int criterion=0;criterion<a.length;criterion++) {
                    int cmp=Integer.compare(b[criterion],a[criterion]);
                    if(cmp!=0)return cmp;
                }
                int cmp=Integer.compare(points.getOrDefault(right,0),points.getOrDefault(left,0));
                if(cmp!=0)return cmp;
                cmp=Integer.compare(right.getNivel(),left.getNivel());
                return cmp!=0?cmp:left.jY().compareTo(right.jY());
            };
            ArrayList<ah> champions=new ArrayList<ah>(eligible);
            champions.sort(ranking);
            Map<Integer,Integer> countries=new HashMap<Integer,Integer>();
            int remaining=quotas[i];
            for(ah team:champions) if(remaining>0 && !entrants.contains(team)) {
                entrants.add(team);
                countries.put(team.getPais(),countries.getOrDefault(team.getPais(),0)+1);
                remaining--;
            }
            LinkedHashSet<ah> candidates=new LinkedHashSet<ah>(pools[i]);
            candidates.addAll(points.keySet());
            candidates.addAll(sporting.keySet());
            ArrayList<ah> group=new ArrayList<ah>(candidates);
            group.sort(ranking);
            for(ah team:group) {
                if(entrants.contains(team)) continue;
                int count=countries.getOrDefault(team.getPais(),0);
                if(count>=2) continue;
                if(remaining==0) { reserves.add(team); continue; }
                entrants.add(team);
                countries.put(team.getPais(),count+1);
                remaining--;
            }
            if(remaining>0) return null;
        }
        reserves.removeAll(entrants);
        if(reserves.isEmpty()) return null;
        entrants.add(reserves.get(0)); // provisional sporting wildcard while the host berth is unknown
        return create(entrants);
    }

    public static Mundial2029 create(ArrayList<ah> entrants) {
        if(entrants.size()!=32 || new HashSet<ah>(entrants).size()!=32) throw new IllegalArgumentException("32 clubes distintos");
        ArrayList<best.a> slots=new ArrayList<best.a>();int last=-5;
        for(int i=c.a.SR.J();i<c.a.SR.R().size() && slots.size()<7;i++) {
            best.a d=(best.a)c.a.SR.R().get(i);
            if(d.c()>=Calendar.JUNE && !d.e() && d.b()==0 && d.h().isEmpty() && i-last>=3){slots.add(d);last=i;}
        }
        if(slots.size()!=7)return null;
        for(best.a d:slots)d.a(SLOT);
        Mundial2029 cup=new Mundial2029();
        LoadLigaOptions opt=new LoadLigaOptions();
        opt.nTimes=32;opt.nGrupos=8;opt.jogosDentroGrupo=true;opt.numeroTurnos=1;opt.doisTurnos=false;
        opt.numeroTimesMataMata=2;opt.duasVoltasMataMata=new boolean[7];
        opt.nomeLiga=cup.getNome();opt.nomeDivisao=cup.getNome();opt.var0=0;
        cup.league=new s(opt,entrants,0,null,null,null,SLOT,null,false,null,false,cup);
        Premiacao.pagarParticipacaoMundial(cup);
        return cup;
    }
    public boolean cw(int category){return category==1 || category==3 || super.cw(category);}
    public L[] mB(){return league.yY()==null?new L[]{league}:new L[]{league,league.yY()};}
    public String[] mA(){return new String[]{"tr_mundialclubes",getNome()};}
    public String[] b(L stage){return new String[]{"Fase de grupos","Oitavas de final","Quartas de final","Semifinal","Final"};}
}
