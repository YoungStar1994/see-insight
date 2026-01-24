import SwiftUI
import Observation

enum ToastType {
    case success
    case error
    case warning
    case info
    
    var color: Color {
        switch self {
        case .success: return .green
        case .error: return .red
        case .warning: return .orange
        case .info: return .blue
        }
    }
    
    var icon: String {
        switch self {
        case .success: return "checkmark.circle.fill"
        case .error: return "exclamationmark.circle.fill"
        case .warning: return "exclamationmark.triangle.fill"
        case .info: return "info.circle.fill"
        }
    }
}

struct Toast: Identifiable, Equatable {
    let id: Int
    let message: String
    let type: ToastType
    
    static func == (lhs: Toast, rhs: Toast) -> Bool {
        return lhs.id == rhs.id
    }
}

@Observable
class ToastManager {
    var toasts: [Toast] = []
    private var idCounter = 0
    
    func addToast(message: String, type: ToastType = .info, duration: TimeInterval = 3) {
        let id = idCounter
        idCounter += 1
        let toast = Toast(id: id, message: message, type: type)
        
        // Add to main thread to ensure UI updates
        DispatchQueue.main.async {
            self.toasts.append(toast)
        }
        
        if duration > 0 {
            DispatchQueue.main.asyncAfter(deadline: .now() + duration) {
                self.removeToast(id: id)
            }
        }
    }
    
    func removeToast(id: Int) {
        DispatchQueue.main.async {
            self.toasts.removeAll { $0.id == id }
        }
    }
    
    func success(_ message: String, duration: TimeInterval = 3) {
        addToast(message: message, type: .success, duration: duration)
    }
    
    func error(_ message: String, duration: TimeInterval = 3) {
        addToast(message: message, type: .error, duration: duration)
    }
    
    func info(_ message: String, duration: TimeInterval = 3) {
        addToast(message: message, type: .info, duration: duration)
    }
    
    func warning(_ message: String, duration: TimeInterval = 3) {
        addToast(message: message, type: .warning, duration: duration)
    }
}
