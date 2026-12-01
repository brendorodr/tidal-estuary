"""Gera a estrutura vazia (7x6x7) usada pelos GameTests do mod Estuario.

Uso: python ferramentas/gerar_estrutura_teste.py
"""
import gzip
import os
import struct

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SAIDA = os.path.join(RAIZ, "src", "main", "resources", "data", "estuario", "structure", "vazio.nbt")


def s(txt):
    b = txt.encode("utf-8")
    return struct.pack(">H", len(b)) + b


def tag(tipo, nome, carga):
    return bytes([tipo]) + s(nome) + carga


def lista(tipo_item, itens):
    return bytes([tipo_item]) + struct.pack(">i", len(itens)) + b"".join(itens)


def main():
    tamanho = lista(3, [struct.pack(">i", v) for v in (7, 6, 7)])
    paleta = lista(10, [tag(8, "Name", s("minecraft:air")) + b"\x00"])
    corpo = (
        tag(3, "DataVersion", struct.pack(">i", 3955))
        + tag(9, "size", tamanho)
        + tag(9, "palette", paleta)
        + tag(9, "blocks", lista(10, []))
        + tag(9, "entities", lista(10, []))
        + b"\x00"
    )
    os.makedirs(os.path.dirname(SAIDA), exist_ok=True)
    with gzip.open(SAIDA, "wb") as f:
        f.write(tag(10, "", corpo))
    print("OK:", SAIDA)


if __name__ == "__main__":
    main()
