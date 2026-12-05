import java.lang.classfile.*;
import java.lang.classfile.instruction.*;
import java.lang.constant.ClassDesc;
import java.lang.constant.MethodTypeDesc;
import java.nio.file.*;

class PrepararTelas {
    private static final ClassDesc APRESENTACAO=ClassDesc.of("brasil2027.Apresentacao");

    public static void main(String[] args) throws Exception {
        ClassFile cf=ClassFile.of();
        Path arquivo=Path.of(args[0]);
        String classe=args[1];
        int[] insercoes={0};
        ClassModel modelo=cf.parse(Files.readAllBytes(arquivo));
        byte[] novo=cf.transformClass(modelo, (destino, elemento)->{
            if(elemento instanceof MethodModel metodo){
                boolean editor=classe.equals("d/n") && metodo.methodName().equalsString("<init>");
                boolean navegacao=classe.equals("best/S") && (metodo.methodName().equalsString("aZ")
                        || metodo.methodName().equalsString("<init>") || metodo.methodName().equalsString("cX"));
                if(editor || navegacao){
                    destino.transformMethod(metodo,MethodTransform.transformingCode((codigo,op)->{
                        if(editor && op instanceof ReturnInstruction ret && ret.opcode()==Opcode.RETURN){
                            codigo.aload(0).invokestatic(APRESENTACAO,"editor",
                                    MethodTypeDesc.ofDescriptor("(Ld/n;)V"));
                            insercoes[0]++;
                        }else if(navegacao && op instanceof InvokeInstruction inv && inv.opcode()==Opcode.INVOKEVIRTUAL
                                && inv.name().equalsString("setVisible") && inv.type().equalsString("(Z)V")
                                && (inv.owner().asInternalName().equals("javax/swing/JDialog") || inv.owner().asInternalName().equals("javax/swing/JFrame"))){
                            codigo.invokestatic(APRESENTACAO,"exibir",MethodTypeDesc.ofDescriptor("(Ljava/awt/Window;Z)V"));
                            insercoes[0]++;
                            return;
                        }
                        codigo.with(op);
                    }));
                    return;
                }
            }
            destino.with(elemento);
        });
        if(insercoes[0]!=(classe.equals("best/S")?3:1))throw new IllegalStateException("Fluxos incompatíveis em "+classe+": "+insercoes[0]);
        Files.write(arquivo,novo);
    }
}
