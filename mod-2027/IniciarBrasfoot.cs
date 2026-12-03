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
    static Version Versao(string arquivo){
        using(var zip=ZipFile.OpenRead(arquivo))
        using(var leitor=new StreamReader(zip.GetEntry("brasil2027/versao.txt").Open()))
            return Version.Parse(leitor.ReadToEnd().Trim());
    }
    static string Hash(string path){
        using(var file=File.OpenRead(path))using(var sha=SHA256.Create())
            return "sha256:"+BitConverter.ToString(sha.ComputeHash(file)).Replace("-","").ToLowerInvariant();
    }
    class Cliente:WebClient{
        protected override WebRequest GetWebRequest(Uri uri){
            var request=base.GetWebRequest(uri);request.Timeout=10000;return request;
        }
    }
    static bool Atualizar(string repo){
        if(!Regex.IsMatch(repo,@"^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$"))throw new InvalidDataException("Use dono/repositorio.");
        ServicePointManager.SecurityProtocol=SecurityProtocolType.Tls12;
        using(var client=new Cliente()){
            client.Headers["User-Agent"]="Brasfoot-Mod-Updater";
            string json;
            try{json=client.DownloadString("https://api.github.com/repos/"+repo+"/releases/latest");}
            catch(WebException ex){
                var resposta=ex.Response as HttpWebResponse;
                if(resposta!=null && resposta.StatusCode==HttpStatusCode.NotFound){resposta.Dispose();return false;}
                throw;
            }
            var dados=new JavaScriptSerializer().Deserialize<Dictionary<string,object>>(json);
            var tag=(string)dados["tag_name"];Version nova;
            if(!Version.TryParse(tag.TrimStart('v'),out nova)||nova<=Versao(Motor))return false;
            bool completo=File.Exists(".remastered-manifest");
            string asset=completo?"Instalar-Brasfoot-2027-Remastered.exe":Motor;
            foreach(Dictionary<string,object> item in (IEnumerable)dados["assets"]){
                if(!asset.Equals(item["name"]))continue;
                string digest=Convert.ToString(item["digest"]), url=(string)item["browser_download_url"];
                if(!Regex.IsMatch(digest,"^sha256:[a-f0-9]{64}$") || !url.StartsWith("https://github.com/"+repo+"/releases/download/",StringComparison.OrdinalIgnoreCase))throw new InvalidDataException("Release inválida.");
                string tmp=Path.GetFullPath(Motor+"."+Guid.NewGuid()+".tmp");
                try{
                    client.DownloadFile(url,tmp);
                    if(Hash(tmp)!=digest || (!completo && Versao(tmp)!=nova))throw new InvalidDataException("Verificação da atualização falhou.");
                    if(completo){
                        string cache=Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),"BrasfootRemastered","Atualizacoes");
                        Directory.CreateDirectory(cache);
                        string setup=Path.Combine(cache,"Instalar-Brasfoot.exe");
                        if(File.Exists(setup))File.Replace(tmp,setup,null);else File.Move(tmp,setup);
                        Process.Start(new ProcessStartInfo(setup,"--atualizar "+Process.GetCurrentProcess().Id){WorkingDirectory=cache});
                        return true;
                    }
                    File.Replace(tmp,Motor,Motor+".anterior",true);
                }finally{if(File.Exists(tmp))File.Delete(tmp);}
                return false;
            }
            throw new InvalidDataException("A release não contém "+asset);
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
                    if(repo.Length>0 && Atualizar(repo))return;
                }
            }catch(Exception ex){File.WriteAllText("atualizacao.log",DateTime.Now+" "+ex.Message);}
            finally{if(dono)lockfile.ReleaseMutex();}
        }
        try{Process.Start(new ProcessStartInfo(Path.GetFullPath(Motor)){WorkingDirectory=Directory.GetCurrentDirectory()});}
        catch(Exception ex){MessageBox.Show(ex.Message,"Brasfoot");}
    }
}
