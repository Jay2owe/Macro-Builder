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

def p = new ij.process.ByteProcessor(32, 32)
p.setValue(255)
p.setRoi(4, 4, 8, 8)
p.fill()
p.resetRoi()
def image = new ij.ImagePlus("Mask", p)

def run = analyze(image)
def result = run.result
def table = run.table
println table.size()
if (table.size()) println table.getRowAsString(0)
// Uncomment to display or export. Choose an unused filename.
// table.show("Measurements")
// table.saveAs(new File(System.getProperty("user.home"), "measurements.csv").path)
def output = System.getProperty("practice.csv")
if (output) table.saveAs(output)
return table
