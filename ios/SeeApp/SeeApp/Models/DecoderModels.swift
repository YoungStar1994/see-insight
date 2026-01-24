import SwiftUI

struct Emotion: Identifiable, Codable {
    var id: String { label }
    let label: String
    let value: Int
    let color: String // "red", "orange", "safe", "pink"
}

struct PowerBalance: Codable {
    let user: Int
    let opponent: Int
    let reason: String?
}

struct AnalysisFlag: Codable {
    let type: String
    let description: String
}

struct Strategies: Codable {
    let soft: String
    let firm: String
}

struct DecoderResult: Codable {
    let emotions: [Emotion]?
    let powerBalance: PowerBalance?
    let flags: [AnalysisFlag]?
    let strategies: Strategies?
    let analysisSummary: String?
}

struct DecoderHistoryItem: Identifiable, Codable {
    let id: UUID
    let originalContent: String
    let preview: String
    let timestamp: Date
    let result: DecoderResult?
}
