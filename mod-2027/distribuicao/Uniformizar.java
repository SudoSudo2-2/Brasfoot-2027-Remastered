import java.lang.classfile.*;
import java.lang.classfile.instruction.ReturnInstruction;
import java.lang.constant.ClassDesc;
import java.lang.constant.MethodTypeDesc;
import java.nio.file.Files;
import java.nio.file.Path;

class Uniformizar {
    public static void main(String[] args) throws Exception {
        Path arquivo=Path.of(args[0]);
        ClassFile cf=ClassFile.of();
        ClassDesc clube=ClassDesc.of("best.ah");
        ClassDesc financas=ClassDesc.of("brasil2027.Financas");
        ClassDesc icone=ClassDesc.of("javax.swing.ImageIcon");
        int[] alterados={0};
        byte[] resultado=cf.transformClass(cf.parse(Files.readAllBytes(arquivo)),(classe,elemento)->{
            if(elemento instanceof MethodModel metodo){
                boolean camisa=metodo.methodName().equalsString("bU") && metodo.methodType().equalsString("(I)Ljavax/swing/ImageIcon;");
                boolean conjunto=metodo.methodName().equalsString("kN") && metodo.methodType().equalsString("()[Ljavax/swing/ImageIcon;");
                if(camisa||conjunto){
                    alterados[0]++;
                    ClassDesc tipo=camisa?icone:icone.arrayType();
                    classe.transformMethod(metodo,MethodTransform.transformingCode((code,op)->{
                        if(op instanceof ReturnInstruction ret && ret.opcode()==Opcode.ARETURN){
                            code.aload(0);
                            code.invokestatic(financas,camisa?"uniforme":"uniformes",MethodTypeDesc.of(tipo,tipo,clube));
                        }
                        code.with(op);
                    }));
                    return;
                }
            }
            classe.with(elemento);
        });
        if(alterados[0]!=2)throw new IllegalArgumentException("M?todos de uniforme incompat?veis");
        Files.write(arquivo,resultado);
    }
}
