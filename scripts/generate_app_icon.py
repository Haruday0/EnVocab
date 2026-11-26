"""
App Icon Generator for EnVocab
Generates adaptive icon drawables (foreground, monochrome, background) using fontTools
from the bundled Google Sans variable font.
"""

import os
import re
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.pens.boundsPen import BoundsPen

_TOKEN_RE = re.compile(r'[MLHVCQZmlhvcqz]|-?\d+(?:\.\d+)?(?:[eE][+-]?\d+)?')


def _format_number(val: float) -> str:
    s = f"{val:.2f}".rstrip('0').rstrip('.')
    return "0" if s in ("", "-0") else s


def _optimize_svg_path(raw_path: str, decimals: int = 2) -> str:
    tokens = _TOKEN_RE.findall(raw_path)
    out = []
    i = 0
    cx = cy = 0.0
    sx = sy = 0.0

    def next_num() -> float:
        nonlocal i
        v = round(float(tokens[i]), decimals)
        i += 1
        return 0.0 if v == 0.0 else v

    while i < len(tokens):
        cmd = tokens[i]
        i += 1
        if cmd == 'M':
            x, y = next_num(), next_num()
            cx, cy = x, y
            sx, sy = x, y
            out.append(f"M{_format_number(x)} {_format_number(y)}")
        elif cmd == 'L':
            x, y = next_num(), next_num()
            if (x, y) != (cx, cy):
                if x == cx:
                    out.append(f"V{_format_number(y)}")
                elif y == cy:
                    out.append(f"H{_format_number(x)}")
                else:
                    out.append(f"L{_format_number(x)} {_format_number(y)}")
                cx, cy = x, y
        elif cmd == 'H':
            x = next_num()
            if x != cx:
                out.append(f"H{_format_number(x)}")
                cx = x
        elif cmd == 'V':
            y = next_num()
            if y != cy:
                out.append(f"V{_format_number(y)}")
                cy = y
        elif cmd == 'Q':
            x1, y1, x2, y2 = next_num(), next_num(), next_num(), next_num()
            if (x1, y1) == (cx, cy) and (x2, y2) == (cx, cy):
                continue
            if (x1, y1) == (cx, cy) or (x1, y1) == (x2, y2):
                if (x2, y2) != (cx, cy):
                    if x2 == cx:
                        out.append(f"V{_format_number(y2)}")
                    elif y2 == cy:
                        out.append(f"H{_format_number(x2)}")
                    else:
                        out.append(f"L{_format_number(x2)} {_format_number(y2)}")
            else:
                out.append(f"Q{_format_number(x1)} {_format_number(y1)} {_format_number(x2)} {_format_number(y2)}")
            cx, cy = x2, y2
        elif cmd == 'C':
            x1, y1, x2, y2, x3, y3 = (
                next_num(), next_num(), next_num(), next_num(), next_num(), next_num()
            )
            if (x1, y1) == (cx, cy) and (x2, y2) == (cx, cy) and (x3, y3) == (cx, cy):
                continue
            out.append(
                f"C{_format_number(x1)} {_format_number(y1)} {_format_number(x2)} {_format_number(y2)} {_format_number(x3)} {_format_number(y3)}"
            )
            cx, cy = x3, y3
        elif cmd == 'Z':
            out.append("Z")
            cx, cy = sx, sy

    return "".join(out)


