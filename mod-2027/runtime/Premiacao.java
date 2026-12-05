package brasil2027;

import best.G;
import best.I;
import best.ah;
import best.at;
import best.L;
import f.o;
import f.s;
import f.z;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Premiações publicadas em 2026, com estimativa discreta quando não há valor público. */
public final class Premiacao {
    private static final long[][] ESTIMATIVA = {
        {180000, 90000, 45000, 30000},
        {90000, 45000, 22500, 15000},
        {45000, 22500, 11250, 7500},
        {22500, 11250, 5625, 3750},
        {12000, 6000, 3000, 2000}
    };

    private Premiacao() {}

    public static void depoisDoTitulo(at owner, L competition, ah champion, ah runnerUp) {
        if (owner == null || competition == null || champion == null) return;
        String name = (owner.getNome() + " " + competition.getNome()).toLowerCase(Locale.ROOT);
        if (name.contains("copa do nordeste") || name.contains("copa nordeste")) {
            pagarRegional((competition instanceof s) ? (s)competition : null,
                    champion, runnerUp, "nordeste");
            return;
        }
        if (name.contains("copa verde")) {
            pagarRegional((competition instanceof s) ? (s)competition : null,
                    champion, runnerUp, "verde");
            return;
        }
        if (name.contains("sul-sudeste") || name.contains("sul sudeste")) {
            pagarRegional((competition instanceof s) ? (s)competition : null,
                    champion, runnerUp, "sul-sudeste");
            return;
        }
        if (!(owner instanceof o) || !(competition instanceof s)) return;

        o stateOwner = (o)owner;
        s league = (s)competition;
        int state = stateOwner.ir() == null ? -1 : stateOwner.ir().getEstado();
        int division = league.getDivisao();
        int marker = league.ze();
        if (state == 18 && marker == Carioca2027.GRUPO_X) return;
        if (state == 18 && division == 1 && marker == 27032) {
            pagarGuanabara(champion, runnerUp);
            return;
        }
        if (state == 18 && division == 1 && marker == 27033) {
            pagar(champion, "carioca-taca-rio", 1, 100000);
            pagar(runnerUp, "carioca-taca-rio", 2, 50000);
            return;
        }

        List<ah> podium = podium(league, champion, runnerUp);
        pagarParticipacaoEstadual(state, division, league);
        for (int i = 0; i < podium.size(); i++) {
            ah club = podium.get(i);
            int place = i + 1;
            long amount = official(state, division, marker, place);
            if (amount == -1) amount = estimate(division, place);
            if (amount > 0) pagar(club, "estadual-" + state + "-" + division, place, amount);
        }
    }

    public static void pagarGuanabara(ah champion, ah runnerUp) {
        pagar(champion, "carioca-guanabara", 1, 120000);
        pagar(runnerUp, "carioca-guanabara", 2, 60000);
    }

    public static void pagarCopaRio(List<ah> podium) {
        // FERJ announced a R$500,000 pool; the published notice did not split it by place.
        long[] modeledSplit = {300000, 150000, 35000, 15000};
        for (int i = 0; i < podium.size() && i < modeledSplit.length; i++)
            pagar(podium.get(i), "copa-rio", i + 1, modeledSplit[i]);
    }

    /** Cotas da Copa do Brasil: última tabela publicada pela CBF (2026), usada como referência para 2027. */
    public static void pagarCopaBrasilFase(int fase, List<?> partidas, ah campeao, ah vice) {
        if (fase < 1 || fase > 9) return;
        if (fase == 9) {
            pagar(campeao, "copa-brasil", 1, 78000000);
            pagar(vice, "copa-brasil", 2, 34000000);
            return;
        }
        List<ah> clubes = new ArrayList<ah>();
        if (partidas != null) for (Object obj : partidas) {
            if (!(obj instanceof I)) continue;
            I jogo = (I)obj;
            addUnique(clubes, jogo.hc());
            addUnique(clubes, jogo.hd());
        }
        for (ah clube : clubes) {
            long valor = cotaCopaBrasil(fase, clube);
            if (valor > 0) pagar(clube, "copa-brasil-fase-" + fase, 0, valor);
        }
    }

