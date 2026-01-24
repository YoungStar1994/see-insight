import SwiftUI

struct HistoryPanel: View {
    let history: [DecoderHistoryItem]
    var onSelect: (DecoderHistoryItem) -> Void
    var onClear: () -> Void
    
    var body: some View {
        BaseCard {
            VStack(alignment: .leading, spacing: 16) {
                HStack {
                    Label("分析历史", systemImage: "clock.arrow.circlepath")
                        .font(.caption)
                        .fontWeight(.black)
                        .foregroundColor(.secondary)
                        .textCase(.uppercase)
                    Spacer()
                    if !history.isEmpty {
                        Button(action: onClear) {
                            Label("清空", systemImage: "trash")
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }
                    }
                }
                
                if history.isEmpty {
                    VStack(spacing: 12) {
                        Image(systemName: "clock")
                            .font(.largeTitle)
                            .foregroundColor(.gray.opacity(0.3))
                        Text("暂无分析记录")
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 32)
                    
                } else {
                    ScrollView {
                        VStack(spacing: 8) {
                            ForEach(history) { item in
                                Button(action: { onSelect(item) }) {
                                    HStack(alignment: .top) {
                                        Text(item.preview)
                                            .font(.caption)
                                            .foregroundColor(.primary)
                                            .lineLimit(2)
                                            .multilineTextAlignment(.leading)
                                        
                                        Spacer()
                                        
                                        Text(item.timestamp, style: .date)
                                            .font(.caption2)
                                            .foregroundColor(.secondary)
                                    }
                                    .padding()
                                    .background(Color.white.opacity(0.05))
                                    .cornerRadius(12)
                                    .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.white.opacity(0.1)))
                                }
                            }
                        }
                    }
                    .frame(maxHeight: 300)
                }
            }
        }
    }
}
