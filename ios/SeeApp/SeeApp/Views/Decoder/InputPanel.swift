import SwiftUI

struct InputPanel: View {
    @Bindable var viewModel: DecoderViewModel
    var analyzeAction: () -> Void
    var startAudioAction: () -> Void
    var startImageAction: () -> Void
    
    var body: some View {
        BaseCard {
            VStack(spacing: 20) {
                // Mode Switcher
                HStack {
                    ForEach(InputMode.allCases) { mode in
                        Button(action: { viewModel.activeInputMode = mode }) {
                            HStack(spacing: 4) {
                                Image(systemName: mode.icon)
                                Text(mode.label)
                            }
                            .font(.subheadline)
                            .padding(.vertical, 8)
                            .padding(.horizontal, 12)
                            .background(viewModel.activeInputMode == mode ? Color.white : Color.clear)
                            .foregroundColor(viewModel.activeInputMode == mode ? .purple : .secondary)
                            .cornerRadius(8)
                            .shadow(color: viewModel.activeInputMode == mode ? Color.purple.opacity(0.2) : .clear, radius: 5)
                        }
                    }
                }
                .padding(4)
                .background(Color.gray.opacity(0.1))
                .cornerRadius(12)
                
                // Text Area
                TextEditor(text: $viewModel.inputContent)
                    .frame(height: 150)
                    .padding()
                    .background(Color.gray.opacity(0.05))
                    .cornerRadius(16)
                    .overlay(
                        RoundedRectangle(cornerRadius: 16)
                            .stroke(Color.white.opacity(0.1), lineWidth: 1)
                    )
                    .overlay(
                        Group {
                            if viewModel.inputContent.isEmpty {
                                Text("输入对话内容，获取改善关系的沟通指引...")
                                    .foregroundColor(.gray)
                                    .padding(.top, 24)
                                    .padding(.leading, 20)
                            }
                        },
                        alignment: .topLeading
                    )
                
                // Actions
                HStack {
                    Label("支持多轮对话分析", systemImage: "sparkles")
                        .font(.caption)
                        .foregroundColor(.secondary)
                    
                    Spacer()
                    
                    if viewModel.activeInputMode == .audio {
                         Button(action: startAudioAction) {
                             Image(systemName: "mic.fill")
                                 .padding()
                                 .background(Color.white.opacity(0.1))
                                 .clipShape(Circle())
                                 .foregroundColor(viewModel.isRecording ? .red : .primary)
                                 .scaleEffect(viewModel.isRecording ? 1.1 : 1.0)
                                 .animation(viewModel.isRecording ? Animation.easeInOut(duration: 0.5).repeatForever() : .default, value: viewModel.isRecording)
                         }
                         .disabled(viewModel.isAnalyzing)
                    } else if viewModel.activeInputMode == .image {
                        Button(action: startImageAction) {
                            Image(systemName: "photo.fill")
                                .padding()
                                .background(Color.white.opacity(0.1))
                                .clipShape(Circle())
                                .foregroundColor(viewModel.isScanning ? .blue : .primary)
                        }
                        .disabled(viewModel.isAnalyzing)
                    }
                    
                    Button(action: analyzeAction) {
                        HStack {
                            if viewModel.isAnalyzing {
                                ProgressView()
                                    .tint(.white)
                                Text("分析中...")
                            } else {
                                Image(systemName: "paperplane.fill")
                                Text("开始分析")
                            }
                        }
                        .fontWeight(.bold)
                        .padding(.vertical, 12)
                        .padding(.horizontal, 24)
                        .background(
                            LinearGradient(colors: [.purple, .indigo], startPoint: .topLeading, endPoint: .bottomTrailing)
                        )
                        .foregroundColor(.white)
                        .cornerRadius(16)
                    }
                    .disabled(viewModel.inputContent.isEmpty || viewModel.isAnalyzing)
                    .opacity(viewModel.inputContent.isEmpty || viewModel.isAnalyzing ? 0.6 : 1)
                }
            }
        }
    }
}
