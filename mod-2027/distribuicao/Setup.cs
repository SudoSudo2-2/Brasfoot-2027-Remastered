using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.IO;
using System.IO.Compression;
using System.Reflection;
using System.Security.Cryptography;
using System.Text;
using System.Threading;
using System.Windows.Forms;

internal class Setup {
    const string Nome="Brasfoot 2027 Remastered";
    const string Marca=".remastered-manifest";
    static readonly string Raiz=Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),"Programs",Nome);
    internal static string Hash(string file){using(var f=File.OpenRead(file))using(var h=SHA256.Create())return BitConverter.ToString(h.ComputeHash(f)).Replace("-","");}
    internal static string Alvo(string root,string name){
        if(Path.IsPathRooted(name)||name.Contains(":")||Array.Exists(name.Replace('\\','/').Split('/'),s=>s=="."||s==".."||s==""))throw new InvalidDataException(name);
        string path=Path.GetFullPath(Path.Combine(root,name));
        for(string p=path;p!=null;p=Path.GetDirectoryName(p)){
            if((File.Exists(p)||Directory.Exists(p)) && (File.GetAttributes(p)&FileAttributes.ReparsePoint)!=0)throw new IOException("Pasta redirecionada: "+p);
            if(p.Equals(root,StringComparison.OrdinalIgnoreCase))break;
        }
        return path;
    }
    static bool Pessoal(string n){return n.StartsWith("sav/",StringComparison.OrdinalIgnoreCase)||n.Equals("options.bcf",StringComparison.OrdinalIgnoreCase)||n.Equals("atualizacoes.github.txt",StringComparison.OrdinalIgnoreCase);}
    static Dictionary<string,string> Ler(string path){
        var m=new Dictionary<string,string>(StringComparer.OrdinalIgnoreCase);
        if(File.Exists(path))foreach(var line in File.ReadAllLines(path)){
            int i=line.IndexOf('\t');if(i==64)m.Add(line.Substring(i+1),line.Substring(0,i));
        }
        return m;
    }
    static void Aplicar(string root,Action<string> status){
        Directory.CreateDirectory(root);
        string marker=Alvo(root,Marca);
        if(!File.Exists(marker)&&Directory.GetFileSystemEntries(root).Length!=0)throw new IOException("A pasta de destino já contém outra instalação: "+root);
        var antigo=Ler(marker);
        string temp=Path.Combine(Path.GetDirectoryName(root),".bf-instalar-"+Guid.NewGuid());
        Directory.CreateDirectory(temp);
        var desfazer=new Stack<Action>();
        bool limpar=true;
        try{
            using(var resource=Assembly.GetExecutingAssembly().GetManifestResourceStream("dados.zip"))
            using(var zip=new ZipArchive(resource,ZipArchiveMode.Read)){
                var manifest=zip.GetEntry(Marca);string novo=Path.Combine(temp,"manifesto");manifest.ExtractToFile(novo);
                var entradas=Ler(novo);
                int processados=0;
                foreach(var par in entradas){
                    if(processados++%80==0)status("Instalando arquivos do jogo · "+processados+" / "+entradas.Count);
                    string name=par.Key,dest=Alvo(root,name),anterior;
                    bool existe=File.Exists(dest);
                    if(existe){
                        if(Pessoal(name))continue;
                        string hash=Hash(dest);if(hash==par.Value)continue;
                        if(!antigo.TryGetValue(name,out anterior)||hash!=anterior){
                            if(name.EndsWith(".exe",StringComparison.OrdinalIgnoreCase))throw new IOException("Executável alterado fora do instalador: "+dest);
                            continue;
                        }
                    }
                    var entry=zip.GetEntry(name);if(entry==null)throw new InvalidDataException(name);
                    string staged=Path.Combine(temp,Guid.NewGuid()+".novo");entry.ExtractToFile(staged);
                    if(Hash(staged)!=par.Value)throw new InvalidDataException(name);
                    Directory.CreateDirectory(Path.GetDirectoryName(dest));
                    Substituir(staged,dest,temp,desfazer);
                }
                foreach(var par in antigo){
                    if(entradas.ContainsKey(par.Key)||Pessoal(par.Key))continue;
                    string dest=Alvo(root,par.Key);
                    if(File.Exists(dest)&&Hash(dest)==par.Value){
                        string backup=Path.Combine(temp,Guid.NewGuid()+".bak");File.Move(dest,backup);desfazer.Push(()=>File.Move(backup,dest));
                    }
                }
                Substituir(novo,marker,temp,desfazer);
            }
        }catch{
            while(desfazer.Count>0){try{desfazer.Pop()();}catch{limpar=false;}}
            if(!limpar)throw new IOException("A recuperação precisa dos arquivos em "+temp);
            throw;
        }finally{if(limpar)try{Directory.Delete(temp,true);}catch(IOException){}}
    }
    static void Substituir(string src,string dest,string temp,Stack<Action> undo){
        if(File.Exists(dest)){
            string copia=Path.Combine(temp,Guid.NewGuid()+".bak");File.Replace(src,dest,copia);undo.Push(()=>File.Replace(copia,dest,null));
        }else{File.Move(src,dest);undo.Push(()=>File.Delete(dest));}
    }
    static void Atalho(string folder){
        Directory.CreateDirectory(folder);
        dynamic shell=Activator.CreateInstance(Type.GetTypeFromProgID("WScript.Shell"));
        dynamic link=shell.CreateShortcut(Path.Combine(folder,Nome+".lnk"));
        link.TargetPath=Path.Combine(Raiz,"Iniciar-Brasfoot.exe");link.WorkingDirectory=Raiz;link.IconLocation=Path.Combine(Raiz,"remastered.ico")+",0";link.Save();
    }
    internal static void Instalar(string root,string origem,bool remover,Action<string> status){
        using(var mutex=new Mutex(false,"Local\\BrasfootRemasteredInstalador")){
            try{if(!mutex.WaitOne(30000))throw new IOException("Outra instalação está em andamento.");}catch(AbandonedMutexException){}
            try{
                Aplicar(root,status);
                if(origem!=null){
                    status("Migrando e verificando carreiras…");
                    var copias=Original.Migrar(origem,root);
                    if(remover){status("Removendo a instalação original…");Original.Remover(origem,root,copias);}
                }
                if(String.Equals(root,Raiz,StringComparison.OrdinalIgnoreCase)){
                    Atalho(Environment.GetFolderPath(Environment.SpecialFolder.Programs));
                    Atalho(Environment.GetFolderPath(Environment.SpecialFolder.DesktopDirectory));
                }
            }finally{mutex.ReleaseMutex();}
        }
    }
    [STAThread] static int Main(string[] args){
        bool local=args.Length==1 && args[0]=="--instalar";bool teste=args.Length==2&&args[0]=="--teste";
        int pid=0;bool auto=args.Length==2&&args[0]=="--atualizar"&&int.TryParse(args[1],out pid);
        string root=teste?Path.GetFullPath(args[1]):Raiz;
        try{
            if(auto){try{using(var parent=Process.GetProcessById(pid)){if(!parent.WaitForExit(15000))throw new IOException("O iniciador ainda está aberto.");}}catch(ArgumentException){}}
            if(!auto&&!teste&&!local){
                Application.EnableVisualStyles();
                using(var janela=new JanelaInstalador(root))Application.Run(janela);
                return 0;
            }
            if(!teste)Java25.Obter(delegate{});
            Instalar(root,null,false,delegate{});
            if(auto)Java25.Abrir(root);
            return 0;
        }catch(OperationCanceledException){return 1;}
        catch(Exception ex){if(teste)Console.Error.WriteLine(ex);else MessageBox.Show(ex.Message,Nome);return 1;}
    }
}
