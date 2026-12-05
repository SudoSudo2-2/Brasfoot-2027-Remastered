"""Gera o instalador Windows a partir da distribuição original e do patch local."""
import argparse
import hashlib
import json
import os
import subprocess
import tempfile
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
PROJECT = HERE.parent
GAME = PROJECT.parent
BASE_SHA = "8e3c7a77768d551a1f3c722ef2447c3e451af830613e8a65de33f35bc0e2b33d"
DATA = {"conf_estadual", "conf_ligas_nacionais", "img", "selecoes", "sons", "teams", "trofeus"}
SETUP = "Instalar-Brasfoot-2027-Remastered.exe"
ENGINE = "Brasfoot-Interface.exe"
MANIFEST = "atualizacao.json"
ARTE = PROJECT / "arte"

def compile_cs(sources, target, references, resources=()):
    csc = Path(os.environ["WINDIR"]) / "Microsoft.NET/Framework64/v4.0.30319/csc.exe"
    subprocess.run([str(csc), "/nologo", "/target:winexe", "/optimize+", "/out:"+str(target),
                    "/win32icon:"+str(ARTE/"remastered.ico"),
                    *["/reference:"+ref+".dll" for ref in references], *resources,
                    *map(str,sources)],check=True)

def build(args):
    if hashlib.sha256(args.original.read_bytes()).hexdigest()!=BASE_SHA:
        raise ValueError("Instalador original incompatível")
    out=args.out.resolve()
    out.mkdir(parents=True,exist_ok=True)
    with tempfile.TemporaryDirectory() as temp:
        work=Path(temp)
        base=work/"base"
        subprocess.run([args.sevenzip,"x",str(args.original),"-o"+str(base),"-y"],check=True,stdout=subprocess.DEVNULL)
        engine=work/ENGINE
        referencias=["System.Windows.Forms","System.Web.Extensions","System.IO.Compression","System.IO.Compression.FileSystem"]
        compile_cs([HERE/"Compatibilidade.cs",HERE/"Java25.cs"],work/"entrada.exe",referencias)
        recursos={"brasil2027/arte/"+nome:(ARTE/nome).read_bytes()
                  for nome in ("menu.jpg","estadio.jpg","editor.jpg","remastered.ico","icone.png")}
        recursos["brasil2027/versao.txt"]=args.version.encode()
        with zipfile.ZipFile(args.motor) as src,engine.open("wb") as dest:
            dest.write((work/"entrada.exe").read_bytes())
            with zipfile.ZipFile(dest,"w") as z:
                for entry in src.infolist():
                    if entry.filename not in recursos:z.writestr(entry,src.read(entry))
                for nome,data in recursos.items():z.writestr(nome,data,zipfile.ZIP_DEFLATED)
        compile_cs([PROJECT/"IniciarBrasfoot.cs",HERE/"Java25.cs"],work/"Iniciar-Brasfoot.exe",referencias)
        files={p.relative_to(base).as_posix():p.read_bytes() for p in base.rglob("*") if p.is_file() and
               (p.relative_to(base).parts[0] in DATA or p.relative_to(base).as_posix() in {"options.bcf","Manual_Brasfoot.pdf","sav/info.txt"})}
        original={n:data for n,data in files.items() if n not in {"options.bcf","sav/info.txt"}}
        original["bf22-23.exe"]=(base/"bf22-23.exe").read_bytes()
        (work/"original.tsv").write_text("".join(hashlib.sha256(v).hexdigest().upper()+"\t"+n+"\n" for n,v in sorted(original.items())),encoding="utf8")
        with zipfile.ZipFile(PROJECT/"payload.zip") as patch:
            for n in patch.namelist():
                if not n.endswith("/") and n.split("/")[0] in DATA:files[n]=patch.read(n)
        files[ENGINE]=engine.read_bytes()
        files["Iniciar-Brasfoot.exe"]=(work/"Iniciar-Brasfoot.exe").read_bytes()
        files["remastered.ico"]=(ARTE/"remastered.ico").read_bytes()
        for name in ["img/f01.jpg","img/f02.jpg"]:files[name]=(ARTE/"estadio.jpg").read_bytes()
        with zipfile.ZipFile(work/"dados.zip","w",zipfile.ZIP_DEFLATED) as z:
            for n,v in sorted(files.items()):z.writestr(n,v)
            z.writestr(".remastered-manifest","".join(hashlib.sha256(v).hexdigest().upper()+"\t"+n+"\n" for n,v in sorted(files.items())))
        compile_cs([HERE/name for name in ["Setup.cs","Java25.cs","Original.cs","JanelaInstalador.cs"]],out/SETUP,
                   referencias+["Microsoft.CSharp","System.Drawing","System.Management"],
                   ["/resource:"+str(work/name)+","+name for name in ["dados.zip","original.tsv"]]+
                   ["/resource:"+str(ARTE/name)+","+name for name in ["menu.jpg","remastered.ico"]])
        manifesto={"version":args.version,
                   "installer":SETUP,
                   "installer_sha256":hashlib.sha256((out/SETUP).read_bytes()).hexdigest(),
                   "launcher_sha256":hashlib.sha256(files["Iniciar-Brasfoot.exe"]).hexdigest()}
        (out/MANIFEST).write_text(json.dumps(manifesto,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")

if __name__=="__main__":
    p=argparse.ArgumentParser()
    p.add_argument("original",type=Path);p.add_argument("--sevenzip",default="7z")
    p.add_argument("--out",type=Path,default=HERE/"dist");p.add_argument("--version",default="3.2.0")
    p.add_argument("--motor",type=Path,default=GAME/ENGINE)
    build(p.parse_args())
