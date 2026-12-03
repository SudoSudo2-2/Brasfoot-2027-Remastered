package brasil2027;

import best.ah;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.*;
import java.io.*;
import java.time.LocalDate;
import java.util.Calendar;

public class FinancasTeste {
    static void exigir(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    public static void main(String[] args){
        c.a.SR=new best.f();best.a rodada=new best.a();rodada.a(2028,Calendar.JANUARY,31);c.a.SR.a(rodada);c.a.SR.l(0);
        LocalDate dia=Folha.data(c.a.SR.bb());ah t=new ah();t.bX(42);t.setDivisao(1);t.setReputacao(10);t.k(true);t.e(10000);
        Financas.dia(t,dia);
        t.v(1000,5);t.w(200,1);
        Financas.Estado e=Financas.estado(t);
        exigir(t.kb()==10800 && e.extrato.get(1).origem.equals("Bilheteria") && e.extrato.get(2).valor==-200,"caixa nativo e extrato");
        Financas.Marca m=new Financas.Marca(new String[]{"nubank","Nubank","",""});
        Financas.contratar(t,dia,m,0,2,12,12000,500,200);
        exigir(t.kb()==23300 && e.contratos.get(0).pagos==1,"anuidade e luvas no ato");
        try{Financas.contratar(t,dia,m,0,1,12,1000,0,0);throw new AssertionError("duplicou");}catch(IllegalArgumentException ok){}
        Financas.Marca m2=new Financas.Marca(new String[]{"redeconomia","Redeconomia","",""});
        exigir(m2.espaco==1,"ombro");
        Financas.contratar(t,dia,m2,1,1,1,1000,0,0);
        Financas.emprestar(t,dia,10000,2);
        Financas.Credito cr=e.creditos.get(0);long total=cr.total;
        Financas.dia(t,dia.plusMonths(1));long saldo=t.kb();
        Financas.dia(t,dia.plusMonths(1));
        exigir(t.kb()==saldo && e.contratos.get(1).pagos==2 && cr.quitado==total/2,"mês curto e repetição");
        best.I jogo=new best.I();jogo.s(t);jogo.t(new ah());Financas.vitoria(t,jogo,dia);Financas.vitoria(t,jogo,dia);
        exigir(t.kb()==saldo+200,"bônus repetido");
        t.e(0);Financas.dia(t,dia.plusMonths(2));exigir(t.kb()==0 && cr.quitado<total,"saldo insuficiente e parcela parcial");
        t.v(50000,1);Financas.dia(t,dia.plusYears(2));
        exigir(cr.quitado==total && e.contratos.get(1).pagos==12 && e.contratos.get(0).pagos==2,"atrasos e fim de contrato");
        Kryo kryo=new Kryo();kryo.setRegistrationRequired(false);
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();try(Output out=new Output(bytes)){kryo.writeClassAndObject(out,t);}
        ah copia=(ah)kryo.readClassAndObject(new Input(bytes.toByteArray()));Financas.Estado salvo=Financas.estado(copia);
        exigir(salvo.creditos.get(0).quitado==total && salvo.extrato.size()==e.extrato.size() && salvo.contratos.get(0).vitorias.size()==1,"save Kryo");
        System.out.println("OK caixa, créditos, atrasos, contratos, aniversários, bônus e save Kryo.");
    }
}
