"""Rebuilds the current self-contained installer from its release and a new Java 25 engine."""
import argparse
import hashlib
import os
import subprocess
import tempfile
import zipfile
from io import BytesIO
from pathlib import Path

HERE = Path(__file__).resolve().parent
PROJECT = HERE.parent
ARTE = PROJECT / "arte"
SETUP = "Instalar-Brasfoot-2027-Remastered.exe"
RECURSOS = ("dados.zip", "original.tsv", "menu.jpg", "remastered.ico")


def extrair(instalador, pasta):
    script = pasta / "extrair-recursos.ps1"
    script.write_text(r'''param([string]$AssemblyPath,[string]$OutputPath)
$ErrorActionPreference = 'Stop'
$assembly = [Reflection.Assembly]::LoadFile([IO.Path]::GetFullPath($AssemblyPath))
foreach ($name in $assembly.GetManifestResourceNames()) {
    $source = $assembly.GetManifestResourceStream($name)
    $target = [IO.File]::Create((Join-Path $OutputPath $name))
    try { $source.CopyTo($target) } finally { $target.Dispose(); $source.Dispose() }
}
''', encoding="utf-8")
    subprocess.run(["powershell.exe", "-NoProfile", "-ExecutionPolicy", "Bypass", "-File",
                    str(script), str(instalador), str(pasta)], check=True)
    faltantes = [nome for nome in RECURSOS if not (pasta / nome).is_file()]
    if faltantes:
        raise ValueError("Instalador base sem os recursos: " + ", ".join(faltantes))


def atualizar_dados(dados, motor, versao):
    with zipfile.ZipFile(motor) as arquivo_motor:
        if arquivo_motor.read("brasil2027/versao.txt").decode("ascii") != versao:
            raise ValueError("Versão do motor não corresponde ao pacote pedido")
    substituto = motor.read_bytes()
    with zipfile.ZipFile(dados) as origem:
        itens = {info.filename: origem.read(info.filename) for info in origem.infolist()
                 if not info.is_dir()}
    if "Brasfoot-Interface.exe" not in itens or ".remastered-manifest" not in itens:
        raise ValueError("Pacote base incompatível com o instalador atual")
    linhas = itens[".remastered-manifest"].decode("utf-8").splitlines()
    atualizada = False
    novas = []
    digest = hashlib.sha256(substituto).hexdigest().upper()
    for linha in linhas:
        valor, nome = linha.split("\t", 1)
        if nome == "Brasfoot-Interface.exe":
            valor = digest
            atualizada = True
        novas.append(valor + "\t" + nome)
    if not atualizada:
        raise ValueError("Manifesto base não contém Brasfoot-Interface.exe")
    itens["Brasfoot-Interface.exe"] = substituto
    itens[".remastered-manifest"] = ("\n".join(novas) + "\n").encode("utf-8")
    with zipfile.ZipFile(dados, "w", zipfile.ZIP_DEFLATED) as destino:
        for nome, conteudo in sorted(itens.items()):
            destino.writestr(nome, conteudo)


def compilar(dados, saida):
    csc = Path(os.environ["WINDIR"]) / "Microsoft.NET/Framework64/v4.0.30319/csc.exe"
    referencias = ["System.Windows.Forms", "System.Web.Extensions", "System.IO.Compression",
                   "System.IO.Compression.FileSystem", "Microsoft.CSharp", "System.Drawing",
                   "System.Management"]
    comando = [str(csc), "/nologo", "/target:winexe", "/optimize+", "/out:" + str(saida),
               "/win32icon:" + str(ARTE / "remastered.ico")]
    comando.extend("/reference:" + item + ".dll" for item in referencias)
    for nome in ("dados.zip", "original.tsv"):
        comando.append("/resource:" + str(dados / nome) + "," + nome)
    for nome in ("menu.jpg", "remastered.ico"):
        comando.append("/resource:" + str(dados / nome) + "," + nome)
    comando.extend(str(HERE / nome) for nome in
                   ("Setup.cs", "Java25.cs", "Original.cs", "JanelaInstalador.cs"))
    subprocess.run(comando, check=True)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("base_installer", type=Path)
    parser.add_argument("motor", type=Path)
    parser.add_argument("saida", type=Path)
    parser.add_argument("--version", required=True)
    args = parser.parse_args()
    args.saida.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix="brasfoot-release-") as temp:
        work = Path(temp)
        extrair(args.base_installer.resolve(), work)
        atualizar_dados(work / "dados.zip", args.motor.resolve(), args.version)
        compilar(work, args.saida.resolve())
    print(args.saida.resolve())


if __name__ == "__main__":
    main()
