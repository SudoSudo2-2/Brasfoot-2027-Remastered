"""Aplica a UI Java 25 ao motor da release 2.2.0, sem alterar o original."""
from caixa import instrumentar
import argparse
from pathlib import Path
import struct
import subprocess
import tempfile
import zipfile

MOD = Path(__file__).resolve().parents[1]

def motor(base, saida, javac, version):
    if base.resolve() == saida.resolve():
        raise ValueError("Escolha um destino diferente do motor de entrada.")
    saida.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory() as tmp, zipfile.ZipFile(base) as original:
        classes = Path(tmp)
        for nome in original.namelist():
            if nome.endswith(".jar") and "/" not in nome:
                original.extract(nome, classes)
        fontes = ["Gestao", "GestaoUI", "AgendaClube", "Financas", "FinancasUI", "Premiacao", "ProjecaoFinanceira",
                  "TabelaAcademia", "CentroUI", "JunioresUI", "MenuFrame", "Apresentacao", "TelaUtil", "Fundos", "TemaPreto", "CarreiraRemaster", "TimesUI"]
        subprocess.run([javac, "--release", "25", "-encoding", "UTF-8", "-cp", f"{base};{classes}/*",
                        "-d",str(classes),*[str(MOD/"runtime"/(f+".java")) for f in fontes],str(MOD/"runtime/editor/aD.java")],check=True)
        novos = {p.relative_to(classes).as_posix():p.read_bytes() for p in classes.rglob("*.class")}
        novos["best/ah.class"]=instrumentar(original.read("best/ah.class"))
        catalogo=MOD/"patrocinios"
        novos.update({"brasil2027/patrocinios/"+p.relative_to(catalogo).as_posix():p.read_bytes()
                      for p in catalogo.rglob("*") if p.is_file() and p.suffix in {".tsv", ".png"}})
        novos.update({"brasil2027/arte/"+p.name:p.read_bytes() for p in (MOD/"arte").iterdir() if p.is_file()})
        novos["brasil2027/escudos-carreira.tsv"]=(MOD/"escudos-carreira.tsv").read_bytes()
        novos["brasil2027/versao.txt"]=version.encode("ascii")
        def redirecionar(nomes, antigo, novo):
            def constante(valor):
                return bytes([1])+struct.pack(">H",len(valor))+valor
            for nome in nomes:
                dado=original.read(nome)
                if dado.count(constante(antigo))!=1:
                    raise ValueError(f"Referência incompatível em {nome}")
                novos[nome]=dado.replace(constante(antigo),constante(novo))
        redirecionar(["a/ds.class"], b"b/N", b"brasil2027/TabelaAcademia")
        redirecionar(["a/gq.class"], b"javax/swing/JFrame", b"brasil2027/MenuFrame")
        redirecionar(["components/c.class","components/E.class","components/F.class"],
                     b"javax/imageio/ImageIO",b"brasil2027/Fundos")
        redirecionar(["d/n.class","d/X.class","forms/h.class","best/S.class"],
                     b"sun/java2d/SunGraphicsEnvironment",b"brasil2027/TelaUtil")
        java=Path(javac).with_name("java.exe") if Path(javac).parent!=Path(".") else "java"
        for nome, ferramenta in [("best/ah","Uniformizar"),("d/n","PrepararTelas"),("best/S","PrepararTelas")]:
            preparado=classes/"transformacao.bin"
            preparado.write_bytes(novos[nome+".class"])
            subprocess.run([str(java), "--class-path", f"{base};{classes}/*",
                            str(MOD/"distribuicao"/(ferramenta+".java")),str(preparado),nome],check=True)
            novos[nome+".class"]=preparado.read_bytes()
        with saida.open("wb") as arquivo:
            arquivo.write(base.read_bytes()[:min(i.header_offset for i in original.infolist())])
            with zipfile.ZipFile(arquivo,"w",zipfile.ZIP_DEFLATED) as destino:
                for item in original.infolist():
                    destino.writestr(item,novos.pop(item.filename) if item.filename in novos else original.read(item))
                for nome,dado in novos.items():destino.writestr(nome,dado)
        with zipfile.ZipFile(saida) as z:
            if z.testzip():raise ValueError("Motor corrompido")
if __name__=="__main__":
    p=argparse.ArgumentParser();p.add_argument("base",type=Path);p.add_argument("saida",type=Path)
    p.add_argument("--javac",default="javac");p.add_argument("--version",default="3.2.0");a=p.parse_args();motor(a.base.resolve(),a.saida.resolve(),a.javac,a.version)
