# File-Manager

A clean, native Android file manager built with Kotlin that allows users to browse their device's internal storage directory by directory. The app handles both legacy storage permissions and the modern MANAGE_EXTERNAL_STORAGE permission for Android 11+. Users can tap folders to drill down into subdirectories, with the toolbar dynamically showing a breadcrumb-style path (e.g., Internal Storage > Downloads > Photos). Swiping left on any file or folder reveals an info button that opens a Material Bottom Sheet displaying the file's name, full path, size, and last modified date. File type icons are set dynamically based on extension.
Tech Stack: Kotlin · ViewBinding · RecyclerView · ItemTouchHelper (swipe gestures) · BottomSheetDialogFragment · Fragments · AndroidX DocumentFile
