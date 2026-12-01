"""Gera TODOS os assets e dados do mod Estuario (NeoForge 1.21.1 + GeckoLib 4).

- modelos GeckoLib (geo/block/*.geo.json) montados aqui em codigo
- animacoes (animations/block/*.animation.json)
- texturas atlas por tier (textures/block/<modelo>_<tier>.png)
- blockstates, modelos de particula, modelos de item (builtin/entity)
- traducoes pt_br / en_us, receitas, loot tables e tags

Uso:  python ferramentas/gerar_assets.py   (de dentro da pasta mod-estuario)
As coordenadas dos cubos abaixo sao as mesmas do Blockbench em formato Java (0..16).
"""
import json
import math
import os
import random

from PIL import Image

MODID = "estuario"
RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(RAIZ, "src", "main", "resources")
ASSETS = os.path.join(RES, "assets", MODID)
DATA = os.path.join(RES, "data")

TIERS = ["basico", "reforcado", "avancado"]


# ================================================================ util
def salvar_json(caminho, dados):
    os.makedirs(os.path.dirname(caminho), exist_ok=True)
    with open(caminho, "w", encoding="utf-8") as f:
        json.dump(dados, f, ensure_ascii=False, indent=2)
        f.write("\n")


def clamp(v):
    return max(0, min(255, int(v)))


def cor(c, d=0):
    return (clamp(c[0] + d), clamp(c[1] + d), clamp(c[2] + d), 255)


def nova(base, amp, seed):
    rng = random.Random(seed)
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), cor(base, rng.randint(-amp, amp)))
    return im, rng


def borda(im, d, largura=1):
    for y in range(16):
        for x in range(16):
            if x < largura or y < largura or x > 15 - largura or y > 15 - largura:
                im.putpixel((x, y), cor(im.getpixel((x, y)), d))


# ================================================================ texturas (16x16 por material)
METAL = [(176, 112, 74), (150, 156, 164), (66, 150, 142)]       # cobre / ferro / prismarinho
REBITE = [(232, 168, 120), (214, 218, 224), (236, 204, 84)]       # destaque por tier
MADEIRA = [(139, 100, 58), (92, 66, 44), (54, 104, 100)]
PA = [(112, 80, 46), (138, 142, 150), (84, 176, 166)]
ROTOR = [(206, 124, 70), (38, 150, 162), (170, 236, 236)]
ENERGIA = [(70, 214, 226), (120, 236, 110), (232, 110, 236)]


def t_madeira(t):
    im, rng = nova(MADEIRA[t], 7, 3 + t)
    for y in range(16):
        if y % 4 == 3:
            for x in range(16):
                im.putpixel((x, y), cor(MADEIRA[t], -36 + rng.randint(-5, 5)))
    for y in (1, 5, 9, 13):
        im.putpixel((1, y), cor(REBITE[t]))
        im.putpixel((14, y), cor(REBITE[t]))
    return im


def t_pa(t):
    im, _ = nova(PA[t], 6, 10 + t)
    for x in range(16):
        if x % 5 == 0:
            for y in range(16):
                im.putpixel((x, y), cor(im.getpixel((x, y)), -14))
    borda(im, -28)
    return im


def t_metal(t, seed=20):
    im, _ = nova(METAL[t], 5, seed + t)
    borda(im, -38)
    for x in range(1, 15):
        im.putpixel((x, 1), cor(im.getpixel((x, 1)), 18))
    for (x, y) in [(2, 2), (13, 2), (2, 13), (13, 13)]:
        im.putpixel((x, y), cor(REBITE[t]))
        im.putpixel((x + 1, y + 1), cor(METAL[t], -50))
    return im


def t_metal_topo(t):
    im = t_metal(t, 30)
    for y in range(4, 12):
        for x in range(4, 12):
            im.putpixel((x, y), cor((40, 44, 48)) if y % 2 == 0 else cor(METAL[t], -20))
    return im


def t_interior(t):
    im, _ = nova((54, 62, 70), 5, 40 + t)
    borda(im, -14)
    return im


def t_eixo(t):
    im, _ = nova((92, 96, 102), 6, 50 + t)
    for x in range(16):
        im.putpixel((x, 0), cor(REBITE[t], -20))
        im.putpixel((x, 15), cor((60, 62, 66)))
    return im


def t_rotor(t):
    im, _ = nova(ROTOR[t], 6, 60 + t)
    for y in range(16):
        im.putpixel((0, y), cor(ROTOR[t], 60))
        im.putpixel((1, y), cor(ROTOR[t], 35))
        im.putpixel((15, y), cor(ROTOR[t], -60))
    return im


def t_concreto(t=0):
    im, rng = nova((128, 128, 124), 9, 1)
    for x in range(16):
        im.putpixel((x, 9), cor((96, 98, 96), rng.randint(-4, 4)))
    for y in range(10, 16):
        for x in range(16):
            p = im.getpixel((x, y))
            if y >= 11 and rng.random() < 0.18:
                im.putpixel((x, y), cor((62, 108, 64), rng.randint(-8, 8)))
            else:
                im.putpixel((x, y), cor(p, -22))
    for (x, y) in [(3, 2), (4, 3), (4, 4), (11, 5), (12, 6)]:
        im.putpixel((x, y), cor((88, 88, 86)))
    return im


def t_concreto_topo(t=0):
    im, _ = nova((140, 140, 136), 7, 2)
    borda(im, -18)
    return im


def t_painel(t=0):
    im, rng = nova((96, 110, 120), 6, 9)
    for y in range(16):
        if y % 3 == 0:
            for x in range(16):
                im.putpixel((x, y), cor((130, 144, 154), rng.randint(-4, 4)))
    for y in range(16):
        for x in range(16):
            if y >= 13 and rng.random() < 0.35:
                im.putpixel((x, y), cor((58, 104, 62), rng.randint(-6, 6)))
            elif rng.random() < 0.06:
                im.putpixel((x, y), cor((150, 82, 40), rng.randint(-10, 10)))
    borda(im, -26)
    return im


def t_volante(t=0):
    im, _ = nova((176, 40, 36), 8, 10)
    for x in range(16):
        im.putpixel((x, 0), cor((226, 92, 80)))
    return im


def t_membrana(t):
    faixa = [(58, 122, 196), (58, 170, 200), (120, 220, 230)][t]
    im, rng = nova((222, 224, 210), 6, 11 + t)
    for y in range(16):
        for x in range(16):
            if y % 3 == 1:
                im.putpixel((x, y), cor(faixa, rng.randint(-10, 10)))
            elif rng.random() < 0.05:
                im.putpixel((x, y), cor((250, 250, 250)))
    return im


def t_tubo(base, seed):
    def f(t):
        im, _ = nova(base, 6, seed + t)
        for y in range(16):
            im.putpixel((0, y), cor(base, 50))
            im.putpixel((15, y), cor(base, -50))
            if y % 5 == 0:
                for x in range(16):
                    im.putpixel((x, y), cor(METAL[t], -10))
        return im
    return f


def t_membrana_topo(t):
    im, _ = nova(METAL[t], 5, 12 + t)
    for y in range(2, 14, 4):
        for x in range(2, 14, 4):
            for dy in range(2):
                for dx in range(2):
                    im.putpixel((x + dx + 1, y + dy + 1), cor((64, 150, 220)))
    borda(im, -26)
    return im


