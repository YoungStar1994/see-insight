import SwiftUI
import Observation

enum InputMode: String, CaseIterable, Identifiable {
    case text, audio, image
    var id: String { rawValue }
    
    var icon: String {
        switch self {
        case .text: return "textformat"
        case .audio: return "mic"
        case .image: return "photo"
        }
    }
    
    var label: String {
        switch self {
        case .text: return "文字"
        case .audio: return "语音"
        case .image: return "图片"
        }
    }
}

@Observable
class DecoderViewModel {
    var inputContent: String = ""
    var activeInputMode: InputMode = .text
    var isAnalyzing: Bool = false
    var isRecording: Bool = false
    var isScanning: Bool = false // For image simulation
    var error: String? = nil
    
    var currentResult: DecoderResult? = nil
    var history: [DecoderHistoryItem] = []
    
    func analyze(manualContent: String? = nil, toastManager: ToastManager) {
        let contentToAnalyze = manualContent ?? inputContent
        guard !contentToAnalyze.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty, !isAnalyzing else { return }
        
        isAnalyzing = true
        error = nil
        currentResult = nil // Clear previous result while analyzing? Or keep it? Vue keeps it usually until new one replaces.
        
        // Mock API Call
        DispatchQueue.main.asyncAfter(deadline: .now() + 2.0) {
            self.isAnalyzing = false
            
            // Mock Success
            let mockResult = DecoderResult(
                emotions: [
                    Emotion(label: "焦虑", value: 75, color: "red"),
                    Emotion(label: "防卫", value: 45, color: "orange"),
                    Emotion(label: "期待", value: 30, color: "pink")
                ],
                powerBalance: PowerBalance(user: 40, opponent: 60, reason: "对方通过反问掌握了话题主导权"),
                flags: [AnalysisFlag(type: "情感勒索", description: "试图通过引发内疚感来控制你的行为")],
                strategies: Strategies(soft: "我理解你的感受，但这并不代表我不关心。", firm: "我们需要就事论事，而不是讨论谁更在乎谁。"),
                analysisSummary: "对方正在使用情感勒索策略，试图转移话题焦点。建议保持冷静，温和但坚定地设限。"
            )
            
            self.currentResult = mockResult
            
            let historyItem = DecoderHistoryItem(
                id: UUID(),
                originalContent: contentToAnalyze,
                preview: String(contentToAnalyze.prefix(30)) + (contentToAnalyze.count > 30 ? "..." : ""),
                timestamp: Date(),
                result: mockResult
            )
            self.history.insert(historyItem, at: 0)
            toastManager.success("分析完成")
        }
    }
    
    func startAudioSimulation(toastManager: ToastManager) {
        isRecording = true
        activeInputMode = .audio
        DispatchQueue.main.asyncAfter(deadline: .now() + 3.0) {
            self.isRecording = false
            self.inputContent = "（带着哭腔）你怎么总是这么晚才回消息？你是不是根本不在乎我了？"
            self.activeInputMode = .text // Switch back to text to show content
            self.analyze(toastManager: toastManager)
        }
    }
    
    func startImageSimulation(toastManager: ToastManager) {
        isScanning = true
        activeInputMode = .image
        DispatchQueue.main.asyncAfter(deadline: .now() + 2.5) {
            self.isScanning = false
            self.inputContent = """
            A: 明晚一起吃个饭？
            B: 看情况吧，最近挺忙的。
            A: 忙到连吃饭的时间都没有了？还是在躲着我？
            """
            self.activeInputMode = .text
            self.analyze(toastManager: toastManager)
        }
    }
    
    func clearHistory() {
        history.removeAll()
    }
    
    func loadFromHistory(item: DecoderHistoryItem) {
        inputContent = item.originalContent
        currentResult = item.result
        // Re-add to top or just view? Vue code re-adds it as a new entry if analyzed again, but 'loadFromHistory' just sets state.
        // Actually Vue code: decoderStore.addToHistory(...) inside loadFromHistory wrapper in view?
        // Let's just restore view state for now.
    }
}
