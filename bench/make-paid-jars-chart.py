import re, html, sys
src, out = sys.argv[1], sys.argv[2]
t = open(src, encoding="utf-8").read()
i = t.index("| Feature | **Hexa** |"); j = t.index("\n\n", i)
lines = [l for l in t[i:j].split("\n")]
heads = [c.strip().strip("*") for c in lines[0].strip().strip("|").split("|")][1:]
rows = {}
for l in lines[2:]:
    c = [x.strip() for x in l.strip().strip("|").split("|")]
    rows[c[0]] = c[1:]
full = {"Universe":"UniverseSpigot","Puffer+":"Pufferfish+","Efficiency":"EfficiencySpigot","Nusa":"NusaSpigot","Tequila":"TequilaSpigot"}
names = [full.get(h,h) for h in heads]
price = {"Hexa":"FREE","UniverseSpigot":"$70 / version","Pufferfish+":"Host plans only","FlameMC":"$35.99","EfficiencySpigot":"$48.50","NusaSpigot":"$21.99","Cosmos":"$47.97","TequilaSpigot":"$300"}
NOTES = {("TNT / explosions", 0): ("half-way", "optimized")}
groups = [
 ("PERFORMANCE", ["Async pathfinding","Async entity tracker","Multithreading","Entity culling","Packet batching","Spread heavy work"]),
 ("GAMEPLAY", ["Combat","TNT / explosions","Redstone","Falling blocks","Hoppers & block entities","Anti-xray"]),
 ("TRUST", ["Toggle every change","Self-updating","Open source","Published benchmarks"]),
]
BG="#0b0f14"; CARD="#11161d"; LINE="#1c232c"; TXT="#e6edf3"; MUTED="#8a9199"; LIME="#9BE22D"; AMBER="#F5B83D"; BLUE="#7AA2F7"; ROSE="#F7768E"; DIM="#3a414b"
F='font-family="Segoe UI, Inter, Helvetica, Arial, sans-serif"'
LW, CW, RH, GH, TOP = 250, 112, 38, 34, 150
W = LW + CW*len(names) + 40
nrows = sum(len(g[1]) for g in groups)
H = TOP + nrows*RH + len(groups)*GH + 110
o = []
o.append(f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}">')
o.append(f'<defs><linearGradient id="hx" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="{LIME}" stop-opacity="0.16"/><stop offset="1" stop-color="{LIME}" stop-opacity="0.04"/></linearGradient>'
         f'<filter id="glow" x="-30%" y="-30%" width="160%" height="160%"><feGaussianBlur stdDeviation="6" result="b"/><feMerge><feMergeNode in="b"/><feMergeNode in="SourceGraphic"/></feMerge></filter></defs>')
o.append(f'<rect width="{W}" height="{H}" rx="18" fill="{BG}"/>')
o.append(f'<text x="28" y="44" {F} font-size="22" font-weight="700" fill="{TXT}">Hexa vs. the paid jars</text>')
o.append(f'<text x="28" y="68" {F} font-size="13" fill="{MUTED}">What each jar states on its own site, listing or config · December 2026</text>')
# Hexa highlight column
hx = 20 + LW
o.append('__HIGHLIGHT__')
# column heads
for k,n in enumerate(names):
    cx = 20 + LW + k*CW + CW/2
    hl = n=="Hexa"
    disp = n if len(n)<=13 else n.replace("Spigot","")
    o.append(f'<text x="{cx}" y="{TOP-34}" text-anchor="middle" {F} font-size="{15 if hl else 12.5}" font-weight="{800 if hl else 600}" fill="{LIME if hl else TXT}">{html.escape(disp)}</text>')
    p = price[n]
    o.append(f'<text x="{cx}" y="{TOP-15}" text-anchor="middle" {F} font-size="11" font-weight="{700 if hl else 400}" fill="{LIME if hl else MUTED}">{html.escape(p)}</text>')
