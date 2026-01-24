import SwiftUI

struct DojoSimulator: View {
    @State private var viewModel = DojoViewModel()
    @Environment(ToastManager.self) private var toastManager
    
    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                // Header
                HStack {
                    VStack(alignment: .leading) {
                        HStack {
                            Image(systemName: "shield.fill")
                                .foregroundColor(.blue)
                            Text("社交演练场")
                                .font(.title2)
                                .fontWeight(.black)
                        }
                        Text("当前演练对象：控制型人格 (The Controller)")
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                    Spacer()
                    Button(action: { viewModel.resetDojo() }) {
                        Image(systemName: "arrow.counterclockwise")
                        Text("重置")
                    }
                    .font(.caption)
                    .fontWeight(.bold)
                    .padding(8)
                    .background(.thinMaterial)
                    .cornerRadius(8)
                }
                .padding()
                .background(Color(.systemBackground))
                .shadow(color: Color.black.opacity(0.05), radius: 5, y: 5)
                
                // Chat Area
                ScrollViewReader { proxy in
                    ScrollView {
                        LazyVStack(spacing: 20) {
                            ForEach(viewModel.messages) { msg in
                                ChatBubble(message: msg)
                            }
                            if viewModel.isTyping {
                                HStack {
                                    TypingIndicator()
                                        .padding()
                                        .background(Color(.systemGray6))
                                        .cornerRadius(12)
                                    Spacer()
                                }
                                .padding(.horizontal)
                            }
                            Spacer().frame(height: 20)
                        }
                        .padding(.vertical)
                    }
                    .onChange(of: viewModel.lastMessageId) { id in
                        if let id = id {
                            withAnimation {
                                proxy.scrollTo(id, anchor: .bottom)
                            }
                        }
                    }
                }
                .background(Color(.systemGroupedBackground))
                
                // Input Area
                VStack(spacing: 0) {
                    Divider()
                    HStack(alignment: .bottom, spacing: 12) {
                        TextField("输入你的回复...", text: $viewModel.userInput)
                            .padding(12)
                            .background(Color(.systemBackground))
                            .cornerRadius(12)
                            .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.gray.opacity(0.2)))
                        
                        Button(action: { viewModel.sendMessage(toastManager: toastManager) }) {
                            Image(systemName: "paperplane.fill")
                                .font(.system(size: 20))
                                .foregroundColor(.white)
                                .padding(12)
                                .background(Color.blue)
                                .clipShape(Circle())
                        }
                        .disabled(viewModel.userInput.isEmpty || viewModel.isTyping)
                        .opacity(viewModel.userInput.isEmpty || viewModel.isTyping ? 0.6 : 1)
                    }
                    .padding()
                    .background(.ultraThinMaterial)
                }
            }
            .navigationBarHidden(true)
        }
    }
}

struct ChatBubble: View {
    let message: ChatMessage
    
    var body: some View {
        VStack(spacing: 8) {
            HStack(alignment: .bottom, spacing: 8) {
                if message.role == "assistant" {
                    Image(systemName: "exclamationmark.triangle.fill")
                        .padding(6)
                        .background(Color.red)
                        .foregroundColor(.white)
                        .clipShape(Circle())
                        .font(.caption2)
                } else {
                    Spacer()
                }
                
                VStack(alignment: message.role == "user" ? .trailing : .leading) {
                    Text(message.content)
                        .padding(12)
                        .background(message.role == "user" ? Color.indigo : Color(.systemBackground))
                        .foregroundColor(message.role == "user" ? .white : .primary)
                        .cornerRadius(16)
                        .shadow(radius: 1)
                }
                
                if message.role == "user" {
                    Image(systemName: "person.fill")
                        .padding(6)
                        .background(Color.indigo.opacity(0.5))
                        .foregroundColor(.white)
                        .clipShape(Circle())
                        .font(.caption2)
                } else {
                    Spacer()
                }
            }
            .padding(.horizontal)
            .id(message.id)
            
            // Feedback
            if let feedback = message.feedback {
                HStack {
                    VStack(alignment: .leading, spacing: 8) {
                        HStack {
                            Image(systemName: "bolt.fill")
                                .foregroundColor(.orange)
                            Text("即时反馈")
                                .font(.caption)
                                .fontWeight(.black)
                                .foregroundColor(.secondary)
                            Spacer()
                            Text("\(feedback.score)")
                                .font(.caption)
                                .fontWeight(.bold)
                                .padding(4)
                                .background(scoreColor(feedback.score).opacity(0.1))
                                .foregroundColor(scoreColor(feedback.score))
                                .cornerRadius(4)
                        }
                        
                        Text(feedback.analysis)
                            .font(.caption)
                            .foregroundColor(.secondary)
                        
                        HStack {
                            Text("建议")
                                .font(.caption2)
                                .fontWeight(.bold)
                                .foregroundColor(.green)
                            Text(feedback.suggestion)
                                .font(.caption2)
                                .italic()
                                .foregroundColor(.green)
                        }
                        .padding(8)
                        .background(Color.green.opacity(0.1))
                        .cornerRadius(8)
                    }
                    .padding()
                    .background(Color(.systemBackground))
                    .cornerRadius(12)
                    .shadow(radius: 2)
                    .frame(maxWidth: 300)
                    
                    Spacer()
                }
                .padding(.leading, 40) // Indent feedback
                .padding(.trailing, 20)
            }
        }
    }
    
    private func scoreColor(_ score: Int) -> Color {
        if score >= 80 { return .green }
        if score >= 60 { return .orange }
        return .red
    }
}

struct TypingIndicator: View {
    @State private var numberOfDots = 0
    
    var body: some View {
        HStack(spacing: 4) {
            ForEach(0..<3) { index in
                Circle()
                    .frame(width: 8, height: 8)
                    .foregroundColor(.gray)
                    .opacity(numberOfDots == index ? 1 : 0.3)
            }
        }
        .onAppear {
            Timer.scheduledTimer(withTimeInterval: 0.3, repeats: true) { _ in
                withAnimation {
                    numberOfDots = (numberOfDots + 1) % 3
                }
            }
        }
    }
}
