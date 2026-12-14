# Macro Builder | Count objects in a binary mask

[Use the Fiji interface](FIJI.md) | [Arguments](#arguments) | [Result object](#result-object) | [Worked example](#worked-example) | [Export CSV](#export-csv)

## Quick example

[Install the plugin](FIJI.md#install). [Download Practice.groovy](https://raw.githubusercontent.com/Jay2owe/Macro-Builder/main/demo/Practice.groovy) with **Save link as**. Open the file in the Fiji Script Editor, select **Language > Groovy** and click **Run**. The script creates its own input and prints the row count and first row. It requires no plots.

The script defines `analyze(image)`. To change settings, edit its opening lines. This is the complete wrapper around the plugin call.

```groovy
def analyze(image) {
    def settings = macro.builder.analysis.ShootoutSettings.defaults()
    def result = macro.builder.api.MacroBuilderCounting.countObjects(image, settings)
    def table = new ij.measure.ResultsTable()
    table.incrementCounter()
    table.addValue("Objects", result.count)
    table.addValue("Mean area", result.meanSize)
    table.addValue("Foreground", result.totalForeground)
    table.addValue("Coverage", result.coverage)
    table.setPrecision(6)
    return [result: result, table: table]
}
```

## Arguments

These are the settings used in this example. Optional alternatives are marked separately.

| Input or setting | Meaning |
| --- | --- |
| `image` | One binary plane with positive foreground on black. |
| `ShootoutSettings.defaults()` | Use the standard counting settings. Pass a configured settings object for matching a custom workflow. |

## Result object

`run.table` is an ImageJ ResultsTable ready for export. It has **1 rows** in this run. `run.result` holds the plugin output, including details outside the table. The following names apply to `r = run.result` unless stated otherwise. Optional outputs may be empty or unavailable.

| Member | Meaning |
| --- | --- |
| `count` | Number of accepted objects. |
| `meanSize` | Mean size in square pixels for the uncalibrated mask. |
| `totalForeground` | Total foreground pixels. |
| `coverage` | Foreground fraction from zero to one. Multiply by 100 for percent. |

## Accessing results

Insert these lines immediately after `def run = analyze(image)` in [the script](../demo/Practice.groovy). Row indices start at zero. Use the exact column heading, including spaces and units.

```groovy
def r = run.result
println r.count
println 100 * r.coverage
println run.table.getHeadings()
if (run.table.size()) {
    println run.table.getValue("Objects", 0)
}
```

## Worked example

One eight-by-eight square fills 64 of 1024 pixels. Expect one object, mean area 64 and coverage 0.0625 or 6.25%. This counts an existing mask without running a macro batch.

Selected columns from the practice CSV. For longer tables the first two rows and last row are shown.

| Objects | Mean area | Foreground | Coverage |
| --- | --- | --- | --- |
| 1 | 64 | 64 | 0.062500 |

To inspect all rows, uncomment `table.show("Measurements")` in the script.

## Export CSV

Insert this after the analysis call. The temporary filename prevents overwriting earlier results. The printed path identifies the saved file.

```groovy
def csv = File.createTempFile("measurements-", ".csv", new File(System.getProperty("user.home")))
run.table.saveAs(csv.path)
println csv.path
```

## Use your own data

Save the downloaded script in your home folder. In a **new** Groovy script, load its method without running the practice input. Select the input image first.

```groovy
def script = new GroovyShell(this.class.classLoader).parse(new File(System.getProperty("user.home"), "Practice.groovy"))
def image = ij.IJ.getImage()
def run = script.analyze(image)
def r = run.result
println run.table.size()
```

## Troubleshooting

Check the foreground convention before counting. An inverted mask can count the background.
