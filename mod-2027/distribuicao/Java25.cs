using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.IO;
using System.IO.Compression;
using System.Net;
using System.Security.Cryptography;
using System.Text.RegularExpressions;
using System.Threading;
using System.Web.Script.Serialization;
using System.Windows.Forms;

// The installer and launcher share runtime discovery and integrity verification.
internal static class Java25 {
    const string Api="https://api.adoptium.net/v3/assets/latest/25/hotspot";
    internal static readonly string Privado=Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),"BrasfootRemastered","Java");
    static string Pasta(string valor){
        if(String.IsNullOrWhiteSpace(valor))return null;
        string path=Environment.ExpandEnvironmentVariables(valor.Trim().Trim('"'));
        if(path.IndexOfAny(Path.GetInvalidPathChars())>=0||!Directory.Exists(path))return null;
        return Path.IsPathRooted(path)?path:null;
    }
    internal static string Localizar(){
        var locais=new List<string>();
        if(Directory.Exists(Privado))locais.AddRange(Directory.GetDirectories(Privado,"temurin-*"));
        locais.Add(Pasta(Environment.GetEnvironmentVariable("JAVA_HOME")));
        foreach(var nome in new[]{"ProgramW6432","ProgramFiles","ProgramFiles(x86)"}){
            var prefixo=Pasta(Environment.GetEnvironmentVariable(nome));
            if(String.IsNullOrEmpty(prefixo))continue;
            foreach(var marca in new[]{"Java","Eclipse Adoptium","Microsoft","Amazon Corretto","Zulu","BellSoft"}){
                var pasta=Path.Combine(prefixo,marca);
                if(Directory.Exists(pasta))locais.AddRange(Directory.GetDirectories(pasta));
            }
        }
        foreach(var entrada in (Environment.GetEnvironmentVariable("PATH")??"").Split(';')){
            var bin=Pasta(entrada);if(bin==null)continue;
            if(File.Exists(Path.Combine(bin,"javaw.exe"))){
                var parent=Directory.GetParent(bin.TrimEnd('\\'));if(parent!=null)locais.Add(parent.FullName);
            }
        }
        Version melhor=null;string escolhido=null;
        foreach(var home in locais){
            Version v=Versao(home);
            if(v!=null&&(melhor==null||v>melhor)){melhor=v;escolhido=Path.Combine(home,"bin","javaw.exe");}
        }
        return escolhido;
    }
    static Version Versao(string home){
        if(String.IsNullOrEmpty(home)||!Path.IsPathRooted(home))return null;
        string release=Path.Combine(home,"release");
        if(!File.Exists(release)||!File.Exists(Path.Combine(home,"bin","javaw.exe")))return null;
        var m=Regex.Match(File.ReadAllText(release),"(?m)^JAVA_VERSION=\"(25(?:\\.\\d+){0,3})\"\\s*$");
        if(!m.Success)return null;
        Version v;string n=m.Groups[1].Value;
        return Version.TryParse(n=="25"?"25.0":n,out v)?v:null;
    }
    internal static string Obter(Action<string> status){
        string instalado=Localizar();if(instalado!=null)return instalado;
        if(MessageBox.Show("O Brasfoot Remastered usa Java 25. Baixar a versão mais recente do Eclipse Temurin 25 para este usuário?","Java 25",MessageBoxButtons.YesNo,MessageBoxIcon.Question)!=DialogResult.Yes)
            throw new OperationCanceledException("Instalação do Java cancelada.");
        return Baixar(status);
    }
    internal static string Baixar(Action<string> status){
        using(var trava=new Mutex(false,"Local\\BrasfootRemasteredJava25")){
            try{if(!trava.WaitOne(TimeSpan.FromMinutes(5)))throw new IOException("Outra instalação do Java está em andamento.");}catch(AbandonedMutexException){}
            try{return BaixarPrivado(status);}finally{trava.ReleaseMutex();}
        }
    }
    static string BaixarPrivado(Action<string> status){
        if(!Environment.Is64BitOperatingSystem)throw new PlatformNotSupportedException("O Java 25 desta edição requer Windows de 64 bits.");
        string arch=(Environment.GetEnvironmentVariable("PROCESSOR_ARCHITEW6432")??Environment.GetEnvironmentVariable("PROCESSOR_ARCHITECTURE")??"").Equals("ARM64",StringComparison.OrdinalIgnoreCase)?"aarch64":"x64";
        ServicePointManager.SecurityProtocol=SecurityProtocolType.Tls12;
        Directory.CreateDirectory(Privado);
        string staging=Path.Combine(Privado,".instalar-"+Guid.NewGuid().ToString("N"));Directory.CreateDirectory(staging);
        try{
            using(var web=new WebClient()){
                web.Headers["User-Agent"]="Brasfoot-Remastered-Java25";
                status("Consultando Eclipse Adoptium…");
                string json=web.DownloadString(Api+"?architecture="+arch+"&image_type=jre&os=windows&vendor=eclipse");
                var entradas=new JavaScriptSerializer().Deserialize<List<Dictionary<string,object>>>(json);
                if(entradas.Count==0)throw new IOException("Eclipse Adoptium não oferece Java 25 para "+arch+" neste momento.");
                var bin=(Dictionary<string,object>)entradas[0]["binary"];
                var pacote=(Dictionary<string,object>)bin["package"];
                string link=(string)pacote["link"],hash=(string)pacote["checksum"];
                if(!Regex.IsMatch(hash,"^[0-9a-fA-F]{64}$")||!link.StartsWith("https://github.com/adoptium/temurin25-binaries/releases/download/",StringComparison.OrdinalIgnoreCase))throw new InvalidDataException("Pacote Java inválido.");
                string destino=Path.Combine(Privado,"temurin-"+hash.Substring(0,16));
                if(Versao(destino)!=null)return Path.Combine(destino,"bin","javaw.exe");
                var arquivo=Path.Combine(staging,"runtime.zip");
                status("Baixando Java 25 · Eclipse Temurin");
                web.DownloadFile(link,arquivo);
                status("Verificando integridade do Java…");
                using(var f=File.OpenRead(arquivo))using(var sha=SHA256.Create())
                    if(!BitConverter.ToString(sha.ComputeHash(f)).Replace("-","").Equals(hash,StringComparison.OrdinalIgnoreCase))throw new InvalidDataException("Falha na verificação SHA-256 do Java.");
                string pasta=Path.Combine(staging,"java");ZipFile.ExtractToDirectory(arquivo,pasta);
                var homes=Directory.GetDirectories(pasta);
                if(homes.Length!=1||Versao(homes[0])==null)throw new InvalidDataException("Runtime Java 25 incompleto.");
                Directory.Move(homes[0],destino);
                return Path.Combine(destino,"bin","javaw.exe");
            }
        }finally{if(Path.GetDirectoryName(Path.GetFullPath(staging))==Path.GetFullPath(Privado))try{Directory.Delete(staging,true);}catch(IOException){}}
    }
    internal static void Abrir(string root){
        string java=Obter(delegate{});
        var inicio=new ProcessStartInfo(java,"-Xss4m -Xms128m -Xmx1024m -jar \""+Path.Combine(root,"Brasfoot-Interface.exe")+"\""){WorkingDirectory=root,UseShellExecute=false};
        Process.Start(inicio);
    }
}