    private static long cotaCopaBrasil(int fase, ah clube) {
        int divisao = clube.getDivisao();
        boolean serieA = divisao == 1;
        boolean serieB = divisao == 2;
        if (fase == 1) return serieA || serieB ? 0 : 400000;
        if (fase == 2) return serieA ? 0 : serieB ? 1380000 : 830000;
        if (fase == 3) return serieA ? 0 : serieB ? 1530000 : 950000;
        if (fase == 4) return serieA ? 0 : serieB ? 1680000 : 1070000;
        if (fase <= 8) return new long[]{0, 0, 0, 0, 2000000, 3000000, 4000000, 9000000, 0}[fase];
        return 0;
    }

    private static void pagarRegional(s league, ah champion, ah runnerUp, String code) {
        if (league != null) {
            for (Object entry : league.yK()) {
                if (!(entry instanceof ah)) continue;
                ah club = (ah)entry;
                long quota = quotaRegional(code, club.getReputacao());
                if (quota > 0) pagar(club, "regional-" + code, 0, quota);
            }
        }
        if ("nordeste".equals(code)) {
            pagarFase(league, code, 2, 500000);
            pagarFase(league, code, 1, 600000);
            pagar(champion, "regional-" + code, 1, 1000000);
            pagar(runnerUp, "regional-" + code, 2, 700000);
        } else if ("verde".equals(code)) {
            pagarFase(league, code, 2, 100000);
            pagarFase(league, code, 1, 250000);
            pagar(champion, "regional-" + code, 1, 400000);
            pagar(runnerUp, "regional-" + code, 2, 250000);
        } else {
            pagarFase(league, code, 1, 200000);
            pagar(champion, "regional-" + code, 1, 500000);
            pagar(runnerUp, "regional-" + code, 2, 250000);
        }
    }

    private static long quotaRegional(String code, int reputation) {
        int group = reputation >= 7 ? 1 : reputation >= 5 ? 2 : reputation >= 3 ? 3 : 4;
        if ("nordeste".equals(code)) {
            long[] installments = {1250000, 675000, 425000, 250000};
            return installments[group - 1] * 2;
        }
        if ("verde".equals(code))
            return new long[]{200000, 125000, 100000, 75000}[group - 1];
        return new long[]{300000, 200000, 150000, 100000}[group - 1];
    }

    private static void pagarFase(s league, String code, int distanceFromFinal, long amount) {
        if (league == null) return;
        for (ah club : participantesDaFase(league, distanceFromFinal))
            pagar(club, "regional-" + code, 10 + distanceFromFinal, amount);
    }

    private static List<ah> participantesDaFase(s league, int distanceFromFinal) {
        List<ah> result = new ArrayList<ah>();
        if (league.yY() == null) return result;
        z bracket = league.yY();
        List rounds = bracket.zp();
        if (rounds == null || rounds.size() < 2) return result;
        int finalIndex = bracket.zb();
        if (finalIndex < 1 || finalIndex >= rounds.size()) finalIndex = rounds.size() - 1;
        int index = finalIndex - distanceFromFinal;
        if (index < 0 || index >= rounds.size() || !(rounds.get(index) instanceof f.G)) return result;
        List matches = ((f.G)rounds.get(index)).zW();
        if (matches == null) return result;
        for (Object match : matches) {
            if (!(match instanceof I)) continue;
            I game = (I)match;
            addUnique(result, game.hc());
            addUnique(result, game.hd());
        }
        return result;
    }

