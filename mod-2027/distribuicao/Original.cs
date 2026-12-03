using System;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using System.Management;
using System.Reflection;

internal static class Original {
    const string Motor="bf22-23.exe";
    const string MotorSHA="2FA65476A92611419CE28C0CFD158A0C7F741AF235AA988B0BED00C44443BB1C";
    internal static string Encontrar(){
        var pastas=new List<string>();
        foreach(string basePath in new[]{Path.GetPathRoot(Environment.SystemDirectory),Environment.GetFolderPath(Environment.SpecialFolder.ProgramFiles),Environment.GetFolderPath(Environment.SpecialFolder.ProgramFilesX86)})
            foreach(string nome in new[]{"Brasfoot22-23","Brasfoot 22-23"})pastas.Add(Path.Combine(basePath,nome));
        pastas.Add(AppDomain.CurrentDomain.BaseDirectory);
        return pastas.FirstOrDefault(p=>File.Exists(Path.Combine(p,Motor)));
    }
    internal static bool Aceita(string root){
        return !String.IsNullOrWhiteSpace(root)&&Directory.Exists(root)&&File.Exists(Path.Combine(root,Motor));
    }
    internal static bool Removivel(string root){
        if(!Aceita(root)||new DirectoryInfo(root).Parent==null)return false;
        if(new[]{"mod-2027",".git",".remastered-manifest","Brasfoot-Interface.exe","Iniciar-Brasfoot.exe"}.Any(x=>File.Exists(Path.Combine(root,x))||Directory.Exists(Path.Combine(root,x))))return false;
        return Setup.Hash(Setup.Alvo(root,Motor))==MotorSHA;
    }
    static IEnumerable<string> Arquivos(string root,string pasta){
        if((File.GetAttributes(pasta)&FileAttributes.ReparsePoint)!=0)throw new IOException("Pasta de saves redirecionada: "+pasta);
        foreach(string f in Directory.GetFiles(pasta)){
            string rel=f.Substring(root.Length+1).Replace('\\','/');
            Setup.Alvo(root,rel);yield return rel;
        }
        foreach(string sub in Directory.GetDirectories(pasta))foreach(string rel in Arquivos(root,sub))yield return rel;
    }
    static string NomeDestino(string rel,string extra){
        if(extra.Length==0)return rel;
        string dir=Path.GetDirectoryName(rel),name=Path.GetFileNameWithoutExtension(rel)+extra+Path.GetExtension(rel);
        return String.IsNullOrEmpty(dir)?name:dir.Replace('\\','/')+"/"+name;
    }
    // A slot's .s22, .sbck and .info must receive the same collision suffix.
    internal static Dictionary<string,string> Migrar(string original,string remastered){
        string origem=Setup.Alvo(original,"sav"),destino=Setup.Alvo(remastered,"sav");
        var copias=new Dictionary<string,string>(StringComparer.OrdinalIgnoreCase);
        if(!Directory.Exists(origem))return copias;
        Directory.CreateDirectory(destino);
        var grupos=Arquivos(origem,origem).GroupBy(x=>Path.ChangeExtension(x,null),StringComparer.OrdinalIgnoreCase);
        foreach(var grupo in grupos){
            var hashes=grupo.ToDictionary(n=>n,n=>Setup.Hash(Setup.Alvo(origem,n)),StringComparer.OrdinalIgnoreCase);
            int indice=0;string extra="";
            while(hashes.Any(kv=>{
                string alvo=Setup.Alvo(destino,NomeDestino(kv.Key,extra));
                return File.Exists(alvo)&&Setup.Hash(alvo)!=kv.Value;
            })){indice++;extra=" - Original"+(indice==1?"":" "+indice);}
            foreach(var item in hashes){
                string rel=NomeDestino(item.Key,extra),outro=Setup.Alvo(destino,rel);
                if(!File.Exists(outro)){
                    Directory.CreateDirectory(Path.GetDirectoryName(outro));
                    string temp=outro+"."+Guid.NewGuid().ToString("N")+".tmp";
                    try{
                        File.Copy(Setup.Alvo(origem,item.Key),temp,false);
                        if(Setup.Hash(temp)!=item.Value)throw new IOException("O save mudou durante a cópia: "+item.Key);
                        File.Move(temp,outro);
                    }finally{if(File.Exists(temp))File.Delete(temp);}
                }
                copias.Add(item.Key,rel);
            }
        }
        Verificar(origem,destino,copias);
        return copias;
    }
    static void Verificar(string origem,string destino,Dictionary<string,string> copias){
        if(!Directory.Exists(origem)){if(copias.Count!=0)throw new IOException("Pasta de saves removida.");return;}
        var arquivos=Arquivos(origem,origem).ToList();
        if(arquivos.Count!=copias.Count)throw new IOException("A lista de saves mudou. Feche o jogo e tente novamente.");
        foreach(string rel in arquivos){
            string alvo;
            if(!copias.TryGetValue(rel,out alvo)||Setup.Hash(Setup.Alvo(origem,rel))!=Setup.Hash(Setup.Alvo(destino,alvo)))
                throw new IOException("Cópia de save divergente: "+rel);
        }
    }
    static void ConferirFechado(string root){
        string exe=Path.Combine(root,Motor);
        using(var busca=new ManagementObjectSearcher("SELECT Name,ExecutablePath,CommandLine FROM Win32_Process WHERE Name='javaw.exe' OR Name='java.exe' OR Name='bf22-23.exe'"))
        using(var encontrados=busca.Get())foreach(ManagementObject proc in encontrados)using(proc){
            string caminho=Convert.ToString(proc["ExecutablePath"]),args=Convert.ToString(proc["CommandLine"]);
            if(String.Equals(caminho,exe,StringComparison.OrdinalIgnoreCase)||args.IndexOf(exe,StringComparison.OrdinalIgnoreCase)>=0)
                throw new IOException("Feche o Brasfoot original antes de desinstalá-lo.");
        }
    }
    internal static void Remover(string root,string nova,Dictionary<string,string> copias){
        root=Path.GetFullPath(root).TrimEnd('\\');nova=Path.GetFullPath(nova).TrimEnd('\\');
        if((root+"\\").StartsWith(nova+"\\",StringComparison.OrdinalIgnoreCase)||(nova+"\\").StartsWith(root+"\\",StringComparison.OrdinalIgnoreCase)||!Removivel(root))
            throw new IOException("Esta pasta contém uma edição modificada. As carreiras foram copiadas; o original foi preservado.");
        ConferirFechado(root);
        Verificar(Setup.Alvo(root,"sav"),Setup.Alvo(nova,"sav"),copias);
        var mover=new List<string>();
        using(var sr=new StreamReader(Assembly.GetExecutingAssembly().GetManifestResourceStream("original.tsv"))){
            string linha;
            while((linha=sr.ReadLine())!=null){
                string[] par=linha.Split('\t');string rel=par[1],src=Setup.Alvo(root,rel);
                if(!File.Exists(src))continue;
                if(Setup.Hash(src)!=par[0])throw new IOException("Arquivo original personalizado: "+rel+". As carreiras foram copiadas; a instalação foi preservada.");
                mover.Add(rel);
            }
        }
        string seguro=Setup.Alvo(root,".remocao-"+Guid.NewGuid().ToString("N"));
        Directory.CreateDirectory(seguro);
        var movidos=new Stack<string>();
        try{
            foreach(string rel in mover){
                string guardado=Setup.Alvo(seguro,rel);Directory.CreateDirectory(Path.GetDirectoryName(guardado));
                File.Move(Setup.Alvo(root,rel),guardado);movidos.Push(rel);
            }
        }catch{
            while(movidos.Count!=0){string rel=movidos.Pop();File.Move(Setup.Alvo(seguro,rel),Setup.Alvo(root,rel));}
            throw;
        }
        // Delete only the exact files that were staged by this operation.
        foreach(string rel in movidos)File.Delete(Setup.Alvo(seguro,rel));
        LimparDiretoriosVazios(seguro,movidos);
        if(Directory.GetFileSystemEntries(seguro).Length==0)Directory.Delete(seguro,false);
        LimparDiretoriosVazios(root,movidos);
        LimparAtalhos(root);
    }
    static void LimparDiretoriosVazios(string root,IEnumerable<string> nomes){
        foreach(string dir in nomes.Select(n=>Path.GetDirectoryName(Setup.Alvo(root,n))).Distinct().OrderByDescending(n=>n.Length)){
            var atual=dir;
            while(atual.StartsWith(root+"\\",StringComparison.OrdinalIgnoreCase)&&Directory.Exists(atual)&&Directory.GetFileSystemEntries(atual).Length==0){
                Directory.Delete(atual,false);atual=Path.GetDirectoryName(atual);
            }
        }
    }
    static void LimparAtalhos(string root){
        dynamic shell=Activator.CreateInstance(Type.GetTypeFromProgID("WScript.Shell"));
        string exe=Path.Combine(root,Motor);
        foreach(string basePath in new[]{Environment.GetFolderPath(Environment.SpecialFolder.DesktopDirectory),Environment.GetFolderPath(Environment.SpecialFolder.Programs)}){
            if(!Directory.Exists(basePath))continue;
            var arquivos=new List<string>(Directory.GetFiles(basePath,"*Brasfoot*.lnk"));
            foreach(string pasta in Directory.GetDirectories(basePath,"*Brasfoot*"))arquivos.AddRange(Directory.GetFiles(pasta,"*.lnk"));
            foreach(string arquivo in arquivos){
                dynamic l=shell.CreateShortcut(arquivo);if(String.Equals((string)l.TargetPath,exe,StringComparison.OrdinalIgnoreCase))File.Delete(arquivo);
            }
        }
    }
}
