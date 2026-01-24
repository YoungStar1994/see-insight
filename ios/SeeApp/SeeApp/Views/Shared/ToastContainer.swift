import SwiftUI

struct ToastContainer: View {
    @Environment(ToastManager.self) private var toastManager
    
    var body: some View {
        VStack {
            Spacer()
            ForEach(toastManager.toasts) { toast in
                HStack(alignment: .center, spacing: 12) {
                    Image(systemName: toast.type.icon)
                        .foregroundColor(toast.type.color)
                    
                    Text(toast.message)
                        .font(.subheadline)
                        .fontWeight(.medium)
                        .foregroundColor(.primary)
                    
                    Spacer()
                    
                    Button {
                        toastManager.removeToast(id: toast.id)
                    } label: {
                        Image(systemName: "xmark")
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                }
                .padding()
                .background(.thinMaterial)
                .cornerRadius(12)
                .shadow(radius: 5)
                .padding(.horizontal)
                .transition(.move(edge: .bottom).combined(with: .opacity))
                .onTapGesture {
                    toastManager.removeToast(id: toast.id)
                }
            }
        }
        .padding(.bottom, 20)
        .animation(.spring(), value: toastManager.toasts)
    }
}
