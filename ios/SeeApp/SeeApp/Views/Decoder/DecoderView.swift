import SwiftUI

struct DecoderView: View {
    @State private var viewModel = DecoderViewModel()
    @Environment(ToastManager.self) private var toastManager
    
    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 24) {
                    // Header
                    HStack {
                        VStack(alignment: .leading, spacing: 4) {
                            HStack {
                                Text("关系透镜")
                                    .font(.largeTitle)
                                    .fontWeight(.black)
                                Image(systemName: "sparkles")
                                    .foregroundColor(.purple)
                                    .font(.title)
                            }
                            Text("深度解读沟通信号，助力关系健康发展")
                                .font(.subheadline)
                                .foregroundColor(.secondary)
                        }
                        Spacer()
                    }
                    .padding(.horizontal)
                    
                    // Main layout: On iPad/Large screens this could be side-by-side, 
                    // but for iOS phone vertical stack is better.
                    VStack(spacing: 24) {
                        InputPanel(
                            viewModel: viewModel,
                            analyzeAction: { viewModel.analyze(toastManager: toastManager) },
                            startAudioAction: { viewModel.startAudioSimulation(toastManager: toastManager) },
                            startImageAction: { viewModel.startImageSimulation(toastManager: toastManager) }
                        )
                        
                        if let error = viewModel.error {
                            HStack {
                                Image(systemName: "exclamationmark.triangle.fill")
                                Text(error)
                            }
                            .foregroundColor(.red)
                            .padding()
                            .background(Color.red.opacity(0.1))
                            .cornerRadius(12)
                        }
                        
                        if let result = viewModel.currentResult {
                            ResultPanel(result: result)
                                .transition(.opacity.combined(with: .move(edge: .bottom)))
                        }
                        
                        HistoryPanel(
                            history: viewModel.history,
                            onSelect: { viewModel.loadFromHistory(item: $0) },
                            onClear: { viewModel.clearHistory() }
                        )
                    }
                    .padding(.horizontal)
                }
                .padding(.vertical)
            }
            .navigationBarHidden(true)
            .background(Color(.systemGroupedBackground))
            .animation(.spring(), value: viewModel.currentResult != nil)
        }
    }
}
