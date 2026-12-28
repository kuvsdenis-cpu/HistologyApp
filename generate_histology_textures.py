#!/usr/bin/env python3
"""
Генератор гистологических PBR-текстур для The Last Forest (:runner).
Сканирует runner/src/main/assets/textures/, для каждого файла определяет
базовое имя и суффикс (_diff/_nor/_rough) и генерирует замену
с тем же именем в textures_histology/.

Запуск:  py generate_histology_textures.py
"""

import re
import sys
from pathlib import Path

try:
    import numpy as np
    from PIL import Image
except ImportError:
    sys.exit("Установи зависимости:  pip install numpy pillow")

SRC = Path("runner/src/main/assets/textures")
DST = Path("runner/src/main/assets/textures_histology")
SIZE = 1024


def periodic_noise(size, freq, seed=0):
    rng = np.random.default_rng(seed)
    grid = rng.random((freq, freq)).astype(np.float32)
    ys = np.linspace(0, freq, size, endpoint=False)
    xs = np.linspace(0, freq, size, endpoint=False)
    y0 = np.floor(ys).astype(int) % freq
    x0 = np.floor(xs).astype(int) % freq
    y1 = (y0 + 1) % freq
    x1 = (x0 + 1) % freq
    fy = (ys - np.floor(ys)).astype(np.float32)[:, None]
    fx = (xs - np.floor(xs)).astype(np.float32)[None, :]
    fy = fy * fy * (3 - 2 * fy)
    fx = fx * fx * (3 - 2 * fx)
    g00 = grid[np.ix_(y0, x0)]
    g01 = grid[np.ix_(y0, x1)]
    g10 = grid[np.ix_(y1, x0)]
    g11 = grid[np.ix_(y1, x1)]
    return (g00 * (1 - fx) + g01 * fx) * (1 - fy) + (g10 * (1 - fx) + g11 * fx) * fy


def fbm(size, base_freq=4, octaves=5, seed=0):
    out = np.zeros((size, size), dtype=np.float32)
    amp, freq, total = 1.0, base_freq, 0.0
    for o in range(octaves):
        out += amp * periodic_noise(size, freq, seed + o * 17)
        total += amp
        amp *= 0.5
        freq *= 2
    return out / total


def pattern_epithelium(size, seed=1):
    rng = np.random.default_rng(seed)
    n = 14
    pts = rng.random((n * n, 2)) * size
    ys, xs = np.mgrid[0:size, 0:size].astype(np.float32)
    d1 = np.full((size, size), 1e9, dtype=np.float32)
    d2 = np.full((size, size), 1e9, dtype=np.float32)
    for px, py in pts:
        dx = np.minimum(np.abs(xs - px), size - np.abs(xs - px))
        dy = np.minimum(np.abs(ys - py), size - np.abs(ys - py))
        d = np.sqrt(dx * dx + dy * dy)
        m = d < d1
        d2 = np.where(m, d1, np.minimum(d2, d))
        d1 = np.where(m, d, d1)
    cell = np.clip((d2 - d1) / (d2 + 1e-3), 0, 1)
    nuclei = np.exp(-(d1 / (size * 0.012)) ** 2)
    return cell, nuclei


def pattern_fibers(size, seed=2):
    ys, xs = np.mgrid[0:size, 0:size].astype(np.float32)
    warp = fbm(size, 3, 4, seed) * 60.0
    b1 = np.sin((xs + warp) / size * 2 * np.pi * 9)
    b2 = np.sin((ys * 0.3 + warp) / size * 2 * np.pi * 7 + 1.3)
    fib = b1 * 0.6 + b2 * 0.4
    return (fib - fib.min()) / (fib.max() - fib.min() + 1e-6)


