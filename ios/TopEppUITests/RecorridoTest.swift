import XCTest

/// Compra de demostración completa, como la haría un cliente: comprueba en iPhone precio, total y carrito guardado.
final class RecorridoTest: XCTestCase {
    private let app = XCUIApplication()

    override func setUp() {
        continueAfterFailure = false
    }

    func testBuscarElegirYPagar() {
        app.launch()
        capturar("1-inicio", cuandoAparezca: "Comprar productos")

        tocar("Producto, marca o código")
        ver("Volver")
        app.typeText("topepp 0131\n")
        capturar("2-busqueda", cuandoAparezca: "Guantes de jebe ETERNA")

        // DELICADO (dinero): el calibre 35 cuesta S/ 20.00 y el 25, S/ 15.00. Si cambia el catálogo, cambia esta prueba.
        tocar("Guantes de jebe ETERNA")
        ver("S/ 15.00 – S/ 20.00")
        bajarHasta("Calibre 35")
        tocar("Calibre 35")
        bajarHasta("Más")
        tocar("Más")
        capturar("3-ficha", cuandoAparezca: "Cantidad: 2")
        tocar("Añadir al carrito")
        tocar("Ver carrito")
        ver("S/ 40.00")

        // El carrito debe seguir ahí después de cerrar la app.
        app.terminate()
        app.launch()
        tocar("Carrito")
        ver("Calibre: Calibre 35")
        capturar("4-carrito-guardado", cuandoAparezca: "S/ 40.00")

        tocar("Ir a pagar")
        capturar("5-pago", cuandoAparezca: "Demostración: no se cobra nada")
        tocar("Simular pago aprobado")
        ver("por S/ 40.00. No se ha cobrado ni enviado nada.")
        capturar("6-pedido", cuandoAparezca: "Pedido de demostración")

        // Tras pagar, el carrito queda vacío también en el disco.
        app.terminate()
        app.launch()
        tocar("Carrito")
        ver("Tu carrito está vacío")
    }

    /// Compose junta a veces varios textos en un solo elemento: por eso basta con que lo contenga.
    private func elemento(_ texto: String) -> XCUIElement {
        app.descendants(matching: .any).matching(NSPredicate(format: "label CONTAINS %@", texto)).firstMatch
    }

    private func ver(_ texto: String) {
        if elemento(texto).waitForExistence(timeout: 20) { return }
        capturar("fallo")
        XCTFail("No aparece «\(texto)»\n\(app.debugDescription)")
    }

    /// Compose solo crea lo que cabe en pantalla: lo de más abajo no existe hasta deslizar.
    private func bajarHasta(_ texto: String) {
        for _ in 0..<5 where !(elemento(texto).exists && elemento(texto).isHittable) {
            app.swipeUp(velocity: .slow)
        }
    }

    private func tocar(_ texto: String) {
        // Primero el que se llama exactamente así: «Carrito» no es «Añadir al carrito».
        let exacto = app.descendants(matching: .any).matching(NSPredicate(format: "label == %@", texto)).firstMatch
        if exacto.waitForExistence(timeout: 5) { return exacto.tap() }
        ver(texto)
        elemento(texto).tap()
    }

    private func capturar(_ nombre: String, cuandoAparezca texto: String? = nil) {
        if let texto { ver(texto) }
        // Las fotos llegan de internet: un momento para que se vean.
        sleep(2)
        let captura = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        captura.name = nombre
        captura.lifetime = .keepAlways
        add(captura)
    }
}
