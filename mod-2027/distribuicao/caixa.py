"""Preserva o balanço nativo e observa cada operação de caixa do clube."""
import struct

def instrumentar(data):
    assinaturas = [b"(Lbest/ah;II)V", b"(Lbest/ah;J)V"]
    if b"brasil2027/Financas" in data and all(assinatura in data for assinatura in assinaturas):
        return data
    count = int.from_bytes(data[8:10], "big")
    pos = 10
    entries = [None]
    while len(entries) < count:
        tag = data[pos]
        pos += 1
        if tag == 1:
            size = int.from_bytes(data[pos:pos+2], "big")
            pos += 2
        else:
            size = {3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}[tag]
        entries.append((tag,data[pos:pos+size]))
        pos += size
        if tag in (5,6):
            entries.append(None)

    extra = bytearray()
    def index(tag, value):
        try:
            return entries.index((tag,value))
        except ValueError:
            entries.append((tag,value))
            extra.append(tag)
            if tag == 1:
                extra.extend(struct.pack(">H",len(value)))
            extra.extend(value)
            return len(entries)-1
    def ref(tag, *values):
        return index(tag, struct.pack(">"+"H"*len(values),*values))
    def utf(s):
        return index(1,s.encode())

    owner = ref(7,utf("brasil2027/Financas"))
    field = ref(9,ref(7,utf("best/ah")),ref(12,utf("nb"),utf("J")))
    fieldid = struct.pack(">H",field)
    rest = data[pos:]
    for name, desc, old, args in [
        ("entrada","(Lbest/ah;II)V",b"\x2a\x2a\xb4"+fieldid+b"\x1b\x85\x61\xb5"+fieldid,b"\x2a\x1b\x1c"),
        ("saida","(Lbest/ah;II)V",b"\x2a\x2a\xb4"+fieldid+b"\x1b\x85\x65\xb5"+fieldid,b"\x2a\x1b\x1c"),
        ("debito","(Lbest/ah;J)V",b"\x2a\x2a\xb4"+fieldid+b"\x1f\x65\xb5"+fieldid,b"\x2a\x1f"),
    ]:
        if rest.count(old)!=1:
            raise ValueError("Motor incompatível com o extrato: "+name)
        method = ref(10,owner,ref(12,utf(name),utf(desc)))
        call = args+b"\xb8"+struct.pack(">H",method)
        rest = rest.replace(old,call.ljust(len(old),b"\x00"))
    return data[:8]+struct.pack(">H",len(entries))+data[10:pos]+extra+rest