def generate_icons(
    font_path: str = 'app/src/main/res/font/google_sans.ttf',
    res_drawable_dir: str = 'app/src/main/res/drawable',
    lines: tuple = ("En", "Vocab"),
    weight: float = 700.0,
    text_color: str = "#1C1B1F",
    bg_color: str = "#FFFFFF",
    target_width_dp: float = 58.0,
    target_left_dp: float = 25.0,
    target_center_y_dp: float = 53.5,
    line_spacing: float = 1600.0,
    optical_e_offset: float = -60.0
):
    font = TTFont(font_path)
    inst_font = instantiateVariableFont(font, {'wght': weight, 'opsz': 72.0})
    glyph_set = inst_font.getGlyphSet()
    cmap = inst_font.getBestCmap()
    hmtx = inst_font['hmtx']

    line_data = []
    for line_idx, line in enumerate(lines):
        x_cursor = 0.0
        line_glyphs = []
        for char in line:
            glyph_name = cmap[ord(char)]
            adv_w, lsb = hmtx[glyph_name]
            bounds_pen = BoundsPen(glyph_set)
            glyph_set[glyph_name].draw(bounds_pen)
            bounds = bounds_pen.bounds
            line_glyphs.append({
                'char': char,
                'glyph_name': glyph_name,
                'x': x_cursor,
                'adv_w': adv_w,
                'bounds': bounds
            })
            x_cursor += adv_w
        line_data.append({
            'text': line,
            'glyphs': line_glyphs,
            'width': x_cursor
        })

    line_x_offsets = [optical_e_offset, 0.0]

    all_bounds_xMin = []
    all_bounds_yMin = []
    all_bounds_xMax = []
    all_bounds_yMax = []

    for line_idx, line_info in enumerate(line_data):
        y_baseline = line_spacing if line_idx == 0 else 0.0
        x_off = line_x_offsets[line_idx]
        for g in line_info['glyphs']:
            gb = g['bounds']
            all_bounds_xMin.append(x_off + g['x'] + gb[0])
            all_bounds_xMax.append(x_off + g['x'] + gb[2])
            all_bounds_yMin.append(y_baseline + gb[1])
            all_bounds_yMax.append(y_baseline + gb[3])

    min_x = min(all_bounds_xMin)
    max_x = max(all_bounds_xMax)
    min_y = min(all_bounds_yMin)
    max_y = max(all_bounds_yMax)

    text_w = max_x - min_x
    text_h = max_y - min_y

    scale = target_width_dp / text_w
    render_w = text_w * scale
    render_h = text_h * scale

    tx = target_left_dp - scale * min_x
    ty = target_center_y_dp + scale * (min_y + max_y) / 2.0

    svg_paths = []
    for line_idx, line_info in enumerate(line_data):
        y_baseline = line_spacing if line_idx == 0 else 0.0
        x_off = line_x_offsets[line_idx]
        for g in line_info['glyphs']:
            gx = x_off + g['x']
            gy = y_baseline
            matrix = (scale, 0, 0, -scale, scale * gx + tx, -scale * gy + ty)

            svg_pen = SVGPathPen(glyph_set)
            t_pen = TransformPen(svg_pen, matrix)
            glyph_set[g['glyph_name']].draw(t_pen)
            d = svg_pen.getCommands()
            if d:
                svg_paths.append(_optimize_svg_path(d))

    def build_paths_xml(fill_color: str) -> str:
        return "\n".join(
            f'    <path\n        android:fillColor="{fill_color}"\n        android:pathData="{d}" />'
            for d in svg_paths
        )

    # 1. Foreground VectorDrawable
    vd_foreground = f"""<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
{build_paths_xml(text_color)}
</vector>
"""

    # 2. Monochrome VectorDrawable (Android 13+ Themed Icons)
    vd_monochrome = f"""<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
{build_paths_xml("#000000")}
</vector>
"""

    # 3. Background VectorDrawable (White background)
    vd_background = f"""<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="{bg_color}"
        android:pathData="M0,0h108v108h-108z" />
</vector>
"""

    os.makedirs(res_drawable_dir, exist_ok=True)
    with open(os.path.join(res_drawable_dir, 'ic_launcher_foreground.xml'), 'w', encoding='utf-8') as f:
        f.write(vd_foreground)
    with open(os.path.join(res_drawable_dir, 'ic_launcher_monochrome.xml'), 'w', encoding='utf-8') as f:
        f.write(vd_monochrome)
    with open(os.path.join(res_drawable_dir, 'ic_launcher_background.xml'), 'w', encoding='utf-8') as f:
        f.write(vd_background)

    print(f"Generated VectorDrawables in {res_drawable_dir} (text: {lines}, size: {render_w:.1f}x{render_h:.1f}dp)")

if __name__ == '__main__':
    generate_icons()
