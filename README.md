# RamFiller - Android Memory Stress Test Tool

**RamFiller** is a specialized utility app designed to stress-test your Android device's memory management by filling up available RAM. This is useful for developers and QA testers to verify how their apps or the Android OS behavior under low-memory conditions.

## Features

- **Real-Time Visualization**: View Total, Used, and Free RAM with a dynamic circular progress indicator.
- **Low Memory Alert**: The "Low" indicator turns **RED** when free memory drops below 200MB.
- **ZRAM Defeat Technology**: Unlike simple fillers, RamFiller allocates **High-Entropy (Random) Data**. This prevents the Android OS from compressing the memory (ZRAM), forcing it to use actual physical RAM.
- **Auto-Fill Modes**:
    - **Quick Fill**: Rapidly allocates memory in 100MB chunks.
    - **Slow Fill**: Allocates in smaller 50MB chunks for precise testing.
- **Modern UI**: Dark theme with Neon Blue accents.

## How to Use

1.  **Open the App**: You will see the current memory stats.
2.  **Add Memory**:
    - Tap **10 MB**, **50 MB**, **100 MB**, or **500 MB** to manually add distinct blocks of memory.
3.  **Auto Fill**:
    - Tap **FILL FULL (QUICK)** to rapidly fill RAM until the system is critically low.
    - Tap **FILL FULL (SLOW)** for a more controlled approach.
4.  **Clear Memory**: Tap **CLEAR USED MEMORY** to immediately release all allocated resources and return the device to a normal state.

## Testing Strategy

Use RamFiller to verify the following behaviors:

### 1. Low Memory Killer (LMK)
Android will kill background apps to free up memory for the foreground app.
- **Test**: Fill RAM to ~90%. Switch to a browser (e.g., Chrome) and open a few tabs. Switch back to RamFiller and add more memory. Return to Chrome.
- **Expected Result**: Chrome should reload the page because the OS killed it while it was in the background.

### 2. Device Sluggishness (Thrashing)
When physical RAM is exhausted, the system struggles to cache processes.
- **Test**: Fill RAM close to 100%. Attempt to open system menus or other apps.
- **Expected Result**: You should notice UI lag or delay, proving that physical RAM is saturated.

### 3. App Stability
- **Test**: Run *your* app in the foreground while RamFiller fills memory in the background (via Split Screen or Floating Window, if supported).
- **Expected Result**: Verify if your app handles memory pressure gracefully or crashes.

## Technical Details

- **Allocation Strategy**: The app uses `Bitmap` objects backed by native memory.
- **Anti-Compression**: We fill every allocated Bitmap with random noise (`Random.nextInt()`). This ensures the data is strictly incompressible, defeating OS-level RAM compression (ZRAM/Swap) and ensuring meaningful stress testing.
- **Foreground Service**: The app runs a Foreground Service (`MemoryService`) to stay alive even when memory is low, though Android may eventually kill it to save the system kernel.
