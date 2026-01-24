import SwiftUI

struct ResultPanel: View {
    let result: DecoderResult
    
    var body: some View {
        VStack(spacing: 16) {
            // Emotions
            if let emotions = result.emotions {
                BaseCard {
                    VStack(alignment: .leading, spacing: 12) {
                        Label("情绪光谱", systemImage: "flame.fill")
                            .font(.caption)
                            .fontWeight(.black)
                            .foregroundColor(.secondary)
                            .textCase(.uppercase)
                        
                        ForEach(emotions) { emotion in
                            HStack {
                                Text(emotion.label)
                                    .font(.caption)
                                    .frame(width: 40, alignment: .leading)
                                
                                GeometryReader { geo in
                                    ZStack(alignment: .leading) {
                                        Capsule().fill(Color.gray.opacity(0.2))
                                        Capsule().fill(color(for: emotion.color))
                                            .frame(width: geo.size.width * CGFloat(emotion.value) / 100)
                                    }
                                }
                                .frame(height: 8)
                                
                                Text("\(emotion.value)")
                                    .font(.caption)
                                    .monospacedDigit()
                                    .frame(width: 30, alignment: .trailing)
                            }
                        }
                    }
                }
            }
            
            // Power Balance
            if let balance = result.powerBalance {
                BaseCard {
                    VStack(alignment: .leading, spacing: 16) {
                        Label("互动平衡", systemImage: "scalemass.fill")
                            .font(.caption)
                            .fontWeight(.black)
                            .foregroundColor(.secondary)
                            .textCase(.uppercase)
                        
                        HStack {
                            VStack {
                                Text("\(balance.user)")
                                    .font(.title)
                                    .fontWeight(.black)
                                Text("你的状态")
                                    .font(.caption2)
                                    .foregroundColor(.secondary)
                            }
                            Spacer()
                            Text(balanceStatus(user: balance.user, opponent: balance.opponent))
                                .font(.caption)
                                .fontWeight(.bold)
                                .padding(.horizontal, 12)
                                .padding(.vertical, 6)
                                .background(balanceColor(user: balance.user, opponent: balance.opponent).opacity(0.2))
                                .foregroundColor(balanceColor(user: balance.user, opponent: balance.opponent))
                                .cornerRadius(8)
                            Spacer()
                            VStack {
                                Text("\(balance.opponent)")
                                    .font(.title)
                                    .fontWeight(.black)
                                Text("对方状态")
                                    .font(.caption2)
                                    .foregroundColor(.secondary)
                            }
                        }
                        
                        if let reason = balance.reason {
                            Text("\"\(reason)\"")
                                .font(.caption)
                                .italic()
                                .foregroundColor(.secondary)
                                .frame(maxWidth: .infinity, alignment: .center)
                        }
                    }
                }
            }
            
            // Strategies
            if let strategies = result.strategies {
                BaseCard {
                    VStack(alignment: .leading, spacing: 16) {
                        Label("建设性回应", systemImage: "chart.line.uptrend.xyaxis")
                            .font(.caption)
                            .fontWeight(.black)
                            .foregroundColor(.secondary)
                            .textCase(.uppercase)
                        
                        HStack(alignment: .top, spacing: 12) {
                            StrategyBox(title: "共情连接", content: strategies.soft, color: .green, icon: "heart.fill")
                            StrategyBox(title: "边界维护", content: strategies.firm, color: .purple, icon: "shield.fill")
                        }
                    }
                }
            }
            
            // Summary
            if let summary = result.analysisSummary {
                 BaseCard {
                     VStack(alignment: .leading, spacing: 12) {
                         Label("关系发展指引", systemImage: "sparkles")
                             .font(.caption)
                             .fontWeight(.black)
                             .foregroundColor(.purple)
                             .textCase(.uppercase)
                         
                         Text(summary)
                             .font(.body)
                             .fontWeight(.medium)
                     }
                 }
                 .background(Color.purple.opacity(0.05))
            }
        }
    }
    
    private func color(for name: String) -> Color {
        switch name {
        case "red": return .red
        case "orange": return .orange
        case "safe", "green": return .green
        case "pink": return .pink
        default: return .blue
        }
    }
    
    private func balanceStatus(user: Int, opponent: Int) -> String {
        if user > opponent { return "主导" }
        if user < opponent { return "配合" }
        return "均衡"
    }
    
    private func balanceColor(user: Int, opponent: Int) -> Color {
        if user > opponent { return .green }
        if user < opponent { return .red }
        return .orange
    }
}

struct StrategyBox: View {
    let title: String
    let content: String
    let color: Color
    let icon: String
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(spacing: 4) {
                Image(systemName: icon)
                    .font(.caption2)
                Text(title)
                    .font(.caption2)
                    .fontWeight(.bold)
                    .textCase(.uppercase)
            }
            .foregroundColor(color)
            
            Text(content)
                .font(.caption)
                .foregroundColor(.primary)
        }
        .padding()
        .background(color.opacity(0.1))
        .cornerRadius(12)
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(color.opacity(0.2)))
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}