    static long premioDeCampeao(at owner, L competition, ah clube) {
        if(competition==null || owner==null)return -1;
        String name=(owner.getNome()+" "+competition.getNome()).toLowerCase(Locale.ROOT);
        if(name.contains("copa do brasil"))return 78000000;
        int serie=clube.getDivisao();
        if(owner.b()==1 && serie>=0 && serie<best.aq.sr.length && best.aq.sr[serie].length>0)return best.aq.sr[serie][0];
        if(owner.b()==3 && owner.ip()==1 && best.aq.su.length>0 && !(owner instanceof o))return best.aq.su[0];
        if(name.contains("copa do nordeste") || name.contains("copa nordeste"))return 1000000;
        if(name.contains("copa verde"))return 400000;
        if(name.contains("sul-sudeste") || name.contains("sul sudeste"))return 500000;
        if(name.contains("copa rio") && !name.contains("rio grande"))return 300000;
        if(!(owner instanceof o estadual) || !(competition instanceof s liga) || estadual.ir()==null)return -1;
        int uf=estadual.ir().getEstado(), divisao=liga.getDivisao(), fase=liga.ze();
        if(uf==18 && fase==Carioca2027.GRUPO_X)return -1;
        if(uf==18 && divisao==1 && fase==27032)return 120000;
        if(uf==18 && divisao==1 && fase==27033)return 100000;
        long valor=official(uf,divisao,fase,1);
        return valor==-1?estimate(divisao,1):Math.max(0,valor);
    }
    private static long official(int state, int division, int marker, int place) {
        if (state == 18) {
            if (division == 1 && marker == 7) return place == 1 ? 10000000 : place == 2 ? 5000000 : -1;
            if (division == 3) return value(new long[]{200000, 100000, 60000, 40000}, place);
            if (division == 4) return value(new long[]{150000, 75000, 45000, 30000}, place);
            if (division == 5) return value(new long[]{110000, 66000, 30000, 14000}, place);
        }
        if (state == 0 && division == 1) return value(new long[]{120000, 100000, 80000, -2}, place);
        if (state == 0 && division == 2) return value(new long[]{40000, 25000, -1, -1}, place);
        if (state == 1 && division == 1) return place == 1 ? 100000 : -1;
        if (state == 3 && division == 1) return place == 1 ? 200000 : -1;
        if (state == 3 && division == 2) return place == 1 ? 100000 : -1;
        if (state == 4 && division == 1) return value(new long[]{400000, 300000, 200000, 100000}, place);
        if (state == 5 && division == 1) return place == 1 ? 200000 : -1;
        if (state == 6 && division == 1) return value(new long[]{1000000, 250000, 150000, 100000}, place);
        if (state == 7 && division == 1) return value(new long[]{455000, 383000, 288000, 260000}, place);
        if (state == 8 && division == 1) return place == 1 ? 500000 : -1;
        if (state == 11 && division == 1) return value(new long[]{70000, 30000, -2, -2}, place);
        if (state == 14 && division == 1) return value(new long[]{100000, 50000, -1, -1}, place);
        if (state == 16 && division == 1) return value(new long[]{150000, 50000, -2, 20000}, place);
        if (state == 19 && division == 2) return value(new long[]{40000, 20000, -1, -1}, place);
        if (state == 21 && division == 1) return value(new long[]{100000, 50000, 35000, 25000}, place);
        if (state == 24 && division == 1) return value(new long[]{150000, 100000, 60000, 60000, 50000, 50000, 50000, 50000, 40000, 40000}, place);
        if (state == 25 && division == 1) return place == 1 ? 5000000 : -1;
        if (state == 26 && division == 1) return value(new long[]{100000, 50000}, place);
        return -1;
    }

    private static long value(long[] prizes, int place) {
        if (place < 1 || place > prizes.length) return -1;
        return prizes[place - 1];
    }

    private static void pagarParticipacaoEstadual(int state, int division, s league) {
        long amount = 0;
        if (state == 0 && division == 1) amount = 50000;
        if (state == 0 && division == 2 && !league.yK().isEmpty()) amount = 200000 / league.yK().size();
        if (state == 11 && division == 1) amount = 10000;
        if (amount <= 0) return;
        for (Object entry : league.yK())
            if (entry instanceof ah) pagar((ah)entry, "estadual-participacao-" + state + "-" + division, 0, amount);
    }

