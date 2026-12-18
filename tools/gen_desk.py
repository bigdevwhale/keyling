"""
Draws new desk things with the Codex CLI image tool, one per picture, and keys out the magenta background so
tools/desk.py can shrink them like the rest of art/desk.

    python tools/gen_desk.py               # everything missing
    python tools/gen_desk.py lamp_tiffany  # only these (existing files are kept; delete one to redraw it)

Codex saves images into ~/.codex/generated_images/<session>/; the newest of the session named in the run's
output is keyed and written to art/desk/<id>.png.
"""
import re
import shutil
import subprocess
import sys
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "art" / "desk"
GEN = Path.home() / ".codex" / "generated_images"

HEAD = "Use your image generation tool to create ONE image. Do nothing else (no file copying, no code).\n\n"
STYLE = (
    "Style: detailed modern pixel art like a cosy 16-bit game, crisp dark brown outline, soft warm light from the upper left, "
    "rich but natural colours with gentle shading and small highlights, seen from the front and slightly above (three-quarter view), "
    "like a single prop sprite from a cozy writer's-desk game. ONE object only, centered, whole, large in the frame with a clear margin. "
    "Background: flat solid pure magenta (#FF00FF) everywhere around the object, no shadow on the background, no floor, no other objects, "
    "no text, no letters, no logos. No face, no eyes, no mouth on the object unless said."
)

THINGS = {
    "lamp_anglepoise": "Object: a classic articulated desk lamp (anglepoise), matte dark teal metal arms with springs, a round heavy base, the cone shade tilted down to the right, a warm bulb glowing inside.",
    "lamp_mushroom": "Object: a small vintage mushroom table lamp: a round frosted amber glass dome shade on a short brass stem and round brass foot, glowing warm from inside.",
    "mug_coffee": "Object: a white porcelain coffee cup on a matching saucer, full of coffee with a little heart of latte art on the foam, a small teaspoon lying on the saucer.",
    "mascot_duck": "Object: a classic yellow rubber duck bath toy with an orange beak, sitting, facing left in three-quarter view; it has the two simple painted dot eyes every rubber duck has, no smile.",
    "thing_pen": "Object: a fountain pen lying diagonally, its cap posted, glossy deep burgundy body with gold clip and gold nib, lying flat on the surface.",
    "thing_notebook": "Object: a small closed notebook lying flat, dark green soft leather-like cover with rounded corners, a black elastic band across it and a red ribbon bookmark peeking out of the bottom.",
    "thing_pencils": "Object: a round ceramic pencil cup (dusty blue glaze) holding several pencils, two pens, a ruler and a small paintbrush sticking up.",
    "thing_inkwell": "Object: a squat cut-glass inkwell with dark blue ink and a brass hinged lid opened back, with a white feather quill standing in it.",
}


def image_of(output):
    m = re.search(r"session id:\s*([0-9a-f-]+)", output)
    if not m:
        return None
    pngs = sorted((GEN / m.group(1)).glob("*.png"), key=lambda p: p.stat().st_mtime)
    return pngs[-1] if pngs else None


def key(src, dst):
    """Magenta (and the pink fringe next to it) becomes clear; tools/desk.py trims and shrinks the rest."""
    im = np.array(Image.open(src).convert("RGBA")).astype(np.int32)
    r, g, b = im[..., 0], im[..., 1], im[..., 2]
    mag = (r > 150) & (b > 150) & (g < 110) & (abs(r - b) < 90)
    fringe = (r > 120) & (b > 120) & (g < (np.minimum(r, b) * 0.6)) & ~mag
    im[..., 3] = np.where(mag, 0, np.where(fringe, 90, 255))
    Image.fromarray(im.astype(np.uint8)).save(dst)


def run(name):
    dst = OUT / f"{name}.png"
    if dst.exists():
        print("skip", name)
        return
    r = subprocess.run([shutil.which("codex.cmd") or "codex", "exec", "--skip-git-repo-check", "--sandbox", "read-only", "-"],
                       input=HEAD + THINGS[name] + "\n" + STYLE, text=True, encoding="utf-8", capture_output=True, cwd=str(ROOT))
    p = image_of(r.stdout + r.stderr)
    if p is None:
        print("FAILED", name, (r.stdout + r.stderr)[-400:])
        return
    shutil.copy(p, OUT / "out" / f"{name}_raw.png")
    key(p, dst)
    print("ok", name)


if __name__ == "__main__":
    (OUT / "out").mkdir(parents=True, exist_ok=True)
    names = sys.argv[1:] or list(THINGS)
    with ThreadPoolExecutor(4) as ex:
        list(ex.map(run, names))
