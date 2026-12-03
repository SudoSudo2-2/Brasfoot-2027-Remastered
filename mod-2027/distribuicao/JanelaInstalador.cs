using System;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.IO;
using System.Reflection;
using System.Threading.Tasks;
using System.Windows.Forms;

internal sealed class JanelaInstalador:Form {
    readonly PictureBox capa=new PictureBox();
    readonly Timer movimento=new Timer();
    readonly Image foto;
    readonly Label fase=new Label();
    readonly ProgressBar barra=new ProgressBar();
    readonly Button instalar=new Button(),voltar=new Button(),escolher=new Button();
    readonly CheckBox migrar=new CheckBox(),remover=new CheckBox();
    readonly Label origem=new Label();
    readonly string destino;
    string antiga;
    DateTime inicio=DateTime.UtcNow;
    bool trabalhando,terminou;

    internal JanelaInstalador(string root){
        destino=root;antiga=Original.Encontrar();
        Text="Instalar Brasfoot Remastered 2027";StartPosition=FormStartPosition.CenterScreen;
        Font=new Font("Segoe UI",10);AutoScaleMode=AutoScaleMode.Dpi;AutoScaleDimensions=new SizeF(96,96);
        BackColor=Color.FromArgb(27,21,39);ForeColor=Color.White;
        ClientSize=new Size(830,548);MinimumSize=new Size(720,520);
        using(var recurso=Assembly.GetExecutingAssembly().GetManifestResourceStream("menu.jpg"))
        using(var img=Image.FromStream(recurso))foto=new Bitmap(img);
        using(var recurso=Assembly.GetExecutingAssembly().GetManifestResourceStream("remastered.ico"))
        using(var icone=new Icon(recurso))Icon=(Icon)icone.Clone();
        var grade=new TableLayoutPanel{Dock=DockStyle.Fill,RowCount=4,ColumnCount=1};
        grade.RowStyles.Add(new RowStyle(SizeType.Percent,100));grade.RowStyles.Add(new RowStyle(SizeType.AutoSize));
        grade.RowStyles.Add(new RowStyle(SizeType.AutoSize));grade.RowStyles.Add(new RowStyle(SizeType.AutoSize));
        Controls.Add(grade);
        capa.Dock=DockStyle.Fill;capa.Paint+=PintarCapa;grade.Controls.Add(capa,0,0);
        var opcoes=new TableLayoutPanel{Dock=DockStyle.Fill,AutoSize=true,ColumnCount=2,Padding=new Padding(24,12,24,5)};
        opcoes.ColumnStyles.Add(new ColumnStyle(SizeType.Percent,100));opcoes.ColumnStyles.Add(new ColumnStyle(SizeType.AutoSize));
        var local=new Label{Text="Pasta do jogo",AutoSize=true,ForeColor=Color.FromArgb(190,166,222)};
        opcoes.Controls.Add(local,0,0);
        var caminho=new Label{Text=root,AutoSize=true,Margin=new Padding(3,1,0,10)};opcoes.Controls.Add(caminho,0,1);opcoes.SetColumnSpan(caminho,2);
        migrar.Text="Migrar carreiras do Brasfoot 22–23";migrar.AutoSize=true;migrar.Enabled=true;
        opcoes.Controls.Add(migrar,0,2);
        escolher.Text="Escolher pasta…";escolher.AutoSize=true;Botao(escolher,false);opcoes.Controls.Add(escolher,1,2);
        origem.AutoSize=true;origem.ForeColor=local.ForeColor;opcoes.Controls.Add(origem,0,3);opcoes.SetColumnSpan(origem,2);
        remover.Text="Desinstalar o original após verificar todas as carreiras";remover.AutoSize=true;opcoes.Controls.Add(remover,0,4);opcoes.SetColumnSpan(remover,2);
        remover.CheckedChanged+=(s,e)=>{if(remover.Checked)migrar.Checked=true;};
        migrar.CheckedChanged+=(s,e)=>{if(!migrar.Checked)remover.Checked=false;AtualizarOrigem();};
        escolher.Click+=(s,e)=>{using(var dialog=new FolderBrowserDialog{Description="Pasta do Brasfoot 22–23",ShowNewFolderButton=false,SelectedPath=antiga??""}){
            if(dialog.ShowDialog(this)!=DialogResult.OK)return;
            if(!Original.Aceita(dialog.SelectedPath)){MessageBox.Show(this,"A pasta precisa conter bf22-23.exe.",Text);return;}
            antiga=dialog.SelectedPath;migrar.Checked=true;AtualizarOrigem();
        }};
        grade.Controls.Add(opcoes,0,1);
        var progresso=new Panel{Dock=DockStyle.Fill,Height=44,Padding=new Padding(27,2,27,2)};
        fase.Dock=DockStyle.Top;fase.Text=Java25.Localizar()==null?"Java 25 será oferecido antes da instalação.":"Java 25 disponível";
        fase.AutoEllipsis=true;barra.Dock=DockStyle.Bottom;barra.Height=5;barra.Visible=false;progresso.Controls.Add(fase);progresso.Controls.Add(barra);
        grade.Controls.Add(progresso,0,2);
        var botoes=new FlowLayoutPanel{Dock=DockStyle.Fill,AutoSize=true,FlowDirection=FlowDirection.RightToLeft,Padding=new Padding(18,4,20,12)};
        instalar.Text=File.Exists(Path.Combine(root,".remastered-manifest"))?"Atualizar jogo":"Instalar jogo";
        voltar.Text="Cancelar";foreach(var b in new[]{instalar,voltar}){b.AutoSize=true;b.Padding=new Padding(15,5,15,5);Botao(b,b==instalar);botoes.Controls.Add(b);}
        voltar.Click+=(s,e)=>Close();instalar.Click+=(s,e)=>Instalar();grade.Controls.Add(botoes,0,3);
        FormClosing+=(s,e)=>{if(trabalhando)e.Cancel=true;};AtualizarOrigem();
        movimento.Interval=50;movimento.Tick+=(s,e)=>{if(WindowState!=FormWindowState.Minimized)capa.Invalidate();};movimento.Start();
    }
    void AtualizarOrigem(){
        bool existe=Original.Aceita(antiga);
        if(!existe&&migrar.Checked)migrar.Checked=false;
        if(existe&&!trabalhando)remover.Enabled=Original.Removivel(antiga);
        else remover.Enabled=false;
        if(!remover.Enabled)remover.Checked=false;
        origem.Text=existe?(!remover.Enabled?"Edição modificada · apenas migração   ":"")+antiga:"Escolha a pasta do original para importar as carreiras.";
    }
    static void Botao(Button b,bool principal){
        b.FlatStyle=FlatStyle.Flat;b.FlatAppearance.BorderColor=Color.FromArgb(109,81,135);
        b.BackColor=principal?Color.FromArgb(113,53,177):Color.FromArgb(44,34,58);b.ForeColor=Color.White;
    }
    void PintarCapa(object sender,PaintEventArgs e){
        var r=capa.ClientRectangle;if(r.Width==0||r.Height==0)return;
        var g=e.Graphics;g.InterpolationMode=InterpolationMode.HighQualityBilinear;
        double ciclo=.5-.5*Math.Cos((DateTime.UtcNow-inicio).TotalSeconds*.24);
        double escala=Math.Max(r.Width/(double)foto.Width,r.Height/(double)foto.Height)*(1+.075*ciclo);
        int w=(int)Math.Ceiling(foto.Width*escala),h=(int)Math.Ceiling(foto.Height*escala);
        g.DrawImage(foto,new Rectangle((int)((r.Width-w)*(.35+.4*ciclo)),(int)((r.Height-h)*(.22+.10*ciclo)),w,h));
        using(var faixa=new LinearGradientBrush(r,Color.FromArgb(205,15,8,31),Color.Transparent,0f))
        using(var baseFont=new Font("Segoe UI",Math.Max(19,r.Height*.15f),FontStyle.Bold,GraphicsUnit.Pixel))
        using(var sub=new Font("Segoe UI",Math.Max(13,r.Height*.084f),FontStyle.Regular,GraphicsUnit.Pixel)){
            g.FillRectangle(faixa,r);g.DrawString("BRASFOOT",baseFont,Brushes.White,24,r.Height*.45f);
            using(var lilas=new SolidBrush(Color.FromArgb(222,194,255)))g.DrawString("Remastered 2027",sub,lilas,27,r.Height*.67f);
        }
    }
    async void Instalar(){
        if(terminou){Java25.Abrir(destino);Close();return;}
        if(trabalhando)return;
        bool importar=migrar.Checked,desinstalar=remover.Checked,baixar=Java25.Localizar()==null;
        if(baixar&&MessageBox.Show(this,"Baixar e instalar a versão mais recente do Eclipse Temurin 25 para executar o jogo?","Java 25",MessageBoxButtons.YesNo,MessageBoxIcon.Question)!=DialogResult.Yes)return;
        if(desinstalar&&MessageBox.Show(this,"Remover os arquivos originais em "+antiga+" após verificar os saves migrados?",Text,MessageBoxButtons.YesNo,MessageBoxIcon.Question)!=DialogResult.Yes)return;
        trabalhando=true;instalar.Enabled=voltar.Enabled=migrar.Enabled=remover.Enabled=escolher.Enabled=false;
        barra.Visible=true;barra.Style=ProgressBarStyle.Marquee;
        Action<string> status=msg=>BeginInvoke((Action)(()=>fase.Text=msg));
        try{
            await Task.Run(()=>{
                if(baixar)Java25.Baixar(status);
                Setup.Instalar(destino,importar?antiga:null,desinstalar,status);
            });
            terminou=true;fase.Text="Instalação concluída";instalar.Text="Abrir jogo";voltar.Text="Fechar";
        }catch(Exception ex){fase.Text="Instalação interrompida";MessageBox.Show(this,ex.Message,Text,MessageBoxButtons.OK,MessageBoxIcon.Warning);}
        finally{trabalhando=false;voltar.Enabled=instalar.Enabled=true;barra.Visible=false;if(!terminou){migrar.Enabled=escolher.Enabled=true;AtualizarOrigem();}}
    }
    protected override void Dispose(bool disposing){if(disposing){movimento.Dispose();if(foto!=null)foto.Dispose();}base.Dispose(disposing);}
}
