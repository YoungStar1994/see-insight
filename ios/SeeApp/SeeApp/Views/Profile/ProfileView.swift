import SwiftUI

struct ProfileView: View {
    @Environment(GlobalAuthManager.self) private var authManager
    @Environment(ToastManager.self) private var toastManager
    
    var body: some View {
        NavigationStack {
            List {
                if let user = authManager.user {
                    Section {
                        HStack(spacing: 16) {
                            Circle()
                                .fill(LinearGradient(colors: [.blue, .indigo], startPoint: .topLeading, endPoint: .bottomTrailing))
                                .frame(width: 70, height: 70)
                                .overlay(Text(String(user.nickname.prefix(1))).font(.title).foregroundColor(.white))
                            
                            VStack(alignment: .leading, spacing: 4) {
                                Text(user.nickname)
                                    .font(.title2)
                                    .fontWeight(.bold)
                                HStack {
                                    Image(systemName: "phone.fill")
                                        .font(.caption)
                                    Text(user.phone)
                                        .font(.subheadline)
                                        .foregroundColor(.secondary)
                                }
                            }
                        }
                        .padding(.vertical, 8)
                    }
                    
                    Section("账户信息") {
                        HStack {
                            Text("用户 ID")
                            Spacer()
                            Text(user.id)
                                .font(.monospacedDigit(.body)())
                                .foregroundColor(.secondary)
                        }
                        
                        HStack {
                            Text("注册时间")
                            Spacer()
                            Text(user.createdAt, style: .date)
                                .foregroundColor(.secondary)
                        }
                    }
                    
                    Section {
                        Button(role: .destructive, action: {
                            authManager.logout(toastManager: toastManager)
                        }) {
                            HStack {
                                Spacer()
                                Image(systemName: "rectangle.portrait.and.arrow.right")
                                Text("退出登录")
                                Spacer()
                            }
                        }
                    }
                } else {
                    Section {
                        VStack(spacing: 16) {
                            Image(systemName: "person.circle.fill")
                                .font(.system(size: 60))
                                .foregroundColor(.gray)
                            Text("未登录")
                                .font(.headline)
                            Text("请登录以查看个人信息")
                                .font(.subheadline)
                                .foregroundColor(.secondary)
                            
                            // This button might trigger a login sheet or switching tab, 
                            // but since we flow from Login -> App, getting back here "Logged out" means we probably want to go to Login screen.
                            // But for now, just show state.
                        }
                        .frame(maxWidth: .infinity)
                        .padding()
                    }
                }
            }
            .navigationTitle("个人中心")
        }
    }
}