def pattern_cells_clusters(size, seed=3):
    rng = np.random.default_rng(seed)
    n = 40
    pts = rng.random((n * n, 2)) * size
    ys, xs = np.mgrid[0:size, 0:size].astype(np.float32)
    field = np.zeros((size, size), dtype=np.float32)
    for px, py in pts[: n * n // 3]:
        dx = np.minimum(np.abs(xs - px), size - np.abs(xs - px))
        dy = np.minimum(np.abs(ys - py), size - np.abs(ys - py))
        r = 18 + rng.random() * 12
        field += np.exp(-((dx * dx + dy * dy) / (r * r)))
    return np.clip(field, 0, 1)


def pattern_stroma(size, seed=4):
    n = fbm(size, 6, 5, seed)
    cells = pattern_cells_clusters(size, seed + 10) * 0.3
    return np.clip(n * 0.8 + cells, 0, 1)


def pattern_membrane(size, seed=5):
    n = fbm(size, 3, 4, seed)
    fine = fbm(size, 24, 3, seed + 1) * 0.15
    return np.clip(n * 0.85 + fine, 0, 1)


def he_palette(kind, field, nuclei=None):
    if kind == "epithelium":
        cyto = np.array([0.96, 0.72, 0.80])
        nuc = np.array([0.35, 0.18, 0.55])
    elif kind == "fibers":
        cyto = np.array([0.88, 0.55, 0.62])
        nuc = np.array([0.55, 0.30, 0.65])
    elif kind == "cells":
        cyto = np.array([0.94, 0.80, 0.85])
        nuc = np.array([0.30, 0.15, 0.50])
    elif kind == "stroma":
        cyto = np.array([0.90, 0.70, 0.76])
        nuc = np.array([0.50, 0.25, 0.60])
    else:
        cyto = np.array([0.93, 0.82, 0.88])
        nuc = np.array([0.45, 0.22, 0.58])

    rgb = np.zeros((*field.shape, 3), dtype=np.float32)
    rgb[:] = cyto
    if nuclei is not None:
        w = nuclei[..., None]
        rgb = rgb * (1 - w) + nuc * w
    var = (field[..., None] - 0.5) * 0.18
    rgb = np.clip(rgb + var, 0, 1)
    return (rgb * 255).astype(np.uint8)


def height_to_normal(h, strength=6.0):
    dx = (np.roll(h, -1, axis=1) - np.roll(h, 1, axis=1)) * strength
    dy = (np.roll(h, -1, axis=0) - np.roll(h, 1, axis=0)) * strength
    nx, ny, nz = -dx, -dy, np.ones_like(h)
    ln = np.sqrt(nx * nx + ny * ny + nz * nz)
    nx /= ln; ny /= ln; nz /= ln
    rgb = np.stack([nx * 0.5 + 0.5, ny * 0.5 + 0.5, nz * 0.5 + 0.5], axis=-1)
    return (np.clip(rgb, 0, 1) * 255).astype(np.uint8)


def roughness_from_height(h):
    r = 0.35 + (1 - h) * 0.5
    return (np.clip(r, 0, 1) * 255).astype(np.uint8)


def make_style(kind, seed):
    size = SIZE
    if kind == "epithelium":
        cell, nuclei = pattern_epithelium(size, seed)
        height = cell * 0.7 + nuclei * 0.3
        diff = he_palette("epithelium", cell, nuclei)
    elif kind == "fibers":
        f = pattern_fibers(size, seed)
        height = f
        diff = he_palette("fibers", f)
    elif kind == "cells":
        c = pattern_cells_clusters(size, seed)
        height = c
        diff = he_palette("cells", c)
    elif kind == "stroma":
        s = pattern_stroma(size, seed)
        height = s
        diff = he_palette("stroma", s)
    else:
        m = pattern_membrane(size, seed)
        height = m
        diff = he_palette("membrane", m)
    return diff, height_to_normal(height, 5.0), roughness_from_height(height)


def classify(base):
    b = base.lower()
    if "bark" in b: return "fibers"
    if "floor" in b: return "epithelium"
    if "leaves" in b or "foliage" in b or "fern" in b: return "cells"
    if "mud" in b or "shoulder" in b: return "stroma"
    if "road" in b or "asphalt" in b: return "membrane"
    if "rock" in b or "stone" in b: return "nucleus"
    return "stroma"


def split_name(name):
    stem = Path(name).stem
    ext = Path(name).suffix
    m = re.match(r"^(.*?)_(diff|nor|rough|normal)$", stem, re.IGNORECASE)
    if m:
        return m.group(1), m.group(2).lower(), ext
    return stem, None, ext


def main():
    if not SRC.exists():
        sys.exit(f"❌ {SRC} не найден")

    DST.mkdir(parents=True, exist_ok=True)
    files = [f for f in SRC.iterdir() if f.is_file()
             and f.suffix.lower() in (".png", ".jpg", ".jpeg", ".webp")]
    if not files:
        sys.exit(f"❌ В {SRC} нет изображений")

    print(f"Найдено {len(files)} текстур. Генерирую...\n")
    cache = {}
    seed = 100
    for f in sorted(files):
        base, suffix, ext = split_name(f.name)
        kind = classify(base)
        seed += 1
        if base not in cache:
            cache[base] = make_style(kind, seed)
        diff, normal, rough = cache[base]

        if suffix in ("nor", "normal"):
            img = Image.fromarray(normal)
        elif suffix == "rough":
            img = Image.fromarray(np.stack([rough] * 3, axis=-1))
        else:
            img = Image.fromarray(diff)

        out = DST / f.name
        if ext.lower() in (".jpg", ".jpeg"):
            img.save(out, quality=92)
        else:
            img.save(out)
        print(f"  ✓ {f.name}  [{kind}]")

    print(f"\n✅ Сгенерировано: {len(files)} файлов → {DST}")


if __name__ == "__main__":
    main()