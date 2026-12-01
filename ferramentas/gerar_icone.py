"""Gera o icone do Tidal Estuary em pixel art (64x64) e as versoes ampliadas.

Saidas:
  src/main/resources/logo.png      (256x256, aparece na lista de mods do jogo)
  arte/icone_512.png               (CurseForge / Modrinth / GitHub)
  arte/icone_64.png                (original em pixel art)

Uso: python ferramentas/gerar_icone.py
"""
import math
import os
import random

from PIL import Image

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
N = 64


def mistura(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3)) + (255,)


def main():
    rng = random.Random(7)
    im = Image.new("RGBA", (N, N))
    px = im.load()
    mar_y = 40  # linha do horizonte

    # ceu noturno em degrade
    for y in range(N):
        for x in range(N):
            if y < mar_y:
                px[x, y] = mistura((14, 22, 52), (34, 92, 120), y / mar_y)
    # estrelas
    for _ in range(22):
        x, y = rng.randrange(N), rng.randrange(2, mar_y - 12)
        px[x, y] = (200, 220, 255, 255) if rng.random() < 0.7 else (255, 240, 190, 255)

    # lua cheia (mare viva) com brilho
    lx, ly, lr = 47, 13, 7
    for y in range(N):
        for x in range(N):
            d = math.hypot(x - lx, y - ly)
            if d <= lr:
                c = (246, 238, 206) if d < lr - 1 else (222, 210, 170)
                px[x, y] = c + (255,)
            elif d <= lr + 3 and y < mar_y:
                r, g, b, _ = px[x, y]
                px[x, y] = mistura((r, g, b), (120, 150, 170), 0.45 * (1 - (d - lr) / 3))
    for (x, y) in [(44, 11), (45, 11), (49, 15), (48, 16), (46, 16)]:
        px[x, y] = (206, 196, 160, 255)

    # mar com ondas
    for y in range(mar_y, N):
        for x in range(N):
            t = (y - mar_y) / (N - mar_y)
            base = mistura((28, 118, 150), (10, 44, 78), t)
            onda = math.sin(x * 0.55 + y * 1.7) + math.sin(x * 0.21 - y * 0.9)
            if onda > 1.45:
                base = mistura(base[:3], (150, 220, 230), 0.55)
            px[x, y] = base
    # reflexo da lua
    for y in range(mar_y + 1, N - 4, 2):
        w = 3 - (y - mar_y) // 8
        for x in range(lx - w, lx + w + 1):
            if 0 <= x < N and rng.random() < 0.8:
                px[x, y] = (214, 226, 210, 255)

    # roda d'agua (meio submersa)
    cx, cy, r_ext, r_int = 24, 38, 17, 14
    madeira, madeira_esc, madeira_cla = (139, 100, 58), (92, 64, 36), (176, 132, 82)
    cobre = (214, 132, 80)
    for y in range(N):
        for x in range(N):
            d = math.hypot(x - cx, y - cy)
            ang = math.atan2(y - cy, x - cx)
            submerso = y > mar_y
            cor = None
            if r_int <= d <= r_ext:
                cor = madeira_cla if d > r_ext - 1 else madeira
                if int((ang + math.pi) / (math.pi / 8)) % 2 == 0 and d < r_ext - 1:
                    cor = madeira_esc
            # 8 raios
            elif d < r_int:
                for k in range(8):
                    a = k * math.pi / 4
                    dist = abs(math.sin(ang - a)) * d
                    if dist < 1.1 and math.cos(ang - a) > 0:
                        cor = madeira
                if d < 3.2:
                    cor = cobre if d < 2 else (120, 80, 50)
            if cor:
                if submerso:
                    cor = mistura(cor, (30, 110, 140), 0.45)[:3]
                px[x, y] = cor + (255,)
    # pas para fora do aro
    for k in range(12):
        a = k * math.pi / 6 + 0.12
        for s in range(r_ext, r_ext + 4):
            for w in (-1, 0, 1):
                x = int(round(cx + math.cos(a) * s - math.sin(a) * w))
                y = int(round(cy + math.sin(a) * s + math.cos(a) * w))
                if 0 <= x < N and 0 <= y < N:
                    c = (112, 80, 46) if w else (150, 112, 66)
                    if y > mar_y:
                        c = mistura(c, (30, 110, 140), 0.45)[:3]
                    px[x, y] = c + (255,)
    # espuma onde a roda encontra a agua
    for x in range(cx - r_ext - 4, cx + r_ext + 5):
        if 0 <= x < N and rng.random() < 0.75:
            px[x, mar_y] = (226, 244, 246, 255)
            if rng.random() < 0.4:
                px[x, mar_y - 1] = (196, 232, 238, 255)

    # raio de energia (ciano) no canto inferior direito
    raio = [
        ".......#####",
        "......#####.",
        ".....#####..",
        "....#####...",
        "...#########",
        "..#########.",
        "......####..",
        ".....####...",
        "....####....",
        "....###.....",
        "...###......",
        "...##.......",
        "..##........",
        "..#.........",
    ]
    ox, oy = 48, 43
    for j, linha in enumerate(raio):
        for i, ch in enumerate(linha):
            if ch == "#":
                x, y = ox + i, oy + j
                esquerda = i == 0 or linha[i - 1] != "#"
                px[x, y] = (230, 255, 255, 255) if esquerda else (
                    (120, 244, 255, 255) if (i + j) % 3 else (60, 200, 230, 255))
    # contorno escuro do raio
    cores_raio = ((230, 255, 255), (120, 244, 255), (60, 200, 230))
    contorno = im.copy()
    cp = contorno.load()
    for y in range(1, N - 1):
        for x in range(1, N - 1):
            if px[x, y][:3] in cores_raio:
                continue
            if x >= 44 and y >= 40 and any(px[x + a, y + b][:3] in cores_raio
                                           for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1),
                                                        (1, 1), (-1, -1), (1, -1), (-1, 1))):
                cp[x, y] = (8, 30, 48, 255)
    im = contorno

    # moldura
    px = im.load()
    for i in range(N):
        for (x, y) in ((i, 0), (i, N - 1), (0, i), (N - 1, i)):
            px[x, y] = (6, 14, 30, 255)

    arte = os.path.join(RAIZ, "arte")
    os.makedirs(arte, exist_ok=True)
    im.save(os.path.join(arte, "icone_64.png"))
    im.resize((512, 512), Image.NEAREST).save(os.path.join(arte, "icone_512.png"))
    im.resize((256, 256), Image.NEAREST).save(os.path.join(RAIZ, "src", "main", "resources", "logo.png"))
    print("OK: arte/icone_512.png, src/main/resources/logo.png")


if __name__ == "__main__":
    main()
