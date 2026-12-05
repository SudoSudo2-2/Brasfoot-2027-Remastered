"""Rebuilds the current self-contained installer from its release and a new Java 25 engine."""
import argparse
import hashlib
import json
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
LAUNCHER = "Iniciar-Brasfoot.exe"
MANIFEST = "atualizacao.json"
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


def compilar_atualizador(saida):
    csc = Path(os.environ["WINDIR"]) / "Microsoft.NET/Framework64/v4.0.30319/csc.exe"
    referencias = ["System.Windows.Forms", "System.Web.Extensions", "System.IO.Compression",
                   "System.IO.Compression.FileSystem"]
    comando = [str(csc), "/nologo", "/target:winexe", "/optimize+", "/out:" + str(saida),
               "/win32icon:" + str(ARTE / "remastered.ico")]
    comando.extend("/reference:" + item + ".dll" for item in referencias)
    comando.extend(str(fonte) for fonte in (PROJECT / "IniciarBrasfoot.cs", HERE / "Java25.cs"))
    subprocess.run(comando, check=True)


def atualizar_dados(dados, motor, launcher, versao):
    with zipfile.ZipFile(motor) as arquivo_motor:
        if arquivo_motor.read("brasil2027/versao.txt").decode("ascii") != versao:
            raise ValueError("Versão do motor não corresponde ao pacote pedido")
    substitutos = {
        "Brasfoot-Interface.exe": motor.read_bytes(),
        LAUNCHER: launcher.read_bytes(),
    }
    with zipfile.ZipFile(dados) as origem:
        itens = {info.filename: origem.read(info.filename) for info in origem.infolist()
                 if not info.is_dir()}
    if any(nome not in itens for nome in substitutos) or ".remastered-manifest" not in itens:
        raise ValueError("Pacote base incompatível com o instalador atual")
    linhas = itens[".remastered-manifest"].decode("utf-8").splitlines()
    atualizados = set()
    novas = []
    for linha in linhas:
        valor, nome = linha.split("\t", 1)
        if nome in substitutos:
            valor = hashlib.sha256(substitutos[nome]).hexdigest().upper()
            atualizados.add(nome)
        novas.append(valor + "\t" + nome)
    if atualizados != set(substitutos):
        raise ValueError("Manifesto base não contém o motor e o iniciador")
    itens.update(substitutos)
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


def gerar_manifesto(dados, instalador, versao):
    with zipfile.ZipFile(dados) as arquivo:
        launcher = arquivo.read(LAUNCHER)
    manifesto = {
        "version": versao,
        "installer": SETUP,
        "installer_sha256": hashlib.sha256(instalador.read_bytes()).hexdigest(),
        "launcher_sha256": hashlib.sha256(launcher).hexdigest(),
    }
    destino = instalador.with_name(MANIFEST)
    destino.write_text(json.dumps(manifesto, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    return destino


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
        launcher = work / LAUNCHER
        compilar_atualizador(launcher)
        atualizar_dados(work / "dados.zip", args.motor.resolve(), launcher, args.version)
        compilar(work, args.saida.resolve())
        manifesto = gerar_manifesto(work / "dados.zip", args.saida.resolve(), args.version)
    print(args.saida.resolve())
    print(manifesto.resolve())


if __name__ == "__main__":
    main()