    private static long estimate(int division, int place) {
        if (place < 1) return 0;
        if (division == 1 && place >= 5 && place <= 14) return 12000;
        int tier = Math.max(0, Math.min(ESTIMATIVA.length - 1, division - 1));
        return place <= ESTIMATIVA[tier].length ? ESTIMATIVA[tier][place - 1] : 0;
    }

    private static List<ah> podium(s league, ah champion, ah runnerUp) {
        List<ah> result = new ArrayList<ah>();
        addUnique(result, champion);
        addUnique(result, runnerUp);
        List<ah> losers = perdedoresDaFase(league, 1);
        Collections.sort(losers, new Comparator<ah>() {
            public int compare(ah left, ah right) {
                return Integer.compare(classificacao(league, left), classificacao(league, right));
            }
        });
        for (ah loser : losers) addUnique(result, loser);
        int state = league.ir() == null ? -1 : league.ir().getEstado();
        int extraPlaces = state == 24 ? 10 : state == 25 ? 14 : 0;
        if (extraPlaces > result.size()) {
            for (Object group : league.yQ()) {
                if (!(group instanceof G)) continue;
                for (Object club : ((G)group).gR())
                    if (club instanceof ah) addUnique(result, (ah)club);
                if (result.size() >= extraPlaces) break;
            }
        }
        return result;
    }

    private static int classificacao(s league, ah club) {
        if (league.yQ() != null) {
            int offset = 0;
            for (Object entry : league.yQ()) {
                if (!(entry instanceof G)) continue;
                List ranking = ((G)entry).gR();
                int rank = ranking.indexOf(club);
                if (rank >= 0) return offset + rank;
                offset += ranking.size();
            }
        }
        int position = league.yK().indexOf(club);
        return position < 0 ? Integer.MAX_VALUE : position;
    }

    private static List<ah> perdedoresDaFase(s league, int distanceFromFinal) {
        List<ah> result = new ArrayList<ah>();
        if (league == null || league.yY() == null) return result;
        z bracket = league.yY();
        List rounds = bracket.zp();
        if (rounds == null || rounds.size() < 2) return result;
        int finalIndex = bracket.zb();
        if (finalIndex < 1 || finalIndex >= rounds.size()) finalIndex = rounds.size() - 1;
        int index = finalIndex - distanceFromFinal;
        if (index < 0 || index >= rounds.size() || !(rounds.get(index) instanceof f.G)) return result;
        f.G round = (f.G)rounds.get(index);
        List firstLeg = round.zW();
        List secondLeg = round.zX();
        if (firstLeg == null) return result;
        for (int i = 0; i < firstLeg.size(); i++) {
            if (!(firstLeg.get(i) instanceof I)) continue;
            I first = (I)firstLeg.get(i);
            I second = secondLeg != null && i < secondLeg.size() && secondLeg.get(i) instanceof I
                    ? (I)secondLeg.get(i) : null;
            ah winner = vencedor(first, second);
            ah loser = winner == first.hc() ? first.hd() : winner == first.hd() ? first.hc() : null;
            addUnique(result, loser);
        }
        return result;
    }

    private static ah vencedor(I first, I second) {
        if (first == null || first.hc() == null || first.hd() == null) return null;
        if (second == null) return first.hR();
        int margin = first.hu() + second.hw() - first.hw() - second.hu();
        if (margin > 0) return first.hc();
        if (margin < 0) return first.hd();
        return second.hR();
    }

    private static void addUnique(List<ah> list, ah club) {
        if (club != null && !list.contains(club)) list.add(club);
    }

    private static void pagar(ah club, String competition, int place, long amount) {
        if (club == null || amount <= 0) return;
        String key = Temporada.ano() + "/" + competition + "/" + place;
        if (Gestao.registrarPremio(club, key)) club.f(-amount);
    }
}
