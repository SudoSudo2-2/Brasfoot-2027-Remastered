package brasil2027;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/** Native Swing panels request the same wallpaper for every repaint. */
public final class Fundos {
    private record Entrada(long alterado,long tamanho,BufferedImage imagem){}
    private static final Map<File,Entrada> ultimas=new LinkedHashMap<>(8,0.75f,true){
        protected boolean removeEldestEntry(Map.Entry<File,Entrada> e){return size()>6;}
    };
    public static synchronized BufferedImage read(File arquivo)throws IOException{
        long alterado=arquivo.lastModified(),tamanho=arquivo.length();
        Entrada entrada=ultimas.get(arquivo);
        if(entrada==null || entrada.alterado()!=alterado || entrada.tamanho()!=tamanho){
            BufferedImage img=ImageIO.read(arquivo);
            entrada=new Entrada(alterado,tamanho,img);ultimas.put(arquivo,entrada);
        }
        return entrada.imagem();
    }
}
