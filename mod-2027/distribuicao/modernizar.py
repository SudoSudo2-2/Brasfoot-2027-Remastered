"""Compila e integra os módulos Java 25 sem alterar o motor de entrada."""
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
        fontes = ["Gestao", "GestaoUI", "AgendaClube", "AgendaUI", "AutoSubstituicao", "Repescagem", "Financas", "FinancasUI", "Premiacao", "Estadual", "CopaBrasil", "CopaBrasil2027", "Intercontinental", "Mundial2029", "ProjecaoFinanceira",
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
                velha, nova = constante(antigo), constante(novo)
                if dado.count(velha)==1:
                    novos[nome]=dado.replace(velha,nova)
                elif dado.count(velha)==0 and dado.count(nova)==1:
                    novos[nome]=dado
                else:
                    raise ValueError(f"Referência incompatível em {nome}")
        redirecionar(["a/ds.class"], b"b/N", b"brasil2027/TabelaAcademia")
        redirecionar(["a/gq.class"], b"javax/swing/JFrame", b"brasil2027/MenuFrame")
        redirecionar(["components/c.class","components/E.class","components/F.class"],
                     b"javax/imageio/ImageIO",b"brasil2027/Fundos")
        redirecionar(["d/n.class","d/X.class","forms/h.class","best/S.class"],
                     b"sun/java2d/SunGraphicsEnvironment",b"brasil2027/TelaUtil")
        java=Path(javac).with_name("java.exe") if Path(javac).parent!=Path(".") else "java"
        uniformizar=original.read("best/ah.class")
        ja_uniforme=(b"brasil2027/Financas" in uniformizar and b"uniforme" in uniformizar and b"uniformes" in uniformizar)
        if not ja_uniforme:
            lista=[("best/ah","Uniformizar")]
        else:
            lista=[]
        for classe, metodo in (("d/n","editor"),("best/S","exibir")):
            dado=original.read(classe+".class")
            if not (b"brasil2027/Apresentacao" in dado and metodo.encode() in dado):
                lista.append((classe,"PrepararTelas"))
        for nome, ferramenta in lista:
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
