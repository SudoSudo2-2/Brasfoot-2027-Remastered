package brasil2027;

import best.aq;
import best.ah;
import best.G;
import best.t;
import est.ConfigEstadualType;
import est.LoadLigaOptions;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Estadual {
    private static final Map<Integer, List<String>> CLUBS = load();

    private Estadual() {}

    private static Map<Integer, List<String>> load() {
        Map<Integer, List<String>> divisions = new HashMap<Integer, List<String>>();
        try (InputStream input = Estadual.class.getResourceAsStream("estaduais-2027.txt")) {
            if (input == null) throw new IOException("Lista estadual ausente");
            try (BufferedReader rows = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                String row;
                while ((row = rows.readLine()) != null) {
                    String[] fields = row.split("\t");
                    int key = Integer.parseInt(fields[0]) * 10 + Integer.parseInt(fields[1]);
                    if (!divisions.containsKey(key)) divisions.put(key, new ArrayList<String>());
                    divisions.get(key).add(fields[2]);
                }
            }
        } catch (IOException failure) {
            throw new ExceptionInInitializerError(failure);
        }
        return divisions;
    }

    @SuppressWarnings("unchecked")
    public static void order(List<ah> clubs, Comparator<ah> nativeOrder) {
        Collections.sort(clubs, nativeOrder);
        if (clubs.isEmpty() || Temporada.ano() != 2027) return;
        int state = clubs.get(0).getEstado();
        if (!CLUBS.containsKey(state * 10 + 1)) return;
        Map<String, ah> available = new HashMap<String, ah>();
        for (ah club : clubs) available.put(club.jY(), club);
        List<ah> ordered = new ArrayList<ah>();
        for (int division = 1; division <= 5; division++) {
            for (String ref : CLUBS.get(state * 10 + division)) {
                ah club = available.remove(ref);
                if (club == null) {
                    System.err.println("Brasfoot Brasil 2027: clube estadual indisponivel: " + ref);
                    return;
                }
                ordered.add(club);
            }
        }
        for (ah club : clubs) if (available.containsKey(club.jY())) ordered.add(club);
        clubs.clear();
        clubs.addAll(ordered);
    }

    public static boolean canStart(List<ah> available, int division) {
        if (available.size() < 6) return false;
        return division <= 4 || CLUBS.containsKey(available.get(0).getEstado() * 10 + division);
    }

    public static int teamCount(ConfigEstadualType config) {
        List<String> entries = CLUBS.get(config.getId() * 10 + config.getDivisao());
        return entries == null ? aq.sL[config.getFormula()][0] : entries.size();
    }

    public static boolean traditionalGroups(LoadLigaOptions options) {
        // The native caller only uses its hard-coded participants for the top Paulista division.
        return options.var0 == 7 && Temporada.ano() != 2027;
    }

    public static void configure(LoadLigaOptions options, ConfigEstadualType config) {
        options.var0 = config.getFormula();
        if (config.getId() == 18 && config.getDivisao() == 1 && options.nTimes == 12) {
            options.var0 = 7;
            options.jogosDentroGrupo = false;
            options.doisTurnos = false;
            options.nGrupos = 2;
            options.numeroTimesMataMata = 4;
            options.classificaPeloGeral = false;
        }
        if (config.getId() == 25 && ((config.getDivisao() == 5 && options.nTimes == 24)
                || (config.getDivisao() == 4 && options.nTimes == 16))) {
            options.var0 = 0;
            options.jogosDentroGrupo = true;
            options.doisTurnos = true;
            options.nGrupos = config.getDivisao() == 4 ? 2 : 4;
            options.numeroTimesMataMata = 4;
        }
    }

    public static ah[][][] regularFixtures(f.s league, ArrayList<ah> clubs, int turns) {
        if (Temporada.ano() != 2027 || clubs.size() != 16 || clubs.get(0).getEstado() != 25)
            return t.a(league, clubs, turns);
        Map<String, ah> teams = new HashMap<String, ah>();
        for (ah team : clubs) teams.put(team.jY(), team);
        if (!teams.keySet().containsAll(CLUBS.get(251))) return t.a(league, clubs, turns);
        ah[][][] fixtures = new ah[8][8][4];
        try (BufferedReader rows = new BufferedReader(new InputStreamReader(
                Estadual.class.getResourceAsStream("paulista.tsv"), StandardCharsets.UTF_8))) {
            rows.readLine();
            String row;
            int count = 0;
            while ((row = rows.readLine()) != null) {
                String[] fields = row.split("\t");
                int round = Integer.parseInt(fields[0]) - 1;
                fixtures[round][count % 8][0] = teams.get(fields[1]);
                fixtures[round][count % 8][3] = teams.get(fields[2]);
                count++;
            }
            if (count != 64) throw new IOException("Tabela paulista incompleta");
            return fixtures;
        } catch (IOException error) {
            throw new IllegalStateException("Erro na tabela paulista", error);
        }
    }

    public static G makeGroup(f.s league, int index, ArrayList<ah> members) {
        if (Temporada.ano() == 2027 && members.size() == 8 && members.get(0).getEstado() == 25
                && league.yK().size() == 16 && index < 2) {
            Map<String, ah> available = new HashMap<String, ah>();
            for (Object value : league.yK()) {
                ah team = (ah)value;
                available.put(team.jY(), team);
            }
            List<String> entrants = CLUBS.get(254);
            if (available.keySet().containsAll(entrants)) {
                members.clear();
                for (String ref : entrants.subList(index*8, index*8+8)) members.add(available.get(ref));
            }
        }
        G group = new G();
        group.E(members);
        return group;
    }

    public static void firstKnockout(f.G round, f.z bracket, ArrayList<ah> clubs,
            int stage, boolean twoLegs, int firstDate, int lastDate, int type, boolean extra) {
        Carioca2027 carioca = bracket.yT() instanceof Carioca2027 ? (Carioca2027)bracket.yT() : null;
        if (bracket.zy() instanceof f.s && bracket.ir() != null && bracket.ir().getEstado() == 18) {
            f.s league = (f.s)bracket.zy();
            if (type == 3 && league.getDivisao() == 1 && clubs.size() == 8 && league.yQ().size() == 2) {
                clubs = new ArrayList<ah>();
                for (Object entry : league.yQ()) {
                    G group = (G)entry;
                    for (int seed : new int[]{0, 3, 1, 2}) clubs.add((ah)group.gR().get(seed));
                }
                if (bracket.yT() instanceof Carioca2027)
                    ((Carioca2027)bracket.yT()).startParallelGroups(league);
            } else if (stage == 1 && clubs.size() == 4 && bracket.yT() instanceof Carioca2027) {
                ((Carioca2027)bracket.yT()).startRio(bracket, clubs);
            }
        }
        if (type == 3 && carioca == null && bracket.yT() instanceof f.o && ((f.o)bracket.yT()).yk() == 18) {
            Object elite = ((f.o)bracket.yT()).yj().eb().get(0);
            if (elite instanceof Carioca2027 && ((Carioca2027)elite).tacaRio == bracket.yT())
                carioca = (Carioca2027)elite;
        }
        if (carioca != null && (clubs.size() == 2 || stage == 1 && clubs.size() == 4))
            clubs = carioca.homeOrder(clubs, twoLegs);
        round.a(bracket, clubs, stage, twoLegs, firstDate, lastDate, type, extra);
        Premiacao.pagarAvancoInternacional(bracket, stage - 1);
        if (carioca != null && bracket.yT() == carioca && clubs.size() == 2)
            carioca.finalVenue((best.I)round.zW().get(0));
    }

    public static f.o owner(best.w state, int division) {
        return state.getEstado() == 18 && division == 1 ? new Carioca2027(state) : new f.o(state, division);
    }

    @SuppressWarnings("unchecked")
    public static ArrayList<ah> relegated(f.s league, int count) {
        if (count == 1 && league.yT() instanceof Carioca2027) {
            Carioca2027 current = (Carioca2027)league.yT();
            if (current.grupoX != null) return current.grupoX.yi().fG(1);
        }
        return league.fG(count);
    }

    public static void leagueAward(best.at owner, best.L competition, ah first, ah second) {
        if (competition instanceof f.s && ((f.s)competition).ze() == Carioca2027.GRUPO_X) return;
        try {
            new best.i(owner, competition, first, second);
        } catch (NullPointerException incompleteLeagueTable) {
            if (!(owner instanceof f.o) || !(competition instanceof f.s) || !failedTableRefresh(incompleteLeagueTable))
                throw incompleteLeagueTable;
            // best.i records the award before mr() refreshes the table; skip only this failed refresh.
        }
        Premiacao.depoisDoTitulo(owner, competition, first, second);
    }

    public static void updateLeagueTableRow(ah club, best.at owner, int position, int value) {
        if (club != null) club.a(owner, position, value);
    }

    private static boolean failedTableRefresh(NullPointerException failure) {
        for (StackTraceElement frame : failure.getStackTrace())
            if ("f.s".equals(frame.getClassName()) && "za".equals(frame.getMethodName())) return true;
        return false;
    }

    @SuppressWarnings("unchecked")
    public static ah[][][] crossGroupFixtures(ArrayList<ah> clubs, ArrayList<G> groups) {
        if (groups.size() != 2 || clubs.size() != 12 || clubs.get(0).getEstado() != 18)
            return t.a(clubs, groups);
        ah[][][] fixtures = new ah[6][6][4];
        if (Temporada.ano() == 2027) {
            Map<String, ah> registered = new HashMap<String, ah>();
            for (ah club : clubs) registered.put(club.jY(), club);
            List<String> opening = CLUBS.get(181);
            if (registered.keySet().containsAll(opening)) {
                for (int group = 0; group < 2; group++) {
                    ArrayList<ah> members = new ArrayList<ah>();
                    for (String key : opening.subList(group * 6, group * 6 + 6))
                        members.add(registered.get(key));
                    groups.get(group).E(members);
                }
                try (BufferedReader rows = new BufferedReader(new InputStreamReader(
                        Estadual.class.getResourceAsStream("guanabara.tsv"), StandardCharsets.UTF_8))) {
                    rows.readLine();
                    String row;
                    int games = 0;
                    while ((row = rows.readLine()) != null) {
                        String[] fields = row.split("\t");
                        int round = Integer.parseInt(fields[0]) - 1;
                        int slot = (Integer.parseInt(fields[1]) - 1) % 6;
                        fixtures[round][slot][0] = registered.get(fields[2]);
                        fixtures[round][slot][3] = registered.get(fields[3]);
                        games++;
                    }
                    if (games != 36) throw new IOException("Tabela da Guanabara incompleta");
                    return fixtures;
                } catch (IOException failure) {
                    throw new IllegalStateException("Erro na tabela da Guanabara", failure);
                }
            }
        }
        // Subsequent seasons use that career's promoted teams and current groups.
        for (int round = 0; round < 6; round++) {
            for (int slot = 0; slot < 6; slot++) {
                ah first = (ah)groups.get(0).gR().get(slot);
                ah second = (ah)groups.get(1).gR().get((slot + round) % 6);
                fixtures[round][slot][0] = round % 2 == 0 ? first : second;
                fixtures[round][slot][3] = round % 2 == 0 ? second : first;
            }
        }
        return fixtures;
    }

    public static int regularTurns(ConfigEstadualType config) {
        if ((config.getId() == 0 || config.getId() == 1) && config.getDivisao() == 1 && config.getFormula() == 1) {
            return 0;
        }
        return aq.sL[config.getFormula()][3];
    }
}
