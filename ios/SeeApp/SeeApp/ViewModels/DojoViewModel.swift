import SwiftUI
import Observation

@Observable
class DojoViewModel {
    var messages: [ChatMessage] = []
    var userInput: String = ""
    var isTyping: Bool = false
    var error: String? = nil
    
    // Auto-scroll trigger
    var lastMessageId: UUID?
    
    init() {
        // Initial Message
        messages.append(ChatMessage(id: UUID(), role: "assistant", content: "你好，我是你的模拟演练对象。你可以试着向我提出一个不合理的要求，或者拒绝我的请求。", feedback: nil))
    }
    
    func sendMessage(toastManager: ToastManager) {
        guard !userInput.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty, !isTyping else { return }
        
        let currentInput = userInput
        userInput = ""
        let userMsgId = UUID()
        let userMsg = ChatMessage(id: userMsgId, role: "user", content: currentInput, feedback: nil)
        messages.append(userMsg)
        lastMessageId = userMsgId
        
        isTyping = true
        error = nil
        
        // Mock API Response
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
            self.isTyping = false
            
            // Mock logic
            let replyContent = "我不太明白你的意思，能不能说得更清楚一点？"
            let feedback = MessageFeedback(
                score: Int.random(in: 60...90),
                analysis: "你的表达比较直接，但可能忽略了对方的情绪反应。",
                suggestion: "尝试先认可对方的感受，再表达你的立场。"
            )
            
            let assistantMsgId = UUID()
            let assistantMsg = ChatMessage(id: assistantMsgId, role: "assistant", content: replyContent, feedback: feedback)
            self.messages.append(assistantMsg)
            self.lastMessageId = assistantMsgId
        }
    }
    
    func resetDojo() {
        messages = []
        userInput = ""
        isTyping = false
        error = nil
        messages.append(ChatMessage(id: UUID(), role: "assistant", content: "演练已重置。请重新开始你的对话。", feedback: nil))
    }
}
