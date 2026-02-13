# Bucket List (Android)

A minimalist personal bucket list app with a clean **white + Razer green** visual style.

## Implemented features
- Create and organize **multiple categories** (buckets).
- Create bucket items with:
  - **Name**
  - **Subcategory**
  - **Notes**
  - **Photo** (image picker URI)
  - **Priority tag** (`LOW`, `MEDIUM`, `HIGH`)
  - **Optional hashtags**
  - **Progress bar** (`0..100%`)
  - **Pending / Completed** toggle
- **Search** across title, notes, and hashtags.
- Minimal UI inspired by a digital notepad.

## Tech stack
- Kotlin + Jetpack Compose (Material 3)
- Room database (local persistence)
- MVVM (`BucketListViewModel`)

## Run in Android Studio
1. Open Android Studio.
2. Choose **Open** and select this project folder (`BucketList`).
3. Let Gradle sync complete.
4. Use an emulator or connected Android phone.
5. Click **Run** ▶ on the `app` configuration.

## Project structure
- `app/src/main/java/com/example/bucketlist/MainActivity.kt` - app entry point
- `app/src/main/java/com/example/bucketlist/ui/` - screens + state management
- `app/src/main/java/com/example/bucketlist/data/` - Room entities, DAO, database
- `app/src/main/java/com/example/bucketlist/ui/theme/` - typography and color theme

## Notes
- Helvetica is not bundled by default on Android. The app currently uses `SansSerif` for a close clean look.
- If you want exact Helvetica, add a licensed Helvetica-compatible font file in `res/font` and wire it in `Type.kt`.
