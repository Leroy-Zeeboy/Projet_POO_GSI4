"""Produit la version Word (.docx) de chaque document Markdown de documentation/.

Usage : python3 documentation/generer-word.py   (ou make documentation)
Prérequis : pandoc, python-docx (pip install python-docx).
Le Markdown fait foi : ne modifiez pas les .docx à la main, ils sont regénérés.
"""
import os, re, subprocess, sys
from docx import Document
from docx.shared import Pt, RGBColor, Cm
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

DOC = sys.argv[1] if len(sys.argv) > 1 else os.path.dirname(os.path.abspath(__file__))
REF = "/tmp/reference.docx"
VERT = RGBColor(0x14, 0x76, 0x4F)

# --- document de référence : Arial, titres verts, A4
subprocess.run(["pandoc", "-o", REF, "--print-default-data-file", "reference.docx"], check=True)
ref = Document(REF)
for st in ref.styles:
    try:
        f = st.font
    except AttributeError:
        continue
    if st.name in ("Source Code", "Verbatim Char"):
        f.name, f.size = "Consolas", Pt(8)
        continue
    f.name = "Arial"
    rpr = st.element.get_or_add_rPr()
    fonts = rpr.find(qn("w:rFonts"))
    if fonts is None:
        fonts = OxmlElement("w:rFonts")
    for a in ("w:ascii", "w:hAnsi", "w:cs", "w:eastAsia"):
        fonts.set(qn(a), "Arial")
    if fonts.getparent() is None:
        rpr.append(fonts)
par_nom = {st.name: st for st in ref.styles}
for name, size in (("Title", 22), ("Heading 1", 18), ("Heading 2", 15), ("Heading 3", 12.5)):
    s = par_nom[name]
    s.font.size, s.font.color.rgb, s.font.bold = Pt(size), VERT, True
for name in ("Normal", "Body Text", "First Paragraph", "Compact"):
    par_nom[name].font.size = Pt(10.5)
sec = ref.sections[0]
sec.page_width, sec.page_height = Cm(21), Cm(29.7)
sec.left_margin = sec.right_margin = Cm(2)
sec.top_margin = sec.bottom_margin = Cm(2)
ref.save(REF)

def largeurs(table, total_cm=17.0):
    """Colonnes proportionnelles à leur contenu (bornées), largeur totale de la page utile."""
    ncol = len(table.columns)
    CAR = 0.2  # largeur moyenne d'un caractère à 9 pt, en cm
    capacite = total_cm / CAR
    mini, souhait = [], []
    for j in range(ncol):
        textes = [r.cells[j].text for r in table.rows]
        mot = max((len(m) for t in textes for m in t.split()), default=2)
        mini.append(mot + 2)
        souhait.append(max(mot + 2, min(max(len(t) for t in textes), 70)))
    if sum(souhait) <= capacite:
        poids = souhait
    else:
        reste = max(capacite - sum(mini), 0)
        extra = [w - m for w, m in zip(souhait, mini)]
        poids = [m + reste * e / max(sum(extra), 1) for m, e in zip(mini, extra)]
    somme = sum(poids)
    dxa = [int(total_cm / 2.54 * 1440 * w / somme) for w in poids]
    tbl = table._tbl
    tblPr = tbl.tblPr
    for tag in ("w:tblW", "w:tblLayout"):
        old = tblPr.find(qn(tag))
        if old is not None:
            tblPr.remove(old)
    tw = OxmlElement("w:tblW"); tw.set(qn("w:w"), str(sum(dxa))); tw.set(qn("w:type"), "dxa"); tblPr.append(tw)
    lay = OxmlElement("w:tblLayout"); lay.set(qn("w:type"), "fixed"); tblPr.append(lay)
    grid = tbl.tblGrid
    for gc, w in zip(grid.findall(qn("w:gridCol")), dxa):
        gc.set(qn("w:w"), str(w))
    for row in table.rows:
        for cell, w in zip(row.cells, dxa):
            tcPr = cell._tc.get_or_add_tcPr()
            old = tcPr.find(qn("w:tcW"))
            if old is not None:
                tcPr.remove(old)
            tcw = OxmlElement("w:tcW"); tcw.set(qn("w:w"), str(w)); tcw.set(qn("w:type"), "dxa")
            tcPr.insert(0, tcw)
            for para in cell.paragraphs:
                for run in para.runs:
                    run.font.size = Pt(9)


def bordures(table):
    tbl = table._tbl
    tblPr = tbl.tblPr
    b = OxmlElement("w:tblBorders")
    for edge in ("top", "left", "bottom", "right", "insideH", "insideV"):
        e = OxmlElement(f"w:{edge}")
        e.set(qn("w:val"), "single"); e.set(qn("w:sz"), "4"); e.set(qn("w:color"), "B7CFC2")
        b.append(e)
    tblPr.append(b)
    for cell in table.rows[0].cells:
        tcPr = cell._tc.get_or_add_tcPr()
        shd = OxmlElement("w:shd")
        shd.set(qn("w:val"), "clear"); shd.set(qn("w:color"), "auto"); shd.set(qn("w:fill"), "EAF5EE")
        tcPr.append(shd)
        for p in cell.paragraphs:
            for r in p.runs:
                r.bold = True

DOCS = ["cahier-des-charges", "interfaces", "architecture", "evenements", "repartition-taches", "charte-equipe", "rapport-projet"]
for nom in DOCS:
    src = os.path.join(DOC, f"{nom}.md")
    texte = open(src, encoding="utf-8").read()
    if nom == "architecture":
        # le schéma ASCII devient l'image du schéma d'architecture
        texte = re.sub(r"```\n {17}┌.*?```", "![Architecture logique de LogeCampus](images/architecture-logique.png){width=16cm}", texte, count=1, flags=re.S)
    # liens internes .md -> .docx
    texte = re.sub(r"\]\(([a-z-]+)\.md\)", r"](\1.docx)", texte)
    tmp = f"/tmp/{nom}.md"
    open(tmp, "w", encoding="utf-8").write(texte)
    out = os.path.join(DOC, f"{nom}.docx")
    subprocess.run(["pandoc", tmp, "-f", "markdown-auto_identifiers+gfm_auto_identifiers", "-o", out, f"--reference-doc={REF}",
                    f"--resource-path={DOC}"], check=True)
    d = Document(out)
    for t in d.tables:
        largeurs(t)
        bordures(t)
    d.save(out)
    subprocess.run(["zip", "-dq", out, "*/"], capture_output=True)
    print("ok", out)
