import SwiftUI
import GoogleSignIn
import Shared

@main
struct iOSApp: App {
    init() {
        InitKoin_iosKt.doInitKoin(googleSignIn: GoogleSignInProvider())
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                // Google's sign-in comes back from the browser through the app's URL scheme.
                .onOpenURL { GIDSignIn.sharedInstance.handle($0) }
        }
    }
}
