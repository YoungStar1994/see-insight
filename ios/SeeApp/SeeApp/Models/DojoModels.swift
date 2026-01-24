import SwiftUI

struct MessageFeedback: Codable {
    let score: Int
    let analysis: String
    let suggestion: String
}

struct ChatMessage: Identifiable, Codable {
    let id: UUID
    let role: String // "user" or "assistant"
    let content: String
    let feedback: MessageFeedback?
}