def t_carcaca_acum(t):
    im, _ = nova([(64, 58, 54), (56, 62, 72), (34, 74, 76)][t], 4, 13 + t)
    borda(im, 50)
    for x in range(1, 15):
        im.putpixel((x, 14), cor((230, 190, 40)) if (x // 2) % 2 == 0 else cor((30, 30, 30)))
    return im


def t_celula(t):
    im, _ = nova((30, 40, 48), 4, 70 + t)
    for y in range(16):
        im.putpixel((2, y), cor((80, 96, 110)))
        im.putpixel((3, y), cor((60, 74, 86)))
    for x in range(16):
        im.putpixel((x, 0), cor(METAL[t]))
        im.putpixel((x, 15), cor(METAL[t]))
    return im


def t_energia(t):
    im, _ = nova(ENERGIA[t], 10, 80 + t)
    for y in range(16):
        im.putpixel((7, y), cor(ENERGIA[t], 60))
        im.putpixel((8, y), cor(ENERGIA[t], 40))
    return im


def t_listras(t=0):
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), cor((230, 190, 40)) if ((x + y) // 3) % 2 == 0 else cor((30, 30, 30)))
    return im


def t_cor(c):
    def f(t=0):
        im, _ = nova(c, 8, sum(c))
        borda(im, -30)
        return im
    return f


# ================================================================ construtor de modelo GeckoLib
def uv_auto(d, f, t):
    x1, y1, z1 = f
    x2, y2, z2 = t
    return {
        "north": [16 - x2, 16 - y2, 16 - x1, 16 - y1],
        "south": [x1, 16 - y2, x2, 16 - y1],
        "west": [z1, 16 - y2, z2, 16 - y1],
        "east": [16 - z2, 16 - y2, 16 - z1, 16 - y1],
        "up": [x1, z1, x2, z2],
        "down": [x1, 16 - z2, x2, 16 - z1],
    }[d]


def r3(v):
    return [round(x, 4) for x in v]


class Modelo:
    """Monta um modelo GeckoLib. Coordenadas no espaco Java (0..16, frente = norte = -z)."""

    def __init__(self, nome, materiais):
        self.nome = nome
        self.materiais = materiais
        self.colunas = min(4, len(materiais))
        self.largura = 16 * self.colunas
        linhas = (len(materiais) + 3) // 4
        self.altura = 16 * (1 if linhas == 1 else 2 if linhas == 2 else 4)
        self.ossos = []
        self.por_nome = {}

    def tile(self, mat):
        i = self.materiais.index(mat)
        return 16 * (i % 4), 16 * (i // 4)

    def osso(self, nome, pai=None, pivo=(8, 0, 8), rot=(0, 0, 0)):
        o = {"name": nome, "pivot": r3([-(pivo[0] - 8), pivo[1], pivo[2] - 8])}
        if pai:
            o["parent"] = pai
        if any(rot):
            o["rotation"] = r3([-rot[0], -rot[1], rot[2]])
        o["cubes"] = []
        self.ossos.append(o)
        self.por_nome[nome] = o
        return nome

    def cubo(self, osso, de, ate, mat, rot=None, pivo=None, faces=None, inflate=0):
        """faces: dict lado -> material (ou None para omitir); '*' = padrao."""
        uv = {}
        for d in ["north", "east", "south", "west", "up", "down"]:
            m = mat
            if faces is not None:
                m = faces.get(d, faces.get("*", mat))
            if m is None:
                continue
            u1, v1, u2, v2 = [max(0.0, min(16.0, c)) for c in uv_auto(d, de, ate)]
            if u2 - u1 < 0.05:
                u1 = min(u1, 15.0); u2 = u1 + 1
            if v2 - v1 < 0.05:
                v1 = min(v1, 15.0); v2 = v1 + 1
            ox, oy = self.tile(m)
            u1, u2, v1, v2 = u1 + ox, u2 + ox, v1 + oy, v2 + oy
            if d in ("up", "down"):
                uv[d] = {"uv": r3([u2, v2]), "uv_size": r3([u1 - u2, v1 - v2])}
            else:
                uv[d] = {"uv": r3([u1, v1]), "uv_size": r3([u2 - u1, v2 - v1])}
        c = {
            "origin": r3([-(ate[0] - 8), de[1], de[2] - 8]),
            "size": r3([ate[0] - de[0], ate[1] - de[1], ate[2] - de[2]]),
            "uv": uv,
        }
        if inflate:
            c["inflate"] = inflate
        if rot and any(rot):
            p = pivo or [(de[i] + ate[i]) / 2 for i in range(3)]
            c["pivot"] = r3([-(p[0] - 8), p[1], p[2] - 8])
            c["rotation"] = r3([-rot[0], -rot[1], rot[2]])
        self.por_nome[osso]["cubes"].append(c)

    def anel(self, osso, eixo, centro, r_int, r_ext, ini, fim, lados, mat, passo_extra=0.03):
        """Anel (aro redondo) de `lados` placas girando em volta de `eixo` ('x','y','z')."""
        cx, cy, cz = centro
        meia = r_ext * math.tan(math.pi / lados) + 0.05
        for i in range(lados):
            e = passo_extra if i % 2 else 0
            ang = i * 360.0 / lados
            if eixo == "x":
                de = [ini - e, cy + r_int - e, cz - meia]
                ate = [fim + e, cy + r_ext + e, cz + meia]
                rot = (ang, 0, 0)
            elif eixo == "z":
                de = [cx - meia, cy + r_int - e, ini - e]
                ate = [cx + meia, cy + r_ext + e, fim + e]
                rot = (0, 0, ang)
            else:
                de = [cx - meia, ini - e, cz + r_int - e]
                ate = [cx + meia, fim + e, cz + r_ext + e]
                rot = (0, ang, 0)
            self.cubo(osso, de, ate, mat, rot=rot, pivo=centro)

    def geo(self):
        ossos = []
        for o in self.ossos:
            o = dict(o)
            if not o["cubes"]:
                del o["cubes"]
            ossos.append(o)
        return {
            "format_version": "1.12.0",
            "minecraft:geometry": [{
                "description": {
                    "identifier": f"geometry.{self.nome}",
                    "texture_width": self.largura,
                    "texture_height": self.altura,
                    "visible_bounds_width": 3,
                    "visible_bounds_height": 3,
                    "visible_bounds_offset": [0, 1, 0],
                },
                "bones": ossos,
            }],
        }

    def atlas(self, fabrica, t):
        im = Image.new("RGBA", (self.largura, self.altura), (0, 0, 0, 0))
        for m in self.materiais:
            ox, oy = self.tile(m)
            im.paste(fabrica[m](t), (ox, oy))
        return im


# ================================================================ os modelos
def m_moinho():
    m = Modelo("moinho_de_mare", ["madeira", "pa", "eixo", "metal"])
    m.osso("moinho", pivo=(8, 0, 8))
    m.osso("estrutura", "moinho", (8, 0, 8))
    for x0 in (0, 14):
        m.cubo("estrutura", [x0, 0, 2], [x0 + 2, 2, 14], "madeira")            # pe
        m.cubo("estrutura", [x0, 2, 6.5], [x0 + 2, 15, 9.5], "madeira")         # coluna
        m.cubo("estrutura", [x0 - 0.1, 15, 6], [x0 + 2.1, 16, 10], "metal")     # chapeu
        m.cubo("estrutura", [x0 + 0.25, 1.5, 3.2], [x0 + 1.75, 9, 4.6], "madeira",
               rot=(35, 0, 0), pivo=[x0 + 1, 2, 4])                             # mao-francesa frente
        m.cubo("estrutura", [x0 + 0.25, 1.5, 11.4], [x0 + 1.75, 9, 12.8], "madeira",
               rot=(-35, 0, 0), pivo=[x0 + 1, 2, 12])                           # mao-francesa tras
    m.cubo("estrutura", [1.5, 6.5, 6.5], [3, 9.5, 9.5], "metal")                # mancais
    m.cubo("estrutura", [13, 6.5, 6.5], [14.5, 9.5, 9.5], "metal")

    m.osso("roda", "moinho", (8, 8, 8))
    m.cubo("roda", [2.5, 7.2, 7.2], [13.5, 8.8, 8.8], "eixo")
    m.cubo("roda", [6, 6, 6], [10, 10, 10], "metal")
    for x0 in (4, 11):
        m.anel("roda", "x", (8, 8, 8), 5.8, 7.0, x0, x0 + 1, 16, "madeira")
        for i in range(4):
            m.cubo("roda", [x0 + 0.2, 9.8, 7.55], [x0 + 0.8, 14, 8.45], "madeira",
                   rot=(i * 90 + 45, 0, 0), pivo=[8, 8, 8])
    for i in range(8):
        m.cubo("roda", [4.6, 10.2, 7.6], [11.4, 15.6, 8.4], "pa",
               rot=(i * 45 + 22.5, 0, 0), pivo=[8, 8, 8])
    return m


def m_turbina():
    m = Modelo("turbina_de_mare", ["metal", "metal_topo", "interior", "rotor", "eixo"])
    m.osso("turbina", pivo=(8, 0, 8))
    m.osso("carcaca", "turbina", (8, 0, 8))
    m.cubo("carcaca", [0, 0, 0], [16, 2, 16], "metal", faces={"*": "metal", "up": "interior"})
    m.cubo("carcaca", [0, 14, 0], [16, 16, 16], "metal",
           faces={"*": "metal", "up": "metal_topo", "down": "interior"})
    m.cubo("carcaca", [0, 2, 0], [2, 14, 16], "metal", faces={"*": "metal", "east": "interior"})
    m.cubo("carcaca", [14, 2, 0], [16, 14, 16], "metal", faces={"*": "metal", "west": "interior"})
    m.cubo("carcaca", [2, 2, 14], [14, 14, 16], "metal", faces={"*": "metal", "north": "interior"})
    m.anel("carcaca", "z", (8, 8, 2), 5.3, 6.0, 0.6, 3, 16, "metal")            # duto redondo
    m.cubo("carcaca", [7.5, 2, 10.5], [8.5, 6.6, 11.5], "metal")                # escoras
    m.cubo("carcaca", [7.5, 9.4, 10.5], [8.5, 14, 11.5], "metal")
    m.cubo("carcaca", [6.5, 6.5, 9.5], [9.5, 9.5, 12.5], "metal")               # mancal

    m.osso("rotor", "turbina", (8, 8, 4.25))
    m.cubo("rotor", [7.25, 7.25, 4], [8.75, 8.75, 10], "eixo")
    m.cubo("rotor", [6.5, 6.5, 3], [9.5, 9.5, 5.5], "rotor")
    m.cubo("rotor", [7, 7, 2], [9, 9, 3], "rotor")
    for i in range(4):
        nome = f"pa_{i + 1}"
        m.osso(nome, "rotor", (8, 8, 4.25), rot=(0, 0, i * 90 + 45))
        m.cubo(nome, [7, 9.2, 3.9], [9, 13.2, 4.6], "rotor", rot=(0, 25, 0), pivo=[8, 11, 4.25])
    return m


def m_membrana():
    m = Modelo("membrana_osmotica",
               ["estrutura", "membrana", "tubo_doce", "tubo_salgado", "topo"])
    m.osso("membrana", pivo=(8, 0, 8))
    m.osso("estrutura", "membrana", (8, 0, 8))
    m.cubo("estrutura", [0, 0, 0], [16, 2, 16], "estrutura")
    m.cubo("estrutura", [0, 12.5, 0], [16, 14, 16], "estrutura", faces={"*": "estrutura", "up": "topo"})
    for (x0, z0) in [(0, 0), (14, 0), (0, 14), (14, 14)]:
        m.cubo("estrutura", [x0, 2, z0], [x0 + 2, 12.5, z0 + 2], "estrutura")
    m.cubo("estrutura", [-0.3, 2.5, 6], [2, 12, 10], "tubo_doce")
    m.cubo("estrutura", [2, 7, 7], [3.2, 9, 9], "tubo_doce")
    m.cubo("estrutura", [14, 2.5, 6], [16.3, 12, 10], "tubo_salgado")
    m.cubo("estrutura", [12.8, 7, 7], [14, 9, 9], "tubo_salgado")

    m.osso("membranas", "membrana", (8, 2, 8))
    for k in range(5):
        y0 = 2.6 + k * 2
        e = 0.08 * (k % 2)
        m.cubo("membranas", [3.2 - e, y0, 3.2 - e], [12.8 + e, y0 + 1.2, 12.8 + e], "membrana")

    m.osso("bomba", "membrana", (8, 14, 8))
    m.cubo("bomba", [7, 13.6, 7], [9, 15, 9], "estrutura")
    m.cubo("bomba", [5.5, 15, 5.5], [10.5, 16.5, 10.5], "tubo_doce",
           faces={"*": "tubo_doce", "up": "topo"})
    return m


def m_acumulador():
    m = Modelo("acumulador_de_mare",
               ["carcaca", "topo", "celula", "energia", "terminal_pos", "terminal_neg", "saida"])
    m.osso("acumulador", pivo=(8, 0, 8))
    m.osso("carcaca", "acumulador", (8, 0, 8))
    m.cubo("carcaca", [0, 0, 0], [16, 2, 16], "carcaca")
    m.cubo("carcaca", [0, 14, 0], [16, 16, 16], "carcaca", faces={"*": "carcaca", "up": "topo"})
    for (x0, z0) in [(0, 0), (14, 0), (0, 14), (14, 14)]:
        m.cubo("carcaca", [x0, 2, z0], [x0 + 2, 14, z0 + 2], "carcaca")
    # celula: prisma de 16 lados = uniao de 8 faixas giradas (cantos caem nos vertices)
    a = 5.0
    b = a * math.tan(math.pi / 16) + 0.02
    for k in range(8):
        dy = 0.012 * k
        m.cubo("carcaca", [8 - a, 2 + dy, 8 - b], [8 + a, 14 - dy, 8 + b], "celula",
               rot=(0, k * 22.5, 0), pivo=[8, 8, 8])
    m.cubo("carcaca", [4.5, 1.6, -0.3], [11.5, 3.6, 0.4], "saida")             # porta de saida (frente)
    m.cubo("carcaca", [3.5, 16, 3.5], [5.5, 17, 5.5], "terminal_pos")
    m.cubo("carcaca", [10.5, 16, 10.5], [12.5, 17, 12.5], "terminal_neg")

    m.osso("nivel", "acumulador", (8, 3.5, 8))
    for k in range(4):
        m.cubo("nivel", [7.1, 3.5, 2.75], [8.9, 12.5, 3.1], "energia",
               rot=(0, k * 90, 0), pivo=[8, 8, 8])
    m.osso("luz", "acumulador", (8, 15, -0.1))
    m.cubo("luz", [7, 14.4, -0.4], [9, 15.6, 0.05], "energia")
    return m


def m_comporta():
    m = Modelo("comporta", ["concreto", "painel", "metal", "volante", "eixo"])
    m.osso("comporta", pivo=(8, 0, 8))
    m.osso("estrutura", "comporta", (8, 0, 8))
    m.cubo("estrutura", [0, 0, 4], [3, 16, 12], "concreto")
    m.cubo("estrutura", [13, 0, 4], [16, 16, 12], "concreto")
    for x0 in (3, 12.2):
        m.cubo("estrutura", [x0, 0, 6.2], [x0 + 0.8, 13, 6.9], "metal")
        m.cubo("estrutura", [x0, 0, 9.1], [x0 + 0.8, 13, 9.8], "metal")
    m.cubo("estrutura", [3, 13, 5.5], [13, 16, 6.9], "metal")
    m.cubo("estrutura", [3, 13, 9.1], [13, 16, 10.5], "metal")

    m.osso("painel", "comporta", (8, 0, 8))
    m.cubo("painel", [3.8, 0, 7], [12.2, 12.8, 9], "painel")
    m.cubo("painel", [3.8, 3, 6.6], [12.2, 4, 7], "metal")
    m.cubo("painel", [3.8, 8, 6.6], [12.2, 9, 7], "metal")
    m.cubo("painel", [7.5, 12.8, 7.5], [8.5, 16.4, 8.5], "eixo")

    m.osso("volante", "comporta", (8, 17, 8))
    m.cubo("volante", [7, 16.4, 7], [9, 17.6, 9], "eixo")
    m.anel("volante", "y", (8, 17, 8), 2.6, 3.3, 16.6, 17.4, 8, "volante")
    m.cubo("volante", [5, 16.8, 7.7], [11, 17.2, 8.3], "volante")
    m.cubo("volante", [7.7, 16.8, 5], [8.3, 17.2, 11], "volante")
    return m


FABRICAS = {
    "moinho_de_mare": {"madeira": t_madeira, "pa": t_pa, "eixo": t_eixo, "metal": t_metal},
    "turbina_de_mare": {"metal": t_metal, "metal_topo": t_metal_topo, "interior": t_interior,
                        "rotor": t_rotor, "eixo": t_eixo},
    "membrana_osmotica": {"estrutura": t_metal, "membrana": t_membrana,
                          "tubo_doce": t_tubo((60, 110, 200), 90),
                          "tubo_salgado": t_tubo((52, 150, 110), 95), "topo": t_membrana_topo},
    "acumulador_de_mare": {"carcaca": t_carcaca_acum, "topo": t_metal_topo, "celula": t_celula,
                           "energia": t_energia, "terminal_pos": t_cor((190, 44, 40)),
                           "terminal_neg": t_cor((50, 90, 200)), "saida": t_listras},
    "comporta": {"concreto": t_concreto, "painel": t_painel, "metal": t_metal,
                 "volante": t_volante, "eixo": t_eixo},
}

MODELOS = [m_moinho, m_turbina, m_membrana, m_acumulador, m_comporta]


# ================================================================ animacoes
def giro(osso, eixo, comprimento, voltas=1, sinal=1):
    idx = {"x": 0, "y": 1, "z": 2}[eixo]
    chaves = {}
    passos = 4 * voltas
    for k in range(passos + 1):
        v = [0, 0, 0]
        v[idx] = sinal * 90 * k
        chaves[f"{comprimento * k / passos:.4f}".rstrip("0").rstrip(".") or "0"] = {"vector": v}
    return {osso: {"rotation": chaves}}


def chaves(pares, interp="catmullrom"):
    out = {}
    for t, v in pares:
        nome = f"{t:.4f}".rstrip("0").rstrip(".") or "0"
        out[nome] = {"vector": v, "lerp_mode": interp} if interp != "linear" else {"vector": v}
    return out


ANIMACOES = {
    "moinho_de_mare": {
        "animation.moinho_de_mare.girando": {
            "loop": True, "animation_length": 4, "bones": giro("roda", "x", 4, 1, -1)},
    },
    "turbina_de_mare": {
        "animation.turbina_de_mare.girando": {
            "loop": True, "animation_length": 2, "bones": giro("rotor", "z", 2, 1, 1)},
    },
    "membrana_osmotica": {
        "animation.membrana_osmotica.filtrando": {
            "loop": True, "animation_length": 2,
            "bones": {
                "bomba": {"position": chaves([(0, [0, 0, 0]), (0.5, [0, -1.2, 0]), (1, [0, 0, 0]),
                                              (1.5, [0, -1.2, 0]), (2, [0, 0, 0])])},
                "membranas": {"scale": chaves([(0, [1, 1, 1]), (0.5, [1.03, 0.96, 1.03]), (1, [1, 1, 1]),
                                               (1.5, [1.03, 0.96, 1.03]), (2, [1, 1, 1])])},
            }},
    },
    "acumulador_de_mare": {
        "animation.acumulador_de_mare.ativo": {
            "loop": True, "animation_length": 1,
            "bones": {"luz": {"scale": chaves([(0, [1, 1, 1]), (0.5, [1.35, 1.35, 1.6]), (1, [1, 1, 1])])}}},
    },
    "comporta": {
        "animation.comporta.abrir": {
            "loop": "hold_on_last_frame", "animation_length": 1.5,
            "bones": {
                "painel": {"position": chaves([(0, [0, 0, 0]), (1.5, [0, 10.5, 0])])},
                "volante": {"rotation": chaves([(0, [0, 0, 0]), (1.5, [0, -720, 0])], "linear")},
            }},
        "animation.comporta.fechar": {
            "loop": "hold_on_last_frame", "animation_length": 1.5,
            "bones": {
                "painel": {"position": chaves([(0, [0, 10.5, 0]), (1.5, [0, 0, 0])])},
                "volante": {"rotation": chaves([(0, [0, -720, 0]), (1.5, [0, 0, 0])], "linear")},
            }},
        "animation.comporta.aberta": {
            "loop": True, "animation_length": 1,
            "bones": {"painel": {"position": chaves([(0, [0, 10.5, 0]), (1, [0, 10.5, 0])], "linear")}}},
    },
}


# ================================================================ blocos
# (id, modelo, tier, nome pt, nome en, ferramenta)
BLOCOS_MAQUINA = []
_NOMES = {
    "moinho_de_mare": (["moinho_de_mare", "moinho_de_mare_reforcado", "moinho_de_mare_avancado"],
                       ["Moinho de Maré", "Moinho de Maré Reforçado", "Moinho de Maré Avançado"],
                       ["Tidal Mill", "Reinforced Tidal Mill", "Advanced Tidal Mill"], "axe"),
    "turbina_de_mare": (["turbina_de_mare", "turbina_de_mare_reforcada", "turbina_de_mare_avancada"],
                        ["Turbina de Maré", "Turbina de Maré Reforçada", "Turbina de Maré Avançada"],
                        ["Tidal Turbine", "Reinforced Tidal Turbine", "Advanced Tidal Turbine"], "pickaxe"),
    "membrana_osmotica": (["membrana_osmotica", "membrana_osmotica_reforcada", "membrana_osmotica_avancada"],
                          ["Membrana Osmótica", "Membrana Osmótica Reforçada", "Membrana Osmótica Avançada"],
                          ["Osmotic Membrane", "Reinforced Osmotic Membrane", "Advanced Osmotic Membrane"],
                          "pickaxe"),
    "acumulador_de_mare": (["acumulador_de_mare", "acumulador_de_mare_reforcado", "acumulador_de_mare_avancado"],
                           ["Acumulador de Maré", "Acumulador de Maré Reforçado", "Acumulador de Maré Avançado"],
                           ["Tidal Accumulator", "Reinforced Tidal Accumulator", "Advanced Tidal Accumulator"],
                           "pickaxe"),
}
for modelo, (ids, pts, ens, ferr) in _NOMES.items():
    for t in range(3):
        BLOCOS_MAQUINA.append((ids[t], modelo, TIERS[t], pts[t], ens[t], ferr))
BLOCOS_MAQUINA.append(("comporta", "comporta", "basico", "Comporta", "Sluice Gate", "pickaxe"))


TEXTOS = {
    # chave: (pt_br, en_us)
    "itemGroup.estuario": ("Tidal Estuary", "Tidal Estuary"),
    "block.estuario.concreto_de_barragem": ("Concreto de Barragem", "Dam Concrete"),
    "item.estuario.filtro_osmotico": ("Filtro Osmótico", "Osmotic Filter"),
    "tier.estuario.basico": ("Tier I — Básico", "Tier I — Basic"),
    "tier.estuario.reforcado": ("Tier II — Reforçado", "Tier II — Reinforced"),
    "tier.estuario.avancado": ("Tier III — Avançado", "Tier III — Advanced"),
    "tooltip.estuario.geracao": ("Geração máxima: %s FE/t", "Max generation: %s FE/t"),
    "tooltip.estuario.capacidade": ("Capacidade: %s FE", "Capacity: %s FE"),
    "tooltip.estuario.transferencia": ("Transferência: %s FE/t", "Transfer: %s FE/t"),
    "tooltip.estuario.moinho": ("Precisa de água embaixo da roda (3x3). Gira com a corrente da maré.",
                                "Needs water under the wheel (3x3). Spins with the tidal current."),
    "tooltip.estuario.turbina": ("Precisa estar submersa (4+ lados com água). Comporta aberta perto = bônus.",
                                 "Must be submerged (4+ water sides). Open sluice gate nearby = bonus."),
    "tooltip.estuario.membrana": ("Precisa de água ao lado, rio E oceano por perto e um Filtro Osmótico.",
                                  "Needs adjacent water, a river AND an ocean nearby, and an Osmotic Filter."),
    "tooltip.estuario.acumulador": ("Recebe energia por todos os lados e envia pela frente.",
                                    "Receives energy on every side and outputs through the front."),
    "tooltip.estuario.comporta": ("Aberta, dá bônus às turbinas a até 4 blocos. Concreto de Barragem perto aumenta o bônus.",
                                  "When open, boosts turbines within 4 blocks. Nearby Dam Concrete raises the bonus."),
    "tooltip.estuario.cabo": ("Liga em cabos do mesmo tipo e em qualquer bloco com energia (FE). Pode ficar debaixo d'água.",
                              "Connects to cables of the same type and any block with energy (FE). Works underwater."),
    "tooltip.estuario.filtro": ("Gasta 1 ponto por segundo de filtragem.", "Uses 1 point per second of filtering."),
    "gui.estuario.energia": ("Energia: %s / %s FE", "Energy: %s / %s FE"),
    "gui.estuario.producao": ("Produção: %s FE/t", "Output: %s FE/t"),
    "gui.estuario.mare": ("Maré: %s%% (%s)", "Tide: %s%% (%s)"),
    "gui.estuario.enchente": ("enchendo", "rising"),
    "gui.estuario.vazante": ("vazando", "falling"),
    "gui.estuario.lua": ("Força da lua: %s%%", "Moon strength: %s%%"),
    "gui.estuario.agua_roda": ("Água sob a roda: %s/9", "Water under wheel: %s/9"),
    "gui.estuario.agua_lados": ("Lados com água: %s/6", "Water sides: %s/6"),
    "gui.estuario.bonus": ("Bônus da comporta: +%s%%", "Sluice bonus: +%s%%"),
    "gui.estuario.filtro": ("Filtro: %s%%", "Filter: %s%%"),
    "gui.estuario.gradiente": ("Oceano: %s  Rio: %s", "Ocean: %s  River: %s"),
    "gui.estuario.sim": ("sim", "yes"),
    "gui.estuario.nao": ("não", "no"),
    "gui.estuario.entrada": ("Entrada: %s FE/t", "Input: %s FE/t"),
    "gui.estuario.saida": ("Saída: %s FE/t", "Output: %s FE/t"),
    "gui.estuario.concreto": ("Concreto de barragem: %s/24", "Dam concrete: %s/24"),
    "gui.estuario.abrir": ("Abrir", "Open"),
    "gui.estuario.fechar": ("Fechar", "Close"),
    "gui.estuario.redstone.0": ("Redstone: ignorar", "Redstone: ignore"),
    "gui.estuario.redstone.1": ("Redstone: abre com sinal", "Redstone: open on signal"),
    "gui.estuario.redstone.2": ("Redstone: fecha com sinal", "Redstone: close on signal"),
    "status.estuario.gerando": ("Gerando energia", "Generating"),
    "status.estuario.sem_agua": ("Sem água suficiente", "Not enough water"),
    "status.estuario.mare_parada": ("Estofo da maré (corrente fraca)", "Slack tide (weak current)"),
    "status.estuario.sem_gradiente": ("Sem rio e oceano por perto", "No river and ocean nearby"),
    "status.estuario.sem_filtro": ("Coloque um Filtro Osmótico", "Insert an Osmotic Filter"),
    "status.estuario.cheio": ("Armazenamento cheio", "Storage full"),
    "status.estuario.sem_mare": ("Não há maré nesta dimensão", "No tides in this dimension"),
    "status.estuario.aberta": ("Comporta aberta", "Gate open"),
    "status.estuario.fechada": ("Comporta fechada", "Gate closed"),
    "status.estuario.ativo": ("Transferindo energia", "Transferring energy"),
    "status.estuario.ocioso": ("Parado", "Idle"),
}


# ================================================================ guia (livro dentro do jogo)
# Cada "\n" vira um novo paragrafo no livro.
GUIA = {
    "item.estuario.guia_do_estuario": ("Guia do Estuário", "Estuary Guide"),
    "tooltip.estuario.guia": ("Botão direito para ler.", "Right-click to read."),
    "guia.estuario.titulo": ("Guia do Estuário", "Estuary Guide"),
    "guia.estuario.subtitulo": ("Energia das marés, do moinho à membrana.", "Tidal power, from mill to membrane."),
    "guia.estuario.sumario": ("Sumário", "Contents"),

    "guia.estuario.inicio.titulo": ("Começando", "Getting started"),
    "guia.estuario.inicio.texto": (
        "Este guia explica cada máquina do Tidal Estuary. Clique num capítulo do sumário ou use as setas.\n"
        "Toda energia aqui é FE, então os geradores também alimentam máquinas de outros mods.\n"
        "Um bom começo: um Moinho de Maré na beira do mar, um Cabo de Cobre e um Acumulador de Maré.\n"
        "Perdeu este livro? Junte um livro com uma alga.",
        "This guide explains every machine in Tidal Estuary. Click a chapter in the contents or use the arrows.\n"
        "All power here is FE, so these generators can also run machines from other mods.\n"
        "A good start: a Tidal Mill on the shore, some Copper Cable and a Tidal Accumulator.\n"
        "Lost this book? Craft a book with some kelp."),

    "guia.estuario.mare.titulo": ("A maré", "The tide"),
    "guia.estuario.mare.texto": (
        "O mar sobe e desce duas vezes por dia. Moinhos e turbinas seguem a corrente, que é mais forte no meio "
        "da enchente e da vazante e quase para quando a maré vira.\n"
        "A lua também conta: lua cheia e lua nova dão as marés mais fortes, quarto crescente e minguante as mais fracas.\n"
        "No Nether e no End não existe maré.\n"
        "A tela de cada gerador mostra a maré naquele momento.",
        "The sea rises and falls twice a day. Mills and turbines follow the current, which is strongest halfway "
        "through the rising and falling tide and almost stops when the tide turns.\n"
        "The moon matters too: full and new moons bring the strongest tides, quarter moons the weakest.\n"
        "There are no tides in the Nether or the End.\n"
        "Every generator's screen shows the current tide."),

    "guia.estuario.moinho.titulo": ("Moinho de Maré", "Tidal Mill"),
    "guia.estuario.moinho.texto": (
        "A roda precisa de água embaixo: pelo menos 3 dos 9 blocos logo abaixo do moinho. Quanto mais água, mais energia.\n"
        "Gera até 20, 60 ou 160 FE/t, conforme o tier.\n"
        "A energia sai por todos os lados, para cabos e máquinas encostadas.",
        "The wheel needs water below it: at least 3 of the 9 blocks right under the mill. More water, more power.\n"
        "Makes up to 20, 60 or 160 FE/t depending on the tier.\n"
        "Power goes out every side, into cables and machines touching it."),

    "guia.estuario.turbina.titulo": ("Turbina de Maré", "Tidal Turbine"),
    "guia.estuario.turbina.texto": (
        "Afunde a turbina: ela precisa de água em pelo menos 4 dos seus 6 lados. Cabos alagados também contam como água.\n"
        "Gera até 40, 120 ou 320 FE/t, conforme o tier.\n"
        "Uma Comporta aberta por perto pode dobrar a geração.",
        "Sink the turbine: it needs water on at least 4 of its 6 sides. Flooded cables count as water too.\n"
        "Makes up to 40, 120 or 320 FE/t depending on the tier.\n"
        "An open Sluice Gate nearby can double its output."),

    "guia.estuario.comporta.titulo": ("Comporta", "Sluice Gate"),
    "guia.estuario.comporta.texto": (
        "Aberta, a comporta dá bônus a todas as turbinas a até 4 blocos.\n"
        "O bônus cresce com o Concreto de Barragem a até 3 blocos dela. Com 24 blocos, a geração das turbinas dobra.\n"
        "Abra pela tela ou use redstone: dá para ignorar o sinal, abrir com sinal ou fechar com sinal.",
        "While open, the gate boosts every turbine within 4 blocks.\n"
        "The boost grows with the Dam Concrete within 3 blocks of the gate. With 24 blocks, turbine output doubles.\n"
        "Open it from its screen or use redstone: ignore the signal, open on signal or close on signal."),

    "guia.estuario.membrana.titulo": ("Membrana Osmótica", "Osmotic Membrane"),
    "guia.estuario.membrana.texto": (
        "A membrana gera energia onde água doce encontra água salgada. Ela precisa de um rio e de um oceano "
        "(ou praia) a até 16 blocos, e de água em pelo menos 2 lados.\n"
        "Não depende da maré: gera 12, 36 ou 96 FE/t sem parar.\n"
        "Coloque um Filtro Osmótico no slot de cima. Cada filtro dura uma hora.",
        "The membrane makes power where fresh water meets salt water. It needs a river and an ocean (or beach) "
        "within 16 blocks, and water on at least 2 sides.\n"
        "It ignores the tide: 12, 36 or 96 FE/t, nonstop.\n"
        "Put an Osmotic Filter in the top slot. Each filter lasts an hour."),

    "guia.estuario.acumulador.titulo": ("Acumulador de Maré", "Tidal Accumulator"),
    "guia.estuario.acumulador.texto": (
        "Guarda a energia dos geradores: 500 mil, 2 milhões ou 8 milhões de FE.\n"
        "Recebe por todos os lados e envia só pela frente, o lado com a faixa amarela e preta.\n"
        "O slot de cima carrega itens; o de baixo descarrega itens para dentro do acumulador.\n"
        "Um comparador encostado dá sinal de redstone conforme a carga.",
        "Stores power from your generators: 500k, 2M or 8M FE.\n"
        "Takes power on every side and only sends it out the front, the side with the yellow and black stripe.\n"
        "The top slot charges items; the bottom slot drains items into the accumulator.\n"
        "A comparator next to it gives a redstone signal based on its charge."),

    "guia.estuario.cabos.titulo": ("Cabos", "Cables"),
    "guia.estuario.cabos.texto": (
        "Os cabos levam a energia entre geradores, acumuladores e máquinas, inclusive de outros mods.\n"
        "Cobre leva 1.000 FE/t, Reforçado 4.000 e Avançado 16.000, somando a rede toda.\n"
        "Cabos de tipos diferentes não se ligam entre si. Podem ficar debaixo d'água sem problema.",
        "Cables carry power between generators, accumulators and machines, including other mods.\n"
        "Copper carries 1,000 FE/t, Reinforced 4,000 and Advanced 16,000, for the whole network.\n"
        "Different cable types don't connect to each other. They work fine underwater."),

    "guia.estuario.tiers.titulo": ("Tiers", "Tiers"),
    "guia.estuario.tiers.texto": (
        "Toda máquina tem três tiers. Para subir, faça a receita com a máquina anterior no centro.\n"
        "O Tier II usa ferro e fragmentos de prismarinho; o Tier III, diamante e cristais de prismarinho. "
        "O acumulador usa ouro e blocos de redstone no Tier II.\n"
        "Os geradores rendem 3x no Tier II e 8x no Tier III.",
        "Every machine has three tiers. To upgrade, craft it with the previous machine in the middle.\n"
        "Tier II uses iron and prismarine shards; Tier III uses diamonds and prismarine crystals. "
        "Accumulators use gold and redstone blocks for Tier II.\n"
        "Generators make 3x at Tier II and 8x at Tier III."),
}


def t_guia():
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    capa, capa_esc, ouro, papel = (40, 112, 106), (22, 70, 66), (236, 204, 84), (238, 228, 204)
    for y in range(2, 15):
        for x in range(2, 14):
            if x == 13 or y == 14:
                im.putpixel((x, y), cor(papel, -20 if (x + y) % 2 else 0))   # folhas
            elif x == 2:
                im.putpixel((x, y), cor(capa_esc))                            # lombada
            else:
                im.putpixel((x, y), cor(capa, (x * 7 + y * 3) % 9 - 4))
    for x in range(3, 13):
        im.putpixel((x, 2), cor(capa, 30))
    # onda dourada na capa
    for x, y in [(4, 8), (5, 7), (6, 7), (7, 8), (8, 9), (9, 9), (10, 8), (11, 7)]:
        im.putpixel((x, y), cor(ouro))
    for x, y in [(5, 10), (6, 11), (7, 11), (8, 10), (9, 11), (10, 11)]:
        im.putpixel((x, y), cor(ouro, -40))
    # marcador
    im.putpixel((10, 14), cor((190, 44, 40)))
    im.putpixel((10, 15), cor((190, 44, 40)))
    return im


# ================================================================ receitas
def shaped(padrao, chaves_, resultado, qtd=1):
    k = {}
    for c, v in chaves_.items():
        k[c] = {"tag": v[1:]} if v.startswith("#") else {"item": v}
    return {"type": "minecraft:crafting_shaped", "category": "redstone", "pattern": padrao, "key": k,
            "result": {"id": resultado, "count": qtd}}


def receitas():
    E = MODID + ":"
    r = {
        "concreto_de_barragem": shaped(["GSG", "SWS", "GSG"], {"G": "minecraft:gravel", "S": "minecraft:sand",
                                                               "W": "minecraft:water_bucket"},
                                       E + "concreto_de_barragem", 8),
        "comporta": shaped(["CIC", "CTC", "CTC"], {"C": E + "concreto_de_barragem", "I": "minecraft:iron_ingot",
                                                   "T": "minecraft:iron_trapdoor"}, E + "comporta"),
        "guia_do_estuario": {"type": "minecraft:crafting_shapeless", "category": "misc",
                             "ingredients": [{"item": "minecraft:book"}, {"item": "minecraft:kelp"}],
                             "result": {"id": E + "guia_do_estuario", "count": 1}},
        "filtro_osmotico": shaped(["SPS", "PKP", "SPS"], {"S": "minecraft:string", "P": "minecraft:paper",
                                                          "K": "minecraft:dried_kelp"}, E + "filtro_osmotico"),
        "moinho_de_mare": shaped(["LPL", "PCP", "LPL"], {"L": "#minecraft:logs", "P": "#minecraft:planks",
                                                         "C": "minecraft:copper_ingot"}, E + "moinho_de_mare"),
        "turbina_de_mare": shaped(["ICI", "CRC", "ICI"], {"I": "minecraft:iron_ingot", "C": "minecraft:copper_ingot",
                                                          "R": "minecraft:redstone"}, E + "turbina_de_mare"),
        "membrana_osmotica": shaped(["IGI", "KCK", "IGI"], {"I": "minecraft:iron_ingot", "G": "minecraft:glass",
                                                            "K": "minecraft:dried_kelp", "C": "minecraft:copper_ingot"},
                                    E + "membrana_osmotica"),
        "acumulador_de_mare": shaped(["CRC", "RBR", "CRC"], {"C": "minecraft:copper_ingot", "R": "minecraft:redstone",
                                                             "B": "minecraft:iron_block"}, E + "acumulador_de_mare"),
    }
    # upgrades de tier: item anterior no centro
    familias = {
        "moinho_de_mare": ["moinho_de_mare", "moinho_de_mare_reforcado", "moinho_de_mare_avancado"],
        "turbina_de_mare": ["turbina_de_mare", "turbina_de_mare_reforcada", "turbina_de_mare_avancada"],
        "membrana_osmotica": ["membrana_osmotica", "membrana_osmotica_reforcada", "membrana_osmotica_avancada"],
        "acumulador_de_mare": ["acumulador_de_mare", "acumulador_de_mare_reforcado", "acumulador_de_mare_avancado"],
    }
    mats = [None,
            {"A": "minecraft:iron_ingot", "B": "minecraft:prismarine_shard"},
            {"A": "minecraft:diamond", "B": "minecraft:prismarine_crystals"}]
    for fam, ids in familias.items():
        for t in (1, 2):
            m = dict(mats[t])
            if fam == "acumulador_de_mare":
                m["B"] = "minecraft:redstone_block" if t == 1 else "minecraft:prismarine_crystals"
                if t == 1:
                    m["A"] = "minecraft:gold_ingot"
            m["X"] = E + ids[t - 1]
            r[ids[t]] = shaped(["ABA", "BXB", "ABA"], m, E + ids[t])
    return r


# ================================================================ cabos (modelos Java comuns, multipart)
CABOS = [
    # id, tier, nome pt, nome en, cor do isolamento, cor da faixa
    ("cabo_de_cobre", 0, "Cabo de Cobre", "Copper Cable", (196, 112, 64), (240, 178, 120)),
    ("cabo_reforcado", 1, "Cabo Reforçado", "Reinforced Cable", (70, 76, 88), (90, 150, 220)),
    ("cabo_avancado", 2, "Cabo Avançado", "Advanced Cable", (40, 112, 106), (236, 204, 84)),
]


def t_cabo(base, faixa, seed):
    im, rng = nova(base, 6, seed)
    for y in range(16):
        for x in range(16):
            if x in (7, 8):
                im.putpixel((x, y), cor(faixa, rng.randint(-8, 8)))
            elif x in (5, 10):
                im.putpixel((x, y), cor(base, -40))
    for y in range(0, 16, 4):
        for x in range(16):
            if x not in (7, 8):
                im.putpixel((x, y), cor(im.getpixel((x, y)), -18))
    return im


def t_cabo_ponta(base, faixa, seed):
    im, _ = nova(base, 5, seed + 1)
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5))
            if d < 2.5:
                im.putpixel((x, y), cor((220, 150, 90)))     # condutor de cobre
            elif d < 4:
                im.putpixel((x, y), cor(faixa))
    borda(im, -40)
    return im


def elemento(de, ate, faces_tex, rot=None):
    faces = {}
    for d in ["north", "south", "east", "west", "up", "down"]:
        tx = faces_tex.get(d, faces_tex.get("*"))
        if tx is None:
            continue
        faces[d] = {"uv": r3(uv_auto(d, de, ate)), "texture": "#" + tx}
    e = {"from": de, "to": ate, "faces": faces}
    if rot:
        e["rotation"] = rot
    return e


def gerar_cabos(tex_dir, pt, en):
    for (cid, t, npt, nen, base, faixa) in CABOS:
        t_cabo(base, faixa, 200 + t).save(os.path.join(tex_dir, cid + ".png"))
        t_cabo_ponta(base, faixa, 200 + t).save(os.path.join(tex_dir, cid + "_ponta.png"))
        tex = {"particle": f"{MODID}:block/{cid}", "cabo": f"{MODID}:block/{cid}",
               "ponta": f"{MODID}:block/{cid}_ponta"}
        nucleo = elemento([5.5, 5.5, 5.5], [10.5, 10.5, 10.5], {"*": "ponta"})
        braco = elemento([6, 6, 0], [10, 10, 5.5], {"*": "cabo", "north": "ponta", "south": None})
        salvar_json(os.path.join(ASSETS, "models", "block", cid + "_nucleo.json"),
                    {"parent": "minecraft:block/block", "textures": tex, "elements": [nucleo]})
        salvar_json(os.path.join(ASSETS, "models", "block", cid + "_braco.json"),
                    {"textures": tex, "elements": [braco]})
        m = f"{MODID}:block/{cid}"
        multipart = [{"apply": {"model": m + "_nucleo"}}]
        rot = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270},
               "up": {"x": 270}, "down": {"x": 90}}
        for lado, r in rot.items():
            multipart.append({"when": {lado: "true"}, "apply": dict({"model": m + "_braco"}, **r)})
        salvar_json(os.path.join(ASSETS, "blockstates", cid + ".json"), {"multipart": multipart})
        salvar_json(os.path.join(ASSETS, "models", "item", cid + ".json"), {
            "parent": "minecraft:block/block", "textures": tex,
            "elements": [nucleo,
                         elemento([0, 6, 6], [5.5, 10, 10], {"*": "cabo", "west": "ponta", "east": None}),
                         elemento([10.5, 6, 6], [16, 10, 10], {"*": "cabo", "east": "ponta", "west": None})]})
        pt[f"block.{MODID}.{cid}"] = npt
        en[f"block.{MODID}.{cid}"] = nen


