using System;
using System.Collections;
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

class IniciarBrasfoot {
    const string RepositorioPadrao="SudoSudo2-2/Brasfoot-2027-Remastered";
    const string Motor="Brasfoot-Interface.exe";
    const string Instalador="Instalar-Brasfoot-2027-Remastered.exe";
    const string Manifesto="atualizacao.json";

    static Version Versao(string arquivo){
        using(var zip=ZipFile.OpenRead(arquivo))
        using(var leitor=new StreamReader(zip.GetEntry("brasil2027/versao.txt").Open()))
            return Version.Parse(leitor.ReadToEnd().Trim());
    }
    static string Hash(string path){
        using(var file=File.OpenRead(path))using(var sha=SHA256.Create())
            return BitConverter.ToString(sha.ComputeHash(file)).Replace("-","").ToLowerInvariant();
    }
    class Cliente:WebClient{
        protected override WebRequest GetWebRequest(Uri uri){
            var request=base.GetWebRequest(uri);request.Timeout=15000;return request;
        }
    }
    static string TagEstavel(string repo){
        var endereco="https://github.com/"+repo+"/releases/latest";
        var request=(HttpWebRequest)WebRequest.Create(endereco);
        request.Method="HEAD";
        request.AllowAutoRedirect=false;
        request.Timeout=15000;
        request.UserAgent="Brasfoot-Mod-Updater";
        try{
            using(var resposta=(HttpWebResponse)request.GetResponse()){
                int codigo=(int)resposta.StatusCode;
                if(codigo==404)return null;
                if(codigo!=301&&codigo!=302&&codigo!=303&&codigo!=307&&codigo!=308)
                    throw new WebException("O GitHub não informou a release estável (HTTP "+codigo+").");
                string location=resposta.Headers[HttpResponseHeader.Location];
                Uri destino=new Uri(new Uri(endereco),location);
                string prefixo="/"+repo+"/releases/tag/";
                if(!destino.Host.Equals("github.com",StringComparison.OrdinalIgnoreCase)||
                   !destino.AbsolutePath.StartsWith(prefixo,StringComparison.OrdinalIgnoreCase))
                    throw new InvalidDataException("O GitHub retornou um destino de release inválido.");
                string tag=Uri.UnescapeDataString(destino.AbsolutePath.Substring(prefixo.Length));
                if(tag.Length==0||tag.Contains("/"))throw new InvalidDataException("Tag de release inválida.");
                return tag;
            }
        }catch(WebException ex){
            var resposta=ex.Response as HttpWebResponse;
            if(resposta!=null&&resposta.StatusCode==HttpStatusCode.NotFound){resposta.Dispose();return null;}
            throw;
        }
    }
    static string Campo(Dictionary<string,object> dados,string chave){
        object valor;
        if(!dados.TryGetValue(chave,out valor)||valor==null)throw new InvalidDataException("Manifesto sem "+chave+".");
        return Convert.ToString(valor);
    }
    static bool Atualizar(string repo){
        if(!Regex.IsMatch(repo,@"^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$"))throw new InvalidDataException("Use dono/repositorio.");
        ServicePointManager.SecurityProtocol=SecurityProtocolType.Tls12;
        using(var client=new Cliente()){
            client.Headers["User-Agent"]="Brasfoot-Mod-Updater";
            string tag=TagEstavel(repo);
            if(String.IsNullOrEmpty(tag))return false;
            Version nova;
            if(!Version.TryParse(tag.TrimStart('v'),out nova))throw new InvalidDataException("A tag estável não contém uma versão válida.");

            string urlManifesto="https://github.com/"+repo+"/releases/download/"+Uri.EscapeDataString(tag)+"/"+Manifesto;
            string json=client.DownloadString(urlManifesto);
            var dados=new JavaScriptSerializer().Deserialize<Dictionary<string,object>>(json);
            Version versaoManifesto;
            if(!Version.TryParse(Campo(dados,"version"),out versaoManifesto)||versaoManifesto!=nova)
                throw new InvalidDataException("A versão do manifesto não corresponde à release estável.");
            if(!Instalador.Equals(Campo(dados,"installer"),StringComparison.Ordinal))
                throw new InvalidDataException("O manifesto aponta para um instalador inesperado.");
            string hashInstalador=Campo(dados,"installer_sha256").ToLowerInvariant();
            string hashIniciador=Campo(dados,"launcher_sha256").ToLowerInvariant();
            if(!Regex.IsMatch(hashInstalador,@"^[a-f0-9]{64}$")||!Regex.IsMatch(hashIniciador,@"^[a-f0-9]{64}$"))
                throw new InvalidDataException("Hashes inválidos no manifesto da release.");

            Version instalada=Versao(Motor);
            if(nova<instalada)return false;
            string iniciador=Process.GetCurrentProcess().MainModule.FileName;
            bool motorDesatualizado=nova>instalada;
            bool iniciadorDesatualizado=!String.Equals(Hash(iniciador),hashIniciador,StringComparison.OrdinalIgnoreCase);
            if(!motorDesatualizado&&!iniciadorDesatualizado)return false;

            string url="https://github.com/"+repo+"/releases/download/"+Uri.EscapeDataString(tag)+"/"+Instalador;
            string tmp=Path.GetFullPath(Motor+"."+Guid.NewGuid()+".tmp");
            try{
                client.DownloadFile(url,tmp);
                if(!String.Equals(Hash(tmp),hashInstalador,StringComparison.OrdinalIgnoreCase))
                    throw new InvalidDataException("A verificação de integridade da atualização falhou.");
                string cache=Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),"BrasfootRemastered","Atualizacoes");
                Directory.CreateDirectory(cache);
                string setup=Path.Combine(cache,"Instalar-Brasfoot.exe");
                if(File.Exists(setup))File.Replace(tmp,setup,null);else File.Move(tmp,setup);
                Process.Start(new ProcessStartInfo(setup,"--atualizar "+Process.GetCurrentProcess().Id){WorkingDirectory=cache});
                return true;
            }finally{if(File.Exists(tmp))File.Delete(tmp);}
        }
    }
    [STAThread] static void Main(){
        Directory.SetCurrentDirectory(AppDomain.CurrentDomain.BaseDirectory);
        using(var lockfile=new Mutex(false,"Local\\BrasfootModAtualizacao")){
            bool dono=false;
            try{
                try{dono=lockfile.WaitOne(15000);}catch(AbandonedMutexException){dono=true;}
                if(dono){
                    string repo=File.Exists("atualizacoes.github.txt")?File.ReadAllText("atualizacoes.github.txt").Trim():RepositorioPadrao;
                    bool iniciouAtualizacao=repo.Length>0&&Atualizar(repo);
                    try{if(File.Exists("atualizacao.log"))File.Delete("atualizacao.log");}catch{}
                    if(iniciouAtualizacao)return;
                }
            }catch(Exception ex){File.WriteAllText("atualizacao.log",DateTime.Now+" "+ex);}
            finally{if(dono)lockfile.ReleaseMutex();}
        }
        try{Java25.Abrir(Directory.GetCurrentDirectory());}
        catch(Exception ex){MessageBox.Show(ex.Message,"Brasfoot");}
    }
}
