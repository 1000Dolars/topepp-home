import Compartido
import SwiftUI

/// Solo arranca: todas las pantallas están en android/compartido y son las mismas que en Android.
@main
struct TopEppApp: App {
    @Environment(\.scenePhase) private var fase

    var body: some Scene {
        WindowGroup {
            // Compose reparte los márgenes: así el fondo llega hasta los bordes y la muesca no tapa nada.
            Pantalla().ignoresSafeArea()
                // DELICADO (datos personales): al salir, iOS guarda una foto de la pantalla en el disco.
                // Se tapa para que no salgan el nombre ni el RUC de la cotización.
                .overlay { if fase != .active { Color.white.ignoresSafeArea() } }
        }
    }
}

private struct Pantalla: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController { PantallaIosKt.PantallaIos() }
    func updateUIViewController(_ controlador: UIViewController, context: Context) {}
}
