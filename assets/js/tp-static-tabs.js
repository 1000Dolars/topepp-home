/* Copia estatica: las pestanas de productos de la home (Respiratoria / Auditiva / Filtros)
   piden su contenido a admin-ajax.php de topepp.com. Desde otro dominio el navegador
   bloquea esa respuesta (CORS): la pestana se marcaba activa pero seguia mostrando
   los productos de la anterior.
   Aqui se redirige esa peticion a la respuesta guardada en data/tabs-home/<categoria>.json
   (mismo JSON que devuelve el servidor). Las demas peticiones AJAX no se tocan. */
jQuery.ajaxPrefilter(function (options) {
	var data = String(options.data || '');
	if (data.indexOf('action=woodmart_get_products_tab_shortcode') === -1) {
		return;
	}
	var match = data.match(/atts%5Btaxonomies%5D%5B%5D=(\d+)/);
	if (!match) {
		return;
	}
	options.url = 'data/tabs-home/' + match[1] + '.json';
	options.type = 'GET';
	options.data = null;
});
