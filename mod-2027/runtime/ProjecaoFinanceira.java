package brasil2027;

import best.I;
import best.L;
import best.ah;
import best.at;
import java.awt.BorderLayout;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public final class ProjecaoFinanceira {
    private ProjecaoFinanceira() {}

    private static final class Campanha {
        int jogos, mandos, amostras;
        long arrecadacao;
        at torneio;
        L fase;
    }

    public static JPanel painel(ah clube) {
        Map<String,Campanha> campanhas=new LinkedHashMap<>();
        long receitaCasa=0;
        int mandosJogados=0;
        LocalDate hoje=Folha.data(c.a.SR.bb());
        for(Object item:c.a.SR.R()){
            best.a rodada=(best.a)item;
            LocalDate data=Folha.data(rodada.a());
            if(data.getYear()!=hoje.getYear())continue;
            for(Object partida:rodada.h()){
                I jogo=(I)partida;
                if(jogo.hy()==null || (jogo.hc()!=clube && jogo.hd()!=clube))continue;
                at torneio=jogo.hy();
                L fase=jogo.ht();
                String nome=fase==null?torneio.getNome():fase.getNome();
                if(nome==null || nome.trim().isEmpty())nome=torneio.getNome();
                Campanha campanha=campanhas.computeIfAbsent(nome,k->new Campanha());
                campanha.torneio=torneio;
                campanha.fase=fase;
                boolean casa=jogo.hc()==clube;
                if(jogo.e()){
                    if(casa && jogo.hN()>0){
                        campanha.arrecadacao+=jogo.hN();campanha.amostras++;
                        receitaCasa+=jogo.hN();mandosJogados++;
                    }
                }else if(!data.isBefore(hoje)){
                    campanha.jogos++;
                    if(casa)campanha.mandos++;
                }
            }
        }
        DefaultTableModel modelo=new DefaultTableModel(new String[]{"Campeonato","Jogos previstos","Em casa","Bilheteria prevista","Se for campeão¹"},0){
            public boolean isCellEditable(int row,int col){return false;}
        };
        NumberFormat moeda=NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
        for(var entry:campanhas.entrySet()){
            Campanha campanha=entry.getValue();
            if(campanha.jogos==0)continue;
            double media=campanha.amostras>0?(double)campanha.arrecadacao/campanha.amostras:
                mandosJogados>0?(double)receitaCasa/mandosJogados:Double.NaN;
            long premio=Premiacao.premioDeCampeao(campanha.torneio,campanha.fase,clube);
            modelo.addRow(new Object[]{entry.getKey(),campanha.jogos,campanha.mandos,
                    campanha.mandos==0?moeda.format(0):Double.isNaN(media)?"Sem histórico":moeda.format(media*campanha.mandos),
                    premio<0?"Sem tabela":moeda.format(premio)});
        }
        JPanel painel=new JPanel(new BorderLayout(6,6));
        JTable tabela=new JTable(modelo);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(210);
        painel.add(new JScrollPane(tabela));
        painel.add(new JLabel("<html>Bilheteria dos mandos já agendados, pela média do clube no campeonato ou na temporada.<br>¹ Prêmio condicional previsto pelas regras do jogo. Fases futuras entram após o sorteio.</html>"),BorderLayout.SOUTH);
        if(modelo.getRowCount()==0)painel.add(new JLabel("Nenhuma partida de campeonato agendada para o restante da temporada."),BorderLayout.NORTH);
        return painel;
    }
}
