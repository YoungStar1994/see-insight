import SwiftUI

struct BaseInput: View {
    var label: String = ""
    @Binding var text: String
    var placeholder: String = ""
    var icon: String? = nil // System Image Name
    var error: String? = nil
    var isDisabled: Bool = false
    var type: UIKeyboardType = .default
    var isSecure: Bool = false
    
    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            if !label.isEmpty {
                Text(label)
                    .font(.caption)
                    .fontWeight(.medium)
                    .foregroundColor(.secondary)
            }
            
            HStack {
                if let icon = icon {
                    Image(systemName: icon)
                        .foregroundColor(.gray)
                        .padding(.leading, 12)
                }
                
                if isSecure {
                    SecureField(placeholder, text: $text)
                        .textFieldStyle(PlainTextFieldStyle())
                        .padding(12)
                        .padding(.leading, icon != nil ? 0 : 0) // Adjust if icon present handled by HStack
                } else {
                    TextField(placeholder, text: $text)
                        .keyboardType(type)
                        .textFieldStyle(PlainTextFieldStyle())
                        .padding(12)
                        .padding(.leading, icon != nil ? 0 : 0)
                }
            }
            .background(Color.gray.opacity(0.1))
            .cornerRadius(12)
            .overlay(
                RoundedRectangle(cornerRadius: 12)
                    .stroke(error != nil ? Color.red : Color.clear, lineWidth: 1)
            )
            .disabled(isDisabled)
            .opacity(isDisabled ? 0.6 : 1)
            
            if let error = error, !error.isEmpty {
                Text(error)
                    .font(.caption)
                    .foregroundColor(.red)
            }
        }
    }
}
