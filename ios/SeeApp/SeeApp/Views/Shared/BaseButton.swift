import SwiftUI

enum ButtonVariant {
    case primary
    case secondary
    case ghost
    case outline
    case danger
}

enum ButtonSize {
    case sm
    case md
    case lg
    
    var hPadding: CGFloat {
        switch self {
        case .sm: return 12
        case .md: return 16
        case .lg: return 24
        }
    }
    
    var vPadding: CGFloat {
        switch self {
        case .sm: return 6
        case .md: return 12
        case .lg: return 16
        }
    }
    
    var fontSize: CGFloat {
        switch self {
        case .sm: return 12
        case .md: return 14
        case .lg: return 16
        }
    }
}

struct BaseButton: View {
    var title: String
    var variant: ButtonVariant = .primary
    var size: ButtonSize = .md
    var icon: String? = nil // System Image Name
    var isLoading: Bool = false
    var isDisabled: Bool = false
    var isBlock: Bool = false
    var action: () -> Void
    
    var body: some View {
        Button(action: action) {
            HStack {
                if isLoading {
                    ProgressView()
                        .progressViewStyle(CircularProgressViewStyle(tint: variant == .primary || variant == .danger ? .white : .primary))
                        .scaleEffect(0.8)
                } else if let icon = icon {
                    Image(systemName: icon)
                        .font(.system(size: size.fontSize))
                }
                
                Text(title)
                    .font(.system(size: size.fontSize, weight: .medium))
            }
            .frame(maxWidth: isBlock ? .infinity : nil)
            .padding(.horizontal, size.hPadding)
            .padding(.vertical, size.vPadding)
            .background(backgroundView)
            .foregroundColor(foregroundColor)
            .cornerRadius(12)
            .overlay(
                RoundedRectangle(cornerRadius: 12)
                    .stroke(borderColor, lineWidth: 1)
            )
            .opacity(isDisabled || isLoading ? 0.5 : 1)
        }
        .disabled(isDisabled || isLoading)
        .buttonStyle(PlainButtonStyle()) // To handle custom taps if needed, or stick to default
    }
    
    @ViewBuilder
    private var backgroundView: some View {
        switch variant {
        case .primary:
            LinearGradient(gradient: Gradient(colors: [Color.purple, Color.indigo]), startPoint: .leading, endPoint: .trailing)
        case .secondary:
            Color.white.opacity(0.1)
        case .ghost:
            Color.clear
        case .outline:
            Color.clear
        case .danger:
            Color.red
        }
    }
    
    private var foregroundColor: Color {
        switch variant {
        case .primary, .danger:
            return .white
        case .secondary:
            return .primary // Adapts to light/dark
        case .ghost, .outline:
            return .gray
        }
    }
    
    private var borderColor: Color {
        switch variant {
        case .secondary:
            return Color.gray.opacity(0.2)
        case .outline:
            return Color.gray.opacity(0.2)
        default:
            return .clear
        }
    }
}
