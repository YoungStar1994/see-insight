import SwiftUI
import Observation

struct DashboardStat: Identifiable {
    let id = UUID()
    let label: String
    let value: String
    let icon: String // System Image Name
    let trend: String
    let color: Color
}

struct InsightDistribution: Identifiable {
    let id = UUID()
    let label: String
    let percentage: Int
    let color: Color
}

struct TrendPoint: Identifiable {
    let id = UUID()
    let week: String
    let insight: Int
    let defense: Int
}

@Observable
class DashboardViewModel {
    var stats: [DashboardStat] = [
        DashboardStat(label: "对话解码总数", value: "142", icon: "bubble.left.and.bubble.right.fill", trend: "+12%", color: .purple),
        DashboardStat(label: "演练场实战", value: "28", icon: "waveform.path.ecg", trend: "+5", color: .blue),
        DashboardStat(label: "识别红旗次数", value: "64", icon: "shield.fill", trend: "+18%", color: .red),
        DashboardStat(label: "社交智慧评分", value: "8.4", icon: "star.fill", trend: "+0.2", color: .yellow)
    ]
    
    var insights: [InsightDistribution] = [
        InsightDistribution(label: "煤气灯识别", percentage: 40, color: .red),
        InsightDistribution(label: "情感勒索", percentage: 25, color: .orange),
        InsightDistribution(label: "共情响应", percentage: 20, color: .green),
        InsightDistribution(label: "边界设立", percentage: 15, color: .blue)
    ]
    
    var trendData: [TrendPoint] = [
        TrendPoint(week: "Week 1", insight: 50, defense: 90),
        TrendPoint(week: "Week 2", insight: 120, defense: 140),
        TrendPoint(week: "Week 3", insight: 80, defense: 190),
        TrendPoint(week: "Week 4", insight: 50, defense: 280)
    ]
}
