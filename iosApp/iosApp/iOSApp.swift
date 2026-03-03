import SwiftUI
import Shared

@main
struct iOSApp: App {
    init() {
        DependencyInjection.shared.start()
    }
    
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
