"""Gera o instalador Windows a partir da distribuição original e do patch local."""
import argparse
import hashlib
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

def compile_cs(source, target, references, resources=()):
    csc = Path(os.environ["WINDIR"]) / "Microsoft.NET/Framework64/v4.0.30319/csc.exe"
    subprocess.run([str(csc), "/nologo", "/target:winexe", "/optimize+", "/out:"+str(target),
                    *["/reference:"+ref+".dll" for ref in references], *resources, str(source)],check=True)

def build(args):
    if hashlib.sha256(args.original.read_bytes()).hexdigest()!=BASE_SHA:
        raise ValueError("Instalador original incompatível")
    out=args.out.resolve()
    out.mkdir(parents=True,exist_ok=True)
    with tempfile.TemporaryDirectory() as temp:
        work=Path(temp)
        base=work/"base"
        subprocess.run([args.sevenzip,"x",str(args.original),"-o"+str(base),"-y"],check=True,stdout=subprocess.DEVNULL)
        engine=out/ENGINE
        with zipfile.ZipFile(GAME/ENGINE) as src,engine.open("wb") as dest:
            dest.write((GAME/ENGINE).read_bytes()[:min(i.header_offset for i in src.infolist())])
            with zipfile.ZipFile(dest,"w") as z:
                for entry in src.infolist():
                    z.writestr(entry,args.version.encode() if entry.filename=="brasil2027/versao.txt" else src.read(entry))
        compile_cs(PROJECT/"IniciarBrasfoot.cs",work/"Iniciar-Brasfoot.exe",
                   ["System.Windows.Forms","System.Web.Extensions","System.IO.Compression","System.IO.Compression.FileSystem"])
        files={p.relative_to(base).as_posix():p.read_bytes() for p in base.rglob("*") if p.is_file() and
               (p.relative_to(base).parts[0] in DATA or p.relative_to(base).as_posix() in {"options.bcf","Manual_Brasfoot.pdf","sav/info.txt"})}
        with zipfile.ZipFile(PROJECT/"payload.zip") as patch:
            for n in patch.namelist():
                if not n.endswith("/") and n.split("/")[0] in DATA:files[n]=patch.read(n)
        files[ENGINE]=engine.read_bytes()
        files["Iniciar-Brasfoot.exe"]=(work/"Iniciar-Brasfoot.exe").read_bytes()
        with zipfile.ZipFile(work/"dados.zip","w",zipfile.ZIP_DEFLATED) as z:
            for n,v in sorted(files.items()):z.writestr(n,v)
            z.writestr(".remastered-manifest","".join(hashlib.sha256(v).hexdigest().upper()+"\t"+n+"\n" for n,v in sorted(files.items())))
        compile_cs(HERE/"Setup.cs",out/SETUP,["Microsoft.CSharp","System.Windows.Forms","System.IO.Compression","System.IO.Compression.FileSystem"],
                   ["/resource:"+str(work/"dados.zip")+",dados.zip"])

if __name__=="__main__":
    p=argparse.ArgumentParser()
    p.add_argument("original",type=Path);p.add_argument("--sevenzip",default="7z")
    p.add_argument("--out",type=Path,default=HERE/"dist");p.add_argument("--version",default="2.2.0")
    build(p.parse_args())
