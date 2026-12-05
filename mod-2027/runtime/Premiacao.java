package brasil2027;

import best.G;
import best.I;
import best.ah;
import best.at;
import best.L;
import f.o;
import f.s;
import f.z;
import components.y;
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
        if (pagarInternacionais(owner, competition, champion, runnerUp, name)) return;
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
            // A CBF suspendeu a Copa Sul-Sudeste em 2027; não creditar a verba de 2026.
            if (Temporada.ano() == 2027) return;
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

    private static boolean pagarInternacionais(at owner, L competition, ah champion,
            ah runnerUp, String name) {
        String ids = name;
        String[] keys = owner.mA();
        if (keys != null) for (String key : keys)
            if (key != null) ids += " " + key.toLowerCase(Locale.ROOT);
        if (ids.contains("tr_libertadores")) {
            pagarConmebol(owner, competition, "libertadores", champion, runnerUp);
            return true;
        }
        if (ids.contains("tr_sulamericana")) {
            pagarConmebol(owner, competition, "sul-americana", champion, runnerUp);
            return true;
        }
        if (owner instanceof Mundial2029 || ids.contains("tr_mundialclubes")) {
            if (owner instanceof Mundial2029)
                pagarMundial((Mundial2029)owner, champion, runnerUp);
            return true;
        }
        if (ids.contains("tr_recopasulamaericana") || name.contains("recopa sul-americana")) {
            if (eventoFinal(owner, competition, champion)) {
                pagar(champion, "recopa-sul-americana", 1, usd(1800000));
                pagar(runnerUp, "recopa-sul-americana", 2, usd(900000));
            }
            return true;
        }
        if (name.contains("supercopa rei") || ids.contains("tr_supercopa")) {
            if (eventoFinal(owner, competition, champion)) {
                pagar(champion, "supercopa-rei", 1, 6350000 + usd(1000000));
                pagar(runnerUp, "supercopa-rei", 2, 6350000);
            }
            return true;
        }
        if (ids.contains("tr_ligacampeoes")) {
            pagarUefa(owner, competition, champion, runnerUp);
            return true;
        }
        if (ids.contains("tr_ligaafc")) {
            pagarAfc(owner, competition, champion, runnerUp);
            return true;
        }
        if (ids.contains("tr_ligacaf")) {
            pagarCaf(owner, competition, champion, runnerUp);
            return true;
        }
        if (ids.contains("tr_ligaconcacaf")) {
            if (eventoFinal(owner, competition, champion))
                pagar(champion, "concacaf-champions-cup", 1, usd(5000000));
            return true;
        }
        if (ids.contains("tr_ligaofc")) return true; // Sem prêmio monetário público localizado.
        if (owner instanceof Intercontinental) return true; // Pago ao avançar cada chave da FIFA.
        return false;
    }

    private static void pagarConmebol(at owner, L competition, String code, ah champion, ah runnerUp) {
        boolean libertadores = "libertadores".equals(code);
        long groupFee = usd(libertadores ? 1000000 : 300000);
        long groupWin = usd(libertadores ? 340000 : 125000);
        f.s groups = faseLiga(owner, "Fase de Grupos");
        if (groups != null) {
            List fixtures = partidas(owner, groups);
            boolean complete = !fixtures.isEmpty();
            for (Object value : fixtures) if (!((I)value).e()) complete = false;
            if (complete) {
            for (Object value : groups.yK())
                if (value instanceof ah) pagar((ah)value, code + "-grupos", 0, groupFee);
            for (Object value : fixtures) {
                I match = (I)value;
                if (!match.e() || match.hc() == null || match.hd() == null) continue;
                if (match.hu() > match.hw()) pagar(match.hc(), code + "-vitoria", match.hM(), groupWin);
                else if (match.hw() > match.hu()) pagar(match.hd(), code + "-vitoria", match.hM(), groupWin);
            }
            }
        }

        f.z preliminary = faseChave(owner, "Fase Preliminar");
        if (preliminary != null) {
            List rounds = preliminary.zp();
            if (libertadores) {
                long[] fees = {400000, 500000, 600000};
                for (int i = 0; i < rounds.size(); i++) {
                    long fee = usd(fees[Math.min(i, fees.length - 1)]);
                    pagarParticipantes((f.G)rounds.get(i), code + "-preliminar-" + i, fee);
                }
            } else {
                for (int i = 0; i < rounds.size(); i++) {
                    f.G round = (f.G)rounds.get(i);
                    for (Object match : jogos(round)) if (match instanceof I) {
                        I game = (I)match;
                        if (!game.e()) continue;
                        pagar(game.hc(), code + "-preliminar-casa", game.hM(), usd(225000));
                        pagar(game.hd(), code + "-preliminar-fora", game.hM(), usd(250000));
                    }
                }
            }
        }

        f.z finals = faseChave(owner, "Fase Final");
        if (finals != null) {
            List rounds = finals.zp();
            long[] libFees = {1250000, 1700000, 2300000};
            long[] sulaFees = {500000, 600000, 700000, 800000};
            long[] fees = libertadores ? libFees : sulaFees;
            int count = Math.max(0, rounds.size() - 1);
            for (int i = 0; i < count; i++)
                pagarParticipantes((f.G)rounds.get(i), code + "-mata-mata-" + i,
                        usd(fees[Math.min(i, fees.length - 1)]));
            if (eventoFinal(owner, competition, champion)) {
                pagar(champion, code + "-final", 1, usd(libertadores ? 25000000 : 10000000));
                pagar(runnerUp, code + "-final", 2, usd(libertadores ? 7000000 : 2500000));
            }
        }
    }

    private static void pagarUefa(at owner, L competition, ah champion, ah runnerUp) {
        f.s groups = faseLiga(owner, "Fase de Grupos");
        if (groups != null) {
            List fixtures = partidas(owner, groups);
            boolean complete = !fixtures.isEmpty();
            for (Object value : fixtures) if (!((I)value).e()) complete = false;
            if (complete) for (Object value : groups.yK())
                if (value instanceof ah) pagar((ah)value, "uefa-ucl-participacao", 0, euro(18620000));
            if (complete) for (Object value : fixtures) {
                I match = (I)value;
                if (!match.e() || match.hc() == null || match.hd() == null) continue;
                if (match.hu() > match.hw()) pagar(match.hc(), "uefa-ucl-resultado", match.hM(), euro(2100000));
                else if (match.hw() > match.hu()) pagar(match.hd(), "uefa-ucl-resultado", match.hM(), euro(2100000));
                else {
                    pagar(match.hc(), "uefa-ucl-empate", match.hM(), euro(700000));
                    pagar(match.hd(), "uefa-ucl-empate", match.hM(), euro(700000));
                }
            }
        }
        if (!eventoFinal(owner, competition, champion)) return;
        f.z bracket = faseChave(owner, "Fase Final");
        if (bracket == null && competition instanceof f.s) bracket = ((f.s)competition).yY();
        if (bracket != null) {
            List rounds = bracket.zp();
            long[] fees = {11000000, 12500000, 15000000, 18500000};
            int count = Math.max(0, rounds.size() - 1);
            for (int i = 0; i < count; i++)
                pagarParticipantes((f.G)rounds.get(i), "uefa-ucl-fase-" + i,
                        euro(fees[Math.min(i, fees.length - 1)]));
            if (!rounds.isEmpty()) pagar(champion, "uefa-ucl-campeao", 1, euro(6500000));
        }
    }

    private static void pagarAfc(at owner, L competition, ah champion, ah runnerUp) {
        if (!eventoFinal(owner, competition, champion)) return;
        f.z bracket = faseChave(owner, "Fase Final");
        if (bracket != null) {
            List rounds = bracket.zp();
            long[] fees = {200000, 400000, 600000};
            for (int i = 0; i < rounds.size() - 1; i++)
                pagarParticipantes((f.G)rounds.get(i), "afc-champions-fase-" + i,
                        usd(fees[Math.min(i, fees.length - 1)]));
        }
        pagar(champion, "afc-champions-final", 1, usd(10000000));
        pagar(runnerUp, "afc-champions-final", 2, usd(4000000));
    }

    private static void pagarCaf(at owner, L competition, ah champion, ah runnerUp) {
        f.s groups = faseLiga(owner, "Fase de Grupos");
        if (groups != null) {
            List fixtures = partidas(owner, groups);
            boolean complete = !fixtures.isEmpty();
            for (Object value : fixtures) if (!((I)value).e()) complete = false;
            if (complete) for (Object value : groups.yK())
                if (value instanceof ah) pagar((ah)value, "caf-champions-grupos", 0, usd(700000));
        }
        if (!eventoFinal(owner, competition, champion)) return;
        f.z bracket = faseChave(owner, "Fase Final");
        if (bracket != null) {
            List rounds = bracket.zp();
            if (rounds.size() > 0) pagarParticipantes((f.G)rounds.get(0), "caf-champions-quartas", usd(200000));
            if (rounds.size() > 1) pagarParticipantes((f.G)rounds.get(1), "caf-champions-semis", usd(300000));
        }
        pagar(runnerUp, "caf-champions-finalista", 2, usd(800000));
        pagar(champion, "caf-champions-campeao", 1, usd(4800000));
    }

    private static void pagarMundial(Mundial2029 cup, ah champion, ah runnerUp) {
        if (cup.mB().length == 0 || !(cup.mB()[0] instanceof f.s)) return;
        f.s groups = (f.s)cup.mB()[0];
        List<ah> entrants = new ArrayList<ah>();
        int index = 0;
        for (Object value : groups.yK()) if (value instanceof ah) {
            ah team = (ah)value;
            entrants.add(team);
            int confed = index < 12 ? 0 : index < 18 ? 1 : index < 22 ? 2 : index < 26 ? 3 : index < 30 ? 4 : 5;
            long base = confed == 0
                    ? 12810000L + Math.round((38190000L - 12810000L) * Math.max(0, Math.min(10, team.getReputacao())) / 10.0)
                    : confed == 1 ? 15210000L : confed == 5 ? 3580000L : 9550000L;
            pagar(team, "mundial-2029-participacao", 0, usd(base));
            index++;
        }
        List fixtures = partidas(cup, groups);
        boolean groupComplete = !fixtures.isEmpty();
        for (Object value : fixtures) if (!((I)value).e()) groupComplete = false;
        if (groupComplete) for (Object value : fixtures) {
            I match = (I)value;
            if (!match.e() || match.hc() == null || match.hd() == null) continue;
            if (match.hu() > match.hw()) pagar(match.hc(), "mundial-2029-grupo-vitoria", match.hM(), usd(2000000));
            else if (match.hw() > match.hu()) pagar(match.hd(), "mundial-2029-grupo-vitoria", match.hM(), usd(2000000));
            else {
                pagar(match.hc(), "mundial-2029-grupo-empate", match.hM(), usd(1000000));
                pagar(match.hd(), "mundial-2029-grupo-empate", match.hM(), usd(1000000));
            }
        }
        f.z bracket = groups.yY();
        if (bracket == null || bracket.zp().isEmpty()) return;
        f.G finalRound = (f.G)bracket.zp().get(bracket.zp().size() - 1);
        if (!vencedorFinal(finalRound, champion)) return;
        long[] fees = {7500000, 13125000, 21000000};
        List rounds = bracket.zp();
        for (int i = 0; i < Math.min(3, rounds.size() - 1); i++)
            pagarParticipantes((f.G)rounds.get(i), "mundial-2029-mata-mata-" + i, usd(fees[i]));
        pagar(runnerUp, "mundial-2029-final", 2, usd(30000000));
        pagar(champion, "mundial-2029-final", 1, usd(40000000));
    }

    public static void pagarParticipacaoMundial(Mundial2029 cup) {
        if (cup == null || cup.mB().length == 0 || !(cup.mB()[0] instanceof f.s)) return;
        List<ah> entrants = new ArrayList<ah>();
        for (Object value : ((f.s)cup.mB()[0]).yK()) if (value instanceof ah) entrants.add((ah)value);
        for (ah team : entrants) pagar(team, "mundial-2029-participacao", 0,
                usd(quotaMundial(team, entrants)));
    }

    private static long quotaMundial(ah team, List<ah> entrants) {
        int index = entrants.indexOf(team);
        int confed = index < 12 ? 0 : index < 18 ? 1 : index < 22 ? 2 : index < 26 ? 3 : index < 30 ? 4 : 5;
        return confed == 0
                ? 12810000L + Math.round((38190000L - 12810000L) * Math.max(0, Math.min(10, team.getReputacao())) / 10.0)
                : confed == 1 ? 15210000L : confed == 5 ? 3580000L : 9550000L;
    }

    public static void pagarAvancoInternacional(f.z bracket, int completedRound) {
        if (bracket == null || completedRound < 0 || bracket.zp() == null
                || completedRound >= bracket.zp().size() || !(bracket.zp().get(completedRound) instanceof f.G)) return;
        at owner = bracket.yT();
        if (owner == null) return;
        String ids = owner.getNome().toLowerCase(Locale.ROOT);
        String[] keys = owner.mA();
        if (keys != null) for (String key : keys) if (key != null) ids += " " + key.toLowerCase(Locale.ROOT);
        f.G round = (f.G)bracket.zp().get(completedRound);
        if (ids.contains("tr_libertadores") || ids.contains("tr_sulamericana")) {
            boolean libertadores = ids.contains("tr_libertadores");
            String code = libertadores ? "libertadores" : "sul-americana";
            if (bracket == faseChave(owner, "Fase Preliminar")) {
                long[] fees = {400000, 500000, 600000};
                if (libertadores) pagarParticipantes(round, code + "-preliminar-" + completedRound,
                        usd(fees[Math.min(completedRound, fees.length - 1)]));
                else for (Object value : jogos(round)) if (value instanceof I) {
                    I match = (I)value;
                    if (!match.e()) continue;
                    pagar(match.hc(), code + "-preliminar-casa", match.hM(), usd(225000));
                    pagar(match.hd(), code + "-preliminar-fora", match.hM(), usd(250000));
                }
            } else if (bracket == faseChave(owner, "Fase Final")) {
                long[] fees = libertadores ? new long[]{1250000, 1700000, 2300000}
                        : new long[]{500000, 600000, 700000, 800000};
                pagarParticipantes(round, code + "-mata-mata-" + completedRound,
                        usd(fees[Math.min(completedRound, fees.length - 1)]));
            }
        } else if (ids.contains("tr_ligacampeoes")
                && bracket == faseChave(owner, "Fase Final")) {
            long[] fees = {11000000, 12500000, 15000000, 18500000};
            pagarParticipantes(round, "uefa-ucl-fase-" + completedRound,
                    euro(fees[Math.min(completedRound, fees.length - 1)]));
        } else if (ids.contains("tr_ligaafc")
                && bracket == faseChave(owner, "Fase Final")) {
            long[] fees = {200000, 400000, 600000};
            pagarParticipantes(round, "afc-champions-fase-" + completedRound,
                    usd(fees[Math.min(completedRound, fees.length - 1)]));
        } else if (ids.contains("tr_ligacaf")
                && bracket == faseChave(owner, "Fase Final")) {
            if (completedRound == 0) pagarParticipantes(round, "caf-champions-quartas", usd(200000));
            if (completedRound == 1) pagarParticipantes(round, "caf-champions-semis", usd(300000));
        } else if (owner instanceof Mundial2029
                && bracket == faseChave(owner, "Fase Final")) {
            long[] fees = {7500000, 13125000, 21000000};
            if (completedRound < fees.length)
                pagarParticipantes(round, "mundial-2029-mata-mata-" + completedRound, usd(fees[completedRound]));
        }
    }

    private static List partidas(at owner, L phase) {
        List result = new ArrayList();
        for (Object value : c.a.SR.R()) {
            best.a day = (best.a)value;
            for (Object item : day.h()) if (item instanceof I) {
                I match = (I)item;
                if (match.hy() == owner && match.ht() == phase) result.add(match);
            }
        }
        return result;
    }

    private static f.s faseLiga(at owner, String label) {
        for (Object value : fases(owner, label)) if (value instanceof f.s) return (f.s)value;
        return null;
    }

    private static f.z faseChave(at owner, String label) {
        for (Object value : fases(owner, label)) if (value instanceof f.z) return (f.z)value;
        if (owner instanceof Mundial2029) {
            L[] stages = owner.mB();
            if (stages != null) for (L stage : stages)
                if (stage instanceof f.s && ((f.s)stage).yY() != null) return ((f.s)stage).yY();
        }
        return null;
    }

    private static List fases(at owner, String label) {
        List result = new ArrayList();
        List components = owner.mC();
        if (components != null) for (Object value : components)
            if (value instanceof y && label.equalsIgnoreCase(((y)value).tZ())
                    && ((y)value).tY() != null)
                Collections.addAll(result, ((y)value).tY());
        return result;
    }

    private static List jogos(f.G round) {
        List result = new ArrayList();
        if (round.zW() != null) result.addAll(round.zW());
        if (round.zX() != null) result.addAll(round.zX());
        return result;
    }

    private static void pagarParticipantes(f.G round, String code, long amount) {
        List<ah> clubs = new ArrayList<ah>();
        for (Object value : jogos(round)) if (value instanceof I) {
            I match = (I)value;
            if (match.e()) { addUnique(clubs, match.hc()); addUnique(clubs, match.hd()); }
        }
        for (ah club : clubs) pagar(club, code, 0, amount);
    }

    private static boolean eventoFinal(at owner, L competition, ah champion) {
        f.z bracket = competition instanceof f.z ? (f.z)competition
                : competition instanceof f.s ? ((f.s)competition).yY() : faseChave(owner, "Fase Final");
        if (bracket == null || bracket.zp() == null || bracket.zp().isEmpty())
            return competition instanceof f.s && ((f.s)competition).yY() == null;
        return vencedorFinal((f.G)bracket.zp().get(bracket.zp().size() - 1), champion);
    }

    private static boolean vencedorFinal(f.G round, ah champion) {
        if (round == null || round.zW() == null || round.zW().isEmpty()) return false;
        I first = (I)round.zW().get(0);
        I second = round.zX() != null && !round.zX().isEmpty() ? (I)round.zX().get(0) : null;
        return first.e() && (second == null || second.e()) && vencedor(first, second) == champion;
    }

    private static long usd(long value) { return Math.round(value * 5.15); }
    private static long euro(long value) { return Math.round(value * 6.0); }

    public static void pagarIntercontinental(int phase, I match, ah winner, ah loser) {
        if (phase == 1 && match != null) {
            if ((match.hc() == winner || match.hc() == loser) && (match.hd() == winner || match.hd() == loser))
                pagar(loser, "fifa-intercontinental-derby", 0, usd(1000000));
        } else if (phase == 2) {
            pagar(loser, "fifa-intercontinental-challenger", 0, usd(2000000));
        } else if (phase == 3) {
            pagar(winner, "fifa-intercontinental-final", 1, usd(5000000));
            pagar(loser, "fifa-intercontinental-final", 2, usd(4000000));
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
        String ids = name;
        String[] keys = owner.mA();
        if (keys != null) for (String key : keys)
            if (key != null) ids += " " + key.toLowerCase(Locale.ROOT);
        if(name.contains("copa do brasil"))return 78000000;
        if((name.contains("sul-sudeste") || name.contains("sul sudeste")) && Temporada.ano()==2027)return -1;
        if(ids.contains("tr_libertadores"))return usd(25000000);
        if(ids.contains("tr_sulamericana"))return usd(10000000);
        if(ids.contains("tr_recopasulamaericana"))return usd(1800000);
        if(name.contains("supercopa rei"))return 6350000+usd(1000000);
        if(owner instanceof Mundial2029 || ids.contains("tr_mundialclubes"))return usd(40000000);
        if(ids.contains("tr_ligacampeoes"))return euro(6500000);
        if(ids.contains("tr_ligaafc"))return usd(10000000);
        if(ids.contains("tr_ligacaf"))return usd(6000000);
        if(ids.contains("tr_ligaconcacaf"))return usd(5000000);
        if(ids.contains("tr_ligaofc"))return -1;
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
