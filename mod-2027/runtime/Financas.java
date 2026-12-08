package brasil2027;

import best.ah;
import java.awt.Image;
import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import javax.swing.*;

public final class Financas {
    private Financas() {}
    static final String[] ESPACOS={"Máster","Ombro","Manga","Costas","Calção","Placas no estádio","Parceiro do clube","KG","Fornecedor de uniformes"};
    static final int UNIFORME=8;
    private static final Set<String> GLOBAL=Set.of("puma","adidas","byd","coca-cola","basf","nubank","superbet","caixa","ea-sports","new-balance");
    private static final Set<String> NACIONAL=Set.of("claro","konami","brahma","seara","bmg","brb","unimed","inter","sicoob","sicredi","totvs","ze-delivery","bis","tnt-energy-drink","kappa","unicesumar","nike","umbro","asics","mizuno","joma","fila","macron","penalty","topper","w-a-sport","diadora","hummel","kelme","capelli-sport","super-bolla","kanxa","dray","oxn","icon-sports","gm","general-motors","volkswagen","toyota","bmw","mercedes-benz","chevrolet","ford","honda","hyundai","fiat","renault","jeep","audi","nissan","volvo","caoa-chery","mitsubishi","kia","peugeot","subaru","land-rover","iveco","scania","michelin","pirelli","bosch","bridgestone");
    private static final Set<String> PREMIUM=Set.of("bugatti","ferrari","porsche");
    private static final Set<String> REGIONAL=Set.of("kelme","volt","naturagua","rodobens","elgin","ademicon","aurora-coop","habib-s","coco-bambu","wizard","poty","aiwa","grupo-eng","rede-sol-supermercados","santana-textiles","ingresse","maturatta","anjo-tintas","hipper-freios");
    private static final Set<String> LOCAIS=Set.of("auto-viacao-jabour","transportes-campo-grande","auto-viacao-palmares","reginas","expresso-pegaso","expresso-recreio","transportes-barra","transportes-redentor","auto-viacao-algarve","viacao-bangu","rio-rotas","mobi-rio","viacao-piracicabana","viacao-cometa","viacao-garcia","passaro-marron","viacao-sampaio","util","viacao-1001","viacao-gontijo","viacao-guanabara","expresso-do-sul","viacao-andorinha","sancetur");
    static final class Marca {
        final String id,nome,fonte,logo,setor;
        final boolean fornecedor;
        final int nivel,espaco,divisao,reputacao,periodoPreferido;
        final long anual;
        ImageIcon icone;
        Marca(String[] dados){
            id=dados[0];nome=dados[1];fonte=dados[2];logo=dados[3];
            setor=dados.length>4&&!dados[4].isBlank()?dados[4]:"Diversas";
            fornecedor=dados.length>5 && dados[5].equals("1");
            int h=Math.floorMod(id.hashCode(),10000);
            String nivelId=id.startsWith("uniforme-")?id.substring("uniforme-".length()):id;
            String chave=nome.replace(" ","").toLowerCase(Locale.ROOT);
            boolean master=chave.equals("nubank")||chave.equals("superbet");
            boolean ombro=(chave.contains("redeeconomia")||chave.contains("redeconomia"));
            if(LOCAIS.contains(id))nivel=0;
            else if(GLOBAL.contains(nivelId)||PREMIUM.contains(nivelId)||nivelId.equals("tesla")||nivelId.startsWith("puma-central-europe"))nivel=4;
            else if(NACIONAL.contains(nivelId)||Set.of("comporte","mobi-rio","sancetur","gontijo","guanabara","garcia","1001","cometa").contains(nivelId))nivel=3;
            else if(REGIONAL.contains(nivelId))nivel=2;
            else nivel=ombro||h%4==0?1:0;
            // Os sete índices da edição 3.1 continuam a identificar os contratos salvos.
            espaco=fornecedor?UNIFORME:master?0:ombro?1:(h%17==0?7:(h/7)%7);
            periodoPreferido=nivel>=3 || h%3==0?12:1;
            divisao=5-nivel;
            // The native club reputation scale is 0-5; sponsor tiers use it directly.
            reputacao=nivel;
            anual=new long[]{48000,180000,750000,3200000,12000000}[nivel]*(80+(h/17)%61)/100;
        }
        boolean interessa(ah time){
            int divisaoClube=time.getDivisao()>0?time.getDivisao():5;
            return divisaoClube<=divisao && time.getReputacao()>=reputacao;
        }
        ImageIcon icone(){
            if(icone==null&&!logo.isEmpty()){
                URL url=Financas.class.getResource("/brasil2027/patrocinios/"+logo);
                if(url!=null){
                    ImageIcon src=new ImageIcon(url);double fator=Math.min(84.0/Math.max(1,src.getIconWidth()),42.0/Math.max(1,src.getIconHeight()));
                    icone=new ImageIcon(src.getImage().getScaledInstance(Math.max(1,(int)(src.getIconWidth()*fator)),Math.max(1,(int)(src.getIconHeight()*fator)),Image.SCALE_SMOOTH));
                }
            }
            return icone;
        }
    }
    static List<Marca> marcas(){
        return Catalogo.itens;
    }
    private static class Catalogo {
        static final List<Marca> itens=ler();
        static List<Marca> ler(){
            List<Marca> itens=new ArrayList<>();
            InputStream recurso=Financas.class.getResourceAsStream("/brasil2027/patrocinios/catalogo.tsv");
            if(recurso==null)throw new IllegalStateException("Catálogo de patrocinadores ausente.");
            try(BufferedReader r=new BufferedReader(new InputStreamReader(recurso,StandardCharsets.UTF_8))){
                r.readLine();String s;
                while((s=r.readLine())!=null){String[] campos=s.split("\t",-1);if(campos.length>=4)itens.add(new Marca(campos));}
            }catch(IOException ex){throw new UncheckedIOException(ex);}
            itens.sort(Comparator.comparing(m->m.nome,String.CASE_INSENSITIVE_ORDER));return itens;
        }
    }
    public static class Estado {
        long saldoAnterior;boolean iniciado;
        ArrayList<Lancamento> extrato=new ArrayList<>();
        ArrayList<Contrato> contratos=new ArrayList<>();
        ArrayList<Credito> creditos=new ArrayList<>();
    }
    public static class Lancamento {
        long dia,valor,saldo;String origem;
        public Lancamento(){}
        Lancamento(LocalDate data,String origem,long valor,long saldo){
            dia=data.toEpochDay();this.origem=origem;this.valor=valor;this.saldo=saldo;
        }
    }
    public static class Contrato {
        String id,nome;int espaco,anos,meses,pagos;
        long inicio,valor,luvas,bonusVitoria;
        HashSet<String> vitorias=new HashSet<>();
        long parcelas(){return anos*12/meses;}
        LocalDate data(int indice){return LocalDate.ofEpochDay(inicio).plusMonths((long)indice*meses);}
        boolean ativo(LocalDate data){return data.isBefore(data((int)parcelas()));}
    }
    public static class Credito {
        long inicio,principal,total,quitado;int meses,taxa;
        long parcela(int numero){return total*numero/meses-total*(numero-1)/meses;}
        int proxima(){int i=1;while(i<=meses && quitado>=total*i/meses)i++;return i;}
        LocalDate data(int i){return LocalDate.ofEpochDay(inicio).plusMonths(i);}
    }
    static Estado estado(ah time){
        Gestao.Elenco elenco=Gestao.elenco(time);
        if(elenco.financas==null)elenco.financas=new Estado();
        return elenco.financas;
    }
    private static void lancar(Estado e,LocalDate dia,String origem,long valor,long saldo){
        e.extrato.add(new Lancamento(dia,origem,valor,saldo));
        e.saldoAnterior=saldo;
    }
    private static void conferir(Estado e,long saldo,LocalDate dia){
        if(!e.iniciado){e.iniciado=true;lancar(e,dia,"Saldo de abertura",0,saldo);}
        else if(saldo!=e.saldoAnterior)lancar(e,dia,"Ajuste de caixa do jogo",saldo-e.saldoAnterior,saldo);
    }
    private record Evento(String origem,LocalDate data){}
    private static final ThreadLocal<Evento> contexto=new ThreadLocal<>();
    private static String origemGenerica(){
        return StackWalker.getInstance().walk(frames->frames.map(StackWalker.StackFrame::getClassName)
            .filter(n->n.startsWith("brasil2027.")&&!n.startsWith("brasil2027.Financas"))
            .map(n->n.substring(11)).map(n->{
                if(n.startsWith("Folha"))return "Folha salarial";
                if(n.startsWith("Premiacao"))return "Premiação de competição";
                if(n.startsWith("Academia")||n.startsWith("Juniores")||n.startsWith("CentroUI"))return "Categorias de base";
                if(n.startsWith("Agenda"))return "Atividade do elenco";
                if(n.startsWith("Gestao")||n.startsWith("Profissional"))return "Gestão do clube";
                return "";
            }).filter(n->!n.isEmpty()).findFirst().orElse("Operação do clube"));
    }
    // Os três pontos instrumentados preservam os cálculos e contadores nativos de best.ah.
    private static void movimento(ah time,long valor,String origem){
        long antes=time.kb();
        if(valor==0 || time.kc()==null ||
             (!Boolean.TRUE.equals(time.jZ()) && !(time.kc() instanceof Gestao.Elenco && ((Gestao.Elenco)time.kc()).financas!=null))){
            time.e(antes+valor);return;
        }
        Evento evento=contexto.get();
        LocalDate dia;
        if(evento!=null)dia=evento.data;
        else {
            best.f carreira=c.a.SR;
            if(carreira==null || carreira.R()==null || carreira.J()<0 || carreira.J()>=carreira.R().size() || carreira.bb()==null){
                time.e(antes+valor);return;
            }
            dia=Folha.data(carreira.bb());
        }
        Estado e=estado(time);conferir(e,antes,dia);
        time.e(antes+valor);
        lancar(e,dia,evento!=null?evento.origem:origem==null?origemGenerica():origem,valor,time.kb());
    }
    public static void entrada(ah time,int valor,int tipo){
        String origem=switch(tipo){case 1->"Transferência de jogador";case 3->"Premiação de competição";case 5->"Bilheteria";case 6->"Cota da temporada";case 9->"Multa disciplinar";case -1->"Crédito bancário do jogo";default->"Receita do clube ("+tipo+")";};
        movimento(time,valor,origem);
    }
    public static void saida(ah time,int valor,int tipo){
        String origem=switch(tipo){case 1,8->"Negociação de jogador";case 4->"Despesa da rodada";case 7->"Expansão do estádio";case -1->StackWalker.getInstance().walk(frames->frames.anyMatch(f->f.getClassName().equals("best.C")))?"Amortização do crédito anterior":"Acordo de amistoso";default->"Despesa do clube ("+tipo+")";};
        movimento(time,-(long)valor,origem);
    }
    public static void debito(ah time,long valor){movimento(time,-valor,null);}
    private static void transferir(ah time,long valor,String origem,LocalDate dia){
        contexto.set(new Evento(origem,dia));
        try{time.f(-valor);}finally{contexto.remove();}
    }
    static long limite(ah time){
        long limite=200000L+Math.max(0,Math.min(20,time.getReputacao()))*400000L;
        if(time.kL()!=null)limite-=Math.max(0,time.kL().eN());
        for(Credito c:estado(time).creditos)limite-=c.total-c.quitado;
        return Math.max(0,limite);
    }
    static int taxa(ah time){return Math.max(1,4-Math.max(0,time.getReputacao())/4);}
    static long total(long principal,int meses,int taxa){return principal+(principal*meses*taxa+99)/100;}
    static void emprestar(ah time,LocalDate dia,long principal,int meses){
        if(principal<1000||principal>limite(time)||meses<1||meses>36)throw new IllegalArgumentException("Confira o limite de crédito e o prazo de 1 a 36 meses.");
        Credito c=new Credito();c.inicio=dia.toEpochDay();c.principal=principal;c.meses=meses;c.taxa=taxa(time);c.total=total(principal,meses,c.taxa);
        transferir(time,principal,"Crédito bancário",dia);estado(time).creditos.add(c);
    }
    static void contratar(ah time,LocalDate dia,Marca marca,int espaco,int anos,int meses,long valor,long luvas,long bonus){
        if(anos<1||anos>5 || (meses!=1 && meses!=12) || valor<=0 || valor>1000000000L || luvas<0||luvas>1000000000L||bonus<0||bonus>1000000000L||espaco<0||espaco>=ESPACOS.length)
            throw new IllegalArgumentException("Confira os valores, o espaço e o prazo de 1 a 5 anos.");
        if(marca.fornecedor!=(espaco==UNIFORME))throw new IllegalArgumentException("O fornecimento de uniformes exige uma marca de material esportivo.");
        if(!marca.interessa(time))throw new IllegalArgumentException("A empresa exige divisão ou reputação superior.");
        for(Contrato c:estado(time).contratos)if(c.ativo(dia)){
            if(c.id.equals(marca.id))throw new IllegalArgumentException("Já existe contrato ativo com essa empresa.");
            if(c.espaco==espaco)throw new IllegalArgumentException("Categoria já ocupada por "+c.nome+".");
        }
        long teto=marca.anual*(100L+2*(anos-1))/100;
        if(espaco!=marca.espaco)teto=teto*75/100;
        if((valor*(12/meses)+12*bonus)*anos+luvas>teto*anos)throw new IllegalArgumentException("Proposta recusada. Reduza a parcela ou as luvas, amplie o prazo ou ofereça o espaço preferido.");
        Contrato c=new Contrato();c.id=marca.id;c.nome=marca.nome;c.espaco=espaco;c.anos=anos;c.meses=meses;c.valor=valor;c.luvas=luvas;c.bonusVitoria=bonus;c.inicio=dia.toEpochDay();
        estado(time).contratos.add(c);
        if(luvas>0)transferir(time,luvas,"Luvas · "+c.nome,dia);
        pagarPatrocinio(time,c,dia);
    }
    static Contrato fabricante(ah time,LocalDate hoje){
        if(time==null || !(time.kc() instanceof Gestao.Elenco elenco) || elenco.financas==null)return null;
        for(Contrato c:elenco.financas.contratos)
            if(c.espaco==UNIFORME && c.inicio<=hoje.toEpochDay() && c.ativo(hoje))return c;
        return null;
    }
    private static final class Camisa extends ImageIcon {
        final ImageIcon original;
        final String id;
        Camisa(ImageIcon original,Marca marca){
            this.original=original;id=marca.id;
            int w=original.getIconWidth(),h=original.getIconHeight();
            var imagem=new java.awt.image.BufferedImage(w,h,java.awt.image.BufferedImage.TYPE_INT_ARGB);
            var g=imagem.createGraphics();
            g.drawImage(original.getImage(),0,0,null);
            int tamanho=Math.max(4,Math.min(w,h)/4),x=w/2-tamanho-1,y=h/3;
            Icon logo=marca.icone();
            if(logo instanceof ImageIcon png){
                int altura=Math.max(3,Math.min(tamanho,tamanho*png.getIconHeight()/png.getIconWidth()));
                g.setColor(new java.awt.Color(255,255,255,220));g.fillRoundRect(x-1,y-1,tamanho+2,altura+2,3,3);
                g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.drawImage(png.getImage(),x,y,tamanho,altura,null);
            }else{
                g.setFont(new java.awt.Font("Dialog",java.awt.Font.BOLD,tamanho));
                g.setColor(java.awt.Color.WHITE);g.drawString(marca.nome.substring(0,1),x,y+tamanho);
            }
            g.dispose();setImage(imagem);setDescription("Uniforme produzido por "+marca.nome);
        }
    }
    public static ImageIcon uniforme(ImageIcon icone,ah time){
        if(icone==null)return null;
        ImageIcon original=icone instanceof Camisa camisa?camisa.original:icone;
        if(!(time.kc() instanceof Gestao.Elenco elenco) || elenco.financas==null || elenco.financas.contratos.isEmpty() || original.getIconWidth()<1 || original.getIconHeight()<1)return original;
        best.f carreira=c.a.SR;
        if(carreira==null || carreira.J()<0 || carreira.J()>=carreira.R().size())return original;
        Contrato ativo=fabricante(time,Folha.data(carreira.bb()));
        if(ativo==null)return original;
        if(icone instanceof Camisa camisa && camisa.id.equals(ativo.id))return camisa;
        for(Marca marca:marcas())if(marca.id.equals(ativo.id))return new Camisa(original,marca);
        return original;
    }
    public static ImageIcon[] uniformes(ImageIcon[] camisas,ah time){
        for(int i=0;i<camisas.length;i++)camisas[i]=uniforme(camisas[i],time);
        return camisas;
    }
    static void vitoria(ah time,best.I partida,LocalDate dia){
        if(!(time.kc() instanceof Gestao.Elenco) || ((Gestao.Elenco)time.kc()).financas==null || partida.hc()==null || partida.hd()==null)return;
        String chave=dia+"/"+partida.hc().jY()+"/"+partida.hd().jY()+"/"+(partida.hy()==null?"":partida.hy().getNome());
        for(Contrato c:estado(time).contratos)if(c.bonusVitoria>0 && c.ativo(dia) && dia.toEpochDay()>=c.inicio && c.vitorias.add(chave))
            transferir(time,c.bonusVitoria,"Bônus de vitória · "+c.nome,dia);
    }
    private static void pagarPatrocinio(ah time,Contrato c,LocalDate dia){
        while(c.pagos<c.parcelas()&&!c.data(c.pagos).isAfter(dia)){
            transferir(time,c.valor,"Patrocínio · "+c.nome,c.data(c.pagos));c.pagos++;
        }
    }
    static void dia(ah time,LocalDate hoje){
        Estado e=estado(time);conferir(e,time.kb(),hoje);
        for(Contrato c:e.contratos)pagarPatrocinio(time,c,hoje);
        for(Credito c:e.creditos){
            for(int i=c.proxima();i<=c.meses&&!c.data(i).isAfter(hoje);i++){
                long falta=c.total*i/c.meses-c.quitado;
                long pago=Math.min(falta,Math.max(0,time.kb()));if(pago<=0)break;
                transferir(time,-pago,"Parcela de crédito "+i+"/"+c.meses,hoje);c.quitado+=pago;
                if(pago<falta)break;
            }
        }
    }
}
