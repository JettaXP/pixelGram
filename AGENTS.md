# pixelGram Desktop

pixelGram Desktop is a Telegram client for Windows, Linux, and macOS. It is built with Kotlin and Compose Multiplatform and uses TDLib through TDLight to communicate with Telegram. The UI follows Material 3 Expressive guidelines.

## User interface

- Write the UI in Kotlin using Compose. Use only Google's official Material 3 and Material 3 Expressive components available in Compose Multiplatform through `androidx.compose.material3`.
- Build screens from existing components. Customize them using their public parameters, standard `Defaults` objects, and the app's `MaterialTheme`.
- Do not reimplement Material components in Java, Kotlin, or any other language. Do not use Swing, AWT, JavaFX, `Canvas`, or custom drawing to imitate buttons, menus, dialogs, switches, or other controls.
- Do not add third-party libraries that imitate Material Design. If the current version lacks a component you need, combine official components to serve the same purpose.

## Code

Do not add comments to the code. Choose clear names and extract complex logic into separate functions.
