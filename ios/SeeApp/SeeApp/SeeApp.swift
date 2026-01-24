import SwiftUI

@main
struct SeeApp: App {
    @State private var toastManager = ToastManager()
    @State private var authManager = GlobalAuthManager()
    
    var body: some Scene {
        WindowGroup {
            ZStack(alignment: .bottom) {
                Group {
                    if authManager.isAuthenticated {
                        ContentView()
                            .transition(.opacity)
                    } else {
                        LoginView()
                            .transition(.opacity)
                    }
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                
                ToastContainer()
            }
            .environment(toastManager)
            .environment(authManager)
            .animation(.default, value: authManager.isAuthenticated)
        }
    }
}
