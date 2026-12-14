# Macro Builder

Build and replay an image filter.

[Run in Fiji](#run-in-fiji) | [Read and save results](#read-and-save-results) | [Worked example](#worked-example) | [Automation](#automation) | [Numerical results and CSV](Analysis.md)

## Install

In Fiji open **Help > Update... > Manage update sites**. Enable the site at `https://sites.imagej.net/Macro-Builder/` or add it with **Add unlisted site**. Apply changes and restart Fiji. Check for **Plugins > Macro Builder > Macro Builder**.

## Prepare your data

Open a practice image and keep an untouched copy. Choose separate input and output folders.

### Practice images

To make three example stacks without downloading data, run the [practice macro](#create-practice-stacks). Use Practice signal as the current image to try a filter.

## Run in Fiji

1. Open **Plugins > Macro Builder > Macro Builder**.
2. Choose Use current Fiji image and Build Macro.
3. Add a filter and inspect the preview. Save the macro, load it in Loaded Macro and choose Run as batch...

## Settings

Use Macro Recorder to capture interactive actions. Build Macro assembles filters visually. Test on one representative image before applying the same settings across files.

## Read and save results

Open the processed _MacroBuilder.tif beside the original. Match each source or series with its row in Macro_Builder_Batch_Run.csv. Keep the saved macro alongside the run.

## Worked example

Apply a smoothing filter to a noisy image. Run the saved macro on a folder with two copies. Compare the two output TIFFs and their run records.

### Example output

One eight-by-eight square fills 64 of 1024 pixels. Expect one object, mean area 64 and coverage 0.0625 or 6.25%. This counts an existing mask without running a macro batch.

| Objects | Mean area | Foreground | Coverage |
| --- | --- | --- | --- |
| 1 | 64 | 64 | 0.062500 |

[Reproduce this table with the practice script](Analysis.md#worked-example).

## Automation

[Run a self-contained Groovy example and export measurements](Analysis.md).

Open **Plugins > New > Macro** in Fiji. Replace the macro file, input directory and destination with your own paths. Paste the command and choose **Run**.

```java
run("Macro Builder",
    "macro=[C:/analysis/filter.ijm] " +
    "input=[C:/analysis/images] " +
    "output=[C:/analysis/output]");
```

### Create practice stacks

Open **Plugins > New > Macro** and run this block separately. It creates two label images and one raw signal. Use the window names in your analysis.

```java
// Run in Fiji with no project required. Creates three new images, leaving existing images alone.
newImage("Practice A", "16-bit black", 64, 64, 5);
a = getImageID();
newImage("Practice B", "16-bit black", 64, 64, 5);
b = getImageID();
newImage("Practice signal", "16-bit black", 64, 64, 5);
signal = getImageID();
for (z=2; z<=4; z++) {
    for (id=1; id<=4; id++) {
        x = 16 + 32*((id-1)%2);
        y = 16 + 32*floor((id-1)/2);
        selectImage(a);
        setSlice(z);
        square(x-4,y-4,id);
        selectImage(b);
        setSlice(z);
        square(x-2,y-4,id);
        selectImage(signal);
        setSlice(z);
        square(x-4,y-4,50*id);
    }
}
ids = newArray(a,b,signal);
for (i=0; i<ids.length; i++) {
    selectImage(ids[i]);
    setSlice(3);
    resetMinAndMax();
}
function square(left,top,value) {
    for (yy=top; yy<top+8; yy++)
        for (xx=left; xx<left+8; xx++)
            setPixel(xx,yy,value);
}
```

## Troubleshooting

If one file produces several outputs, inspect its series numbers and names.

## Command reference

- **Plugins > Macro Builder > Macro Builder**
- **Plugins > Macro Builder > Macro Builder Batch Count**

[Detailed controls for filters and counts](USER_GUIDE.md)
