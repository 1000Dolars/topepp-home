import Compartido
import SwiftUI

/// Solo arranca: todas las pantallas están en android/compartido y son las mismas que en Android.
@main
struct TopEppApp: App {
    var body: some Scene {
        WindowGroup {
            // Compose reparte los márgenes: así el fondo llega hasta los bordes y la muesca no tapa nada.
            Pantalla().ignoresSafeArea()
        }
    }
}

private struct Pantalla: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController { PantallaIosKt.PantallaIos() }
    func updateUIViewController(_ controlador: UIViewController, context: Context) {}
}
