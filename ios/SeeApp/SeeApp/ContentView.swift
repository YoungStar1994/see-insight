import SwiftUI

struct ContentView: View {
    @State private var selection = 1
    
    var body: some View {
        TabView(selection: $selection) {
            DashboardView()
                .tabItem {
                    Label("趋势", systemImage: "chart.bar.fill")
                }
                .tag(0)
            
            DecoderView()
                .tabItem {
                    Label("透镜", systemImage: "sparkles")
                }
                .tag(1)
            
            DojoSimulator()
                .tabItem {
                    Label("演练", systemImage: "shield.fill")
                }
                .tag(2)
            
            ProfileView()
                .tabItem {
                    Label("我的", systemImage: "person.circle.fill")
                }
                .tag(3)
        }
        .tint(.purple)
    }
}
