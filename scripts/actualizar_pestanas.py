"""Actualiza los productos de las pestanas de la home (Auditiva, Filtros...).

La copia estatica no puede pedirlos a topepp.com en vivo (el navegador lo bloquea:
CORS), asi que se guardan en data/tabs-home/<categoria>.json y los sirve
assets/js/tp-static-tabs.js. Este script repite la misma peticion que hace el
navegador en topepp.com y reescribe esos archivos.

Uso, desde la raiz del repo:  python scripts/actualizar_pestanas.py
Solo usa la biblioteca estandar de Python.
"""
import html
import json
import re
import urllib.parse
import urllib.request
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent
AJAX = "https://www.topepp.com/wp-admin/admin-ajax.php"
# CSS/JS del tema que vienen en la respuesta: se apuntan a la copia local si existe.
ASSET = re.compile(
    r'(?:https:)?(?:\\?/){2}www\.topepp\.com(?:\\?/)'
    r'((?:wp-content(?:\\?/)(?:themes|plugins)|wp-includes)(?:\\?/)[^"\'?#\s]+\.(?:css|js))'
    r'(?:\?[^"\'\s]*)?')


def param(prefix, value, pairs):
    """Codifica objetos anidados igual que jQuery.param (atts[clave][]=valor)."""
    if isinstance(value, dict):
        for k, v in value.items():
            param(f"{prefix}[{k}]", v, pairs)
    elif isinstance(value, list):
        for v in value:
            param(f"{prefix}[]", v, pairs)
    else:
        pairs.append((prefix, "" if value is None else str(value)))


def localizar(m):
    path = m.group(1).replace("\\/", "/")
    return path if (REPO / path).exists() else m.group(0)


def main():
    index = (REPO / "index.html").read_text(encoding="utf-8")
    tabs = re.findall(r'<li[^>]*data-atts="([^"]*)"[^>]*>(.*?)</li>', index, flags=re.S)
    out = REPO / "data" / "tabs-home"
    out.mkdir(parents=True, exist_ok=True)
    # La primera pestana ya viene dentro de index.html; se guardan las demas.
    for atts_raw, label in tabs[1:]:
        atts = json.loads(html.unescape(atts_raw))
        pairs = []
        param("atts", atts, pairs)
        pairs.append(("action", "woodmart_get_products_tab_shortcode"))
        req = urllib.request.Request(
            AJAX, data=urllib.parse.urlencode(pairs).encode(),
            headers={"User-Agent": "Mozilla/5.0", "X-Requested-With": "XMLHttpRequest"})
        data = json.loads(urllib.request.urlopen(req, timeout=30).read().decode("utf-8"))
        if not data.get("html"):
            raise SystemExit(f"Respuesta sin productos para {label!r}: no se escribe nada.")
        data["html"] = ASSET.sub(localizar, data["html"])
        key = atts["taxonomies"][0]
        (out / f"{key}.json").write_text(json.dumps(data, ensure_ascii=False), encoding="utf-8")
        titles = re.findall(r'wd-entities-title"><a[^>]*>([^<]+)', data["html"])
        name = re.sub(r"<[^>]+>", "", label).strip()
        print(f"{name} ({key}.json): {len(titles)} productos, p. ej. {html.unescape(titles[0]) if titles else '-'}")


if __name__ == "__main__":
    main()
