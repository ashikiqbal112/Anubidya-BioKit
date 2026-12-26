#!/usr/bin/env python3
"""Turn src/biokit.html into one offline page: docs/index.html (used by both apps)."""
import base64, pathlib, re
root = pathlib.Path(__file__).parent
html = (root / "src/biokit.html").read_text(encoding="utf-8")
faces = ""
for family, slug, weights in [("IBM Plex Sans", "ibm-plex-sans", (400, 500, 600)),
                              ("IBM Plex Mono", "ibm-plex-mono", (400, 600)),
                              ("Bricolage Grotesque", "bricolage-grotesque", (600, 800))]:
    for w in weights:
        data = base64.b64encode((root / f"fonts/{slug}-latin-{w}-normal.woff2").read_bytes()).decode()
        faces += f'@font-face{{font-family:"{family}";font-weight:{w};src:url(data:font/woff2;base64,{data}) format("woff2")}}\n'
bridge = """<script>
if(window.AndroidBridge){
  Object.defineProperty(navigator,'clipboard',{configurable:true,value:{writeText:t=>{AndroidBridge.copy(t);return Promise.resolve()}}});
  setInterval(()=>AndroidBridge.keepAwake(!!document.querySelector('#tray .timer:not(.ring)')),1000);
}
</script>"""
html, n = re.subn(r'<link rel="stylesheet" href="https://fonts\.googleapis\.com[^>]*>', lambda m: f"<style>\n{faces}</style>\n{bridge}", html)
assert n == 1
html = re.sub(r'<meta name="claude:search"[^>]*>\n', "", html)
(root / "docs/index.html").write_text(html, encoding="utf-8")
print("docs/index.html", len(html) // 1024, "KB")
