import GoogleSignIn
import Shared
import UIKit

/// Google's SDK behind the Kotlin interface of the sign-in.
final class GoogleSignInProvider: GoogleSignInBridge {
    func signIn(clientId: String, hashedNonce: String, callback: GoogleSignInCallback) {
        guard let presenter = topViewController() else {
            callback.onFailed()
            return
        }
        GIDSignIn.sharedInstance.configuration = GIDConfiguration(clientID: clientId)
        GIDSignIn.sharedInstance.signIn(
            withPresenting: presenter,
            hint: nil,
            additionalScopes: nil,
            nonce: hashedNonce
        ) { result, error in
            if let token = result?.user.idToken?.tokenString {
                callback.onToken(idToken: token)
            } else if (error as? GIDSignInError)?.code == .canceled {
                callback.onCancelled()
            } else {
                callback.onFailed()
            }
        }
    }

    func signOut() {
        GIDSignIn.sharedInstance.signOut()
    }

    private func topViewController() -> UIViewController? {
        let windows = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .flatMap(\.windows)
        var top = windows.first(where: \.isKeyWindow)?.rootViewController
        while let presented = top?.presentedViewController { top = presented }
        return top
    }
}
