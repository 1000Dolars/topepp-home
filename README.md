# TopEpp - home (copia estática)

Copia de demostración del home de topepp.com con la UI rediseñada.
Es estática: carrito, formularios y buscador no funcionan; las imágenes y los
enlaces apuntan al sitio real. No indexable (`noindex`).

## Páginas

- `index.html`: home.
- `productos.html`: listado (Guantes, Seguridad Industrial › Para soldar).
- `producto.html`: ficha (Guantes – STEELPRO).

La barra superior (Home page / Product list / Product) enlaza las tres páginas.
El rediseño vive en `wp-content/themes/woodmart-child/style.css` (secciones 0–17).

## Pestañas de productos de la home

Auditiva y Filtros se cargan por AJAX desde topepp.com, pero el navegador lo
bloquea desde otro dominio (CORS). Por eso sus productos están guardados en
`data/tabs-home/*.json`, y `assets/js/tp-static-tabs.js` los sirve en local.

Para actualizarlos cuando cambien los productos del sitio real:

```sh
python scripts/actualizar_pestanas.py
```
