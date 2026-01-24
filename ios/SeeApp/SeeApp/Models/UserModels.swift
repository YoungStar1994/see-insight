import Foundation

struct UserProfile: Codable {
    let id: String
    let nickname: String
    let phone: String
    let createdAt: Date
}
