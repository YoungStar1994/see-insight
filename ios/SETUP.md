# How to Run SeeApp in Xcode

Since this project was generated as raw Swift files, you need to create an Xcode project container to run it.

## Step 1: Prepare the Source Code
1.  Open Finder and navigate to the `ios` folder of this project.
2.  Rename the existing `SeeApp` folder to `SeeApp_Source`. (This prevents conflicts when Xcode creates the new project).

## Step 2: Create the Xcode Project
1.  Open Xcode.
2.  Select **Create New Project**.
3.  Choose **iOS** -> **App**.
4.  Click **Next**.
5.  Enter the following settings:
    *   **Product Name**: `SeeApp`
    *   **Interface**: SwiftUI
    *   **Language**: Swift
    *   **Storage**: None (or SwiftData if you prefer, but we are using `@Observable` in memory for now)
6.  Click **Next**.
7.  **Important**: Select the `ios` folder of this repository as the save location.
8.  Click **Create**.

## Step 3: Import the Code
1.  In Finder, open your new `ios/SeeApp` folder (created by Xcode) and the `ios/SeeApp_Source` folder (our generated code).
2.  **Delete** the default `ContentView.swift` and `SeeAppApp.swift` (or `SeeApp.swift`) from the new `ios/SeeApp` folder.
3.  **Copy** all files and folders (`Models`, `ViewModels`, `Views`, `Utils`, `SeeApp.swift`, `ContentView.swift`) from `SeeApp_Source` into `ios/SeeApp`.
4.  Open the Xcode project.
5.  In the Project Navigator (left sidebar), select the `SeeApp` folder.
6.  Right-click and choose **Add Files to "SeeApp"...**.
7.  Select the `Models`, `ViewModels`, `Views`, `Utils` folders and the swift files you just copied.
8.  **Important**: Ensure "Create groups" is selected and your "SeeApp" target is checked.
9.  Click **Add**.

## Step 4: Run
1.  Select a simulator (e.g., iPhone 15 Pro).
2.  Press **Cmd + R** or click the Play button.

## Troubleshooting
*   **Duplicate Entry Point**: If Xcode complains about multiple `@main` attributes, ensure you deleted the default `SeeAppApp.swift` created by Xcode. Our entry point is in `SeeApp.swift`.
*   **iOS Version**: Ensure your project Deployment Target is set to **iOS 17.0** or later (Project Settings -> General -> Deployment Info), as this project uses the `@Observable` macro.

## Fixing "Simulator device failed to launch" (NSPOSIXErrorDomain Code 3)
If you see an error like `Application launch for 'Xing.SeeApp' did not return a process handle`, it typically means the Simulator is in a bad state or the build is stale. Try these steps:

1.  **Clean Build Folder**: In Xcode, press `Shift + Cmd + K`.
2.  **Reset Simulator**:
    *   Go to the Simulator app.
    *   Click **Device** > **Erase All Content and Settings**.
3.  **Delete Derived Data**:
    *   In Xcode, go to **File** > **Settings** > **Locations**.
    *   Click the arrow next to "Derived Data".
    *   Delete the folder inside.
4.  **Verify Target Membership**:
    *   Select `SeeApp.swift` in the Project Navigator.
    *   In the Right Sidebar (Inspector), ensure the "SeeApp" target is checked.
