import SwiftUI

struct BaseCard<Content: View>: View {
    var noPadding: Bool = false
    var hoverEffect: Bool = false
    @ViewBuilder let content: Content
    
    var body: some View {
        content
            .padding(noPadding ? 0 : 24)
            .background(.thinMaterial) // Glassmorphism
            .cornerRadius(16)
            .shadow(color: Color.black.opacity(0.05), radius: 10, x: 0, y: 4)
             // Hover effect in SwiftUI is mostly for macOS/iPadOS pointer, 
             // but we can simulate scale on press or just leave it for visual style.
             // For simple card, we omit active hover state transformation for now.
    }
}