def receitas_cabos():
    E = MODID + ":"
    return {
        "cabo_de_cobre": shaped(["WWW", "CRC", "WWW"], {"W": "#minecraft:wool_carpets", "C": "minecraft:copper_ingot",
                                                        "R": "minecraft:redstone"}, E + "cabo_de_cobre", 8),
        "cabo_reforcado": shaped(["CPC", "PIP", "CPC"], {"C": E + "cabo_de_cobre", "P": "minecraft:prismarine_shard",
                                                         "I": "minecraft:iron_ingot"}, E + "cabo_reforcado", 4),
        "cabo_avancado": shaped(["CPC", "PDP", "CPC"], {"C": E + "cabo_reforcado", "P": "minecraft:prismarine_crystals",
                                                        "D": "minecraft:diamond"}, E + "cabo_avancado", 4),
    }


# ================================================================ main
DISPLAY_BLOCO = {
    "gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [0.625, 0.625, 0.625]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.25, 0.25, 0.25]},
    "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.5, 0.5, 0.5]},
    "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
    "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]},
    "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]},
}


def main():
    # texturas antigas por peca nao sao mais usadas (ficam so as do concreto)
    tex_dir = os.path.join(ASSETS, "textures", "block")
    os.makedirs(tex_dir, exist_ok=True)
    for f in os.listdir(tex_dir):
        if not f.startswith("concreto_de_barragem"):
            os.remove(os.path.join(tex_dir, f))
    t_concreto().save(os.path.join(tex_dir, "concreto_de_barragem.png"))
    t_concreto_topo().save(os.path.join(tex_dir, "concreto_de_barragem_topo.png"))

    for fn in MODELOS:
        m = fn()
        salvar_json(os.path.join(ASSETS, "geo", "block", m.nome + ".geo.json"), m.geo())
        salvar_json(os.path.join(ASSETS, "animations", "block", m.nome + ".animation.json"),
                    {"format_version": "1.8.0", "animations": ANIMACOES[m.nome], "geckolib_format_version": 2})
        tiers = TIERS if m.nome != "comporta" else ["basico"]
        for t, nome_t in enumerate(tiers):
            m.atlas(FABRICAS[m.nome], t).save(os.path.join(tex_dir, f"{m.nome}_{nome_t}.png"))

    # item filtro
    filtro = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rng = random.Random(5)
    for y in range(2, 14):
        for x in range(3, 13):
            borda_ = x in (3, 12) or y in (2, 13)
            c = (120, 120, 110) if borda_ else ((230, 232, 220) if (y % 3) else (70, 140, 200))
            filtro.putpixel((x, y), cor(c, rng.randint(-8, 8)))
    os.makedirs(os.path.join(ASSETS, "textures", "item"), exist_ok=True)
    filtro.save(os.path.join(ASSETS, "textures", "item", "filtro_osmotico.png"))
    t_guia().save(os.path.join(ASSETS, "textures", "item", "guia_do_estuario.png"))

    # limpa modelos/estados antigos
    for pasta in ["blockstates", os.path.join("models", "block"), os.path.join("models", "item"), "items"]:
        p = os.path.join(ASSETS, pasta)
        if os.path.isdir(p):
            for f in os.listdir(p):
                os.remove(os.path.join(p, f))
    if os.path.isdir(os.path.join(ASSETS, "items")):
        os.rmdir(os.path.join(ASSETS, "items"))

    # concreto: bloco comum
    salvar_json(os.path.join(ASSETS, "models", "block", "concreto_de_barragem.json"),
                {"parent": "minecraft:block/cube_bottom_top",
                 "textures": {"side": f"{MODID}:block/concreto_de_barragem",
                              "top": f"{MODID}:block/concreto_de_barragem_topo",
                              "bottom": f"{MODID}:block/concreto_de_barragem_topo"}})
    salvar_json(os.path.join(ASSETS, "blockstates", "concreto_de_barragem.json"),
                {"variants": {"": {"model": f"{MODID}:block/concreto_de_barragem"}}})
    salvar_json(os.path.join(ASSETS, "models", "item", "concreto_de_barragem.json"),
                {"parent": f"{MODID}:block/concreto_de_barragem"})
    salvar_json(os.path.join(ASSETS, "models", "item", "filtro_osmotico.json"),
                {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/filtro_osmotico"}})
    salvar_json(os.path.join(ASSETS, "models", "item", "guia_do_estuario.json"),
                {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/guia_do_estuario"}})

    # maquinas: modelo so com particula + item desenhado pelo GeckoLib
    for (bid, modelo, tier, _pt, _en, _f) in BLOCOS_MAQUINA:
        salvar_json(os.path.join(ASSETS, "models", "block", bid + ".json"),
                    {"textures": {"particle": f"{MODID}:block/{modelo}_{tier}"}})
        salvar_json(os.path.join(ASSETS, "blockstates", bid + ".json"),
                    {"variants": {"": {"model": f"{MODID}:block/{bid}"}}})
        salvar_json(os.path.join(ASSETS, "models", "item", bid + ".json"),
                    {"parent": "minecraft:builtin/entity", "gui_light": "side", "display": DISPLAY_BLOCO})

    # traducoes
    pt, en = {}, {}
    for (bid, _m, _t, npt, nen, _f) in BLOCOS_MAQUINA:
        pt[f"block.{MODID}.{bid}"] = npt
        en[f"block.{MODID}.{bid}"] = nen
    for k, (a, b) in list(TEXTOS.items()) + list(GUIA.items()):
        pt[k] = a
        en[k] = b
    gerar_cabos(tex_dir, pt, en)
    salvar_json(os.path.join(ASSETS, "lang", "pt_br.json"), pt)
    salvar_json(os.path.join(ASSETS, "lang", "en_us.json"), en)

    # dados: receitas, loot, tags
    rec_dir = os.path.join(DATA, MODID, "recipe")
    loot_dir = os.path.join(DATA, MODID, "loot_table", "blocks")
    for d in (rec_dir, loot_dir):
        if os.path.isdir(d):
            for f in os.listdir(d):
                os.remove(os.path.join(d, f))
    for nome, rec in list(receitas().items()) + list(receitas_cabos().items()):
        salvar_json(os.path.join(rec_dir, nome + ".json"), rec)
    cabos = [c[0] for c in CABOS]
    todos = [b[0] for b in BLOCOS_MAQUINA] + ["concreto_de_barragem"] + cabos
    for bid in todos:
        salvar_json(os.path.join(loot_dir, bid + ".json"), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{MODID}:{bid}"}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    machado = [f"{MODID}:{b[0]}" for b in BLOCOS_MAQUINA if b[5] == "axe"]
    picareta = ([f"{MODID}:{b[0]}" for b in BLOCOS_MAQUINA if b[5] == "pickaxe"]
                + [f"{MODID}:concreto_de_barragem"] + [f"{MODID}:{c}" for c in cabos])
    tags = os.path.join(DATA, "minecraft", "tags", "block", "mineable")
    salvar_json(os.path.join(tags, "axe.json"), {"replace": False, "values": machado})
    salvar_json(os.path.join(tags, "pickaxe.json"), {"replace": False, "values": picareta})
    salvar_json(os.path.join(DATA, MODID, "tags", "block", "concreto_de_barragem.json"),
                {"replace": False, "values": [f"{MODID}:concreto_de_barragem"]})

    print(f"OK: {len(MODELOS)} modelos GeckoLib, {len(BLOCOS_MAQUINA)} maquinas, {len(receitas())} receitas.")


if __name__ == "__main__":
    main()
