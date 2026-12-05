package brasil2027;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** Configuração de abertura de 2027; os emparelhamentos usam a ordem do sorteio. */
public final class CopaBrasil2027 {
    private CopaBrasil2027() {}
    private static final int[] ENTRADAS = {36,66,6,0,20,0,0,0,0};
    private static final int[] EQUIPES = {36,84,48,24,32,16,8,4,2};

    public static boolean idaVolta(int fase) {
        indice(fase);
        return fase >= 5 && fase <= 8;
    }

    private static int indice(int fase) {
        if (fase < 1 || fase > 9) throw new IllegalArgumentException("Fase inválida");
        return fase - 1;
    }

    public static <T> List<T> participantes(int fase, List<T> classificados, List<T> estreantes) {
        int i = indice(fase);
        if (estreantes.size() != ENTRADAS[i] || classificados.size() + estreantes.size() != EQUIPES[i])
            throw new IllegalArgumentException("Número de classificados ou estreantes incompatível");
        List<T> equipes = new ArrayList<T>(classificados);
        equipes.addAll(estreantes);
        if (equipes.contains(null) || new HashSet<T>(equipes).size() != equipes.size())
            throw new IllegalArgumentException("Participante ausente ou duplicado");
        return equipes;
    }
}
