using System;
using System.IO;
using System.Windows.Forms;

// The CLR starts this PE when double-clicked. Java reads the attached ZIP as a JAR.
// Older updaters only receive the engine and can therefore still enter via Java 25.
internal static class Compatibilidade {
    [STAThread] static int Main(){
        try { Java25.Abrir(AppDomain.CurrentDomain.BaseDirectory);return 0; }
        catch(OperationCanceledException){return 1;}
        catch(Exception ex){MessageBox.Show(ex.Message,"Brasfoot Remastered 2027");return 1;}
    }
}