def icon(cx, cy, s):
    if s=="✅":
        return (f'<circle cx="{cx}" cy="{cy}" r="10" fill="{LIME}"/>'
                f'<path d="M{cx-4.5} {cy+0.5} l3 3 l6 -6.5" fill="none" stroke="{BG}" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/>')
    if s=="🟡":
        return (f'<circle cx="{cx}" cy="{cy}" r="9" fill="none" stroke="{AMBER}" stroke-width="2"/>'
                f'<path d="M{cx} {cy-9} A9 9 0 0 1 {cx} {cy+9} Z" fill="{AMBER}"/>')
    if s=="≈":
        return (f'<circle cx="{cx}" cy="{cy}" r="9" fill="none" stroke="{BLUE}" stroke-width="2" stroke-dasharray="3 2.5"/>'
                f'<text x="{cx}" y="{cy+4.5}" text-anchor="middle" {F} font-size="13" font-weight="700" fill="{BLUE}">≈</text>')
    if s=="❌":
        return (f'<circle cx="{cx}" cy="{cy}" r="10" fill="{ROSE}" fill-opacity="0.18"/>'
                f'<path d="M{cx-4} {cy-4} l8 8 M{cx+4} {cy-4} l-8 8" stroke="{ROSE}" stroke-width="2.2" stroke-linecap="round"/>')
    if s=="➖":
        return f'<path d="M{cx-6} {cy} h12" stroke="{MUTED}" stroke-width="2.4" stroke-linecap="round"/>'
    return f'<text x="{cx}" y="{cy+4.5}" text-anchor="middle" {F} font-size="13" fill="{DIM}">?</text>'
y = TOP
for gname, feats in groups:
    o.append(f'<text x="28" y="{y+23}" {F} font-size="11" font-weight="700" letter-spacing="1.6" fill="{LIME}" fill-opacity="0.85">{gname}</text>')
    o.append(f'<line x1="28" y1="{y+GH-4}" x2="{W-20}" y2="{y+GH-4}" stroke="{LINE}"/>')
    y += GH
    for f in feats:
        o.append(f'<text x="28" y="{y+RH/2+4.5}" {F} font-size="13.5" fill="{TXT}">{html.escape(f)}</text>')
        for k,s in enumerate(rows[f]):
            cx = 20 + LW + k*CW + CW/2
            note = NOTES.get((f, k))
            if note:
                o.append(icon(cx - 34, y+RH/2, s))
                o.append(f'<text x="{cx-20}" y="{y+RH/2-1}" {F} font-size="9.5" font-weight="600" fill="{AMBER}">{note[0]}</text>')
                o.append(f'<text x="{cx-20}" y="{y+RH/2+10}" {F} font-size="9.5" font-weight="600" fill="{AMBER}">{note[1]}</text>')
            else:
                o.append(icon(cx, y+RH/2, s))
        o.append(f'<line x1="28" y1="{y+RH}" x2="{W-20}" y2="{y+RH}" stroke="{LINE}" stroke-opacity="0.6"/>')
        y += RH
o[o.index('__HIGHLIGHT__')] = f'<rect x="{hx+4}" y="{TOP-62}" width="{CW-8}" height="{y-TOP+62+8}" rx="12" fill="url(#hx)" stroke="{LIME}" stroke-opacity="0.55" stroke-width="1.5"/>'
# legend
ly = y + 46
items = [("✅","They state it"),("🟡","Half-way optimized, inherited, opt-in or untested claim"),("≈","Assumed from sister jars"),("➖","Not there"),("❌","No"),("?","Not stated")]
x = 28
for s,label in items:
    o.append(icon(x+10, ly-4, s))
    o.append(f'<text x="{x+26}" y="{ly+0.5}" {F} font-size="12" fill="{MUTED}">{html.escape(label)}</text>')
    x += 26 + len(label)*6.0 + 28
o.append(f'<text x="{W-24}" y="{H-18}" text-anchor="end" {F} font-size="11" fill="{DIM}">Hexa by MineHX · details for every cell below the chart</text>')
o.append('</svg>')
open(out,"w",encoding="utf-8").write("\n".join(o))
print(W,H)
