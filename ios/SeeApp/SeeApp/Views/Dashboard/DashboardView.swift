import SwiftUI
import Charts

struct DashboardView: View {
    @State private var viewModel = DashboardViewModel()
    
    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 24) {
                    // Header
                    HStack {
                        VStack(alignment: .leading, spacing: 4) {
                            HStack {
                                Text("趋势看板")
                                    .font(.largeTitle)
                                    .fontWeight(.black)
                                Image(systemName: "square.grid.2x2.fill")
                                    .foregroundColor(.purple)
                                    .font(.title)
                            }
                            Text("追踪你的社交智慧成长曲线与心理平衡趋势")
                                .font(.subheadline)
                                .foregroundColor(.secondary)
                        }
                        Spacer()
                    }
                    .padding(.horizontal)
                    
                    // Stats Grid
                    LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 16) {
                        ForEach(viewModel.stats) { stat in
                            BaseCard(noPadding: false, hoverEffect: true) {
                                VStack(alignment: .leading, spacing: 12) {
                                    HStack(alignment: .top) {
                                        Image(systemName: stat.icon)
                                            .foregroundColor(stat.color)
                                            .padding(8)
                                            .background(Color.white.opacity(0.1))
                                            .cornerRadius(8)
                                        
                                        Spacer()
                                        
                                        HStack(spacing: 2) {
                                            Image(systemName: "chevron.up")
                                                .font(.caption2)
                                            Text(stat.trend)
                                                .font(.caption2)
                                                .fontWeight(.bold)
                                        }
                                        .padding(.horizontal, 6)
                                        .padding(.vertical, 2)
                                        .background(Color.green.opacity(0.1))
                                        .foregroundColor(.green)
                                        .cornerRadius(12)
                                    }
                                    
                                    VStack(alignment: .leading) {
                                        Text(stat.value)
                                            .font(.title)
                                            .fontWeight(.black)
                                        Text(stat.label)
                                            .font(.caption)
                                            .fontWeight(.bold)
                                            .foregroundColor(.secondary)
                                            .textCase(.uppercase)
                                    }
                                }
                            }
                        }
                    }
                    .padding(.horizontal)
                    
                    // Trend Chart
                    BaseCard(noPadding: false) {
                        VStack(alignment: .leading, spacing: 16) {
                            HStack {
                                Image(systemName: "chart.line.uptrend.xyaxis")
                                    .foregroundColor(.blue)
                                Text("社交成长曲线 (30 Day)")
                                    .font(.headline)
                                    .fontWeight(.black)
                                Spacer()
                            }
                            
                            Chart(viewModel.trendData) { point in
                                LineMark(
                                    x: .value("Week", point.week),
                                    y: .value("Insight", point.insight)
                                )
                                .interpolationMethod(.catmullRom)
                                .foregroundStyle(LinearGradient(colors: [.blue, .teal], startPoint: .leading, endPoint: .trailing))
                                .lineStyle(StrokeStyle(lineWidth: 3))
                                
                                LineMark(
                                    x: .value("Week", point.week),
                                    y: .value("Defense", point.defense)
                                )
                                .interpolationMethod(.catmullRom)
                                .foregroundStyle(LinearGradient(colors: [.purple, .pink], startPoint: .leading, endPoint: .trailing))
                                .lineStyle(StrokeStyle(lineWidth: 3))
                            }
                            .frame(height: 200)
                        }
                    }
                    .padding(.horizontal)
                    
                    // Insights Distribution
                    BaseCard(noPadding: false) {
                        VStack(alignment: .leading, spacing: 20) {
                            HStack {
                                Image(systemName: "brain.head.profile")
                                    .foregroundColor(.pink)
                                Text("识别模式分布")
                                    .font(.headline)
                                    .fontWeight(.black)
                                Spacer()
                            }
                            
                            VStack(spacing: 16) {
                                ForEach(viewModel.insights) { insight in
                                    VStack(spacing: 8) {
                                        HStack {
                                            Text(insight.label)
                                                .font(.caption)
                                                .fontWeight(.bold)
                                                .foregroundColor(.secondary)
                                            Spacer()
                                            Text("\(insight.percentage)%")
                                                .font(.caption)
                                                .fontWeight(.bold)
                                        }
                                        
                                        GeometryReader { geometry in
                                            ZStack(alignment: .leading) {
                                                RoundedRectangle(cornerRadius: 10)
                                                    .fill(Color.gray.opacity(0.2))
                                                    .frame(height: 6)
                                                
                                                RoundedRectangle(cornerRadius: 10)
                                                    .fill(insight.color)
                                                    .frame(width: geometry.size.width * CGFloat(insight.percentage) / 100, height: 6)
                                            }
                                        }
                                        .frame(height: 6)
                                    }
                                }
                            }
                            
                            // AI Summary
                            HStack(spacing: 12) {
                                Image(systemName: "heart.fill")
                                    .foregroundColor(.purple)
                                    .padding(8)
                                    .background(Color.purple.opacity(0.2))
                                    .cornerRadius(8)
                                
                                VStack(alignment: .leading, spacing: 2) {
                                    Text("AI 总结")
                                        .font(.caption)
                                        .fontWeight(.black)
                                    Text("你的防线正在建立，越来越能识别间接的操纵手段。")
                                        .font(.caption2)
                                        .foregroundColor(.secondary)
                                }
                            }
                            .padding()
                            .background(Color.purple.opacity(0.1))
                            .cornerRadius(12)
                            .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.purple.opacity(0.1)))
                        }
                    }
                    .padding(.horizontal)
                }
                .padding(.vertical)
            }
            .navigationBarHidden(true)
            .background(Color(.systemGroupedBackground))
        }
    }
}
